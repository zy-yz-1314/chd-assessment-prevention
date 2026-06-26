<template>
  <view class="splash">
    <view class="splash__mark"><app-icon name="heart-pulse" :size="72" color="#fff" /></view>
    <text class="splash__name">心衡</text>
    <text class="splash__tag">冠心病风险评估与预防</text>
    <view class="splash__spinner" />
  </view>
</template>

<script setup lang="ts">
import { onMounted } from 'vue'

onMounted(() => {
  setTimeout(() => uni.reLaunch({ url: '/pages/home/index' }), 300)
})
</script>

<style scoped lang="scss">
.splash {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: $space-2;
  background: linear-gradient(160deg, var(--c-primary), #2f9fd0);
}
.splash__mark {
  width: 140rpx;
  height: 140rpx;
  border-radius: $radius-xl;
  background: rgba(255, 255, 255, 0.18);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: $space-2;
}
.splash__name {
  font-size: $fs-3xl;
  font-weight: $fw-bold;
  color: #fff;
  letter-spacing: 6rpx;
}
.splash__tag {
  font-size: $fs-sm;
  color: rgba(255, 255, 255, 0.85);
}
.splash__spinner {
  margin-top: $space-5;
  width: 48rpx;
  height: 48rpx;
  border-radius: 50%;
  border: 5rpx solid rgba(255, 255, 255, 0.4);
  border-top-color: #fff;
  animation: spin 0.8s linear infinite;
}
@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}
</style>
