import request from '@/utils/request'

// 登录
export function login(data) {
    return request({
        url: '/auth/login',
        method: 'post',
        data
    })
}

// 退出登录
export function logout() {
    return request({
        url: '/auth/logout',
        method: 'post'
    })
}

// 获取用户信息
export function getUserInfo() {
    return request({
        url: '/user/info',
        method: 'get'
    })
}

// 更新用户信息
export function updateUserInfo(data) {
    return request({
        url: '/user/info',
        method: 'put',
        data
    })
}

// 修改密码
export function updatePassword(data) {
    return request({
        url: '/user/password',
        method: 'put',
        data
    })
}
