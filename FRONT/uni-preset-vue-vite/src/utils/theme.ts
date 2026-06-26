// 主题管理：浅色 / 深色 / 跟随系统
// 仅 H5 通过给 <html> 加 class 实现运行时切换；其它端持久化偏好，浅色为主基调。

export type ThemeMode = 'light' | 'dark' | 'system'

const STORAGE_KEY = 'themeMode'

export function getThemeMode(): ThemeMode {
  const v = uni.getStorageSync(STORAGE_KEY)
  return v === 'dark' || v === 'light' || v === 'system' ? v : 'system'
}

export function applyTheme(mode: ThemeMode) {
  // #ifdef H5
  const root = typeof document !== 'undefined' ? document.documentElement : null
  if (root) {
    root.classList.remove('t-dark', 't-light')
    if (mode === 'dark') root.classList.add('t-dark')
    else if (mode === 'light') root.classList.add('t-light')
    // system: 不加 class，交给 prefers-color-scheme 媒体查询
  }
  // #endif
}

export function setThemeMode(mode: ThemeMode) {
  uni.setStorageSync(STORAGE_KEY, mode)
  applyTheme(mode)
}

export function initTheme() {
  applyTheme(getThemeMode())
}

// 兼容旧的布尔开关（profile 页的"深色模式"开关）
export function isDarkEnabled(): boolean {
  return getThemeMode() === 'dark'
}

export function setDarkEnabled(on: boolean) {
  setThemeMode(on ? 'dark' : 'light')
}
