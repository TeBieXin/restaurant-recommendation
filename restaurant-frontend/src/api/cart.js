import request from './request'

// 获取购物车列表
export function getCartList() {
  return request({
    url: '/user/cart/list',
    method: 'get'
  })
}

// 添加到购物车
export function addToCart(data) {
  return request({
    url: '/user/cart/add',
    method: 'post',
    data
  })
}

// 更新购物车数量
export function updateCartQuantity(id, quantity) {
  return request({
    url: `/user/cart/${id}`,
    method: 'put',
    data: { quantity }
  })
}

// 删除购物车项
export function removeFromCart(id) {
  return request({
    url: `/user/cart/${id}`,
    method: 'delete'
  })
}

// 清空购物车
export function clearCart() {
  return request({
    url: '/user/cart/clear',
    method: 'delete'
  })
}