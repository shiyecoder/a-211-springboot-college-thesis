<template>
  <div class="dashboard" :class="`dashboard--role${roleId}`">

    <!-- ==================== 教师首页：紧凑一屏布局 ==================== -->
    <template v-if="roleId === 2">
      <!-- 顶部：迷你 Hero + 统计数字一行 -->
      <section class="t-topbar">
        <div class="t-topbar__hero">
          <span class="t-topbar__badge">教师工作台</span>
          <h2 class="t-topbar__title">指导工作台</h2>
        </div>
        <div class="t-topbar__stats">
          <div v-for="item in statCards" :key="item.title" class="t-stat">
            <div class="t-stat__icon" :style="{ background: item.bg }">
              <el-icon :size="20"><component :is="item.icon" /></el-icon>
            </div>
            <div class="t-stat__value">{{ item.value }}</div>
            <div class="t-stat__label">{{ item.title }}</div>
          </div>
        </div>
      </section>

      <!-- 待办事项：横向紧凑 -->
      <section v-if="todoItems.length" class="t-todo">
        <div class="t-todo__head">
          <span>🔔 待办事项</span>
          <span class="t-todo__badge">{{ todoItems.reduce((s, i) => s + i.count, 0) }}</span>
        </div>
        <div class="t-todo__items">
          <div v-for="item in todoItems" :key="item.label" class="t-todo__item"
               :style="{ borderLeftColor: item.color }">
            <span class="t-todo__count" :style="{ color: item.color }">{{ item.count }}</span>
            <span class="t-todo__label">{{ item.label }}</span>
          </div>
        </div>
      </section>

      <!-- 主体：左侧图表网格 + 右侧通知 -->
      <div class="t-main">
        <div class="t-main__left">
          <div v-for="chart in chartList" :key="chart.id"
               class="t-chart" :class="{ 't-chart--wide': chart.wide }">
            <div class="t-chart__title">{{ chart.title }}</div>
            <div class="t-chart__body" :ref="el => setChartRef(chart.id, el)"></div>
          </div>
        </div>
        <div v-if="noticeList.length" class="t-main__right">
          <div class="t-notice__head">📢 最新通知</div>
          <div class="t-notice__list">
            <div v-for="item in noticeList" :key="item.id" class="t-notice__item">
              <div class="t-notice__dot"></div>
              <div class="t-notice__body">
                <div class="t-notice__title">{{ item.title }}</div>
                <div class="t-notice__meta">{{ item.publisherName }} · {{ item.createTime }}</div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </template>

    <!-- ==================== 管理员首页：紧凑一屏布局 ==================== -->
    <template v-else-if="roleId === 1">
      <section class="a-topbar">
        <div class="a-topbar__hero">
          <span class="a-topbar__badge">管理员首页</span>
          <h2 class="a-topbar__title">全局管理驾驶舱</h2>
        </div>
        <div class="a-topbar__stats">
          <div v-for="item in statCards" :key="item.title" class="a-stat">
            <div class="a-stat__icon" :style="{ background: item.bg }">
              <el-icon :size="18"><component :is="item.icon" /></el-icon>
            </div>
            <div>
              <div class="a-stat__value">{{ item.value }}</div>
              <div class="a-stat__label">{{ item.title }}</div>
            </div>
          </div>
        </div>
      </section>
      <div class="a-charts">
        <div v-for="chart in chartList" :key="chart.id"
             class="a-chart" :class="{ 'a-chart--wide': chart.wide, 'a-chart--full': chart.full }">
          <div class="a-chart__title">{{ chart.title }}</div>
          <div class="a-chart__body" :ref="el => setChartRef(chart.id, el)"></div>
        </div>
      </div>
    </template>

    <!-- ==================== 学生首页布局 ==================== -->
    <template v-else>
      <!-- Hero -->
      <section class="hero-card" :class="`hero-card--role${roleId}`">
        <div>
          <div class="hero-card__badge">{{ roleHomeMeta.badge }}</div>
          <h2 class="hero-card__title">{{ roleHomeMeta.title }}</h2>
          <p class="hero-card__desc">{{ roleHomeMeta.subtitle }}</p>
        </div>
        <div class="hero-card__tags">
          <span v-for="item in roleHomeMeta.highlights" :key="item" class="hero-card__tag">{{ item }}</span>
        </div>
      </section>

      <!-- 学生：论文进度步骤条 -->
      <section class="stepper-section">
        <div class="stepper-card">
          <div class="stepper-card__header">
            <span class="stepper-card__icon">📋</span>
            论文进度总览
          </div>
          <div class="stepper-track">
            <div v-for="(step, idx) in thesisSteps" :key="step.label"
                 class="stepper-node"
                 :class="{ 'stepper-node--done': step.done, 'stepper-node--active': step.active }">
              <div class="stepper-node__connector" v-if="idx > 0"
                   :class="{ 'stepper-node__connector--done': step.done }"></div>
              <div class="stepper-node__dot">
                <el-icon v-if="step.done" :size="18"><Check /></el-icon>
                <span v-else>{{ idx + 1 }}</span>
              </div>
              <div class="stepper-node__text">
                <div class="stepper-node__label">{{ step.label }}</div>
                <div class="stepper-node__desc">{{ step.desc }}</div>
              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- 统计卡片 -->
      <el-row :gutter="20" class="stat-cards">
        <el-col :xl="6" :lg="12" :md="12" :sm="12" :xs="24" v-for="item in statCards" :key="item.title">
          <div class="stat-card">
            <div class="stat-card__icon" :style="{ background: item.bg }">
              <el-icon :size="28"><component :is="item.icon" /></el-icon>
            </div>
            <div class="stat-card__info">
              <div class="stat-card__title">{{ item.title }}</div>
              <div class="stat-card__value">{{ item.value }}</div>
              <div v-if="item.note" class="stat-card__note">{{ item.note }}</div>
            </div>
          </div>
        </el-col>
      </el-row>

      <!-- 图表区 -->
      <div class="chart-grid" :class="`chart-grid--role${roleId}`">
        <div class="chart-card" :class="{ 'chart-card--wide': chart.wide }" v-for="chart in chartList" :key="chart.id">
          <div class="chart-card__title">{{ chart.title }}</div>
          <div class="chart-container" :ref="el => setChartRef(chart.id, el)"></div>
        </div>
      </div>

      <!-- 学生：最新通知 -->
      <section v-if="noticeList.length" class="notice-section">
        <div class="notice-card">
          <div class="notice-card__header">
            <span class="notice-card__icon">📢</span>
            最新通知
          </div>
          <div class="notice-list">
            <div v-for="item in noticeList" :key="item.id" class="notice-item">
              <div class="notice-item__dot"></div>
              <div class="notice-item__body">
                <div class="notice-item__title">{{ item.title }}</div>
                <div class="notice-item__meta">
                  <span>{{ item.publisherName }}</span>
                  <span>{{ item.createTime }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>
    </template>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount, nextTick } from 'vue'
import * as echarts from 'echarts'
import { User, Document, Clock, Check, Reading, Tickets, Files, Collection, Bell, Notebook } from '@element-plus/icons-vue'
import { getUserCountByCollege } from '@/api/user'
import { getTopicCountByType, getTopicCountByCollege, getTopicList, getMyTopics, getAvailableTopics } from '@/api/topic'
import { getMyDocuments, getDocumentCountByMonth, getDocumentCountByDocType } from '@/api/document'
import { getCheckCountByStatus, getCheckList, getMyChecks } from '@/api/plagiarism'
import { getDefenseRecordList, getMyRecords, getRecordCountByScore } from '@/api/defense'
import { getTeacherApplications, getMyApplications, getTeacherTop10 } from '@/api/topicApplication'
import { getNoticeList } from '@/api/notice'
import { getUserInfo } from '@/utils/auth'

const colors = ['#1a3c6e', '#2a5a9e', '#3a6cb0', '#5a8cc8', '#8ab0de', '#b0cce8', '#4a9fd4']

const userInfo = getUserInfo() || {}
const roleId = Number(userInfo.roleId || 1)

const roleHomeMeta = computed(() => {
  if (roleId === 2) {
    return {
      badge: '教师工作台',
      title: '指导工作台',
      subtitle: '聚焦课题指导与选题审核，快速掌握待办事项和学生进展。',
      highlights: ['课题管理', '选题审核', '查重跟踪', '答辩安排']
    }
  }
  if (roleId === 3) {
    return {
      badge: '学生中心',
      title: '我的论文进度',
      subtitle: '一站式掌握选题、文档、查重和答辩的全流程进展。',
      highlights: ['选题申请', '文档提交', '查重检测', '毕业答辩']
    }
  }
  return {
    badge: '管理员首页',
    title: '全局管理驾驶舱',
    subtitle: '查看学院、课题、文档、查重与答辩的整体态势，用于发现异常和推进关键流程。',
    highlights: ['用户分布', '课题审核', '查重状态', '答辩结果']
  }
})

const statCards = ref([])
const chartList = ref([])
const todoItems = ref([])
const thesisSteps = ref([])
const noticeList = ref([])

const chartRefs = {}
const chartInstances = {}

function getMetricName(item) {
  return String(
    item?.name ?? item?.month ?? item?.collegeName ?? item?.typeName ?? item?.docType ?? item?.statusName ?? ''
  )
}

function formatCategoryLabel(value, maxLineLength = 6) {
  const text = String(value || '')
  if (!text) {
    return '-'
  }
  if (text.length <= maxLineLength) {
    return text
  }

  const chunks = []
  for (let index = 0; index < text.length; index += maxLineLength) {
    chunks.push(text.slice(index, index + maxLineLength))
  }
  return chunks.slice(0, 2).join('\n') + (chunks.length > 2 ? '...' : '')
}

function setChartRef(id, el) {
  if (el) chartRefs[id] = el
}

function getMetricValue(item) {
  return Number(item?.count ?? item?.value ?? 0)
}

function emptyOption(message = '暂无数据') {
  return {
    xAxis: { show: false },
    yAxis: { show: false },
    series: [],
    graphic: {
      type: 'text',
      left: 'center',
      top: 'middle',
      style: {
        text: message,
        fill: '#9aa4b2',
        fontSize: 15
      }
    }
  }
}

function buildCountMap(items, getter) {
  const map = new Map()
  items.forEach((item) => {
    const key = getter(item)
    if (!key) return
    map.set(key, (map.get(key) || 0) + 1)
  })
  return Array.from(map.entries()).map(([name, value]) => ({ name, value }))
}

function statusLabel(status) {
  const labels = {
    0: '待处理',
    1: '已完成',
    2: '已驳回'
  }
  return labels[status] || '未知状态'
}

// 通用柱状图配置
function barOption(xData, yData) {
  if (!xData.length) return emptyOption()
  return {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: '3%', right: '4%', bottom: '10%', containLabel: true },
    xAxis: {
      type: 'category',
      data: xData,
      axisLabel: {
        interval: 0,
        rotate: 0,
        color: '#666',
        margin: 16,
        formatter: value => formatCategoryLabel(value)
      },
      axisLine: { lineStyle: { color: '#ddd' } }
    },
    yAxis: {
      type: 'value',
      axisLine: { lineStyle: { color: '#ddd' } },
      splitLine: { lineStyle: { color: '#f0f0f0' } }
    },
    series: [{
      type: 'bar',
      data: yData,
      barMaxWidth: 40,
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#2a5a9e' },
          { offset: 1, color: '#8ab0de' }
        ]),
        borderRadius: [4, 4, 0, 0]
      }
    }]
  }
}

// 横向柱状图配置（导师TOP10）
function horizontalBarOption(yData, xData) {
  if (!yData.length) return emptyOption()
  return {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { top: 10, right: 40, bottom: 10, left: 90, containLabel: true },
    xAxis: {
      type: 'value',
      axisLine: { lineStyle: { color: '#ddd' } },
      splitLine: { lineStyle: { color: '#f0f0f0' } }
    },
    yAxis: {
      type: 'category',
      data: yData.reverse(),
      axisLine: { lineStyle: { color: '#ddd' } },
      axisLabel: { color: '#333', fontSize: 12 }
    },
    series: [{
      type: 'bar',
      data: [...xData].reverse(),
      barMaxWidth: 22,
      label: { show: true, position: 'right', color: '#333', fontSize: 12 },
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
          { offset: 0, color: '#2a5a9e' },
          { offset: 1, color: '#5a8cc8' }
        ]),
        borderRadius: [0, 4, 4, 0]
      }
    }]
  }
}

// 通用饼图配置
function pieOption(data) {
  if (!data.length) return emptyOption()
  return {
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: {
      bottom: '0%',
      textStyle: { color: '#666' }
    },
    series: [{
      type: 'pie',
      radius: ['40%', '65%'],
      center: ['50%', '45%'],
      avoidLabelOverlap: true,
      itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
      label: { show: true, formatter: '{b}\n{d}%', color: '#333' },
      data: data.map((item, i) => ({
        name: item.name,
        value: getMetricValue(item),
        itemStyle: { color: colors[i % colors.length] }
      }))
    }]
  }
}

// 折线图配置
function lineOption(xData, yData) {
  if (!xData.length) return emptyOption()
  return {
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '8%', containLabel: true },
    xAxis: {
      type: 'category',
      data: xData,
      boundaryGap: false,
      axisLine: { lineStyle: { color: '#ddd' } },
      axisLabel: {
        color: '#666',
        interval: 0,
        formatter: value => formatCategoryLabel(value, 7)
      }
    },
    yAxis: {
      type: 'value',
      axisLine: { lineStyle: { color: '#ddd' } },
      splitLine: { lineStyle: { color: '#f0f0f0' } }
    },
    series: [{
      type: 'line',
      data: yData,
      smooth: true,
      symbol: 'circle',
      symbolSize: 8,
      lineStyle: { color: '#2a5a9e', width: 3 },
      itemStyle: { color: '#1a3c6e', borderColor: '#fff', borderWidth: 2 },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(42,90,158,0.35)' },
          { offset: 1, color: 'rgba(42,90,158,0.05)' }
        ])
      }
    }]
  }
}

function initChart(id, option) {
  const el = chartRefs[id]
  if (!el) return
  chartInstances[id]?.dispose()
  const instance = echarts.init(el)
  instance.setOption(option)
  chartInstances[id] = instance
}

function clearCharts() {
  Object.values(chartInstances).forEach((instance) => instance.dispose())
  Object.keys(chartInstances).forEach((key) => delete chartInstances[key])
}

async function loadAdminData() {
  statCards.value = [
    { title: '用户总数', value: 0, icon: User, bg: 'linear-gradient(135deg, #1a3c6e, #2a5a9e)', note: '覆盖当前系统全部角色' },
    { title: '课题总数', value: 0, icon: Document, bg: 'linear-gradient(135deg, #2a5a9e, #3a6cb0)', note: '已建档课题总量' },
    { title: '本月提交文档', value: 0, icon: Clock, bg: 'linear-gradient(135deg, #3a6cb0, #5a8cc8)', note: '按月度提交趋势统计' },
    { title: '待审核数量', value: 0, icon: Check, bg: 'linear-gradient(135deg, #4a9fd4, #8ab0de)', note: '待处理课题审核' }
  ]

  chartList.value = [
    { id: 'userCollege', title: '各学院用户分布' },
    { id: 'topicType', title: '课题类型分布' },
    { id: 'topicCollege', title: '各学院课题分布' },
    { id: 'docType', title: '文档类型分布' },
    { id: 'docMonth', title: '文档提交月度趋势', wide: true },
    { id: 'checkStatus', title: '查重状态分布' },
    { id: 'defenseScore', title: '答辩成绩分布' },
    { id: 'teacherTop', title: '导师指导学生数量TOP10', full: true }
  ]

  const [r1, r2, r3, r4, r5, r6, r7, r8, r9] = await Promise.all([
    getUserCountByCollege(),
    getTopicCountByType(),
    getTopicCountByCollege(),
    getDocumentCountByMonth(),
    getDocumentCountByDocType(),
    getCheckCountByStatus(),
    getRecordCountByScore(),
    getTopicList({ pageNum: 1, pageSize: 1, status: 0 }),
    getTeacherTop10()
  ])

  const userCollegeData = r1.data?.data || []
  const topicTypeData = r2.data?.data || []
  const topicCollegeData = r3.data?.data || []
  const docMonthData = r4.data?.data || []
  const docTypeData = r5.data?.data || []
  const checkStatusData = r6.data?.data || []
  const defenseScoreData = r7.data?.data || []
  const teacherTopData = r9.data?.data || []

  statCards.value[0].value = userCollegeData.reduce((sum, item) => sum + getMetricValue(item), 0)
  statCards.value[1].value = topicTypeData.reduce((sum, item) => sum + getMetricValue(item), 0)
  statCards.value[2].value = docMonthData.length > 0 ? getMetricValue(docMonthData[docMonthData.length - 1]) : 0
  statCards.value[3].value = Number(r8.data?.data?.total || 0)

  await nextTick()

  initChart('userCollege', barOption(userCollegeData.map(getMetricName), userCollegeData.map(getMetricValue)))
  initChart('topicType', pieOption(topicTypeData))
  initChart('topicCollege', barOption(topicCollegeData.map(getMetricName), topicCollegeData.map(getMetricValue)))
  initChart('docMonth', lineOption(docMonthData.map(getMetricName), docMonthData.map(getMetricValue)))
  initChart('docType', pieOption(docTypeData))
  initChart('checkStatus', pieOption(checkStatusData))
  initChart('defenseScore', barOption(defenseScoreData.map(getMetricName), defenseScoreData.map(getMetricValue)))
  initChart('teacherTop', horizontalBarOption(teacherTopData.map(getMetricName), teacherTopData.map(getMetricValue)))
}

async function loadTeacherData() {
  statCards.value = [
    { title: '我的课题', value: 0, icon: Document, bg: 'linear-gradient(135deg, #17365f, #25538c)', note: '本人名下的课题总数' },
    { title: '待审核申请', value: 0, icon: Bell, bg: 'linear-gradient(135deg, #b45309, #d97706)', note: '学生提交后待处理' },
    { title: '进行中查重', value: 0, icon: Files, bg: 'linear-gradient(135deg, #245c81, #3b7fa9)', note: '待完成或检测中的记录' },
    { title: '待答辩记录', value: 0, icon: Clock, bg: 'linear-gradient(135deg, #4b81aa, #87b2d1)', note: '尚未完成的答辩安排' }
  ]

  chartList.value = [
    { id: 'teacherTopicType', title: '课题类型分布' },
    { id: 'teacherAppStatus', title: '审核状态分布' },
    { id: 'teacherTopicProgress', title: '课题选题进度（已选 / 计划容量）', wide: true }
  ]

  const [topicRes, appRes, checkRes, defenseRes, noticeRes] = await Promise.all([
    getMyTopics({ pageNum: 1, pageSize: 1000 }),
    getTeacherApplications({ pageNum: 1, pageSize: 1000 }),
    getCheckList({ pageNum: 1, pageSize: 1000 }),
    getDefenseRecordList({ pageNum: 1, pageSize: 1000 }),
    getNoticeList({ pageNum: 1, pageSize: 5 })
  ])

  const topics = topicRes.data?.data?.list || []
  const applications = appRes.data?.data?.list || []
  const checks = checkRes.data?.data?.list || []
  const records = defenseRes.data?.data?.list || []

  const pendingApps = applications.filter(i => i.status === 0).length
  const pendingChecks = checks.filter(i => i.status !== 2).length
  const pendingDefense = records.filter(i => i.status === 0).length

  statCards.value[0].value = topics.length
  statCards.value[1].value = pendingApps
  statCards.value[2].value = pendingChecks
  statCards.value[3].value = pendingDefense

  todoItems.value = [
    { label: '待审核的选题申请', count: pendingApps, color: '#d97706', hint: '学生提交的申请待审核' },
    { label: '进行中的查重记录', count: pendingChecks, color: '#2563eb', hint: '待完成或检测中的查重' },
    { label: '待完成的答辩记录', count: pendingDefense, color: '#16a34a', hint: '尚未评分的答辩安排' }
  ].filter(i => i.count > 0)

  noticeList.value = (noticeRes.data?.data?.list || []).slice(0, 5)

  const topicTypeData = buildCountMap(topics, item => item.typeName)
  const applicationStatusData = buildCountMap(applications, item => statusLabel(item.status))

  await nextTick()

  initChart('teacherTopicType', pieOption(topicTypeData))
  initChart('teacherAppStatus', pieOption(applicationStatusData))

  // 水平堆叠柱状图：展示每个课题的已选 / 剩余容量
  initChart('teacherTopicProgress', (() => {
    if (!topics.length) return emptyOption()
    const names = topics.map(t => t.title || t.name || '未命名')
    const current = topics.map(t => Number(t.currentStudents || 0))
    const max = topics.map(t => Number(t.maxStudents || 0))
    return {
      tooltip: {
        trigger: 'axis',
        axisPointer: { type: 'shadow' },
        formatter: params => {
          const idx = params[0]?.dataIndex ?? 0
          return `<b>${names[idx]}</b><br/>已选: ${current[idx]} / 容量: ${max[idx]}`
        }
      },
      legend: { data: ['已选人数', '剩余容量'], bottom: 0, textStyle: { color: '#666' } },
      grid: { left: '3%', right: '6%', bottom: '14%', top: '4%', containLabel: true },
      xAxis: { type: 'value', splitLine: { lineStyle: { color: '#f0f0f0' } } },
      yAxis: {
        type: 'category',
        data: names,
        axisLabel: { color: '#444', formatter: v => formatCategoryLabel(v, 10) }
      },
      series: [
        {
          name: '已选人数',
          type: 'bar',
          stack: 'cap',
          data: current,
          barMaxWidth: 28,
          itemStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
              { offset: 0, color: '#1a3c6e' },
              { offset: 1, color: '#3a7cc8' }
            ])
          }
        },
        {
          name: '剩余容量',
          type: 'bar',
          stack: 'cap',
          data: max.map((m, i) => Math.max(0, m - current[i])),
          barMaxWidth: 28,
          itemStyle: { color: '#e8eef5', borderRadius: [0, 4, 4, 0] }
        }
      ]
    }
  })())
}

async function loadStudentData() {
  statCards.value = [
    { title: '可选课题', value: 0, icon: Reading, bg: 'linear-gradient(135deg, #0f766e, #14b8a6)', note: '当前仍可申请的课题数' },
    { title: '我的申请', value: 0, icon: Tickets, bg: 'linear-gradient(135deg, #1d4ed8, #3b82f6)', note: '已提交的选题申请' },
    { title: '已提交文档', value: 0, icon: Files, bg: 'linear-gradient(135deg, #7c3aed, #a78bfa)', note: '个人上传的过程文档' },
    { title: '我的查重', value: 0, icon: Collection, bg: 'linear-gradient(135deg, #b45309, #f59e0b)', note: '个人查重记录总数' }
  ]

  chartList.value = [
    { id: 'studentAvailableType', title: '可选课题类型分布' },
    { id: 'studentDocType', title: '我的文档类型分布' },
    { id: 'studentAppStatus', title: '我的申请状态' }
  ]

  const [availableRes, applicationRes, documentRes, checkRes, defenseRes, noticeRes] = await Promise.all([
    getAvailableTopics({ pageNum: 1, pageSize: 1000 }),
    getMyApplications({ pageNum: 1, pageSize: 1000 }),
    getMyDocuments({ pageNum: 1, pageSize: 1000 }),
    getMyChecks({ pageNum: 1, pageSize: 1000 }),
    getMyRecords({ pageNum: 1, pageSize: 1 }),
    getNoticeList({ pageNum: 1, pageSize: 5 })
  ])

  const availableTopics = availableRes.data?.data?.list || []
  const applications = applicationRes.data?.data?.list || []
  const documents = documentRes.data?.data?.list || []
  const checks = checkRes.data?.data?.list || []
  const defenseRecords = defenseRes.data?.data?.list || []

  statCards.value[0].value = availableTopics.length
  statCards.value[1].value = applications.length
  statCards.value[2].value = documents.length
  statCards.value[3].value = checks.length

  noticeList.value = (noticeRes.data?.data?.list || []).slice(0, 5)

  // 构建论文进度步骤
  const hasApplication = applications.length > 0
  const hasApproved = applications.some(a => a.status === 1)
  const hasDocument = documents.length > 0
  const hasCheck = checks.length > 0
  const checkPassed = checks.some(c => c.status === 2)
  const hasDefense = defenseRecords.length > 0
  const defenseScored = defenseRecords.length > 0 && defenseRecords[0].score != null

  thesisSteps.value = [
    {
      label: '选题申请',
      desc: hasApproved ? '已通过审核' : (hasApplication ? '已申请，待审核' : '尚未提交申请'),
      done: hasApproved,
      active: hasApplication && !hasApproved
    },
    {
      label: '文档提交',
      desc: hasDocument ? `已提交 ${documents.length} 份` : '暂未提交文档',
      done: hasDocument,
      active: hasApproved && !hasDocument
    },
    {
      label: '查重检测',
      desc: checkPassed ? '查重已通过' : (hasCheck ? `${checks.length} 条记录` : '暂无记录'),
      done: checkPassed,
      active: hasDocument && !checkPassed
    },
    {
      label: '论文答辩',
      desc: defenseScored ? `得分: ${defenseRecords[0].score}` : (hasDefense ? '等待答辩' : '暂无安排'),
      done: defenseScored,
      active: hasDefense && !defenseScored
    }
  ]

  const availableTypeData = buildCountMap(availableTopics, item => item.typeName)
  const documentTypeData = buildCountMap(documents, item => item.docType)
  const applicationStatusData = buildCountMap(applications, item => statusLabel(item.status))

  await nextTick()

  initChart('studentAvailableType', pieOption(availableTypeData))
  initChart('studentDocType', pieOption(documentTypeData))
  initChart('studentAppStatus', pieOption(applicationStatusData))
}

async function loadData() {
  try {
    clearCharts()
    if (roleId === 2) {
      await loadTeacherData()
      return
    }
    if (roleId === 3) {
      await loadStudentData()
      return
    }
    await loadAdminData()
  } catch (e) {
    console.error('加载仪表盘数据失败', e)
  }
}

function handleResize() {
  Object.values(chartInstances).forEach(c => c.resize())
}

onMounted(() => {
  loadData()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  Object.values(chartInstances).forEach(c => c.dispose())
})
</script>

<style scoped>
.dashboard {
  padding: 20px;
  background: #f5f7fa;
  min-height: 100%;
}

/* ===================== 教师紧凑一屏布局 ===================== */
.dashboard--role2 {
  padding: 14px 20px;
  display: flex;
  flex-direction: column;
  gap: 12px;
  min-height: calc(100vh - 60px);
  box-sizing: border-box;
}

/* 顶栏：Hero + 统计 */
.t-topbar {
  display: flex;
  align-items: center;
  gap: 24px;
  background: linear-gradient(135deg, #0f3b5c 0%, #1a6b7a 50%, #3ba5a8 100%);
  border-radius: 14px;
  padding: 16px 24px;
  color: #fff;
  box-shadow: 0 8px 24px rgba(15, 59, 92, 0.16);
}

.t-topbar__hero {
  flex-shrink: 0;
  min-width: 160px;
}

.t-topbar__badge {
  display: inline-block;
  padding: 3px 10px;
  border-radius: 999px;
  background: rgba(255,255,255,0.15);
  font-size: 11px;
  letter-spacing: 1px;
  margin-bottom: 6px;
}

.t-topbar__title {
  margin: 0;
  font-size: 22px;
  line-height: 1.2;
}

.t-topbar__stats {
  display: flex;
  flex: 1;
  gap: 8px;
  justify-content: flex-end;
}

.t-stat {
  display: flex;
  align-items: center;
  gap: 10px;
  background: rgba(255,255,255,0.12);
  border-radius: 10px;
  padding: 10px 16px;
  min-width: 140px;
}

.t-stat__icon {
  width: 36px;
  height: 36px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  flex-shrink: 0;
}

.t-stat__value {
  font-size: 22px;
  font-weight: 800;
  line-height: 1;
}

.t-stat__label {
  font-size: 11px;
  color: rgba(255,255,255,0.75);
  white-space: nowrap;
}

/* 待办条 */
.t-todo {
  display: flex;
  align-items: center;
  gap: 16px;
  background: #fff;
  border-radius: 10px;
  padding: 10px 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
}

.t-todo__head {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  font-weight: 600;
  color: #1a3c6e;
  white-space: nowrap;
}

.t-todo__badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 20px;
  height: 20px;
  padding: 0 6px;
  border-radius: 999px;
  background: #ef4444;
  color: #fff;
  font-size: 11px;
  font-weight: 700;
}

.t-todo__items {
  display: flex;
  gap: 12px;
  flex: 1;
  overflow-x: auto;
}

.t-todo__item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 14px;
  border-radius: 8px;
  border-left: 3px solid #e5e7eb;
  background: #f9fafb;
  white-space: nowrap;
}

.t-todo__count {
  font-size: 20px;
  font-weight: 800;
}

.t-todo__label {
  font-size: 13px;
  color: #374151;
}

/* 主体区：左右两栏 */
.t-main {
  display: flex;
  gap: 12px;
  flex: 1;
  min-height: 0;
}

.t-main__left {
  flex: 1;
  display: grid;
  grid-template-columns: 1fr 1fr;
  grid-template-rows: 1.2fr 1fr;
  gap: 12px;
  min-height: 0;
}

.t-main__right {
  width: 280px;
  flex-shrink: 0;
  background: #fff;
  border-radius: 10px;
  padding: 16px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  min-height: 0;
}

.t-chart {
  background: #fff;
  border-radius: 10px;
  padding: 14px 16px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
  display: flex;
  flex-direction: column;
  min-height: 0;
  overflow: hidden;
}

.t-chart--wide {
  grid-column: span 2;
}

.t-chart__title {
  font-size: 14px;
  font-weight: 600;
  color: #1a3c6e;
  margin-bottom: 8px;
  padding-left: 8px;
  border-left: 3px solid #1a6b7a;
}

.t-chart__body {
  flex: 1;
  min-height: 0;
  width: 100%;
  height: 100%;
}

.t-notice__head {
  font-size: 14px;
  font-weight: 600;
  color: #1a3c6e;
  margin-bottom: 12px;
  flex-shrink: 0;
}

.t-notice__list {
  flex: 1;
  overflow-y: auto;
}

.t-notice__item {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 10px 0;
  border-bottom: 1px solid #f3f4f6;
}

.t-notice__item:last-child {
  border-bottom: none;
}

.t-notice__dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #1a6b7a;
  margin-top: 6px;
  flex-shrink: 0;
}

.t-notice__body {
  flex: 1;
  min-width: 0;
}

.t-notice__title {
  font-size: 13px;
  font-weight: 500;
  color: #1f2937;
  margin-bottom: 3px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.t-notice__meta {
  font-size: 11px;
  color: #9ca3af;
}

/* ===================== 管理员紧凑一屏布局 ===================== */
.dashboard--role1 {
  display: flex;
  flex-direction: column;
  height: calc(100vh - 90px);
  padding: 12px 16px;
  gap: 10px;
  box-sizing: border-box;
  overflow: hidden;
}

.a-topbar {
  display: flex;
  align-items: center;
  gap: 24px;
  background: linear-gradient(135deg, #15345c 0%, #2a5a9e 65%, #5c8fc1 100%);
  border-radius: 12px;
  padding: 14px 24px;
  color: #fff;
  box-shadow: 0 6px 20px rgba(26, 60, 110, 0.16);
  flex-shrink: 0;
}

.a-topbar__hero {
  flex-shrink: 0;
  min-width: 150px;
}

.a-topbar__badge {
  display: inline-block;
  padding: 2px 10px;
  border-radius: 999px;
  background: rgba(255,255,255,0.15);
  font-size: 11px;
  letter-spacing: 1px;
  margin-bottom: 4px;
}

.a-topbar__title {
  margin: 0;
  font-size: 20px;
  line-height: 1.2;
}

.a-topbar__stats {
  display: flex;
  flex: 1;
  gap: 8px;
  justify-content: flex-end;
}

.a-stat {
  display: flex;
  align-items: center;
  gap: 10px;
  background: rgba(255,255,255,0.12);
  border-radius: 8px;
  padding: 8px 14px;
  min-width: 120px;
}

.a-stat__icon {
  width: 32px;
  height: 32px;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  flex-shrink: 0;
}

.a-stat__value {
  font-size: 20px;
  font-weight: 800;
  line-height: 1;
}

.a-stat__label {
  font-size: 11px;
  color: rgba(255,255,255,0.7);
  white-space: nowrap;
}

.a-charts {
  flex: 1;
  min-height: 0;
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  grid-auto-rows: 1fr;
  gap: 10px;
}

.a-chart {
  background: #fff;
  border-radius: 8px;
  padding: 10px 12px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
  display: flex;
  flex-direction: column;
  min-height: 0;
  overflow: hidden;
}

.a-chart--wide {
  grid-column: span 2;
}

.a-chart--full {
  grid-column: span 4;
}

.a-chart__title {
  font-size: 13px;
  font-weight: 600;
  color: #1a3c6e;
  margin-bottom: 6px;
  padding-left: 8px;
  border-left: 3px solid #2a5a9e;
  flex-shrink: 0;
}

.a-chart__body {
  flex: 1;
  min-height: 0;
  width: 100%;
}

.hero-card {
  display: flex;
  justify-content: space-between;
  gap: 20px;
  align-items: flex-start;
  background: linear-gradient(135deg, #15345c 0%, #2a5a9e 65%, #5c8fc1 100%);
  border-radius: 16px;
  padding: 24px 28px;
  color: #fff;
  margin-bottom: 20px;
  box-shadow: 0 12px 32px rgba(26, 60, 110, 0.16);
}

.hero-card--role2 {
  background: linear-gradient(135deg, #0f3b5c 0%, #1a6b7a 50%, #3ba5a8 100%);
  box-shadow: 0 12px 32px rgba(15, 59, 92, 0.18);
}

.hero-card--role3 {
  background: linear-gradient(135deg, #134e5e 0%, #1a7a6d 50%, #48b1a0 100%);
  box-shadow: 0 12px 32px rgba(19, 78, 94, 0.18);
}

.hero-card__badge {
  display: inline-flex;
  align-items: center;
  padding: 6px 12px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.14);
  font-size: 12px;
  letter-spacing: 1px;
  margin-bottom: 12px;
}

.hero-card__title {
  margin: 0 0 10px;
  font-size: 28px;
  line-height: 1.2;
}

.hero-card__desc {
  margin: 0;
  max-width: 720px;
  line-height: 1.8;
  color: rgba(255, 255, 255, 0.86);
}

.hero-card__tags {
  display: flex;
  flex-wrap: wrap;
  justify-content: flex-end;
  gap: 10px;
  max-width: 360px;
}

.hero-card__tag {
  padding: 8px 14px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.18);
  font-size: 13px;
}

/* 学生：论文进度步骤条 */
.stepper-section {
  margin-bottom: 20px;
}

.stepper-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px 28px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.stepper-card__header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 17px;
  font-weight: 600;
  color: #1a3c6e;
  margin-bottom: 24px;
}

.stepper-card__icon {
  font-size: 20px;
}

.stepper-track {
  display: flex;
  align-items: flex-start;
  position: relative;
}

.stepper-node {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  position: relative;
}

.stepper-node__connector {
  position: absolute;
  top: 18px;
  right: 50%;
  width: 100%;
  height: 3px;
  background: #e5e7eb;
  z-index: 0;
}

.stepper-node__connector--done {
  background: linear-gradient(90deg, #14b8a6, #0d9488);
}

.stepper-node__dot {
  width: 38px;
  height: 38px;
  border-radius: 50%;
  background: #e5e7eb;
  color: #9ca3af;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 15px;
  font-weight: 700;
  position: relative;
  z-index: 1;
  transition: all 0.3s;
}

.stepper-node--done .stepper-node__dot {
  background: linear-gradient(135deg, #0d9488, #14b8a6);
  color: #fff;
  box-shadow: 0 4px 12px rgba(20, 184, 166, 0.35);
}

.stepper-node--active .stepper-node__dot {
  background: #fff;
  color: #0d9488;
  border: 3px solid #14b8a6;
  box-shadow: 0 0 0 4px rgba(20, 184, 166, 0.15);
}

.stepper-node__text {
  margin-top: 12px;
  text-align: center;
}

.stepper-node__label {
  font-size: 14px;
  font-weight: 600;
  color: #9ca3af;
  margin-bottom: 4px;
}

.stepper-node--done .stepper-node__label {
  color: #0d9488;
}

.stepper-node--active .stepper-node__label {
  color: #1a3c6e;
}

.stepper-node__desc {
  font-size: 12px;
  color: #9ca3af;
  line-height: 1.5;
}

.stepper-node--done .stepper-node__desc {
  color: #6b7280;
}

.stepper-node--active .stepper-node__desc {
  color: #4b5563;
  font-weight: 500;
}

/* 统计卡片 */
.stat-cards {
  margin-bottom: 20px;
}

.stat-card {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  transition: transform 0.2s;
}

.stat-card:hover {
  transform: translateY(-2px);
}

.stat-card__icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  flex-shrink: 0;
}

.stat-card__info {
  flex: 1;
  min-width: 0;
}

.stat-card__title {
  font-size: 14px;
  color: #999;
  margin-bottom: 8px;
}

.stat-card__value {
  font-size: 28px;
  font-weight: 700;
  color: #1a3c6e;
}

.stat-card__note {
  margin-top: 6px;
  font-size: 12px;
  color: #8b97a6;
  line-height: 1.6;
}

/* 教师：待办事项 */
.todo-section {
  margin-bottom: 20px;
}

.todo-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px 28px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.todo-card__header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 17px;
  font-weight: 600;
  color: #1a3c6e;
  margin-bottom: 20px;
}

.todo-card__icon {
  font-size: 20px;
}

.todo-card__badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 22px;
  height: 22px;
  padding: 0 7px;
  border-radius: 999px;
  background: #ef4444;
  color: #fff;
  font-size: 12px;
  font-weight: 600;
  margin-left: 4px;
}

.todo-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: 16px;
}

.todo-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 20px;
  border-radius: 10px;
  border-left: 4px solid #e5e7eb;
  background: #fafbfc;
  transition: box-shadow 0.2s;
}

.todo-item:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
}

.todo-item__count {
  font-size: 32px;
  font-weight: 800;
  flex-shrink: 0;
  min-width: 44px;
  text-align: center;
}

.todo-item__body {
  flex: 1;
  min-width: 0;
}

.todo-item__label {
  font-size: 15px;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 4px;
}

.todo-item__hint {
  font-size: 12px;
  color: #9ca3af;
  line-height: 1.5;
}

/* 图表网格 */
.chart-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
  margin-bottom: 20px;
}

.chart-grid--role3 {
  grid-template-columns: repeat(3, 1fr);
}

.chart-card {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.chart-card__title {
  font-size: 16px;
  font-weight: 600;
  color: #1a3c6e;
  margin-bottom: 12px;
  padding-left: 10px;
  border-left: 3px solid #2a5a9e;
}

.chart-container {
  width: 100%;
  height: 320px;
}

.chart-card--wide {
  grid-column: span 2;
}

/* 最新通知 */
.notice-section {
  margin-bottom: 20px;
}

.notice-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px 28px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.notice-card__header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 17px;
  font-weight: 600;
  color: #1a3c6e;
  margin-bottom: 16px;
}

.notice-card__icon {
  font-size: 20px;
}

.notice-list {
  display: flex;
  flex-direction: column;
  gap: 0;
}

.notice-item {
  display: flex;
  align-items: flex-start;
  gap: 14px;
  padding: 14px 0;
  border-bottom: 1px solid #f3f4f6;
}

.notice-item:last-child {
  border-bottom: none;
}

.notice-item__dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #3b82f6;
  margin-top: 7px;
  flex-shrink: 0;
}

.notice-item__body {
  flex: 1;
  min-width: 0;
}

.notice-item__title {
  font-size: 14px;
  font-weight: 500;
  color: #1f2937;
  margin-bottom: 4px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.notice-item__meta {
  display: flex;
  gap: 16px;
  font-size: 12px;
  color: #9ca3af;
}

/* 响应式 */
@media (max-width: 1200px) {
  .chart-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  .chart-card--wide {
    grid-column: span 2;
  }
}

@media (max-width: 768px) {
  .hero-card {
    flex-direction: column;
    padding: 20px;
  }
  .hero-card__tags {
    justify-content: flex-start;
  }
  .chart-grid {
    grid-template-columns: 1fr;
  }
  .chart-card--wide {
    grid-column: span 1;
  }
  .stat-cards .el-col {
    margin-bottom: 12px;
  }
  .stepper-track {
    flex-direction: column;
    gap: 16px;
  }
  .stepper-node {
    flex-direction: row;
    align-items: center;
  }
  .stepper-node__connector {
    display: none;
  }
  .stepper-node__text {
    margin-top: 0;
    margin-left: 14px;
    text-align: left;
  }
  .todo-grid {
    grid-template-columns: 1fr;
  }
}
</style>
