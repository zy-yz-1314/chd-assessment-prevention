<template>
  <view class="field">
    <text v-if="label" class="field__label">
      {{ label }}<text v-if="required" class="field__req">*</text>
    </text>
    <view class="field__control" :class="{ 'is-error': !!error, 'is-focus': focused }">
      <app-icon v-if="icon" :name="icon" :size="38" color="var(--c-ink-3)" class="field__icon" />
      <view class="field__slot"><slot /></view>
      <slot name="suffix" />
    </view>
    <text v-if="error" class="field__msg field__msg--error">{{ error }}</text>
    <text v-else-if="hint" class="field__msg">{{ hint }}</text>
  </view>
</template>

<script setup lang="ts">
defineProps({
  label: { type: String, default: '' },
  error: { type: String, default: '' },
  hint: { type: String, default: '' },
  icon: { type: String, default: '' },
  required: { type: Boolean, default: false },
  focused: { type: Boolean, default: false },
})
</script>

<style scoped lang="scss">
.field {
  display: flex;
  flex-direction: column;
  gap: $space-1;
}
.field__label {
  font-size: $fs-sm;
  font-weight: $fw-medium;
  color: var(--c-ink-2);
  padding-left: 4rpx;
}
.field__req {
  color: var(--c-high);
  margin-left: 4rpx;
}
.field__control {
  display: flex;
  align-items: center;
  gap: $space-2;
  min-height: $control-md;
  padding: 0 $space-3;
  background: var(--c-surface);
  border: 2rpx solid var(--c-hairline);
  border-radius: $radius-md;
  transition: border-color var(--dur) var(--ease), box-shadow var(--dur) var(--ease);
}
.field__control.is-focus {
  border-color: var(--c-primary);
  box-shadow: 0 0 0 6rpx var(--c-primary-soft);
}
.field__control.is-error {
  border-color: var(--c-high);
}
.field__icon {
  flex-shrink: 0;
}
.field__slot {
  flex: 1;
  min-width: 0;
}
/* 让插槽内的原生输入继承统一样式 */
.field__slot ::v-deep input,
.field__slot ::v-deep textarea {
  width: 100%;
  font-size: $fs-base;
  color: var(--c-ink);
  background: transparent;
}
.field__msg {
  min-height: 28rpx;
  font-size: $fs-xs;
  color: var(--c-ink-3);
  padding-left: 4rpx;
}
.field__msg--error {
  color: var(--c-high);
}
</style>
