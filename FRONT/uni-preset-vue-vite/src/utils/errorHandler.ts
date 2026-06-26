// API错误处理工具
import { logger } from './logger'

interface ApiError {
  code: number
  message: string
  data?: any
}

// 处理API错误
export function handleApiError(error: any): void {
  logger.error('API错误:', error)
  
  if (error.code) {
    switch (error.code) {
      case 401:
        // 未授权，跳转到登录页面
        uni.showToast({
          title: '登录已过期，请重新登录',
          icon: 'none'
        })
        setTimeout(() => {
          uni.navigateTo({
            url: '/pages/login/index'
          })
        }, 1500)
        break
        
      case 403:
        uni.showToast({
          title: '权限不足',
          icon: 'none'
        })
        break
        
      case 404:
        uni.showToast({
          title: '资源不存在',
          icon: 'none'
        })
        break
        
      case 409:
        uni.showToast({
          title: '资源冲突',
          icon: 'none'
        })
        break
        
      case 422:
        uni.showToast({
          title: '数据验证失败',
          icon: 'none'
        })
        break
        
      case 429:
        uni.showToast({
          title: '请求过于频繁，请稍后再试',
          icon: 'none'
        })
        break
        
      case 500:
        uni.showToast({
          title: '服务器内部错误',
          icon: 'none'
        })
        break
        
      default:
        uni.showToast({
          title: error.message || '请求失败',
          icon: 'none'
        })
    }
  } else {
    // 网络错误或其他错误
    uni.showToast({
      title: '网络连接失败，请检查网络设置',
      icon: 'none'
    })
  }
}

// 处理网络错误
export function handleNetworkError(): void {
  uni.showToast({
    title: '网络连接失败',
    icon: 'none'
  })
}

// 处理超时错误
export function handleTimeoutError(): void {
  uni.showToast({
    title: '请求超时，请重试',
    icon: 'none'
  })
}
