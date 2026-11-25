<template>
  <div class="topic-select">
    <!-- 搜索栏 -->
    <el-card shadow="never" class="search-card">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="课题名称">
          <el-input v-model="queryParams.name" placeholder="请输入课题名称" clearable />
        </el-form-item>
        <el-form-item label="课题类型">
          <el-select v-model="queryParams.typeId" placeholder="请选择课题类型" clearable style="width: 100%">
            <el-option v-for="item in topicTypes" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 课题卡片列表 -->
    <div v-loading="loading" class="card-list">
      <el-empty v-if="!loading && tableData.length === 0" description="暂无可选课题" />
      <el-row :gutter="16">
        <el-col :xs="24" :sm="12" :lg="8" v-for="item in tableData" :key="item.id">
          <el-card shadow="hover" class="topic-card">
            <template #header>
              <div class="card-header">
                <span class="topic-name">{{ item.name }}</span>
                <el-tag size="small" type="primary">{{ item.typeName }}</el-tag>
              </div>
            </template>
            <div class="card-body">
              <div class="info-row">
                <span class="label">指导教师：</span>
                <span>{{ item.teacherName }}</span>
              </div>
              <div class="info-row">
                <span class="label">选题进度：</span>
                <span>{{ item.currentStudents }} / {{ item.maxStudents }}</span>
              </div>
              <el-progress
                :percentage="item.maxStudents ? Math.round(item.currentStudents / item.maxStudents * 100) : 0"
                :color="item.currentStudents >= item.maxStudents ? '#f56c6c' : '#1a3c6e'"
                :stroke-width="10"
                style="margin-bottom: 12px;"
              />
              <div class="desc-text">{{ item.description ? item.description.slice(0, 100) + (item.description.length > 100 ? '...' : '') : '暂无描述' }}</div>
            </div>
            <div class="card-footer">
              <el-button
                :type="item.applyButtonType"
                :disabled="item.applyDisabled"
                @click="handleApply(item)"
              >
                {{ item.applyButtonText }}
              </el-button>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 分页 -->
    <div class="pagination-wrap">
      <el-pagination
        background
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        v-model:current-page="queryParams.pageNum"
        v-model:page-size="queryParams.pageSize"
        :page-sizes="[9, 18, 36]"
        @current-change="fetchList"
        @size-change="fetchList"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAvailableTopics } from '@/api/topic'
import { applyTopic, getMyApplications } from '@/api/topicApplication'
import { getAllTopicTypes } from '@/api/basedata'

const queryParams = reactive({
  pageNum: 1,
  pageSize: 9,
  name: '',
  typeId: undefined
})
const total = ref(0)
const tableData = ref([])
const loading = ref(false)
const topicTypes = ref([])
const myApplications = ref([])

function getApplicationStatusMeta(topicId) {
  const relatedApplications = myApplications.value.filter(item => item.topicId === topicId)
  const approvedApplication = myApplications.value.find(item => item.status === 1)
  const pendingApplication = myApplications.value.find(item => item.status === 0)

  if (relatedApplications.some(item => item.status === 1)) {
    return { text: '已通过', disabled: true, type: 'success' }
  }
  if (relatedApplications.some(item => item.status === 0)) {
    return { text: '已申请', disabled: true, type: 'warning' }
  }
  if (approvedApplication) {
    return { text: '不可申请', disabled: true, type: 'info' }
  }
  if (pendingApplication) {
    return { text: '审核中', disabled: true, type: 'info' }
  }
  return { text: '申请选题', disabled: false, type: 'primary' }
}

function enrichTopicList(list) {
  return list.map((item) => {
    const statusMeta = getApplicationStatusMeta(item.id)
    const isFull = Number(item.currentStudents) >= Number(item.maxStudents)
    return {
      ...item,
      applyButtonText: isFull ? '已满' : statusMeta.text,
      applyDisabled: isFull || statusMeta.disabled,
      applyButtonType: isFull ? 'info' : statusMeta.type
    }
  })
}

const fetchMyApplications = async () => {
  const res = await getMyApplications({ pageNum: 1, pageSize: 1000 })
  if (res.data.code === 200) {
    myApplications.value = res.data.data.list || []
  }
}

const fetchList = async () => {
  loading.value = true
  try {
    const res = await getAvailableTopics(queryParams)
    if (res.data.code === 200) {
      tableData.value = enrichTopicList(res.data.data.list || [])
      total.value = res.data.data.total
    }
  } finally {
    loading.value = false
  }
}

const fetchTopicTypes = async () => {
  const res = await getAllTopicTypes()
  if (res.data.code === 200) {
    topicTypes.value = res.data.data
  }
}

const handleSearch = () => {
  queryParams.pageNum = 1
  fetchList()
}

const handleReset = () => {
  queryParams.name = ''
  queryParams.typeId = undefined
  queryParams.pageNum = 1
  fetchList()
}

const handleApply = (item) => {
  if (item.applyDisabled) {
    return
  }
  ElMessageBox.confirm(`确认申请课题「${item.name}」？`, '申请确认', { type: 'info' }).then(async () => {
    const res = await applyTopic({ topicId: item.id })
    if (res.data.code === 200) {
      ElMessage.success('申请成功')
      await fetchMyApplications()
      fetchList()
    } else {
      ElMessage.error(res.data.msg || '申请失败')
    }
  }).catch(() => {})
}

onMounted(() => {
  Promise.all([fetchMyApplications(), fetchTopicTypes()]).then(fetchList)
})
</script>

<style scoped>
.topic-select {
  padding: 20px;
}
.search-card {
  margin-bottom: 16px;
}
.card-list {
  min-height: 200px;
}
.topic-card {
  margin-bottom: 16px;
}
.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.topic-name {
  font-size: 16px;
  font-weight: 600;
  color: #1a3c6e;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  flex: 1;
  margin-right: 8px;
}
.card-body .info-row {
  margin-bottom: 8px;
  font-size: 14px;
  color: #606266;
}
.card-body .info-row .label {
  color: #909399;
}
.desc-text {
  font-size: 13px;
  color: #909399;
  line-height: 1.6;
  margin-bottom: 12px;
  min-height: 42px;
}
.card-footer {
  text-align: right;
}
.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
