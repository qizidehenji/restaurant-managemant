<template>
  <div class="admin-container">
    <!-- 顶部导航栏 -->
    <el-header class="header">
      <div class="header-left">
        <div class="logo">
          <div class="logo-icon">
            <el-icon :size="28"><Monitor /></el-icon>
          </div>
          <span class="logo-text">餐饮管理系统后台</span>
        </div>
      </div>

      <div class="header-right">
        <el-dropdown @command="handleCommand" trigger="click">
          <div class="user-info">
            <el-avatar :size="36" class="user-avatar">
              {{ userStore.userInfo.username?.charAt(0)?.toUpperCase() }}
            </el-avatar>
            <span class="username">{{ userStore.userInfo.username }}</span>
            <el-icon><ArrowDown /></el-icon>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="recharge">
                <el-icon><Wallet /></el-icon>
                会员充值
              </el-dropdown-item>
              <el-dropdown-item divided command="logout">
                <el-icon><SwitchButton /></el-icon>
                退出登录
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </el-header>

    <!-- 主内容区 -->
    <el-main class="main-content">
      <div class="content-wrapper">
        <el-tabs v-model="activeTab" class="modern-tabs">
          <el-tab-pane name="dish">
            <template #label>
              <span class="tab-label">
                <el-icon><Dish /></el-icon>
                菜品管理
              </span>
            </template>
            <DishManagement ref="dishManagementRef" />
          </el-tab-pane>

          <el-tab-pane name="order">
            <template #label>
              <span class="tab-label">
                <el-icon><Document /></el-icon>
                订单管理
              </span>
            </template>
            <OrderManagement ref="orderManagementRef" @pay-for-customer="handlePayForCustomer" />
          </el-tab-pane>

          <el-tab-pane name="staff">
            <template #label>
              <span class="tab-label">
                <el-icon><User /></el-icon>
                员工管理
              </span>
            </template>
            <StaffManagement ref="staffManagementRef" />
          </el-tab-pane>

          <el-tab-pane name="customer">
            <template #label>
              <span class="tab-label">
                <el-icon><Avatar /></el-icon>
                顾客管理
              </span>
            </template>
            <CustomerManagement ref="customerManagementRef" />
          </el-tab-pane>

          <el-tab-pane name="sales">
            <template #label>
              <span class="tab-label">
                <el-icon><TrendCharts /></el-icon>
                销售流水
              </span>
            </template>
            <SalesRecordManagement ref="salesRecordManagementRef" />
          </el-tab-pane>

          <el-tab-pane name="rechargeRecord">
            <template #label>
              <span class="tab-label">
                <el-icon><Coin /></el-icon>
                充值记录
              </span>
            </template>
            <RechargeRecordManagement ref="rechargeRecordManagementRef" />
          </el-tab-pane>
        </el-tabs>
      </div>
    </el-main>

    <!-- 弹窗：代支付 -->
    <el-dialog
        v-model="payDialogVisible"
        title=""
        width="500px"
        class="pay-dialog"
        :show-close="false"
    >
      <template #header>
        <div class="dialog-header">
          <el-icon :size="32" color="#409eff"><CreditCard /></el-icon>
          <h3>代顾客支付</h3>
        </div>
      </template>

      <el-form :model="payForm" label-width="100px" class="pay-form">
        <el-form-item label="订单号">
          <el-input v-model="payForm.orderNo" disabled>
            <template #prefix>
              <el-icon><Document /></el-icon>
            </template>
          </el-input>
        </el-form-item>

        <el-form-item label="桌号">
          <el-input v-model="payForm.tableNo" disabled>
            <template #prefix>
              <el-icon><Location /></el-icon>
            </template>
          </el-input>
        </el-form-item>

        <el-form-item label="应付金额">
          <div class="amount-display">
            <span class="currency">¥</span>
            <span class="amount">{{ payForm.totalAmount }}</span>
          </div>
        </el-form-item>

        <el-form-item label="顾客用户名">
          <el-input
              v-model="payForm.username"
              placeholder="选填，不填则仅记录流水账单"
              clearable
          >
            <template #prefix>
              <el-icon><User /></el-icon>
            </template>
          </el-input>
          <div class="form-tip">
            <el-icon><InfoFilled /></el-icon>
            <span>填写用户名可关联积分和消费记录，不填则仅记录流水账单</span>
          </div>
        </el-form-item>

        <el-form-item label="支付方式" required>
          <el-radio-group v-model="payForm.payType" class="payment-radio-group">
            <el-radio-button value="BALANCE">
              <el-icon><Wallet /></el-icon>
              余额支付
            </el-radio-button>
            <el-radio-button value="WECHAT">
              <el-icon><ChatDotRound /></el-icon>
              微信支付
            </el-radio-button>
            <el-radio-button value="ALIPAY">
              <el-icon><Alipay /></el-icon>
              支付宝
            </el-radio-button>
            <el-radio-button value="CASH">
              <el-icon><Money /></el-icon>
              现金支付
            </el-radio-button>
          </el-radio-group>
        </el-form-item>
      </el-form>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="payDialogVisible = false" size="large">取消</el-button>
          <el-button
              type="primary"
              @click="handleConfirmPay"
              :loading="payLoading"
              size="large"
              class="confirm-btn"
          >
            <el-icon v-if="!payLoading"><Check /></el-icon>
            {{ payLoading ? '处理中...' : '确认支付' }}
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { payOrder } from '@/api/order'
import {
  Monitor,
  ArrowDown,
  Wallet,
  SwitchButton,
  Dish,
  Document,
  User,
  Avatar,
  TrendCharts,
  Coin,
  CreditCard,
  Location,
  InfoFilled,
  ChatDotRound,
  Money,
  Check
} from '@element-plus/icons-vue'
import DishManagement from '@/components/admin/DishManagement.vue'
import OrderManagement from '@/components/admin/OrderManagement.vue'
import StaffManagement from '@/components/admin/StaffManagement.vue'
import CustomerManagement from '@/components/admin/CustomerManagement.vue'
import SalesRecordManagement from '@/components/admin/SalesRecordManagement.vue'
import RechargeRecordManagement from '@/components/admin/RechargeRecordManagement.vue'

const router = useRouter()
const userStore = useUserStore()

const activeTab = ref('dish')
const payDialogVisible = ref(false)
const payLoading = ref(false)

const dishManagementRef = ref(null)
const orderManagementRef = ref(null)
const staffManagementRef = ref(null)
const customerManagementRef = ref(null)
const salesRecordManagementRef = ref(null)
const rechargeRecordManagementRef = ref(null)

const payForm = reactive({ orderNo: '', tableNo: '', totalAmount: 0, username: '', payType: 'CASH' })

const handlePayForCustomer = (order) => {
  payForm.orderNo = order.orderNo
  payForm.tableNo = order.tableNo
  payForm.totalAmount = order.amount
  payForm.username = ''
  payForm.payType = 'CASH'
  payDialogVisible.value = true
}

const handleConfirmPay = async () => {
  if (!payForm.payType) {
    return ElMessage.warning('请选择支付方式')
  }

  payLoading.value = true
  try {
    // 如果用户名为空，传null给后端
    const username = payForm.username || null
    await payOrder(payForm.tableNo, payForm.payType, username)
    ElMessage.success('支付成功！')
    payDialogVisible.value = false
    orderManagementRef.value?.loadOrders()
  } catch (e) {
    console.error('支付失败:', e)
  } finally {
    payLoading.value = false
  }
}

const handleCommand = (cmd) => {
  if (cmd === 'recharge') {
    router.push('/recharge')
  } else if (cmd === 'logout') {
    userStore.logout()
    router.push('/login')
    ElMessage.success('已退出')
  }
}
</script>

<style scoped>
.admin-container {
  min-height: 100vh;
  background:
    radial-gradient(circle at top left, rgba(79, 124, 255, 0.12), transparent 24%),
    linear-gradient(180deg, #f4f8ff 0%, #edf3fb 48%, #e7edf8 100%);
}

/* 顶部导航栏 */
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

.header-left {
  display: flex;
  align-items: center;
}

.logo {
  display: flex;
  align-items: center;
  gap: 12px;
}

.logo-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 45px;
  height: 45px;
  background: linear-gradient(135deg, #3554d1 0%, #45c0ff 100%);
  border-radius: 14px;
  color: white;
  box-shadow: 0 14px 28px rgba(63, 104, 235, 0.26);
}

.logo-text {
  font-size: 20px;
  font-weight: 800;
  background: linear-gradient(135deg, #3554d1 0%, #45c0ff 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 16px;
  border-radius: 14px;
  background: rgba(79, 124, 255, 0.06);
  border: 1px solid rgba(79, 124, 255, 0.1);
  cursor: pointer;
  transition: all 0.3s;
}

.user-info:hover {
  background: rgba(79, 124, 255, 0.12);
}

.user-avatar {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  font-weight: 600;
}

.username {
  color: #303133;
  font-weight: 500;
}

/* 主内容区 */
.main-content {
  padding: 28px;
}

.content-wrapper {
  max-width: 1400px;
  margin: 0 auto;
  background: rgba(255, 255, 255, 0.86);
  border-radius: 28px;
  border: 1px solid rgba(180, 193, 218, 0.2);
  box-shadow: 0 18px 44px rgba(20, 34, 65, 0.08);
  overflow: hidden;
  backdrop-filter: blur(12px);
}

/* Tab 样式 */
.modern-tabs :deep(.el-tabs__header) {
  margin: 0;
  background: linear-gradient(135deg, #f7faff 0%, rgba(255, 255, 255, 0.92) 100%);
  border-bottom: 1px solid rgba(184, 193, 212, 0.24);
}

.modern-tabs :deep(.el-tabs__nav-wrap::after) {
  display: none;
}

.modern-tabs :deep(.el-tabs__item) {
  font-size: 15px;
  font-weight: 600;
  padding: 0 24px;
  height: 60px;
  line-height: 60px;
  color: #606266;
  transition: all 0.3s;
}

.modern-tabs :deep(.el-tabs__item:hover) {
  color: #667eea;
}

.modern-tabs :deep(.el-tabs__item.is-active) {
  color: #3f68eb;
  font-weight: 700;
  background: rgba(255, 255, 255, 0.8);
}

.modern-tabs :deep(.el-tabs__active-bar) {
  height: 3px;
  background: linear-gradient(90deg, #3f68eb, #45c0ff);
}

.tab-label {
  display: flex;
  align-items: center;
  gap: 8px;
}

.modern-tabs :deep(.el-tabs__content) {
  padding: 30px;
}

/* 支付对话框 */
.pay-dialog :deep(.el-dialog) {
  border-radius: 20px;
  overflow: hidden;
}

.pay-dialog :deep(.el-dialog__header) {
  padding: 30px 30px 20px;
  margin: 0;
  background: linear-gradient(135deg, #eef3ff 0%, #dbeafe 100%);
}

.dialog-header {
  display: flex;
  align-items: center;
  gap: 12px;
}

.dialog-header h3 {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
  color: #303133;
}

.pay-dialog :deep(.el-dialog__body) {
  padding: 30px;
}

.pay-form :deep(.el-form-item) {
  margin-bottom: 24px;
}

.pay-form :deep(.el-input__wrapper) {
  border-radius: 12px;
  padding: 12px 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.amount-display {
  display: flex;
  align-items: baseline;
  gap: 4px;
  padding: 16px;
  background: linear-gradient(135deg, #fff4f1 0%, #ffe7df 100%);
  border-radius: 18px;
  border: 1px solid rgba(245, 108, 108, 0.16);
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

.form-tip {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: #909399;
  margin-top: 8px;
}

.payment-radio-group {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.payment-radio-group :deep(.el-radio-button) {
  width: 100%;
}

.payment-radio-group :deep(.el-radio-button__inner) {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 16px;
  border-radius: 12px;
  border: 2px solid #dcdfe6;
  transition: all 0.3s;
}

.payment-radio-group :deep(.el-radio-button__original-radio:checked + .el-radio-button__inner) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-color: #667eea;
  color: white;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
}

.dialog-footer {
  display: flex;
  gap: 12px;
  justify-content: flex-end;
}

.confirm-btn {
  min-width: 120px;
  background: linear-gradient(135deg, #3f68eb 0%, #4f7cff 50%, #45c0ff 100%);
  border: none;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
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

  .logo-text {
    font-size: 16px;
  }

  .main-content {
    padding: 15px;
  }

  .modern-tabs :deep(.el-tabs__content) {
    padding: 20px;
  }

  .payment-radio-group {
    grid-template-columns: 1fr;
  }
}
</style>
