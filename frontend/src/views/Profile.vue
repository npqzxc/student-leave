<template>
  <div class="profile-container">
    <div class="page-header">
      <h2>个人信息</h2>
    </div>
    
    <div class="profile-content">
      <!-- 个人信息卡片 -->
      <div class="card profile-card">
        <div class="card-header">
          <span class="title">基本信息</span>
          <el-button v-if="!editing" text type="primary" @click="startEdit">
            <el-icon><Edit /></el-icon>
            编辑
          </el-button>
        </div>
        
        <div class="profile-info" v-if="!editing">
          <div class="avatar-section">
            <el-avatar :size="100" class="user-avatar">
              {{ userInfo?.name?.charAt(0) || 'U' }}
            </el-avatar>
            <div class="user-basic">
              <h3>{{ userInfo?.name }}</h3>
              <p>{{ userStore.isStudent ? '学生' : '教师' }}</p>
            </div>
          </div>
          
          <el-descriptions :column="2" border>
            <el-descriptions-item :label="userStore.isStudent ? '学号' : '工号'">
              {{ userInfo?.username }}
            </el-descriptions-item>
            <el-descriptions-item label="姓名">
              {{ userInfo?.name }}
            </el-descriptions-item>
            <el-descriptions-item label="性别" v-if="userStore.isStudent">
              {{ userInfo?.gender === '0' ? '男' : '女' }}
            </el-descriptions-item>
            <el-descriptions-item label="班级" v-if="userStore.isStudent">
              {{ userInfo?.className }}
            </el-descriptions-item>
            <el-descriptions-item label="手机号">
              {{ userInfo?.phone || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="邮箱">
              {{ userInfo?.email || '-' }}
            </el-descriptions-item>
          </el-descriptions>
        </div>
        
        <el-form
          v-else
          ref="formRef"
          :model="form"
          :rules="rules"
          label-width="80px"
          class="edit-form"
        >
          <el-form-item label="姓名" prop="name">
            <el-input v-model="form.name" placeholder="请输入姓名" />
          </el-form-item>
          <el-form-item label="手机号" prop="phone">
            <el-input v-model="form.phone" placeholder="请输入手机号" />
          </el-form-item>
          <el-form-item label="邮箱" prop="email">
            <el-input v-model="form.email" placeholder="请输入邮箱" />
          </el-form-item>
          <el-form-item>
            <el-button @click="cancelEdit">取消</el-button>
            <el-button type="primary" :loading="saving" @click="saveInfo">保存</el-button>
          </el-form-item>
        </el-form>
      </div>
      
      <!-- 修改密码卡片 -->
      <div class="card password-card">
        <div class="card-header">
          <span class="title">修改密码</span>
        </div>
        
        <el-form
          ref="pwdFormRef"
          :model="pwdForm"
          :rules="pwdRules"
          label-width="100px"
          class="password-form"
        >
          <el-form-item label="原密码" prop="oldPassword">
            <el-input
              v-model="pwdForm.oldPassword"
              type="password"
              placeholder="请输入原密码"
              show-password
            />
          </el-form-item>
          <el-form-item label="新密码" prop="newPassword">
            <el-input
              v-model="pwdForm.newPassword"
              type="password"
              placeholder="请输入新密码"
              show-password
            />
          </el-form-item>
          <el-form-item label="确认新密码" prop="confirmPassword">
            <el-input
              v-model="pwdForm.confirmPassword"
              type="password"
              placeholder="请再次输入新密码"
              show-password
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="changingPwd" @click="changePassword">
              修改密码
            </el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Edit } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { getUserInfo, updateUserInfo, updatePassword } from '@/api/auth'

const userStore = useUserStore()

const userInfo = ref(null)
const editing = ref(false)
const saving = ref(false)
const changingPwd = ref(false)

const formRef = ref(null)
const pwdFormRef = ref(null)

const form = reactive({
  name: '',
  phone: '',
  email: ''
})

const rules = {
  name: [
    { required: true, message: '请输入姓名', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '邮箱格式不正确', trigger: 'blur' }
  ]
}

const pwdForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== pwdForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const pwdRules = {
  oldPassword: [
    { required: true, message: '请输入原密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

// 加载用户信息
const loadUserInfo = async () => {
  try {
    const res = await getUserInfo()
    if (res.code === 200) {
      userInfo.value = res.data
    }
  } catch (error) {
    console.error('获取用户信息失败', error)
  }
}

// 开始编辑
const startEdit = () => {
  form.name = userInfo.value?.name || ''
  form.phone = userInfo.value?.phone || ''
  form.email = userInfo.value?.email || ''
  editing.value = true
}

// 取消编辑
const cancelEdit = () => {
  editing.value = false
}

// 保存信息
const saveInfo = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    saving.value = true
    try {
      const res = await updateUserInfo(form)
      if (res.code === 200) {
        ElMessage.success('保存成功')
        editing.value = false
        loadUserInfo()
        // 更新 store 中的名称
        userStore.name = form.name
      }
    } finally {
      saving.value = false
    }
  })
}

// 修改密码
const changePassword = async () => {
  if (!pwdFormRef.value) return
  
  await pwdFormRef.value.validate(async (valid) => {
    if (!valid) return
    
    changingPwd.value = true
    try {
      const res = await updatePassword({
        oldPassword: pwdForm.oldPassword,
        newPassword: pwdForm.newPassword
      })
      if (res.code === 200) {
        ElMessage.success('密码修改成功')
        pwdFormRef.value.resetFields()
      }
    } finally {
      changingPwd.value = false
    }
  })
}

onMounted(() => {
  loadUserInfo()
})
</script>

<style lang="scss" scoped>
.profile-container {
  max-width: 800px;
  margin: 0 auto;
}

.page-header {
  margin-bottom: 24px;
  
  h2 {
    font-size: 24px;
    font-weight: 600;
    color: var(--text-primary);
    margin: 0;
  }
}

.profile-content {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.profile-card {
  .avatar-section {
    display: flex;
    align-items: center;
    gap: 24px;
    margin-bottom: 24px;
    padding-bottom: 24px;
    border-bottom: 1px solid var(--border-light);
    
    .user-avatar {
      background: linear-gradient(135deg, #409EFF, #67C23A);
      color: #fff;
      font-size: 40px;
      font-weight: 600;
    }
    
    .user-basic {
      h3 {
        font-size: 20px;
        font-weight: 600;
        color: var(--text-primary);
        margin-bottom: 4px;
      }
      
      p {
        color: var(--text-secondary);
        margin: 0;
      }
    }
  }
  
  .edit-form {
    max-width: 400px;
  }
}

.password-card {
  .password-form {
    max-width: 400px;
  }
}
</style>
