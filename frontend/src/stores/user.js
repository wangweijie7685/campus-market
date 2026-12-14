import { defineStore } from 'pinia'
import api from '../api'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('cm_token') || '',
    user: JSON.parse(localStorage.getItem('cm_user') || 'null')
  }),
  getters: {
    isLogin: s => !!s.token,
    role: s => s.user?.role || '',
    isAdmin: s => s.user?.role === 'ADMIN'
  },
  actions: {
    async login(data) {
      const r = await api.post('/auth/login', data)
      this.setUser(r.data)
      return r
    },
    async register(data) {
      const r = await api.post('/auth/register', data)
      this.setUser(r.data)
      return r
    },
    setUser(data) {
      this.token = data.token
      this.user = { userId: data.userId, username: data.username, nickname: data.nickname, role: data.role }
      localStorage.setItem('cm_token', data.token)
      localStorage.setItem('cm_user', JSON.stringify(this.user))
    },
    logout() {
      this.token = ''
      this.user = null
      localStorage.removeItem('cm_token')
      localStorage.removeItem('cm_user')
    }
  }
})
