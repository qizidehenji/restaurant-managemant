import request from './request'

export function createOrder(tableNo, dishList) {
  return request({ url: '/order/create', method: 'post', data: { tableNo, dishList } })
}

export function payOrder(tableNo, payType, username) {
  return request({
    url: '/order/pay',
    method: 'post',
    params: { tableNo, payType, username }
  })
}

export function getOrderList() {
  return request({ url: '/order/list', method: 'get' })
}

export function getMyOrderList() {
  return request({ url: '/order/my', method: 'get' })
}

export function getOrderItemList(orderNo) {
  return request({ url: '/orderitem/list', method: 'get', params: { orderNo } })
}

