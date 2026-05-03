<template>
  <div class="admin-panel">
    <div class="toolbar">
      <el-button type="success" icon="Refresh" @click="loadRechargeRecords">刷新数据</el-button>
    </div>

    <!-- 搜索条件 -->
    <el-card class="search-card" style="margin-bottom: 20px;">
      <el-form :model="searchForm" :inline="true" class="search-form">
        <el-form-item label="会员账号">
          <el-input
              v-model="searchForm.account"
              placeholder="请输入会员账号"
              clearable
              style="width: 180px;"
          />
        </el-form-item>
        <el-form-item label="会员姓名">
          <el-input
              v-model="searchForm.memberName"
              placeholder="请输入会员姓名"
              clearable
              style="width: 180px;"
          />
        </el-form-item>
        <el-form-item label="支付方式">
          <el-select v-model="searchForm.payType" placeholder="全部" clearable style="width: 150px;">
            <el-option label="全部" value="" />
            <el-option label="现金" value="现金" />
            <el-option label="微信" value="微信" />
            <el-option label="支付宝" value="支付宝" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input
              v-model="searchForm.remark"
              placeholder="请输入备注关键词"
              clearable
              style="width: 180px;"
          />
        </el-form-item>
        <el-form-item label="充值时间">
          <el-date-picker
              v-model="searchForm.dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              value-format="YYYY-MM-DD"
              style="width: 240px;"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 充值记录表格 -->
    <el-table :data="paginatedData" border stripe class="admin-table">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="memberAccount" label="会员账号" width="150" />
      <el-table-column prop="memberName" label="会员姓名" width="120" />
      <el-table-column prop="amount" label="充值金额" width="120">
        <template #default="scope">
          <span class="money">¥{{ (scope.row.amount || 0).toFixed(2) }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="payType" label="支付方式" width="100" />
      <el-table-column prop="rechargeTime" label="充值时间" width="180">
        <template #default="scope">
          {{ formatTime(scope.row.rechargeTime) }}
        </template>
      </el-table-column>
      <el-table-column prop="staffName" label="操作员" width="120">
        <template #default="scope">
          {{ scope.row.staffName || '-' }}
        </template>
      </el-table-column>
      <el-table-column prop="remark" label="备注" min-width="200" show-overflow-tooltip />
    </el-table>

    <!-- 分页 -->
    <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="filteredTotal"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        class="pagination"
    />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { memberWalletApi } from '@/api/staff'

const rechargeList = ref([])
const currentPage = ref(1)
const pageSize = ref(10)

const searchForm = reactive({
  account: '',
  memberName: '',
  payType: '',
  remark: '',
  dateRange: []
})

// 格式化时间
const formatTime = (timeStr) => {
  if (!timeStr) return '-'
  const date = new Date(timeStr)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}

// 前端过滤数据 - 支持所有字段模糊搜索
const filteredData = computed(() => {
  let filtered = rechargeList.value

  // 按会员账号模糊搜索
  if (searchForm.account) {
    const accountKeyword = searchForm.account.trim().toLowerCase()
    filtered = filtered.filter(record =>
        record.memberAccount && record.memberAccount.toLowerCase().includes(accountKeyword)
    )
  }

  // 按会员姓名模糊搜索
  if (searchForm.memberName) {
    const nameKeyword = searchForm.memberName.trim().toLowerCase()
    filtered = filtered.filter(record =>
        record.memberName && record.memberName.toLowerCase().includes(nameKeyword)
    )
  }

  // 按支付方式模糊搜索
  if (searchForm.payType) {
    const payTypeKeyword = searchForm.payType.trim().toLowerCase()
    filtered = filtered.filter(record =>
        record.payType && record.payType.toLowerCase().includes(payTypeKeyword)
    )
  }

  // 按备注模糊搜索
  if (searchForm.remark) {
    const remarkKeyword = searchForm.remark.trim().toLowerCase()
    filtered = filtered.filter(record =>
        record.remark && record.remark.toLowerCase().includes(remarkKeyword)
    )
  }

  // 按日期范围过滤
  if (searchForm.dateRange && searchForm.dateRange.length === 2) {
    const startDate = new Date(searchForm.dateRange[0] + 'T00:00:00')
    const endDate = new Date(searchForm.dateRange[1] + 'T23:59:59')

    filtered = filtered.filter(record => {
      if (!record.rechargeTime) return false
      const recordDate = new Date(record.rechargeTime)
      return recordDate >= startDate && recordDate <= endDate
    })
  }

  return filtered
})

// 过滤后的总数
const filteredTotal = computed(() => filteredData.value.length)

// 前端分页数据
const paginatedData = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return filteredData.value.slice(start, end)
})

// 加载充值记录 - 绝对不传递任何搜索参数
const loadRechargeRecords = async () => {
  try {
    // 明确传递空对象，确保不发送任何搜索条件
    const res = await memberWalletApi.getRechargeRecords({})

    console.log('=== 充值记录API返回 ===')
    console.log('完整响应:', res)

    // request.js 已经提取了 res.data
    if (res && res.list) {
      rechargeList.value = res.list
      console.log('使用 res.list，数量:', res.list.length)
    } else if (res && res.records) {
      rechargeList.value = res.records
      console.log('使用 res.records，数量:', res.records.length)
    } else if (Array.isArray(res)) {
      rechargeList.value = res
      console.log('使用直接数组，数量:', res.length)
    } else {
      rechargeList.value = []
      console.log('无数据')
    }

    console.log('充值记录总数:', rechargeList.value.length)
    console.log('过滤后数量:', filteredData.value.length)
  } catch (e) {
    console.error('加载充值记录失败:', e.message)
    rechargeList.value = []
    ElMessage.error('加载充值记录失败')
  }
}

// 搜索 - 只重置页码，绝不请求后端
const handleSearch = () => {
  console.log('=== 前端搜索 ===')
  console.log('搜索条件:', searchForm)
  console.log('过滤前数据量:', rechargeList.value.length)
  console.log('过滤后数据量:', filteredData.value.length)
  currentPage.value = 1
}

// 重置
const handleReset = () => {
  console.log('=== 重置搜索 ===')
  searchForm.account = ''
  searchForm.memberName = ''
  searchForm.payType = ''
  searchForm.remark = ''
  searchForm.dateRange = []
  handleSearch()
}

// 分页处理
const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
}

const handleCurrentChange = (page) => {
  currentPage.value = page
}

onMounted(() => {
  loadRechargeRecords()
})

defineExpose({ loadRechargeRecords })
</script>

<style scoped>
.admin-panel {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.toolbar {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  margin-bottom: 18px;
  padding: 16px 18px;
  border-radius: 18px;
  background: rgba(79, 124, 255, 0.05);
}

.toolbar .el-button {
  border-radius: 12px;
  font-weight: 700;
}

.money {
  color: #f56c6c;
  font-weight: 800;
}

.search-card {
  margin-bottom: 20px;
  border-radius: 20px;
  box-shadow: 0 12px 28px rgba(20, 34, 65, 0.06);
}

.admin-table {
  width: 100%;
}

.pagination {
  margin-top: 4px;
  justify-content: flex-end;
}
</style>
