// 应用配置文件

// 判断是否为开发环境
// @ts-ignore
const isDev = typeof process !== 'undefined' && process.env?.NODE_ENV === 'development' || import.meta.env?.DEV

// 获取当前平台
function getPlatform(): string {
  // #ifdef MP-WEIXIN
  return 'mp-weixin'
  // #endif
  
  // #ifdef H5
  return 'h5'
  // #endif
  
  // #ifdef APP-PLUS
  return 'app'
  // #endif
  
  return 'unknown'
}

// ============================================
// API 基础地址配置
// ============================================
// 统一使用本地后端地址
// 如果需要通过内网穿透访问（如微信小程序），请设置 USE_TUNNEL = true 并填入内网穿透地址

// 后端地址（注意：包含 /api 前缀）
const BACKEND_URL = 'http://localhost:8080/api'

// 内网穿透配置（如果使用内网穿透，请修改此配置）
// 例如：https://your-ngrok-url.ngrok.io 或 http://your-natapp-url.natapp1.cc
const USE_TUNNEL = false // 是否使用内网穿透
const TUNNEL_URL = 'https://your-tunnel-url.ngrok.io' // 内网穿透地址（请替换为实际地址）

// 确定最终使用的API地址
let API_BASE_URL: string

if (USE_TUNNEL) {
  // 使用内网穿透地址（适用于所有平台，包括微信小程序）
  API_BASE_URL = TUNNEL_URL
  if (isDev) console.log('使用内网穿透地址:', API_BASE_URL)
} else {
  // 使用本地后端地址
  API_BASE_URL = BACKEND_URL
  if (isDev) console.log('使用本地后端:', API_BASE_URL)
}

// 应用配置
export const appConfig = {
  // API 基础地址
  apiBaseUrl: API_BASE_URL,
  
  // 请求超时时间（毫秒）
  requestTimeout: 30000,
  
  // 是否启用调试日志
  enableDebug: isDev,
  
  // 应用版本
  version: '1.0.0',
  
  // 当前平台
  platform: getPlatform()
}

// 导出默认配置
export default appConfig

