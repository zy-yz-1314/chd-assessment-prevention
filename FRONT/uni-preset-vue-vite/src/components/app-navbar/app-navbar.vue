<template>
  <view class="navbar" :class="{ 'navbar--transparent': transparent }" :style="{ paddingTop: statusBarHeight + 'px' }">
    <view class="navbar__bar">
      <view class="navbar__side navbar__side--left">
        <view v-if="back" class="navbar__btn" hover-class="navbar__btn--press" @tap="goBack">
          <app-icon name="chevron-left" :size="44" :color="iconColor" />
        </view>
      </view>
      <text class="navbar__title u-ellipsis" :style="{ color: titleColor }">{{ title }}</text>
      <view class="navbar__side navbar__side--right">
        <slot name="right" />
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'

const props = defineProps({
  title: { type: String, default: '' },
  back: { type: Boolean, default: true },
  transparent: { type: Boolean, default: false },
  // 透明态用于深色 banner 上的浅色文字
  light: { type: Boolean, default: false },
})

const statusBarHeight = ref(0)
try {
  const info = uni.getSystemInfoSync()
  statusBarHeight.value = info.statusBarHeight || 0
} catch (e) {
  statusBarHeight.value = 0
}

const iconColor = computed(() => (props.light ? '#fff' : 'var(--c-ink)'))
const titleColor = computed(() => (props.light ? '#fff' : 'var(--c-ink)'))

function goBack() {
  const pages = getCurrentPages()
  if (pages.length > 1) {
    uni.navigateBack({ delta: 1 })
  } else {
    uni.switchTab({ url: '/pages/home/index' })
  }
}
</script>

<style scoped lang="scss">
.navbar {
  position: sticky;
  top: 0;
  z-index: 50;
  background: var(--c-surface);
  border-bottom: 2rpx solid var(--c-hairline);
}
.navbar--transparent {
  background: transparent;
  border-bottom-color: transparent;
}
.navbar__bar {
  position: relative;
  height: 88rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 $space-2;
}
.navbar__title {
  font-size: $fs-lg;
  font-weight: $fw-semibold;
  max-width: 60%;
  text-align: center;
}
.navbar__side {
  position: absolute;
  top: 0;
  height: 100%;
  display: flex;
  align-items: center;
}
.navbar__side--left {
  left: $space-2;
}
.navbar__side--right {
  right: $space-2;
}
.navbar__btn {
  width: 64rpx;
  height: 64rpx;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}
.navbar__btn--press {
  background: var(--c-surface-2);
}
</style>
