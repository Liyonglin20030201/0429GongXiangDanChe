import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { getUserInfo, login, logout, register } from '@/api/auth'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(null)
  const isLoggedIn = computed(() => !!token.value && !!userInfo.value)

  const setToken = (newToken) => {
    token.value = newToken
    if (newToken) {
      localStorage.setItem('token', newToken)
    } else {
      localStorage.removeItem('token')
    }
  }

  const setUserInfo = (info) => {
    userInfo.value = info
    if (info) {
      localStorage.setItem('userInfo', JSON.stringify(info))
    } else {
      localStorage.removeItem('userInfo')
    }
  }

  const loginAction = async (loginForm) => {
    try {
      const response = await login(loginForm)
      if (response.data.code === 200) {
        const { token, user } = response.data.data
        setToken(token)
        setUserInfo(user)
        return { success: true, message: '登录成功' }
      }
      return { success: false, message: response.data.message || '登录失败' }
    } catch (error) {
      return { success: false, message: error.response?.data?.message || '登录失败' }
    }
  }

  const registerAction = async (registerForm) => {
    try {
      const response = await register(registerForm)
      if (response.data.code === 200) {
        const { token, user } = response.data.data
        setToken(token)
        setUserInfo(user)
        return { success: true, message: '注册成功' }
      }
      return { success: false, message: response.data.message || '注册失败' }
    } catch (error) {
      return { success: false, message: error.response?.data?.message || '注册失败' }
    }
  }

  const fetchUserInfo = async () => {
    try {
      const response = await getUserInfo()
      if (response.data.code === 200) {
        setUserInfo(response.data.data)
        return { success: true }
      }
      return { success: false }
    } catch (error) {
      return { success: false }
    }
  }

  const logoutAction = () => {
    setToken('')
    setUserInfo(null)
  }

  const initStore = () => {
    const savedToken = localStorage.getItem('token')
    const savedUserInfo = localStorage.getItem('userInfo')
    
    if (savedToken) {
      token.value = savedToken
    }
    if (savedUserInfo) {
      try {
        userInfo.value = JSON.parse(savedUserInfo)
      } catch (e) {
        userInfo.value = null
      }
    }
  }

  return {
    token,
    userInfo,
    isLoggedIn,
    setToken,
    setUserInfo,
    loginAction,
    registerAction,
    fetchUserInfo,
    logoutAction,
    initStore
  }
})
