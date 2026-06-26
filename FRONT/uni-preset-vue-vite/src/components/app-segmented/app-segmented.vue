<template>
  <view class="seg" :class="{ 'seg--block': block }">
    <view
      v-for="opt in normalized"
      :key="opt.value"
      class="seg__item"
      :class="{ 'is-active': opt.value === modelValue }"
      hover-class="seg__item--press"
      @tap="select(opt.value)"
    >
      <app-icon v-if="opt.icon" :name="opt.icon" :size="34" class="seg__icon" />
      <text class="seg__label">{{ opt.label }}</text>
    </view>
  </view>
</template>

<script setup lang="ts">
import { computed } from 'vue'

const props = defineProps({
  modelValue: { type: [String, Number], default: '' },
  options: { type: Array, default: () => [] },
  block: { type: Boolean, default: true },
})
const emit = defineEmits(['update:modelValue', 'change'])

const normalized = computed(() =>
  (props.options as any[]).map((o) =>
    typeof o === 'object' ? { label: o.label, value: o.value, icon: o.icon } : { label: o, value: o }
  )
)

function select(value: any) {
  if (value === props.modelValue) return
  emit('update:modelValue', value)
  emit('change', value)
}
</script>

<style scoped lang="scss">
.seg {
  display: inline-flex;
  padding: 6rpx;
  gap: 6rpx;
  background: var(--c-surface-2);
  border: 2rpx solid var(--c-hairline);
  border-radius: $radius-pill;
}
.seg--block {
  display: flex;
}
.seg__item {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: $space-1;
  height: 68rpx;
  padding: 0 $space-3;
  border-radius: $radius-pill;
  color: var(--c-ink-2);
  font-size: $fs-base;
  font-weight: $fw-medium;
  transition: color var(--dur) var(--ease), background-color var(--dur) var(--ease),
    box-shadow var(--dur) var(--ease);
}
.seg__item.is-active {
  background: var(--c-surface);
  color: var(--c-primary);
  font-weight: $fw-semibold;
  box-shadow: var(--shadow-sm);
}
.seg__item--press {
  opacity: 0.7;
}
</style>
