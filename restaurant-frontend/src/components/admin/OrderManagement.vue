<template>
  <div class="admin-panel">
    <div class="toolbar">
      <el-button type="success" @click="loadOrders">刷新数据</el-button>
    </div>

    <el-table :data="orderList" border stripe class="admin-table">
      <el-table-column prop="orderNo" label="订单号" min-width="180" />
      <el-table-column prop="tableNo" label="桌号" width="100" />
      <el-table-column prop="orderRemark" label="点餐备注" min-width="220" show-overflow-tooltip>
        <template #default="scope">
          {{ scope.row.orderRemark || '无' }}
        </template>
      </el-table-column>
      <el-table-column label="菜品详情" width="120">
        <template #default="scope">
          <el-button type="primary" size="small" @click="viewOrderDetail(scope.row)" :loading="scope.row.loading">
            查看详情
          </el-button>
        </template>
      </el-table-column>
      <el-table-column prop="amount" label="总金额" width="120">
        <template #default="scope">
          <span class="money">{{ formatCurrency(scope.row.amount) }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="140">
        <template #default="scope">
          <el-tag :type="getStatusType(scope.row.status)" size="small">
            {{ getStatusText(scope.row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="remindCount" label="催餐" width="90">
        <template #default="scope">
          <el-tag :type="scope.row.remindCount ? 'warning' : 'info'" size="small">
            {{ scope.row.remindCount || 0 }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="下单时间" width="180">
        <template #default="scope">
          {{ formatDateTime(scope.row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="140">
        <template #default="scope">
          <el-button
            v-if="isUnpaid(scope.row.status)"
            type="success"
            size="small"
            @click="$emit('pay-for-customer', scope.row)"
          >
            代客支付
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      v-model:current-page="currentPage"
      v-model:page-size="pageSize"
      :page-sizes="[10, 20, 50, 100]"
      :total="total"
      layout="total, sizes, prev, pager, next, jumper"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
      class="pagination"
    />
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessageBox } from 'element-plus'
import { getOrderItemList, getOrderList } from '@/api/order'
import { formatChinaDateTime } from '@/utils/datetime'

const orderList = ref([])
const currentPage = ref(1)
const pageSize = ref(20)
const total = ref(0)
const formatDateTime = (value) => formatChinaDateTime(value)

const formatCurrency = (amount) => `￥${Number(amount || 0).toFixed(2)}`

const loadOrders = async () => {
  const res = await getOrderList()
  const allOrders = (res || []).map((order) => ({
    ...order,
    amount: order.totalAmount,
    status: order.orderStatus,
    dishList: order.itemList || []
  }))

  total.value = allOrders.length
  const fromIndex = (currentPage.value - 1) * pageSize.value
  const toIndex = Math.min(fromIndex + pageSize.value, total.value)
  orderList.value = fromIndex < total.value ? allOrders.slice(fromIndex, toIndex) : []
}

const handleSizeChange = (size) => {
  pageSize.value = size
  loadOrders()
}

const handleCurrentChange = (page) => {
  currentPage.value = page
  loadOrders()
}

const isUnpaid = (status) => ['0', '2', '4'].includes(String(status))

const getStatusType = (status) => ({
  '0': 'info',
  '1': 'warning',
  '2': 'warning',
  '3': 'primary',
  '4': 'warning',
  '5': 'success'
}[String(status)] || 'info')

const getStatusText = (status) => ({
  '0': '待制作未支付',
  '1': '待制作已支付',
  '2': '制作中未支付',
  '3': '制作中已支付',
  '4': '已完成未支付',
  '5': '已完成已支付'
}[String(status)] || String(status))

const escapeHtml = (value = '') => value
  .replaceAll('&', '&amp;')
  .replaceAll('<', '&lt;')
  .replaceAll('>', '&gt;')
  .replaceAll('"', '&quot;')
  .replaceAll("'", '&#39;')

const viewOrderDetail = async (order) => {
  order.loading = true
  try {
    const items = await getOrderItemList(order.orderNo)
    await ElMessageBox.alert(
      `<div style="max-height: 420px; overflow-y: auto;">
        <div style="margin-bottom: 12px; padding: 10px 12px; background: #f5f7fa; border-radius: 8px;">
          <strong>点餐备注：</strong>${escapeHtml(order.orderRemark || '无')}
        </div>
        ${items.map((item) => `
          <div style="display: flex; justify-content: space-between; padding: 8px 0; border-bottom: 1px solid #eee;">
            <span>${escapeHtml(item.dishName || '未知菜品')}</span>
            <span style="color: #999;">x${item.quantity || 1}</span>
            <span style="color: #f56c6c;">${formatCurrency(item.price)}</span>
          </div>
        `).join('')}
        <div style="text-align: right; margin-top: 10px; font-weight: bold; color: #f56c6c;">
          总计：${formatCurrency(order.totalAmount || order.amount)}
        </div>
      </div>`,
      `订单 ${order.orderNo} 详情`,
      { dangerouslyUseHTMLString: true }
    )
  } finally {
    order.loading = false
  }
}

onMounted(loadOrders)

defineExpose({ loadOrders })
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

.admin-table {
  width: 100%;
}

.pagination {
  margin-top: 4px;
  justify-content: flex-end;
}
</style>
