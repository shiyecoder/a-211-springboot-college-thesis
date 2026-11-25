import request from '@/utils/request'

export function getUserList(params) {
  return request.get('/api/user/list', {
    params: {
      ...params,
      realName: params?.realName ?? params?.username
    }
  })
}

export function addUser(data) {
  return request.post('/api/user', data)
}

export function updateUser(data) {
  return request.put('/api/user', data)
}

export function deleteUser(id) {
  return request.delete(`/api/user/${id}`)
}

export function updatePassword(data) {
  return request.put('/api/user/password', data)
}

export function updateAvatar(data) {
  return request.put('/api/user/avatar', data)
}

export function updateProfile(data) {
  return request.put('/api/user/profile', data)
}

export function getTeacherList() {
  return request.get('/api/user/teachers')
}

export function getUserCountByCollege() {
  return request.get('/api/user/count/college')
}
