import request from '../request'

export function getSystemSettings() {
  return request({
    url: '/admin/system-setting/list',
    method: 'get'
  })
}

export function saveSystemSetting(data) {
  return request({
    url: '/admin/system-setting/save',
    method: 'put',
    data
  })
}
