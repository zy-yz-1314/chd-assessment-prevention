<template>
  <view class="tag" :class="[`tag--${tone}`, `tag--${variant}`, `tag--${size}`]">
    <app-icon v-if="icon" :name="icon" :size="size === 'sm' ? 26 : 30" class="tag__icon" />
    <text class="tag__label"><slot /></text>
  </view>
</template>

<script setup lang="ts">
defineProps({
  tone: { type: String, default: 'neutral' }, // low | medium | high | critical | primary | accent | neutral
  variant: { type: String, default: 'soft' }, // soft | solid | outline
  size: { type: String, default: 'md' }, // sm | md
  icon: { type: String, default: '' },
})
</script>

<style scoped lang="scss">
.tag {
  display: inline-flex;
  align-items: center;
  gap: 8rpx;
  border-radius: $radius-pill;
  font-weight: $fw-semibold;
  line-height: 1;
  border: 2rpx solid transparent;
}
.tag--md {
  height: 48rpx;
  padding: 0 $space-2;
  font-size: $fs-xs;
}
.tag--sm {
  height: 40rpx;
  padding: 0 14rpx;
  font-size: $fs-caption;
}

@mixin tone($c, $soft) {
  &.tag--soft {
    background: var($soft);
    color: var($c);
  }
  &.tag--solid {
    background: var($c);
    color: #fff;
  }
  &.tag--outline {
    color: var($c);
    border-color: var($c);
  }
}
.tag--low {
  @include tone(--c-low, --c-low-soft);
}
.tag--medium {
  @include tone(--c-med, --c-med-soft);
}
.tag--high {
  @include tone(--c-high, --c-high-soft);
}
.tag--critical {
  @include tone(--c-crit, --c-crit-soft);
}
.tag--primary {
  @include tone(--c-primary, --c-primary-soft);
}
.tag--accent {
  @include tone(--c-accent, --c-accent-soft);
}
.tag--neutral {
  &.tag--soft {
    background: var(--c-surface-2);
    color: var(--c-ink-2);
  }
  &.tag--solid {
    background: var(--c-ink-2);
    color: #fff;
  }
  &.tag--outline {
    color: var(--c-ink-2);
    border-color: var(--c-hairline-strong);
  }
}
</style>
