import request from '../request'

export function getAdminFeedbackPage(params) {
  return request({
    url: '/admin/feedback/page',
    method: 'get',
    params
  })
}

export function handleFeedback(id, data) {
  return request({
    url: `/admin/feedback/${id}/handle`,
    method: 'put',
    data
  })
}
