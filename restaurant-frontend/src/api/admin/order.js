import request from '../request'

// 获取订单分页列表（管理员）
export function getAdminOrderPage(params) {
  return request({
    url: '/admin/order/page',
    method: 'get',
    params
  })
}

// 更新订单状态
export function updateOrderStatus(id, status) {
  return request({
    url: `/admin/order/${id}/status`,
    method: 'put',
    data: { status }
  })
}

// 获取订单统计
export function getOrderStatistics() {
  return request({
    url: '/admin/order/statistics',
    method: 'get'
  })
}

// 仪表盘图表：状态分布 + 近 7 日订单趋势
export function getOrderChartData() {
  return request({
    url: '/admin/order/chart-data',
    method: 'get'
  })
}