<template>
  <view class="page">
    <view class="content" v-if="knowledgeItem">
      <!-- 头部 -->
      <view class="head">
        <view class="head__icon"><app-icon :name="iconFor(knowledgeItem.title)" :size="52" color="#fff" /></view>
        <view class="head__meta">
          <text class="head__title">{{ knowledgeItem.title }}</text>
          <view class="head__tags">
            <app-tag v-if="knowledgeItem.category" tone="primary" variant="soft" size="sm">{{ knowledgeItem.category }}</app-tag>
            <view v-if="knowledgeItem.readTime" class="metachip"><app-icon name="clock" :size="24" color="var(--c-ink-3)" /><text>{{ knowledgeItem.readTime }}</text></view>
            <view v-if="knowledgeItem.difficulty" class="metachip"><app-icon name="bar-chart" :size="24" color="var(--c-ink-3)" /><text>{{ knowledgeItem.difficulty }}</text></view>
          </view>
        </view>
      </view>

      <app-card v-if="knowledgeItem.description" padding="lg" class="block">
        <text class="lead">{{ knowledgeItem.description }}</text>
      </app-card>

      <view v-if="knowledgeItem.content" class="section">
        <section-header title="详细内容" icon="book" />
        <app-card padding="lg">
          <text class="body">{{ knowledgeItem.content }}</text>
        </app-card>
      </view>

      <view v-if="knowledgeItem.tags && knowledgeItem.tags.length" class="section">
        <section-header title="相关标签" icon="list" />
        <view class="tags">
          <view class="tagchip" v-for="(tag, index) in knowledgeItem.tags" :key="index">{{ tag }}</view>
        </view>
      </view>

      <view class="actions">
        <app-button type="secondary" size="md" block icon="share" @click="shareKnowledge">分享</app-button>
        <app-button type="primary" size="md" block icon="heart-pulse" @click="addToFavorites">收藏</app-button>
      </view>
    </view>

    <view class="state" v-else>
      <view class="spinner" />
      <text class="state__text">加载中…</text>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { logger } from '@/utils/logger'

const knowledgeItem = ref<any>(null)

function iconFor(title = '') {
  if (title.includes('心') || title.includes('血管')) return 'heart-pulse'
  if (title.includes('脑')) return 'brain'
  if (title.includes('骨')) return 'bone'
  if (title.includes('眼') || title.includes('视')) return 'eye'
  if (title.includes('血压')) return 'activity'
  if (title.includes('饮食') || title.includes('营养')) return 'utensils'
  return 'book'
}

onMounted(() => {
  const pages = getCurrentPages()
  const currentPage: any = pages[pages.length - 1]
  const options = currentPage.options
  if (options.knowledgeData) {
    try {
      knowledgeItem.value = JSON.parse(decodeURIComponent(options.knowledgeData))
    } catch (error) {
      logger.error('解析知识数据失败:', error)
      uni.showToast({ title: '数据解析失败', icon: 'none' })
    }
  } else {
    knowledgeItem.value = {
      title: '心血管健康基础知识',
      category: '心血管',
      description: '了解心脏和血管的基本结构和功能',
      content: '心血管系统由心脏和血管组成，负责血液循环和氧气输送。保持心血管健康对于整体健康至关重要。',
      readTime: '5分钟',
      difficulty: '初级',
      tags: ['心脏', '血管', '健康', '预防'],
    }
  }
})

function shareKnowledge() {
  uni.showToast({ title: '分享功能开发中', icon: 'none' })
}
function addToFavorites() {
  uni.showToast({ title: '已添加到收藏', icon: 'success' })
}
</script>

<style scoped lang="scss">
.page {
  min-height: 100vh;
  background: var(--c-bg);
}
.content {
  padding: $space-4;
}

.head {
  display: flex;
  align-items: center;
  gap: $space-3;
  padding: $space-5;
  border-radius: $radius-xl;
  background: linear-gradient(140deg, #16b3a4, var(--c-primary));
  box-shadow: var(--shadow-primary);
  margin-bottom: $space-4;
}
.head__icon {
  width: 104rpx;
  height: 104rpx;
  border-radius: $radius-lg;
  background: rgba(255, 255, 255, 0.18);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.head__meta {
  flex: 1;
  min-width: 0;
}
.head__title {
  display: block;
  font-size: $fs-xl;
  font-weight: $fw-bold;
  color: #fff;
  line-height: 1.3;
  margin-bottom: $space-2;
}
.head__tags {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: $space-1;
}
.metachip {
  display: inline-flex;
  align-items: center;
  gap: 4rpx;
  height: 44rpx;
  padding: 0 14rpx;
  border-radius: $radius-pill;
  background: rgba(255, 255, 255, 0.9);
  color: var(--c-ink-2);
  font-size: $fs-caption;
}

.block {
  margin-bottom: $space-4;
}
.lead {
  font-size: $fs-base;
  color: var(--c-ink);
  line-height: 1.7;
}
.section {
  margin-bottom: $space-4;
}
.body {
  font-size: $fs-base;
  color: var(--c-ink-2);
  line-height: 1.9;
  white-space: pre-line;
}
.tags {
  display: flex;
  flex-wrap: wrap;
  gap: $space-2;
}
.tagchip {
  padding: 10rpx 22rpx;
  border-radius: $radius-pill;
  background: var(--c-surface);
  border: 2rpx solid var(--c-hairline);
  color: var(--c-ink-2);
  font-size: $fs-xs;
}
.actions {
  display: flex;
  gap: $space-2;
  margin-top: $space-5;
}

.state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 60vh;
}
.state__text {
  font-size: $fs-sm;
  color: var(--c-ink-2);
  margin-top: $space-2;
}
.spinner {
  width: 56rpx;
  height: 56rpx;
  border-radius: 50%;
  border: 5rpx solid var(--c-hairline);
  border-top-color: var(--c-primary);
  animation: spin 0.8s linear infinite;
}
@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}
</style>
