<template>
  <div class="payment-container">
    <el-header class="header">
      <div class="header-left">
        <div class="logo">
          <el-icon :size="32" color="#667eea"><CreditCard /></el-icon>
          <h2>订单支付</h2>
        </div>
      </div>
      <div class="header-right">
        <div class="user-info">
          <el-avatar :size="32" class="user-avatar">
            {{ userStore.userInfo.username?.charAt(0)?.toUpperCase() }}
          </el-avatar>
          <span>{{ userStore.userInfo.username }}</span>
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
          <p class="hero-eyebrow">Checkout</p>
          <h1 class="hero-title">整桌支付确认</h1>
          <p class="hero-description">自动汇总该桌全部待支付子订单，避免分批结账。</p>
        </div>
        <div class="hero-badges">
          <span class="hero-badge">桌台 {{ paymentForm.tableNo || '-' }}</span>
          <span class="hero-badge">{{ paymentSummaryLabel }}</span>
        </div>
      </section>

      <el-card class="payment-card fade-in">
        <template #header>
          <div class="card-header">
            <div class="header-title">
              <el-icon :size="24" color="#667eea"><Wallet /></el-icon>
              <span>支付订单</span>
            </div>
            <el-button @click="goBack" class="back-btn">
              <el-icon><ArrowLeft /></el-icon>
              返回
            </el-button>
          </div>
        </template>

        <div class="payment-content">
          <div class="order-info-section">
            <h3 class="section-title">
              <el-icon><Document /></el-icon>
              订单信息
            </h3>

            <div class="info-grid">
              <div class="info-item">
                <div class="info-label">
                  <el-icon><Location /></el-icon>
                  桌号
                </div>
                <div class="info-value">
                  <el-tag size="large" effect="light" type="success">
                    {{ paymentForm.tableNo }} 号桌
                  </el-tag>
                </div>
              </div>

              <div class="info-item">
                <div class="info-label">
                  <el-icon><Ticket /></el-icon>
                  支付范围
                </div>
                <div class="info-value">
                  <el-tag size="large" effect="plain" type="info">
                    {{ paymentSummaryLabel }}
                  </el-tag>
                </div>
              </div>
            </div>

            <div v-if="paymentForm.orderNos.length" class="summary-list">
              <div v-for="order in payableOrders" :key="order.orderNo" class="summary-row">
                <span>{{ order.orderNo }}</span>
                <span>{{ getStatusText(order.orderStatus) }}</span>
                <strong>{{ formatCurrency(order.totalAmount) }}</strong>
              </div>
            </div>

            <div class="amount-section">
              <div class="amount-label">应付金额</div>
              <div class="amount-display">
                <span class="currency">￥</span>
                <span class="amount">{{ Number(paymentForm.totalAmount || 0).toFixed(2) }}</span>
              </div>
            </div>
          </div>

          <el-divider />

          <el-form :model="paymentForm" label-width="120px" class="payment-form">
            <el-form-item label="顾客用户名">
              <el-input
                v-model="paymentForm.username"
                :placeholder="getUsernamePlaceholder()"
                clearable
                size="large"
              >
                <template #prefix>
                  <el-icon><User /></el-icon>
                </template>
              </el-input>

              <div v-if="showCurrentUserTip()" class="form-tip success-tip">
                <el-icon><InfoFilled /></el-icon>
                <span>当前用户: {{ userStore.userInfo.username }}</span>
              </div>

              <div v-if="userStore.role === 'CASHIER'" class="form-tip info-tip">
                <el-icon><InfoFilled /></el-icon>
                <span>填写用户名可关联积分和消费记录，不填则只记录流水账单。</span>
              </div>
            </el-form-item>

            <el-form-item label="支付方式" required>
              <div class="payment-methods">
                <div
                  v-for="method in paymentMethods"
                  :key="method.value"
                  class="payment-method-card"
                  :class="{ active: paymentForm.payType === method.value }"
                  @click="paymentForm.payType = method.value"
                >
                  <div class="method-icon">
                    <el-icon :size="32" :color="paymentForm.payType === method.value ? '#fff' : method.color">
                      <component :is="method.icon" />
                    </el-icon>
                  </div>
                  <div class="method-name">{{ method.label }}</div>
                  <div v-if="paymentForm.payType === method.value" class="check-mark">
                    <el-icon :size="20"><Check /></el-icon>
                  </div>
                </div>
              </div>
            </el-form-item>

            <el-form-item>
              <el-button
                type="primary"
                size="large"
                @click="handlePay"
                :loading="payLoading"
                class="pay-btn"
              >
                <el-icon v-if="!payLoading"><CircleCheck /></el-icon>
                {{ payLoading ? '支付中...' : '确认支付' }}
              </el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-card>
    </el-main>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { getMyOrderList, getOrderList, payOrder } from '@/api/order'
import {
  CreditCard,
  SwitchButton,
  Wallet,
  ArrowLeft,
  Document,
  Location,
  Ticket,
  User,
  InfoFilled,
  CircleCheck,
  Check,
  Money,
  ChatDotRound,
  Box,
  Coin
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const payLoading = ref(false)
const payableOrders = ref([])
const paymentForm = ref({
  tableNo: '',
  orderNo: '',
  orderNos: [],
  totalAmount: 0,
  username: '',
  payType: 'CASH'
})

const paymentMethods = [
  { value: 'BALANCE', label: '余额支付', icon: Coin, color: '#e6a23c' },
  { value: 'WECHAT', label: '微信支付', icon: ChatDotRound, color: '#67c23a' },
  { value: 'ALIPAY', label: '支付宝', icon: Money, color: '#409eff' },
  { value: 'CASH', label: '现金支付', icon: Box, color: '#f56c6c' }
]

const paymentSummaryLabel = computed(() => {
  if (!paymentForm.value.orderNos.length) {
    return '暂无待支付订单'
  }
  if (paymentForm.value.orderNos.length === 1) {
    return `订单 ${paymentForm.value.orderNos[0]}`
  }
  return `合并支付 ${paymentForm.value.orderNos.length} 笔子订单`
})

const formatCurrency = (amount) => `￥${Number(amount || 0).toFixed(2)}`

const getStatusText = (status) => ({
  '0': '待制作未支付',
  '2': '制作中未支付',
  '4': '已完成未支付'
}[String(status)] || String(status))

const getUsernamePlaceholder = () => {
  if (userStore.role === 'CUSTOMER') {
    return '不填则默认使用当前登录用户'
  }
  if (userStore.role === 'CASHIER') {
    return '选填，填写后关联积分和消费记录'
  }
  if (userStore.role === 'WAITER') {
    return '选填，填写后关联到该顾客'
  }
  return '请输入顾客用户名'
}

const showCurrentUserTip = () => userStore.role === 'CUSTOMER' && !paymentForm.value.username

const loadOrdersForPayment = async (tableNo) => {
  if (userStore.role === 'CUSTOMER') {
    const myOrders = await getMyOrderList()
    return (myOrders || []).filter((order) => String(order.tableNo) === String(tableNo))
  }
  return await getOrderList(tableNo)
}

const loadPaymentSummary = async () => {
  const tableNo = String(route.query.tableNo || '')
  paymentForm.value.tableNo = tableNo
  paymentForm.value.orderNo = String(route.query.orderNo || '')

  if (userStore.role === 'CUSTOMER') {
    paymentForm.value.username = userStore.userInfo.username || ''
  }

  if (!tableNo) {
    ElMessage.warning('缺少桌台信息')
    goBack()
    return
  }

  const orders = await loadOrdersForPayment(tableNo)
  payableOrders.value = (orders || []).filter((order) => ['0', '2', '4'].includes(String(order.orderStatus)))

  if (!payableOrders.value.length) {
    ElMessage.warning('该桌当前没有待支付订单')
    goBack()
    return
  }

  paymentForm.value.orderNos = payableOrders.value.map((order) => order.orderNo)
  paymentForm.value.totalAmount = payableOrders.value.reduce((sum, order) => sum + Number(order.totalAmount || 0), 0)
}

const handlePay = async () => {
  if (!paymentForm.value.payType) {
    return ElMessage.warning('请选择支付方式')
  }

  let username = paymentForm.value.username
  if (!username && userStore.role === 'CUSTOMER') {
    username = userStore.userInfo.username
  }

  payLoading.value = true
  try {
    await payOrder(
      paymentForm.value.tableNo,
      paymentForm.value.payType,
      username || null
    )

    ElMessage.success('支付成功')

    if (userStore.role === 'CASHIER') {
      router.push('/cashier')
    } else if (userStore.role === 'WAITER') {
      router.push('/waiter')
    } else if (userStore.role === 'CUSTOMER') {
      router.push('/customer')
    } else {
      router.push('/login')
    }
  } catch (error) {
    console.error('支付失败:', error)
  } finally {
    payLoading.value = false
  }
}

const goBack = () => {
  if (userStore.role === 'CASHIER') {
    router.push('/cashier')
  } else if (userStore.role === 'WAITER') {
    router.push('/waiter')
  } else if (userStore.role === 'CUSTOMER') {
    router.push('/customer')
  } else {
    router.push('/login')
  }
}

const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}

onMounted(() => {
  void loadPaymentSummary()
})
</script>

<style scoped>
.payment-container {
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
  margin-bottom: 20px;
  padding: 28px 30px;
  border-radius: 28px;
  color: #fff;
  background: linear-gradient(135deg, rgba(63, 104, 235, 0.96) 0%, rgba(79, 124, 255, 0.92) 45%, rgba(69, 192, 255, 0.88) 100%);
  box-shadow: 0 24px 54px rgba(38, 82, 201, 0.24);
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
  align-items: flex-start;
}

.hero-badge {
  padding: 10px 14px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.14);
}

.payment-card {
  border-radius: 24px;
  border: 1px solid rgba(173, 188, 218, 0.2);
  box-shadow: 0 18px 40px rgba(20, 34, 65, 0.1);
}

.card-header,
.header-title {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.payment-content {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.order-info-section {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.section-title {
  margin: 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: 16px;
}

.info-item {
  padding: 16px;
  border-radius: 16px;
  background: rgba(79, 124, 255, 0.05);
}

.info-label {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #606266;
  margin-bottom: 10px;
}

.summary-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  gap: 10px;
  padding: 12px 14px;
  border-radius: 14px;
  background: rgba(79, 124, 255, 0.04);
}

.amount-section {
  padding: 20px;
  border-radius: 20px;
  background: linear-gradient(135deg, #fff4f1 0%, #ffe7df 100%);
  border: 1px solid rgba(245, 108, 108, 0.16);
}

.amount-label {
  color: #606266;
  margin-bottom: 10px;
}

.amount-display {
  display: flex;
  align-items: baseline;
  gap: 4px;
}

.currency {
  font-size: 24px;
  color: #f56c6c;
  font-weight: 600;
}

.amount {
  font-size: 36px;
  color: #f56c6c;
  font-weight: 700;
}

.payment-methods {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 14px;
  width: 100%;
}

.payment-method-card {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  padding: 18px;
  border-radius: 18px;
  border: 1px solid rgba(167, 181, 211, 0.26);
  background: #fff;
  cursor: pointer;
  transition: all 0.2s ease;
}

.payment-method-card.active {
  background: linear-gradient(135deg, #3f68eb 0%, #45c0ff 100%);
  color: #fff;
  border-color: transparent;
  box-shadow: 0 16px 28px rgba(63, 104, 235, 0.2);
}

.check-mark {
  position: absolute;
  top: 10px;
  right: 10px;
}

.form-tip {
  margin-top: 8px;
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
}

.success-tip {
  color: #67c23a;
}

.info-tip {
  color: #909399;
}

.pay-btn {
  width: 100%;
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
  }

  .payment-methods {
    grid-template-columns: 1fr;
  }
}
</style>
