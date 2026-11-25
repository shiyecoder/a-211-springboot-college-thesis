import request from '@/utils/request'

function normalizeRole(item) {
  return {
    ...item,
    roleCode: item.roleCode ?? item.roleKey ?? '',
    roleKey: item.roleKey ?? item.roleCode ?? '',
    description: item.description ?? ''
  }
}

export function getRoleList(params) {
  return request.get('/api/role/list', { params }).then((res) => {
    const allRoles = (Array.isArray(res.data.data) ? res.data.data : []).map(normalizeRole)
    const keyword = params?.roleName?.trim()
    const filteredRoles = keyword
      ? allRoles.filter((item) => item.roleName?.includes(keyword))
      : allRoles
    const pageNum = Number(params?.pageNum || 1)
    const pageSize = Number(params?.pageSize || 10)
    const start = (pageNum - 1) * pageSize

    res.data.data = {
      total: filteredRoles.length,
      list: filteredRoles.slice(start, start + pageSize)
    }

    return res
  })
}

export function addRole(data) {
  return request.post('/api/role', {
    ...data,
    roleKey: data.roleKey ?? data.roleCode
  })
}

export function updateRole(data) {
  return request.put('/api/role', {
    ...data,
    roleKey: data.roleKey ?? data.roleCode
  })
}

export function deleteRole(id) {
  return request.delete(`/api/role/${id}`)
}

export function assignMenus(data) {
  return request.post('/api/role/assignMenus', data)
}

export function getRoleMenus(roleId) {
  return request.get(`/api/role/menus/${roleId}`)
}
