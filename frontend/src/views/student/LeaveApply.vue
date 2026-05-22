<template>
  <div class="leave-apply-container">
    <div class="page-header">
      <h2>请假申请</h2>
      <p>填写请假信息，提交申请后等待教师审核</p>
    </div>
    
    <div class="card">
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
        size="large"
        class="apply-form"
      >
        <el-form-item label="请假类型" prop="leaveType">
          <el-radio-group v-model="form.leaveType" class="leave-type-group">
            <el-radio-button value="sick">
              <el-icon><FirstAidKit /></el-icon>
              病假
            </el-radio-button>
            <el-radio-button value="personal">
              <el-icon><User /></el-icon>
              事假
            </el-radio-button>
            <el-radio-button value="other">
              <el-icon><MoreFilled /></el-icon>
              其他
            </el-radio-button>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="请假时间" required>
          <div class="time-range">
            <el-form-item prop="startTime" class="time-item">
              <el-date-picker
                v-model="form.startTime"
                type="datetime"
                placeholder="开始时间"
                :disabled-date="disabledStartDate"
                format="YYYY-MM-DD HH:mm"
                value-format="YYYY-MM-DDTHH:mm:ss"
              />
            </el-form-item>
            <span class="separator">至</span>
            <el-form-item prop="endTime" class="time-item">
              <el-date-picker
                v-model="form.endTime"
                type="datetime"
                placeholder="结束时间"
                :disabled-date="disabledEndDate"
                format="YYYY-MM-DD HH:mm"
                value-format="YYYY-MM-DDTHH:mm:ss"
              />
            </el-form-item>
          </div>
        </el-form-item>
        
        <el-form-item label="请假天数">
          <div class="leave-days">
            <el-icon><Clock /></el-icon>
            <span>{{ leaveDays }}</span>
          </div>
        </el-form-item>
        
        <el-form-item label="请假原因" prop="reason">
          <el-input
            v-model="form.reason"
            type="textarea"
            :rows="5"
            placeholder="请详细描述请假原因..."
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
        
        <el-form-item>
          <div class="form-actions">
            <el-button @click="resetForm">重置</el-button>
            <el-button type="primary" :loading="submitting" @click="handleSubmit">
              <el-icon><Check /></el-icon>
              提交申请
            </el-button>
          </div>
        </el-form-item>
      </el-form>
    </div>
    
    <!-- 申请须知 -->
    <div class="card tips-card">
      <div class="card-header">
        <span class="title">
          <el-icon><InfoFilled /></el-icon>
          申请须知
        </span>
      </div>
      <ul class="tips-list">
        <li>请假申请提交后，请等待教师审核，审核结果将在"我的请假记录"中查看。</li>
        <li>病假请附上相关医疗证明（如有），事假请详细说明原因。</li>
        <li>请假时间不得超过学期规定的最长假期天数。</li>
        <li>如有紧急情况，请先电话联系辅导员，再补交请假申请。</li>
      </ul>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { User, FirstAidKit, MoreFilled, Clock, Check, InfoFilled } from '@element-plus/icons-vue'
import { applyLeave } from '@/api/leave'
import dayjs from 'dayjs'

const router = useRouter()

const formRef = ref(null)
const submitting = ref(false)

const form = reactive({
  leaveType: 'sick',
  startTime: '',
  endTime: '',
  reason: ''
})

const rules = {
  leaveType: [
    { required: true, message: '请选择请假类型', trigger: 'change' }
  ],
  startTime: [
    { required: true, message: '请选择开始时间', trigger: 'change' }
  ],
  endTime: [
    { required: true, message: '请选择结束时间', trigger: 'change' }
  ],
  reason: [
    { required: true, message: '请填写请假原因', trigger: 'blur' },
    { min: 10, message: '请假原因不少于10个字', trigger: 'blur' }
  ]
}

// 计算请假天数
const leaveDays = computed(() => {
  if (!form.startTime || !form.endTime) {
    return '请选择请假时间'
  }
  const start = dayjs(form.startTime)
  const end = dayjs(form.endTime)
  const diff = end.diff(start, 'day', true)
  if (diff < 0) {
    return '结束时间不能早于开始时间'
  }
  return `约 ${Math.ceil(diff)} 天`
})

// 禁用开始日期（今天之前）
const disabledStartDate = (date) => {
  return date.getTime() < Date.now() - 24 * 60 * 60 * 1000
}

// 禁用结束日期（开始时间之前）
const disabledEndDate = (date) => {
  if (!form.startTime) {
    return date.getTime() < Date.now() - 24 * 60 * 60 * 1000
  }
  return date.getTime() < dayjs(form.startTime).valueOf()
}

// 重置表单
const resetForm = () => {
  formRef.value?.resetFields()
}

// 提交申请
const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    // 校验时间
    if (dayjs(form.startTime).isAfter(dayjs(form.endTime))) {
      ElMessage.error('结束时间不能早于开始时间')
      return
    }
    
    ElMessageBox.confirm('确认提交请假申请吗？', '提示', {
      confirmButtonText: '确认提交',
      cancelButtonText: '取消',
      type: 'info'
    }).then(async () => {
      submitting.value = true
      try {
        const res = await applyLeave(form)
        if (res.code === 200) {
          ElMessage.success('提交成功，请等待审核')
          router.push('/leave/my-list')
        }
      } finally {
        submitting.value = false
      }
    }).catch(() => {})
  })
}
</script>

<style lang="scss" scoped>
.leave-apply-container {
  max-width: 800px;
  margin: 0 auto;
}

.page-header {
  margin-bottom: 24px;
  
  h2 {
    font-size: 24px;
    font-weight: 600;
    color: var(--text-primary);
    margin-bottom: 8px;
  }
  
  p {
    color: var(--text-secondary);
    font-size: 14px;
  }
}

.apply-form {
  .leave-type-group {
    display: flex;
    gap: 12px;
    
    :deep(.el-radio-button) {
      .el-radio-button__inner {
        display: flex;
        align-items: center;
        gap: 8px;
        padding: 12px 24px;
        border-radius: 8px;
        border: 1px solid var(--border-color);
        box-shadow: none;
      }
      
      &.is-active .el-radio-button__inner {
        background: var(--primary-color);
        border-color: var(--primary-color);
      }
    }
  }
  
  .time-range {
    display: flex;
    align-items: center;
    gap: 16px;
    
    .time-item {
      margin-bottom: 0;
      flex: 1;
    }
    
    .separator {
      color: var(--text-secondary);
    }
  }
  
  .leave-days {
    display: flex;
    align-items: center;
    gap: 8px;
    color: var(--primary-color);
    font-weight: 500;
    
    .el-icon {
      font-size: 18px;
    }
  }
  
  .form-actions {
    display: flex;
    gap: 12px;
    margin-top: 20px;
    
    .el-button {
      min-width: 120px;
    }
  }
}

.tips-card {
  background: #f0f9eb;
  border: 1px solid #e1f3d8;
  
  .card-header .title {
    display: flex;
    align-items: center;
    gap: 8px;
    color: var(--success-color);
  }
  
  .tips-list {
    margin: 0;
    padding-left: 20px;
    color: var(--text-regular);
    line-height: 2;
    
    li {
      &::marker {
        color: var(--success-color);
      }
    }
  }
}
</style>
