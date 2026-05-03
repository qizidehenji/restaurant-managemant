<template>
  <div class="login-container">
    <!-- 背景动画元素 -->
    <div class="bg-shapes">
      <div class="shape shape-1"></div>
      <div class="shape shape-2"></div>
      <div class="shape shape-3"></div>
    </div>

    <div class="login-wrapper">
      <!-- Logo 和标题区域 -->
      <div class="login-header">
        <div class="logo-icon">
          <el-icon :size="48"><Food /></el-icon>
        </div>
        <h1 class="title">餐饮管理系统</h1>
        <p class="subtitle">Restaurant Management System</p>
      </div>

      <!-- 登录卡片 -->
      <el-card class="login-card" shadow="never">
        <el-tabs v-model="loginType" class="login-tabs">
          <el-tab-pane name="staff">
            <template #label>
              <span class="tab-label">
                <el-icon><User /></el-icon>
                员工登录
              </span>
            </template>

            <el-form :model="staffForm" class="login-form">
              <el-form-item>
                <el-input
                    v-model="staffForm.username"
                    placeholder="请输入用户名或手机号"
                    prefix-icon="User"
                    size="large"
                    clearable
                />
              </el-form-item>

              <el-form-item>
                <el-input
                    v-model="staffForm.password"
                    type="password"
                    placeholder="请输入密码"
                    prefix-icon="Lock"
                    show-password
                    size="large"
                    @keyup.enter="handleStaffLogin"
                />
              </el-form-item>

              <el-form-item>
                <el-button
                    type="primary"
                    @click="handleStaffLogin"
                    :loading="staffLoading"
                    size="large"
                    class="login-btn"
                >
                  <el-icon v-if="!staffLoading"><Right /></el-icon>
                  {{ staffLoading ? '登录中...' : '登 录' }}
                </el-button>
              </el-form-item>
            </el-form>
          </el-tab-pane>

          <el-tab-pane name="customer">
            <template #label>
              <span class="tab-label">
                <el-icon><Avatar /></el-icon>
                顾客登录
              </span>
            </template>

            <el-form :model="customerForm" class="login-form">
              <el-form-item>
                <el-input
                    v-model="customerForm.username"
                    placeholder="请输入用户名"
                    prefix-icon="User"
                    size="large"
                    clearable
                />
              </el-form-item>

              <el-form-item>
                <el-input
                    v-model="customerForm.password"
                    type="password"
                    placeholder="请输入密码"
                    prefix-icon="Lock"
                    show-password
                    size="large"
                    @keyup.enter="handleCustomerLogin"
                />
              </el-form-item>

              <el-form-item>
                <el-button
                    type="primary"
                    @click="handleCustomerLogin"
                    :loading="customerLoading"
                    size="large"
                    class="login-btn"
                >
                  <el-icon v-if="!customerLoading"><Right /></el-icon>
                  {{ customerLoading ? '登录中...' : '登 录' }}
                </el-button>
              </el-form-item>

              <el-form-item>
                <el-button
                    link
                    @click="showRegisterDialog = true"
                    class="register-link"
                >
                  还没有账号？立即注册
                </el-button>
              </el-form-item>
            </el-form>
          </el-tab-pane>
        </el-tabs>
      </el-card>
    </div>

    <!-- 顾客注册弹窗 -->
    <el-dialog
        v-model="showRegisterDialog"
        title=""
        width="450px"
        class="register-dialog"
        :show-close="false"
    >
      <template #header>
        <div class="dialog-header">
          <el-icon :size="32" color="#409eff"><UserFilled /></el-icon>
          <h3>顾客注册</h3>
        </div>
      </template>

      <el-form :model="registerForm" class="register-form">
        <el-form-item>
          <el-input
              v-model="registerForm.phone"
              placeholder="请输入手机号"
              prefix-icon="Iphone"
              size="large"
              clearable
          />
        </el-form-item>

        <el-form-item>
          <el-input
              v-model="registerForm.customerName"
              placeholder="请输入姓名"
              prefix-icon="User"
              size="large"
              clearable
          />
        </el-form-item>

        <el-form-item>
          <el-input
              v-model="registerForm.password"
              type="password"
              placeholder="密码（至少6位，包含大小写字母和数字）"
              prefix-icon="Lock"
              show-password
              size="large"
          />
        </el-form-item>

        <el-form-item>
          <el-input
              v-model="registerForm.confirmPassword"
              type="password"
              placeholder="请再次输入密码"
              prefix-icon="Lock"
              show-password
              size="large"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="showRegisterDialog = false" size="large">取消</el-button>
          <el-button type="primary" @click="handleRegister" size="large">
            <el-icon><Check /></el-icon>
            注 册
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  User,
  Lock,
  Right,
  Avatar,
  Food,
  UserFilled,
  Check,
  Iphone
} from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { login } from '@/api/login'
import request from '@/api/request'

const router = useRouter()
const userStore = useUserStore()

// 登录类型切换
const loginType = ref('staff')

// 员工登录表单
const staffForm = reactive({ username: '', password: '' })
const staffLoading = ref(false)

// 顾客登录表单
const customerForm = reactive({ username: '', password: '' })
const customerLoading = ref(false)

// 注册相关
const showRegisterDialog = ref(false)
const registerForm = reactive({
  phone: '',
  customerName: '',
  password: '',
  confirmPassword: ''
})

// 员工登录 - 发送明文密码（HTTPS保护）
const handleStaffLogin = async () => {
  if (!staffForm.username || !staffForm.password) {
    return ElMessage.warning('请输入用户名和密码')
  }

  staffLoading.value = true
  try {
    console.log('=== 员工登录 ===')
    console.log('用户名:', staffForm.username)

    // 发送明文密码，后端使用 BCrypt 验证
    const res = await login({
      username: staffForm.username,
      password: staffForm.password
    })

    console.log('员工登录返回:', res)

    if (res && res.token) {
      userStore.setToken(res.token)
      userStore.setUserInfo({
        username: res.username || staffForm.username,
        role: res.role
      })

      // 根据角色跳转
      if (res.role === 'ADMIN') {
        router.push('/admin')
      } else if (res.role === 'CASHIER') {
        router.push('/cashier')
      } else if (res.role === 'KITCHEN') {
        router.push('/kitchen')
      } else if (res.role === 'WAITER') {
        router.push('/waiter')
      } else {
        ElMessage.error('未知角色')
        return
      }

      ElMessage.success('登录成功')
    } else {
      ElMessage.error('登录失败：返回数据异常')
    }
  } catch (e) {
    console.error('登录错误:', e)
    ElMessage.error(e.message || '登录失败，请检查用户名和密码')
  } finally {
    staffLoading.value = false
  }
}

// 顾客登录 - 发送明文密码
const handleCustomerLogin = async () => {
  if (!customerForm.username || !customerForm.password) {
    return ElMessage.warning('请输入用户名和密码')
  }

  customerLoading.value = true
  try {
    console.log('=== 顾客登录 ===')
    console.log('用户名:', customerForm.username)

    // 发送明文密码，后端使用 BCrypt 验证
    const res = await request({
      url: '/member/login',
      method: 'post',
      data: {
        username: customerForm.username,
        password: customerForm.password
      }
    })

    console.log('顾客登录返回:', res)

    if (res && res.token) {
      userStore.setToken(res.token)
      userStore.setUserInfo({
        username: res.username || customerForm.username,
        role: 'CUSTOMER'
      })

      router.push('/customer')
      ElMessage.success('登录成功')
    } else {
      ElMessage.error('登录失败：返回数据异常')
    }
  } catch (e) {
    console.error('顾客登录错误:', e)
    ElMessage.error(e.message || '登录失败，请检查用户名和密码')
  } finally {
    customerLoading.value = false
  }
}

// 顾客注册 - 发送明文密码
const handleRegister = async () => {
  if (!registerForm.phone || !registerForm.customerName || !registerForm.password) {
    return ElMessage.warning('请填写完整信息')
  }

  if (registerForm.password !== registerForm.confirmPassword) {
    return ElMessage.warning('两次密码输入不一致')
  }

  if (registerForm.password.length < 6) {
    return ElMessage.warning('密码长度不能少于6位')
  }

  // 密码强度校验
  const passwordRegex = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)[a-zA-Z\d]{6,}$/
  if (!passwordRegex.test(registerForm.password)) {
    return ElMessage.warning('密码必须包含大小写字母和数字')
  }

  try {
    console.log('=== 顾客注册 ===')

    // 发送明文密码，后端使用 BCrypt 加密存储
    const res = await request({
      url: '/member/register/customer',
      method: 'post',
      data: {
        phone: registerForm.phone,
        customerName: registerForm.customerName,
        password: registerForm.password,
        confirmPassword: registerForm.confirmPassword
      }
    })

    console.log('注册返回数据:', res)

    // 获取账号信息（可能是 username、account、customerNo 等字段）
    const account = res?.username || res?.account || res?.customerNo || res?.userCode || '未知'

    ElMessageBox.alert(
        `<div style="text-align: center; padding: 20px;">
        <p style="font-size: 16px; color: #303133; margin-bottom: 15px;">注册成功！</p>
        <p style="font-size: 14px; color: #606266; margin-bottom: 10px;">您的顾客账号为：</p>
        <p style="font-size: 28px; font-weight: bold; color: #409eff; letter-spacing: 2px; background: #f0f7ff; padding: 15px; border-radius: 8px; border: 2px dashed #409eff;">${account}</p>
        <p style="font-size: 12px; color: #909399; margin-top: 15px;">请妥善保管此账号，用于登录系统</p>
      </div>`,
        '注册成功',
        {
          confirmButtonText: '我知道了',
          type: 'success',
          dangerouslyUseHTMLString: true,
          callback: () => {
            showRegisterDialog.value = false
            // 清空表单
            registerForm.phone = ''
            registerForm.customerName = ''
            registerForm.password = ''
            registerForm.confirmPassword = ''
          }
        }
    )
  } catch (e) {
    console.error('注册失败:', e)
    ElMessage.error(e.message || '注册失败，请稍后重试')
  }
}

</script>

<style scoped>
.login-container {
  position: relative;
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 32px 18px;
  background:
    radial-gradient(circle at 15% 20%, rgba(255, 255, 255, 0.24), transparent 24%),
    radial-gradient(circle at 82% 18%, rgba(125, 211, 252, 0.22), transparent 22%),
    radial-gradient(circle at 70% 80%, rgba(255, 255, 255, 0.12), transparent 18%),
    linear-gradient(135deg, #3554d1 0%, #4f7cff 42%, #43b7ff 100%);
  overflow: hidden;
}

/* 背景动画形状 */
.bg-shapes {
  position: absolute;
  width: 100%;
  height: 100%;
  overflow: hidden;
  z-index: 0;
}

.shape {
  position: absolute;
  border-radius: 50%;
  animation: float 20s infinite ease-in-out;
  filter: blur(2px);
}

.shape-1 {
  width: 340px;
  height: 340px;
  background: rgba(255, 255, 255, 0.14);
  top: -100px;
  left: -100px;
  animation-delay: 0s;
}

.shape-2 {
  width: 240px;
  height: 240px;
  background: rgba(255, 255, 255, 0.1);
  bottom: -50px;
  right: -50px;
  animation-delay: 5s;
}

.shape-3 {
  width: 180px;
  height: 180px;
  background: rgba(255, 255, 255, 0.08);
  top: 50%;
  right: 10%;
  animation-delay: 10s;
}

@keyframes float {
  0%, 100% {
    transform: translateY(0) rotate(0deg);
  }
  50% {
    transform: translateY(-30px) rotate(180deg);
  }
}

/* 登录包装器 */
.login-wrapper {
  position: relative;
  z-index: 1;
  width: 100%;
  max-width: 520px;
  padding: 20px;
}

/* 头部区域 */
.login-header {
  text-align: center;
  margin-bottom: 32px;
  animation: slideDown 0.6s ease-out;
}

@keyframes slideDown {
  from {
    opacity: 0;
    transform: translateY(-30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.logo-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 88px;
  height: 88px;
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.22), rgba(255, 255, 255, 0.12));
  backdrop-filter: blur(18px);
  border: 1px solid rgba(255, 255, 255, 0.32);
  border-radius: 28px;
  margin-bottom: 18px;
  color: white;
  box-shadow: 0 20px 44px rgba(11, 31, 89, 0.22);
}

.title {
  font-size: 36px;
  font-weight: 800;
  color: white;
  margin: 0 0 10px 0;
  letter-spacing: 0.04em;
  text-shadow: 0 10px 24px rgba(11, 31, 89, 0.24);
}

.subtitle {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.82);
  margin: 0;
  letter-spacing: 0.24em;
  text-transform: uppercase;
}

/* 登录卡片 - 玻璃态效果 */
.login-card {
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(24px);
  border-radius: 28px;
  border: 1px solid rgba(255, 255, 255, 0.42);
  box-shadow: 0 28px 60px rgba(14, 31, 84, 0.2);
  animation: slideUp 0.6s ease-out;
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.login-card :deep(.el-card__body) {
  padding: 42px 42px 34px;
}

/* Tab 样式优化 */
.login-tabs :deep(.el-tabs__header) {
  margin-bottom: 26px;
}

.login-tabs :deep(.el-tabs__nav-wrap::after) {
  height: 1px;
  background: linear-gradient(to right, transparent, #e4e7ed, transparent);
}

.login-tabs :deep(.el-tabs__item) {
  font-size: 16px;
  font-weight: 600;
  padding: 0 30px;
  height: 52px;
  line-height: 52px;
  transition: all 0.3s;
}

.login-tabs :deep(.el-tabs__item.is-active) {
  color: #667eea;
  font-weight: 600;
}

.login-tabs :deep(.el-tabs__active-bar) {
  height: 3px;
  border-radius: 2px;
  background: linear-gradient(90deg, #667eea, #764ba2);
}

.tab-label {
  display: flex;
  align-items: center;
  gap: 8px;
}

/* 表单样式 */
.login-form {
  margin-top: 20px;
}

.login-form :deep(.el-form-item) {
  margin-bottom: 24px;
}

.login-form :deep(.el-input__wrapper) {
  border-radius: 16px;
  padding: 14px 18px;
  min-height: 52px;
  box-shadow: 0 8px 20px rgba(28, 49, 100, 0.06);
  transition: all 0.3s;
}

.login-form :deep(.el-input__wrapper:hover) {
  transform: translateY(-1px);
  box-shadow: 0 14px 24px rgba(79, 124, 255, 0.14);
}

.login-form :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px rgba(79, 124, 255, 0.7), 0 0 0 5px rgba(79, 124, 255, 0.12);
}

.login-form :deep(.el-input__inner) {
  font-size: 15px;
}

/* 登录按钮 */
.login-btn {
  width: 100%;
  height: 54px;
  font-size: 16px;
  font-weight: 700;
  border-radius: 16px;
  background: linear-gradient(135deg, #3f68eb 0%, #4f7cff 52%, #45c0ff 100%);
  border: none;
  box-shadow: 0 18px 34px rgba(63, 104, 235, 0.34);
  transition: all 0.3s;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.login-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 22px 40px rgba(63, 104, 235, 0.4);
}

.login-btn:active {
  transform: translateY(0);
}

/* 注册链接 */
.register-link {
  width: 100%;
  color: #3f68eb;
  font-size: 14px;
  font-weight: 600;
  transition: all 0.3s;
}

.register-link:hover {
  color: #1f56d6;
}

/* 注册对话框 */
.register-dialog :deep(.el-dialog) {
  border-radius: 20px;
  overflow: hidden;
}

.register-dialog :deep(.el-dialog__header) {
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

.register-dialog :deep(.el-dialog__body) {
  padding: 30px;
}

.register-form :deep(.el-form-item) {
  margin-bottom: 20px;
}

.register-form :deep(.el-input__wrapper) {
  border-radius: 12px;
  padding: 12px 16px;
}

.dialog-footer {
  display: flex;
  gap: 12px;
  justify-content: flex-end;
}

.dialog-footer .el-button {
  min-width: 100px;
  border-radius: 10px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .login-wrapper {
    padding: 8px;
  }

  .title {
    font-size: 30px;
  }

  .login-card :deep(.el-card__body) {
    padding: 30px 20px 24px;
  }

  .shape-1 {
    width: 200px;
    height: 200px;
  }

  .shape-2 {
    width: 150px;
    height: 150px;
  }

  .shape-3 {
    width: 100px;
    height: 100px;
  }
}
</style>
