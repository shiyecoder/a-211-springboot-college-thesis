import request from '@/utils/request'

function normalizeMenu(menu) {
  if (!menu) {
    return menu
  }

  return {
    ...menu,
    name: menu.name || menu.menuName || '',
    children: Array.isArray(menu.children) ? menu.children.map(normalizeMenu) : []
  }
}

function normalizeMenuResponse(response) {
  const menus = response?.data?.data
  if (!Array.isArray(menus)) {
    return response
  }

  return {
    ...response,
    data: {
      ...response.data,
      data: menus.map(normalizeMenu)
    }
  }
}

export function getMenuList() {
  return request.get('/api/menu/list').then(normalizeMenuResponse)
}

export function addMenu(data) {
  return request.post('/api/menu', data)
}

export function updateMenu(data) {
  return request.put('/api/menu', data)
}

export function deleteMenu(id) {
  return request.delete(`/api/menu/${id}`)
}

export function getRoleMenus(roleId) {
  return request.get(`/api/menu/role/${roleId}`).then(normalizeMenuResponse)
}

export function getCurrentMenus() {
  return request.get('/api/menu/current').then(normalizeMenuResponse)
}
