import request from '@/utils/request'

function normalizeCollege(item) {
  return {
    ...item,
    name: item.name ?? item.collegeName ?? '',
    code: item.code ?? '',
    description: item.description ?? ''
  }
}

function normalizeMajor(item) {
  return {
    ...item,
    name: item.name ?? item.majorName ?? '',
    code: item.code ?? '',
    description: item.description ?? ''
  }
}

function normalizeTopicType(item) {
  return {
    ...item,
    name: item.name ?? item.typeName ?? '',
    description: item.description ?? ''
  }
}

// 学院
export function getCollegeList(params) {
  return request.get('/api/college/list', { params }).then((res) => {
    const list = (res.data.data?.list || []).map(normalizeCollege)
    res.data.data = {
      total: res.data.data?.total || 0,
      list
    }
    return res
  })
}
export function addCollege(data) {
  return request.post('/api/college', {
    ...data,
    collegeName: data.name ?? data.collegeName
  })
}
export function updateCollege(data) {
  return request.put('/api/college', {
    ...data,
    collegeName: data.name ?? data.collegeName
  })
}
export function deleteCollege(id) {
  return request.delete(`/api/college/${id}`)
}
export function getAllColleges() {
  return request.get('/api/college/all').then((res) => {
    res.data.data = (res.data.data || []).map(normalizeCollege)
    return res
  })
}

// 专业
export function getMajorList(params) {
  return request.get('/api/major/list', {
    params: {
      ...params,
      majorName: params?.name ?? params?.majorName
    }
  }).then((res) => {
    const list = (res.data.data?.list || []).map(normalizeMajor)
    res.data.data = {
      total: res.data.data?.total || 0,
      list
    }
    return res
  })
}
export function addMajor(data) {
  return request.post('/api/major', {
    ...data,
    majorName: data.name ?? data.majorName
  })
}
export function updateMajor(data) {
  return request.put('/api/major', {
    ...data,
    majorName: data.name ?? data.majorName
  })
}
export function deleteMajor(id) {
  return request.delete(`/api/major/${id}`)
}
export function getMajorsByCollege(collegeId) {
  return request.get(`/api/major/college/${collegeId}`).then((res) => {
    res.data.data = (res.data.data || []).map(normalizeMajor)
    return res
  })
}

// 课题类型
export function getTopicTypeList(params) {
  return request.get('/api/topicType/list', { params }).then((res) => {
    const list = (res.data.data?.list || []).map(normalizeTopicType)
    res.data.data = {
      total: res.data.data?.total || 0,
      list
    }
    return res
  })
}
export function addTopicType(data) {
  return request.post('/api/topicType', {
    ...data,
    typeName: data.name ?? data.typeName
  })
}
export function updateTopicType(data) {
  return request.put('/api/topicType', {
    ...data,
    typeName: data.name ?? data.typeName
  })
}
export function deleteTopicType(id) {
  return request.delete(`/api/topicType/${id}`)
}
export function getAllTopicTypes() {
  return request.get('/api/topicType/all').then((res) => {
    res.data.data = (res.data.data || []).map(normalizeTopicType)
    return res
  })
}
