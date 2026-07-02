import request from '../request'

// 获取菜品分页列表（管理员）
export function getAdminDishPage(params) {
  return request({
    url: '/admin/dish/page',
    method: 'get',
    params
  })
}

// 添加菜品
export function addDish(data) {
  return request({
    url: '/admin/dish',
    method: 'post',
    data
  })
}

// 更新菜品
export function updateDish(id, data) {
  return request({
    url: `/admin/dish/${id}`,
    method: 'put',
    data
  })
}

// 删除菜品
export function deleteDish(id) {
  return request({
    url: `/admin/dish/${id}`,
    method: 'delete'
  })
}

// 更新菜品状态
export function updateDishStatus(id, status) {
  return request({
    url: `/admin/dish/${id}/status`,
    method: 'put',
    data: { status }
  })
}

// 获取菜品统计
export function getDishStatistics() {
  return request({
    url: '/admin/dish/statistics',
    method: 'get'
  })
}