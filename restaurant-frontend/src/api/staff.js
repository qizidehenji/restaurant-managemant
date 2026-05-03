import request from './request'

// 员工管理相关接口
export function getStaffList() {
    return request({ url: '/member/listStaff', method: 'get' })
}

export function addStaff(data) {
    return request({
        url: '/member/register/staff',
        method: 'post',
        data: {
            staffAccount: data.username,
            staffName: data.staffName,
            phone: data.phone,
            role: data.role,
            password: data.password,
            confirmPassword: data.password
        }
    })
}

export function deleteStaff(username) {
    return request({
        url: '/leave/staff',
        method: 'post',
        params: { username, reason: '管理员操作' }
    })
}

// 会员钱包相关接口
export const memberWalletApi = {
    // 查询会员钱包信息
    getWalletInfo(username) {
        return request({
            url: '/memberwallet/wallet',
            method: 'get',
            params: { username }
        })
    },

    // 会员充值
    recharge(data) {
        // 计算总金额 = 充值金额 + 赠款金额
        const totalAmount = parseFloat(data.amount) + parseFloat(data.bonusAmount || 0)

        return request({
            url: '/memberwallet/recharge',
            method: 'post',
            params: {
                username: data.username,
                amount: totalAmount.toString()  // 发送总金额
            }
        })
    },

    // 批量充值（管理员/收银员专用）
    batchRecharge(data) {
        // 计算每人总金额 = 充值金额 + 赠款金额
        const amountPerPerson = parseFloat(data.amount) + parseFloat(data.bonusAmount || 0)

        const batchData = {
            usernames: data.usernames,
            amount: amountPerPerson.toString()  // 发送每人总金额
        }

        return request({
            url: '/memberwallet/batchRecharge',
            method: 'post',
            data: batchData
        })
    },

    // 获取充值记录
    getRechargeRecords(params) {
        return request({
            url: '/memberwallet/recharge/records',
            method: 'post',
            data: params
        })
    }
}

// 顾客列表接口
export function getCustomerList(params) {
    return request({
        url: '/member/listCustomer',
        method: 'get',
        params
    })
}
