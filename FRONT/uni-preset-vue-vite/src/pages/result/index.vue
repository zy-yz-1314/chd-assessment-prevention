<template>
  <view class="page">
    <!-- 空状态 -->
    <view v-if="!hasData" class="empty">
      <view class="empty__icon"><app-icon name="file-text" :size="72" color="var(--c-ink-3)" /></view>
      <text class="empty__title">暂无评估数据</text>
      <text class="empty__desc">完成一次健康问卷后，即可生成你的心血管风险评估报告</text>
      <app-button type="primary" size="lg" icon="activity" @click="goAssess">开始评估</app-button>
    </view>

    <view v-else class="content-wrapper">
      <!-- 评分主卡 -->
      <app-card padding="lg" class="hero">
        <view class="hero__top">
          <view class="hero__title-wrap">
            <text class="hero__title">风险评估报告</text>
            <text class="hero__sub">基于你的健康数据生成</text>
          </view>
          <view
            v-if="riskData.questionnaireId"
            class="hero__refresh"
            hover-class="hero__refresh--press"
            @tap="refreshReport"
          >
            <app-icon name="refresh" :size="36" color="var(--c-primary)" :class="{ spin: refreshing }" />
          </view>
        </view>

        <view class="gauge-wrap">
          <risk-gauge :score="riskData.riskScore" :level="riskData.riskLevel" :size="320" />
        </view>

        <view class="hero__desc">
          <app-tag :tone="toneByScore" variant="soft" :icon="toneIcon">{{ riskData.riskLevel }}</app-tag>
          <text class="hero__desc-text">{{ riskDescription }}</text>
        </view>

        <view class="meta">
          <view class="meta__item">
            <text class="meta__label">评估时间</text>
            <text class="meta__value u-num">{{ formatDate(new Date()) }}</text>
          </view>
          <view class="meta__divider" />
          <view class="meta__item">
            <text class="meta__label">风险指数</text>
            <text class="meta__value u-num">{{ riskData.riskScore }} / 100</text>
          </view>
        </view>

        <app-progress :value="riskData.riskScore" :color="toneColorVar" :height="16" />
      </app-card>

      <!-- 健康建议 -->
      <view class="section" v-if="riskData.recommendations && riskData.recommendations.length">
        <section-header title="健康建议" icon="lightbulb" />
        <view class="rec-list">
          <view
            v-for="(rec, index) in riskData.recommendations"
            :key="index"
            class="rec"
            :class="`rec--${rec.priority}`"
          >
            <view class="rec__head">
              <text class="rec__category">{{ rec.category }}</text>
              <app-tag :tone="priorityTone(rec.priority)" size="sm" variant="soft">{{ getPriorityText(rec.priority) }}</app-tag>
            </view>
            <text class="rec__title">{{ rec.title }}</text>
            <text class="rec__desc">{{ rec.description }}</text>
          </view>
        </view>
      </view>

      <!-- 风险因素分析 -->
      <view class="section">
        <section-header title="风险因素分析" icon="search" />
        <app-card padding="md">
          <view class="factor" v-for="(factor, index) in riskFactors" :key="index">
            <view class="factor__icon" :class="`factor__icon--${factor.impact}`">
              <app-icon :name="factor.icon" :size="38" :color="impactColorVar(factor.impact)" />
            </view>
            <view class="factor__content">
              <text class="factor__name">{{ factor.name }}</text>
              <text class="factor__desc">{{ factor.description }}</text>
            </view>
            <app-tag :tone="factor.impact === 'high' ? 'high' : factor.impact === 'medium' ? 'medium' : 'low'" size="sm">
              {{ factor.impactText }}
            </app-tag>
          </view>
        </app-card>
      </view>

      <!-- 下一步行动 -->
      <view class="section">
        <section-header title="下一步行动" icon="target" />
        <app-card padding="md">
          <view class="action" v-for="(action, index) in nextActions" :key="index">
            <view class="action__num u-num">{{ index + 1 }}</view>
            <view class="action__content">
              <text class="action__title">{{ action.title }}</text>
              <text class="action__desc">{{ action.description }}</text>
              <view class="action__time"><app-icon name="clock" :size="24" color="var(--c-primary)" /><text>{{ action.timeframe }}</text></view>
            </view>
          </view>
        </app-card>
      </view>

      <!-- 操作 -->
      <view class="footer">
        <app-button type="primary" size="lg" block icon="share" @click="shareReport">分享报告</app-button>
        <view class="footer__row">
          <app-button type="secondary" size="md" block icon="refresh" @click="retakeTest">重新测试</app-button>
          <app-button type="ghost" size="md" block icon="home" @click="goHome">返回首页</app-button>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { analysisApi } from '@/api'
import { checkLoginStatus } from '@/utils/auth'
import { logger } from '@/utils/logger'

const hasData = ref(true)
const refreshing = ref(false)

const riskData = ref<any>({
  questionnaireId: '',
  riskScore: 0,
  riskLevel: '低风险',
  recommendations: [],
})

const riskFactors = ref<any[]>([
  { icon: 'cigarette', name: '吸烟状况', description: '吸烟是心血管疾病的主要危险因素', impact: 'high', impactText: '高风险' },
  { icon: 'utensils', name: '饮食习惯', description: '均衡饮食有助于降低心血管风险', impact: 'medium', impactText: '中等风险' },
  { icon: 'activity', name: '运动习惯', description: '规律运动可显著改善心血管健康', impact: 'low', impactText: '低风险' },
  { icon: 'pill', name: '慢性病史', description: '高血压、糖尿病等会增加风险', impact: 'high', impactText: '高风险' },
])

const nextActions = ref([
  { title: '制定健康计划', description: '根据建议制定个人健康改善计划', timeframe: '立即开始' },
  { title: '定期监测', description: '定期检查血压、血糖等关键指标', timeframe: '每月一次' },
  { title: '咨询医生', description: '如有疑问，建议咨询专业医生', timeframe: '1-2 周内' },
  { title: '重新评估', description: '3 个月后重新进行风险评估', timeframe: '3 个月后' },
])

const toneByScore = computed(() => {
  const s = riskData.value.riskScore
  if (s < 30) return 'low'
  if (s < 60) return 'medium'
  if (s < 80) return 'high'
  return 'critical'
})
const toneIcon = computed(() => {
  const s = riskData.value.riskScore
  if (s < 30) return 'check-circle'
  if (s < 60) return 'info'
  return 'alert-triangle'
})
const toneColorVar = computed(() => {
  const s = riskData.value.riskScore
  if (s < 30) return 'var(--c-low)'
  if (s < 60) return 'var(--c-med)'
  if (s < 80) return 'var(--c-high)'
  return 'var(--c-crit)'
})
const riskDescription = computed(() => {
  const s = riskData.value.riskScore
  if (s < 30) return '你的风险较低，请继续保持健康的生活方式'
  if (s < 60) return '你的风险中等，建议关注健康建议并适当调整生活方式'
  if (s < 80) return '你的风险较高，建议尽快采取行动改善健康状况'
  return '你的风险很高，强烈建议立即咨询医生并采取积极措施'
})

function priorityTone(p: string) {
  return p === 'high' ? 'high' : p === 'medium' ? 'medium' : 'low'
}
function impactColorVar(impact: string) {
  return impact === 'high' ? 'var(--c-high)' : impact === 'medium' ? 'var(--c-med)' : 'var(--c-low)'
}
function getPriorityText(priority: string) {
  return { high: '高优先级', medium: '中优先级', low: '低优先级' }[priority] || '建议'
}
function formatDate(date: Date) {
  const y = date.getFullYear()
  const m = String(date.getMonth() + 1).padStart(2, '0')
  const d = String(date.getDate()).padStart(2, '0')
  return `${y}-${m}-${d}`
}

function applyLocal(result: any) {
  riskData.value = {
    questionnaireId: result.questionnaireId || '',
    riskScore: typeof result.riskScore === 'number' ? result.riskScore : 0,
    riskLevel: result.riskLevel || '中等风险',
    recommendations: result.recommendations || getDefaultRecommendations(),
  }
}

function applyReport(data: any, fallback: any) {
  riskData.value = {
    questionnaireId: data.questionnaireId,
    riskScore: data.overallRisk?.score ?? data.riskScore ?? fallback?.riskScore ?? 0,
    riskLevel: data.overallRisk?.level || data.riskLevel || fallback?.riskLevel || '中等风险',
    recommendations: data.recommendations || fallback?.recommendations || [],
  }
  if (data.riskFactors && data.riskFactors.length > 0) {
    riskFactors.value = data.riskFactors.map((factor: any) => ({
      icon: getFactorIcon(factor.name),
      name: factor.name,
      description: factor.description || `${factor.name}对心血管健康的影响`,
      impact: getImpactLevel(factor.riskLevel),
      impactText: factor.riskLevel,
    }))
  }
}

function shareReport() {
  uni.showToast({ title: '分享功能开发中', icon: 'none' })
}
function retakeTest() {
  uni.showModal({
    title: '重新测试',
    content: '确定要重新进行风险评估吗？',
    success: (res) => {
      if (res.confirm) uni.navigateTo({ url: '/pages/form/index' })
    },
  })
}
function goHome() {
  uni.switchTab({ url: '/pages/home/index' })
}
function goAssess() {
  uni.switchTab({ url: '/pages/home/index' })
}

async function refreshReport() {
  if (refreshing.value) return
  const result = uni.getStorageSync('lastQuestionnaireResult')
  if (!result || !result.questionnaireId) {
    uni.showToast({ title: '没有可刷新的报告', icon: 'none' })
    return
  }
  refreshing.value = true
  uni.showLoading({ title: '刷新中…' })
  try {
    const response = await analysisApi.getReport(result.questionnaireId)
    if (response.code === 200) {
      applyReport(response.data, result)
      uni.setStorageSync('lastQuestionnaireResult', {
        questionnaireId: result.questionnaireId,
        riskScore: riskData.value.riskScore,
        riskLevel: riskData.value.riskLevel,
        recommendations: riskData.value.recommendations,
      })
      uni.showToast({ title: '刷新成功', icon: 'success' })
    }
  } catch (error: any) {
    logger.error('刷新报告失败:', error)
    const msg = error?.message || ''
    uni.showToast({
      title: msg.includes('不存在') ? '报告尚未生成，请稍后再试' : '刷新失败，请稍后重试',
      icon: 'none',
      duration: 2500,
    })
  } finally {
    refreshing.value = false
    uni.hideLoading()
  }
}

onMounted(async () => {
  const isLoggedIn = checkLoginStatus()
  const result = uni.getStorageSync('lastQuestionnaireResult')

  if (!result) {
    hasData.value = false
    return
  }

  // 先用本地数据即时呈现
  applyLocal(result)

  // 已登录且有问卷ID：尝试拉取详细报告（带有限重试，报告可能仍在生成）
  if (result.questionnaireId && isLoggedIn) {
    const maxRetries = 4
    for (let attempt = 0; attempt < maxRetries; attempt++) {
      try {
        const response = await analysisApi.getReport(result.questionnaireId)
        if (response.code === 200) {
          applyReport(response.data, result)
          return
        }
      } catch (error: any) {
        const msg = error?.message || ''
        const isPending = msg.includes('不存在')
        if (isPending && attempt < maxRetries - 1) {
          await new Promise((r) => setTimeout(r, (attempt + 1) * 1500))
          continue
        }
        logger.warn('获取详细报告失败，使用本地数据:', msg)
        if (isPending) {
          uni.showToast({ title: '详细报告生成中，可稍后刷新', icon: 'none', duration: 2500 })
        }
        return
      }
    }
  }
})

function getDefaultRecommendations() {
  return [
    { category: '生活方式', title: '建议戒烟', description: '吸烟是心血管疾病的重要危险因素', priority: 'high' },
    { category: '饮食', title: '均衡饮食', description: '多吃蔬菜水果，减少高脂肪食物', priority: 'medium' },
    { category: '运动', title: '增加运动', description: '每周至少 150 分钟中等强度运动', priority: 'medium' },
  ]
}
function getFactorIcon(factorName: string) {
  const map: Record<string, string> = {
    年龄: 'user',
    吸烟: 'cigarette',
    血压: 'activity',
    血糖: 'droplet',
    血脂: 'pill',
    体重: 'weight',
    运动: 'activity',
    饮食: 'utensils',
    压力: 'brain',
    家族史: 'heart-pulse',
  }
  return map[factorName] || 'alert-triangle'
}
function getImpactLevel(riskLevel: string) {
  const map: Record<string, string> = {
    低: 'low',
    中等: 'medium',
    高: 'high',
    低风险: 'low',
    中等风险: 'medium',
    高风险: 'high',
  }
  return map[riskLevel] || 'medium'
}
</script>

<style scoped lang="scss">
.page {
  min-height: 100vh;
  background: var(--c-bg);
}
.content-wrapper {
  padding: $space-3 $space-4 $space-7;
}

/* 空状态 */
.empty {
  min-height: 80vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: $space-6;
  text-align: center;
}
.empty__icon {
  width: 140rpx;
  height: 140rpx;
  border-radius: 50%;
  background: var(--c-surface-2);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: $space-4;
}
.empty__title {
  font-size: $fs-xl;
  font-weight: $fw-bold;
  color: var(--c-ink);
}
.empty__desc {
  font-size: $fs-sm;
  color: var(--c-ink-2);
  line-height: 1.6;
  margin: $space-2 0 $space-5;
  max-width: 520rpx;
}

/* 评分主卡 */
.hero__top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
}
.hero__title {
  display: block;
  font-size: $fs-xl;
  font-weight: $fw-bold;
  color: var(--c-ink);
}
.hero__sub {
  display: block;
  font-size: $fs-sm;
  color: var(--c-ink-3);
  margin-top: 2rpx;
}
.hero__refresh {
  width: 64rpx;
  height: 64rpx;
  border-radius: 50%;
  background: var(--c-primary-soft);
  display: flex;
  align-items: center;
  justify-content: center;
}
.hero__refresh--press {
  opacity: 0.7;
}
.spin {
  animation: spin 0.8s linear infinite;
}
@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}
.gauge-wrap {
  display: flex;
  justify-content: center;
  padding: $space-4 0 $space-3;
}
.hero__desc {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: $space-2;
  text-align: center;
  margin-bottom: $space-4;
}
.hero__desc-text {
  font-size: $fs-sm;
  color: var(--c-ink-2);
  line-height: 1.6;
}
.meta {
  display: flex;
  align-items: center;
  justify-content: space-around;
  padding: $space-3 0;
  margin-bottom: $space-2;
  border-top: 2rpx solid var(--c-hairline);
  border-bottom: 2rpx solid var(--c-hairline);
}
.meta__item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6rpx;
}
.meta__label {
  font-size: $fs-xs;
  color: var(--c-ink-3);
}
.meta__value {
  font-size: $fs-base;
  font-weight: $fw-semibold;
  color: var(--c-ink);
}
.meta__divider {
  width: 2rpx;
  height: 56rpx;
  background: var(--c-hairline);
}

.section {
  margin-top: $space-5;
}

/* 建议 */
.rec-list {
  display: flex;
  flex-direction: column;
  gap: $space-2;
}
.rec {
  padding: $space-3;
  border-radius: $radius-md;
  background: var(--c-surface);
  border: 2rpx solid var(--c-hairline);
  border-left: 8rpx solid var(--c-primary);
  box-shadow: var(--shadow-sm);
}
.rec--high {
  border-left-color: var(--c-high);
}
.rec--medium {
  border-left-color: var(--c-med);
}
.rec--low {
  border-left-color: var(--c-low);
}
.rec__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: $space-1;
}
.rec__category {
  font-size: $fs-xs;
  color: var(--c-primary);
  font-weight: $fw-semibold;
}
.rec__title {
  display: block;
  font-size: $fs-base;
  font-weight: $fw-semibold;
  color: var(--c-ink);
  margin-bottom: 4rpx;
}
.rec__desc {
  display: block;
  font-size: $fs-sm;
  color: var(--c-ink-2);
  line-height: 1.6;
}

/* 风险因素 */
.factor {
  display: flex;
  align-items: center;
  gap: $space-2;
  padding: $space-2 0;
}
.factor + .factor {
  border-top: 2rpx solid var(--c-hairline);
}
.factor__icon {
  width: 72rpx;
  height: 72rpx;
  border-radius: $radius-md;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.factor__icon--high {
  background: var(--c-high-soft);
}
.factor__icon--medium {
  background: var(--c-med-soft);
}
.factor__icon--low {
  background: var(--c-low-soft);
}
.factor__content {
  flex: 1;
  min-width: 0;
}
.factor__name {
  display: block;
  font-size: $fs-base;
  font-weight: $fw-semibold;
  color: var(--c-ink);
}
.factor__desc {
  display: block;
  font-size: $fs-xs;
  color: var(--c-ink-3);
  margin-top: 2rpx;
}

/* 行动 */
.action {
  display: flex;
  gap: $space-3;
  padding: $space-2 0;
}
.action + .action {
  border-top: 2rpx solid var(--c-hairline);
}
.action__num {
  width: 52rpx;
  height: 52rpx;
  border-radius: 50%;
  background: var(--c-primary);
  color: #fff;
  font-size: $fs-base;
  font-weight: $fw-bold;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.action__content {
  flex: 1;
}
.action__title {
  display: block;
  font-size: $fs-base;
  font-weight: $fw-semibold;
  color: var(--c-ink);
}
.action__desc {
  display: block;
  font-size: $fs-sm;
  color: var(--c-ink-2);
  margin: 4rpx 0;
  line-height: 1.5;
}
.action__time {
  display: flex;
  align-items: center;
  gap: 6rpx;
  font-size: $fs-xs;
  color: var(--c-primary);
  font-weight: $fw-medium;
}

/* 底部操作 */
.footer {
  margin-top: $space-6;
  display: flex;
  flex-direction: column;
  gap: $space-2;
}
.footer__row {
  display: flex;
  gap: $space-2;
}
</style>
