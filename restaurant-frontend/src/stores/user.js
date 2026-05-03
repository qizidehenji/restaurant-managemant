import { defineStore } from 'pinia'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userInfo: (() => {
      try {
        const info = localStorage.getItem('userInfo')
        return info ? JSON.parse(info) : {}
      } catch (e) {
        return {}
      }
    })(),
    role: localStorage.getItem('role') || ''
  }),
  
  actions: {
    setToken(token) {
      this.token = token
      localStorage.setItem('token', token)
    },
    setUserInfo(info) {
      this.userInfo = info
      this.role = info.role || ''
      localStorage.setItem('userInfo', JSON.stringify(info))
      localStorage.setItem('role', info.role)
    },
    logout() {
      this.token = ''
      this.userInfo = {}
      this.role = ''
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      localStorage.removeItem('role')
    }
  },
  
  getters: {
    isAdmin() { return this.role === 'ADMIN' },
    isCustomer() { return this.role === 'CUSTOMER' }
  }
})