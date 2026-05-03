<template>
  <div class="kitchen-container">
    <!-- 顶部导航 -->
    <el-header class="header">
      <div class="header-left">
        <div class="logo">
          <el-icon :size="32" color="#667eea"><Food /></el-icon>
          <h2>后厨管理</h2>
        </div>
      </div>
      <div class="header-right">
        <el-button type="primary" size="default" @click="loadOrders" class="action-btn">
          <el-icon><Refresh /></el-icon>
          刷新订单
        </el-button>
        <div class="user-info">
          <el-avatar :size="32" class="user-avatar">
            {{ userStore.userInfo.username?.charAt(0)?.toUpperCase() }}
          </el-avatar>
          <span>厨师：{{ userStore.userInfo.username }}</span>
        </div>
        <el-button type="danger" size="default" @click="handleLogout" class="action-btn">
          <el-icon><SwitchButton /></el-icon>
          退出
        </el-button>
      </div>
    </el-header>

    <el-main class="main-content">
      <section class="hero-panel fade-in">
        <div>
          <p class="hero-eyebrow">Kitchen Board</p>
          <h1 class="hero-title">后厨制作节奏总览</h1>
          <p class="hero-description">把等待、制作中、已完成三段流程做成更清晰的生产面板。</p>
        </div>
        <div class="hero-badges">
          <span class="hero-badge">等待 {{ waitingCount }}</span>
          <span class="hero-badge">制作中 {{ cookingCount }}</span>
          <span class="hero-badge">完成 {{ completedCount }}</span>
        </div>
      </section>
      <!-- 统计卡片 -->
      <div class="stats fade-in">
        <el-card
            class="stat-card waiting"
            @click="activeTab = 'waiting'"
            shadow="hover"
        >
          <div class="stat-icon">
            <el-icon :size="40"><Clock /></el-icon>
          </div>
          <div class="stat-number">{{ waitingCount }}</div>
          <div class="stat-label">等候订单</div>
        </el-card>

        <el-card
            class="stat-card cooking"
            @click="activeTab = 'cooking'"
            shadow="hover"
        >
          <div class="stat-icon">
            <el-icon :size="40"><Loading /></el-icon>
          </div>
          <div class="stat-number">{{ cookingCount }}</div>
          <div class="stat-label">正在制作</div>
        </el-card>

        <el-card
            class="stat-card completed"
            @click="activeTab = 'completed'"
            shadow="hover"
        >
          <div class="stat-icon">
            <el-icon :size="40"><CircleCheck /></el-icon>
          </div>
          <div class="stat-number">{{ completedCount }}</div>
          <div class="stat-label">制作完成</div>
        </el-card>
      </div>

      <!-- Tab切换 -->
      <el-tabs v-model="activeTab" class="orders-tabs fade-in">
        <!-- Tab 1: 等候订单（状态0和1） -->
        <el-tab-pane name="waiting">
          <template #label>
            <span class="tab-label">
              <el-icon><Clock /></el-icon>
              等候订单 ({{ waitingCount }})
            </span>
          </template>

          <el-empty
              v-if="waitingOrders.length === 0"
              description="暂无等候订单"
              :image-size="150"
          />

          <div v-else class="order-grid">
            <el-card
                v-for="order in waitingOrders"
                :key="order.orderNo"
                class="order-card waiting"
                shadow="hover"
            >
              <div class="order-header">
                <div class="table-info">
                  <el-icon :size="24" color="#e6a23c"><CoffeeCup /></el-icon>
                  <span class="table-no">桌号 {{ order.tableNo }}</span>
                </div>
                <el-tag
                    :type="order.orderStatus === '0' ? 'info' : 'success'"
                    size="default"
                    effect="light"
                >
                  {{ order.orderStatus === '0' ? '未支付' : '已支付' }}
                </el-tag>
              </div>

              <div class="order-no">
                <el-icon><Ticket /></el-icon>
                {{ order.orderNo }}
              </div>

              <div class="order-time">
                <el-icon><Clock /></el-icon>
                {{ order.orderStatus === '0' ? '下单' : '支付' }}时间:
                {{ formatTime(order.orderStatus === '0' ? order.createTime : order.payTime) }}
              </div>

              <el-divider />

              <div class="dish-list">
                <div v-for="(item, index) in order.items" :key="index" class="dish-item">
                  <span class="dish-name">{{ item.dishName }}</span>
                  <el-tag size="small" type="danger" effect="plain">
                    x{{ item.quantity }}
                  </el-tag>
                </div>
              </div>

              <div class="order-footer">
                <el-tag
                    :type="order.orderStatus === '0' ? 'warning' : 'success'"
                    size="default"
                    effect="light"
                >
                  {{ order.orderStatus === '0' ? '待制作-未支付' : '待制作-已支付' }}
                </el-tag>
                <div class="amount-display">
                  <span class="currency">¥</span>
                  <span class="amount">{{ (order.actualPay || order.totalAmount)?.toFixed(2) || '0.00' }}</span>
                </div>
              </div>

              <div class="order-actions">
                <el-button
                    type="warning"
                    size="large"
                    @click="startCooking(order)"
                    class="action-btn-start"
                >
                  <el-icon><VideoPlay /></el-icon>
                  开始制作
                </el-button>
              </div>
            </el-card>
          </div>
        </el-tab-pane>

        <!-- Tab 2: 正在制作（状态2和3） -->
        <el-tab-pane name="cooking">
          <template #label>
            <span class="tab-label">
              <el-icon><Loading /></el-icon>
              正在制作 ({{ cookingCount }})
            </span>
          </template>

          <el-empty
              v-if="cookingOrders.length === 0"
              description="暂无正在制作的订单"
              :image-size="150"
          />

          <div v-else class="order-grid">
            <el-card
                v-for="order in cookingOrders"
                :key="order.orderNo"
                class="order-card cooking"
                shadow="hover"
            >
              <div class="order-header">
                <div class="table-info">
                  <el-icon :size="24" color="#409eff"><CoffeeCup /></el-icon>
                  <span class="table-no">桌号 {{ order.tableNo }}</span>
                </div>
                <el-tag
                    :type="order.orderStatus === '2' ? 'warning' : 'primary'"
                    size="default"
                    effect="light"
                >
                  {{ order.orderStatus === '2' ? '未支付' : '已支付' }}
                </el-tag>
              </div>

              <div class="order-no">
                <el-icon><Ticket /></el-icon>
                {{ order.orderNo }}
              </div>

              <div class="order-time">
                <el-icon><Clock /></el-icon>
                开始时间: {{ formatTime(order.startTime) }}
              </div>

              <el-divider />

              <div class="dish-list">
                <div v-for="(item, index) in order.items" :key="index" class="dish-item">
                  <span class="dish-name">{{ item.dishName }}</span>
                  <el-tag size="small" type="danger" effect="plain">
                    x{{ item.quantity }}
                  </el-tag>
                </div>
              </div>

              <div class="order-footer">
                <el-tag
                    :type="order.orderStatus === '2' ? 'warning' : 'success'"
                    size="default"
                    effect="light"
                >
                  {{ order.orderStatus === '2' ? '制作中-未支付' : '制作中-已支付' }}
                </el-tag>
                <div class="amount-display">
                  <span class="currency">¥</span>
                  <span class="amount">{{ (order.actualPay || order.totalAmount)?.toFixed(2) || '0.00' }}</span>
                </div>
              </div>

              <div class="order-actions">
                <el-button
                    type="success"
                    size="large"
                    @click="completeCooking(order)"
                    class="action-btn-complete"
                >
                  <el-icon><Check /></el-icon>
                  完成制作
                </el-button>
              </div>
            </el-card>
          </div>
        </el-tab-pane>

        <!-- Tab 3: 制作完成（状态4和5） -->
        <el-tab-pane name="completed">
          <template #label>
            <span class="tab-label">
              <el-icon><CircleCheck /></el-icon>
              制作完成 ({{ completedCount }})
            </span>
          </template>

          <el-empty
              v-if="completedOrders.length === 0"
              description="今日暂无已完成订单"
              :image-size="150"
          />

          <div v-else class="order-grid">
            <el-card
                v-for="order in completedOrders"
                :key="order.orderNo"
                class="order-card completed"
                shadow="hover"
            >
              <div class="order-header">
                <div class="table-info">
                  <el-icon :size="24" color="#67c23a"><CoffeeCup /></el-icon>
                  <span class="table-no">桌号 {{ order.tableNo }}</span>
                </div>
                <el-tag
                    :type="order.orderStatus === '4' ? 'warning' : 'success'"
                    size="default"
                    effect="light"
                >
                  {{ order.orderStatus === '4' ? '未支付' : '已支付' }}
                </el-tag>
              </div>

              <div class="order-no">
                <el-icon><Ticket /></el-icon>
                {{ order.orderNo }}
              </div>

              <div class="order-time">
                <el-icon><Clock /></el-icon>
                完成时间: {{ formatTime(order.completeTime) }}
              </div>

              <el-divider />

              <div class="dish-list">
                <div v-for="(item, index) in order.items" :key="index" class="dish-item">
                  <span class="dish-name">{{ item.dishName }}</span>
                  <el-tag size="small" type="danger" effect="plain">
                    x{{ item.quantity }}
                  </el-tag>
                </div>
              </div>

              <div class="order-footer">
                <el-tag
                    :type="order.orderStatus === '4' ? 'warning' : 'success'"
                    size="default"
                    effect="light"
                >
                  {{ order.orderStatus === '4' ? '已完成-未支付' : '已完成-已支付' }}
                </el-tag>
                <div class="amount-display">
                  <span class="currency">¥</span>
                  <span class="amount">{{ (order.actualPay || order.totalAmount)?.toFixed(2) || '0.00' }}</span>
                </div>
              </div>
            </el-card>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-main>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import request from '@/api/request'
import { getOrderItemList } from '@/api/order'
import {
  Food,
  Refresh,
  SwitchButton,
  Clock,
  Loading,
  CircleCheck,
  CoffeeCup,
  Ticket,
  VideoPlay,
  Check
} from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const allOrders = ref([])
const activeTab = ref('waiting')

// Tab 1: 等候订单（状态0和1）
const waitingOrders = computed(() => {
  return allOrders.value.filter(o => o.orderStatus === '0' || o.orderStatus === '1')
})

// Tab 2: 正在制作（状态2和3）
const cookingOrders = computed(() => {
  return allOrders.value.filter(o => o.orderStatus === '2' || o.orderStatus === '3')
})

// Tab 3: 制作完成（状态4和5，且是今天完成的）
const completedOrders = computed(() => {
  return allOrders.value.filter(o =>
      (o.orderStatus === '4' || o.orderStatus === '5') && isToday(o.completeTime)
  )
})

const waitingCount = computed(() => waitingOrders.value.length)
const cookingCount = computed(() => cookingOrders.value.length)
const completedCount = computed(() => completedOrders.value.length)


const loadOrders = async () => {
  try {
    const orders = await request({ url: '/order/list', method: 'get' })

    console.log('=== 后厨加载订单 ===', orders)

    if (!orders || orders.length === 0) {
      allOrders.value = []
      return
    }

    // 打印每个订单的状态
    console.log('=== 订单状态详情 ===')
    orders.forEach(order => {
      console.log(`订单 ${order.orderNo}: status=${order.orderStatus}, tableNo=${order.tableNo}`)
    })

    const ordersWithItems = await Promise.all(
        orders.map(async (order) => {
          try {
            const items = await getOrderItemList(order.orderNo)
            return {
              ...order,
              items: items || []
            }
          } catch (e) {
            console.error('获取订单详情失败:', e)
            return { ...order, items: [] }
          }
        })
    )

    allOrders.value = ordersWithItems

    console.log('=== 订单状态分布 ===', {
      waiting: waitingOrders.value.length,
      cooking: cookingOrders.value.length,
      completed: completedOrders.value.length,
      total: allOrders.value.length
    })

    // 统计各种状态的数量
    const statusCount = {}
    allOrders.value.forEach(order => {
      const status = order.orderStatus
      statusCount[status] = (statusCount[status] || 0) + 1
    })
    console.log('=== 各状态数量 ===', statusCount)
  } catch (e) {
    console.error('加载订单失败:', e)
    ElMessage.error('加载订单失败')
  }
}

const startCooking = async (order) => {
  try {
    await ElMessageBox.confirm(
        `确认开始制作桌号 ${order.tableNo} 的订单？`,
        '提示',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'info'
        }
    )

    // 0 -> 2, 1 -> 3
    const newStatus = order.orderStatus === '0' ? '2' : '3'

    await request({
      url: '/order/updateStatus',
      method: 'post',
      params: {
        orderNo: order.orderNo,
        status: newStatus
      }
    })

    ElMessage.success('已开始制作')
    await loadOrders()
  } catch (e) {
    if (e !== 'cancel') {
      console.error('更新订单状态失败:', e)
      ElMessage.error('操作失败')
    }
  }
}

const completeCooking = async (order) => {
  try {
    await ElMessageBox.confirm(
        `确认完成桌号 ${order.tableNo} 的订单？`,
        '提示',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'success'
        }
    )

    console.log('=== 完成制作调试信息 ===')
    console.log('订单号:', order.orderNo)
    console.log('当前状态:', order.orderStatus)
    console.log('桌号:', order.tableNo)

    // 2 -> 4, 3 -> 5
    const newStatus = order.orderStatus === '2' ? '4' : '5'

    console.log('新状态:', newStatus)

    await request({
      url: '/order/updateStatus',
      method: 'post',
      params: {
        orderNo: order.orderNo,
        status: newStatus
      }
    })

    ElMessage.success('制作完成')
    await loadOrders()
  } catch (e) {
    if (e !== 'cancel') {
      console.error('更新订单状态失败:', e)
      ElMessage.error('操作失败：' + (e.message || '未知错误'))
    }
  }
}

const isToday = (dateStr) => {
  if (!dateStr) return false
  const orderDate = new Date(dateStr).toDateString()
  return orderDate === new Date().toDateString()
}

const formatTime = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN', {
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}

onMounted(() => {
  loadOrders()
  setInterval(loadOrders, 30000)
})
</script>

<style scoped>
.kitchen-container {
  min-height: 100vh;
  background:
    radial-gradient(circle at top left, rgba(79, 124, 255, 0.12), transparent 24%),
    linear-gradient(180deg, #f4f8ff 0%, #edf3fb 48%, #e7edf8 100%);
}

/* 顶部导航 */
.header {
  background: rgba(255, 255, 255, 0.84);
  backdrop-filter: blur(18px);
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 30px;
  min-height: 74px;
  box-shadow: 0 10px 34px rgba(20, 34, 65, 0.08);
  border-bottom: 1px solid rgba(167, 181, 211, 0.2);
}

.header-left .logo {
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-left h2 {
  margin: 0;
  font-size: 24px;
  font-weight: 800;
  background: linear-gradient(135deg, #3554d1 0%, #45c0ff 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

.header-right {
  display: flex;
  gap: 15px;
  align-items: center;
  flex-wrap: wrap;
  justify-content: flex-end;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  border-radius: 14px;
  min-height: 42px;
  font-weight: 600;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 16px;
  background: rgba(79, 124, 255, 0.08);
  border: 1px solid rgba(79, 124, 255, 0.12);
  border-radius: 14px;
  color: #42506b;
}

.user-avatar {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  font-weight: 600;
}

/* 主内容区 */
.main-content {
  padding: 28px;
}

.hero-panel {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  gap: 24px;
  margin-bottom: 22px;
  padding: 28px 30px;
  border-radius: 28px;
  background:
    radial-gradient(circle at top right, rgba(103, 194, 58, 0.18), transparent 24%),
    linear-gradient(135deg, rgba(33, 68, 166, 0.96) 0%, rgba(64, 158, 255, 0.9) 48%, rgba(103, 194, 58, 0.88) 100%);
  color: #fff;
  box-shadow: 0 24px 54px rgba(32, 70, 165, 0.24);
}

.hero-eyebrow {
  margin: 0 0 10px;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.22em;
  text-transform: uppercase;
  opacity: 0.78;
}

.hero-title {
  margin: 0 0 10px;
  font-size: 34px;
  font-weight: 800;
  line-height: 1.05;
}

.hero-description {
  margin: 0;
  max-width: 560px;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.82);
}

.hero-badges {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  justify-content: flex-end;
}

.hero-badge {
  padding: 10px 14px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.14);
  border: 1px solid rgba(255, 255, 255, 0.18);
  backdrop-filter: blur(10px);
  font-size: 13px;
  font-weight: 700;
}

/* 统计卡片 */
.stats {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
  margin-bottom: 30px;
}

.stat-card {
  text-align: center;
  padding: 30px 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  border-radius: 24px;
  border: 1px solid rgba(173, 188, 218, 0.2);
  background: rgba(255, 255, 255, 0.88);
  box-shadow: 0 16px 38px rgba(20, 34, 65, 0.08);
}

.stat-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 24px 46px rgba(20, 34, 65, 0.14);
}

.stat-icon {
  margin-bottom: 15px;
  opacity: 0.8;
}

.stat-card.waiting .stat-icon {
  color: #e6a23c;
}

.stat-card.cooking .stat-icon {
  color: #409eff;
}

.stat-card.completed .stat-icon {
  color: #67c23a;
}

.stat-number {
  font-size: 46px;
  font-weight: 800;
  margin-bottom: 10px;
}

.stat-card.waiting .stat-number {
  color: #e6a23c;
}

.stat-card.cooking .stat-number {
  color: #409eff;
}

.stat-card.completed .stat-number {
  color: #67c23a;
}

.stat-label {
  font-size: 15px;
  color: #909399;
  font-weight: 500;
}

/* Tabs 样式 */
.orders-tabs {
  background: rgba(255, 255, 255, 0.84);
  border-radius: 26px;
  padding: 24px;
  border: 1px solid rgba(180, 193, 218, 0.2);
  box-shadow: 0 18px 42px rgba(20, 34, 65, 0.08);
  backdrop-filter: blur(12px);
}

.orders-tabs :deep(.el-tabs__header) {
  margin-bottom: 25px;
}

.tab-label {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
  font-weight: 500;
}

/* 订单网格 */
.order-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(340px, 1fr));
  gap: 20px;
  margin-top: 20px;
}

/* 订单卡片 */
.order-card {
  transition: all 0.3s ease;
  border-radius: 22px;
  overflow: hidden;
  border: 1px solid rgba(173, 188, 218, 0.2);
  position: relative;
  background: rgba(255, 255, 255, 0.92);
  box-shadow: 0 14px 34px rgba(20, 34, 65, 0.08);
}

.order-card::before {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 5px;
}

.order-card.waiting::before {
  background: linear-gradient(180deg, #e6a23c 0%, #f5dab1 100%);
}

.order-card.cooking::before {
  background: linear-gradient(180deg, #409eff 0%, #a0cfff 100%);
}

.order-card.completed::before {
  background: linear-gradient(180deg, #67c23a 0%, #b3e19d 100%);
}

.order-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 22px 44px rgba(20, 34, 65, 0.14);
}

.order-card.completed {
  opacity: 0.95;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.table-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.table-no {
  font-size: 20px;
  font-weight: 700;
  color: #303133;
}

.order-no {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #909399;
  margin-bottom: 8px;
}

.order-time {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #909399;
}

.dish-list {
  max-height: 250px;
  overflow-y: auto;
  padding: 12px 0;
}

.dish-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 12px;
  margin: 6px 0;
  background: rgba(79, 124, 255, 0.05);
  border-radius: 12px;
  transition: all 0.3s;
}

.dish-item:hover {
  background: rgba(79, 124, 255, 0.1);
  transform: translateX(5px);
}

.dish-name {
  font-size: 15px;
  color: #606266;
  font-weight: 500;
}

.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px solid rgba(184, 193, 212, 0.28);
}

.amount-display {
  display: flex;
  align-items: baseline;
  gap: 2px;
}

.currency {
  font-size: 18px;
  color: #f56c6c;
  font-weight: 600;
}

.amount {
  font-size: 24px;
  color: #f56c6c;
  font-weight: 700;
}

.order-actions {
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px solid rgba(184, 193, 212, 0.28);
}

.action-btn-start,
.action-btn-complete {
  width: 100%;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.action-btn-start {
  background: linear-gradient(135deg, #e6a23c 0%, #f5dab1 100%);
  border: none;
  color: white;
}

.action-btn-complete {
  background: linear-gradient(135deg, #67c23a 0%, #b3e19d 100%);
  border: none;
  color: white;
}

/* 动画 */
@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.fade-in {
  animation: fadeIn 0.6s ease-out;
}

/* 响应式 */
@media (max-width: 768px) {
  .header {
    padding: 0 15px;
    height: auto;
    padding-top: 12px;
    padding-bottom: 12px;
    align-items: flex-start;
    flex-direction: column;
    gap: 12px;
  }

  .header-left h2 {
    font-size: 18px;
  }

  .main-content {
    padding: 15px;
  }

  .hero-panel {
    padding: 22px 20px;
    flex-direction: column;
    align-items: flex-start;
  }

  .hero-title {
    font-size: 28px;
  }

  .stats {
    grid-template-columns: 1fr;
  }

  .order-grid {
    grid-template-columns: 1fr;
  }
}
</style>
