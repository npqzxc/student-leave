<template>
  <div class="dashboard-container">
    <!-- 欢迎卡片 -->
    <div class="welcome-card">
      <div class="welcome-content">
        <div class="welcome-text">
          <h2>{{ greeting }}，{{ userStore.name }}！</h2>
          <p>欢迎使用学生请假管理系统</p>
        </div>
        <div class="welcome-illustration">
          <el-icon :size="80" color="rgba(255,255,255,0.8)"><Calendar /></el-icon>
        </div>
      </div>
    </div>
    
    <!-- 统计卡片 -->
    <div class="stats-row">
      <div class="stat-card" v-for="stat in stats" :key="stat.label">
        <div class="stat-icon" :style="{ background: stat.gradient }">
          <el-icon :size="24"><component :is="stat.icon" /></el-icon>
        </div>
        <div class="stat-info">
          <span class="value">{{ stat.value }}</span>
          <span class="label">{{ stat.label }}</span>
        </div>
      </div>
    </div>
    
    <!-- 快捷操作 -->
    <div class="card">
      <div class="card-header">
        <span class="title">快捷操作</span>
      </div>
      <div class="quick-actions">
        <template v-if="userStore.isStudent">
          <div class="action-item" @click="$router.push('/leave/apply')">
            <div class="action-icon" style="background: linear-gradient(135deg, #409EFF, #79bbff)">
              <el-icon :size="28"><EditPen /></el-icon>
            </div>
            <span class="action-text">发起请假申请</span>
          </div>
          <div class="action-item" @click="$router.push('/leave/my-list')">
            <div class="action-icon" style="background: linear-gradient(135deg, #67C23A, #95d475)">
              <el-icon :size="28"><List /></el-icon>
            </div>
            <span class="action-text">查看请假记录</span>
          </div>
        </template>
        <template v-if="userStore.isTeacher">
          <div class="action-item" @click="$router.push('/leave/audit')">
            <div class="action-icon" style="background: linear-gradient(135deg, #E6A23C, #f3d19e)">
              <el-icon :size="28"><Checked /></el-icon>
            </div>
            <span class="action-text">审核请假申请</span>
          </div>
        </template>
        <div class="action-item" @click="$router.push('/profile')">
          <div class="action-icon" style="background: linear-gradient(135deg, #909399, #c8c9cc)">
            <el-icon :size="28"><User /></el-icon>
          </div>
          <span class="action-text">个人信息设置</span>
        </div>
      </div>
    </div>
    
    <!-- 最近记录 -->
    <div class="card">
      <div class="card-header">
        <span class="title">最近请假记录</span>
        <el-button text type="primary" @click="goToList">查看更多</el-button>
      </div>
      <el-table :data="recentLeaves" style="width: 100%" v-loading="loading">
        <el-table-column prop="createTime" label="申请时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="studentName" label="学生姓名" width="120" v-if="userStore.isTeacher" />
        <el-table-column prop="leaveType" label="请假类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getLeaveTypeTag(row.leaveType)" size="small">
              {{ getLeaveTypeName(row.leaveType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="请假时间">
          <template #default="{ row }">
            {{ formatDate(row.startTime) }} ~ {{ formatDate(row.endTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTag(row.status)" size="small">
              {{ getStatusName(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!loading && recentLeaves.length === 0" description="暂无请假记录" />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Calendar, EditPen, List, Checked, User, Clock, Document, Warning } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { getMyLeaveList, getAllLeaveList, getPendingCount } from '@/api/leave'
import dayjs from 'dayjs'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const recentLeaves = ref([])
const pendingCount = ref(0)
const approvedCount = ref(0)
const rejectedCount = ref(0)

// 问候语
const greeting = computed(() => {
  const hour = new Date().getHours()
  if (hour < 6) return '凌晨好'
  if (hour < 9) return '早上好'
  if (hour < 12) return '上午好'
  if (hour < 14) return '中午好'
  if (hour < 17) return '下午好'
  if (hour < 19) return '傍晚好'
  return '晚上好'
})

// 统计数据
const stats = computed(() => {
  if (userStore.isStudent) {
    return [
      { 
        label: '待审核', 
        value: pendingCount.value, 
        icon: Clock, 
        gradient: 'linear-gradient(135deg, #E6A23C, #f3d19e)' 
      },
      { 
        label: '已通过', 
        value: approvedCount.value, 
        icon: Checked, 
        gradient: 'linear-gradient(135deg, #67C23A, #95d475)' 
      },
      { 
        label: '已驳回', 
        value: rejectedCount.value, 
        icon: Warning, 
        gradient: 'linear-gradient(135deg, #F56C6C, #fab6b6)' 
      },
      { 
        label: '申请总数', 
        value: recentLeaves.value.length, 
        icon: Document, 
        gradient: 'linear-gradient(135deg, #409EFF, #79bbff)' 
      }
    ]
  } else {
    return [
      { 
        label: '待审核', 
        value: pendingCount.value, 
        icon: Clock, 
        gradient: 'linear-gradient(135deg, #E6A23C, #f3d19e)' 
      },
      { 
        label: '已审核', 
        value: approvedCount.value + rejectedCount.value, 
        icon: Checked, 
        gradient: 'linear-gradient(135deg, #67C23A, #95d475)' 
      }
    ]
  }
})

// 格式化日期
const formatDate = (date) => {
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

// 获取请假类型名称
const getLeaveTypeName = (type) => {
  const map = { sick: '病假', personal: '事假', other: '其他' }
  return map[type] || type
}

// 获取请假类型标签样式
const getLeaveTypeTag = (type) => {
  const map = { sick: 'danger', personal: 'warning', other: 'info' }
  return map[type] || 'info'
}

// 获取状态名称
const getStatusName = (status) => {
  const map = { '0': '待审核', '1': '已通过', '2': '已驳回' }
  return map[status] || status
}

// 获取状态标签样式
const getStatusTag = (status) => {
  const map = { '0': 'warning', '1': 'success', '2': 'danger' }
  return map[status] || 'info'
}

// 跳转到列表页
const goToList = () => {
  if (userStore.isStudent) {
    router.push('/leave/my-list')
  } else {
    router.push('/leave/audit')
  }
}

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    let res
    if (userStore.isStudent) {
      res = await getMyLeaveList({ pageNum: 1, pageSize: 5 })
    } else {
      res = await getAllLeaveList({ pageNum: 1, pageSize: 5 })
    }
    recentLeaves.value = res.rows || []
    
    // 统计各状态数量
    pendingCount.value = recentLeaves.value.filter(item => item.status === '0').length
    approvedCount.value = recentLeaves.value.filter(item => item.status === '1').length
    rejectedCount.value = recentLeaves.value.filter(item => item.status === '2').length
    
    // 教师获取待审核总数
    if (userStore.isTeacher) {
      const countRes = await getPendingCount()
      pendingCount.value = countRes.data || 0
    }
  } catch (error) {
    console.error('加载数据失败', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
.dashboard-container {
  max-width: 1200px;
  margin: 0 auto;
}

.welcome-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: var(--radius-lg);
  padding: 30px;
  margin-bottom: 24px;
  color: #fff;
  overflow: hidden;
  position: relative;
  
  .welcome-content {
    display: flex;
    align-items: center;
    justify-content: space-between;
  }
  
  .welcome-text {
    h2 {
      font-size: 24px;
      font-weight: 600;
      margin-bottom: 8px;
    }
    
    p {
      font-size: 14px;
      opacity: 0.9;
    }
  }
  
  .welcome-illustration {
    opacity: 0.8;
  }
}

.stats-row {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  margin-bottom: 24px;
}

.stat-card {
  background: var(--bg-light);
  border-radius: var(--radius-md);
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: var(--shadow-sm);
  transition: all 0.3s ease;
  
  &:hover {
    transform: translateY(-2px);
    box-shadow: var(--shadow-md);
  }
  
  .stat-icon {
    width: 56px;
    height: 56px;
    border-radius: var(--radius-md);
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
  }
  
  .stat-info {
    display: flex;
    flex-direction: column;
    
    .value {
      font-size: 28px;
      font-weight: 700;
      color: var(--text-primary);
      line-height: 1;
    }
    
    .label {
      font-size: 14px;
      color: var(--text-secondary);
      margin-top: 4px;
    }
  }
}

.quick-actions {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
  gap: 20px;
}

.action-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 24px 16px;
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid var(--border-light);
  
  &:hover {
    transform: translateY(-4px);
    box-shadow: var(--shadow-md);
    border-color: transparent;
  }
  
  .action-icon {
    width: 64px;
    height: 64px;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
    margin-bottom: 12px;
  }
  
  .action-text {
    font-size: 14px;
    font-weight: 500;
    color: var(--text-primary);
  }
}
</style>
