<template>
  <view class="app-icon" :style="iconStyle" aria-hidden="true" />
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { iconUri } from '@/utils/icons'

const props = defineProps({
  // 图标名（见 utils/icons.ts）
  name: { type: String, required: true },
  // 尺寸：数字按 rpx 处理，字符串原样使用
  size: { type: [Number, String], default: 40 },
  // 颜色：支持 CSS 变量 / currentColor（默认继承文字色）
  color: { type: String, default: 'currentColor' },
  strokeWidth: { type: [Number, String], default: 2 },
})

const sizeValue = computed(() =>
  typeof props.size === 'number' ? `${props.size}rpx` : props.size
)

const iconStyle = computed(() => {
  const uri = iconUri(props.name, props.strokeWidth)
  return {
    width: sizeValue.value,
    height: sizeValue.value,
    backgroundColor: props.color,
    '-webkit-mask-image': `url("${uri}")`,
    'mask-image': `url("${uri}")`,
  }
})
</script>

<style scoped>
.app-icon {
  display: inline-block;
  flex-shrink: 0;
  vertical-align: middle;
  -webkit-mask-repeat: no-repeat;
  mask-repeat: no-repeat;
  -webkit-mask-position: center;
  mask-position: center;
  -webkit-mask-size: contain;
  mask-size: contain;
}
</style>
