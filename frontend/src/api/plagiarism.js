import request from '@/utils/request'

function normalizeCheck(item) {
  return {
    ...item,
    title: item.title ?? item.fileName ?? '',
    similarity: item.similarity ?? item.similarityRate ?? 0,
    similarityRate: item.similarityRate ?? item.similarity ?? 0,
    description: item.description ?? item.reportPath ?? '',
    reportPath: item.reportPath ?? item.description ?? '',
    suggestion: item.suggestion ?? ''
  }
}

function normalizeCheckPage(res) {
  const list = (res.data.data?.list || []).map(normalizeCheck)
  res.data.data = {
    total: res.data.data?.total || 0,
    list
  }
  return res
}

export function addPlagiarismCheck(data) {
  return request.post('/api/plagiarism', {
    ...data,
    similarityRate: data.similarity ?? data.similarityRate,
    reportPath: data.description ?? data.reportPath
  })
}

export function updatePlagiarismCheck(data) {
  return request.put('/api/plagiarism', {
    ...data,
    similarityRate: data.similarity ?? data.similarityRate,
    reportPath: data.description ?? data.reportPath
  })
}

export function deletePlagiarismCheck(id) {
  return request.delete(`/api/plagiarism/${id}`)
}

export function getMyChecks(params) {
  return request.get('/api/plagiarism/my', { params }).then(normalizeCheckPage)
}

export function getCheckList(params) {
  return request.get('/api/plagiarism/list', { params }).then(normalizeCheckPage)
}

export function getCheckCountByStatus() {
  return request.get('/api/plagiarism/count/status')
}
