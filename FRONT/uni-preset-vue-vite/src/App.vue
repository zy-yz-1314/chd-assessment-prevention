<script setup>
import { onLaunch, onShow } from '@dcloudio/uni-app'
import { checkLoginStatus } from '@/utils/auth'
import { initTheme } from '@/utils/theme'

onLaunch(() => {
  // 应用主题偏好（浅色/深色/跟随系统）
  initTheme()
  // 检查并恢复登录状态
  checkLoginStatus()
})

onShow(() => {
  // 应用显示时同步登录状态（防止在其他地方登录/登出后状态不同步）
  checkLoginStatus()
})
</script>

<style lang="scss">
/* 全局基础样式 + 设计令牌 */
@import "@/styles/global.scss";
</style>
