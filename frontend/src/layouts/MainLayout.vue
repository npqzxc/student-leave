<template>
  <div class="layout-container">
    <!-- 侧边栏 -->
    <aside class="sidebar" :class="{ collapsed: isCollapsed }">
      <div class="sidebar-header">
        <div class="logo">
          <el-icon :size="28" color="#fff"><Calendar /></el-icon>
        </div>
        <h1 class="title" v-show="!isCollapsed">请假系统</h1>
      </div>
      
      <el-menu
        :default-active="currentRoute"
        :collapse="isCollapsed"
        class="sidebar-menu"
        background-color="#001529"
        text-color="#ffffffb3"
        active-text-color="#409EFF"
        router
      >
        <el-menu-item index="/dashboard">
          <el-icon><House /></el-icon>
          <template #title>首页</template>
        </el-menu-item>
        
        <!-- 学生菜单 -->
        <template v-if="userStore.isStudent">
          <el-menu-item index="/leave/apply">
            <el-icon><EditPen /></el-icon>
            <template #title>请假申请</template>
          </el-menu-item>
          <el-menu-item index="/leave/my-list">
            <el-icon><List /></el-icon>
            <template #title>我的请假记录</template>
          </el-menu-item>
        </template>
        
        <!-- 教师菜单 -->
        <template v-if="userStore.isTeacher">
          <el-menu-item index="/leave/audit">
            <el-icon><Checked /></el-icon>
            <template #title>
              <div class="menu-title-with-badge">
                <span class="menu-text">请假审核</span>
                <el-badge 
                  v-if="pendingCount > 0" 
                  :value="pendingCount" 
                  class="menu-badge"
                  :max="99"
                />
              </div>
            </template>
          </el-menu-item>
        </template>
      </el-menu>
    </aside>
    
    <!-- 主内容区 -->
    <div class="main-container">
      <!-- 头部 -->
      <header class="header">
        <div class="header-left">
          <el-button 
            text 
            circle 
            @click="isCollapsed = !isCollapsed"
            class="collapse-btn"
          >
            <el-icon :size="20">
              <Fold v-if="!isCollapsed" />
              <Expand v-else />
            </el-icon>
          </el-button>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/dashboard' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="currentTitle !== '首页'">{{ currentTitle }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        
        <div class="header-right">
          <el-dropdown trigger="click">
            <div class="user-info">
              <el-avatar :size="36" class="avatar">
                {{ userStore.name?.charAt(0) || 'U' }}
              </el-avatar>
              <div class="user-detail">
                <span class="name">{{ userStore.name }}</span>
                <span class="role">{{ userStore.isStudent ? '学生' : '教师' }}</span>
              </div>
              <el-icon class="arrow"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="goProfile">
                  <el-icon><User /></el-icon>
                  个人信息
                </el-dropdown-item>
                <el-dropdown-item divided @click="handleLogout">
                  <el-icon><SwitchButton /></el-icon>
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>
      
      <!-- 内容区 -->
      <main class="content">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  House, EditPen, List, Checked, User, SwitchButton, 
  Calendar, Fold, Expand, ArrowDown 
} from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { getPendingCount } from '@/api/leave'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const isCollapsed = ref(false)
const pendingCount = ref(0)

const currentRoute = computed(() => route.path)
const currentTitle = computed(() => route.meta.title || '首页')

// 获取待审核数量
const fetchPendingCount = async () => {
  if (userStore.isTeacher) {
    try {
      const res = await getPendingCount()
      pendingCount.value = res.data || 0
    } catch (error) {
      // ignore
    }
  }
}

// 跳转个人信息
const goProfile = () => {
  router.push('/profile')
}

// 退出登录
const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await userStore.logout()
    ElMessage.success('已退出登录')
    router.push('/login')
  }).catch(() => {})
}

onMounted(() => {
  fetchPendingCount()
})

// 监听路由变化刷新待审核数量
watch(() => route.path, () => {
  fetchPendingCount()
})
</script>

<style lang="scss" scoped>
.layout-container {
  display: flex;
  min-height: 100vh;
}

.sidebar {
  width: var(--sidebar-width);
  background: #001529;
  display: flex;
  flex-direction: column;
  transition: width 0.3s ease;
  position: fixed;
  left: 0;
  top: 0;
  bottom: 0;
  z-index: 100;
  
  &.collapsed {
    width: 64px;
    
    .sidebar-header {
      padding: 20px 0;
      justify-content: center;
    }
    
    .logo {
      margin-right: 0;
    }
  }
  
  .sidebar-header {
    height: 64px;
    display: flex;
    align-items: center;
    padding: 0 20px;
    border-bottom: 1px solid rgba(255, 255, 255, 0.1);
    
    .logo {
      width: 40px;
      height: 40px;
      display: flex;
      align-items: center;
      justify-content: center;
      background: linear-gradient(135deg, #409EFF, #67C23A);
      border-radius: 10px;
      margin-right: 12px;
      flex-shrink: 0;
    }
    
    .title {
      font-size: 16px;
      font-weight: 600;
      color: #fff;
      white-space: nowrap;
    }
  }
  
  .sidebar-menu {
    flex: 1;
    border-right: none;
    
    :deep(.el-menu-item) {
      height: 50px;
      line-height: 50px;
      
      &.is-active {
        background: #409EFF !important;
        color: #fff !important;
      }
      
      &:hover {
        background: rgba(64, 158, 255, 0.2);
      }
      
      .el-menu-item__title {
        display: flex;
        align-items: center;
      }
    }
    
    .menu-title-with-badge {
      display: flex;
      align-items: center;
      justify-content: flex-start;
      gap: 8px;
      width: 100%;
      
      .menu-text {
        line-height: 1;
      }
    }
    
    .menu-badge {
      display: inline-block;
      line-height: 1;
      
      :deep(.el-badge__content) {
        position: static;
        display: inline-block;
        height: 18px;
        min-width: 18px;
        line-height: 18px;
        padding: 0 6px;
        font-size: 12px;
        border-radius: 9px;
        vertical-align: baseline;
        transform: none;
      }
      
      :deep(.el-badge__content.is-fixed) {
        position: static;
        transform: none;
      }
    }
  }
}

.main-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  margin-left: var(--sidebar-width);
  transition: margin-left 0.3s ease;
  
  .sidebar.collapsed + & {
    margin-left: 64px;
  }
}

.header {
  height: var(--header-height);
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  position: sticky;
  top: 0;
  z-index: 99;
  
  .header-left {
    display: flex;
    align-items: center;
    gap: 16px;
    
    .collapse-btn {
      color: #606266;
    }
  }
  
  .header-right {
    .user-info {
      display: flex;
      align-items: center;
      gap: 10px;
      cursor: pointer;
      padding: 6px 12px;
      border-radius: 8px;
      transition: background 0.3s;
      
      &:hover {
        background: #f5f7fa;
      }
      
      .avatar {
        background: linear-gradient(135deg, #409EFF, #67C23A);
        color: #fff;
        font-weight: 600;
      }
      
      .user-detail {
        display: flex;
        flex-direction: column;
        
        .name {
          font-size: 14px;
          font-weight: 500;
          color: #303133;
          line-height: 1.2;
        }
        
        .role {
          font-size: 12px;
          color: #909399;
        }
      }
      
      .arrow {
        color: #909399;
      }
    }
  }
}

.content {
  flex: 1;
  padding: 24px;
  background: var(--bg-color);
  overflow-y: auto;
}
</style>
