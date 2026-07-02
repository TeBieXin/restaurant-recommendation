import request from './request'

export function submitFeedback(data) {
  return request({
    url: '/user/feedback',
    method: 'post',
    data
  })
}

export function getMyFeedbackPage(params) {
  return request({
    url: '/user/feedback/page',
    method: 'get',
    params
  })
}
