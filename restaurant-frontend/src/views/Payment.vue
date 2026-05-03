<template>
  <div class="payment-container">
    <!-- 顶部导航 -->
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
          退出
        </el-button>
      </div>
    </el-header>

    <el-main class="main-content">
      <section class="hero-panel fade-in">
        <div>
          <p class="hero-eyebrow">Checkout</p>
          <h1 class="hero-title">订单支付确认</h1>
          <p class="hero-description">聚焦金额、桌台和支付方式，让最后一步更明确、更安心。</p>
        </div>
        <div class="hero-badges">
          <span class="hero-badge">桌台 {{ paymentForm.tableNo || '-' }}</span>
          <span class="hero-badge">订单 {{ paymentForm.orderNo || '-' }}</span>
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
          <!-- 订单信息卡片 -->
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
                    {{ paymentForm.tableNo }}号桌
                  </el-tag>
                </div>
              </div>

              <div class="info-item">
                <div class="info-label">
                  <el-icon><Ticket /></el-icon>
                  订单号
                </div>
                <div class="info-value">
                  <el-tag size="large" effect="plain" type="info">
                    {{ paymentForm.orderNo }}
                  </el-tag>
                </div>
              </div>
            </div>

            <div class="amount-section">
              <div class="amount-label">应付金额</div>
              <div class="amount-display">
                <span class="currency">¥</span>
                <span class="amount">{{ paymentForm.totalAmount }}</span>
              </div>
            </div>
          </div>

          <el-divider />

          <!-- 支付表单 -->
          <el-form
              :model="paymentForm"
              label-width="120px"
              class="payment-form"
          >
            <el-form-item label="顾客用户名">
              <el-input
                  v-model="paymentForm.username"
                  :placeholder="getUsernamePlaceholder()"
                  clearable
                  size="large"
                  prefix-icon="User"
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
                <span>填写用户名可关联积分和消费记录，不填则仅记录流水账单</span>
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
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { payOrder } from '@/api/order'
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
const paymentForm = ref({
  tableNo: '',
  orderNo: '',
  totalAmount: 0,
  username: '',
  payType: 'CASH'
})

// 支付方式配置
const paymentMethods = [
  { value: 'BALANCE', label: '余额支付', icon: 'Coin', color: '#e6a23c' },
  { value: 'WECHAT', label: '微信支付', icon: 'ChatDotRound', color: '#67c23a' },
  { value: 'ALIPAY', label: '支付宝', icon: 'Money', color: '#409eff' },
  { value: 'CASH', label: '现金支付', icon: 'Box', color: '#f56c6c' }
]

// 获取占位符文本
const getUsernamePlaceholder = () => {
  if (userStore.role === 'CUSTOMER') {
    return '不填则默认为当前登录用户'
  } else if (userStore.role === 'CASHIER') {
    return '选填，填写后关联积分和消费记录'
  } else if (userStore.role === 'WAITER') {
    return '选填，填写后关联到该顾客'
  }
  return '请输入顾客用户名'
}

// 是否显示当前用户提示
const showCurrentUserTip = () => {
  return userStore.role === 'CUSTOMER' && !paymentForm.value.username
}

onMounted(() => {
  // 从路由参数获取订单信息
  paymentForm.value.tableNo = route.query.tableNo || ''
  paymentForm.value.orderNo = route.query.orderNo || ''
  paymentForm.value.totalAmount = route.query.totalAmount || 0

  // 如果是顾客端，默认填充当前用户名
  if (userStore.role === 'CUSTOMER') {
    paymentForm.value.username = userStore.userInfo.username || ''
  }

  if (!paymentForm.value.tableNo) {
    ElMessage.warning('缺少订单信息')
    goBack()
  }
})

const handlePay = async () => {
  if (!paymentForm.value.payType) {
    return ElMessage.warning('请选择支付方式')
  }

  // 如果用户名为空，根据角色决定使用什么值
  let username = paymentForm.value.username
  if (!username) {
    if (userStore.role === 'CUSTOMER') {
      // 顾客端：使用当前登录用户
      username = userStore.userInfo.username
    }
    // 收银台/服务员：username为null或空字符串，后端只记录流水
  }

  payLoading.value = true
  try {
    await payOrder(
        paymentForm.value.tableNo,
        paymentForm.value.payType,
        username || null  // 如果为空则传null
    )

    ElMessage.success('支付成功！')

    // 根据角色返回不同页面
    if (userStore.role === 'CASHIER') {
      router.push('/cashier')
    } else if (userStore.role === 'WAITER') {
      router.push('/waiter')
    } else if (userStore.role === 'CUSTOMER') {
      router.push('/customer')
    } else {
      router.push('/login')
    }
  } catch (e) {
    console.error('支付失败:', e)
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
</script>

<style scoped>
.payment-container {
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
  padding: 40px 30px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: flex-start;
}

.hero-panel {
  width: 100%;
  max-width: 800px;
  margin: 0 auto 22px;
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  gap: 24px;
  padding: 28px 30px;
  border-radius: 28px;
  background:
    radial-gradient(circle at top right, rgba(255, 214, 107, 0.18), transparent 24%),
    linear-gradient(135deg, rgba(35, 73, 188, 0.96) 0%, rgba(79, 124, 255, 0.92) 48%, rgba(69, 192, 255, 0.88) 100%);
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

/* 支付卡片 */
.payment-card {
  width: 100%;
  max-width: 800px;
  border-radius: 28px;
  border: 1px solid rgba(180, 193, 218, 0.2);
  background: rgba(255, 255, 255, 0.88);
  box-shadow: 0 24px 54px rgba(20, 34, 65, 0.12);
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
  font-size: 20px;
  font-weight: 600;
  color: #303133;
}

.back-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  border-radius: 10px;
}

.payment-content {
  padding: 10px 0;
}

/* 订单信息区域 */
.order-info-section {
  margin-bottom: 20px;
  padding: 6px 0 4px;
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

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
  margin-bottom: 25px;
}

.info-item {
  padding: 20px;
  background: linear-gradient(135deg, rgba(79, 124, 255, 0.06) 0%, rgba(255, 255, 255, 0.82) 100%);
  border-radius: 18px;
  border: 1px solid rgba(173, 188, 218, 0.18);
}

.info-label {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #909399;
  margin-bottom: 10px;
  font-weight: 500;
}

.info-value {
  font-size: 16px;
  color: #303133;
  font-weight: 600;
}

.amount-section {
  padding: 30px;
  background: linear-gradient(135deg, #fff4f1 0%, #ffe7df 100%);
  border-radius: 22px;
  text-align: center;
  border: 1px solid rgba(245, 108, 108, 0.16);
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.55);
}

.amount-label {
  font-size: 16px;
  color: #606266;
  margin-bottom: 10px;
  font-weight: 500;
}

.amount-display {
  display: flex;
  align-items: baseline;
  justify-content: center;
  gap: 4px;
}

.currency {
  font-size: 28px;
  color: #f56c6c;
  font-weight: 600;
}

.amount {
  font-size: 52px;
  color: #f56c6c;
  font-weight: 800;
}

/* 支付表单 */
.payment-form {
  margin-top: 30px;
}

.form-tip {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  margin-top: 8px;
  padding: 8px 12px;
  border-radius: 8px;
}

.success-tip {
  color: #67c23a;
  background: #f0f9ff;
}

.info-tip {
  color: #409eff;
  background: #ecf5ff;
}

/* 支付方式卡片 */
.payment-methods {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 15px;
  width: 100%;
}

.payment-method-card {
  padding: 25px 15px;
  border: 1px solid rgba(173, 188, 218, 0.26);
  border-radius: 20px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;
  background: rgba(255, 255, 255, 0.9);
  box-shadow: 0 12px 28px rgba(20, 34, 65, 0.06);
}

.payment-method-card:hover {
  border-color: #4f7cff;
  transform: translateY(-3px);
  box-shadow: 0 18px 34px rgba(79, 124, 255, 0.16);
}

.payment-method-card.active {
  border-color: #4f7cff;
  background: linear-gradient(135deg, #3f68eb 0%, #4f7cff 50%, #45c0ff 100%);
  box-shadow: 0 18px 36px rgba(63, 104, 235, 0.28);
}

.method-icon {
  margin-bottom: 12px;
  transition: all 0.3s;
}

.method-name {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  transition: all 0.3s;
}

.payment-method-card.active .method-name {
  color: white;
}

.check-mark {
  position: absolute;
  top: 10px;
  right: 10px;
  width: 24px;
  height: 24px;
  background: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #67c23a;
}

/* 支付按钮 */
.pay-btn {
  width: 100%;
  border-radius: 16px;
  font-size: 18px;
  font-weight: 700;
  padding: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  background: linear-gradient(135deg, #3f68eb 0%, #4f7cff 50%, #45c0ff 100%);
  border: none;
  box-shadow: 0 18px 36px rgba(63, 104, 235, 0.28);
}

.pay-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 22px 42px rgba(63, 104, 235, 0.34);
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
    padding: 20px 15px;
  }

  .hero-panel {
    padding: 22px 20px;
    flex-direction: column;
    align-items: flex-start;
  }

  .hero-title {
    font-size: 28px;
  }

  .info-grid {
    grid-template-columns: 1fr;
  }

  .payment-methods {
    grid-template-columns: repeat(2, 1fr);
  }

  .amount {
    font-size: 36px;
  }
}
</style>
