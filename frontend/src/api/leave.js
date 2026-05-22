import request from '@/utils/request'

// 提交请假申请
export function applyLeave(data) {
    return request({
        url: '/leave/apply',
        method: 'post',
        data
    })
}

// 获取我的请假记录
export function getMyLeaveList(params) {
    return request({
        url: '/leave/myList',
        method: 'get',
        params
    })
}

// 获取所有请假记录（教师用）
export function getAllLeaveList(params) {
    return request({
        url: '/leave/list',
        method: 'get',
        params
    })
}

// 审核请假
export function auditLeave(data) {
    return request({
        url: '/leave/audit',
        method: 'put',
        data
    })
}

// 获取请假详情
export function getLeaveDetail(id) {
    return request({
        url: `/leave/${id}`,
        method: 'get'
    })
}

// 获取待审核数量
export function getPendingCount() {
    return request({
        url: '/leave/pendingCount',
        method: 'get'
    })
}
