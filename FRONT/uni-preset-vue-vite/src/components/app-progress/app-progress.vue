<template>
  <view class="progress" :style="{ height: barHeight }">
    <view class="progress__fill" :style="fillStyle" />
  </view>
</template>

<script setup lang="ts">
import { computed } from 'vue'

const props = defineProps({
  value: { type: Number, default: 0 }, // 0 - 100
  color: { type: String, default: 'var(--c-primary)' },
  height: { type: [Number, String], default: 14 }, // rpx
})

const barHeight = computed(() => (typeof props.height === 'number' ? `${props.height}rpx` : props.height))
const clamped = computed(() => Math.max(0, Math.min(100, props.value || 0)))
const fillStyle = computed(() => ({
  width: `${clamped.value}%`,
  background: props.color,
}))
</script>

<style scoped lang="scss">
.progress {
  width: 100%;
  background: var(--c-surface-3);
  border-radius: $radius-pill;
  overflow: hidden;
}
.progress__fill {
  height: 100%;
  border-radius: $radius-pill;
  transition: width var(--dur-slow) var(--ease), background var(--dur) var(--ease);
}
</style>
