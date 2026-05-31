import { defineStore } from 'pinia'
import { login, register, getUserInfo } from '@/api/user'
import { ElMessage } from 'element-plus'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userInfo: null,
    creditScore: 100
  }),

  getters: {
    isLoggedIn: (state) => !!state.token,
    isAdmin: (state) => state.userInfo?.role === 'admin',
    isStudent: (state) => state.userInfo?.role === 'student'
  },

  actions: {
    async login(loginForm) {
      try {
        const res = await login(loginForm)
        if (!res || !res.data) {
          throw new Error('Invalid response format')
        }

        this.token = res.data.token
        this.userInfo = res.data.user

        if (this.userInfo.username === 'admin') {
          this.userInfo.role = 'admin'
        } else if (!this.userInfo.role) {
          this.userInfo.role = 'student'
        }

        this.creditScore = res.data.user.creditScore
        localStorage.setItem('token', this.token)
        localStorage.setItem('userInfo', JSON.stringify(this.userInfo))

        return res
      } catch (error) {
        throw error
      }
    },

    async register(registerForm) {
      try {
        const res = await register(registerForm)
        ElMessage.success('注册成功，请登录')
        return res
      } catch (error) {
        throw error
      }
    },

    async fetchUserInfo() {
      try {
        const res = await getUserInfo()
        this.userInfo = res.data
        // 给用户设置role，用户名admin为管理员
        if (this.userInfo.username === 'admin') {
          this.userInfo.role = 'admin'
        } else if (!this.userInfo.role) {
          this.userInfo.role = 'student'
        }
        this.creditScore = res.data.creditScore
        localStorage.setItem('userInfo', JSON.stringify(this.userInfo))
        return res
      } catch (error) {
        throw error
      }
    },

    initUserInfo() {
      const token = localStorage.getItem('token')
      const userInfo = localStorage.getItem('userInfo')
      if (token) {
        this.token = token
      }
      if (userInfo) {
        this.userInfo = JSON.parse(userInfo)
        // 给用户设置role，用户名admin为管理员
        if (this.userInfo.username === 'admin') {
          this.userInfo.role = 'admin'
        } else if (!this.userInfo.role) {
          this.userInfo.role = 'student'
        }
        this.creditScore = this.userInfo.creditScore
      }
    },

    logout() {
      this.token = ''
      this.userInfo = null
      this.creditScore = 100
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
    },

    updateCreditScore(score) {
      this.creditScore = score
      if (this.userInfo) {
        this.userInfo.creditScore = score
        localStorage.setItem('userInfo', JSON.stringify(this.userInfo))
      }
    }
  }
})