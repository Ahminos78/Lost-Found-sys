import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import authApi from '@/api/authApi'
import router from '@/router/routes'

/**
 * 认证状态管理
 * Token 和 用户信息 持久化到 localStorage
 */
export const useAuthStore = defineStore('authStore', () => {
  // ---- 状态 ----
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || 'null'))

  // ---- 计算属性 ----
  const isLoggedIn = computed(() => !!token.value)
  const isAdmin = computed(() => userInfo.value?.roleType === 'ADMIN')
  const nickname = computed(() => userInfo.value?.nickname || userInfo.value?.username || '')

  // ---- 方法 ----
  async function signIn(username, password) {
    try {
      const res = await authApi.login({ username, password })
      token.value = res.data.token
      userInfo.value = res.data
      localStorage.setItem('token', res.data.token)
      localStorage.setItem('userInfo', JSON.stringify(res.data))
      ElMessage.success('登录成功，欢迎回来')
      return true
    } catch {
      return false
    }
  }

  async function signUp(formData) {
    try {
      await authApi.register(formData)
      ElMessage.success('注册成功，请登录')
      return true
    } catch {
      return false
    }
  }

  async function restoreSession() {
    try {
      const res = await authApi.getInfo()
      userInfo.value = res.data
      localStorage.setItem('userInfo', JSON.stringify(res.data))
    } catch {
      signOut()
    }
  }

  function signOut() {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
    router.push('/auth/sign-in')
  }

  return { token, userInfo, isLoggedIn, isAdmin, nickname,
           signIn, signUp, restoreSession, signOut }
})
