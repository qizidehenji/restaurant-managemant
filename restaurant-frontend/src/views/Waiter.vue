<template>
  <div class="waiter-container">
    <!-- 顶部导航 -->
    <el-header class="header">
      <div class="header-left">
        <div class="logo">
          <el-icon :size="32" color="#667eea"><Service /></el-icon>
          <h2>服务员工作台</h2>
        </div>
      </div>
      <div class="header-right">
        <el-button type="primary" size="default" @click="loadAllData" class="action-btn">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
        <div class="user-info">
          <el-avatar :size="32" class="user-avatar">
            {{ userStore.userInfo.username?.charAt(0)?.toUpperCase() }}
          </el-avatar>
          <span>服务员：{{ userStore.userInfo.username }}</span>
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
          <p class="hero-eyebrow">Service Station</p>
          <h1 class="hero-title">{{ activeTab === 'order' ? '服务员点餐与跟单' : '桌台状态与订单管理' }}</h1>
          <p class="hero-description">把点餐、桌台状态、催菜和支付入口整合在同一工作台里。</p>
        </div>
        <div class="hero-badges">
          <span class="hero-badge">桌台 {{ tableList.length }}</span>
          <span class="hero-badge">菜品 {{ dishList.length }}</span>
          <span class="hero-badge">购物车 {{ cartList.length }}</span>
        </div>
      </section>
      <el-tabs v-model="activeTab" class="modern-tabs">
        <!-- 点餐功能 -->
        <el-tab-pane label="点餐" name="order">
          <template #label>
            <span class="tab-label">
              <el-icon><Menu /></el-icon>
              点餐
            </span>
          </template>

          <el-row :gutter="20">
            <el-col :span="16">
              <div class="section-card fade-in">
                <div class="section-title">
                  <el-icon :size="20" color="#667eea"><Location /></el-icon>
                  选择桌号
                </div>
                <el-select
                    v-model="orderTableNo"
                    placeholder="请选择桌号"
                    size="large"
                    class="table-select"
                >
                  <el-option
                      v-for="table in tableList"
                      :key="table.id"
                      :label="`桌号 ${table.tableNo}`"
                      :value="table.tableNo"
                  >
                    <span style="display: flex; align-items: center; gap: 8px;">
                      <el-icon><CoffeeCup /></el-icon>
                      桌号 {{ table.tableNo }}
                    </span>
                  </el-option>
                </el-select>

                <div class="section-title dish-list-title">
                  <el-icon :size="20" color="#667eea"><Dish /></el-icon>
                  菜品列表
                </div>

                <el-row :gutter="20">
                  <el-col :span="8" v-for="dish in dishList" :key="dish.id" style="margin-bottom: 20px;">
                    <el-card shadow="hover" class="dish-card" @click="addToCart(dish)">
                      <div class="dish-image-wrapper">
                        <el-image
                            :src="dish.imageUrl || dish.image"
                            class="dish-image"
                            fit="cover"
                        />
                        <div class="dish-overlay">
                          <el-icon :size="32" color="white"><Plus /></el-icon>
                        </div>
                      </div>
                      <div class="dish-info">
                        <h4>{{ dish.dishName }}</h4>
                        <p class="price">¥{{ dish.price }}</p>
                        <el-button type="primary" size="small" class="add-cart-btn">
                          <el-icon><ShoppingCart /></el-icon>
                          加入购物车
                        </el-button>
                      </div>
                    </el-card>
                  </el-col>
                </el-row>
              </div>
            </el-col>

            <el-col :span="8">
              <el-card class="cart-card fade-in">
                <template #header>
                  <div class="cart-header">
                    <div class="cart-title">
                      <el-icon :size="24" color="#67c23a"><ShoppingCart /></el-icon>
                      <span>购物车</span>
                    </div>
                    <el-badge :value="cartList.length" :max="99" type="primary" />
                  </div>
                </template>

                <el-empty
                    v-if="cartList.length === 0"
                    description="购物车为空"
                    :image-size="100"
                />

                <el-table
                    v-else
                    :data="cartList"
                    style="width: 100%"
                    size="default"
                    max-height="300"
                    class="modern-table"
                >
                  <el-table-column prop="dishName" label="菜品" min-width="100" />
                  <el-table-column label="数量" width="100">
                    <template #default="scope">
                      <el-input-number
                          v-model="scope.row.quantity"
                          :min="1"
                          size="small"
                          controls-position="right"
                      />
                    </template>
                  </el-table-column>
                  <el-table-column label="操作" width="70">
                    <template #default="scope">
                      <el-button
                          type="danger"
                          size="small"
                          circle
                          @click="removeFromCart(scope.$index)"
                      >
                        <el-icon><Delete /></el-icon>
                      </el-button>
                    </template>
                  </el-table-column>
                </el-table>

                <div class="total-section">
                  <div class="total-label">总计：</div>
                  <div class="amount-display">
                    <span class="currency">¥</span>
                    <span class="amount">{{ totalPrice.toFixed(2) }}</span>
                  </div>
                </div>

                <el-button
                    type="success"
                    size="large"
                    style="width: 100%; margin-top: 15px;"
                    @click="submitOrder"
                    :loading="orderLoading"
                    class="submit-btn"
                >
                  <el-icon><Promotion /></el-icon>
                  下单（不支付）
                </el-button>
              </el-card>
            </el-col>
          </el-row>
        </el-tab-pane>

        <!-- 桌台管理 -->
        <el-tab-pane label="桌台管理" name="tables">
          <template #label>
            <span class="tab-label">
              <el-icon><Grid /></el-icon>
              桌台管理
            </span>
          </template>

          <el-row :gutter="20">
            <el-col :span="16">
              <el-card class="table-management-card fade-in">
                <template #header>
                  <div class="card-header">
                    <div class="header-title">
                      <el-icon :size="20" color="#667eea"><CoffeeCup /></el-icon>
                      <span>桌台状态</span>
                    </div>
                    <el-radio-group v-model="tableFilter" size="default" class="filter-group">
                      <el-radio-button label="all">全部</el-radio-button>
                      <el-radio-button label="empty">空闲</el-radio-button>
                      <el-radio-button label="occupied">使用中</el-radio-button>
                    </el-radio-group>
                  </div>
                </template>

                <div class="table-grid">
                  <div
                      v-for="table in filteredTables"
                      :key="table.id"
                      class="table-item"
                      :class="{ occupied: table.status === 'occupied' }"
                      @click="selectTable(table)"
                  >
                    <div class="table-icon">
                      <el-icon :size="40"><CoffeeCup /></el-icon>
                    </div>
                    <div class="table-no">{{ table.tableNo }}</div>
                    <div class="table-status">
                      <el-tag
                          :type="table.status === 'occupied' ? 'danger' : 'success'"
                          size="small"
                          effect="light"
                      >
                        {{ table.status === 'occupied' ? '使用中' : '空闲' }}
                      </el-tag>
                    </div>
                  </div>
                </div>
              </el-card>
            </el-col>

            <el-col :span="8">
              <el-card v-if="selectedTable" class="table-detail-card fade-in">
                <template #header>
                  <div class="card-header">
                    <div class="header-title">
                      <el-icon :size="20" color="#667eea"><CoffeeCup /></el-icon>
                      <span>桌号 {{ selectedTable.tableNo }}</span>
                    </div>
                    <el-tag
                        :type="selectedTable.status === 'occupied' ? 'danger' : 'success'"
                        size="default"
                        effect="light"
                    >
                      {{ selectedTable.status === 'occupied' ? '使用中' : '空闲' }}
                    </el-tag>
                  </div>
                </template>

                <div v-if="selectedTable.status === 'occupied' && currentOrder">
                  <div class="order-info">
                    <div class="info-item">
                      <span class="label">订单号：</span>
                      <el-tag type="info" effect="plain">
                        <el-icon><Ticket /></el-icon>
                        {{ currentOrder.orderNo }}
                      </el-tag>
                    </div>
                    <div class="info-item">
                      <span class="label">下单时间：</span>
                      <span class="value">
                        <el-icon><Clock /></el-icon>
                        {{ currentOrder.createTime }}
                      </span>
                    </div>
                    <div class="info-item">
                      <span class="label">订单状态：</span>
                      <el-tag size="default" :type="getStatusType(currentOrder.orderStatus)" effect="light">
                        {{ getStatusText(currentOrder.orderStatus) }}
                      </el-tag>
                    </div>
                    <div class="info-item total-item">
                      <span class="label">总金额：</span>
                      <div class="amount-display">
                        <span class="currency">¥</span>
                        <span class="amount">{{ currentOrder.totalAmount }}</span>
                      </div>
                    </div>
                  </div>

                  <el-divider />

                  <h4 class="dish-list-title">
                    <el-icon><Menu /></el-icon>
                    菜品清单
                  </h4>
                  <div class="dish-list">
                    <div v-for="(item, index) in orderItems" :key="index" class="dish-item">
                      <span class="dish-name">{{ item.dishName }}</span>
                      <el-tag size="small" type="danger" effect="plain">
                        x{{ item.quantity }}
                      </el-tag>
                    </div>
                  </div>

                  <el-divider />

                  <div class="action-buttons">
                    <el-button
                        type="warning"
                        size="large"
                        style="width: 100%"
                        @click="callKitchen"
                        class="action-btn-remind"
                    >
                      <el-icon><Bell /></el-icon>
                      催菜
                    </el-button>
                    <el-button
                        type="success"
                        size="large"
                        style="width: 100%"
                        @click="goToPayment"
                        class="action-btn-pay"
                    >
                      <el-icon><CreditCard /></el-icon>
                      去支付
                    </el-button>
                  </div>
                </div>

                <el-empty v-else description="该桌台暂无订单" :image-size="120" />
              </el-card>

              <el-card v-else class="empty-card fade-in">
                <el-empty description="请选择桌台查看详情" :image-size="120" />
              </el-card>
            </el-col>
          </el-row>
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
import { createOrder, getOrderItemList } from '@/api/order'
import { getDishList } from '@/api/dish'
import {
  Service,
  Refresh,
  SwitchButton,
  Menu,
  Location,
  Dish,
  ShoppingCart,
  Plus,
  Delete,
  Promotion,
  Grid,
  CoffeeCup,
  Ticket,
  Clock,
  Bell,
  CreditCard
} from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const activeTab = ref('order')
const tableFilter = ref('all')
const tableList = ref([])
const dishList = ref([])
const cartList = ref([])
const orderTableNo = ref('')
const orderLoading = ref(false)

const selectedTable = ref(null)
const currentOrder = ref(null)
const orderItems = ref([])

const totalPrice = computed(() => cartList.value.reduce((sum, item) => sum + item.price * item.quantity, 0))

const filteredTables = computed(() => {
  if (tableFilter.value === 'all') return tableList.value
  return tableList.value.filter(t => t.status === tableFilter.value)
})

// 加载所有数据
const loadAllData = async () => {
  await loadTables()
  await loadDishes()
  if (selectedTable.value) {
    await loadTableOrder(selectedTable.value)
  }
}

// 加载桌台列表
const loadTables = async () => {
  try {
    // 获取所有桌台
    const res = await request({ url: '/table/listAll', method: 'get' })
    console.log('=== 桌台原始数据 ===', res)

    tableList.value = (res || []).map(table => {
      console.log('桌台数据:', table)
      return {
        ...table,
        // 确保status字段正确映射
        status: table.status === 1 || table.status === '1' || table.status === 'occupied' ? 'occupied' : 'empty'
      }
    })

    console.log('=== 处理后的桌台数据 ===', tableList.value)

    if (tableList.value.length > 0 && !orderTableNo.value) {
      orderTableNo.value = tableList.value[0].tableNo
    }
  } catch (e) {
    console.error('加载桌台失败:', e)
    ElMessage.error('加载桌台失败')
  }
}



// 加载菜品列表
const loadDishes = async () => {
  try {
    const res = await getDishList()
    dishList.value = res || []
  } catch (e) {
    console.error('加载菜品失败:', e)
    ElMessage.error('加载菜品失败')
  }
}

// 添加到购物车
const addToCart = (dish) => {
  const exist = cartList.value.find(item => item.id === dish.id)
  if (exist) {
    exist.quantity++
  } else {
    cartList.value.push({ ...dish, quantity: 1 })
  }
}

// 从购物车移除
const removeFromCart = (index) => {
  cartList.value.splice(index, 1)
}

// 下单（不支付）
const submitOrder = async () => {
  if (!orderTableNo.value) return ElMessage.warning('请选择桌号')
  if (cartList.value.length === 0) return ElMessage.warning('购物车为空')

  orderLoading.value = true
  try {
    const orderDishList = cartList.value.map(item => ({
      dishName: item.dishName,
      quantity: item.quantity
    }))

    await createOrder(orderTableNo.value, orderDishList)

    ElMessage.success('下单成功！请引导顾客到收银台支付')
    cartList.value = []

    // 刷新桌台状态
    await loadTables()
  } catch (e) {
    console.error('下单失败:', e)
  } finally {
    orderLoading.value = false
  }
}

// 选择桌台
const selectTable = async (table) => {
  selectedTable.value = table
  await loadTableOrder(table)
}

// 加载桌台订单
const loadTableOrder = async (table) => {
  try {
    const res = await request({
      url: '/order/list',
      method: 'get',
      params: { tableNo: table.tableNo }
    })

    const orders = res || []
    // 查找未完成的订单（状态0-4都是未完成，只有5是终态）
    const activeOrder = orders.find(o => o.orderStatus !== '5')

    if (activeOrder) {
      currentOrder.value = activeOrder
      const items = await getOrderItemList(activeOrder.orderNo)
      orderItems.value = items || []
    } else {
      currentOrder.value = null
      orderItems.value = []
    }
  } catch (e) {
    console.error('加载订单失败:', e)
    if (e.message && e.message.includes('权限')) {
      ElMessage.warning('当前角色无权查看订单详情，请联系管理员')
    } else {
      ElMessage.error('加载订单失败')
    }
    currentOrder.value = null
    orderItems.value = []
  }
}

// 获取状态类型
const getStatusType = (status) => {
  const map = {
    '0': 'info',      // 待制作未支付
    '1': 'warning',   // 待制作已支付
    '2': 'warning',   // 制作中未支付
    '3': 'primary',   // 制作中已支付
    '4': 'warning',   // 已完成未支付
    '5': 'success'    // 已完成已支付
  }
  return map[status] || 'info'
}

// 获取状态文本
const getStatusText = (status) => {
  const map = {
    '0': '待制作-未支付',
    '1': '待制作-已支付',
    '2': '制作中-未支付',
    '3': '制作中-已支付',
    '4': '已完成-未支付',
    '5': '已完成-已支付'
  }
  return map[status] || status
}

// 催菜
const callKitchen = async () => {
  try {
    await ElMessageBox.confirm('确定要催菜吗？', '提示', { type: 'warning' })
    await request({
      url: '/order/remind',
      method: 'post',
      params: { orderNo: currentOrder.value.orderNo }
    })
    ElMessage.success('已通知后厨')
  } catch (e) {
    if (e !== 'cancel') {
      console.error('催菜失败:', e)
      ElMessage.error('操作失败')
    }
  }
}

// 跳转到支付页面
const goToPayment = () => {
  if (!currentOrder.value) return

  router.push({
    path: '/payment',
    query: {
      tableNo: selectedTable.value.tableNo,
      orderNo: currentOrder.value.orderNo,
      totalAmount: currentOrder.value.totalAmount
    }
  })
}

// 退出登录
const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}

onMounted(() => {
  loadAllData()
  // 每30秒自动刷新
  setInterval(loadAllData, 30000)
})
</script>

<style scoped>
.waiter-container {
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
    radial-gradient(circle at top right, rgba(255, 214, 107, 0.18), transparent 24%),
    linear-gradient(135deg, rgba(36, 74, 191, 0.96) 0%, rgba(79, 124, 255, 0.92) 45%, rgba(31, 200, 166, 0.9) 100%);
  color: #fff;
  box-shadow: 0 24px 54px rgba(33, 72, 186, 0.24);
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

/* Tabs 样式 */
.modern-tabs {
  background: rgba(255, 255, 255, 0.84);
  border-radius: 26px;
  padding: 24px;
  border: 1px solid rgba(180, 193, 218, 0.2);
  box-shadow: 0 18px 42px rgba(20, 34, 65, 0.08);
  backdrop-filter: blur(12px);
}

.tab-label {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
  font-weight: 500;
}

/* 卡片样式 */
.section-card {
  background: rgba(255, 255, 255, 0.88);
  border-radius: 24px;
  padding: 24px;
  border: 1px solid rgba(180, 193, 218, 0.2);
  box-shadow: 0 16px 38px rgba(20, 34, 65, 0.08);
}

.section-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 20px;
}

.dish-list-title {
  margin-top: 30px;
}

.table-select {
  width: 100%;
  margin-bottom: 25px;
}

/* 菜品卡片 */
.dish-card {
  cursor: pointer;
  transition: all 0.3s ease;
  border-radius: 22px;
  overflow: hidden;
  border: 1px solid rgba(173, 188, 218, 0.2);
  background: rgba(255, 255, 255, 0.94);
  box-shadow: 0 12px 30px rgba(20, 34, 65, 0.08);
}

.dish-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 22px 44px rgba(20, 34, 65, 0.14);
}

.dish-image-wrapper {
  position: relative;
  height: 170px;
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
  text-align: center;
}

.dish-info h4 {
  margin: 0 0 10px 0;
  font-size: 16px;
  font-weight: 700;
  color: #172033;
}

.price {
  color: #f56c6c;
  font-weight: 800;
  font-size: 24px;
  margin: 10px 0;
}

.add-cart-btn {
  width: 100%;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
}

/* 购物车卡片 */
.cart-card {
  position: sticky;
  top: 20px;
  border-radius: 24px;
  border: 1px solid rgba(173, 188, 218, 0.2);
  background: rgba(255, 255, 255, 0.92);
  box-shadow: 0 18px 42px rgba(20, 34, 65, 0.1);
}

.cart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.cart-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.modern-table {
  border-radius: 12px;
  overflow: hidden;
}

.total-section {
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
  font-size: 28px;
  color: #f56c6c;
  font-weight: 700;
}

.submit-btn {
  border-radius: 16px;
  font-size: 16px;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

/* 桌台管理 */
.table-management-card {
  border-radius: 24px;
  border: 1px solid rgba(173, 188, 218, 0.2);
  box-shadow: 0 18px 42px rgba(20, 34, 65, 0.1);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.filter-group {
  border-radius: 10px;
  overflow: hidden;
}

.table-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));
  gap: 20px;
}

.table-item {
  padding: 25px 20px;
  border: 1px solid rgba(173, 188, 218, 0.3);
  border-radius: 18px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s ease;
  background: rgba(255, 255, 255, 0.92);
  box-shadow: 0 10px 26px rgba(20, 34, 65, 0.06);
}

.table-item:hover {
  border-color: #4f7cff;
  transform: translateY(-5px);
  box-shadow: 0 18px 34px rgba(79, 124, 255, 0.16);
}

.table-item.occupied {
  border-color: rgba(245, 108, 108, 0.3);
  background: linear-gradient(135deg, #fff5f4 0%, #fee8e5 100%);
}

.table-item.occupied:hover {
  box-shadow: 0 8px 24px rgba(245, 108, 108, 0.2);
}

.table-icon {
  color: #409eff;
  margin-bottom: 12px;
}

.table-item.occupied .table-icon {
  color: #f56c6c;
}

.table-no {
  font-size: 20px;
  font-weight: 700;
  margin-bottom: 10px;
  color: #303133;
}

.table-status {
  margin-top: 10px;
}

/* 桌台详情卡片 */
.table-detail-card {
  border-radius: 24px;
  position: sticky;
  top: 20px;
  border: 1px solid rgba(173, 188, 218, 0.2);
  box-shadow: 0 18px 42px rgba(20, 34, 65, 0.1);
}

.empty-card {
  border-radius: 24px;
  position: sticky;
  top: 20px;
  border: 1px solid rgba(173, 188, 218, 0.2);
  box-shadow: 0 18px 42px rgba(20, 34, 65, 0.1);
}

.order-info {
  margin-bottom: 20px;
}

.info-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  padding: 12px;
  background: rgba(79, 124, 255, 0.05);
  border-radius: 14px;
  font-size: 14px;
}

.total-item {
  background: linear-gradient(135deg, #fff5f5 0%, #ffe5e5 100%);
}

.label {
  color: #909399;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 6px;
}

.value {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #606266;
}

.dish-list-title {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 20px 0 15px 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.dish-list {
  max-height: 250px;
  overflow-y: auto;
}

.dish-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px;
  margin: 8px 0;
  background: rgba(79, 124, 255, 0.05);
  border-radius: 14px;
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

.action-buttons {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-top: 20px;
}

.action-btn-remind,
.action-btn-pay {
  border-radius: 12px;
  font-size: 16px;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.action-btn-remind {
  background: linear-gradient(135deg, #e6a23c 0%, #f5dab1 100%);
  border: none;
  color: white;
}

.action-btn-pay {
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

  .table-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
