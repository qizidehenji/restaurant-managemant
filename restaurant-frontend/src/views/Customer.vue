<template>
  <div class="page">
    <el-header class="header">
      <div class="brand">
        <el-icon :size="30" color="#3f68eb"><Food /></el-icon>
        <h2>顾客自助点餐</h2>
      </div>
      <div class="actions">
        <el-button @click="goToRecharge">会员充值</el-button>
        <el-button type="primary" @click="showHistory = !showHistory">
          {{ showHistory ? '返回点餐' : '历史订单' }}
        </el-button>
        <el-button type="danger" @click="handleLogout">退出登录</el-button>
      </div>
    </el-header>

    <el-main class="main">
      <section class="hero">
        <div>
          <p class="eyebrow">Smart Dining</p>
          <h1>{{ showHistory ? '我的订单记录' : '在线点餐' }}</h1>
          <p>支持点餐备注、在线催餐和整桌统一支付。</p>
        </div>
        <div class="hero-stats">
          <span>菜品 {{ dishList.length }}</span>
          <span>购物车 {{ cartList.length }}</span>
          <span>订单 {{ mergedOrderList.length }}</span>
        </div>
      </section>

      <el-alert
        v-if="businessStatus"
        :title="`营业状态：${businessStatus.statusText}`"
        :type="businessStatus.open ? 'success' : 'warning'"
        show-icon
        :closable="false"
        class="business-alert"
      />

      <template v-if="showHistory">
        <el-card class="panel">
          <template #header>
            <div class="panel-header">
              <span>我的订单</span>
              <el-button type="primary" @click="loadMyOrders">刷新</el-button>
            </div>
          </template>

          <el-table :data="mergedOrderList" border stripe>
            <el-table-column prop="orderNo" label="订单号" min-width="180" />
            <el-table-column prop="tableNo" label="桌号" width="100" />
            <el-table-column prop="orderRemark" label="备注" min-width="180" show-overflow-tooltip>
              <template #default="scope">
                {{ scope.row.orderRemark || '无' }}
              </template>
            </el-table-column>
            <el-table-column prop="totalAmount" label="总金额" width="120">
              <template #default="scope">
                {{ formatCurrency(scope.row.totalAmount) }}
              </template>
            </el-table-column>
            <el-table-column label="待支付" width="120">
              <template #default="scope">
                {{ formatCurrency(scope.row.unpaidAmount || 0) }}
              </template>
            </el-table-column>
            <el-table-column label="状态" width="170">
              <template #default="scope">
                <el-tag :type="scope.row.displayStatusType">
                  {{ scope.row.displayStatusText }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="下单时间" width="180">
              <template #default="scope">
                {{ formatDateTime(scope.row.createTime) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="300">
              <template #default="scope">
                <div class="inline-actions">
                  <el-button size="small" @click="viewOrderDetail(scope.row)">详情</el-button>
                  <el-button
                    v-if="scope.row.remindable"
                    size="small"
                    type="warning"
                    @click="handleRemind(scope.row)"
                  >
                    催餐
                  </el-button>
                  <el-button
                    v-if="scope.row.payable"
                    size="small"
                    type="success"
                    @click="goToPayment(scope.row)"
                  >
                    去支付
                  </el-button>
                </div>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </template>

      <template v-else>
        <el-row :gutter="20">
          <el-col :span="16">
            <el-card class="panel">
              <template #header>
                <div class="panel-header">
                  <span>菜品列表</span>
                  <span class="subtle">默认营业时间 08:00 - 22:00</span>
                </div>
              </template>

              <el-row :gutter="16">
                <el-col :span="8" v-for="dish in dishList" :key="dish.id" class="dish-col">
                  <el-card class="dish-card" shadow="hover">
                    <el-image :src="dish.imageUrl || dish.image" fit="cover" class="dish-image" />
                    <div class="dish-body">
                      <h4>{{ dish.dishName }}</h4>
                      <p class="price">{{ formatCurrency(dish.price) }}</p>
                      <el-button type="primary" @click="addToCart(dish)">加入购物车</el-button>
                    </div>
                  </el-card>
                </el-col>
              </el-row>
            </el-card>
          </el-col>

          <el-col :span="8">
            <el-card class="panel sticky-panel">
              <template #header>
                <div class="panel-header">
                  <span>购物车</span>
                  <el-tag type="primary">{{ cartList.length }}</el-tag>
                </div>
              </template>

              <el-empty v-if="cartList.length === 0" description="购物车为空" />

              <el-table v-else :data="cartList" size="small" max-height="260">
                <el-table-column prop="dishName" label="菜品" />
                <el-table-column label="数量" width="110">
                  <template #default="scope">
                    <el-input-number v-model="scope.row.quantity" :min="1" size="small" />
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="70">
                  <template #default="scope">
                    <el-button type="danger" size="small" circle @click="removeFromCart(scope.$index)">
                      <el-icon><Delete /></el-icon>
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>

              <div class="cart-footer">
                <div class="total-row">
                  <span>合计</span>
                  <strong>{{ formatCurrency(totalPrice) }}</strong>
                </div>

                <el-form-item label="桌号">
                  <el-select v-model="tableNo" placeholder="请选择桌号" style="width: 100%;">
                    <el-option
                      v-for="table in availableTables"
                      :key="table.id || table.tableNo"
                      :label="`桌号 ${table.tableNo}`"
                      :value="table.tableNo"
                    />
                  </el-select>
                </el-form-item>

                <el-form-item label="点餐备注">
                  <el-input
                    v-model="orderRemark"
                    type="textarea"
                    :rows="3"
                    maxlength="500"
                    show-word-limit
                    placeholder="例如：少辣、不要香菜、先上饮料"
                  />
                </el-form-item>

                <el-button
                  type="success"
                  style="width: 100%;"
                  :loading="orderLoading"
                  :disabled="businessStatus && !businessStatus.open"
                  @click="submitOrder"
                >
                  {{ orderLoading ? '提交中...' : '提交订单' }}
                </el-button>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </template>
    </el-main>
  </div>
</template>

<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { getBusinessStatus } from '@/api/business'
import { getDishList } from '@/api/dish'
import {
  createOrder,
  getMyOrderList,
  remindOrder
} from '@/api/order'
import request from '@/api/request'
import { formatChinaDateTime } from '@/utils/datetime'
import { Delete, Food } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const dishList = ref([])
const cartList = ref([])
const rawOrderList = ref([])
const tableList = ref([])
const tableNo = ref('')
const orderRemark = ref('')
const showHistory = ref(false)
const orderLoading = ref(false)
const businessStatus = ref(null)

let refreshTimer = null

const totalPrice = computed(() => cartList.value.reduce((sum, item) => sum + Number(item.price || 0) * item.quantity, 0))
const mergedOrderList = computed(() => mergeCustomerOrders(rawOrderList.value))
const ownedActiveTableNos = computed(() => {
  const set = new Set()
  for (const order of rawOrderList.value || []) {
    if (String(order.orderStatus) !== '5' && order.tableNo) {
      set.add(order.tableNo)
    }
  }
  return [...set]
})
const availableTables = computed(() => {
  const tableMap = new Map()
  for (const table of tableList.value || []) {
    tableMap.set(table.tableNo, table)
  }
  for (const tableNo of ownedActiveTableNos.value) {
    if (!tableMap.has(tableNo)) {
      tableMap.set(tableNo, { tableNo, status: 1 })
    }
  }
  return [...tableMap.values()].sort((a, b) => String(a.tableNo).localeCompare(String(b.tableNo), 'zh-CN', { numeric: true }))
})

const formatCurrency = (amount) => `￥${Number(amount || 0).toFixed(2)}`
const formatDateTime = (value) => formatChinaDateTime(value)

const loadDishes = async () => {
  dishList.value = await getDishList() || []
}

const loadTables = async () => {
  tableList.value = await request({ url: '/table/list', method: 'get' }) || []
}

const loadMyOrders = async () => {
  rawOrderList.value = await getMyOrderList() || []
}

const loadBusiness = async () => {
  businessStatus.value = await getBusinessStatus()
}

const syncDefaultTable = () => {
  if (tableNo.value && availableTables.value.some((table) => table.tableNo === tableNo.value)) {
    return
  }
  tableNo.value = availableTables.value[0]?.tableNo || ''
}

const loadPageData = async () => {
  const results = await Promise.allSettled([
    loadDishes(),
    loadTables(),
    loadMyOrders(),
    loadBusiness()
  ])

  results.forEach((result) => {
    if (result.status === 'rejected') {
      console.error('customer load failed', result.reason)
    }
  })

  syncDefaultTable()
}

const addToCart = (dish) => {
  const existing = cartList.value.find((item) => item.id === dish.id)
  if (existing) {
    existing.quantity += 1
  } else {
    cartList.value.push({ ...dish, quantity: 1 })
  }
  ElMessage.success(`已加入 ${dish.dishName}`)
}

const removeFromCart = (index) => {
  cartList.value.splice(index, 1)
}

const submitOrder = async () => {
  if (!tableNo.value) {
    return ElMessage.warning('请选择桌号')
  }
  if (cartList.value.length === 0) {
    return ElMessage.warning('购物车为空')
  }

  orderLoading.value = true
  try {
    const items = cartList.value.map((item) => ({
      dishName: item.dishName,
      quantity: item.quantity
    }))
    await createOrder(tableNo.value, items, orderRemark.value)
    ElMessage.success('下单成功')
    cartList.value = []
    orderRemark.value = ''
    await Promise.allSettled([loadMyOrders(), loadTables(), loadBusiness()])
    syncDefaultTable()
  } finally {
    orderLoading.value = false
  }
}

const escapeHtml = (value = '') => value
  .replaceAll('&', '&amp;')
  .replaceAll('<', '&lt;')
  .replaceAll('>', '&gt;')
  .replaceAll('"', '&quot;')
  .replaceAll("'", '&#39;')

const viewOrderDetail = async (order) => {
  const items = order.itemList || []
  const remark = escapeHtml(order.orderRemark || '无')
  const html = `
    <div style="max-height: 420px; overflow-y: auto;">
      <div style="margin-bottom: 12px; padding: 10px 12px; background: #f5f7fa; border-radius: 8px;">
        <strong>订单备注：</strong>${remark}
      </div>
      ${items.map((item) => `
        <div style="display: flex; justify-content: space-between; padding: 8px 0; border-bottom: 1px solid #eee;">
          <span>${escapeHtml(item.dishName)}</span>
          <span>x${item.quantity}</span>
          <span style="color: #f56c6c;">${formatCurrency(item.price)}</span>
        </div>
      `).join('')}
    </div>
  `

  await ElMessageBox.alert(html, order.orderNo, {
    dangerouslyUseHTMLString: true
  })
}

const handleRemind = async (order) => {
  const targets = (order.sourceOrders || [order])
    .filter((item) => ['0', '1', '2', '3'].includes(String(item.orderStatus)))
    .map((item) => item.orderNo)

  if (!targets.length) {
    return ElMessage.warning('当前订单无需催餐')
  }

  await Promise.allSettled(targets.map((orderNo) => remindOrder(orderNo)))
  ElMessage.success(`桌号 ${order.tableNo} 的催餐提醒已发送`)
  await loadMyOrders()
}

const goToPayment = (order) => {
  router.push({
    path: '/payment',
    query: {
      tableNo: order.tableNo,
      orderNo: order.orderNo
    }
  })
}

const goToRecharge = () => {
  router.push('/recharge')
}

const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}

const mergeCustomerOrders = (orders) => {
  const completedOrders = []
  const activeGroupMap = new Map()

  for (const order of orders || []) {
    const status = String(order.orderStatus)
    if (status === '5') {
      completedOrders.push({
        ...order,
        unpaidAmount: 0,
        displayStatusText: '已完成已支付',
        displayStatusType: 'success',
        remindable: false,
        payable: false,
        sourceOrders: [order],
        itemList: normalizeItems(order.itemList || [])
      })
      continue
    }

    const key = String(order.tableNo || '')
    const group = activeGroupMap.get(key) || []
    group.push(order)
    activeGroupMap.set(key, group)
  }

  const activeOrders = Array.from(activeGroupMap.values()).map((group) => buildMergedOrder(group))
  return [...activeOrders, ...completedOrders].sort((a, b) => new Date(b.createTime) - new Date(a.createTime))
}

const buildMergedOrder = (orders) => {
  const sortedOrders = [...orders].sort((a, b) => new Date(a.createTime) - new Date(b.createTime))
  const totalAmount = sortedOrders.reduce((sum, order) => sum + Number(order.totalAmount || 0), 0)
  const unpaidAmount = sortedOrders
    .filter((order) => ['0', '2', '4'].includes(String(order.orderStatus)))
    .reduce((sum, order) => sum + Number(order.totalAmount || 0), 0)
  const orderRemark = sortedOrders
    .map((order) => order.orderRemark)
    .filter(Boolean)
    .join('\n')

  const activeStatuses = sortedOrders.map((order) => String(order.orderStatus))
  const anyCooking = activeStatuses.some((status) => ['2', '3'].includes(status))
  const anyCompletedUnpaid = activeStatuses.includes('4')
  const anyWaitingPaid = activeStatuses.includes('1')
  const anyUnpaid = activeStatuses.some((status) => ['0', '2', '4'].includes(status))

  let displayStatusText = '待制作未支付'
  let displayStatusType = 'info'
  if (anyCooking && anyUnpaid) {
    displayStatusText = '制作中（含待支付）'
    displayStatusType = 'warning'
  } else if (anyCooking) {
    displayStatusText = '制作中'
    displayStatusType = 'primary'
  } else if (anyCompletedUnpaid) {
    displayStatusText = '已完成待支付'
    displayStatusType = 'warning'
  } else if (anyWaitingPaid && !anyUnpaid) {
    displayStatusText = '待制作已支付'
    displayStatusType = 'warning'
  }

  return {
    id: sortedOrders[0].id,
    orderNo: sortedOrders.length > 1 ? `合并订单（${sortedOrders.length} 笔）` : sortedOrders[0].orderNo,
    tableNo: sortedOrders[0].tableNo,
    totalAmount,
    unpaidAmount,
    orderRemark,
    createTime: sortedOrders[0].createTime,
    displayStatusText,
    displayStatusType,
    remindable: activeStatuses.some((status) => ['0', '1', '2', '3'].includes(status)),
    payable: unpaidAmount > 0,
    sourceOrders: sortedOrders,
    itemList: normalizeItems(sortedOrders.flatMap((order) => order.itemList || []))
  }
}

const normalizeItems = (items) => {
  const itemMap = new Map()
  for (const item of items || []) {
    const key = `${item.dishName || ''}_${item.price || 0}`
    const existing = itemMap.get(key)
    if (existing) {
      existing.quantity += Number(item.quantity || 0)
    } else {
      itemMap.set(key, {
        dishName: item.dishName,
        price: Number(item.price || 0),
        quantity: Number(item.quantity || 0)
      })
    }
  }
  return Array.from(itemMap.values())
}

onMounted(async () => {
  await loadPageData()
  refreshTimer = window.setInterval(() => {
    void Promise.allSettled([loadMyOrders(), loadTables(), loadBusiness()]).then(syncDefaultTable)
  }, 30000)
})

onUnmounted(() => {
  if (refreshTimer) {
    window.clearInterval(refreshTimer)
  }
})
</script>

<style scoped>
.page {
  min-height: 100vh;
  background:
    radial-gradient(circle at top left, rgba(79, 124, 255, 0.12), transparent 24%),
    linear-gradient(180deg, #f4f8ff 0%, #edf3fb 48%, #e6edf8 100%);
}

.header {
  background: rgba(255, 255, 255, 0.88);
  backdrop-filter: blur(18px);
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 28px;
  min-height: 74px;
  box-shadow: 0 10px 34px rgba(22, 33, 58, 0.08);
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
}

.brand h2 {
  margin: 0;
}

.actions {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.main {
  padding: 28px;
}

.hero {
  display: flex;
  justify-content: space-between;
  gap: 24px;
  margin-bottom: 18px;
  padding: 28px 30px;
  border-radius: 28px;
  color: #fff;
  background: linear-gradient(135deg, rgba(63, 104, 235, 0.96) 0%, rgba(79, 124, 255, 0.92) 45%, rgba(69, 192, 255, 0.88) 100%);
  box-shadow: 0 24px 54px rgba(38, 82, 201, 0.24);
}

.hero h1 {
  margin: 0 0 10px;
}

.hero p {
  margin: 0;
}

.eyebrow {
  margin: 0 0 10px;
  font-size: 12px;
  letter-spacing: 0.22em;
  text-transform: uppercase;
  opacity: 0.78;
}

.hero-stats {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  align-items: flex-start;
}

.hero-stats span {
  padding: 10px 14px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.14);
}

.business-alert {
  margin-bottom: 18px;
  border-radius: 16px;
}

.panel {
  border-radius: 24px;
  border: 1px solid rgba(173, 188, 218, 0.2);
  box-shadow: 0 18px 40px rgba(20, 34, 65, 0.1);
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
}

.subtle {
  color: #909399;
  font-size: 13px;
}

.dish-col {
  margin-bottom: 16px;
}

.dish-card {
  border-radius: 20px;
  overflow: hidden;
}

.dish-image {
  width: 100%;
  height: 170px;
}

.dish-body {
  padding-top: 14px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.dish-body h4,
.price {
  margin: 0;
}

.price {
  color: #f56c6c;
  font-weight: 700;
  font-size: 22px;
}

.sticky-panel {
  position: sticky;
  top: 20px;
}

.cart-footer {
  margin-top: 18px;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.total-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 18px;
  border-radius: 16px;
  background: linear-gradient(135deg, #fff4f1 0%, #ffe7df 100%);
  margin-bottom: 10px;
}

.inline-actions {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

@media (max-width: 768px) {
  .header {
    padding: 14px 16px;
    flex-direction: column;
    gap: 12px;
    align-items: flex-start;
  }

  .main {
    padding: 16px;
  }

  .hero {
    flex-direction: column;
  }

  .sticky-panel {
    position: static;
  }
}
</style>
