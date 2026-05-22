<template>
  <div class="leave-audit-container">
    <div class="page-header">
      <h2>请假审核</h2>
      <div class="header-stats">
        <span class="stat-item pending">
          <el-icon><Clock /></el-icon>
          待审核: {{ pendingCount }}
        </span>
      </div>
    </div>
    
    <!-- 搜索栏 -->
    <div class="card search-card">
      <el-form :model="query" inline>
        <el-form-item label="学生姓名">
          <el-input v-model="query.studentName" placeholder="请输入" clearable style="width: 150px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部" clearable style="width: 120px">
            <el-option label="待审核" value="0" />
            <el-option label="已通过" value="1" />
            <el-option label="已驳回" value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="申请日期">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            style="width: 260px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <!-- 列表 -->
    <div class="card">
      <el-table :data="leaveList" v-loading="loading" style="width: 100%" row-key="id">
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="studentName" label="学生姓名" width="100" />
        <el-table-column prop="studentNo" label="学号" width="120" />
        <el-table-column prop="className" label="班级" width="140" />
        <el-table-column prop="leaveType" label="请假类型" width="90">
          <template #default="{ row }">
            <el-tag :type="getLeaveTypeTag(row.leaveType)" size="small">
              {{ getLeaveTypeName(row.leaveType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="请假时间" min-width="200">
          <template #default="{ row }">
            <div class="time-cell">
              <span>{{ formatDate(row.startTime) }}</span>
              <span class="separator">~</span>
              <span>{{ formatDate(row.endTime) }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="reason" label="请假原因" min-width="180" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="getStatusTag(row.status)" size="small" effect="dark">
              {{ getStatusName(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="申请时间" width="160">
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button text type="primary" @click="showDetail(row)">详情</el-button>
            <template v-if="row.status === '0'">
              <el-button text type="success" @click="handleAudit(row, '1')">通过</el-button>
              <el-button text type="danger" @click="handleAudit(row, '2')">驳回</el-button>
            </template>
          </template>
        </el-table-column>
      </el-table>
      
      <el-pagination
        v-if="total > 0"
        v-model:current-page="query.pageNum"
        v-model:page-size="query.pageSize"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadData"
        @current-change="loadData"
      />
      
      <el-empty v-if="!loading && leaveList.length === 0" description="暂无请假记录" />
    </div>
    
    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="请假详情" width="600px">
      <div class="detail-content" v-if="currentLeave">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="学生姓名">
            {{ currentLeave.studentName }}
          </el-descriptions-item>
          <el-descriptions-item label="学号">
            {{ currentLeave.studentNo }}
          </el-descriptions-item>
          <el-descriptions-item label="班级" :span="2">
            {{ currentLeave.className }}
          </el-descriptions-item>
          <el-descriptions-item label="请假类型">
            <el-tag :type="getLeaveTypeTag(currentLeave.leaveType)" size="small">
              {{ getLeaveTypeName(currentLeave.leaveType) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="当前状态">
            <el-tag :type="getStatusTag(currentLeave.status)" size="small" effect="dark">
              {{ getStatusName(currentLeave.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="开始时间">
            {{ formatDate(currentLeave.startTime) }}
          </el-descriptions-item>
          <el-descriptions-item label="结束时间">
            {{ formatDate(currentLeave.endTime) }}
          </el-descriptions-item>
          <el-descriptions-item label="请假原因" :span="2">
            {{ currentLeave.reason }}
          </el-descriptions-item>
          <el-descriptions-item label="申请时间" :span="2">
            {{ formatDate(currentLeave.createTime) }}
          </el-descriptions-item>
          
          <template v-if="currentLeave.status !== '0'">
            <el-descriptions-item label="审核教师">
              {{ currentLeave.auditTeacherName || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="审核时间">
              {{ formatDate(currentLeave.auditTime) }}
            </el-descriptions-item>
            <el-descriptions-item label="审核意见" :span="2">
              <div :class="['audit-reason', currentLeave.status === '2' ? 'rejected' : 'approved']">
                {{ currentLeave.auditReason || '无' }}
              </div>
            </el-descriptions-item>
          </template>
        </el-descriptions>
      </div>
      <template #footer>
        <template v-if="currentLeave?.status === '0'">
          <el-button @click="detailVisible = false">取消</el-button>
          <el-button type="danger" @click="handleAudit(currentLeave, '2')">驳回</el-button>
          <el-button type="success" @click="handleAudit(currentLeave, '1')">通过</el-button>
        </template>
        <template v-else>
          <el-button @click="detailVisible = false">关闭</el-button>
        </template>
      </template>
    </el-dialog>
    
    <!-- 审核弹窗 -->
    <el-dialog v-model="auditVisible" :title="auditStatus === '1' ? '审核通过' : '审核驳回'" width="500px">
      <el-form ref="auditFormRef" :model="auditForm" :rules="auditRules" label-width="100px">
        <el-form-item label="学生信息">
          <span>{{ currentAuditLeave?.studentName }} ({{ currentAuditLeave?.studentNo }})</span>
        </el-form-item>
        <el-form-item label="审核结果">
          <el-tag :type="auditStatus === '1' ? 'success' : 'danger'" size="large">
            {{ auditStatus === '1' ? '通过' : '驳回' }}
          </el-tag>
        </el-form-item>
        <el-form-item label="审核意见" prop="auditReason">
          <el-input
            v-model="auditForm.auditReason"
            type="textarea"
            :rows="4"
            :placeholder="auditStatus === '1' ? '请输入审核意见（可选）' : '请输入驳回原因'"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="auditVisible = false">取消</el-button>
        <el-button 
          :type="auditStatus === '1' ? 'success' : 'danger'" 
          :loading="submitting"
          @click="submitAudit"
        >
          确认{{ auditStatus === '1' ? '通过' : '驳回' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Clock, Search, Refresh } from '@element-plus/icons-vue'
import { getAllLeaveList, auditLeave, getPendingCount } from '@/api/leave'
import dayjs from 'dayjs'

const loading = ref(false)
const submitting = ref(false)
const leaveList = ref([])
const total = ref(0)
const pendingCount = ref(0)
const dateRange = ref([])

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  studentName: '',
  status: '',
  startDate: '',
  endDate: ''
})

const detailVisible = ref(false)
const currentLeave = ref(null)

const auditVisible = ref(false)
const currentAuditLeave = ref(null)
const auditStatus = ref('')
const auditFormRef = ref(null)
const auditForm = reactive({
  auditReason: ''
})

const auditRules = computed(() => ({
  auditReason: auditStatus.value === '2' 
    ? [{ required: true, message: '请输入驳回原因', trigger: 'blur' }]
    : []
}))

// 监听日期范围变化
watch(dateRange, (val) => {
  if (val && val.length === 2) {
    query.startDate = val[0]
    query.endDate = val[1]
  } else {
    query.startDate = ''
    query.endDate = ''
  }
})

// 格式化日期
const formatDate = (date) => {
  if (!date) return '-'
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

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    const res = await getAllLeaveList(query)
    leaveList.value = res.rows || []
    total.value = res.total || 0
    
    // 获取待审核数量
    const countRes = await getPendingCount()
    pendingCount.value = countRes.data || 0
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  query.pageNum = 1
  loadData()
}

// 重置
const handleReset = () => {
  query.studentName = ''
  query.status = ''
  query.startDate = ''
  query.endDate = ''
  dateRange.value = []
  query.pageNum = 1
  loadData()
}

// 显示详情
const showDetail = (row) => {
  currentLeave.value = row
  detailVisible.value = true
}

// 打开审核弹窗
const handleAudit = (row, status) => {
  currentAuditLeave.value = row
  auditStatus.value = status
  auditForm.auditReason = ''
  auditVisible.value = true
  detailVisible.value = false
}

// 提交审核
const submitAudit = async () => {
  if (!auditFormRef.value) return
  
  await auditFormRef.value.validate(async (valid) => {
    if (!valid) return
    
    submitting.value = true
    try {
      await auditLeave({
        id: currentAuditLeave.value.id,
        status: auditStatus.value,
        auditReason: auditForm.auditReason
      })
      ElMessage.success(auditStatus.value === '1' ? '已通过审核' : '已驳回申请')
      auditVisible.value = false
      loadData()
    } finally {
      submitting.value = false
    }
  })
}

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
.leave-audit-container {
  max-width: 1400px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;
  
  h2 {
    font-size: 24px;
    font-weight: 600;
    color: var(--text-primary);
    margin: 0;
  }
  
  .header-stats {
    .stat-item {
      display: inline-flex;
      align-items: center;
      gap: 6px;
      padding: 8px 16px;
      border-radius: 8px;
      font-size: 14px;
      font-weight: 500;
      
      &.pending {
        background: #fdf6ec;
        color: var(--warning-color);
      }
    }
  }
}

.search-card {
  margin-bottom: 20px;
  
  :deep(.el-form-item) {
    margin-bottom: 0;
  }
}

.time-cell {
  display: flex;
  flex-direction: column;
  font-size: 13px;
  
  .separator {
    color: var(--text-secondary);
    margin: 2px 0;
  }
}

.detail-content {
  .audit-reason {
    padding: 8px 12px;
    border-radius: 4px;
    
    &.approved {
      background: #f0f9eb;
      color: var(--success-color);
    }
    
    &.rejected {
      background: #fef0f0;
      color: var(--danger-color);
    }
  }
}
</style>
