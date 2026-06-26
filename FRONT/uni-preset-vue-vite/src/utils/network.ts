// 网络状态检查工具
import { logger } from './logger'

export interface NetworkInfo {
  networkType: string
  isConnected: boolean
  isWifi: boolean
  isCellular: boolean
  isEthernet: boolean
  isNone: boolean
}

// 获取网络状态
export function getNetworkInfo(): Promise<NetworkInfo> {
  return new Promise((resolve) => {
    uni.getNetworkType({
      success: (res) => {
        const networkType = res.networkType
        resolve({
          networkType,
          isConnected: networkType !== 'none',
          isWifi: networkType === 'wifi',
          isCellular: networkType === '2g' || networkType === '3g' || networkType === '4g' || networkType === '5g',
          isEthernet: networkType === 'ethernet',
          isNone: networkType === 'none'
        })
      },
      fail: () => {
        resolve({
          networkType: 'unknown',
          isConnected: false,
          isWifi: false,
          isCellular: false,
          isEthernet: false,
          isNone: true
        })
      }
    })
  })
}

// 检查网络连接
export async function checkNetworkConnection(): Promise<boolean> {
  const networkInfo = await getNetworkInfo()
  return networkInfo.isConnected
}

// 监听网络状态变化
export function onNetworkStatusChange(callback: (isConnected: boolean) => void) {
  uni.onNetworkStatusChange((res) => {
    logger.log('网络状态变化:', res)
    callback(res.isConnected)
  })
}

// 测试API连接
export async function testApiConnection(apiUrl: string): Promise<{
  success: boolean
  message: string
  responseTime?: number
}> {
  const startTime = Date.now()
  
  try {
    const response = await new Promise<any>((resolve, reject) => {
      uni.request({
        url: apiUrl,
        method: 'GET',
        timeout: 5000,
        success: resolve,
        fail: reject
      })
    })
    
    const responseTime = Date.now() - startTime
    
    if (response.statusCode === 200) {
      return {
        success: true,
        message: 'API连接正常',
        responseTime
      }
    } else {
      return {
        success: false,
        message: `API返回错误: ${response.statusCode}`
      }
    }
  } catch (error) {
    const responseTime = Date.now() - startTime
    return {
      success: false,
      message: `API连接失败: ${error.errMsg || error.message}`,
      responseTime
    }
  }
}

// 获取网络诊断信息
export async function getNetworkDiagnostics() {
  const networkInfo = await getNetworkInfo()
  // 使用配置文件中的 API 地址进行测试
  const { appConfig } = await import('@/config')
  const apiTest = await testApiConnection(appConfig.apiBaseUrl)
  
  return {
    network: networkInfo,
    api: apiTest,
    timestamp: new Date().toISOString()
  }
}
