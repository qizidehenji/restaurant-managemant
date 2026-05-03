import {createRouter, createWebHashHistory, createWebHistory} from 'vue-router'
import { useUserStore } from '@/stores/user'
import Login from '@/views/Login.vue'
import Admin from '@/views/Admin.vue'
import Cashier from '@/views/Cashier.vue'
import Kitchen from '@/views/Kitchen.vue'
import Customer from '@/views/Customer.vue'
import Waiter from '@/views/Waiter.vue'
import Payment from '@/views/Payment.vue'
import RechargeRecord from '@/views/RechargeRecord.vue'

const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: Login
  },
  {
    path: '/admin',
    name: 'Admin',
    component: Admin,
    meta: { requiresAuth: true, roles: ['ADMIN'] }
  },
  {
    path: '/cashier',
    name: 'Cashier',
    component: Cashier,
    meta: { requiresAuth: true, roles: ['CASHIER'] }
  },
  {
    path: '/kitchen',
    name: 'Kitchen',
    component: Kitchen,
    meta: { requiresAuth: true, roles: ['KITCHEN'] }
  },
  {
    path: '/customer',
    name: 'Customer',
    component: Customer,
    meta: { requiresAuth: true, roles: ['CUSTOMER'] }
  },
  {
    path: '/waiter',
    name: 'Waiter',
    component: Waiter,
    meta: { requiresAuth: true, roles: ['WAITER'] }
  },
  {
    path: '/payment',
    name: 'Payment',
    component: Payment,
    meta: { requiresAuth: true }
  },
  {
    path: '/recharge',
    name: 'Recharge',
    component: RechargeRecord,
    meta: { requiresAuth: true }
  }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

router.beforeEach((to, from) => {
  const userStore = useUserStore()

  if (to.meta.requiresAuth) {
    if (!userStore.token) {
      return '/login'
    }

    if (to.meta.roles && !to.meta.roles.includes(userStore.role)) {
      return '/login'
    }
  }

  return true
})

export default router
