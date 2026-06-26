// 轻量日志封装：调试开关关闭时静默 log/info/debug/warn，仅保留 error。
// 避免生产环境向控制台输出噪音（替代散落的 console.log）。
import appConfig from '@/config'

const enabled = !!appConfig.enableDebug

export const logger = {
  log: (...args: any[]) => {
    if (enabled) console.log(...args)
  },
  info: (...args: any[]) => {
    if (enabled) console.info(...args)
  },
  debug: (...args: any[]) => {
    if (enabled) console.debug(...args)
  },
  warn: (...args: any[]) => {
    if (enabled) console.warn(...args)
  },
  error: (...args: any[]) => {
    // 错误始终保留，便于排查线上问题
    console.error(...args)
  },
}

export default logger
