import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
    {
        path: '/login',
        name: 'Login',
        component: () => import('@/views/Login.vue'),
        meta: { title: '登录', requiresAuth: false }
    },
    {
        path: '/',
        component: () => import('@/layouts/MainLayout.vue'),
        meta: { requiresAuth: true },
        children: [
            {
                path: '',
                redirect: '/dashboard'
            },
            {
                path: 'dashboard',
                name: 'Dashboard',
                component: () => import('@/views/Dashboard.vue'),
                meta: { title: '首页' }
            },
            // 学生端路由
            {
                path: 'leave/apply',
                name: 'LeaveApply',
                component: () => import('@/views/student/LeaveApply.vue'),
                meta: { title: '请假申请', userType: 'student' }
            },
            {
                path: 'leave/my-list',
                name: 'MyLeaveList',
                component: () => import('@/views/student/MyLeaveList.vue'),
                meta: { title: '我的请假记录', userType: 'student' }
            },
            // 教师端路由
            {
                path: 'leave/audit',
                name: 'LeaveAudit',
                component: () => import('@/views/teacher/LeaveAudit.vue'),
                meta: { title: '请假审核', userType: 'teacher' }
            },
            // 公共路由
            {
                path: 'profile',
                name: 'Profile',
                component: () => import('@/views/Profile.vue'),
                meta: { title: '个人信息' }
            }
        ]
    },
    {
        path: '/:pathMatch(.*)*',
        name: 'NotFound',
        component: () => import('@/views/NotFound.vue'),
        meta: { title: '页面不存在', requiresAuth: false }
    }
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
    // 设置页面标题
    document.title = to.meta.title ? `${to.meta.title} - 学生请假管理系统` : '学生请假管理系统'

    const userStore = useUserStore()
    const requiresAuth = to.meta.requiresAuth !== false

    if (requiresAuth && !userStore.isLoggedIn) {
        // 需要登录但未登录
        next({ name: 'Login', query: { redirect: to.fullPath } })
    } else if (to.name === 'Login' && userStore.isLoggedIn) {
        // 已登录访问登录页
        next({ name: 'Dashboard' })
    } else if (to.meta.userType && to.meta.userType !== userStore.userType) {
        // 用户类型不匹配
        next({ name: 'Dashboard' })
    } else {
        next()
    }
})

export default router
