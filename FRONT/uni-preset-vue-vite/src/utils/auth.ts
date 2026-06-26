// 用户认证状态管理工具
import { ref, computed } from 'vue'
import { logger } from '@/utils/logger'

// 全局登录状态
const isLoggedIn = ref(false)
const userInfo = ref<any>(null)

// 检查登录状态
export function checkLoginStatus() {
  const userId = uni.getStorageSync('userId')
  const token = uni.getStorageSync('token')
  const username = uni.getStorageSync('username')
  const email = uni.getStorageSync('email')
  
  if (userId && token) {
    isLoggedIn.value = true
    userInfo.value = {
      userId,
      username,
      email
    }
    return true
  } else {
    isLoggedIn.value = false
    userInfo.value = null
    return false
  }
}

// 设置登录状态
export function setLoginStatus(userData: any) {
  isLoggedIn.value = true
  userInfo.value = userData
  
  // 保存到本地存储（确保所有字段都存在）
  if (userData.userId) {
    uni.setStorageSync('userId', userData.userId)
  }
  if (userData.token) {
    uni.setStorageSync('token', userData.token)
  }
  if (userData.refreshToken) {
    uni.setStorageSync('refreshToken', userData.refreshToken)
  }
  if (userData.username) {
    uni.setStorageSync('username', userData.username)
  }
  if (userData.email) {
    uni.setStorageSync('email', userData.email)
  }
  
  // 验证保存是否成功
  const savedUserId = uni.getStorageSync('userId')
  const savedToken = uni.getStorageSync('token')
  if (savedUserId && savedToken) {
    logger.log('登录状态已保存到本地存储:', { userId: savedUserId, hasToken: !!savedToken })
  } else {
    logger.warn('警告：登录状态保存可能失败')
  }
}

// 清除登录状态
export function clearLoginStatus() {
  isLoggedIn.value = false
  userInfo.value = null
  
  // 清除本地存储
  uni.removeStorageSync('userId')
  uni.removeStorageSync('token')
  uni.removeStorageSync('refreshToken')
  uni.removeStorageSync('username')
  uni.removeStorageSync('email')
}

// 获取当前用户ID
export function getCurrentUserId() {
  return uni.getStorageSync('userId')
}

// 获取当前Token
export function getCurrentToken() {
  return uni.getStorageSync('token')
}

// 检查是否为测试用户
export function isTestUser() {
  const userId = getCurrentUserId()
  return userId === 'test-user-001'
}

// 导出响应式状态
export { isLoggedIn, userInfo }

// 初始化时检查登录状态
checkLoginStatus()