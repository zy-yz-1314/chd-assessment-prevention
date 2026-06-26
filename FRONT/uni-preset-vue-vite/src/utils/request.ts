// API请求工具类
import { handleApiError, handleNetworkError, handleTimeoutError } from './errorHandler'
import { clearLoginStatus, checkLoginStatus } from './auth'
import { appConfig } from '@/config'
import { logger } from './logger'

const BASE_URL = appConfig.apiBaseUrl

interface ApiResponse<T = any> {
  code: number
  message: string
  data: T
  timestamp: number
}

interface RequestOptions {
  method?: 'GET' | 'POST' | 'PUT' | 'DELETE'
  data?: any
  header?: Record<string, string>
  showLoading?: boolean
  loadingText?: string
  timeout?: number  // 自定义超时时间（毫秒）
  requireAuth?: boolean  // 是否需要认证（默认true，公开接口设为false）
}

class Request {
  private baseURL: string
  private timeout: number = 30000  // 默认超时时间增加到30秒

  constructor(baseURL: string) {
    this.baseURL = baseURL
  }

  // 获取用户ID
  private getUserId(): string | null {
    return uni.getStorageSync('userId') || null
  }

  // 获取Token
  private getToken(): string | null {
    return uni.getStorageSync('token') || null
  }

  // 检查网络连接
  private async checkNetworkConnection(): Promise<boolean> {
    return new Promise((resolve) => {
      uni.getNetworkType({
        success: (res) => {
          logger.log('网络类型:', res.networkType)
          if (res.networkType === 'none') {
            uni.showToast({
              title: '网络连接不可用',
              icon: 'none'
            })
            resolve(false)
          } else {
            resolve(true)
          }
        },
        fail: () => {
          logger.error('获取网络状态失败')
          resolve(false)
        }
      })
    })
  }

  // 显示加载提示
  private showLoading(text: string = '请求中...') {
    uni.showLoading({
      title: text,
      mask: true
    })
  }

  // 隐藏加载提示
  private hideLoading() {
    uni.hideLoading()
  }

  // 处理响应
  private handleResponse<T>(response: any): Promise<ApiResponse<T>> {
    return new Promise((resolve, reject) => {
      logger.log('响应处理:', response.statusCode, response.data)
      
      if (response.statusCode === 200) {
        const data = response.data as ApiResponse<T>
        if (data.code === 200) {
          resolve(data)
        } else {
          logger.error('API错误:', data)
          handleApiError(data)
          reject(new Error(data.message || '请求失败'))
        }
      } else if (response.statusCode === 401) {
        logger.error('401未授权错误，Token可能无效')
        // 使用统一的清除登录状态函数
        clearLoginStatus()
        uni.showToast({
          title: '登录已过期，请重新登录',
          icon: 'none',
          duration: 2000
        })
        // 跳转到登录页
        setTimeout(() => {
          uni.navigateTo({ url: '/pages/login/index' })
        }, 2000)
        reject(new Error('登录已过期'))
      } else if (response.statusCode === 403) {
        logger.error('403权限错误，用户可能未登录')
        
        // 检查本地存储的用户信息
        const isLoggedIn = checkLoginStatus()
        
        if (!isLoggedIn) {
          logger.log('本地无用户信息，跳转到登录页')
          uni.showToast({
            title: '请先登录',
            icon: 'none',
            duration: 2000
          })
          // 跳转到登录页
          setTimeout(() => {
            uni.navigateTo({ url: '/pages/login/index' })
          }, 2000)
          reject(new Error('用户未登录'))
        } else {
          logger.log('本地有用户信息，但服务器返回403，可能是token过期')
          // 使用统一的清除登录状态函数
          clearLoginStatus()
          uni.showToast({
            title: '登录已过期，请重新登录',
            icon: 'none',
            duration: 2000
          })
          // 跳转到登录页
          setTimeout(() => {
            uni.navigateTo({ url: '/pages/login/index' })
          }, 2000)
          reject(new Error('登录已过期'))
        }
      } else if (response.statusCode === 404) {
        logger.error('404资源不存在')
        // 对于404错误，不总是显示toast（某些可选接口如系统配置可能不存在）
        // 只在开发环境或明确需要时显示
        if (process.env.NODE_ENV === 'development') {
          uni.showToast({
            title: '请求的资源不存在',
            icon: 'none'
          })
        }
        reject(new Error('资源不存在'))
      } else if (response.statusCode === 500) {
        logger.error('500服务器内部错误')
        const data = response.data as ApiResponse<any>
        const errorMessage = data?.message || '服务器内部错误'
        
        // 对于"问卷不存在"等业务错误，不显示通用错误提示，让调用方处理
        if (errorMessage.includes('问卷不存在') || errorMessage.includes('不存在')) {
          reject(new Error(errorMessage))
        } else {
          uni.showToast({
            title: errorMessage || '服务器内部错误，请稍后重试',
            icon: 'none'
          })
          reject(new Error(errorMessage))
        }
      } else {
        logger.error('网络错误:', response.statusCode)
        handleNetworkError()
        reject(new Error('网络请求失败'))
      }
    })
  }

  // 通用请求方法
  async request<T = any>(url: string, options: RequestOptions = {}): Promise<ApiResponse<T>> {
    const {
      method = 'GET',
      data,
      header = {},
      showLoading = true,
      loadingText = '请求中...',
      timeout = this.timeout,  // 使用自定义超时时间或默认值
      requireAuth = true  // 默认需要认证
    } = options

    // 显示加载提示
    if (showLoading) {
      this.showLoading(loadingText)
    }

    try {
      // 检查网络连接
      const isNetworkAvailable = await this.checkNetworkConnection()
      if (!isNetworkAvailable) {
        throw new Error('网络连接不可用')
      }

      // 构建请求头
      const requestHeader: Record<string, string> = {
        'Content-Type': 'application/json',
        ...header
      }

      // 根据 requireAuth 参数决定是否添加认证信息
      if (requireAuth) {
        const token = this.getToken()
        const userId = this.getUserId()
        
        if (token) {
          requestHeader['Authorization'] = `Bearer ${token}`
        }
        
        if (userId) {
          requestHeader['X-User-Id'] = userId
        }
      } else {
        // 公开接口：如果存在 userId，也可以添加（后端会忽略），但不强制要求
        const userId = this.getUserId()
        if (userId) {
          requestHeader['X-User-Id'] = userId
        }
      }

      logger.log('请求URL:', this.baseURL + url)
      logger.log('请求头:', requestHeader)
      logger.log('请求数据:', data)

      // 发起请求
      const response = await new Promise<any>((resolve, reject) => {
        uni.request({
          url: this.baseURL + url,
          method,
          data,
          header: requestHeader,
          timeout: timeout,  // 使用传入的超时时间
          success: (res) => {
            logger.log('响应状态:', res.statusCode)
            logger.log('响应数据:', res.data)
            resolve(res)
          },
          fail: (err) => {
            logger.error('请求失败:', err)
            reject(err)
          }
        })
      })

      return await this.handleResponse<T>(response)
    } catch (error) {
      logger.error('API请求错误:', error)
      
      // 检查是否是网络错误
      if (error.errMsg) {
        if (error.errMsg.includes('request:fail')) {
          logger.error('网络请求失败:', error.errMsg)
          uni.showToast({
            title: '网络连接失败，请检查网络设置',
            icon: 'none'
          })
          throw new Error('网络连接失败')
        } else if (error.errMsg.includes('timeout')) {
          logger.error('请求超时:', error.errMsg)
          uni.showToast({
            title: '请求超时，请重试',
            icon: 'none'
          })
          throw new Error('请求超时')
        } else if (error.errMsg.includes('abort')) {
          logger.error('请求被取消:', error.errMsg)
          uni.showToast({
            title: '请求被取消',
            icon: 'none'
          })
          throw new Error('请求被取消')
        }
      }
      
      // 检查是否是HTTP错误
      if (error.statusCode) {
        logger.error('HTTP错误:', error.statusCode, error.data)
        if (error.statusCode >= 400 && error.statusCode < 500) {
          uni.showToast({
            title: '请求参数错误',
            icon: 'none'
          })
          throw new Error('请求参数错误')
        } else if (error.statusCode >= 500) {
          uni.showToast({
            title: '服务器错误，请稍后重试',
            icon: 'none'
          })
          throw new Error('服务器错误')
        }
      }
      
      // 其他错误
      handleApiError(error)
      throw error
    } finally {
      if (showLoading) {
        this.hideLoading()
      }
    }
  }

  // GET请求
  async get<T = any>(url: string, options: Omit<RequestOptions, 'method'> = {}): Promise<ApiResponse<T>> {
    return this.request<T>(url, { ...options, method: 'GET' })
  }

  // POST请求
  async post<T = any>(url: string, data?: any, options: Omit<RequestOptions, 'method' | 'data'> = {}): Promise<ApiResponse<T>> {
    return this.request<T>(url, { ...options, method: 'POST', data })
  }

  // PUT请求
  async put<T = any>(url: string, data?: any, options: Omit<RequestOptions, 'method' | 'data'> = {}): Promise<ApiResponse<T>> {
    return this.request<T>(url, { ...options, method: 'PUT', data })
  }

  // DELETE请求
  async delete<T = any>(url: string, options: Omit<RequestOptions, 'method'> = {}): Promise<ApiResponse<T>> {
    return this.request<T>(url, { ...options, method: 'DELETE' })
  }

  // 文件上传
  async upload<T = any>(url: string, filePath: string, name: string = 'file', formData?: Record<string, any>): Promise<ApiResponse<T>> {
    const userId = this.getUserId()
    const token = this.getToken()
    
    if (!userId) {
      throw new Error('用户未登录')
    }

    // 构建请求头（不设置 Content-Type，让浏览器/uni-app 自动设置 multipart/form-data）
    const uploadHeader: Record<string, string> = {}
    
    if (token) {
      uploadHeader['Authorization'] = `Bearer ${token}`
    }
    
    if (userId) {
      uploadHeader['X-User-Id'] = userId
    }

    return new Promise((resolve, reject) => {
      uni.uploadFile({
        url: this.baseURL + url,
        filePath,
        name,
        formData: {
          ...formData
          // 注意：不在这里添加 userId，应该通过 X-User-Id 请求头传递
        },
        header: uploadHeader,
        success: (response) => {
          try {
            const data = JSON.parse(response.data) as ApiResponse<T>
            if (data.code === 200) {
              resolve(data)
            } else {
              uni.showToast({
                title: data.message || '上传失败',
                icon: 'none'
              })
              reject(new Error(data.message || '上传失败'))
            }
          } catch (error) {
            reject(error)
          }
        },
        fail: (error) => {
          uni.showToast({
            title: '上传失败',
            icon: 'none'
          })
          reject(error)
        }
      })
    })
  }
}

// 创建请求实例
const request = new Request(BASE_URL)

export default request
export type { ApiResponse, RequestOptions }
