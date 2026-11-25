<template>
  <div class="defense-record">
    <!-- 搜索栏 -->
    <el-card shadow="never" class="search-card">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="学生姓名" v-if="!isStudent">
          <el-input v-model="queryParams.studentName" placeholder="请输入学生姓名" clearable />
        </el-form-item>
        <el-form-item label="分组名称">
          <el-input v-model="queryParams.groupName" placeholder="请输入分组名称" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button v-if="!isStudent" type="primary" @click="handleAdd">新增</el-button>
          <el-button v-if="!isStudent" type="warning" @click="handleExport">导出报表</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格 -->
    <el-card shadow="never" class="table-card">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="studentName" label="学生姓名" />
        <el-table-column prop="studentNo" label="学号" />
        <el-table-column prop="groupName" label="答辩分组" />
        <el-table-column label="答辩日期" v-if="isStudent">
          <template #default="{ row }">{{ formatDate(row.defenseDate) || '-' }}</template>
        </el-table-column>
        <el-table-column prop="defenseLocation" label="答辩地点" v-if="isStudent" />
        <el-table-column prop="score" label="答辩成绩" />
        <el-table-column label="评语">
          <template #default="{ row }">
            <el-tooltip v-if="row.comment" :content="row.comment" placement="top">
              <span class="comment-text">{{ row.comment }}</span>
            </el-tooltip>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="答辩时间">
          <template #default="{ row }">{{ formatDateTime(row.defenseTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" v-if="!isStudent">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          background
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :page-sizes="[10, 20, 50]"
          @current-change="fetchList"
          @size-change="fetchList"
        />
      </div>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="600px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="学生" prop="studentId">
          <el-select v-model="form.studentId" placeholder="请选择学生" filterable style="width: 100%">
            <el-option v-for="item in studentList" :key="item.id" :label="`${item.realName}(${item.studentNo || ''})`" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="答辩分组" prop="groupId">
          <el-select v-model="form.groupId" placeholder="请选择答辩分组" style="width: 100%">
            <el-option v-for="item in groupList" :key="item.id" :label="item.groupName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="答辩成绩" prop="score">
          <el-input-number v-model="form.score" :min="0" :max="100" :precision="1" />
        </el-form-item>
        <el-form-item label="评语" prop="comment">
          <el-input v-model="form.comment" type="textarea" :rows="4" placeholder="请输入评语" />
        </el-form-item>
        <el-form-item label="答辩时间" prop="defenseTime">
          <el-date-picker
            v-model="form.defenseTime"
            type="datetime"
            placeholder="请选择答辩时间"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getDefenseRecordList, addDefenseRecord, updateDefenseRecord, deleteDefenseRecord, getMyRecords, getDefenseGroupList } from '@/api/defense'
import { getUserList } from '@/api/user'
import { getUserInfo } from '@/utils/auth'
import { formatDateTime, formatDate } from '@/utils/format'
import { exportToCSV } from '@/utils/export'

const userInfo = getUserInfo()
const isStudent = userInfo && userInfo.roleId === 3

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  studentName: '',
  groupName: ''
})
const total = ref(0)
const tableData = ref([])
const loading = ref(false)
const studentList = ref([])
const groupList = ref([])

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const form = reactive({
  id: undefined,
  studentId: undefined,
  groupId: undefined,
  score: undefined,
  comment: '',
  defenseTime: ''
})

const rules = {
  studentId: [{ required: true, message: '请选择学生', trigger: 'change' }],
  groupId: [{ required: true, message: '请选择答辩分组', trigger: 'change' }],
  score: [{ required: true, message: '请输入答辩成绩', trigger: 'blur' }],
  defenseTime: [{ required: true, message: '请选择答辩时间', trigger: 'change' }]
}

const fetchList = async () => {
  loading.value = true
  try {
    const apiFn = isStudent ? getMyRecords : getDefenseRecordList
    const res = await apiFn(queryParams)
    if (res.data.code === 200) {
      tableData.value = res.data.data.list
      total.value = res.data.data.total
    }
  } finally {
    loading.value = false
  }
}

const fetchStudents = async () => {
  const res = await getUserList({ pageNum: 1, pageSize: 1000, roleId: 3 })
  if (res.data.code === 200) {
    studentList.value = res.data.data.list
  }
}

const fetchGroups = async () => {
  const res = await getDefenseGroupList({ pageNum: 1, pageSize: 1000 })
  if (res.data.code === 200) {
    groupList.value = res.data.data.list
  }
}

const handleSearch = () => {
  queryParams.pageNum = 1
  fetchList()
}

const handleReset = () => {
  queryParams.studentName = ''
  queryParams.groupName = ''
  queryParams.pageNum = 1
  fetchList()
}

const resetForm = () => {
  form.id = undefined
  form.studentId = undefined
  form.groupId = undefined
  form.score = undefined
  form.comment = ''
  form.defenseTime = ''
}

const handleAdd = () => {
  resetForm()
  dialogTitle.value = '新增答辩记录'
  dialogVisible.value = true
}

const handleEdit = (row) => {
  resetForm()
  Object.assign(form, {
    id: row.id,
    studentId: row.studentId,
    groupId: row.groupId,
    score: row.score,
    comment: row.comment,
    defenseTime: row.defenseTime
  })
  dialogTitle.value = '编辑答辩记录'
  dialogVisible.value = true
}

const handleSubmit = async () => {
  await formRef.value.validate()
  const apiFn = form.id ? updateDefenseRecord : addDefenseRecord
  const res = await apiFn({ ...form })
  if (res.data.code === 200) {
    ElMessage.success(form.id ? '修改成功' : '新增成功')
    dialogVisible.value = false
    fetchList()
  } else {
    ElMessage.error(res.data.msg || '操作失败')
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确认删除该答辩记录？', '提示', { type: 'warning' }).then(async () => {
    const res = await deleteDefenseRecord(row.id)
    if (res.data.code === 200) {
      ElMessage.success('删除成功')
      fetchList()
    } else {
      ElMessage.error(res.data.msg || '删除失败')
    }
  }).catch(() => {})
}

const handleExport = async () => {
  const res = await getDefenseRecordList({ pageNum: 1, pageSize: 9999 })
  if (res.data.code === 200) {
    const list = res.data.data.list
    const data = list.map(row => ({
      ...row,
      defenseTimeText: formatDateTime(row.defenseTime),
      defenseDateText: formatDate(row.defenseDate)
    }))
    const ok = exportToCSV(data, [
      { key: 'studentName', label: '学生姓名' },
      { key: 'studentNo', label: '学号' },
      { key: 'groupName', label: '答辩分组' },
      { key: 'defenseDateText', label: '答辩日期' },
      { key: 'defenseLocation', label: '答辩地点' },
      { key: 'score', label: '答辩成绩' },
      { key: 'comment', label: '评语' },
      { key: 'defenseTimeText', label: '答辩时间' }
    ], '评审成绩报表')
    if (ok) ElMessage.success('导出成功')
    else ElMessage.warning('暂无数据')
  }
}

onMounted(() => {
  fetchList()
  if (!isStudent) {
    fetchStudents()
    fetchGroups()
  }
})
</script>

<style scoped>
.defense-record {
  padding: 20px;
}
.search-card {
  margin-bottom: 16px;
}
.table-card {
  margin-bottom: 16px;
}
.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
.comment-text {
  display: inline-block;
  max-width: 200px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>
