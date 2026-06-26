<template>
  <view class="sh">
    <view class="sh__lead">
      <view v-if="icon" class="sh__icon-wrap">
        <app-icon :name="icon" :size="34" color="var(--c-primary)" />
      </view>
      <view class="sh__text">
        <text class="sh__title">{{ title }}</text>
        <text v-if="subtitle" class="sh__subtitle">{{ subtitle }}</text>
      </view>
    </view>
    <view v-if="more || $slots.action" class="sh__action" hover-class="sh__action--press" @tap="onMore">
      <slot name="action">
        <text class="sh__more">{{ more }}</text>
        <app-icon name="chevron-right" :size="28" color="var(--c-ink-3)" />
      </slot>
    </view>
  </view>
</template>

<script setup lang="ts">
defineProps({
  title: { type: String, default: '' },
  subtitle: { type: String, default: '' },
  icon: { type: String, default: '' },
  more: { type: String, default: '' },
})
const emit = defineEmits(['more'])
function onMore() {
  emit('more')
}
</script>

<style scoped lang="scss">
.sh {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin: 0 4rpx $space-2;
}
.sh__lead {
  display: flex;
  align-items: center;
  gap: $space-2;
  min-width: 0;
}
.sh__icon-wrap {
  width: 52rpx;
  height: 52rpx;
  border-radius: $radius-sm;
  background: var(--c-primary-soft);
  display: flex;
  align-items: center;
  justify-content: center;
}
.sh__title {
  display: block;
  font-size: $fs-lg;
  font-weight: $fw-bold;
  color: var(--c-ink);
  letter-spacing: 0.2rpx;
}
.sh__subtitle {
  display: block;
  font-size: $fs-xs;
  color: var(--c-ink-3);
  margin-top: 2rpx;
}
.sh__action {
  display: flex;
  align-items: center;
  gap: 2rpx;
  flex-shrink: 0;
  padding: 8rpx;
}
.sh__action--press {
  opacity: 0.6;
}
.sh__more {
  font-size: $fs-sm;
  color: var(--c-ink-3);
}
</style>
