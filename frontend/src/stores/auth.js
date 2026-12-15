import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { authApi } from '../api'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem('aidrama_token') || '')
  const user = ref(JSON.parse(localStorage.getItem('aidrama_user') || 'null'))

  const isLogin = computed(() => !!token.value)
  const isAdmin = computed(() => user.value?.role === 'ADMIN')

  function setAuth(payload) {
    token.value = payload.token
    user.value = payload.user
    localStorage.setItem('aidrama_token', payload.token)
    localStorage.setItem('aidrama_user', JSON.stringify(payload.user))
  }

  async function login(form) {
    const { data } = await authApi.login(form)
    setAuth(data)
    return data
  }

  async function register(form) {
    const { data } = await authApi.register(form)
    setAuth(data)
    return data
  }

  async function fetchMe() {
    if (!token.value) return
    try {
      const { data } = await authApi.me()
      user.value = data
      localStorage.setItem('aidrama_user', JSON.stringify(data))
    } catch {
      logout()
    }
  }

  function logout() {
    token.value = ''
    user.value = null
    localStorage.removeItem('aidrama_token')
    localStorage.removeItem('aidrama_user')
  }

  return { token, user, isLogin, isAdmin, setAuth, login, register, fetchMe, logout }
})
