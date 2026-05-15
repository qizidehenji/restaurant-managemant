<template>
  <div class="kitchen-container">
    <el-header class="header">
      <div class="logo">
        <el-icon :size="30" color="#3f68eb"><Food /></el-icon>
        <h2>后厨看板</h2>
      </div>
      <div class="header-actions">
        <el-button type="primary" @click="loadOrders">刷新订单</el-button>
        <span class="user-chip">{{ userStore.userInfo.username }}</span>
        <el-button type="danger" @click="handleLogout">退出登录</el-button>
      </div>
    </el-header>

    <el-main class="main-content">
      <section class="hero-panel">
        <div>
          <p class="hero-eyebrow">Kitchen Board</p>
          <h1>制作节奏总览</h1>
          <p>{{ businessStatus?.statusText || '默认营业时间 08:00 - 22:00' }}</p>
        </div>
        <div class="hero-badges">
          <span>待制作 {{ waitingCount }}</span>
          <span>制作中 {{ cookingCount }}</span>
          <span>已完成 {{ completedCount }}</span>
        </div>
      </section>

      <el-alert
        v-if="businessStatus"
        :type="businessStatus.open ? 'success' : 'info'"
        :title="businessStatus.open ? '餐厅营业中，后厨正常接单' : '餐厅当前未营业，但可继续处理已有订单'"
        :description="businessStatus.statusText"
        show-icon
        class="business-alert"
      />

      <el-card class="reminder-card">
        <template #header>
          <div class="section-header compact">
            <h3>催餐提醒</h3>
            <el-badge :value="reminderOrders.length" :max="99" />
          </div>
        </template>

        <el-empty v-if="!reminderOrders.length" description="暂无催餐提醒" :image-size="80" />
        <div v-else class="reminder-list">
          <div v-for="order in reminderOrders" :key="order.orderNo" class="reminder-item">
            <div>
              <strong>桌号 {{ order.tableNo }}</strong>
              <p>订单 {{ order.orderNo }}</p>
              <p>已催餐 {{ order.remindCount || 0 }} 次</p>
            </div>
            <el-button type="primary" plain size="small" @click="clearReminder(order)">处理提醒</el-button>
          </div>
        </div>
      </el-card>

      <div class="stats">
        <el-card class="stat-card waiting" shadow="hover" @click="activeTab = 'waiting'">
          <div class="stat-number">{{ waitingCount }}</div>
          <div class="stat-label">待制作</div>
        </el-card>
        <el-card class="stat-card cooking" shadow="hover" @click="activeTab = 'cooking'">
          <div class="stat-number">{{ cookingCount }}</div>
          <div class="stat-label">制作中</div>
        </el-card>
        <el-card class="stat-card completed" shadow="hover" @click="activeTab = 'completed'">
          <div class="stat-number">{{ completedCount }}</div>
          <div class="stat-label">已完成</div>
        </el-card>
      </div>

      <el-tabs v-model="activeTab" class="content-tabs">
        <el-tab-pane name="waiting" :label="`待制作 (${waitingCount})`">
          <el-empty v-if="!waitingOrders.length" description="暂无待制作订单" :image-size="100" />
          <div v-else class="order-grid">
            <el-card v-for="order in waitingOrders" :key="order.orderNo" class="order-card waiting">
              <div class="order-card-body">
                <div class="order-header">
                  <div>
                    <div class="table-no">桌号 {{ order.tableNo }}</div>
                    <div class="order-no">{{ order.orderNo }}</div>
                  </div>
                  <el-tag :type="order.remindCount ? 'warning' : 'info'">
                    {{ getStatusText(order.orderStatus) }}
                  </el-tag>
                </div>
                <div class="meta-line">下单时间：{{ formatTime(order.createTime) }}</div>
                <div class="meta-line">催餐次数：{{ order.remindCount || 0 }}</div>
                <div v-if="order.orderRemark" class="remark-box">
                  <span>点餐备注</span>
                  <p>{{ order.orderRemark }}</p>
                </div>
                <div class="item-list">
                  <div v-for="(item, index) in order.items || []" :key="index" class="item-row">
                    <span>{{ item.dishName }}</span>
                    <el-tag size="small">x{{ item.quantity }}</el-tag>
                  </div>
                </div>
                <div class="amount-line">金额：{{ formatCurrency(order.actualPay || order.totalAmount) }}</div>
                <div class="card-actions">
                  <el-button type="warning" @click="startCooking(order)">开始制作</el-button>
                  <el-button v-if="order.remindCount" type="primary" plain @click="clearReminder(order)">处理提醒</el-button>
                </div>
              </div>
            </el-card>
          </div>
        </el-tab-pane>

        <el-tab-pane name="cooking" :label="`制作中 (${cookingCount})`">
          <el-empty v-if="!cookingOrders.length" description="暂无制作中订单" :image-size="100" />
          <div v-else class="order-grid">
            <el-card v-for="order in cookingOrders" :key="order.orderNo" class="order-card cooking">
              <div class="order-card-body">
                <div class="order-header">
                  <div>
                    <div class="table-no">桌号 {{ order.tableNo }}</div>
                    <div class="order-no">{{ order.orderNo }}</div>
                  </div>
                  <el-tag :type="order.remindCount ? 'warning' : 'primary'">
                    {{ getStatusText(order.orderStatus) }}
                  </el-tag>
                </div>
                <div class="meta-line">下单时间：{{ formatTime(order.createTime) }}</div>
                <div class="meta-line">催餐次数：{{ order.remindCount || 0 }}</div>
                <div v-if="order.orderRemark" class="remark-box">
                  <span>点餐备注</span>
                  <p>{{ order.orderRemark }}</p>
                </div>
                <div class="item-list">
                  <div v-for="(item, index) in order.items || []" :key="index" class="item-row">
                    <span>{{ item.dishName }}</span>
                    <el-tag size="small">x{{ item.quantity }}</el-tag>
                  </div>
                </div>
                <div class="amount-line">金额：{{ formatCurrency(order.actualPay || order.totalAmount) }}</div>
                <div class="card-actions">
                  <el-button type="success" @click="completeCooking(order)">完成制作</el-button>
                  <el-button v-if="order.remindCount" type="primary" plain @click="clearReminder(order)">处理提醒</el-button>
                </div>
              </div>
            </el-card>
          </div>
        </el-tab-pane>

        <el-tab-pane name="completed" :label="`已完成 (${completedCount})`">
          <el-empty v-if="!completedOrders.length" description="暂无已完成订单" :image-size="100" />
          <div v-else class="order-grid">
            <el-card v-for="order in completedOrders" :key="order.orderNo" class="order-card completed">
              <div class="order-card-body">
                <div class="order-header">
                  <div>
                    <div class="table-no">桌号 {{ order.tableNo }}</div>
                    <div class="order-no">{{ order.orderNo }}</div>
                  </div>
                  <el-tag type="success">{{ getStatusText(order.orderStatus) }}</el-tag>
                </div>
                <div class="meta-line">下单时间：{{ formatTime(order.createTime) }}</div>
                <div class="meta-line">催餐次数：{{ order.remindCount || 0 }}</div>
                <div v-if="order.orderRemark" class="remark-box">
                  <span>点餐备注</span>
                  <p>{{ order.orderRemark }}</p>
                </div>
                <div class="item-list">
                  <div v-for="(item, index) in order.items || []" :key="index" class="item-row">
                    <span>{{ item.dishName }}</span>
                    <el-tag size="small">x{{ item.quantity }}</el-tag>
                  </div>
                </div>
                <div class="amount-line">金额：{{ formatCurrency(order.actualPay || order.totalAmount) }}</div>
              </div>
            </el-card>
          </div>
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
import { clearOrderReminder, getOrderItemList } from '@/api/order'
import request from '@/api/request'
import { formatChinaDateTime } from '@/utils/datetime'
import { Food } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const allOrders = ref([])
const activeTab = ref('waiting')
const businessStatus = ref(null)
let refreshTimer = null

const waitingOrders = computed(() => allOrders.value.filter((order) => ['0', '1'].includes(String(order.orderStatus))))
const cookingOrders = computed(() => allOrders.value.filter((order) => ['2', '3'].includes(String(order.orderStatus))))
const completedOrders = computed(() => allOrders.value.filter((order) => ['4', '5'].includes(String(order.orderStatus))))
const reminderOrders = computed(() => (
  allOrders.value.filter((order) => (order.remindCount || 0) > 0 && ['0', '1', '2', '3'].includes(String(order.orderStatus)))
))

const waitingCount = computed(() => waitingOrders.value.length)
const cookingCount = computed(() => cookingOrders.value.length)
const completedCount = computed(() => completedOrders.value.length)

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

const formatTime = (value) => {
  return formatChinaDateTime(value)
}

const loadBusiness = async () => {
  businessStatus.value = await getBusinessStatus()
}

const loadOrders = async () => {
  const [businessResult, ordersResult] = await Promise.allSettled([
    loadBusiness(),
    request({ url: '/order/list', method: 'get' })
  ])

  if (businessResult.status === 'rejected') {
    console.error('load kitchen business failed', businessResult.reason)
  }
  if (ordersResult.status === 'rejected') {
    console.error('load kitchen orders failed', ordersResult.reason)
    return
  }

  const orders = ordersResult.value || []
  const ordersWithItems = await Promise.all((orders).map(async (order) => {
    try {
      return {
        ...order,
        items: await getOrderItemList(order.orderNo)
      }
    } catch (error) {
      console.error('load order items failed', error)
      return {
        ...order,
        items: []
      }
    }
  }))

  allOrders.value = ordersWithItems
}

const updateOrderStatus = async (orderNo, status) => {
  await request({
    url: '/order/updateStatus',
    method: 'post',
    params: { orderNo, status }
  })
}

const startCooking = async (order) => {
  try {
    await ElMessageBox.confirm(`确认开始制作桌号 ${order.tableNo} 的订单吗？`, '提示', { type: 'info' })
    await updateOrderStatus(order.orderNo, String(order.orderStatus) === '0' ? '2' : '3')
    ElMessage.success('已开始制作')
    await loadOrders()
  } catch {}
}

const completeCooking = async (order) => {
  try {
    await ElMessageBox.confirm(`确认完成桌号 ${order.tableNo} 的订单吗？`, '提示', { type: 'success' })
    await updateOrderStatus(order.orderNo, String(order.orderStatus) === '2' ? '4' : '5')
    ElMessage.success('制作完成')
    await loadOrders()
  } catch {}
}

const clearReminder = async (order) => {
  await clearOrderReminder(order.orderNo)
  ElMessage.success('催餐提醒已处理')
  await loadOrders()
}

const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定退出登录吗？', '提示', { type: 'warning' })
    userStore.logout()
    router.push('/login')
  } catch {}
}

onMounted(async () => {
  await loadOrders()
  refreshTimer = window.setInterval(() => {
    void loadOrders()
  }, 30000)
})

onUnmounted(() => {
  if (refreshTimer) {
    window.clearInterval(refreshTimer)
  }
})
</script>

<style scoped>
.kitchen-container {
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
  background: linear-gradient(135deg, rgba(33, 68, 166, 0.96) 0%, rgba(64, 158, 255, 0.9) 48%, rgba(103, 194, 58, 0.88) 100%);
  box-shadow: 0 24px 54px rgba(32, 70, 165, 0.24);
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

.stats {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 18px;
  margin-bottom: 20px;
}

.stat-card {
  border-radius: 20px;
  text-align: center;
  cursor: pointer;
}

.stat-number {
  font-size: 42px;
  font-weight: 800;
  margin-bottom: 10px;
}

.stat-label {
  color: #606266;
}

.waiting .stat-number {
  color: #e6a23c;
}

.cooking .stat-number {
  color: #409eff;
}

.completed .stat-number {
  color: #67c23a;
}

.order-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 18px;
}

.order-card {
  border-radius: 22px;
}

.order-card-body {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.order-header {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  align-items: flex-start;
}

.table-no {
  font-size: 20px;
  font-weight: 800;
  color: #1f2d52;
}

.order-no,
.meta-line {
  color: #606266;
  font-size: 13px;
}

.remark-box {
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
}

.item-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 12px;
  border-radius: 12px;
  background: rgba(79, 124, 255, 0.05);
}

.amount-line {
  font-weight: 700;
  color: #f56c6c;
}

.card-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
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

  .stats {
    grid-template-columns: 1fr;
  }
}
</style>
