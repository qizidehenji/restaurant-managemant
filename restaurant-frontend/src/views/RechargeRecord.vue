<template>
  <div class="recharge-container">
    <!-- 顶部导航 -->
    <el-header class="header">
      <div class="header-left">
        <div class="logo">
          <el-icon :size="32" color="#667eea"><Wallet /></el-icon>
          <h2>{{ isCustomer ? '我的钱包' : '会员充值' }}</h2>
        </div>
      </div>
      <div class="header-right">
        <el-button type="info" size="default" @click="goBack" class="action-btn">
          <el-icon><ArrowLeft /></el-icon>
          返回
        </el-button>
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
          <p class="hero-eyebrow">Wallet Center</p>
          <h1 class="hero-title">{{ isCustomer ? '我的钱包与余额记录' : '会员充值与钱包管理' }}</h1>
          <p class="hero-description">让充值、余额、积分与会员检索集中在更明确的财务界面里。</p>
        </div>
        <div class="hero-badges">
          <span class="hero-badge">会员 {{ members.length }}</span>
          <span class="hero-badge">已选 {{ selectedMembers.length }}</span>
        </div>
      </section>
      <!-- 搜索条件（仅管理员和收银员可见） -->
      <el-card v-if="canSearch" class="search-card fade-in">
        <template #header>
          <div class="card-header-title">
            <el-icon :size="20" color="#667eea"><Search /></el-icon>
            <span>搜索筛选</span>
          </div>
        </template>

        <el-form :model="searchForm" :inline="true" class="search-form">
          <el-form-item label="会员账号">
            <el-input
                v-model="searchForm.memberAccount"
                placeholder="账号或手机号"
                clearable
                prefix-icon="User"
            />
          </el-form-item>
          <el-form-item label="会员姓名">
            <el-input
                v-model="searchForm.memberName"
                placeholder="姓名包含"
                clearable
                prefix-icon="UserFilled"
            />
          </el-form-item>
          <el-form-item label="手机号">
            <el-input
                v-model="searchForm.phone"
                placeholder="手机号包含"
                clearable
                prefix-icon="Phone"
            />
          </el-form-item>
          <el-form-item label="余额范围">
            <el-input-number
                v-model="searchForm.minBalance"
                placeholder="最小"
                :min="0"
                :precision="2"
                controls-position="right"
            />
            <span class="range-separator">-</span>
            <el-input-number
                v-model="searchForm.maxBalance"
                placeholder="最大"
                :min="0"
                :precision="2"
                controls-position="right"
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="searchMembers" class="search-btn">
              <el-icon><Search /></el-icon>
              搜索
            </el-button>
            <el-button @click="resetSearch" class="reset-btn">
              <el-icon><RefreshRight /></el-icon>
              重置
            </el-button>
          </el-form-item>
        </el-form>
      </el-card>

      <!-- 会员列表 -->
      <el-card class="data-card fade-in">
        <template #header>
          <div class="card-header">
            <div class="header-title">
              <el-icon :size="20" color="#667eea"><User /></el-icon>
              <span>{{ isCustomer ? '我的钱包' : '会员列表' }}</span>
            </div>
            <div>
              <el-button
                  v-if="!isCustomer && selectedMembers.length > 0"
                  type="warning"
                  size="default"
                  @click="openBatchRechargeDialog"
                  class="batch-recharge-btn"
              >
                <el-icon><Coin /></el-icon>
                批量充值 ({{ selectedMembers.length }}人)
              </el-button>
            </div>
          </div>
        </template>

        <el-table
            :data="members"
            border
            stripe
            @selection-change="handleSelectionChange"
            class="modern-table"
            :header-cell-style="{ background: '#f5f7fa', color: '#606266' }"
        >
          <el-table-column
              v-if="!isCustomer"
              type="selection"
              width="55"
          />
          <el-table-column prop="id" label="ID" width="80" align="center" />
          <el-table-column prop="account" label="会员账号" width="140">
            <template #default="{ row }">
              <div class="account-cell">
                <el-icon><User /></el-icon>
                <span>{{ row.account }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="phone" label="手机号" width="140">
            <template #default="{ row }">
              <div class="phone-cell">
                <el-icon><Phone /></el-icon>
                <span>{{ row.phone || '-' }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="balance" label="当前余额" width="140" align="center">
            <template #default="{ row }">
              <div class="amount-display balance-amount">
                <span class="currency">¥</span>
                <span class="amount">{{ row.balance?.toFixed(2) || '0.00' }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="points" label="积分" width="120" align="center">
            <template #default="{ row }">
              <el-tag type="success" effect="light">
                <el-icon><Star /></el-icon>
                {{ row.points || 0 }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="180" fixed="right" align="center">
            <template #default="{ row }">
              <el-button
                  type="primary"
                  size="default"
                  @click="openSingleRechargeDialog(row)"
                  class="action-btn-recharge"
              >
                <el-icon><Plus /></el-icon>
                充值
              </el-button>
              <el-button
                  v-if="!isCustomer"
                  type="info"
                  size="default"
                  @click="viewWalletDetail(row)"
                  class="action-btn-detail"
              >
                <el-icon><View /></el-icon>
                详情
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <el-pagination
            v-if="!isCustomer"
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[10, 20, 50, 100]"
            :total="total"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
            class="pagination"
        />
      </el-card>
    </el-main>

    <!-- 单人充值弹窗 -->
    <el-dialog
        v-model="singleRechargeVisible"
        title="会员充值"
        width="600px"
        class="recharge-dialog"
    >
      <div class="dialog-content">
        <div class="member-info-section">
          <h4 class="section-title">
            <el-icon><User /></el-icon>
            会员信息
          </h4>
          <div class="info-grid">
            <div class="info-item">
              <span class="label">会员账号：</span>
              <span class="value">{{ singleRechargeForm.account }}</span>
            </div>
            <div class="info-item">
              <span class="label">当前余额：</span>
              <div class="amount-display balance-amount">
                <span class="currency">¥</span>
                <span class="amount">{{ singleRechargeForm.balance?.toFixed(2) || '0.00' }}</span>
              </div>
            </div>
          </div>
        </div>

        <el-divider />

        <el-form
            :model="singleRechargeForm"
            :rules="rechargeRules"
            ref="singleRechargeFormRef"
            label-width="120px"
            class="recharge-form"
        >
          <el-form-item label="充值金额" prop="amount">
            <el-input-number
                v-model="singleRechargeForm.amount"
                :min="0.01"
                :step="10"
                :precision="2"
                controls-position="right"
                style="width: 100%;"
                placeholder="请输入充值金额"
                @change="calculateBonus"
                size="large"
            />
          </el-form-item>

          <el-form-item label="赠送金额">
            <div class="bonus-info">
              <div class="bonus-amount">
                <span class="currency">¥</span>
                <span class="amount">{{ calculatedBonus.toFixed(2) }}</span>
              </div>
              <div v-if="calculatedBonus > 0" class="bonus-tip">
                <el-icon><SuccessFilled /></el-icon>
                <span>充值满100元即享赠款优惠！</span>
              </div>
            </div>
          </el-form-item>

          <el-form-item label="实际到账">
            <div class="total-amount-display">
              <div class="amount-display total-amount">
                <span class="currency">¥</span>
                <span class="amount">{{ ((singleRechargeForm.amount || 0) + calculatedBonus).toFixed(2) }}</span>
              </div>
            </div>
          </el-form-item>

          <el-form-item label="备注">
            <el-input
                v-model="singleRechargeForm.remark"
                type="textarea"
                placeholder="输入备注信息（可选）"
                :rows="3"
            />
          </el-form-item>
        </el-form>
      </div>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="singleRechargeVisible = false" size="default">取消</el-button>
          <el-button
              type="primary"
              @click="submitSingleRecharge"
              :loading="rechargeLoading"
              size="large"
              class="confirm-btn"
          >
            <el-icon v-if="!rechargeLoading"><CircleCheck /></el-icon>
            {{ rechargeLoading ? '充值中...' : '确认充值' }}
          </el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 批量充值弹窗（仅管理员和收银员） -->
    <el-dialog
        v-model="batchRechargeVisible"
        title="批量充值"
        width="700px"
        class="recharge-dialog"
    >
      <div class="dialog-content">
        <div class="batch-summary">
          <div class="summary-item">
            <span class="label">选中人数：</span>
            <el-tag type="primary" size="large">{{ selectedMembers.length }} 人</el-tag>
          </div>
        </div>

        <el-divider />

        <el-form
            :model="batchRechargeForm"
            :rules="rechargeRules"
            ref="batchRechargeFormRef"
            label-width="120px"
            class="recharge-form"
        >
          <el-form-item label="每人充值金额" prop="amount">
            <el-input-number
                v-model="batchRechargeForm.amount"
                :min="0.01"
                :step="10"
                :precision="2"
                controls-position="right"
                style="width: 100%;"
                placeholder="请输入每人充值金额"
                @change="calculateBatchBonus"
                size="large"
            />
          </el-form-item>

          <el-form-item label="每人赠送金额">
            <div class="bonus-info">
              <div class="bonus-amount">
                <span class="currency">¥</span>
                <span class="amount">{{ batchCalculatedBonus.toFixed(2) }}</span>
              </div>
            </div>
          </el-form-item>

          <el-form-item label="每人实际到账">
            <div class="per-person-total">
              <div class="amount-display">
                <span class="currency">¥</span>
                <span class="amount">{{ ((batchRechargeForm.amount || 0) + batchCalculatedBonus).toFixed(2) }}</span>
              </div>
            </div>
          </el-form-item>

          <el-divider content-position="left">
            <span class="divider-label">总计</span>
          </el-divider>

          <div class="batch-totals">
            <div class="total-row">
              <span class="label">总充值金额：</span>
              <div class="amount-display">
                <span class="currency">¥</span>
                <span class="amount">{{ (batchRechargeForm.amount * selectedMembers.length).toFixed(2) }}</span>
              </div>
            </div>
            <div class="total-row bonus-row">
              <span class="label">总赠送金额：</span>
              <div class="amount-display bonus-amount">
                <span class="currency">¥</span>
                <span class="amount">{{ (batchCalculatedBonus * selectedMembers.length).toFixed(2) }}</span>
              </div>
            </div>
            <div class="total-row grand-total">
              <span class="label">总到账金额：</span>
              <div class="amount-display grand-total-amount">
                <span class="currency">¥</span>
                <span class="amount">{{ ((batchRechargeForm.amount + batchCalculatedBonus) * selectedMembers.length).toFixed(2) }}</span>
              </div>
            </div>
          </div>

          <el-form-item label="备注">
            <el-input
                v-model="batchRechargeForm.remark"
                type="textarea"
                placeholder="输入备注信息（可选）"
                :rows="3"
            />
          </el-form-item>
        </el-form>
      </div>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="batchRechargeVisible = false" size="default">取消</el-button>
          <el-button
              type="primary"
              @click="submitBatchRecharge"
              :loading="rechargeLoading"
              size="large"
              class="confirm-btn"
          >
            <el-icon v-if="!rechargeLoading"><CircleCheck /></el-icon>
            {{ rechargeLoading ? '充值中...' : '确认批量充值' }}
          </el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 钱包详情弹窗（仅管理员和收银员） -->
    <el-dialog
        v-model="walletDetailVisible"
        title="钱包详情"
        width="800px"
        class="wallet-dialog"
    >
      <div v-if="walletDetail" class="wallet-content">
        <el-descriptions :column="2" border class="wallet-descriptions">
          <el-descriptions-item label="会员账号">
            <div class="account-cell">
              <el-icon><User /></el-icon>
              <span>{{ walletDetail.account }}</span>
            </div>
          </el-descriptions-item>
          <el-descriptions-item label="手机号">
            <div class="phone-cell">
              <el-icon><Phone /></el-icon>
              <span>{{ walletDetail.phone || '-' }}</span>
            </div>
          </el-descriptions-item>
          <el-descriptions-item label="当前余额">
            <div class="amount-display balance-amount">
              <span class="currency">¥</span>
              <span class="amount">{{ walletDetail.balance?.toFixed(2) || '0.00' }}</span>
            </div>
          </el-descriptions-item>
          <el-descriptions-item label="积分">
            <el-tag type="success" effect="light" size="large">
              <el-icon><Star /></el-icon>
              {{ walletDetail.points || 0 }}
            </el-tag>
          </el-descriptions-item>
        </el-descriptions>

        <el-divider content-position="left">
          <span class="divider-label">
            <el-icon><Document /></el-icon>
            账单记录
          </span>
        </el-divider>

        <el-table
            :data="walletDetail.bills || []"
            border
            stripe
            max-height="350"
            class="modern-table"
        >
          <el-table-column prop="id" label="ID" width="80" align="center" />
          <el-table-column prop="type" label="类型" width="100" align="center">
            <template #default="{ row }">
              <el-tag :type="row.type === 1 ? 'success' : 'warning'" effect="light">
                {{ row.type === 1 ? '充值' : '消费' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="amount" label="金额" width="140" align="center">
            <template #default="{ row }">
              <div class="amount-display">
                <span class="currency">¥</span>
                <span class="amount">{{ row.amount?.toFixed(2) }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="beforeBalance" label="操作前余额" width="140" align="center" />
          <el-table-column prop="afterBalance" label="操作后余额" width="140" align="center" />
          <el-table-column prop="createTime" label="时间" width="180" />
          <el-table-column prop="remark" label="备注" />
        </el-table>
      </div>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="walletDetailVisible = false" size="default">关闭</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { memberWalletApi, getCustomerList } from '@/api/staff'
import {
  Wallet,
  ArrowLeft,
  SwitchButton,
  Search,
  User,
  UserFilled,
  Phone,
  RefreshRight,
  Coin,
  Star,
  Plus,
  View,
  CircleCheck,
  SuccessFilled,
  Document
} from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

// 分页数据
const members = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const selectedMembers = ref([])

// 搜索条件
const searchForm = reactive({
  memberAccount: '',
  memberName: '',
  phone: '',
  minBalance: null,
  maxBalance: null
})

// 单人充值表单
const singleRechargeForm = reactive({
  id: null,
  account: '',
  balance: 0,
  amount: 0,
  remark: ''
})

// 批量充值表单
const batchRechargeForm = reactive({
  amount: 0,
  remark: ''
})

// 弹窗控制
const singleRechargeVisible = ref(false)
const batchRechargeVisible = ref(false)
const walletDetailVisible = ref(false)
const rechargeLoading = ref(false)
const walletDetail = ref(null)

// 赠送金额
const calculatedBonus = ref(0)
const batchCalculatedBonus = ref(0)

// 表单引用
const singleRechargeFormRef = ref()
const batchRechargeFormRef = ref()

// 表单验证规则
const rechargeRules = {
  amount: [
    { required: true, message: '请输入充值金额', trigger: 'blur' },
    { type: 'number', min: 0.01, message: '充值金额必须大于0', trigger: 'blur' }
  ]
}

// 权限控制
const isCustomer = computed(() => {
  return userStore.role === 'CUSTOMER'
})

const canSearch = computed(() => {
  return userStore.role === 'ADMIN' || userStore.role === 'CASHIER'
})

// 计算赠送金额规则
// 充值金额 >= 100: 赠送 5%
// 充值金额 >= 300: 赠送 10%
// 充值金额 >= 500: 赠送 15%
// 充值金额 >= 1000: 赠送 20%
const calculateBonusAmount = (amount) => {
  if (!amount || amount <= 0) return 0

  let bonusRate = 0
  if (amount >= 1000) {
    bonusRate = 0.20  // 20%
  } else if (amount >= 500) {
    bonusRate = 0.15  // 15%
  } else if (amount >= 300) {
    bonusRate = 0.10  // 10%
  } else if (amount >= 100) {
    bonusRate = 0.05  // 5%
  }

  return amount * bonusRate
}

// 计算单人充值赠款
const calculateBonus = () => {
  calculatedBonus.value = calculateBonusAmount(singleRechargeForm.amount)
}

// 计算批量充值赠款
const calculateBatchBonus = () => {
  batchCalculatedBonus.value = calculateBonusAmount(batchRechargeForm.amount)
}

// 加载会员列表
const loadMembers = async () => {
  try {
    const params = {}

    // 如果是普通顾客，只查看自己的信息
    if (isCustomer.value) {
      params.memberAccount = userStore.userInfo.username
    } else {
      // 管理员和收银员可以搜索和分页
      params.page = currentPage.value
      params.size = pageSize.value

      if (searchForm.memberAccount) {
        params.memberAccount = searchForm.memberAccount
      }
      if (searchForm.memberName) {
        params.memberName = searchForm.memberName
      }
      if (searchForm.phone) {
        params.phone = searchForm.phone
      }
      if (searchForm.minBalance !== null && searchForm.minBalance !== '') {
        params.minBalance = searchForm.minBalance
      }
      if (searchForm.maxBalance !== null && searchForm.maxBalance !== '') {
        params.maxBalance = searchForm.maxBalance
      }
    }

    const res = await getCustomerList(params)

    // 处理分页数据结构
    if (res && res.records) {
      members.value = res.records
      total.value = res.total || 0
    } else if (Array.isArray(res)) {
      // 兼容旧格式（直接返回数组）
      members.value = res
      total.value = res.length
    } else {
      members.value = []
      total.value = 0
    }

    console.log('会员列表数据:', members.value)
    console.log('总数:', total.value)
  } catch (error) {
    console.error('加载会员列表失败:', error)
    ElMessage.error('加载会员列表失败')
    members.value = []
    total.value = 0
  }
}

// 搜索会员
const searchMembers = () => {
  currentPage.value = 1
  loadMembers()
}

// 重置搜索
const resetSearch = () => {
  searchForm.memberAccount = ''
  searchForm.memberName = ''
  searchForm.phone = ''
  searchForm.minBalance = null
  searchForm.maxBalance = null
  searchMembers()
}

// 分页处理
const handleSizeChange = (size) => {
  pageSize.value = size
  loadMembers()
}

const handleCurrentChange = (page) => {
  currentPage.value = page
  loadMembers()
}

// 选择变化
const handleSelectionChange = (selection) => {
  selectedMembers.value = selection
}

// 返回上一页
const goBack = () => {
  router.back()
}

// 打开单人充值弹窗
const openSingleRechargeDialog = (member) => {
  singleRechargeForm.id = member.id
  singleRechargeForm.account = member.account
  singleRechargeForm.balance = member.balance || 0
  singleRechargeForm.amount = 0
  singleRechargeForm.remark = ''
  calculatedBonus.value = 0
  singleRechargeVisible.value = true
}

// 打开批量充值弹窗
const openBatchRechargeDialog = () => {
  batchRechargeForm.amount = 0
  batchRechargeForm.remark = ''
  batchCalculatedBonus.value = 0
  batchRechargeVisible.value = true
}

// 提交单人充值
const submitSingleRecharge = async () => {
  try {
    await singleRechargeFormRef.value.validate()

    rechargeLoading.value = true

    // 构建充值数据，包含充值金额和赠款
    const rechargeData = {
      username: singleRechargeForm.account,
      amount: singleRechargeForm.amount.toString(),
      bonusAmount: calculatedBonus.value.toString()  // 赠送金额
    }

    await memberWalletApi.recharge(rechargeData)

    ElMessage.success(`充值成功！充值¥${singleRechargeForm.amount.toFixed(2)}，赠送¥${calculatedBonus.value.toFixed(2)}`)
    singleRechargeVisible.value = false
    loadMembers()
  } catch (error) {
    console.error('充值失败:', error)
    ElMessage.error('充值失败：' + (error.message || '未知错误'))
  } finally {
    rechargeLoading.value = false
  }
}

// 提交批量充值
const submitBatchRecharge = async () => {
  try {
    await batchRechargeFormRef.value.validate()

    if (selectedMembers.value.length === 0) {
      ElMessage.warning('请选择要充值的会员')
      return
    }

    rechargeLoading.value = true

    const usernames = selectedMembers.value.map(m => m.account)

    // 构建批量充值数据，包含充值金额和赠款
    const batchData = {
      usernames: usernames,
      amount: batchRechargeForm.amount.toString(),
      bonusAmount: batchCalculatedBonus.value.toString()  // 赠送金额
    }

    await memberWalletApi.batchRecharge(batchData)

    ElMessage.success(`批量充值成功！共 ${selectedMembers.value.length} 人，每人充值¥${batchRechargeForm.amount.toFixed(2)}，赠送¥${batchCalculatedBonus.value.toFixed(2)}`)

    batchRechargeVisible.value = false
    selectedMembers.value = []
    loadMembers()
  } catch (error) {
    console.error('批量充值失败:', error)
    ElMessage.error('批量充值失败：' + (error.message || '未知错误'))
  } finally {
    rechargeLoading.value = false
  }
}

// 查看钱包详情
const viewWalletDetail = async (member) => {
  try {
    const res = await memberWalletApi.getWalletInfo(member.account)
    walletDetail.value = res
    walletDetailVisible.value = true
  } catch (error) {
    console.error('获取钱包详情失败:', error)
    ElMessage.error('获取钱包详情失败')
  }
}

// 退出登录
const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}

onMounted(() => {
  loadMembers()
})
</script>

<style scoped>
.recharge-container {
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
    linear-gradient(135deg, rgba(35, 73, 188, 0.96) 0%, rgba(79, 124, 255, 0.92) 48%, rgba(31, 200, 166, 0.88) 100%);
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

/* 搜索卡片 */
.search-card {
  margin-bottom: 25px;
  border-radius: 24px;
  border: 1px solid rgba(180, 193, 218, 0.2);
  background: rgba(255, 255, 255, 0.86);
  box-shadow: 0 16px 38px rgba(20, 34, 65, 0.08);
}

.card-header-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.search-form {
  margin: 0;
}

.search-form :deep(.el-form-item) {
  margin-bottom: 15px;
}

.range-separator {
  margin: 0 8px;
  color: #909399;
}

.search-btn,
.reset-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  border-radius: 10px;
}

/* 数据卡片 */
.data-card {
  border-radius: 24px;
  border: 1px solid rgba(180, 193, 218, 0.2);
  background: rgba(255, 255, 255, 0.86);
  box-shadow: 0 18px 42px rgba(20, 34, 65, 0.08);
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

.batch-recharge-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  border-radius: 14px;
}

/* 表格样式 */
.modern-table {
  border-radius: 12px;
  overflow: hidden;
}

.account-cell,
.phone-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.amount-display {
  display: flex;
  align-items: baseline;
  gap: 2px;
}

.currency {
  font-size: 14px;
  color: #f56c6c;
  font-weight: 600;
}

.amount {
  font-size: 16px;
  color: #f56c6c;
  font-weight: 700;
}

.balance-amount .currency {
  font-size: 16px;
}

.balance-amount .amount {
  font-size: 18px;
}

.action-btn-recharge,
.action-btn-detail {
  display: flex;
  align-items: center;
  gap: 4px;
  border-radius: 12px;
}

/* 分页 */
.pagination {
  margin-top: 25px;
  display: flex;
  justify-content: flex-end;
}

/* 对话框样式 */
.recharge-dialog :deep(.el-dialog__header) {
  border-bottom: 2px solid #f0f0f0;
  padding-bottom: 20px;
}

.dialog-content {
  padding: 10px 0;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 15px;
}

.member-info-section {
  margin-bottom: 20px;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
}

.info-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px;
  background: rgba(79, 124, 255, 0.05);
  border-radius: 14px;
}

.info-item .label {
  color: #909399;
  font-weight: 500;
}

.info-item .value {
  color: #303133;
  font-weight: 600;
}

.recharge-form {
  margin-top: 20px;
}

.bonus-info {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.bonus-amount {
  display: flex;
  align-items: baseline;
  gap: 2px;
}

.bonus-amount .currency {
  font-size: 18px;
  color: #67c23a;
}

.bonus-amount .amount {
  font-size: 24px;
  color: #67c23a;
  font-weight: 700;
}

.bonus-tip {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #67c23a;
  padding: 8px 12px;
  background: rgba(103, 194, 58, 0.08);
  border-radius: 12px;
}

.total-amount-display {
  padding: 20px;
  background: linear-gradient(135deg, #fff4f1 0%, #ffe7df 100%);
  border-radius: 18px;
  text-align: center;
  border: 1px solid rgba(245, 108, 108, 0.16);
}

.total-amount .currency {
  font-size: 24px;
}

.total-amount .amount {
  font-size: 36px;
}

.batch-summary {
  margin-bottom: 20px;
}

.summary-item {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 16px;
}

.summary-item .label {
  color: #606266;
  font-weight: 500;
}

.per-person-total {
  padding: 15px;
  background: #f5f7fa;
  border-radius: 10px;
}

.divider-label {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}

.batch-totals {
  padding: 20px;
  background: rgba(79, 124, 255, 0.05);
  border-radius: 18px;
  margin: 20px 0;
}

.total-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px dashed #dcdfe6;
}

.total-row:last-child {
  border-bottom: none;
}

.total-row .label {
  color: #606266;
  font-weight: 500;
}

.bonus-row .label {
  color: #67c23a;
}

.grand-total {
  padding-top: 15px;
  margin-top: 10px;
  border-top: 2px solid #dcdfe6;
}

.grand-total .label {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.grand-total-amount .currency {
  font-size: 20px;
}

.grand-total-amount .amount {
  font-size: 28px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.confirm-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  border-radius: 14px;
  font-weight: 600;
}

/* 钱包详情对话框 */
.wallet-dialog :deep(.el-dialog__header) {
  border-bottom: 2px solid #f0f0f0;
  padding-bottom: 20px;
}

.wallet-content {
  padding: 10px 0;
}

.wallet-descriptions {
  margin-bottom: 20px;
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

  .info-grid {
    grid-template-columns: 1fr;
  }

  .search-form {
    flex-direction: column;
  }
}
</style>
