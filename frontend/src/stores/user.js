import { defineStore } from 'pinia'
import { login, logout, getUserInfo } from '@/api/auth'

export const useUserStore = defineStore('user', {
    state: () => ({
        token: '',
        userId: null,
        username: '',
        name: '',
        userType: '', // student 或 teacher
        avatar: ''
    }),

    getters: {
        isLoggedIn: (state) => !!state.token,
        isStudent: (state) => state.userType === 'student',
        isTeacher: (state) => state.userType === 'teacher'
    },

    actions: {
        // 登录
        async login(loginData) {
            try {
                const res = await login(loginData)
                if (res.code === 200) {
                    const { token, userId, username, name, userType, avatar } = res.data
                    this.token = token
                    this.userId = userId
                    this.username = username
                    this.name = name
                    this.userType = userType
                    this.avatar = avatar
                    return { success: true }
                }
                return { success: false, message: res.msg }
            } catch (error) {
                return { success: false, message: error.message || '登录失败' }
            }
        },

        // 获取用户信息
        async fetchUserInfo() {
            try {
                const res = await getUserInfo()
                if (res.code === 200) {
                    const { id, username, name, userType, avatar, gender, className, phone, email } = res.data
                    this.userId = id
                    this.username = username
                    this.name = name
                    this.userType = userType
                    this.avatar = avatar
                    return res.data
                }
                return null
            } catch (error) {
                return null
            }
        },

        // 退出登录
        async logout() {
            try {
                await logout()
            } finally {
                this.resetState()
            }
        },

        // 重置状态
        resetState() {
            this.token = ''
            this.userId = null
            this.username = ''
            this.name = ''
            this.userType = ''
            this.avatar = ''
        }
    },

    persist: {
        key: 'leave-user',
        storage: localStorage,
        paths: ['token', 'userId', 'username', 'name', 'userType', 'avatar']
    }
})
