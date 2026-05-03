<template>
  <div class="admin-panel">
    <div class="toolbar">
      <el-button type="success" icon="Refresh" @click="loadOrders">刷新数据</el-button>
    </div>
    <el-table :data="orderList" border stripe class="admin-table">
      <el-table-column prop="id" label="订单号" width="100" />
      <el-table-column prop="tableNo" label="桌号" width="100" />
      <el-table-column label="菜品详情" min-width="250">
        <template #default="scope">
          <el-button
              type="primary"
              size="small"
              @click="viewOrderDetail(scope.row)"
              :loading="scope.row.loading"
          >
            查看详情
          </el-button>
        </template>
      </el-table-column>
      <el-table-column prop="amount" label="总金额" width="120">
        <template #default="scope">
          <span class="money">¥{{ scope.row.amount }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="120">
        <template #default="scope">
          <el-tag :type="getStatusType(scope.row.status)" size="small">
            {{ getStatusText(scope.row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="下单时间" width="180" />
      <el-table-column label="操作" width="150">
        <template #default="scope">
          <el-button
              v-if="isUnpaid(scope.row.status)"
              type="success"
              size="small"
              @click="$emit('pay-for-customer', scope.row)"
          >
            代支付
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
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getOrderList, getOrderItemList } from '@/api/order'

const orderList = ref([])
const currentPage = ref(1)
const pageSize = ref(20)
const total = ref(0)

const loadOrders = async () => {
  try {
    const res = await getOrderList()
    const allOrders = (res || []).map(order => ({
      ...order,
      amount: order.totalAmount,
      status: order.orderStatus,
      dishList: order.itemList || []
    }))

    // 手动分页
    total.value = allOrders.length
    const fromIndex = (currentPage.value - 1) * pageSize.value
    const toIndex = Math.min(fromIndex + pageSize.value, total.value)

    if (fromIndex < total.value) {
      orderList.value = allOrders.slice(fromIndex, toIndex)
    } else {
      orderList.value = []
    }

    console.log('订单列表数据:', orderList.value)
    console.log('总数:', total.value)
  } catch (e) {
    console.error('加载订单失败:', e.message)
    orderList.value = []
    total.value = 0
  }
}

const handleSizeChange = (size) => {
  pageSize.value = size
  loadOrders()
}

const handleCurrentChange = (page) => {
  currentPage.value = page
  loadOrders()
}

// 判断是否未支付（状态0、2、4为未支付）
const isUnpaid = (status) => {
  return status === '0' || status === '2' || status === '4'
}

// 获取状态类型
const getStatusType = (status) => {
  const typeMap = {
    '0': 'info',      // 待制作-未支付
    '1': 'warning',   // 待制作-已支付
    '2': 'warning',   // 制作中-未支付
    '3': 'primary',   // 制作中-已支付
    '4': 'warning',   // 已完成-未支付
    '5': 'success'    // 已完成-已支付
  }
  return typeMap[status] || 'info'
}

// 获取状态文本
const getStatusText = (status) => {
  const textMap = {
    '0': '待制作-未支付',
    '1': '待制作-已支付',
    '2': '制作中-未支付',
    '3': '制作中-已支付',
    '4': '已完成-未支付',
    '5': '已完成-已支付'
  }
  return textMap[status] || status
}

const viewOrderDetail = async (order) => {
  order.loading = true
  try {
    const res = await getOrderItemList(order.orderNo)
    const items = res.data || res || []

    if (items.length === 0) {
      ElMessage.info('该订单暂无明细')
      return
    }

    ElMessageBox.alert(
        `<div style="max-height: 400px; overflow-y: auto;">
          ${items.map(item => `
            <div style="display: flex; justify-content: space-between; padding: 8px 0; border-bottom: 1px solid #eee;">
              <span>${item.dishName || item.name || '未知菜品'}</span>
              <span style="color: #999;">x${item.quantity || item.count || 1}</span>
              <span style="color: #f56c6c;">¥${((item.price || item.subtotal || 0)).toFixed(2)}</span>
            </div>
          `).join('')}
          <div style="text-align: right; margin-top: 10px; font-weight: bold; color: #f56c6c;">
            总计：¥${order.totalAmount || order.amount}
          </div>
        </div>`,
        `订单 ${order.orderNo} 详情`,
        { dangerouslyUseHTMLString: true }
    )
  } catch (e) {
    if (e !== 'cancel') {
      console.error('获取订单详情失败:', e)
      ElMessage.error('获取订单详情失败')
    }
  } finally {
    order.loading = false
  }
}

onMounted(() => {
  loadOrders()
})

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
