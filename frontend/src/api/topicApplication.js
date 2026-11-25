import request from '@/utils/request'

function normalizeApplication(item) {
  return {
    ...item,
    topicName: item.topicName ?? item.topicTitle ?? '',
    topicTitle: item.topicTitle ?? item.topicName ?? '',
    auditTime: item.auditTime ?? item.updateTime ?? '',
    updateTime: item.updateTime ?? item.auditTime ?? ''
  }
}

function normalizeApplicationPage(res) {
  const list = (res.data.data?.list || []).map(normalizeApplication)
  res.data.data = {
    total: res.data.data?.total || 0,
    list
  }
  return res
}

export function applyTopic(data) {
  return request.post('/api/topicApplication/apply', data)
}

export function getMyApplications(params) {
  return request.get('/api/topicApplication/my', { params }).then(normalizeApplicationPage)
}

export function getTeacherApplications(params) {
  return request.get('/api/topicApplication/teacher', { params }).then(normalizeApplicationPage)
}

export function getApplicationList(params) {
  return request.get('/api/topicApplication/list', { params }).then(normalizeApplicationPage)
}

export function auditApplication(data) {
  return request.put('/api/topicApplication/audit', data)
}

export function getTeacherTop10() {
  return request.get('/api/topicApplication/count/teacher')
}
