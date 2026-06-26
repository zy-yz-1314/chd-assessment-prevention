// 测试认证工具 - 用于绕过数据库问题
// 当后端数据库未准备好时使用
import { logger } from './logger'

export function createTestUser() {
  const testUser = {
    userId: 'test-user-001',
    username: 'testuser',
    email: 'test@example.com',
    token: 'test-jwt-token-12345',
    refreshToken: 'test-refresh-token-67890'
  }
  
  // 保存到本地存储
  uni.setStorageSync('userId', testUser.userId)
  uni.setStorageSync('token', testUser.token)
  uni.setStorageSync('refreshToken', testUser.refreshToken)
  uni.setStorageSync('username', testUser.username)
  uni.setStorageSync('email', testUser.email)
  
  logger.log('测试用户已创建并保存:', testUser)
  return testUser
}

export function isTestUserLoggedIn(): boolean {
  const userId = uni.getStorageSync('userId')
  const token = uni.getStorageSync('token')
  return !!(userId && token)
}

export function clearTestUser() {
  uni.removeStorageSync('userId')
  uni.removeStorageSync('token')
  uni.removeStorageSync('refreshToken')
  uni.removeStorageSync('username')
  uni.removeStorageSync('email')
  logger.log('测试用户信息已清除')
}
