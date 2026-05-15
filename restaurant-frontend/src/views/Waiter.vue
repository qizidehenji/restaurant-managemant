<template>
  <div class="waiter-container">
    <el-header class="header">
      <div class="logo">
        <el-icon :size="30" color="#3f68eb"><Service /></el-icon>
        <h2>侍者工作台</h2>
      </div>
      <div class="header-actions">
        <el-button type="primary" @click="loadAllData">刷新</el-button>
        <span class="user-chip">{{ userStore.userInfo.username }}</span>
        <el-button type="danger" @click="handleLogout">退出登录</el-button>
      </div>
    </el-header>

    <el-main class="main-content">
      <section class="hero-panel">
        <div>
          <p class="hero-eyebrow">Service Station</p>
          <h1>{{ activeTab === 'order' ? '点餐与加菜' : '桌台与订单跟进' }}</h1>
          <p>{{ businessStatus?.statusText || '默认营业时间 08:00 - 22:00' }}</p>
        </div>
        <div class="hero-badges">
          <span>{{ tableList.length }} 张桌台</span>
          <span>{{ dishList.length }} 道菜</span>
          <span>{{ reminderList.length }} 条催餐提醒</span>
        </div>
      </section>

      <el-alert
        v-if="businessStatus"
        :type="businessStatus.open ? 'success' : 'warning'"
        :title="businessStatus.open ? '餐厅营业中，可继续代客下单' : '餐厅当前未营业，默认营业时间为 08:00 - 22:00'"
        :description="businessStatus.statusText"
        show-icon
        class="business-alert"
      />

      <el-card class="reminder-card">
        <template #header>
          <div class="section-header compact">
            <h3>催餐提醒</h3>
            <el-badge :value="reminderList.length" :max="99" />
          </div>
        </template>

        <el-empty v-if="!reminderList.length" description="暂无催餐提醒" :image-size="80" />
        <div v-else class="reminder-list">
          <div v-for="item in reminderList" :key="item.orderNo" class="reminder-item">
            <div>
              <strong>桌号 {{ item.tableNo }}</strong>
              <p>订单 {{ item.orderNo }}</p>
              <p>已催餐 {{ item.remindCount || 0 }} 次</p>
            </div>
            <el-button size="small" type="primary" @click="focusReminder(item)">查看</el-button>
          </div>
        </div>
      </el-card>

      <el-tabs v-model="activeTab" class="content-tabs">
        <el-tab-pane name="order" label="点餐">
          <el-row :gutter="20">
            <el-col :span="16">
              <el-card class="section-card">
                <div class="section-header">
                  <h3>选择桌台</h3>
                </div>
                <el-select v-model="orderTableNo" placeholder="请选择桌号" class="full-width">
                  <el-option
                    v-for="table in tableList"
                    :key="table.id"
                    :label="`桌号 ${table.tableNo}`"
                    :value="table.tableNo"
                  />
                </el-select>

                <div class="section-header inner-header">
                  <h3>菜品列表</h3>
                </div>
                <el-row :gutter="18">
                  <el-col
                    v-for="dish in dishList"
                    :key="dish.id"
                    :xs="24"
                    :sm="12"
                    :lg="8"
                    class="dish-col"
                  >
                    <el-card class="dish-card" shadow="hover" @click="addToCart(dish)">
                      <el-image :src="dish.imageUrl || dish.image" fit="cover" class="dish-image" />
                      <div class="dish-info">
                        <h4>{{ dish.dishName }}</h4>
                        <p>{{ formatCurrency(dish.price) }}</p>
                        <el-button type="primary">加入购物车</el-button>
                      </div>
                    </el-card>
                  </el-col>
                </el-row>
              </el-card>
            </el-col>

            <el-col :span="8">
              <el-card class="cart-card">
                <template #header>
                  <div class="section-header compact">
                    <h3>购物车</h3>
                    <el-badge :value="cartList.length" :max="99" />
                  </div>
                </template>

                <el-empty v-if="!cartList.length" description="购物车为空" :image-size="80" />
                <el-table v-else :data="cartList" size="small" max-height="280" class="modern-table">
                  <el-table-column prop="dishName" label="菜品" />
                  <el-table-column label="数量" width="110">
                    <template #default="scope">
                      <el-input-number v-model="scope.row.quantity" :min="1" size="small" />
                    </template>
                  </el-table-column>
                  <el-table-column label="操作" width="70">
                    <template #default="scope">
                      <el-button type="danger" size="small" circle @click.stop="removeFromCart(scope.$index)">
                        <el-icon><Delete /></el-icon>
                      </el-button>
                    </template>
                  </el-table-column>
                </el-table>

                <div class="cart-footer">
                  <div class="total-box">
                    <span>合计</span>
                    <strong>{{ formatCurrency(totalPrice) }}</strong>
                  </div>

                  <el-form-item label="点餐备注">
                    <el-input
                      v-model="orderRemark"
                      type="textarea"
                      :rows="3"
                      maxlength="500"
                      show-word-limit
                      placeholder="例如：少辣、不要葱花、餐后上甜品"
                    />
                  </el-form-item>

                  <el-button
                    type="success"
                    class="submit-btn"
                    :loading="orderLoading"
                    :disabled="businessStatus && !businessStatus.open"
                    @click="submitOrder"
                  >
                    提交订单
                  </el-button>
                </div>
              </el-card>
            </el-col>
          </el-row>
        </el-tab-pane>

        <el-tab-pane name="tables" label="桌台管理">
          <el-row :gutter="20">
            <el-col :span="16">
              <el-card class="section-card">
                <div class="section-header">
                  <h3>桌台状态</h3>
                  <el-radio-group v-model="tableFilter">
                    <el-radio-button value="all">全部</el-radio-button>
                    <el-radio-button value="empty">空闲</el-radio-button>
                    <el-radio-button value="occupied">使用中</el-radio-button>
                  </el-radio-group>
                </div>

                <div class="table-grid">
                  <div
                    v-for="table in filteredTables"
                    :key="table.id"
                    class="table-item"
                    :class="{ occupied: table.status === 'occupied', active: selectedTable?.id === table.id }"
                    @click="selectTable(table)"
                  >
                    <div class="table-no">桌号 {{ table.tableNo }}</div>
                    <el-tag :type="table.status === 'occupied' ? 'danger' : 'success'">
                      {{ table.status === 'occupied' ? '使用中' : '空闲' }}
                    </el-tag>
                  </div>
                </div>
              </el-card>
            </el-col>

            <el-col :span="8">
              <el-card class="detail-card">
                <template #header>
                  <div class="section-header compact">
                    <h3>{{ selectedTable ? `桌号 ${selectedTable.tableNo}` : '桌台详情' }}</h3>
                    <el-tag v-if="selectedTable" :type="selectedTable.status === 'occupied' ? 'danger' : 'success'">
                      {{ selectedTable.status === 'occupied' ? '使用中' : '空闲' }}
                    </el-tag>
                  </div>
                </template>

                <el-empty v-if="!selectedTable" description="请选择桌台" :image-size="90" />
                <el-empty v-else-if="!currentOrder" description="当前桌台暂无进行中的订单" :image-size="90" />
                <div v-else>
                  <div class="detail-item"><span>订单号</span><strong>{{ currentOrder.orderNo }}</strong></div>
                  <div class="detail-item"><span>订单状态</span><strong>{{ getStatusText(currentOrder.orderStatus) }}</strong></div>
                  <div class="detail-item"><span>订单金额</span><strong>{{ formatCurrency(currentOrder.totalAmount) }}</strong></div>
                  <div class="detail-item"><span>催餐次数</span><strong>{{ currentOrder.remindCount || 0 }}</strong></div>

                  <div class="remark-box">
                    <span>点餐备注</span>
                    <p>{{ currentOrder.orderRemark || '无' }}</p>
                  </div>

                  <div class="item-list">
                    <div v-for="(item, index) in orderItems" :key="index" class="item-row">
                      <span>{{ item.dishName }}</span>
                      <el-tag size="small">x{{ item.quantity }}</el-tag>
                    </div>
                  </div>

                  <div class="detail-actions">
                    <el-button type="warning" @click="callKitchen">催餐</el-button>
                    <el-button
                      v-if="currentOrder.remindCount"
                      type="primary"
                      plain
                      @click="clearReminder(currentOrder.orderNo)"
                    >
                      处理提醒
                    </el-button>
                    <el-button type="success" @click="goToPayment">去支付</el-button>
                  </div>
                </div>
              </el-card>
            </el-col>
          </el-row>
        </el-tab-pane>
      </el-tabs>
    </el-main>
  </div>
</template>

<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { getBusinessStatus } from '@/api/business'
import {
  clearOrderReminder,
  createOrder,
  getOrderItemList,
  getOrderList,
  getReminderList,
  remindOrder
} from '@/api/order'
import { getDishList } from '@/api/dish'
import request from '@/api/request'
import { Delete, Service } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const activeTab = ref('order')
const tableFilter = ref('all')
const tableList = ref([])
const dishList = ref([])
const cartList = ref([])
const orderTableNo = ref('')
const orderRemark = ref('')
const orderLoading = ref(false)
const selectedTable = ref(null)
const currentOrder = ref(null)
const orderItems = ref([])
const businessStatus = ref(null)
const reminderList = ref([])

let refreshTimer = null

const totalPrice = computed(() => cartList.value.reduce((sum, item) => sum + Number(item.price || 0) * item.quantity, 0))

const filteredTables = computed(() => {
  if (tableFilter.value === 'all') {
    return tableList.value
  }
  return tableList.value.filter((table) => table.status === tableFilter.value)
})

const statusTextMap = {
  '0': '待制作未支付',
  '1': '待制作已支付',
  '2': '制作中未支付',
  '3': '制作中已支付',
  '4': '已完成未支付',
  '5': '已完成已支付'
}

const getStatusText = (status) => statusTextMap[String(status)] || String(status)

const formatCurrency = (amount) => `￥${Number(amount || 0).toFixed(2)}`

const loadBusiness = async () => {
  businessStatus.value = await getBusinessStatus()
}

const loadTables = async () => {
  const res = await request({ url: '/table/listAll', method: 'get' })
  tableList.value = (res || []).map((table) => ({
    ...table,
    status: table.status === 1 || table.status === '1' ? 'occupied' : 'empty'
  }))

  if (!orderTableNo.value && tableList.value.length) {
    orderTableNo.value = tableList.value[0].tableNo
  }
}

const loadDishes = async () => {
  dishList.value = await getDishList()
}

const loadReminderList = async () => {
  reminderList.value = await getReminderList()
}

const loadTableOrder = async (table) => {
  if (!table) {
    currentOrder.value = null
    orderItems.value = []
    return
  }

  try {
    const orders = await getOrderList(table.tableNo)
    const activeOrder = (orders || []).find((order) => ['0', '1', '2', '3', '4'].includes(String(order.orderStatus)))

    if (!activeOrder) {
      currentOrder.value = null
      orderItems.value = []
      return
    }

    currentOrder.value = activeOrder
    orderItems.value = await getOrderItemList(activeOrder.orderNo)
  } catch (error) {
    console.error('load table order failed', error)
  }
}

const loadAllData = async () => {
  const results = await Promise.allSettled([
    loadBusiness(),
    loadTables(),
    loadDishes(),
    loadReminderList()
  ])

  results.forEach((result) => {
    if (result.status === 'rejected') {
      console.error('waiter load failed', result.reason)
    }
  })

  if (selectedTable.value) {
    const latest = tableList.value.find((item) => item.tableNo === selectedTable.value.tableNo)
    if (latest) {
      selectedTable.value = latest
    }
    await loadTableOrder(selectedTable.value)
  }
}

const addToCart = (dish) => {
  const existing = cartList.value.find((item) => item.id === dish.id)
  if (existing) {
    existing.quantity += 1
  } else {
    cartList.value.push({ ...dish, quantity: 1 })
  }
  ElMessage.success(`已添加 ${dish.dishName}`)
}

const removeFromCart = (index) => {
  cartList.value.splice(index, 1)
}

const submitOrder = async () => {
  if (!orderTableNo.value) {
    return ElMessage.warning('请选择桌号')
  }
  if (!cartList.value.length) {
    return ElMessage.warning('购物车为空')
  }

  orderLoading.value = true
  try {
    const items = cartList.value.map((item) => ({
      dishName: item.dishName,
      quantity: item.quantity
    }))
    await createOrder(orderTableNo.value, items, orderRemark.value)
    ElMessage.success('下单成功')
    cartList.value = []
    orderRemark.value = ''
    await loadAllData()
  } finally {
    orderLoading.value = false
  }
}

const selectTable = async (table) => {
  selectedTable.value = table
  await loadTableOrder(table)
}

const focusReminder = async (reminder) => {
  activeTab.value = 'tables'
  const table = tableList.value.find((item) => item.tableNo === reminder.tableNo)
  if (table) {
    await selectTable(table)
  }
}

const callKitchen = async () => {
  if (!currentOrder.value) {
    return
  }

  await remindOrder(currentOrder.value.orderNo)
  ElMessage.success('催餐提醒已发送给后厨和侍者')
  await Promise.allSettled([
    loadReminderList(),
    selectedTable.value ? loadTableOrder(selectedTable.value) : Promise.resolve()
  ])
}

const clearReminder = async (orderNo) => {
  await clearOrderReminder(orderNo)
  ElMessage.success('催餐提醒已处理')
  await Promise.allSettled([
    loadReminderList(),
    selectedTable.value ? loadTableOrder(selectedTable.value) : Promise.resolve()
  ])
}

const goToPayment = () => {
  if (!currentOrder.value || !selectedTable.value) {
    return
  }

  router.push({
    path: '/payment',
    query: {
      tableNo: selectedTable.value.tableNo,
      orderNo: currentOrder.value.orderNo,
      totalAmount: currentOrder.value.totalAmount
    }
  })
}

const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定退出登录吗？', '提示', { type: 'warning' })
    userStore.logout()
    router.push('/login')
  } catch {}
}

onMounted(async () => {
  await loadAllData()
  refreshTimer = window.setInterval(() => {
    void loadAllData()
  }, 30000)
})

onUnmounted(() => {
  if (refreshTimer) {
    window.clearInterval(refreshTimer)
  }
})
</script>

<style scoped>
.waiter-container {
  min-height: 100vh;
  background:
    radial-gradient(circle at top left, rgba(79, 124, 255, 0.12), transparent 24%),
    linear-gradient(180deg, #f4f8ff 0%, #edf3fb 48%, #e7edf8 100%);
}

.header {
  background: rgba(255, 255, 255, 0.84);
  backdrop-filter: blur(18px);
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 28px;
  min-height: 74px;
  box-shadow: 0 10px 34px rgba(20, 34, 65, 0.08);
}

.logo {
  display: flex;
  align-items: center;
  gap: 12px;
}

.logo h2 {
  margin: 0;
  color: #1f2d52;
}

.header-actions {
  display: flex;
  gap: 12px;
  align-items: center;
  flex-wrap: wrap;
}

.user-chip {
  padding: 10px 14px;
  border-radius: 999px;
  background: rgba(79, 124, 255, 0.08);
  color: #42506b;
}

.main-content {
  padding: 28px;
}

.hero-panel {
  display: flex;
  justify-content: space-between;
  gap: 20px;
  align-items: flex-end;
  border-radius: 28px;
  padding: 28px 30px;
  margin-bottom: 20px;
  color: #fff;
  background: linear-gradient(135deg, rgba(36, 74, 191, 0.96) 0%, rgba(79, 124, 255, 0.92) 48%, rgba(31, 200, 166, 0.9) 100%);
  box-shadow: 0 24px 54px rgba(33, 72, 186, 0.24);
}

.hero-panel h1 {
  margin: 0 0 10px;
  font-size: 34px;
}

.hero-panel p {
  margin: 0;
  color: rgba(255, 255, 255, 0.84);
}

.hero-eyebrow {
  font-size: 12px;
  letter-spacing: 0.22em;
  text-transform: uppercase;
  margin-bottom: 10px;
}

.hero-badges {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.hero-badges span {
  padding: 10px 14px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.14);
}

.business-alert,
.reminder-card,
.section-card,
.cart-card,
.detail-card,
.content-tabs {
  border-radius: 22px;
  margin-bottom: 20px;
}

.content-tabs {
  background: rgba(255, 255, 255, 0.86);
  padding: 20px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
}

.section-header h3 {
  margin: 0;
}

.compact {
  margin-bottom: 0;
}

.inner-header {
  margin: 24px 0 16px;
}

.full-width {
  width: 100%;
}

.reminder-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.reminder-item {
  display: flex;
  justify-content: space-between;
  gap: 14px;
  align-items: center;
  padding: 14px 16px;
  border-radius: 16px;
  background: rgba(230, 162, 60, 0.08);
}

.reminder-item p {
  margin: 4px 0 0;
  color: #606266;
}

.dish-col {
  margin-bottom: 18px;
}

.dish-card {
  border-radius: 20px;
  overflow: hidden;
  cursor: pointer;
}

.dish-image {
  width: 100%;
  height: 180px;
}

.dish-info {
  padding-top: 14px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.dish-info h4,
.dish-info p {
  margin: 0;
}

.dish-info p {
  color: #f56c6c;
  font-weight: 700;
  font-size: 22px;
}

.cart-footer {
  margin-top: 18px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.total-box {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 18px;
  border-radius: 16px;
  background: linear-gradient(135deg, #fff4f1 0%, #ffe7df 100%);
}

.submit-btn {
  width: 100%;
}

.table-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));
  gap: 16px;
}

.table-item {
  padding: 18px 16px;
  border-radius: 18px;
  border: 1px solid rgba(144, 147, 153, 0.2);
  background: #fff;
  cursor: pointer;
  transition: all 0.2s ease;
}

.table-item:hover,
.table-item.active {
  transform: translateY(-2px);
  box-shadow: 0 14px 30px rgba(63, 104, 235, 0.12);
  border-color: rgba(63, 104, 235, 0.28);
}

.table-item.occupied {
  background: rgba(245, 108, 108, 0.04);
}

.table-no {
  font-size: 20px;
  font-weight: 700;
  color: #1f2d52;
  margin-bottom: 10px;
}

.detail-item {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  padding: 12px 0;
  border-bottom: 1px dashed rgba(144, 147, 153, 0.25);
}

.remark-box {
  margin-top: 16px;
  padding: 14px;
  border-radius: 14px;
  background: rgba(79, 124, 255, 0.05);
}

.remark-box span {
  display: block;
  margin-bottom: 8px;
  color: #909399;
}

.remark-box p {
  margin: 0;
  white-space: pre-wrap;
}

.item-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-top: 16px;
}

.item-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 12px;
  border-radius: 12px;
  background: rgba(79, 124, 255, 0.05);
}

.detail-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  margin-top: 18px;
}

@media (max-width: 768px) {
  .header {
    padding: 14px 16px;
    flex-direction: column;
    gap: 12px;
    align-items: flex-start;
  }

  .main-content {
    padding: 16px;
  }

  .hero-panel {
    flex-direction: column;
    align-items: flex-start;
  }

  .content-tabs {
    padding: 14px;
  }
}
</style>
