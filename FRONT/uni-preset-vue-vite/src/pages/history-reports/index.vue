<template>
  <view class="page">
    <app-navbar title="历史风险报告">
      <template #right>
        <view class="nav-action" hover-class="nav-action--press" @tap="goToDataAnalysis">
          <app-icon name="chart-line" :size="40" color="var(--c-primary)" />
        </view>
      </template>
    </app-navbar>

    <!-- 加载 -->
    <view v-if="loading" class="state">
      <view class="spinner" />
      <text class="state__text">加载中…</text>
    </view>

    <!-- 空状态 -->
    <view v-else-if="reportList.length === 0" class="state">
      <view class="state__icon"><app-icon name="file-text" :size="72" color="var(--c-ink-3)" /></view>
      <text class="state__title">暂无历史报告</text>
      <text class="state__desc">完成一次风险评估后，报告将显示在这里</text>
    </view>

    <!-- 列表 -->
    <view v-else class="list">
      <app-card
        v-for="(report, index) in reportList"
        :key="report.questionnaireId || index"
        padding="md"
        clickable
        class="report"
        @click="viewReportDetail(report.questionnaireId)"
      >
        <view class="report__head">
          <view class="report__score">
            <text class="report__num u-num" :style="{ color: toneColor(report.riskScore) }">{{ report.riskScore }}</text>
            <text class="report__unit">分</text>
          </view>
          <view class="report__info">
            <app-tag :tone="tone(report.riskScore)" variant="soft" size="sm">{{ report.riskLevel }}</app-tag>
            <text class="report__date u-num">{{ formatDate(report.createdAt) }}</text>
          </view>
          <app-icon name="chevron-right" :size="32" color="var(--c-ink-3)" />
        </view>

        <view v-if="report.mainRiskFactors && report.mainRiskFactors.length" class="report__factors">
          <view v-for="(factor, idx) in report.mainRiskFactors.slice(0, 3)" :key="idx" class="factor-chip">
            {{ factor.name }}
          </view>
          <text v-if="report.mainRiskFactors.length > 3" class="factor-more">+{{ report.mainRiskFactors.length - 3 }}</text>
        </view>

        <text v-if="report.overallRisk && report.overallRisk.description" class="report__desc u-clamp-2">
          {{ report.overallRisk.description }}
        </text>
      </app-card>

      <view v-if="hasMore" class="load-more" hover-class="load-more--press" @tap="loadMore">
        <text>加载更多</text>
      </view>
      <text v-else class="load-end">已加载全部</text>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { analysisApi } from '@/api'
import { checkLoginStatus, getCurrentUserId } from '@/utils/auth'
import { logger } from '@/utils/logger'

const reportList = ref<any[]>([])
const loading = ref(true)
const currentPage = ref(1)
const pageSize = ref(10)
const hasMore = ref(true)
const total = ref(0)

function tone(score: number) {
  if (score < 30) return 'low'
  if (score < 60) return 'medium'
  if (score < 80) return 'high'
  return 'critical'
}
function toneColor(score: number) {
  return `var(--c-${tone(score) === 'critical' ? 'crit' : tone(score) === 'medium' ? 'med' : tone(score)})`
}

function fallbackFromLocal() {
  const lastResult = uni.getStorageSync('lastQuestionnaireResult')
  if (lastResult && lastResult.questionnaireId) {
    reportList.value = [
      {
        questionnaireId: lastResult.questionnaireId,
        riskScore: lastResult.riskScore || 0,
        riskLevel: lastResult.riskLevel || '中等风险',
        createdAt: new Date().toISOString(),
        hasFullReport: true,
      },
    ]
  }
}

async function loadReports(page = 1, append = false) {
  try {
    if (page === 1) loading.value = true
    const userId = getCurrentUserId()
    if (!userId) {
      uni.showToast({ title: '请先登录', icon: 'none' })
      setTimeout(() => uni.navigateTo({ url: '/pages/login/index' }), 1500)
      return
    }
    const response = await analysisApi.getHistoryReports({ page, limit: pageSize.value, sort: 'desc' })
    if (response.code === 200) {
      const data = response.data
      reportList.value = append ? [...reportList.value, ...(data.list || [])] : data.list || []
      total.value = data.total || 0
      hasMore.value = reportList.value.length < total.value
      currentPage.value = page
      if (reportList.value.length === 0) fallbackFromLocal()
    } else {
      throw new Error(response.message || '获取历史报告失败')
    }
  } catch (error: any) {
    logger.error('加载历史报告失败:', error)
    fallbackFromLocal()
    if (reportList.value.length === 0) {
      uni.showToast({ title: error?.message || '加载失败', icon: 'none' })
    }
  } finally {
    loading.value = false
  }
}

function loadMore() {
  if (!hasMore.value || loading.value) return
  loadReports(currentPage.value + 1, true)
}
function goToDataAnalysis() {
  uni.navigateTo({ url: '/pages/data-analysis/index' })
}
function viewReportDetail(questionnaireId: string) {
  uni.setStorageSync('lastQuestionnaireResult', { questionnaireId })
  uni.navigateTo({ url: `/pages/result/index?questionnaireId=${questionnaireId}` })
}
function formatDate(dateStr: string) {
  if (!dateStr) return ''
  try {
    const d = new Date(dateStr)
    const p = (n: number) => String(n).padStart(2, '0')
    return `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())} ${p(d.getHours())}:${p(d.getMinutes())}`
  } catch (e) {
    return dateStr
  }
}

onMounted(() => {
  if (!checkLoginStatus()) {
    uni.showToast({ title: '请先登录', icon: 'none' })
    setTimeout(() => uni.navigateTo({ url: '/pages/login/index' }), 1500)
    return
  }
  loadReports(1)
})
</script>

<style scoped lang="scss">
.page {
  min-height: 100vh;
  background: var(--c-bg);
}
.nav-action {
  width: 64rpx;
  height: 64rpx;
  border-radius: 50%;
  background: var(--c-primary-soft);
  display: flex;
  align-items: center;
  justify-content: center;
}
.nav-action--press {
  opacity: 0.7;
}

.state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 60vh;
  padding: $space-6;
}
.state__icon {
  width: 140rpx;
  height: 140rpx;
  border-radius: 50%;
  background: var(--c-surface-2);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: $space-4;
}
.state__title {
  font-size: $fs-lg;
  font-weight: $fw-bold;
  color: var(--c-ink);
}
.state__text {
  font-size: $fs-sm;
  color: var(--c-ink-2);
  margin-top: $space-2;
}
.state__desc {
  font-size: $fs-sm;
  color: var(--c-ink-3);
  margin-top: $space-1;
  text-align: center;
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

.list {
  padding: $space-4;
  display: flex;
  flex-direction: column;
  gap: $space-3;
}
.report__head {
  display: flex;
  align-items: center;
  gap: $space-3;
}
.report__score {
  display: flex;
  align-items: baseline;
  gap: 4rpx;
}
.report__num {
  font-size: 64rpx;
  font-weight: $fw-bold;
  line-height: 1;
}
.report__unit {
  font-size: $fs-sm;
  color: var(--c-ink-3);
}
.report__info {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 8rpx;
}
.report__date {
  font-size: $fs-xs;
  color: var(--c-ink-3);
}
.report__factors {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 10rpx;
  margin-top: $space-2;
}
.factor-chip {
  padding: 6rpx 16rpx;
  background: var(--c-surface-2);
  border-radius: $radius-pill;
  font-size: $fs-xs;
  color: var(--c-ink-2);
}
.factor-more {
  font-size: $fs-xs;
  color: var(--c-ink-3);
}
.report__desc {
  display: block;
  font-size: $fs-sm;
  color: var(--c-ink-2);
  line-height: 1.6;
  margin-top: $space-2;
}
.load-more {
  text-align: center;
  padding: $space-3;
  color: var(--c-primary);
  font-size: $fs-sm;
  font-weight: $fw-medium;
}
.load-more--press {
  opacity: 0.6;
}
.load-end {
  text-align: center;
  padding: $space-3;
  color: var(--c-ink-3);
  font-size: $fs-xs;
}
</style>
