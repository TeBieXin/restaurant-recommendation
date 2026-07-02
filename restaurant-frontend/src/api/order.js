import request from './request'

// 获取订单分页列表
export function getOrderPage(params) {
  return request({
    url: '/user/order/page',
    method: 'get',
    params
  })
}

// 获取订单详情
export function getOrderById(id) {
  return request({
    url: `/user/order/${id}`,
    method: 'get'
  })
}

// 创建订单
export function createOrder(data) {
  return request({
    url: '/user/order',
    method: 'post',
    data
  })
}

// 取消订单
export function cancelOrder(id) {
  return request({
    url: `/user/order/${id}/cancel`,
    method: 'put'
  })
}

// 支付订单
export function payOrder(id) {
    return request({
      url: `/user/order/${id}/pay`,
      method: 'put'
    })
  }
  
  // 确认收货
  export function confirmOrder(id) {
    return request({
      url: `/user/order/${id}/confirm`,
      method: 'put'
    })
  }