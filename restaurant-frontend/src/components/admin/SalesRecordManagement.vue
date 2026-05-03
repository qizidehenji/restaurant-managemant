<template>
  <div class="sales-record-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>销售流水</span>
          <el-button type="primary" size="small" @click="loadSalesRecords">
            <el-icon><Refresh /></el-icon>
            刷新
          </el-button>
        </div>
      </template>

      <!-- 筛选条件 -->
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="流水类型">
          <el-select v-model="searchForm.isMember" placeholder="全部" clearable style="width: 150px;">
            <el-option label="全部" :value="null" />
            <el-option label="会员" :value="1" />
            <el-option label="非会员" :value="0" />
          </el-select>
        </el-form-item>

        <el-form-item label="支付方式">
          <el-select v-model="searchForm.payType" placeholder="全部" clearable style="width: 150px;">
            <el-option label="全部" value="" />
            <el-option label="余额支付" value="BALANCE" />
            <el-option label="微信支付" value="WECHAT" />
            <el-option label="支付宝" value="ALIPAY" />
            <el-option label="现金支付" value="CASH" />
          </el-select>
        </el-form-item>

        <el-form-item label="桌号">
          <el-input v-model="searchForm.tableNo" placeholder="请输入桌号" clearable style="width: 120px;" />
        </el-form-item>

        <el-form-item label="订单号">
          <el-input v-model="searchForm.orderNo" placeholder="请输入订单号" clearable style="width: 200px;" />
        </el-form-item>

        <el-form-item label="时间范围">
          <el-date-picker
              v-model="dateRange"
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

      <!-- 统计信息 -->
      <el-row :gutter="20" class="stats-row">
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-title">总笔数</div>
            <div class="stat-value">{{ filteredTotal }}</div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-title">总销售额</div>
            <div class="stat-value money">¥{{ totalAmount.toFixed(2) }}</div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-title">会员消费</div>
            <div class="stat-value member">¥{{ memberAmount.toFixed(2) }}</div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-title">非会员消费</div>
            <div class="stat-value non-member">¥{{ nonMemberAmount.toFixed(2) }}</div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 数据表格 -->
      <el-table :data="paginatedData" border stripe v-loading="loading" class="record-table">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="tableNo" label="桌号" width="100" />
        <el-table-column prop="orderNo" label="订单号" width="200" show-overflow-tooltip />
        <el-table-column label="顾客类型" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.isMember === 1 ? 'success' : 'info'" size="small">
              {{ scope.row.isMember === 1 ? '会员' : '非会员' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="memberId" label="会员ID" width="100">
          <template #default="scope">
            {{ scope.row.memberId || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="支付方式" width="120">
          <template #default="scope">
            <el-tag :type="getPayTypeTag(scope.row.payType)" size="small">
              {{ getPayTypeName(scope.row.payType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="originalAmount" label="原价" width="120">
          <template #default="scope">
            ¥{{ scope.row.originalAmount?.toFixed(2) || '0.00' }}
          </template>
        </el-table-column>
        <el-table-column prop="discountAmount" label="优惠金额" width="120">
          <template #default="scope">
            <span class="discount">-¥{{ scope.row.discountAmount?.toFixed(2) || '0.00' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="actualPay" label="实付金额" width="120">
          <template #default="scope">
            <span class="money">¥{{ scope.row.actualPay?.toFixed(2) || '0.00' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="payTime" label="支付时间" width="180">
          <template #default="scope">
            {{ formatDateTime(scope.row.payTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="cashierId" label="收银员ID" width="120">
          <template #default="scope">
            {{ scope.row.cashierId || '-' }}
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :total="filteredTotal"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          class="pagination"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/api/request'

const loading = ref(false)
const salesList = ref([])
const currentPage = ref(1)
const pageSize = ref(20)
const dateRange = ref([])

const searchForm = reactive({
  isMember: null,
  payType: '',
  tableNo: '',
  orderNo: ''
})

// 前端过滤数据
const filteredData = computed(() => {
  let filtered = salesList.value

  // 按流水类型过滤
  if (searchForm.isMember !== null && searchForm.isMember !== undefined) {
    filtered = filtered.filter(record => record.isMember === searchForm.isMember)
  }

  // 按支付方式过滤
  if (searchForm.payType) {
    filtered = filtered.filter(record => record.payType === searchForm.payType)
  }

  // 按桌号模糊搜索
  if (searchForm.tableNo) {
    const tableNoKeyword = searchForm.tableNo.trim().toLowerCase()
    filtered = filtered.filter(record =>
        record.tableNo && String(record.tableNo).toLowerCase().includes(tableNoKeyword)
    )
  }

  // 按订单号模糊搜索
  if (searchForm.orderNo) {
    const orderNoKeyword = searchForm.orderNo.trim().toLowerCase()
    filtered = filtered.filter(record =>
        record.orderNo && record.orderNo.toLowerCase().includes(orderNoKeyword)
    )
  }

  // 按时间范围过滤
  if (dateRange.value && dateRange.value.length === 2) {
    const startDate = new Date(dateRange.value[0])
    const endDate = new Date(dateRange.value[1])
    endDate.setHours(23, 59, 59, 999) // 设置为当天最后一刻

    filtered = filtered.filter(record => {
      if (!record.payTime) return false
      const payDate = new Date(record.payTime)
      return payDate >= startDate && payDate <= endDate
    })
  }

  return filtered
})

// 分页数据
const paginatedData = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return filteredData.value.slice(start, end)
})

// 统计数据
const filteredTotal = computed(() => filteredData.value.length)

const totalAmount = computed(() => {
  return filteredData.value.reduce((sum, record) => sum + (record.actualPay || 0), 0)
})

const memberAmount = computed(() => {
  return filteredData.value
      .filter(record => record.isMember === 1)
      .reduce((sum, record) => sum + (record.actualPay || 0), 0)
})

const nonMemberAmount = computed(() => {
  return filteredData.value
      .filter(record => record.isMember === 0 || record.isMember === null)
      .reduce((sum, record) => sum + (record.actualPay || 0), 0)
})

// 加载销售流水数据
const loadSalesRecords = async () => {
  loading.value = true
  try {
    const res = await request({
      url: '/payRecord/list',
      method: 'post',
      data: {
        page: currentPage.value,
        size: pageSize.value,
        isMember: searchForm.isMember,
        payType: searchForm.payType || null,
        tableNo: searchForm.tableNo || null,
        orderNo: searchForm.orderNo || null
      }
    })

    console.log('销售流水数据:', res)

    // 处理不同的返回格式
    let records = []
    if (res && res.records) {
      records = res.records
    } else if (res && res.list) {
      records = res.list
    } else if (Array.isArray(res)) {
      records = res
    } else if (res && Array.isArray(res.data)) {
      records = res.data
    }

    salesList.value = records.map((item, index) => ({
      ...item,
      id: item.id || index + 1
    }))

    console.log('销售流水总数:', salesList.value.length)
  } catch (e) {
    console.error('加载销售流水失败:', e.message)
    ElMessage.error('加载销售流水失败')
    salesList.value = []
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  currentPage.value = 1
}

// 重置
const handleReset = () => {
  searchForm.isMember = null
  searchForm.payType = ''
  searchForm.tableNo = ''
  searchForm.orderNo = ''
  dateRange.value = []
  currentPage.value = 1
}

// 分页大小变化
const handleSizeChange = (val) => {
  pageSize.value = val
  currentPage.value = 1
}

// 当前页变化
const handleCurrentChange = (val) => {
  currentPage.value = val
}

// 获取支付方式名称
const getPayTypeName = (payType) => {
  const types = {
    'BALANCE': '余额支付',
    'WECHAT': '微信支付',
    'ALIPAY': '支付宝',
    'CASH': '现金支付'
  }
  return types[payType] || payType || '未知'
}

// 获取支付方式标签类型
const getPayTypeTag = (payType) => {
  const tags = {
    'BALANCE': 'success',
    'WECHAT': 'primary',
    'ALIPAY': 'warning',
    'CASH': 'info'
  }
  return tags[payType] || ''
}

// 格式化日期时间
const formatDateTime = (dateTime) => {
  if (!dateTime) return '-'
  const date = new Date(dateTime)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  const seconds = String(date.getSeconds()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
}

onMounted(() => {
  loadSalesRecords()
})
</script>

<style scoped>
.sales-record-container {
  padding: 10px 0 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
}

.search-form {
  margin-bottom: 20px;
  padding: 18px;
  border-radius: 18px;
  background: rgba(79, 124, 255, 0.05);
}

.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  text-align: center;
  border-radius: 20px;
  border: 1px solid rgba(173, 188, 218, 0.16);
  box-shadow: 0 12px 28px rgba(20, 34, 65, 0.06);
}

.stat-title {
  font-size: 14px;
  color: #909399;
  margin-bottom: 10px;
}

.stat-value {
  font-size: 28px;
  font-weight: 800;
  color: #303133;
}

.stat-value.money {
  color: #f56c6c;
}

.stat-value.member {
  color: #67c23a;
}

.stat-value.non-member {
  color: #409eff;
}

.discount {
  color: #e6a23c;
}

.money {
  color: #f56c6c;
  font-weight: 800;
}

.record-table {
  margin-top: 20px;
}

.pagination {
  margin-top: 20px;
  justify-content: flex-end;
}
</style>
