<template>
  <div class="cashier-container">
    <!-- 顶部导航 -->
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
          退出
        </el-button>
      </div>
    </el-header>

    <el-main class="main-content">
      <section class="hero-panel fade-in">
        <div>
          <p class="hero-eyebrow">Cashier Console</p>
          <h1 class="hero-title">{{ activeTab === 'orders' ? '待支付订单处理' : '桌台点餐工作区' }}</h1>
          <p class="hero-description">按桌台切换订单与点餐流程，让收银动作更清晰、更有节奏。</p>
        </div>
        <div class="hero-badges">
          <span class="hero-badge">桌台 {{ tableNos.length }}</span>
          <span class="hero-badge">待支付 {{ pendingOrders.length }}</span>
          <span class="hero-badge">购物车 {{ cart.length }}</span>
        </div>
      </section>
      <!-- 桌号选择 -->
      <div class="table-selector fade-in">
        <div class="selector-wrapper">
          <span class="section-title">
            <el-icon :size="20" color="#667eea"><Location /></el-icon>
            选择桌号：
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
                :label="table + '号桌'"
                :value="table"
            >
              <span style="display: flex; align-items: center; gap: 8px;">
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

      <!-- 待支付订单列表 -->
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
                <span class="currency">¥</span>
                <span class="amount">{{ row.totalAmount?.toFixed(2) }}</span>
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
          <el-table-column label="操作" min-width="200">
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

      <!-- 点餐区域 -->
      <div v-if="activeTab === 'order'" class="order-food-section fade-in">
        <el-row :gutter="20">
          <!-- 菜品列表 -->
          <el-col :span="16">
            <div class="dish-section">
              <div class="section-header">
                <h3>
                  <el-icon :size="24" color="#667eea"><Menu /></el-icon>
                  菜品列表
                </h3>
              </div>

              <el-row :gutter="15">
                <el-col :span="6" v-for="dish in dishes" :key="dish.id">
                  <el-card class="dish-card" shadow="hover" @click="addToCart(dish)">
                    <div class="dish-image-wrapper">
                      <img :src="dish.imageUrl || '/img/default.png'" class="dish-image" />
                      <div class="dish-overlay">
                        <el-icon :size="32" color="white"><Plus /></el-icon>
                      </div>
                    </div>
                    <div class="dish-info">
                      <div class="dish-name">{{ dish.dishName }}</div>
                      <div class="dish-price">¥{{ dish.price?.toFixed(2) }}</div>
                    </div>
                  </el-card>
                </el-col>
              </el-row>
            </div>
          </el-col>

          <!-- 购物车 -->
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
                    <div class="item-price">¥{{ item.price?.toFixed(2) }}</div>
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
                    <span class="currency">¥</span>
                    <span class="amount">{{ totalAmount.toFixed(2) }}</span>
                  </div>
                </div>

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
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { getOrderList, getOrderItemList, createOrder } from '@/api/order'
import request from '@/api/request'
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
const activeTab = ref('orders')

// 加载所有桌号
const loadAllTableNos = async () => {
  try {
    const tables = await request({ url: '/table/listAll', method: 'get' })
    tableNos.value = tables.map(t => t.tableNo).filter(no => no)
    console.log('加载的桌号列表:', tableNos.value)
  } catch (e) {
    console.error('加载桌号失败:', e)
  }
}

// 加载菜品列表
const loadDishes = async () => {
  try {
    const res = await request({ url: '/dish/list', method: 'get' })
    dishes.value = res || []
    console.log('加载的菜品列表:', dishes.value)
  } catch (e) {
    console.error('加载菜品失败:', e)
  }
}

// 切换Tab
const switchTab = (tab) => {
  if (!selectedTable.value) {
    ElMessage.warning('请先选择桌号')
    return
  }
  activeTab.value = tab
  if (tab === 'orders') {
    loadOrders()
  }
}

// 格式化时间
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

// 加载订单
const loadOrders = async () => {
  if (!selectedTable.value) {
    ElMessage.warning('请先选择桌号')
    return
  }

  try {
    const allOrders = await getOrderList()

    console.log('========== 开始查询订单 ==========')
    console.log('选择的桌号:', selectedTable.value)
    console.log('所有订单数量:', allOrders.length)

    // 找出该桌号的所有订单
    const tableOrders = allOrders.filter(order => {
      const orderTableNo = String(order.tableNo || '').trim()
      const selectedTableNo = String(selectedTable.value).trim()
      return orderTableNo === selectedTableNo
    })

    console.log('该桌号的所有订单:', tableOrders)

    // 过滤出未支付的订单 (status = '0', '2', '4')
    pendingOrders.value = tableOrders.filter(order => {
      const status = order.orderStatus
      // 状态0: 待制作未支付, 状态2: 制作中未支付, 状态4: 已完成未支付
      return status === '0' || status === '2' || status === '4'
    })

    console.log('待支付订单:', pendingOrders.value)
    console.log('========== 查询结束 ==========')

    if (pendingOrders.value.length === 0) {
      if (tableOrders.length > 0) {
        ElMessage.info('该桌号所有订单已支付')
      } else {
        ElMessage.info('该桌号暂无订单')
      }
    } else {
      ElMessage.success(`找到 ${pendingOrders.value.length} 个待支付订单`)
    }
  } catch (e) {
    console.error('加载订单失败:', e)
    ElMessage.error('加载订单失败：' + (e.message || '未知错误'))
  }
}

// 添加到购物车
const addToCart = (dish) => {
  const existingItem = cart.value.find(item => item.id === dish.id)

  if (existingItem) {
    existingItem.quantity++
  } else {
    cart.value.push({
      id: dish.id,
      dishName: dish.dishName,
      price: dish.price,
      quantity: 1
    })
  }

  ElMessage.success(`已添加 ${dish.dishName}`)
}

// 增加数量
const increaseQuantity = (index) => {
  cart.value[index].quantity++
}

// 减少数量
const decreaseQuantity = (index) => {
  if (cart.value[index].quantity > 1) {
    cart.value[index].quantity--
  } else {
    cart.value.splice(index, 1)
  }
}

// 清空购物车
const clearCart = () => {
  cart.value = []
}

// 跳转到充值页面
const goToRecharge = () => {
  router.push('/recharge')
}

// 计算总金额
const totalAmount = computed(() => {
  return cart.value.reduce((sum, item) => sum + (item.price * item.quantity), 0)
})

// 提交订单
const submitOrder = async () => {
  if (!selectedTable.value) {
    ElMessage.warning('请先选择桌号')
    return
  }

  if (cart.value.length === 0) {
    ElMessage.warning('购物车为空')
    return
  }

  try {
    await ElMessageBox.confirm(
        `确认提交订单？桌号: ${selectedTable.value}, 总金额: ¥${totalAmount.value.toFixed(2)}`,
        '提示',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'info'
        }
    )

    // 构建菜品列表
    const dishList = cart.value.map(item => ({
      dishName: item.dishName,
      quantity: item.quantity
    }))

    // 调用创建订单接口
    await createOrder(selectedTable.value, dishList)

    ElMessage.success('订单提交成功')

    // 清空购物车
    clearCart()

    // 切换到订单查询页面
    activeTab.value = 'orders'
    await loadOrders()
  } catch (e) {
    if (e !== 'cancel') {
      console.error('提交订单失败:', e)
      ElMessage.error('提交订单失败：' + (e.message || '未知错误'))
    }
  }
}

// 查看订单详情
const viewOrderDetail = async (order) => {
  try {
    const items = await getOrderItemList(order.orderNo)

    let detailHtml = `<div style="max-height: 400px; overflow-y: auto;">`
    items.forEach(item => {
      detailHtml += `
        <div style="display: flex; justify-content: space-between; padding: 8px 0; border-bottom: 1px solid #eee;">
          <span>${item.dishName || '未知菜品'}</span>
          <span style="color: #999;">x${item.quantity || 1}</span>
          <span style="color: #f56c6c;">¥${(item.price || 0).toFixed(2)}</span>
        </div>
      `
    })
    detailHtml += `</div>`

    ElMessageBox.alert(detailHtml, `订单 ${order.orderNo} 详情`, {
      dangerouslyUseHTMLString: true
    })
  } catch (e) {
    console.error('获取订单详情失败:', e)
    ElMessage.error('获取订单详情失败')
  }
}

// 跳转到支付页面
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

// 退出登录
const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}

onMounted(async () => {
  await loadAllTableNos()
  await loadDishes()
})
</script>

<style scoped>
.cashier-container {
  min-height: 100vh;
  background:
    radial-gradient(circle at top left, rgba(79, 124, 255, 0.12), transparent 25%),
    linear-gradient(180deg, #f4f8ff 0%, #edf3fb 46%, #e7edf8 100%);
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
    radial-gradient(circle at top right, rgba(255, 214, 107, 0.2), transparent 24%),
    linear-gradient(135deg, rgba(28, 84, 196, 0.96) 0%, rgba(79, 124, 255, 0.92) 48%, rgba(38, 191, 163, 0.9) 100%);
  color: #fff;
  box-shadow: 0 24px 54px rgba(37, 78, 190, 0.24);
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

/* 桌号选择器 */
.table-selector {
  background: rgba(255, 255, 255, 0.84);
  padding: 24px;
  margin-bottom: 20px;
  border: 1px solid rgba(180, 193, 218, 0.22);
  border-radius: 24px;
  box-shadow: 0 16px 36px rgba(20, 34, 65, 0.08);
  backdrop-filter: blur(12px);
}

.selector-wrapper {
  display: flex;
  align-items: center;
  gap: 15px;
  flex-wrap: wrap;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.table-select {
  min-width: 220px;
}

.query-btn, .order-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  border-radius: 14px;
  min-height: 46px;
  font-weight: 700;
}

/* 章节头部 */
.section-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 20px;
  padding: 22px 24px;
  background: rgba(255, 255, 255, 0.84);
  border: 1px solid rgba(180, 193, 218, 0.2);
  border-radius: 22px;
  box-shadow: 0 16px 34px rgba(20, 34, 65, 0.08);
}

.section-header h3 {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 0;
  font-size: 20px;
  font-weight: 600;
  color: #303133;
}

.order-badge {
  margin-left: 10px;
}

/* 表格样式 */
.modern-table {
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.amount-display {
  display: flex;
  align-items: baseline;
  gap: 2px;
}

.currency {
  font-size: 16px;
  color: #f56c6c;
  font-weight: 600;
}

.amount {
  font-size: 20px;
  color: #f56c6c;
  font-weight: 700;
}

.time-display {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #606266;
}

/* 订单区域 */
.order-section, .order-food-section {
  background: rgba(255, 255, 255, 0.84);
  padding: 24px;
  border: 1px solid rgba(180, 193, 218, 0.2);
  border-radius: 24px;
  box-shadow: 0 16px 38px rgba(20, 34, 65, 0.08);
  backdrop-filter: blur(10px);
}

/* 菜品卡片 */
.dish-section {
  margin-bottom: 20px;
}

.dish-card {
  cursor: pointer;
  transition: all 0.3s ease;
  margin-bottom: 15px;
  border-radius: 22px;
  overflow: hidden;
  border: 1px solid rgba(173, 188, 218, 0.2);
  background: rgba(255, 255, 255, 0.92);
  box-shadow: 0 12px 28px rgba(20, 34, 65, 0.08);
}

.dish-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 22px 42px rgba(20, 34, 65, 0.14);
}

.dish-image-wrapper {
  position: relative;
  height: 152px;
  overflow: hidden;
}

.dish-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.dish-card:hover .dish-image {
  transform: scale(1.1);
}

.dish-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(180deg, rgba(63, 104, 235, 0.12), rgba(63, 104, 235, 0.74));
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.dish-card:hover .dish-overlay {
  opacity: 1;
}

.dish-info {
  padding: 16px 16px 18px;
}

.dish-name {
  font-size: 16px;
  font-weight: 700;
  margin-bottom: 8px;
  color: #172033;
}

.dish-price {
  color: #f56c6c;
  font-weight: 800;
  font-size: 22px;
}

/* 购物车卡片 */
.cart-card {
  position: sticky;
  top: 20px;
  border-radius: 24px;
  border: 1px solid rgba(173, 188, 218, 0.2);
  background: rgba(255, 255, 255, 0.9);
  box-shadow: 0 18px 40px rgba(20, 34, 65, 0.1);
}

.cart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 10px;
}

.cart-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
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
  transition: background 0.3s;
}

.cart-item:hover {
  background: rgba(79, 124, 255, 0.06);
  margin: 0 -10px;
  padding: 15px 10px;
  border-radius: 12px;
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

.total-label {
  font-size: 16px;
  color: #606266;
  font-weight: 500;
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

  .selector-wrapper {
    flex-direction: column;
    align-items: stretch;
  }

  .table-select {
    width: 100%;
  }
}
</style>
