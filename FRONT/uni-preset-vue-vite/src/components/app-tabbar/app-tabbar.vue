<template>
  <view class="tabbar">
    <view class="tabbar__inner">
      <view
        v-for="item in list"
        :key="item.pagePath"
        class="tab"
        :class="{ active: current === item.pagePath }"
        @tap="switchTo(item.pagePath)"
      >
        <app-icon
          :name="item.icon"
          :size="46"
          :color="current === item.pagePath ? 'var(--c-primary)' : 'var(--c-ink-3)'"
          :stroke-width="current === item.pagePath ? 2.4 : 2"
        />
        <text class="tab__label">{{ item.text }}</text>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'

const list = [
  { pagePath: '/pages/home/index', text: '主页', icon: 'home' },
  { pagePath: '/pages/assistant/index', text: '健康助手', icon: 'heart-pulse' },
  { pagePath: '/pages/profile/index', text: '我的', icon: 'user' },
]

const current = ref('/pages/home/index')

function updateCurrent() {
  const pages = getCurrentPages()
  if (pages.length > 0) {
    const page: any = pages[pages.length - 1]
    const route = page.route || page.$page?.fullPath || ''
    let fullPath = '/' + String(route).replace(/^\//, '')
    if (!fullPath.startsWith('/pages/')) fullPath = '/pages' + fullPath
    current.value = fullPath
  }
}

function switchTo(url: string) {
  if (url === current.value) return
  uni.switchTab({ url, success: updateCurrent })
}

onMounted(updateCurrent)
onShow(updateCurrent)
</script>

<style scoped lang="scss">
.tabbar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 999;
  background: var(--c-surface);
  border-top: 2rpx solid var(--c-hairline);
  padding-bottom: env(safe-area-inset-bottom);
  box-shadow: 0 -6rpx 24rpx rgba(16, 30, 54, 0.05);
}
.tabbar__inner {
  display: flex;
  height: 104rpx;
}
.tab {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 6rpx;
  position: relative;
  transition: transform var(--dur-fast) var(--ease);
}
.tab:active {
  transform: scale(0.92);
}
.tab__label {
  font-size: $fs-caption;
  color: var(--c-ink-3);
  line-height: 1;
}
.tab.active .tab__label {
  color: var(--c-primary);
  font-weight: $fw-semibold;
}
.tab.active::before {
  content: '';
  position: absolute;
  top: 0;
  width: 48rpx;
  height: 6rpx;
  border-radius: 0 0 6rpx 6rpx;
  background: var(--c-primary);
}
</style>
