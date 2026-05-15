<template>
  <div class="cashier-container">
    <el-header class="header">
      <div class="header-left">
        <div class="logo">
          <el-icon :size="32" color="#667eea"><Money /></el-icon>
          <h2>收银台</h2>
        </div>
      </div>
      <div class="header-right">
        <el-button type="warning" size="default" @click="goToRecharge" class="action-btn">
          <el-icon><Wallet /></el-icon>
          会员充值
        </el-button>
        <div class="user-info">
          <el-avatar :size="32" class="user-avatar">
            {{ userStore.userInfo.username?.charAt(0)?.toUpperCase() }}
          </el-avatar>
          <span>收银员：{{ userStore.userInfo.username }}</span>
        </div>
        <el-button type="danger" size="default" @click="handleLogout" class="action-btn">
          <el-icon><SwitchButton /></el-icon>
          退出登录
        </el-button>
      </div>
    </el-header>

    <el-main class="main-content">
      <section class="hero-panel fade-in">
        <div>
          <p class="hero-eyebrow">Cashier Console</p>
          <h1 class="hero-title">{{ activeTab === 'orders' ? '待支付订单处理' : '桌台点餐工作区' }}</h1>
          <p class="hero-description">按桌号切换订单与点餐流程，让收银操作更清晰、更连贯。</p>
        </div>
        <div class="hero-badges">
          <span class="hero-badge">桌台 {{ tableNos.length }}</span>
          <span class="hero-badge">待支付 {{ pendingOrders.length }}</span>
          <span class="hero-badge">购物车 {{ cart.length }}</span>
        </div>
      </section>

      <div class="table-selector fade-in">
        <div class="selector-wrapper">
          <span class="section-title">
            <el-icon :size="20" color="#667eea"><Location /></el-icon>
            选择桌号
          </span>
          <el-select
            v-model="selectedTable"
            placeholder="请选择桌号"
            size="large"
            class="table-select"
          >
            <el-option
              v-for="table in tableNos"
              :key="table"
              :label="`${table}号桌`"
              :value="table"
            >
              <span class="table-option">
                <el-icon><CoffeeCup /></el-icon>
                {{ table }}号桌
              </span>
            </el-option>
          </el-select>
          <el-button type="primary" size="large" @click="switchTab('orders')" class="query-btn">
            <el-icon><Search /></el-icon>
            查询订单
          </el-button>
          <el-button type="success" size="large" @click="switchTab('order')" class="order-btn">
            <el-icon><Plus /></el-icon>
            点餐
          </el-button>
        </div>
      </div>

      <div v-if="activeTab === 'orders'" class="order-section fade-in">
        <div class="section-header">
          <h3>
            <el-icon :size="24" color="#667eea"><Document /></el-icon>
            待支付订单
            <el-badge :value="pendingOrders.length" :max="99" type="primary" class="order-badge" />
          </h3>
        </div>

        <el-empty
          v-if="pendingOrders.length === 0"
          description="暂无待支付订单"
          :image-size="150"
        />

        <el-table
          v-else
          :data="pendingOrders"
          border
          stripe
          class="modern-table"
          :header-cell-style="{ background: '#f5f7fa', color: '#606266' }"
        >
          <el-table-column prop="orderNo" label="订单号" width="200">
            <template #default="{ row }">
              <el-tag type="info" effect="plain">
                <el-icon><Ticket /></el-icon>
                {{ row.orderNo }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="tableNo" label="桌号" width="120">
            <template #default="{ row }">
              <el-tag type="success" effect="light">
                <el-icon><Location /></el-icon>
                {{ row.tableNo }}号桌
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="totalAmount" label="订单金额" width="150">
            <template #default="{ row }">
              <div class="amount-display">
                <span class="currency">￥</span>
                <span class="amount">{{ Number(row.totalAmount || 0).toFixed(2) }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="下单时间" width="180">
            <template #default="{ row }">
              <div class="time-display">
                <el-icon><Clock /></el-icon>
                {{ formatTime(row.createTime) }}
              </div>
            </template>
          </el-table-column>
          <el-table-column label="操作" min-width="220">
            <template #default="{ row }">
              <el-button type="primary" size="default" @click="viewOrderDetail(row)">
                <el-icon><View /></el-icon>
                查看详情
              </el-button>
              <el-button type="success" size="default" @click="goToPayment(row)">
                <el-icon><CreditCard /></el-icon>
                去支付
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <div v-if="activeTab === 'order'" class="order-food-section fade-in">
        <el-row :gutter="20">
          <el-col :span="16">
            <div class="dish-section">
              <div class="section-header">
                <h3>
                  <el-icon :size="24" color="#667eea"><Menu /></el-icon>
                  菜品列表
                </h3>
              </div>

              <el-row :gutter="15">
                <el-col :span="6" v-for="dish in dishes" :key="dish.id" class="dish-col">
                  <el-card class="dish-card" shadow="hover" @click="addToCart(dish)">
                    <div class="dish-image-wrapper">
                      <img :src="dish.imageUrl || '/img/default.png'" class="dish-image" />
                      <div class="dish-overlay">
                        <el-icon :size="32" color="white"><Plus /></el-icon>
                      </div>
                    </div>
                    <div class="dish-info">
                      <div class="dish-name">{{ dish.dishName }}</div>
                      <div class="dish-price">￥{{ Number(dish.price || 0).toFixed(2) }}</div>
                    </div>
                  </el-card>
                </el-col>
              </el-row>
            </div>
          </el-col>

          <el-col :span="8">
            <el-card class="cart-card" shadow="always">
              <template #header>
                <div class="cart-header">
                  <div class="cart-title">
                    <el-icon :size="24" color="#67c23a"><ShoppingCart /></el-icon>
                    <span>购物车</span>
                  </div>
                  <el-badge :value="cart.length" :max="99" type="primary" />
                  <el-button
                    type="danger"
                    size="small"
                    text
                    @click="clearCart"
                    :disabled="cart.length === 0"
                  >
                    <el-icon><Delete /></el-icon>
                    清空
                  </el-button>
                </div>
              </template>

              <el-empty
                v-if="cart.length === 0"
                description="购物车为空"
                :image-size="100"
              />

              <div v-else class="cart-items">
                <div v-for="(item, index) in cart" :key="index" class="cart-item">
                  <div class="item-info">
                    <div class="item-name">{{ item.dishName }}</div>
                    <div class="item-price">￥{{ Number(item.price || 0).toFixed(2) }}</div>
                  </div>
                  <div class="item-actions">
                    <el-button size="small" circle @click="decreaseQuantity(index)">
                      <el-icon><Minus /></el-icon>
                    </el-button>
                    <span class="quantity">{{ item.quantity }}</span>
                    <el-button size="small" circle type="primary" @click="increaseQuantity(index)">
                      <el-icon><Plus /></el-icon>
                    </el-button>
                  </div>
                </div>

                <el-divider />

                <div class="cart-total">
                  <span class="total-label">总计：</span>
                  <div class="amount-display">
                    <span class="currency">￥</span>
                    <span class="amount">{{ totalAmount.toFixed(2) }}</span>
                  </div>
                </div>

                <el-form-item label="点餐备注" class="remark-form-item">
                  <el-input
                    v-model="orderRemark"
                    type="textarea"
                    :rows="3"
                    maxlength="500"
                    show-word-limit
                    placeholder="例如：少辣、不要葱花、先上饮料"
                  />
                </el-form-item>

                <el-button
                  type="primary"
                  style="width: 100%; margin-top: 15px;"
                  size="large"
                  :disabled="cart.length === 0"
                  @click="submitOrder"
                  class="submit-btn"
                >
                  <el-icon><Promotion /></el-icon>
                  提交订单
                </el-button>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>
    </el-main>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { createOrder, getOrderItemList, getOrderList } from '@/api/order'
import { getDishList } from '@/api/dish'
import request from '@/api/request'
import { formatChinaDateTime } from '@/utils/datetime'
import {
  Money,
  Wallet,
  SwitchButton,
  Location,
  Search,
  Plus,
  Document,
  Ticket,
  Clock,
  View,
  CreditCard,
  Menu,
  ShoppingCart,
  Delete,
  Minus,
  Promotion,
  CoffeeCup
} from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const selectedTable = ref('')
const tableNos = ref([])
const pendingOrders = ref([])
const dishes = ref([])
const cart = ref([])
const orderRemark = ref('')
const activeTab = ref('orders')

const totalAmount = computed(() => cart.value.reduce((sum, item) => sum + Number(item.price || 0) * item.quantity, 0))

const loadAllTableNos = async () => {
  try {
    const tables = await request({ url: '/table/listAll', method: 'get' })
    tableNos.value = (tables || []).map((table) => table.tableNo).filter(Boolean)
  } catch (error) {
    console.error('load tables failed', error)
  }
}

const loadDishes = async () => {
  try {
    dishes.value = await getDishList() || []
  } catch (error) {
    console.error('load dishes failed', error)
  }
}

const switchTab = (tab) => {
  if (!selectedTable.value) {
    ElMessage.warning('请先选择桌号')
    return
  }
  activeTab.value = tab
  if (tab === 'orders') {
    void loadOrders()
  }
}

const formatTime = (dateStr) => {
  return formatChinaDateTime(dateStr)
}

const loadOrders = async () => {
  if (!selectedTable.value) {
    ElMessage.warning('请先选择桌号')
    return
  }

  try {
    const allOrders = await getOrderList()
    const tableOrders = (allOrders || []).filter((order) => String(order.tableNo || '').trim() === String(selectedTable.value).trim())
    pendingOrders.value = tableOrders.filter((order) => ['0', '2', '4'].includes(String(order.orderStatus)))

    if (pendingOrders.value.length === 0) {
      if (tableOrders.length > 0) {
        ElMessage.info('该桌所有订单已支付')
      } else {
        ElMessage.info('该桌当前暂无订单')
      }
    }
  } catch (error) {
    console.error('load orders failed', error)
    ElMessage.error(`加载订单失败：${error.message || '未知错误'}`)
  }
}

const addToCart = (dish) => {
  const existingItem = cart.value.find((item) => item.id === dish.id)
  if (existingItem) {
    existingItem.quantity += 1
  } else {
    cart.value.push({
      id: dish.id,
      dishName: dish.dishName,
      price: Number(dish.price || 0),
      quantity: 1
    })
  }
  ElMessage.success(`已添加 ${dish.dishName}`)
}

const increaseQuantity = (index) => {
  cart.value[index].quantity += 1
}

const decreaseQuantity = (index) => {
  if (cart.value[index].quantity > 1) {
    cart.value[index].quantity -= 1
  } else {
    cart.value.splice(index, 1)
  }
}

const clearCart = () => {
  cart.value = []
}

const goToRecharge = () => {
  router.push('/recharge')
}

const submitOrder = async () => {
  if (!selectedTable.value) {
    ElMessage.warning('请先选择桌号')
    return
  }
  if (!cart.value.length) {
    ElMessage.warning('购物车为空')
    return
  }

  try {
    await ElMessageBox.confirm(
      `确认提交订单？桌号 ${selectedTable.value}，总金额 ￥${totalAmount.value.toFixed(2)}`,
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'info'
      }
    )

    const dishList = cart.value.map((item) => ({
      dishName: item.dishName,
      quantity: item.quantity
    }))

    await createOrder(selectedTable.value, dishList, orderRemark.value)

    ElMessage.success('订单提交成功')
    clearCart()
    orderRemark.value = ''
    activeTab.value = 'orders'
    await loadOrders()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('submit order failed', error)
      ElMessage.error(`提交订单失败：${error.message || '未知错误'}`)
    }
  }
}

const escapeHtml = (value = '') => value
  .replaceAll('&', '&amp;')
  .replaceAll('<', '&lt;')
  .replaceAll('>', '&gt;')
  .replaceAll('"', '&quot;')
  .replaceAll("'", '&#39;')

const viewOrderDetail = async (order) => {
  try {
    const items = await getOrderItemList(order.orderNo)
    const detailHtml = `
      <div style="max-height: 400px; overflow-y: auto;">
        <div style="margin-bottom: 12px; padding: 10px 12px; background: #f5f7fa; border-radius: 8px;">
          <strong>点餐备注：</strong>${escapeHtml(order.orderRemark || '无')}
        </div>
        ${(items || []).map((item) => `
          <div style="display: flex; justify-content: space-between; padding: 8px 0; border-bottom: 1px solid #eee;">
            <span>${escapeHtml(item.dishName || '未知菜品')}</span>
            <span style="color: #999;">x${item.quantity || 1}</span>
            <span style="color: #f56c6c;">￥${Number(item.price || 0).toFixed(2)}</span>
          </div>
        `).join('')}
      </div>
    `

    await ElMessageBox.alert(detailHtml, `订单 ${order.orderNo} 详情`, {
      dangerouslyUseHTMLString: true
    })
  } catch (error) {
    console.error('load order detail failed', error)
    ElMessage.error('获取订单详情失败')
  }
}

const goToPayment = (order) => {
  router.push({
    path: '/payment',
    query: {
      tableNo: order.tableNo,
      orderNo: order.orderNo,
      totalAmount: order.totalAmount
    }
  })
}

const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}

onMounted(async () => {
  await Promise.all([loadAllTableNos(), loadDishes()])
})
</script>

<style scoped>
.cashier-container {
  min-height: 100vh;
  background:
    radial-gradient(circle at top left, rgba(79, 124, 255, 0.12), transparent 25%),
    linear-gradient(180deg, #f4f8ff 0%, #edf3fb 46%, #e7edf8 100%);
}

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
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.action-btn {
  border-radius: 12px;
  display: flex;
  align-items: center;
  gap: 6px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 16px;
  border-radius: 14px;
  background: rgba(79, 124, 255, 0.06);
  border: 1px solid rgba(79, 124, 255, 0.1);
}

.user-avatar {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  font-weight: 600;
}

.main-content {
  padding: 28px;
}

.hero-panel {
  display: flex;
  justify-content: space-between;
  gap: 24px;
  align-items: flex-end;
  padding: 28px 30px;
  border-radius: 28px;
  color: #fff;
  background: linear-gradient(135deg, rgba(63, 104, 235, 0.96) 0%, rgba(79, 124, 255, 0.92) 45%, rgba(69, 192, 255, 0.88) 100%);
  box-shadow: 0 24px 54px rgba(38, 82, 201, 0.24);
  margin-bottom: 22px;
}

.hero-eyebrow {
  margin: 0 0 10px;
  font-size: 12px;
  letter-spacing: 0.22em;
  text-transform: uppercase;
  opacity: 0.78;
}

.hero-title {
  margin: 0 0 10px;
}

.hero-description {
  margin: 0;
}

.hero-badges {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.hero-badge {
  padding: 10px 14px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.14);
}

.table-selector,
.order-section,
.dish-section,
.cart-card {
  border-radius: 24px;
}

.table-selector {
  padding: 20px 22px;
  background: rgba(255, 255, 255, 0.9);
  box-shadow: 0 16px 40px rgba(20, 34, 65, 0.08);
  margin-bottom: 22px;
}

.selector-wrapper {
  display: flex;
  align-items: center;
  gap: 14px;
  flex-wrap: wrap;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 700;
  color: #1f2d52;
}

.table-select {
  width: 220px;
}

.table-option {
  display: flex;
  align-items: center;
  gap: 8px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 18px;
}

.section-header h3 {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 0;
}

.modern-table,
.dish-section,
.cart-card {
  background: rgba(255, 255, 255, 0.92);
  box-shadow: 0 18px 44px rgba(20, 34, 65, 0.08);
  padding: 22px;
}

.dish-col {
  margin-bottom: 16px;
}

.dish-card {
  border-radius: 20px;
  overflow: hidden;
  cursor: pointer;
}

.dish-image-wrapper {
  position: relative;
  height: 160px;
  overflow: hidden;
}

.dish-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.dish-overlay {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(31, 45, 82, 0.18);
  opacity: 0;
  transition: opacity 0.2s ease;
}

.dish-card:hover .dish-overlay {
  opacity: 1;
}

.dish-info {
  padding-top: 12px;
}

.dish-name {
  font-weight: 700;
  color: #303133;
  margin-bottom: 8px;
}

.dish-price {
  color: #f56c6c;
  font-weight: 700;
}

.cart-header,
.cart-title {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.cart-title {
  justify-content: flex-start;
}

.cart-items {
  max-height: 500px;
  overflow-y: auto;
  padding-right: 2px;
}

.cart-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 0;
  border-bottom: 1px solid rgba(184, 193, 212, 0.24);
}

.item-info {
  flex: 1;
}

.item-name {
  font-size: 15px;
  font-weight: 500;
  margin-bottom: 5px;
  color: #303133;
}

.item-price {
  color: #f56c6c;
  font-size: 14px;
  font-weight: 600;
}

.item-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.quantity {
  font-size: 16px;
  font-weight: 700;
  min-width: 35px;
  text-align: center;
  color: #303133;
}

.cart-total {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 20px;
  padding: 20px;
  background: linear-gradient(135deg, #fff4f1 0%, #ffe7df 100%);
  border-radius: 18px;
  border: 1px solid rgba(245, 108, 108, 0.16);
}

.amount-display {
  display: flex;
  align-items: baseline;
  gap: 4px;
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

.remark-form-item {
  margin-top: 16px;
}

.submit-btn {
  border-radius: 16px;
  font-size: 16px;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  min-height: 50px;
}

.time-display {
  display: flex;
  align-items: center;
  gap: 6px;
}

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

  .selector-wrapper {
    flex-direction: column;
    align-items: stretch;
  }

  .table-select {
    width: 100%;
  }
}
</style>
