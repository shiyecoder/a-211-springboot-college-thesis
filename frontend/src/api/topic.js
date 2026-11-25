import request from '@/utils/request'

function normalizeTopic(item) {
  return {
    ...item,
    name: item.name ?? item.title ?? '',
    title: item.title ?? item.name ?? '',
    typeId: item.typeId ?? item.topicTypeId,
    topicTypeId: item.topicTypeId ?? item.typeId,
    requirement: item.requirement ?? item.requirements ?? '',
    requirements: item.requirements ?? item.requirement ?? '',
    source: item.source ?? '',
    rejectReason: item.rejectReason ?? item.auditOpinion ?? '',
    auditOpinion: item.auditOpinion ?? item.rejectReason ?? ''
  }
}

function normalizeTopicPageResponse(res) {
  const list = (res.data.data?.list || []).map(normalizeTopic)
  res.data.data = {
    total: res.data.data?.total || 0,
    list
  }
  return res
}

export function getTopicList(params) {
  return request.get('/api/topic/list', {
    params: {
      ...params,
      title: params?.name ?? params?.title,
      topicTypeId: params?.typeId ?? params?.topicTypeId
    }
  }).then(normalizeTopicPageResponse)
}

export function addTopic(data) {
  return request.post('/api/topic', {
    ...data,
    title: data.name ?? data.title,
    topicTypeId: data.typeId ?? data.topicTypeId,
    requirements: data.requirement ?? data.requirements
  })
}

export function updateTopic(data) {
  return request.put('/api/topic', {
    ...data,
    title: data.name ?? data.title,
    topicTypeId: data.typeId ?? data.topicTypeId,
    requirements: data.requirement ?? data.requirements
  })
}

export function deleteTopic(id) {
  return request.delete(`/api/topic/${id}`)
}

export function getAvailableTopics(params) {
  return request.get('/api/topic/available', {
    params: {
      ...params,
      title: params?.name ?? params?.title,
      topicTypeId: params?.typeId ?? params?.topicTypeId
    }
  }).then(normalizeTopicPageResponse)
}

export function getMyTopics(params) {
  return request.get('/api/topic/my', {
    params: {
      ...params,
      title: params?.name ?? params?.title,
      topicTypeId: params?.typeId ?? params?.topicTypeId
    }
  }).then(normalizeTopicPageResponse)
}

export function auditTopic(data) {
  return request.put('/api/topic/audit', {
    ...data,
    auditOpinion: data.auditOpinion ?? data.rejectReason ?? ''
  })
}

export function getTopicCountByType() {
  return request.get('/api/topic/count/type')
}

export function getTopicCountByCollege() {
  return request.get('/api/topic/count/college')
}
