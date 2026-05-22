<template>
  <div class="login-container">
    <div class="login-bg">
      <div class="bg-shapes">
        <div class="shape shape-1"></div>
        <div class="shape shape-2"></div>
        <div class="shape shape-3"></div>
      </div>
    </div>
    
    <div class="login-card">
      <div class="login-header">
        <div class="logo">
          <el-icon :size="40" color="#409EFF"><Calendar /></el-icon>
        </div>
        <h1 class="title">学生请假管理系统</h1>
        <p class="subtitle">Student Leave Management System</p>
      </div>
      
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        class="login-form"
        size="large"
      >
        <el-form-item prop="userType">
          <el-radio-group v-model="form.userType" class="user-type-group">
            <el-radio-button value="student">
              <el-icon><User /></el-icon>
              学生登录
            </el-radio-button>
            <el-radio-button value="teacher">
              <el-icon><UserFilled /></el-icon>
              教师登录
            </el-radio-button>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item prop="username">
          <el-input
            v-model="form.username"
            :placeholder="form.userType === 'student' ? '请输入学号' : '请输入工号'"
            :prefix-icon="User"
            clearable
          />
        </el-form-item>
        
        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="请输入密码"
            :prefix-icon="Lock"
            show-password
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        
        <el-form-item>
          <el-button
            type="primary"
            class="login-btn"
            :loading="loading"
            @click="handleLogin"
          >
            <span>{{ loading ? '登录中...' : '登 录' }}</span>
          </el-button>
        </el-form-item>
      </el-form>
      
      <div class="login-footer">
        <p class="demo-tip">
          演示账号：学生 <code>2024001</code> / 教师 <code>T001</code>，密码均为 <code>123456</code>
        </p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, Calendar, UserFilled } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  username: '',
  password: '',
  userType: 'student'
})

const rules = {
  username: [
    { required: true, message: '请输入账号', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  userType: [
    { required: true, message: '请选择用户类型', trigger: 'change' }
  ]
}

const handleLogin = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    loading.value = true
    try {
      const result = await userStore.login(form)
      if (result.success) {
        ElMessage.success('登录成功')
        const redirect = route.query.redirect || '/dashboard'
        router.push(redirect)
      } else {
        ElMessage.error(result.message || '登录失败')
      }
    } finally {
      loading.value = false
    }
  })
}
</script>

<style lang="scss" scoped>
.login-container {
  width: 100%;
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

.login-bg {
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  z-index: 0;
  
  .bg-shapes {
    position: absolute;
    inset: 0;
    overflow: hidden;
    
    .shape {
      position: absolute;
      border-radius: 50%;
      opacity: 0.1;
      animation: float 15s infinite ease-in-out;
      
      &-1 {
        width: 400px;
        height: 400px;
        background: #fff;
        top: -100px;
        left: -100px;
        animation-delay: 0s;
      }
      
      &-2 {
        width: 300px;
        height: 300px;
        background: #fff;
        bottom: -50px;
        right: -50px;
        animation-delay: -5s;
      }
      
      &-3 {
        width: 200px;
        height: 200px;
        background: #fff;
        top: 50%;
        left: 50%;
        transform: translate(-50%, -50%);
        animation-delay: -10s;
      }
    }
  }
}

@keyframes float {
  0%, 100% {
    transform: translateY(0) scale(1);
  }
  50% {
    transform: translateY(-30px) scale(1.05);
  }
}

.login-card {
  position: relative;
  z-index: 1;
  width: 420px;
  padding: 40px;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 20px;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25);
  backdrop-filter: blur(10px);
}

.login-header {
  text-align: center;
  margin-bottom: 30px;
  
  .logo {
    width: 80px;
    height: 80px;
    margin: 0 auto 20px;
    display: flex;
    align-items: center;
    justify-content: center;
    background: linear-gradient(135deg, #409EFF 0%, #67C23A 100%);
    border-radius: 20px;
    box-shadow: 0 10px 30px rgba(64, 158, 255, 0.3);
    
    .el-icon {
      color: #fff !important;
    }
  }
  
  .title {
    font-size: 24px;
    font-weight: 700;
    color: #303133;
    margin-bottom: 8px;
  }
  
  .subtitle {
    font-size: 12px;
    color: #909399;
    text-transform: uppercase;
    letter-spacing: 2px;
  }
}

.login-form {
  .user-type-group {
    width: 100%;
    display: flex;
    
    :deep(.el-radio-button) {
      flex: 1;
      
      .el-radio-button__inner {
        width: 100%;
        display: flex;
        align-items: center;
        justify-content: center;
        gap: 8px;
        border-radius: 8px;
      }
    }
    
    :deep(.el-radio-button:first-child .el-radio-button__inner) {
      border-radius: 8px 0 0 8px;
    }
    
    :deep(.el-radio-button:last-child .el-radio-button__inner) {
      border-radius: 0 8px 8px 0;
    }
  }
  
  .login-btn {
    width: 100%;
    height: 48px;
    font-size: 16px;
    font-weight: 600;
    border-radius: 12px;
    background: linear-gradient(135deg, #409EFF 0%, #67C23A 100%);
    border: none;
    transition: all 0.3s ease;
    
    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 10px 30px rgba(64, 158, 255, 0.4);
    }
  }
}

.login-footer {
  margin-top: 20px;
  text-align: center;
  
  .demo-tip {
    font-size: 12px;
    color: #909399;
    line-height: 1.8;
    
    code {
      padding: 2px 6px;
      background: #f4f4f5;
      border-radius: 4px;
      color: #409EFF;
      font-family: monospace;
    }
  }
}
</style>
