<template>
  <div class="business-panel">
    <el-card class="status-card" shadow="never">
      <div class="status-header">
        <div>
          <h3>营业状态</h3>
          <p>默认营业时间为每天 08:00 - 22:00。管理员可手动开业、闭店，或设置延迟营业。</p>
        </div>
        <el-tag :type="businessStatus?.open ? 'success' : 'info'" size="large">
          {{ businessStatus?.open ? '营业中' : '休息中' }}
        </el-tag>
      </div>

      <div class="status-meta">
        <div class="meta-item">
          <span class="meta-label">当前模式</span>
          <span class="meta-value">{{ formatMode(businessStatus?.effectiveMode) }}</span>
        </div>
        <div class="meta-item">
          <span class="meta-label">状态说明</span>
          <span class="meta-value">{{ businessStatus?.statusText || '-' }}</span>
        </div>
        <div class="meta-item" v-if="businessStatus?.delayUntil">
          <span class="meta-label">延迟至</span>
          <span class="meta-value">{{ formatDateTime(businessStatus.delayUntil) }}</span>
        </div>
      </div>
    </el-card>

    <el-card class="action-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span>营业控制</span>
          <el-button type="primary" plain @click="loadStatus">刷新状态</el-button>
        </div>
      </template>

      <div class="action-grid">
        <el-button type="success" :loading="loading.open" @click="handleOpen">立即开业</el-button>
        <el-button type="danger" :loading="loading.close" @click="handleClose">立即闭店</el-button>
        <el-button type="warning" :loading="loading.reset" @click="handleReset">恢复自动营业</el-button>
      </div>

      <el-divider />

      <div class="delay-section">
        <el-date-picker
          v-model="delayUntil"
          type="datetime"
          value-format="YYYY-MM-DDTHH:mm:ss"
          placeholder="选择延迟营业截止时间"
          class="delay-picker"
        />
        <el-button type="primary" :loading="loading.delay" @click="handleDelay">延迟营业</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { formatChinaDateTime } from '@/utils/datetime'
import {
  closeBusiness,
  extendBusiness,
  getBusinessStatus,
  openBusiness,
  resetBusinessAuto
} from '@/api/business'

const businessStatus = ref(null)
const delayUntil = ref('')
const loading = reactive({
  open: false,
  close: false,
  reset: false,
  delay: false
})

const loadStatus = async () => {
  try {
    businessStatus.value = await getBusinessStatus()
  } catch (error) {
    console.error('load business status failed', error)
  }
}

const withLoading = async (key, action, successMessage) => {
  loading[key] = true
  try {
    await action()
    ElMessage.success(successMessage)
    await loadStatus()
  } finally {
    loading[key] = false
  }
}

const handleOpen = () => withLoading('open', openBusiness, '餐厅已开业')
const handleClose = () => withLoading('close', closeBusiness, '餐厅已闭店')
const handleReset = () => withLoading('reset', resetBusinessAuto, '已恢复默认营业时间')

const handleDelay = async () => {
  if (!delayUntil.value) {
    return ElMessage.warning('请选择延迟营业截止时间')
  }
  await withLoading('delay', () => extendBusiness(delayUntil.value), '延迟营业设置成功')
}

const formatMode = (mode) => {
  const map = {
    AUTO: '自动营业',
    MANUAL_OPEN: '手动开业',
    MANUAL_CLOSE: '手动闭店',
    DELAY: '延迟营业'
  }
  return map[mode] || mode || '-'
}

const formatDateTime = (value) => {
  return formatChinaDateTime(value)
}

onMounted(loadStatus)
</script>

<style scoped>
.business-panel {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.status-card,
.action-card {
  border-radius: 20px;
  border: 1px solid rgba(173, 188, 218, 0.22);
}

.status-header {
  display: flex;
  justify-content: space-between;
  gap: 20px;
  align-items: flex-start;
}

.status-header h3 {
  margin: 0 0 8px;
  font-size: 22px;
}

.status-header p {
  margin: 0;
  color: #606266;
}

.status-meta {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 14px;
  margin-top: 22px;
}

.meta-item {
  padding: 16px;
  border-radius: 16px;
  background: rgba(79, 124, 255, 0.05);
}

.meta-label {
  display: block;
  margin-bottom: 6px;
  color: #909399;
  font-size: 13px;
}

.meta-value {
  color: #303133;
  font-weight: 600;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.action-grid {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.action-grid .el-button {
  min-width: 140px;
  border-radius: 12px;
}

.delay-section {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.delay-picker {
  flex: 1;
  min-width: 280px;
}

@media (max-width: 768px) {
  .status-header,
  .card-header {
    flex-direction: column;
    align-items: flex-start;
  }

  .delay-picker {
    min-width: 100%;
  }
}
</style>
