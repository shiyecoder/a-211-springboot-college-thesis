import request from '@/utils/request'

function normalizeDocument(item) {
  return {
    ...item,
    originalName: item.originalName ?? item.fileName ?? '',
    uploaderName: item.uploaderName ?? item.studentName ?? '',
    uploadTime: item.uploadTime ?? item.createTime ?? '',
    fileName: item.filePath ?? item.fileName ?? ''
  }
}

function normalizeDocumentPage(res) {
  const list = (res.data.data?.list || []).map(normalizeDocument)
  res.data.data = {
    total: res.data.data?.total || 0,
    list
  }
  return res
}

export function uploadDocument(data) {
  return request.post('/api/file/uploadDocument', data, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export function getMyDocuments(params) {
  return request.get('/api/file/document/my', { params }).then(normalizeDocumentPage)
}

export function getDocumentList(params) {
  return request.get('/api/file/document/list', { params }).then(normalizeDocumentPage)
}

export function deleteDocument(id) {
  return request.delete(`/api/file/document/${id}`)
}

export function getDocumentCountByMonth() {
  return request.get('/api/file/document/count/month')
}

export function getDocumentCountByDocType() {
  return request.get('/api/file/document/count/docType')
}

export function downloadFile(fileName) {
  return `/api/file/download/${encodeURI(fileName)}`
}

export function previewFile(fileName) {
  return `/api/file/preview/${encodeURI(fileName)}`
}
