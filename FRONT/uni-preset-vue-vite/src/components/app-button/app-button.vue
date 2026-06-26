<template>
  <button
    class="ab"
    :class="[`ab--${type}`, `ab--${size}`, { 'ab--block': block, 'is-disabled': disabled || loading }]"
    :disabled="disabled || loading"
    hover-class="ab--press"
    :hover-stay-time="60"
    @tap="onTap"
  >
    <view v-if="loading" class="ab__spinner" />
    <app-icon v-else-if="icon" :name="icon" :size="iconSize" class="ab__icon" />
    <text v-if="$slots.default" class="ab__label"><slot /></text>
    <app-icon v-if="iconRight && !loading" :name="iconRight" :size="iconSize" class="ab__icon" />
  </button>
</template>

<script setup lang="ts">
import { computed } from 'vue'

const props = defineProps({
  type: { type: String, default: 'primary' }, // primary | secondary | soft | ghost | outline | danger
  size: { type: String, default: 'md' }, // sm | md | lg
  block: { type: Boolean, default: false },
  disabled: { type: Boolean, default: false },
  loading: { type: Boolean, default: false },
  icon: { type: String, default: '' },
  iconRight: { type: String, default: '' },
})

const emit = defineEmits(['click'])
const iconSize = computed(() => (props.size === 'sm' ? 32 : props.size === 'lg' ? 44 : 38))

function onTap(e: any) {
  if (props.disabled || props.loading) return
  emit('click', e)
}
</script>

<style scoped lang="scss">
.ab {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: $space-1;
  border-radius: $radius-pill;
  font-weight: $fw-semibold;
  border: 2rpx solid transparent;
  transition: transform var(--dur-fast) var(--ease), box-shadow var(--dur) var(--ease),
    background-color var(--dur) var(--ease), opacity var(--dur) var(--ease);
  white-space: nowrap;
}
.ab--press {
  transform: scale(0.97);
}
.ab__label {
  line-height: 1;
}

/* 尺寸 */
.ab--sm {
  height: $control-sm;
  padding: 0 $space-3;
  font-size: $fs-sm;
}
.ab--md {
  height: $control-md;
  padding: 0 $space-4;
  font-size: $fs-base;
}
.ab--lg {
  height: $control-lg;
  padding: 0 $space-5;
  font-size: $fs-md;
}
.ab--block {
  display: flex;
  width: 100%;
}

/* 主要 */
.ab--primary {
  background: var(--c-primary);
  color: var(--c-on-primary);
  box-shadow: var(--shadow-primary);
}
/* 次要（实底浅色）*/
.ab--secondary {
  background: var(--c-surface);
  color: var(--c-primary);
  border-color: var(--c-hairline);
  box-shadow: var(--shadow-xs);
}
/* 柔和（主色淡底）*/
.ab--soft {
  background: var(--c-primary-soft);
  color: var(--c-primary-ink);
}
/* 幽灵 */
.ab--ghost {
  background: transparent;
  color: var(--c-ink-2);
}
/* 描边 */
.ab--outline {
  background: transparent;
  color: var(--c-primary);
  border-color: var(--c-primary);
}
/* 危险 */
.ab--danger {
  background: var(--c-high-soft);
  color: var(--c-high);
}

.is-disabled {
  opacity: 0.5;
}

.ab__spinner {
  width: 32rpx;
  height: 32rpx;
  border-radius: 50%;
  border: 4rpx solid currentColor;
  border-top-color: transparent;
  opacity: 0.9;
  animation: ab-spin 0.7s linear infinite;
}
@keyframes ab-spin {
  to {
    transform: rotate(360deg);
  }
}
</style>
