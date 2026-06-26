<template>
  <view class="page">
    <app-navbar title="历史数据分析" />

    <!-- 筛选 -->
    <view class="filter">
      <app-card padding="md">
        <view class="filter__row">
          <picker class="filter__cell" mode="date" :value="startDate" :end="endDate || getCurrentDate()" @change="onStartDateChange">
            <text class="filter__label">开始日期</text>
            <view class="filter__value"><app-icon name="calendar" :size="30" color="var(--c-ink-3)" /><text>{{ startDate || '全部' }}</text></view>
          </picker>
          <picker class="filter__cell" mode="date" :value="endDate" :start="startDate || '2020-01-01'" :end="getCurrentDate()" @change="onEndDateChange">
            <text class="filter__label">结束日期</text>
            <view class="filter__value"><app-icon name="calendar" :size="30" color="var(--c-ink-3)" /><text>{{ endDate || '全部' }}</text></view>
          </picker>
        </view>
        <view class="filter__row filter__row--bottom">
          <view class="filter__seg">
            <app-segmented v-model="genderValue" :options="['全部', '男', '女']" @change="loadData" />
          </view>
          <view class="filter__reset" hover-class="filter__reset--press" @tap="resetFilter">
            <app-icon name="refresh" :size="32" color="var(--c-ink-2)" />
            <text>重置</text>
          </view>
        </view>
      </app-card>
    </view>

    <!-- 加载 -->
    <view v-if="loading" class="state">
      <view class="spinner" />
      <text class="state__text">加载中…</text>
    </view>

    <template v-else>
      <!-- 空状态 -->
      <view v-if="analysisData.totalCount === 0" class="state">
        <view class="state__icon"><app-icon name="bar-chart" :size="72" color="var(--c-ink-3)" /></view>
        <text class="state__title">暂无数据</text>
        <text class="state__desc">完成问卷二后，数据将显示在这里</text>
      </view>

      <view v-else class="content">
        <!-- 总体统计 -->
        <view class="section">
          <section-header title="总体统计" icon="bar-chart" />
          <app-card padding="lg">
            <view class="stats">
              <view class="stat">
                <text class="stat__value u-num">{{ analysisData.totalCount || 0 }}</text>
                <text class="stat__label">总问卷数</text>
              </view>
              <view class="stat__divider" />
              <view class="stat">
                <text class="stat__value u-num">{{ analysisData.validCount || 0 }}</text>
                <text class="stat__label">有效数据</text>
              </view>
              <view class="stat__divider" />
              <view class="stat">
                <text class="stat__value u-num" :style="{ color: scoreColor(analysisData.averageRiskScore) }">{{ analysisData.averageRiskScore || 0 }}</text>
                <text class="stat__label">平均风险分</text>
              </view>
            </view>
          </app-card>
        </view>

        <!-- 实验室指标 -->
        <view class="section" v-for="group in labGroups" :key="group.title">
          <section-header :title="group.title" icon="droplet" />
          <app-card v-for="ind in group.items" :key="ind.key" padding="lg" class="indicator">
            <view class="indicator__head">
              <text class="indicator__name">{{ ind.name }}</text>
              <text class="indicator__unit">{{ ind.unit }}</text>
            </view>
            <view class="indicator__stats">
              <view class="mini">
                <text class="mini__label">平均值</text>
                <text class="mini__value u-num">{{ ind.data.average?.toFixed(2) ?? 'N/A' }}</text>
              </view>
              <view class="mini">
                <text class="mini__label">正常范围</text>
                <text class="mini__value">{{ ind.normal }}</text>
              </view>
            </view>

            <!-- 正常/异常分布 -->
            <view class="dist">
              <view class="dist__bar">
                <view class="dist__fill dist__fill--ok" :style="{ width: (ind.data.distribution?.normal || 0) + '%' }" />
                <view class="dist__fill dist__fill--bad" :style="{ width: (ind.data.distribution?.abnormal || 0) + '%' }" />
              </view>
              <view class="dist__legend">
                <view class="legend"><view class="dot dot--ok" /><text>正常 {{ ind.data.distribution?.normal || 0 }}%</text></view>
                <view class="legend"><view class="dot dot--bad" /><text>异常 {{ ind.data.distribution?.abnormal || 0 }}%</text></view>
              </view>
            </view>

            <!-- 风险分布 -->
            <view class="riskdist">
              <text class="riskdist__title">风险分布</text>
              <view class="riskrow">
                <text class="riskrow__label">低风险</text>
                <app-progress :value="ind.data.riskDistribution?.low || 0" color="var(--c-low)" :height="20" />
                <text class="riskrow__pct u-num">{{ ind.data.riskDistribution?.low || 0 }}%</text>
              </view>
              <view class="riskrow">
                <text class="riskrow__label">中风险</text>
                <app-progress :value="ind.data.riskDistribution?.medium || 0" color="var(--c-med)" :height="20" />
                <text class="riskrow__pct u-num">{{ ind.data.riskDistribution?.medium || 0 }}%</text>
              </view>
              <view class="riskrow">
                <text class="riskrow__label">高风险</text>
                <app-progress :value="ind.data.riskDistribution?.high || 0" color="var(--c-high)" :height="20" />
                <text class="riskrow__pct u-num">{{ ind.data.riskDistribution?.high || 0 }}%</text>
              </view>
            </view>
          </app-card>
        </view>

        <!-- 冠脉病变 -->
        <view class="section" v-if="analysisData.coronaryLesion && analysisData.coronaryLesion.total">
          <section-header title="冠状动脉病变统计" icon="heart-pulse" />
          <app-card padding="lg" class="indicator">
            <view class="indicator__head"><text class="indicator__name">病变支数</text></view>
            <view class="riskrow" v-for="(count, branches) in analysisData.coronaryLesion.diseasedBranches" :key="branches">
              <text class="riskrow__label">{{ branches }} 支</text>
              <app-progress :value="pct(count, analysisData.coronaryLesion.total)" color="var(--c-primary)" :height="20" />
              <text class="riskrow__pct u-num">{{ count }}人</text>
            </view>
          </app-card>
          <app-card v-if="analysisData.coronaryLesion.syntaxScore" padding="lg" class="indicator">
            <view class="indicator__head"><text class="indicator__name">SYNTAX 评分</text></view>
            <view class="indicator__stats">
              <view class="mini"><text class="mini__label">平均值</text><text class="mini__value u-num">{{ analysisData.coronaryLesion.syntaxScore.average?.toFixed(2) ?? 'N/A' }}</text></view>
              <view class="mini"><text class="mini__label">范围</text><text class="mini__value u-num">{{ analysisData.coronaryLesion.syntaxScore.min || 0 }} - {{ analysisData.coronaryLesion.syntaxScore.max || 0 }}</text></view>
            </view>
          </app-card>
        </view>
      </view>
    </template>
  </view>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { analysisApi } from '@/api'
import { checkLoginStatus } from '@/utils/auth'
import { logger } from '@/utils/logger'

const startDate = ref('')
const endDate = ref('')
const genderValue = ref('全部')

const loading = ref(true)
const analysisData = ref<any>({ totalCount: 0, validCount: 0, averageRiskScore: 0, labTests: {}, coronaryLesion: {} })

const LAB_META = [
  {
    title: '血脂指标',
    items: [
      { key: 'totalCholesterol', name: '总胆固醇 (TC)', unit: 'mmol/L', normal: '< 5.2' },
      { key: 'ldlc', name: '低密度脂蛋白 (LDL-C)', unit: 'mmol/L', normal: '< 3.4' },
      { key: 'hdlc', name: '高密度脂蛋白 (HDL-C)', unit: 'mmol/L', normal: '男≥1.0 女≥1.3' },
      { key: 'triglycerides', name: '甘油三酯 (TG)', unit: 'mmol/L', normal: '< 1.7' },
    ],
  },
  {
    title: '血糖指标',
    items: [
      { key: 'fastingGlucose', name: '空腹血糖 (FBG)', unit: 'mmol/L', normal: '< 6.1' },
      { key: 'hba1c', name: '糖化血红蛋白 (HbA1c)', unit: '%', normal: '< 6.5' },
    ],
  },
]

const labGroups = computed(() =>
  LAB_META.map((g) => ({
    title: g.title,
    items: g.items
      .filter((it) => analysisData.value.labTests?.[it.key])
      .map((it) => ({ ...it, data: analysisData.value.labTests[it.key] })),
  })).filter((g) => g.items.length > 0)
)

function pct(count: number, total: number) {
  return total ? (count / total) * 100 : 0
}
function scoreColor(s: number) {
  if (s < 30) return 'var(--c-low)'
  if (s < 60) return 'var(--c-med)'
  if (s < 80) return 'var(--c-high)'
  return 'var(--c-crit)'
}

function getCurrentDate() {
  const d = new Date()
  const p = (n: number) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())}`
}
function onStartDateChange(e: any) {
  startDate.value = e.detail.value
  loadData()
}
function onEndDateChange(e: any) {
  endDate.value = e.detail.value
  loadData()
}
function resetFilter() {
  startDate.value = ''
  endDate.value = ''
  genderValue.value = '全部'
  loadData()
}

async function loadData() {
  try {
    loading.value = true
    const params: any = {}
    if (startDate.value) params.startDate = startDate.value
    if (endDate.value) params.endDate = endDate.value
    if (genderValue.value !== '全部') params.gender = genderValue.value
    const response = await analysisApi.getDataAnalysis(params)
    if (response.code === 200) {
      analysisData.value = response.data || {}
    } else {
      throw new Error(response.message || '获取数据失败')
    }
  } catch (error: any) {
    logger.error('加载数据分析失败:', error)
    analysisData.value = generateMockData()
    uni.showToast({ title: '加载失败，显示示例数据', icon: 'none', duration: 2000 })
  } finally {
    loading.value = false
  }
}

function generateMockData() {
  return {
    totalCount: 150,
    validCount: 120,
    averageRiskScore: 58.5,
    labTests: {
      totalCholesterol: { average: 5.1, distribution: { normal: 65, abnormal: 35 }, riskDistribution: { low: 45, medium: 35, high: 20 } },
      ldlc: { average: 3.2, distribution: { normal: 60, abnormal: 40 }, riskDistribution: { low: 40, medium: 40, high: 20 } },
      hdlc: { average: 1.2, distribution: { normal: 70, abnormal: 30 }, riskDistribution: { low: 50, medium: 30, high: 20 } },
      triglycerides: { average: 1.8, distribution: { normal: 55, abnormal: 45 }, riskDistribution: { low: 35, medium: 40, high: 25 } },
      fastingGlucose: { average: 5.8, distribution: { normal: 75, abnormal: 25 }, riskDistribution: { low: 55, medium: 30, high: 15 } },
      hba1c: { average: 6.0, distribution: { normal: 70, abnormal: 30 }, riskDistribution: { low: 50, medium: 35, high: 15 } },
    },
    coronaryLesion: { total: 80, diseasedBranches: { '0': 20, '1': 30, '2': 20, '3': 10 }, syntaxScore: { average: 12.5, min: 5, max: 35 } },
  }
}

onMounted(() => {
  if (!checkLoginStatus()) {
    uni.showToast({ title: '请先登录', icon: 'none' })
    setTimeout(() => uni.navigateTo({ url: '/pages/login/index' }), 1500)
    return
  }
  loadData()
})
</script>

<style scoped lang="scss">
.page {
  min-height: 100vh;
  background: var(--c-bg);
  padding-bottom: $space-6;
}

.filter {
  padding: $space-3 $space-4 0;
}
.filter__row {
  display: flex;
  gap: $space-2;
}
.filter__row--bottom {
  margin-top: $space-2;
  align-items: stretch;
}
.filter__cell {
  flex: 1;
  padding: $space-2;
  background: var(--c-surface-2);
  border-radius: $radius-md;
}
.filter__label {
  display: block;
  font-size: $fs-xs;
  color: var(--c-ink-3);
  margin-bottom: 6rpx;
}
.filter__value {
  display: flex;
  align-items: center;
  gap: 6rpx;
  font-size: $fs-sm;
  font-weight: $fw-semibold;
  color: var(--c-ink);
}
.filter__seg {
  flex: 1;
}
.filter__reset {
  display: flex;
  align-items: center;
  gap: 6rpx;
  padding: 0 $space-3;
  border-radius: $radius-pill;
  background: var(--c-surface-2);
  color: var(--c-ink-2);
  font-size: $fs-sm;
}
.filter__reset--press {
  opacity: 0.6;
}

.state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 50vh;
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

.content {
  padding: $space-4;
}
.section {
  margin-bottom: $space-5;
}

.stats {
  display: flex;
  align-items: center;
  justify-content: space-around;
}
.stat {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8rpx;
}
.stat__value {
  font-size: 56rpx;
  font-weight: $fw-bold;
  color: var(--c-primary);
  line-height: 1;
}
.stat__label {
  font-size: $fs-xs;
  color: var(--c-ink-3);
}
.stat__divider {
  width: 2rpx;
  height: 72rpx;
  background: var(--c-hairline);
}

.indicator {
  margin-bottom: $space-3;
}
.indicator__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-bottom: $space-2;
  border-bottom: 2rpx solid var(--c-hairline);
  margin-bottom: $space-3;
}
.indicator__name {
  font-size: $fs-md;
  font-weight: $fw-semibold;
  color: var(--c-ink);
}
.indicator__unit {
  font-size: $fs-xs;
  color: var(--c-ink-3);
}
.indicator__stats {
  display: flex;
  gap: $space-6;
  margin-bottom: $space-3;
}
.mini {
  display: flex;
  flex-direction: column;
  gap: 6rpx;
}
.mini__label {
  font-size: $fs-xs;
  color: var(--c-ink-3);
}
.mini__value {
  font-size: $fs-base;
  font-weight: $fw-semibold;
  color: var(--c-ink);
}

.dist {
  margin-bottom: $space-3;
}
.dist__bar {
  height: 32rpx;
  border-radius: $radius-pill;
  overflow: hidden;
  display: flex;
  background: var(--c-surface-3);
  margin-bottom: $space-2;
}
.dist__fill {
  height: 100%;
  transition: width var(--dur-slow) var(--ease);
}
.dist__fill--ok {
  background: var(--c-low);
}
.dist__fill--bad {
  background: var(--c-high);
}
.dist__legend {
  display: flex;
  gap: $space-4;
  justify-content: center;
}
.legend {
  display: flex;
  align-items: center;
  gap: 8rpx;
  font-size: $fs-xs;
  color: var(--c-ink-2);
}
.dot {
  width: 18rpx;
  height: 18rpx;
  border-radius: 4rpx;
}
.dot--ok {
  background: var(--c-low);
}
.dot--bad {
  background: var(--c-high);
}

.riskdist {
  margin-top: $space-3;
  padding-top: $space-3;
  border-top: 2rpx solid var(--c-hairline);
}
.riskdist__title {
  display: block;
  font-size: $fs-sm;
  font-weight: $fw-semibold;
  color: var(--c-ink);
  margin-bottom: $space-2;
}
.riskrow {
  display: flex;
  align-items: center;
  gap: $space-2;
  margin-bottom: $space-2;
}
.riskrow__label {
  width: 110rpx;
  font-size: $fs-xs;
  color: var(--c-ink-2);
  flex-shrink: 0;
}
.riskrow__pct {
  width: 96rpx;
  text-align: right;
  font-size: $fs-xs;
  font-weight: $fw-semibold;
  color: var(--c-ink);
  flex-shrink: 0;
}
</style>
