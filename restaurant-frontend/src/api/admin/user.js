import request from '../request'

export function getAdminUserPage(params) {
  return request({
    url: '/admin/user/page',
    method: 'get',
    params
  })
}

export function updateUserStatus(id, status) {
  return request({
    url: `/admin/user/${id}/status`,
    method: 'put',
    data: { status }
  })
}

export function resetUserPassword(id, newPassword) {
  return request({
    url: `/admin/user/${id}/reset-password`,
    method: 'put',
    data: { newPassword }
  })
}
