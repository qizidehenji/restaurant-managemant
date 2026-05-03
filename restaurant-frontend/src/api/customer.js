import request from './request'

export function getCustomerList(params) {
    return request({
        url: '/member/listCustomer',
        method: 'get',
        params: params || {}
    })
}

export function addCustomer(data) {
    return request({
        url: '/member/register/customer',
        method: 'post',
        data: {
            customerName: data.customerName,
            phone: data.phone,
            password: data.password,
            confirmPassword: data.password,
            levelId: data.levelId || 1
        }
    })
}

export function deleteCustomer(username) {
    return request({
        url: '/leave/customer',
        method: 'post',
        params: { username, reason: '管理员操作' }
    })
}
