import request from './request'

export function getWalletInfo() {
  return request({
    url: '/user/wallet',
    method: 'get'
  })
}

export function rechargeWallet(amount) {
  return request({
    url: '/user/wallet/recharge',
    method: 'post',
    data: { amount }
  })
}
