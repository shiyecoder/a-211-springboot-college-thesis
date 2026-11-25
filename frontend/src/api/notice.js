import request from '@/utils/request'

function normalizeNotice(item) {
  return {
    ...item,
    publisherName: item.publisherName ?? item.realName ?? '',
    content: item.content ?? ''
  }
}

function normalizeNoticePage(res) {
  const list = (res.data.data?.list || []).map(normalizeNotice)
  res.data.data = {
    total: res.data.data?.total || 0,
    list
  }
  return res
}

export function getNoticeList(params) {
  return request.get('/api/notice/list', { params }).then(normalizeNoticePage)
}

export function addNotice(data) {
  return request.post('/api/notice', data)
}

export function updateNotice(data) {
  return request.put('/api/notice', data)
}

export function deleteNotice(id) {
  return request.delete(`/api/notice/${id}`)
}
