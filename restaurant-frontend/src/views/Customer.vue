<template>
  <div class="customer-container">
    <!-- 顶部导航 -->
    <el-header class="header">
      <div class="header-left">
        <div class="logo">
          <el-icon :size="32" color="#667eea"><Food /></el-icon>
          <h2>自助点餐</h2>
        </div>
      </div>
      <div class="header-right">
        <el-button type="primary" size="default" @click="goToRecharge" class="action-btn">
          <el-icon><Wallet /></el-icon>
          充值余额
        </el-button>
        <el-button
            :type="showHistory ? 'success' : 'info'"
            size="default"
            @click="showHistory = !showHistory"
            class="action-btn"
        >
          <el-icon><Switch /></el-icon>
          {{ showHistory ? '返回点餐' : '历史订单' }}
        </el-button>
        <el-button type="danger" size="default" @click="handleLogout" class="action-btn">
          <el-icon><SwitchButton /></el-icon>
          退出
        </el-button>
      </div>
    </el-header>

    <el-main class="main-content">
      <section class="hero-panel fade-in">
        <div>
          <p class="hero-eyebrow">Smart Dining</p>
          <h1 class="hero-title">{{ showHistory ? '订单记录总览' : '今日推荐与点餐' }}</h1>
          <p class="hero-description">更轻盈的自助点餐界面，快速下单、查看订单、完成支付。</p>
        </div>
        <div class="hero-badges">
          <span class="hero-badge">菜品 {{ dishList.length }}</span>
          <span class="hero-badge">购物车 {{ cartList.length }}</span>
          <span class="hero-badge">订单 {{ myOrderList.length }}</span>
        </div>
      </section>
      <!-- 历史订单 -->
      <div v-if="showHistory" class="history-section fade-in">
        <div class="section-header">
          <h3>
            <el-icon :size="24" color="#667eea"><Document /></el-icon>
            我的订单
          </h3>
          <el-button type="primary" @click="loadMyOrders">
            <el-icon><Refresh /></el-icon>
            刷新
          </el-button>
        </div>

        <el-table
            :data="myOrderList"
            border
            stripe
            class="modern-table"
            :header-cell-style="{ background: '#f5f7fa', color: '#606266' }"
        >
          <el-table-column prop="orderNo" label="订单号" width="200" />
          <el-table-column prop="tableNo" label="桌号" width="100">
            <template #default="scope">
              <el-tag type="info" effect="plain">
                <el-icon><Location /></el-icon>
                {{ scope.row.tableNo }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="菜品详情" min-width="250">
            <template #default="scope">
              <el-button type="primary" size="small" @click="viewOrderDetail(scope.row.orderNo)">
                <el-icon><View /></el-icon>
                查看详情
              </el-button>
            </template>
          </el-table-column>
          <el-table-column prop="totalAmount" label="金额" width="120">
            <template #default="scope">
              <span class="price-tag">¥{{ scope.row.totalAmount }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="orderStatus" label="状态" width="140">
            <template #default="scope">
              <el-tag size="default" :type="getStatusType(scope.row.orderStatus)" effect="light">
                {{ getStatusText(scope.row.orderStatus) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="下单时间" width="180" />
          <el-table-column label="操作" width="120">
            <template #default="scope">
              <el-button
                  v-if="isUnpaid(scope.row.orderStatus)"
                  type="success"
                  size="small"
                  @click="goToPayment(scope.row)"
              >
                <el-icon><CreditCard /></el-icon>
                去支付
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <!-- 点餐台 -->
      <el-row v-else :gutter="20" class="order-section fade-in">
        <el-col :span="16">
          <div class="section-header">
            <h3>
              <el-icon :size="24" color="#667eea"><Menu /></el-icon>
              菜单
            </h3>
          </div>

          <el-row :gutter="20">
            <el-col :span="8" v-for="dish in dishList" :key="dish.id" style="margin-bottom: 20px;">
              <el-card shadow="hover" class="dish-card">
                <div class="dish-image-wrapper">
                  <el-image
                      :src="dish.imageUrl || dish.image"
                      class="dish-image"
                      fit="cover"
                  >
                    <template #error>
                      <div class="image-error">
                        <el-icon :size="48"><Picture /></el-icon>
                      </div>
                    </template>
                  </el-image>
                </div>
                <div class="dish-info">
                  <h4>{{ dish.dishName }}</h4>
                  <p class="price">¥{{ dish.price }}</p>
                  <el-button
                      type="primary"
                      size="default"
                      @click="addToCart(dish)"
                      class="add-cart-btn"
                  >
                    <el-icon><Plus /></el-icon>
                    加入购物车
                  </el-button>
                </div>
              </el-card>
            </el-col>
          </el-row>
        </el-col>

        <el-col :span="8">
          <el-card class="cart-card">
            <div class="cart-header">
              <h3>
                <el-icon :size="24" color="#67c23a"><ShoppingCart /></el-icon>
                购物车
              </h3>
              <el-badge :value="cartList.length" :max="99" type="primary" />
            </div>

            <el-empty
                v-if="cartList.length === 0"
                description="购物车是空的"
                :image-size="100"
            />

            <el-table
                v-else
                :data="cartList"
                style="width: 100%"
                size="small"
                max-height="300"
                class="cart-table"
            >
              <el-table-column prop="dishName" label="菜品" />
              <el-table-column label="数量" width="100">
                <template #default="scope">
                  <el-input-number
                      v-model="scope.row.quantity"
                      :min="1"
                      size="small"
                      controls-position="right"
                      style="width: 100%;"
                  />
                </template>
              </el-table-column>
              <el-table-column label="操作" width="60">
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

            <div class="cart-footer">
              <div class="total">
                <span class="total-label">总计:</span>
                <span class="total-amount">¥{{ totalPrice.toFixed(2) }}</span>
              </div>

              <!-- 选择桌号 -->
              <el-form-item label="选择桌号" class="table-select">
                <el-select v-model="tableNo" placeholder="请选择桌号" style="width: 100%;">
                  <el-option
                      v-for="table in tableList"
                      :key="table.id"
                      :label="`桌号 ${table.tableNo}`"
                      :value="table.tableNo"
                  >
                    <span style="float: left">
                      <el-icon><Location /></el-icon>
                      桌号 {{ table.tableNo }}
                    </span>
                  </el-option>
                </el-select>
              </el-form-item>

              <el-button
                  type="success"
                  style="width: 100%"
                  @click="submitOrder"
                  :loading="orderLoading"
                  size="large"
                  class="submit-btn"
              >
                <el-icon v-if="!orderLoading"><Promotion /></el-icon>
                {{ orderLoading ? '下单中...' : '下单（不支付）' }}
              </el-button>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </el-main>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { getDishList } from '@/api/dish'
import { createOrder, getMyOrderList, getOrderItemList } from '@/api/order'
import request from '@/api/request'
import {
  Food,
  Wallet,
  Switch,
  SwitchButton,
  Document,
  Refresh,
  Location,
  View,
  CreditCard,
  Menu,
  Picture,
  Plus,
  ShoppingCart,
  Delete,
  Promotion
} from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()
const dishList = ref([])
const cartList = ref([])
const myOrderList = ref([])
const tableList = ref([])
const tableNo = ref('')
const showHistory = ref(false)
const orderLoading = ref(false)

const totalPrice = computed(() => cartList.value.reduce((sum, item) => sum + item.price * item.quantity, 0))

// 获取状态类型
const getStatusType = (status) => {
  const map = {
    '0': 'info',
    '1': 'warning',
    '2': 'warning',
    '3': 'primary',
    '4': 'warning',
    '5': 'success'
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

// 判断是否未支付
const isUnpaid = (status) => {
  return status === '0' || status === '2' || status === '4'
}

// 加载菜品列表
const loadDishes = async () => {
  try {
    const res = await getDishList()
    dishList.value = res || []
  } catch (e) {
    console.error('加载菜品失败:', e)
  }
}

// 加载桌号列表
const loadTables = async () => {
  try {
    const res = await request({ url: '/table/list', method: 'get' })
    tableList.value = res || []
    if (tableList.value.length > 0) {
      tableNo.value = tableList.value[0].tableNo
    }
  } catch (e) {
    console.error('加载桌号失败:', e)
  }
}

// 加载我的订单
const loadMyOrders = async () => {
  try {
    const res = await getMyOrderList()
    myOrderList.value = res || []
    console.log('我的订单:', myOrderList.value)
  } catch (e) {
    console.error('加载订单失败:', e)
  }
}

// 查看订单详情
const viewOrderDetail = async (orderNo) => {
  try {
    const res = await getOrderItemList(orderNo)
    console.log('订单详情:', res)
    ElMessage.success('订单详情已加载，请查看控制台')
  } catch (e) {
    console.error('加载订单详情失败:', e)
  }
}

// 添加到购物车
const addToCart = (dish) => {
  const existing = cartList.value.find(item => item.id === dish.id)
  if (existing) {
    existing.quantity++
  } else {
    cartList.value.push({ ...dish, quantity: 1 })
  }
  ElMessage.success(`已添加 ${dish.dishName} 到购物车`)
}

// 从购物车移除
const removeFromCart = (index) => {
  cartList.value.splice(index, 1)
}

// 提交订单
const submitOrder = async () => {
  if (!tableNo.value) {
    return ElMessage.warning('请选择桌号')
  }
  if (cartList.value.length === 0) {
    return ElMessage.warning('购物车为空')
  }

  orderLoading.value = true
  try {
    const items = cartList.value.map(item => ({
      dishName: item.dishName,
      quantity: item.quantity
    }))

    await createOrder(tableNo.value, items)

    ElMessage.success('下单成功！请等待制作')
    cartList.value = []
    loadMyOrders()
  } catch (e) {
    console.error('下单失败:', e)
  } finally {
    orderLoading.value = false
  }
}

// 去支付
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

// 去充值
const goToRecharge = () => {
  router.push('/recharge')
}

// 退出登录
const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    userStore.logout()
    router.push('/login')
    ElMessage.success('已退出登录')
  }).catch(() => {})
}

onMounted(() => {
  loadDishes()
  loadTables()
  loadMyOrders()
})
</script>

<style scoped>
.customer-container {
  min-height: 100vh;
  background:
    radial-gradient(circle at top left, rgba(79, 124, 255, 0.12), transparent 24%),
    linear-gradient(180deg, #f4f8ff 0%, #edf3fb 48%, #e6edf8 100%);
}

/* 顶部导航 */
.header {
  background: rgba(255, 255, 255, 0.82);
  backdrop-filter: blur(18px);
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 30px;
  min-height: 74px;
  box-shadow: 0 10px 34px rgba(22, 33, 58, 0.08);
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
  gap: 12px;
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
    radial-gradient(circle at top right, rgba(69, 192, 255, 0.18), transparent 24%),
    linear-gradient(135deg, rgba(63, 104, 235, 0.96) 0%, rgba(79, 124, 255, 0.92) 45%, rgba(69, 192, 255, 0.88) 100%);
  color: #fff;
  box-shadow: 0 24px 54px rgba(38, 82, 201, 0.24);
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

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding: 22px 24px;
  background: rgba(255, 255, 255, 0.82);
  border: 1px solid rgba(180, 193, 218, 0.2);
  border-radius: 24px;
  box-shadow: 0 16px 36px rgba(20, 34, 65, 0.08);
  backdrop-filter: blur(12px);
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

/* 表格样式 */
.modern-table {
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.price-tag {
  font-size: 18px;
  font-weight: 700;
  color: #f56c6c;
}

/* 菜品卡片 */
.dish-card {
  border-radius: 22px;
  overflow: hidden;
  transition: all 0.3s ease;
  border: 1px solid rgba(173, 188, 218, 0.2);
  background: rgba(255, 255, 255, 0.88);
  box-shadow: 0 14px 36px rgba(21, 33, 59, 0.08);
}

.dish-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 22px 44px rgba(21, 33, 59, 0.14);
}

.dish-image-wrapper {
  height: 176px;
  overflow: hidden;
}

.dish-image {
  width: 100%;
  height: 100%;
  transition: transform 0.3s ease;
}

.dish-card:hover .dish-image {
  transform: scale(1.1);
}

.image-error {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100%;
  background: #f5f7fa;
  color: #c0c4cc;
}

.dish-info {
  padding: 18px 18px 20px;
}

.dish-info h4 {
  margin: 0 0 8px 0;
  font-size: 17px;
  font-weight: 700;
  color: #172033;
}

.dish-info .price {
  font-size: 24px;
  font-weight: 800;
  color: #f56c6c;
  margin: 0 0 14px 0;
}

.add-cart-btn {
  width: 100%;
  border-radius: 14px;
  min-height: 42px;
}

/* 购物车卡片 */
.cart-card {
  border-radius: 24px;
  position: sticky;
  top: 20px;
  border: 1px solid rgba(173, 188, 218, 0.2);
  background: rgba(255, 255, 255, 0.9);
  box-shadow: 0 18px 40px rgba(20, 34, 65, 0.1);
}

.cart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.cart-header h3 {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 0;
  font-size: 20px;
  font-weight: 600;
}

.cart-table {
  border-radius: 16px;
  overflow: hidden;
}

.cart-footer {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid rgba(184, 193, 212, 0.28);
}

.total {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  margin-bottom: 20px;
  padding: 18px 20px;
  background: linear-gradient(135deg, #fff4f1 0%, #ffe7df 100%);
  border-radius: 18px;
  border: 1px solid rgba(245, 108, 108, 0.16);
}

.total-label {
  font-size: 16px;
  color: #606266;
}

.total-amount {
  font-size: 36px;
  font-weight: 800;
  color: #f56c6c;
}

.table-select {
  margin-bottom: 20px;
}

.submit-btn {
  border-radius: 16px;
  font-size: 16px;
  font-weight: 700;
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

  .section-header {
    padding: 18px;
  }
}
</style>
