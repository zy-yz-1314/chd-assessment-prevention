<template>
  <view class="gauge" :style="{ width: dim, height: dim }">
    <view class="gauge__ring" :style="ringStyle">
      <view class="gauge__hole">
        <text class="gauge__score u-num" :style="{ color: color }">{{ shownScore }}</text>
        <text class="gauge__unit">{{ unit }}</text>
        <text v-if="level" class="gauge__level" :style="{ color: color }">{{ level }}</text>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { computed } from 'vue'

const props = defineProps({
  score: { type: Number, default: 0 },
  size: { type: [Number, String], default: 240 }, // rpx
  level: { type: String, default: '' },
  unit: { type: String, default: '分' },
  thickness: { type: Number, default: 16 }, // 百分比 inset
})

const dim = computed(() => (typeof props.size === 'number' ? `${props.size}rpx` : props.size))
const clamped = computed(() => Math.max(0, Math.min(100, props.score || 0)))
const shownScore = computed(() => Math.round(clamped.value))

const color = computed(() => {
  const s = clamped.value
  if (s < 30) return 'var(--c-low)'
  if (s < 60) return 'var(--c-med)'
  if (s < 80) return 'var(--c-high)'
  return 'var(--c-crit)'
})

const ringStyle = computed(() => {
  const deg = (clamped.value / 100) * 360
  return {
    background: `conic-gradient(${color.value} ${deg}deg, var(--c-surface-3) ${deg}deg)`,
  }
})
</script>

<style scoped lang="scss">
.gauge {
  position: relative;
  border-radius: 50%;
}
.gauge__ring {
  width: 100%;
  height: 100%;
  border-radius: 50%;
  position: relative;
  transition: background var(--dur-slow) var(--ease);
  box-shadow: var(--shadow-sm);
}
.gauge__hole {
  position: absolute;
  inset: 16%;
  border-radius: 50%;
  background: var(--c-surface);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}
.gauge__score {
  font-size: 76rpx;
  font-weight: $fw-bold;
  line-height: 1;
}
.gauge__unit {
  font-size: $fs-xs;
  color: var(--c-ink-3);
  margin-top: 6rpx;
}
.gauge__level {
  font-size: $fs-sm;
  font-weight: $fw-semibold;
  margin-top: 8rpx;
}
</style>
