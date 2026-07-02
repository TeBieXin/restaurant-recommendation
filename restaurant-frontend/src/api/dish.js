import request from './request'

// 获取菜品分页列表
export function getDishPage(params) {
  return request({
    url: '/dish/page',
    method: 'get',
    params
  })
}

// 获取菜品详情
export function getDishById(id) {
  return request({
    url: `/dish/${id}`,
    method: 'get'
  })
}

// 获取推荐菜品
export function getRecommendations() {
    return request({
      url: '/dish/recommend',
      method: 'get'
    })
  }