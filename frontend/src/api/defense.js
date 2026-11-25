import request from '@/utils/request'

function normalizeDefenseGroup(item) {
  return {
    ...item,
    location: item.location ?? item.defenseLocation ?? '',
    defenseTime: item.defenseTime ?? item.defenseDate ?? '',
    teacherNamesDisplay: item.teacherNames ?? item.memberNames ?? item.teacherIds ?? '',
    memberIds: item.memberIds ?? (item.teacherIds ? String(item.teacherIds).split(',').filter(Boolean).map((id) => Number(id)) : [])
  }
}

function normalizeDefenseRecord(item) {
  return {
    ...item,
    groupId: item.groupId ?? item.defenseGroupId,
    defenseTime: item.defenseTime ?? item.defenseDate ?? '',
    status: item.status ?? (item.score != null ? 1 : 0)
  }
}

// 答辩分组
export function getDefenseGroupList(params) {
  return request.get('/api/defense/group/list', { params }).then((res) => {
    const list = (res.data.data?.list || []).map(normalizeDefenseGroup)
    res.data.data = {
      total: res.data.data?.total || 0,
      list
    }
    return res
  })
}
export function addDefenseGroup(data) {
  return request.post('/api/defense/group', {
    ...data,
    defenseDate: data.defenseTime ?? data.defenseDate,
    defenseLocation: data.location ?? data.defenseLocation,
    teacherIds: Array.isArray(data.memberIds) ? data.memberIds.join(',') : data.teacherIds
  })
}
export function updateDefenseGroup(data) {
  return request.put('/api/defense/group', {
    ...data,
    defenseDate: data.defenseTime ?? data.defenseDate,
    defenseLocation: data.location ?? data.defenseLocation,
    teacherIds: Array.isArray(data.memberIds) ? data.memberIds.join(',') : data.teacherIds
  })
}
export function deleteDefenseGroup(id) {
  return request.delete(`/api/defense/group/${id}`)
}

// 答辩记录
export function getDefenseRecordList(params) {
  return request.get('/api/defense/record/list', { params }).then((res) => {
    const list = (res.data.data?.list || []).map(normalizeDefenseRecord)
    res.data.data = {
      total: res.data.data?.total || 0,
      list
    }
    return res
  })
}
export function addDefenseRecord(data) {
  return request.post('/api/defense/record', {
    ...data,
    defenseGroupId: data.groupId ?? data.defenseGroupId,
    status: data.score != null ? 1 : 0
  })
}
export function updateDefenseRecord(data) {
  return request.put('/api/defense/record', {
    ...data,
    defenseGroupId: data.groupId ?? data.defenseGroupId,
    status: data.score != null ? 1 : 0
  })
}
export function deleteDefenseRecord(id) {
  return request.delete(`/api/defense/record/${id}`)
}
export function getMyRecords(params) {
  return request.get('/api/defense/record/my', { params }).then((res) => {
    const record = res.data.data ? normalizeDefenseRecord(res.data.data) : null
    res.data.data = {
      total: record ? 1 : 0,
      list: record ? [record] : []
    }
    return res
  })
}
export function getRecordCountByScore() {
  return request.get('/api/defense/record/count/score')
}
