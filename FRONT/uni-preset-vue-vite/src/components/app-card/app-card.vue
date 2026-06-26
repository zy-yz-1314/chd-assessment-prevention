<template>
  <view
    class="card"
    :class="[`card--pad-${padding}`, `card--${tone}`, { 'card--flat': !elevated, 'card--tap': clickable }]"
    :hover-class="clickable ? 'card--press' : ''"
    @tap="onTap"
  >
    <slot />
  </view>
</template>

<script setup lang="ts">
const props = defineProps({
  padding: { type: String, default: 'md' }, // none | sm | md | lg
  tone: { type: String, default: 'surface' }, // surface | soft
  elevated: { type: Boolean, default: true },
  clickable: { type: Boolean, default: false },
})
const emit = defineEmits(['click'])
function onTap(e: any) {
  if (props.clickable) emit('click', e)
}
</script>

<style scoped lang="scss">
.card {
  border-radius: $radius-lg;
  background: var(--c-surface);
  border: 2rpx solid var(--c-hairline);
  box-shadow: var(--shadow-md);
  transition: transform var(--dur-fast) var(--ease), box-shadow var(--dur) var(--ease);
}
.card--soft {
  background: var(--c-surface-2);
  box-shadow: none;
}
.card--flat {
  box-shadow: none;
}
.card--pad-none {
  padding: 0;
}
.card--pad-sm {
  padding: $space-3;
}
.card--pad-md {
  padding: $space-4;
}
.card--pad-lg {
  padding: $space-5;
}
.card--press {
  transform: scale(0.985);
  box-shadow: var(--shadow-sm);
}
</style>
