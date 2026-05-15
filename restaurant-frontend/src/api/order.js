import request from './request'

export function createOrder(tableNo, dishList, remark = '') {
  return request({
    url: '/order/create',
    method: 'post',
    data: { tableNo, dishList, remark }
  })
}

export function payOrder(tableNo, payType, username) {
  return request({
    url: '/order/pay',
    method: 'post',
    params: { tableNo, payType, username }
  })
}

export function getOrderList(tableNo) {
  return request({ url: '/order/list', method: 'get', params: tableNo ? { tableNo } : {} })
}

export function getMyOrderList() {
  return request({ url: '/order/my', method: 'get' })
}

export function getOrderItemList(orderNo) {
  return request({ url: '/orderitem/list', method: 'get', params: { orderNo } })
}

export function remindOrder(orderNo) {
  return request({ url: '/order/remind', method: 'post', params: { orderNo } })
}

export function getReminderList() {
  return request({ url: '/order/reminders', method: 'get' })
}

export const getOrderReminders = getReminderList

export function clearOrderReminder(orderNo) {
  return request({ url: '/order/clearRemind', method: 'post', params: { orderNo } })
}
