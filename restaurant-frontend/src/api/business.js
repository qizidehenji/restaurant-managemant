import request from './request'

export function getBusinessStatus() {
  return request({ url: '/business/status', method: 'get' })
}

export function openBusiness() {
  return request({ url: '/business/open', method: 'post' })
}

export function closeBusiness() {
  return request({ url: '/business/close', method: 'post' })
}

export function extendBusiness(delayUntil) {
  return request({
    url: '/business/delay',
    method: 'post',
    data: { delayUntil }
  })
}

export function resetBusinessAuto() {
  return request({ url: '/business/reset-auto', method: 'post' })
}
