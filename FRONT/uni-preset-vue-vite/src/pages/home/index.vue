<template>
  <view class="page">
    <view class="content-wrapper">
      <!-- 英雄区 -->
      <view class="hero">
        <view class="hero__deco" />
        <view class="hero__row">
          <view class="hero__text">
            <text class="hero__eyebrow">心脑血管 · 健康守护</text>
            <text class="hero__title">心脑血管风险预测</text>
            <text class="hero__sub">个性化评估 · 实时建议 · 隐私保护</text>
          </view>
          <view class="hero__badge">
            <app-icon name="heart-pulse" :size="56" color="#fff" />
          </view>
        </view>
        <view class="hero__chips">
          <view class="chip"><app-icon name="shield-check" :size="26" color="var(--c-primary)" /><text>数据加密</text></view>
          <view class="chip"><app-icon name="sparkles" :size="26" color="var(--c-primary)" /><text>AI 助手</text></view>
          <view class="chip"><app-icon name="activity" :size="26" color="var(--c-primary)" /><text>多因子模型</text></view>
        </view>
      </view>

      <!-- 快捷入口 -->
      <view class="quick">
        <app-card class="quick__item" padding="md" clickable @click="goToHistoryReports">
          <view class="quick__icon quick__icon--blue"><app-icon name="file-text" :size="40" color="var(--c-primary)" /></view>
          <view class="quick__meta">
            <text class="quick__title">历史风险报告</text>
            <text class="quick__desc">回顾历次评估</text>
          </view>
          <app-icon name="chevron-right" :size="32" color="var(--c-ink-3)" />
        </app-card>
        <app-card class="quick__item" padding="md" clickable @click="goToDataAnalysis">
          <view class="quick__icon quick__icon--teal"><app-icon name="chart-line" :size="40" color="var(--c-accent)" /></view>
          <view class="quick__meta">
            <text class="quick__title">数据分析</text>
            <text class="quick__desc">趋势与对比</text>
          </view>
          <app-icon name="chevron-right" :size="32" color="var(--c-ink-3)" />
        </app-card>
      </view>

      <!-- 预测对象切换 -->
      <view class="switcher">
        <app-segmented
          v-model="active"
          :options="[
            { label: '自我预测', value: 'self', icon: 'user' },
            { label: '他人预测', value: 'other', icon: 'heart-pulse' },
          ]"
        />
      </view>

      <!-- 表单 -->
      <app-card padding="lg" class="form-card">
        <template v-if="active === 'self'">
          <app-field label="姓名" icon="user">
            <input v-model="name" placeholder="请填写姓名" placeholder-class="ph" />
          </app-field>

          <view class="form-block">
            <text class="form-block__label">性别</text>
            <app-segmented v-model="gender" :options="['男', '女']" />
          </view>

          <app-field label="出生年月日" icon="calendar">
            <picker mode="date" :value="birthDate" :end="getCurrentDate()" @change="onBirthDateChange">
              <view class="picker-val" :class="{ placeholder: !birthDate }">{{ birthDate || '请选择出生日期' }}</view>
            </picker>
            <template #suffix><app-icon name="chevron-down" :size="30" color="var(--c-ink-3)" /></template>
          </app-field>

          <app-field label="地区" icon="map-pin">
            <picker mode="region" @change="onRegionChange">
              <view class="picker-val" :class="{ placeholder: !region }">{{ region || '请选择地区' }}</view>
            </picker>
            <template #suffix><app-icon name="chevron-down" :size="30" color="var(--c-ink-3)" /></template>
          </app-field>
        </template>

        <template v-else>
          <app-field label="对象姓名" icon="user">
            <input v-model="nameOther" placeholder="亲友姓名" placeholder-class="ph" />
          </app-field>

          <view class="form-block">
            <text class="form-block__label">性别</text>
            <app-segmented v-model="genderOther" :options="['男', '女']" />
          </view>

          <app-field label="出生年月日" icon="calendar">
            <picker mode="date" :value="birthDateOther" :end="getCurrentDate()" @change="onBirthDateOtherChange">
              <view class="picker-val" :class="{ placeholder: !birthDateOther }">{{ birthDateOther || '请选择出生日期' }}</view>
            </picker>
            <template #suffix><app-icon name="chevron-down" :size="30" color="var(--c-ink-3)" /></template>
          </app-field>

          <app-field label="关系" icon="heart-pulse">
            <picker mode="selector" :range="relations" @change="relation = relations[$event.detail.value]">
              <view class="picker-val" :class="{ placeholder: !relation }">{{ relation || '请选择关系' }}</view>
            </picker>
            <template #suffix><app-icon name="chevron-down" :size="30" color="var(--c-ink-3)" /></template>
          </app-field>

          <app-field label="备注" icon="edit">
            <textarea v-model="note" placeholder="可填写特殊注意事项" placeholder-class="ph" class="ta" />
          </app-field>
        </template>

        <view class="cta">
          <app-button type="primary" size="lg" block icon="activity" @click="toForm">开始预测</app-button>
          <app-button type="soft" size="lg" block icon="stethoscope" @click="toQuestionnaire2">详细指标评估</app-button>
        </view>

        <view v-if="active === 'other'" class="other-extra">
          <app-button type="ghost" size="md" block icon="file-text" @click="viewLastResult">查看上次结果</app-button>
          <text class="hint">为家人/朋友进行辅助评估，请确保信息准确</text>
        </view>
      </app-card>

      <view v-if="debug" class="dev">
        <text class="dev__link" @tap="goToTest">· 开发：API 接口测试 ·</text>
      </view>
    </view>

    <!-- 滑动式 AI 聊天 -->
    <view class="chat-container" :class="{ 'chat-open': chatVisible }">
      <view class="chat-trigger" :class="{ 'chat-trigger-open': chatVisible }" @tap="toggleChat">
        <app-icon :name="chatVisible ? 'x' : 'message-circle'" :size="chatVisible ? 40 : 48" color="#fff" />
      </view>

      <view
        class="chat-panel"
        v-if="chatVisible"
        :class="{ 'chat-panel-dragging': isDragging }"
        :style="{ transform: `translateY(${panelTranslateY}px)` }"
        @touchstart="onChatPanelTouchStart"
        @touchmove="onChatPanelTouchMove"
        @touchend="onChatPanelTouchEnd"
      >
        <view class="chat-header">
          <view class="chat-drag-handle" />
          <view class="chat-header__row">
            <view class="chat-header__avatar"><app-icon name="sparkles" :size="40" color="#fff" /></view>
            <view class="chat-header__meta">
              <text class="chat-title">AI 健康助手</text>
              <text class="chat-subtitle">基于 DeepSeek · 在线</text>
            </view>
          </view>
        </view>

        <scroll-view class="chat-messages" scroll-y :scroll-top="scrollTop" scroll-with-animation>
          <view v-for="(msg, index) in messages" :key="index" :class="['message-item', msg.role]">
            <view class="message-avatar" :class="msg.role">
              <app-icon :name="msg.role === 'user' ? 'user' : 'sparkles'" :size="32" color="#fff" />
            </view>
            <view class="message-content">
              <text class="message-text">{{ msg.content }}</text>
              <text class="message-time">{{ msg.time }}</text>
            </view>
          </view>
          <view v-if="isLoading" class="message-item assistant">
            <view class="message-avatar assistant"><app-icon name="sparkles" :size="32" color="#fff" /></view>
            <view class="message-content">
              <view class="typing-indicator">
                <view class="typing-dot" /><view class="typing-dot" /><view class="typing-dot" />
              </view>
            </view>
          </view>
        </scroll-view>

        <view class="chat-input-wrapper">
          <input
            class="chat-input"
            v-model="inputMessage"
            placeholder="输入你的健康问题…"
            placeholder-class="ph"
            @confirm="sendMessage"
            :disabled="isLoading"
          />
          <view class="send-btn" :class="{ disabled: !inputMessage.trim() || isLoading }" @tap="sendMessage">
            <app-icon name="send" :size="40" color="#fff" />
          </view>
        </view>
      </view>
    </view>

    <app-tabbar />
  </view>
</template>

<script setup lang="ts">
import { ref, onMounted, nextTick } from 'vue'
import { systemApi, chatApi } from '@/api'
import { checkLoginStatus } from '@/utils/auth'
import { logger } from '@/utils/logger'
import appConfig from '@/config'

const debug = appConfig.enableDebug

const active = ref<'self' | 'other'>('self')
const name = ref('')
const nameOther = ref('')
const gender = ref<'男' | '女'>('男')
const genderOther = ref<'男' | '女'>('男')
const birthDate = ref('')
const birthDateOther = ref('')
const region = ref('')
const relation = ref('')
const note = ref('')

const relations = ['父母', '配偶', '子女', '兄弟姐妹', '其他亲属', '朋友', '其他']
const systemConfig = ref<any>(null)

// 聊天状态
const chatVisible = ref(false)
const messages = ref<Array<{ role: 'user' | 'assistant'; content: string; time: string }>>([])
const inputMessage = ref('')
const isLoading = ref(false)
const scrollTop = ref(0)
const conversationId = ref<string | null>(null)

// 拖动状态
const panelTranslateY = ref(0)
const dragStartY = ref(0)
const dragCurrentY = ref(0)
const isDragging = ref(false)

function toast(t: string) {
  uni.showToast({ title: t, icon: 'none' })
}

function goToTest() {
  uni.navigateTo({ url: '/pages/test-api/index' })
}
function goToHistoryReports() {
  uni.navigateTo({ url: '/pages/history-reports/index' })
}
function goToDataAnalysis() {
  uni.navigateTo({ url: '/pages/data-analysis/index' })
}

function viewLastResult() {
  const lastResult = uni.getStorageSync('lastQuestionnaireResult')
  if (lastResult) {
    uni.navigateTo({ url: '/pages/result/index' })
  } else {
    toast('暂无评估结果')
  }
}

async function loadSystemConfig() {
  try {
    const response = await systemApi.getConfig()
    if (response.code === 200) {
      systemConfig.value = response.data
    }
  } catch (error) {
    logger.warn('加载系统配置失败（使用默认配置）:', error)
  }
}

onMounted(() => {
  checkLoginStatus()
  loadSystemConfig()
  restoreHomeForm()
})

function onRegionChange(e: any) {
  region.value = e.detail.value.join(' ')
}

function calculateAge(birth: string): number | null {
  if (!birth) return null
  const b = new Date(birth)
  const today = new Date()
  let age = today.getFullYear() - b.getFullYear()
  const monthDiff = today.getMonth() - b.getMonth()
  if (monthDiff < 0 || (monthDiff === 0 && today.getDate() < b.getDate())) age--
  return age >= 0 ? age : null
}

function getCurrentDate(): string {
  const today = new Date()
  const y = today.getFullYear()
  const m = String(today.getMonth() + 1).padStart(2, '0')
  const d = String(today.getDate()).padStart(2, '0')
  return `${y}-${m}-${d}`
}

function onBirthDateChange(e: any) {
  birthDate.value = e.detail.value
}
function onBirthDateOtherChange(e: any) {
  birthDateOther.value = e.detail.value
}

function buildPredictionData(): boolean {
  if (active.value === 'self') {
    if (!name.value || !birthDate.value) {
      toast('请填写姓名和出生年月日')
      return false
    }
    const age = calculateAge(birthDate.value)
    if (age === null || age < 20 || age > 85) {
      toast('年龄应在 20-85 岁之间')
      return false
    }
    uni.setStorageSync('predictionData', {
      type: 'self',
      name: name.value,
      gender: gender.value,
      age,
      birthDate: birthDate.value,
      region: region.value,
      address: region.value,
    })
  } else {
    if (!nameOther.value || !birthDateOther.value) {
      toast('请填写对象姓名和出生年月日')
      return false
    }
    const age = calculateAge(birthDateOther.value)
    if (age === null || age < 20 || age > 85) {
      toast('年龄应在 20-85 岁之间')
      return false
    }
    uni.setStorageSync('predictionData', {
      type: 'other',
      name: nameOther.value,
      gender: genderOther.value,
      age,
      birthDate: birthDateOther.value,
      region: region.value,
      address: region.value,
      relation: relation.value,
      note: note.value,
    })
  }
  return true
}

function toForm() {
  if (buildPredictionData()) uni.navigateTo({ url: '/pages/form/index' })
}
function toQuestionnaire2() {
  if (buildPredictionData()) uni.navigateTo({ url: '/pages/questionnaire2/index' })
}

function restoreHomeForm() {
  const stored = uni.getStorageSync('predictionData')
  if (!stored) return
  if (stored.type === 'self') {
    active.value = 'self'
    name.value = stored.name || ''
    gender.value = stored.gender || '男'
    birthDate.value = stored.birthDate || ''
    region.value = stored.region || ''
  } else if (stored.type === 'other') {
    active.value = 'other'
    nameOther.value = stored.name || ''
    genderOther.value = stored.gender || '男'
    birthDateOther.value = stored.birthDate || ''
    region.value = stored.region || ''
    relation.value = stored.relation || ''
    note.value = stored.note || ''
  }
}

function toggleChat() {
  chatVisible.value = !chatVisible.value
  panelTranslateY.value = 0
  if (chatVisible.value && messages.value.length === 0) addWelcomeMessage()
}

function onChatPanelTouchStart(e: any) {
  if (!chatVisible.value) return
  const touch = e.touches[0]
  dragStartY.value = touch.clientY
  dragCurrentY.value = touch.clientY
  isDragging.value = false
}
function onChatPanelTouchMove(e: any) {
  if (!chatVisible.value) return
  const touch = e.touches[0]
  dragCurrentY.value = touch.clientY
  const deltaY = dragCurrentY.value - dragStartY.value
  if (deltaY > 10) {
    isDragging.value = true
    panelTranslateY.value = Math.min(deltaY * 0.8, 600)
    if (deltaY > 20) e.preventDefault()
  }
}
function onChatPanelTouchEnd() {
  if (!chatVisible.value || !isDragging.value) {
    panelTranslateY.value = 0
    return
  }
  const deltaY = dragCurrentY.value - dragStartY.value
  if (deltaY > 150) chatVisible.value = false
  panelTranslateY.value = 0
  isDragging.value = false
  dragStartY.value = 0
  dragCurrentY.value = 0
}

function addWelcomeMessage() {
  messages.value.push({
    role: 'assistant',
    content:
      '你好！我是 AI 健康助手，基于 DeepSeek 大模型。我可以解答关于冠心病、心脑血管健康等相关问题，有什么可以帮你的吗？',
    time: getCurrentTime(),
  })
}

async function sendMessage() {
  const message = inputMessage.value.trim()
  if (!message || isLoading.value) return

  messages.value.push({ role: 'user', content: message, time: getCurrentTime() })
  inputMessage.value = ''
  await nextTick()
  scrollToBottom()

  isLoading.value = true
  try {
    const response = await chatApi.sendMessage({
      message,
      conversationId: conversationId.value || undefined,
      context: { page: 'home', predictionType: active.value },
    })
    if (response.code === 200) {
      if (response.data.conversationId && !conversationId.value) {
        conversationId.value = response.data.conversationId
      }
      messages.value.push({
        role: 'assistant',
        content: response.data.reply || response.data.message || '抱歉，我暂时无法回答这个问题。',
        time: getCurrentTime(),
      })
      await nextTick()
      scrollToBottom()
    } else {
      throw new Error(response.message || '请求失败')
    }
  } catch (error: any) {
    logger.error('发送消息失败:', error)
    let errorContent = '抱歉，服务暂时不可用，请稍后再试。'
    let errorToast = '发送失败，请稍后再试'
    const msg = error?.message || error?.errMsg || ''
    if (msg.includes('超时') || msg.includes('timeout')) {
      errorContent = '请求超时，AI 正在处理较长内容，请稍后重试或缩短问题长度。'
      errorToast = '请求超时，请稍后重试'
    } else if (msg.includes('网络') || msg.includes('fail')) {
      errorContent = '网络连接失败，请检查网络设置后重试。'
      errorToast = '网络连接失败'
    }
    messages.value.push({ role: 'assistant', content: errorContent, time: getCurrentTime() })
    toast(errorToast)
  } finally {
    isLoading.value = false
    await nextTick()
    scrollToBottom()
  }
}

function scrollToBottom() {
  nextTick(() => {
    uni
      .createSelectorQuery()
      .select('.chat-messages')
      .boundingClientRect((data: any) => {
        if (data) scrollTop.value = data.scrollHeight || 99999
      })
      .exec()
  })
}

function getCurrentTime() {
  const now = new Date()
  return `${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}`
}
</script>

<style scoped lang="scss">
.page {
  min-height: 100vh;
  background: var(--c-bg);
}
.content-wrapper {
  padding: $space-3 $space-4 180rpx;
}

/* 英雄区 */
.hero {
  position: relative;
  overflow: hidden;
  border-radius: $radius-xl;
  padding: $space-5;
  background: linear-gradient(150deg, var(--c-primary) 0%, #3f86f1 55%, #2f9fd0 100%);
  box-shadow: var(--shadow-primary);
}
.hero__deco {
  position: absolute;
  top: -160rpx;
  right: -120rpx;
  width: 420rpx;
  height: 420rpx;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(255, 255, 255, 0.25), transparent 65%);
}
.hero__row {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: $space-3;
}
.hero__eyebrow {
  display: inline-block;
  font-size: $fs-xs;
  color: rgba(255, 255, 255, 0.88);
  letter-spacing: 2rpx;
  margin-bottom: $space-1;
}
.hero__title {
  display: block;
  font-size: $fs-2xl;
  font-weight: $fw-bold;
  color: #fff;
  line-height: 1.2;
}
.hero__sub {
  display: block;
  font-size: $fs-sm;
  color: rgba(255, 255, 255, 0.9);
  margin-top: $space-1;
}
.hero__badge {
  width: 110rpx;
  height: 110rpx;
  border-radius: $radius-lg;
  background: rgba(255, 255, 255, 0.18);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.hero__chips {
  position: relative;
  display: flex;
  gap: $space-2;
  margin-top: $space-4;
}
.chip {
  display: flex;
  align-items: center;
  gap: 8rpx;
  height: 56rpx;
  padding: 0 $space-2;
  border-radius: $radius-pill;
  background: rgba(255, 255, 255, 0.92);
  color: var(--c-ink-2);
  font-size: $fs-xs;
  font-weight: $fw-medium;
}

/* 快捷入口 */
.quick {
  display: flex;
  gap: $space-3;
  margin-top: $space-4;
}
.quick__item {
  flex: 1;
  display: flex;
  align-items: center;
  gap: $space-2;
}
.quick__icon {
  width: 76rpx;
  height: 76rpx;
  border-radius: $radius-md;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.quick__icon--blue {
  background: var(--c-primary-soft);
}
.quick__icon--teal {
  background: var(--c-accent-soft);
}
.quick__meta {
  flex: 1;
  min-width: 0;
}
.quick__title {
  display: block;
  font-size: $fs-base;
  font-weight: $fw-semibold;
  color: var(--c-ink);
}
.quick__desc {
  display: block;
  font-size: $fs-xs;
  color: var(--c-ink-3);
  margin-top: 2rpx;
}

/* 切换器 */
.switcher {
  margin: $space-4 0 $space-3;
}

/* 表单 */
.form-card {
  display: flex;
  flex-direction: column;
  gap: $space-3;
}
.form-block {
  display: flex;
  flex-direction: column;
  gap: $space-1;
}
.form-block__label {
  font-size: $fs-sm;
  font-weight: $fw-medium;
  color: var(--c-ink-2);
  padding-left: 4rpx;
}
.ph {
  color: var(--c-ink-3);
}
.picker-val {
  font-size: $fs-base;
  color: var(--c-ink);
  padding: $space-1 0;
}
.picker-val.placeholder {
  color: var(--c-ink-3);
}
.ta {
  width: 100%;
  min-height: 120rpx;
  font-size: $fs-base;
  color: var(--c-ink);
  padding: $space-1 0;
}
.cta {
  display: flex;
  flex-direction: column;
  gap: $space-2;
  margin-top: $space-2;
}
.other-extra {
  margin-top: $space-2;
}
.hint {
  display: block;
  text-align: center;
  color: var(--c-ink-3);
  font-size: $fs-xs;
  margin-top: $space-2;
}

.dev {
  text-align: center;
  margin-top: $space-4;
}
.dev__link {
  font-size: $fs-xs;
  color: var(--c-ink-3);
}

/* ============ AI 聊天 ============ */
.chat-container {
  position: fixed;
  bottom: 0;
  right: 0;
  z-index: 1000;
  width: 100%;
  max-width: 750rpx;
}
.chat-trigger {
  position: absolute;
  bottom: 140rpx;
  right: $space-4;
  width: 104rpx;
  height: 104rpx;
  border-radius: 50%;
  background: var(--c-primary);
  box-shadow: var(--shadow-primary);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1001;
  transition: transform var(--dur) var(--ease), background var(--dur) var(--ease);
}
.chat-trigger:active {
  transform: scale(0.92);
}
.chat-trigger.chat-trigger-open {
  bottom: auto;
  top: 24rpx;
  right: 24rpx;
  width: 72rpx;
  height: 72rpx;
  background: rgba(0, 0, 0, 0.35);
  z-index: 1002;
}
.chat-panel {
  position: absolute;
  bottom: 0;
  right: 0;
  width: 100%;
  height: 82vh;
  max-height: 1240rpx;
  background: var(--c-surface);
  border-radius: $radius-2xl $radius-2xl 0 0;
  box-shadow: 0 -12rpx 48rpx rgba(16, 30, 54, 0.18);
  display: flex;
  flex-direction: column;
  transform: translateY(100%);
  transition: transform var(--dur) var(--ease);
  overflow: hidden;
  touch-action: pan-y;
}
.chat-container.chat-open .chat-panel {
  transform: translateY(0);
}
.chat-panel.chat-panel-dragging {
  transition: none;
}
.chat-header {
  padding: $space-5 $space-4 $space-3;
  background: linear-gradient(140deg, var(--c-primary), #3f86f1);
  position: relative;
  touch-action: none;
}
.chat-drag-handle {
  position: absolute;
  top: 16rpx;
  left: 50%;
  transform: translateX(-50%);
  width: 80rpx;
  height: 8rpx;
  background: rgba(255, 255, 255, 0.55);
  border-radius: 4rpx;
}
.chat-header__row {
  display: flex;
  align-items: center;
  gap: $space-2;
}
.chat-header__avatar {
  width: 72rpx;
  height: 72rpx;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
}
.chat-title {
  display: block;
  font-size: $fs-lg;
  font-weight: $fw-bold;
  color: #fff;
}
.chat-subtitle {
  display: block;
  font-size: $fs-xs;
  color: rgba(255, 255, 255, 0.9);
  margin-top: 2rpx;
}
.chat-messages {
  flex: 1;
  padding: $space-4;
  background: var(--c-bg);
}
.message-item {
  display: flex;
  margin-bottom: $space-4;
  animation: fadeIn 0.3s var(--ease);
}
.message-item.user {
  flex-direction: row-reverse;
}
.message-avatar {
  width: 64rpx;
  height: 64rpx;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  box-shadow: var(--shadow-sm);
}
.message-avatar.user {
  background: var(--c-primary);
}
.message-avatar.assistant {
  background: linear-gradient(140deg, #18b3a6, #3f86f1);
}
.message-content {
  max-width: 70%;
  margin: 0 $space-2;
  display: flex;
  flex-direction: column;
}
.message-item.user .message-content {
  align-items: flex-end;
}
.message-text {
  padding: $space-2 $space-3;
  border-radius: $radius-md;
  font-size: $fs-base;
  line-height: 1.6;
  background: var(--c-surface);
  color: var(--c-ink);
  box-shadow: var(--shadow-sm);
}
.message-item.user .message-text {
  background: var(--c-primary);
  color: #fff;
}
.message-time {
  font-size: $fs-caption;
  color: var(--c-ink-3);
  margin-top: 6rpx;
  padding: 0 8rpx;
}
.typing-indicator {
  display: flex;
  gap: 8rpx;
  padding: $space-2 $space-3;
  background: var(--c-surface);
  border-radius: $radius-md;
  box-shadow: var(--shadow-sm);
}
.typing-dot {
  width: 12rpx;
  height: 12rpx;
  border-radius: 50%;
  background: var(--c-ink-3);
  animation: typing 1.4s infinite;
}
.typing-dot:nth-child(2) {
  animation-delay: 0.2s;
}
.typing-dot:nth-child(3) {
  animation-delay: 0.4s;
}
@keyframes typing {
  0%, 60%, 100% {
    transform: translateY(0);
    opacity: 0.6;
  }
  30% {
    transform: translateY(-8rpx);
    opacity: 1;
  }
}
@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(16rpx);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
.chat-input-wrapper {
  display: flex;
  align-items: center;
  gap: $space-2;
  padding: $space-3 $space-4;
  padding-bottom: calc(env(safe-area-inset-bottom) + #{$space-3});
  background: var(--c-surface);
  border-top: 2rpx solid var(--c-hairline);
}
.chat-input {
  flex: 1;
  height: 80rpx;
  padding: 0 $space-3;
  border: 2rpx solid var(--c-hairline);
  border-radius: $radius-pill;
  font-size: $fs-base;
  color: var(--c-ink);
  background: var(--c-surface-2);
}
.send-btn {
  width: 80rpx;
  height: 80rpx;
  border-radius: 50%;
  background: var(--c-primary);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: var(--shadow-primary);
  transition: transform var(--dur) var(--ease), opacity var(--dur) var(--ease);
}
.send-btn:active {
  transform: scale(0.92);
}
.send-btn.disabled {
  opacity: 0.45;
  box-shadow: none;
}
</style>
