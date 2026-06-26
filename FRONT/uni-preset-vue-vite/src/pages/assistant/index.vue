<template>
  <view class="page">
    <view class="content-wrapper">
      <!-- 头部 -->
      <view class="hero">
        <view class="hero__deco" />
        <view class="hero__text">
          <text class="hero__title">健康助手</text>
          <text class="hero__sub">个性化健康建议与生活习惯指导</text>
        </view>
        <view class="hero__badge"><app-icon name="lightbulb" :size="52" color="#fff" /></view>
      </view>

      <!-- 今日健康提醒 -->
      <view class="section">
        <section-header title="今日健康提醒" icon="bell" />
        <app-card padding="none">
          <view class="reminder" v-for="(item, idx) in todayReminders" :key="idx" :class="{ 'reminder--last': idx === todayReminders.length - 1 }">
            <view class="reminder__icon"><app-icon :name="reminderIcon(item.title)" :size="38" color="var(--c-primary)" /></view>
            <view class="reminder__content">
              <text class="reminder__title">{{ item.title }}</text>
              <text class="reminder__desc">{{ item.desc }}</text>
            </view>
            <view class="check" :class="{ on: item.completed }" @tap="toggleReminder(idx)">
              <app-icon v-if="item.completed" name="check" :size="28" color="#fff" />
            </view>
          </view>
        </app-card>
      </view>

      <!-- 生活习惯建议 -->
      <view class="section">
        <section-header title="生活习惯建议" icon="activity" />
        <app-card padding="none">
          <view class="habit" v-for="(habit, idx) in habits" :key="idx" :class="{ 'habit--last': idx === habits.length - 1 }">
            <view class="habit__header" hover-class="row--press" @tap="toggleHabit(idx)">
              <view class="habit__icon"><app-icon :name="reminderIcon(habit.title)" :size="38" color="var(--c-accent)" /></view>
              <text class="habit__title">{{ habit.title }}</text>
              <app-icon :name="habit.expanded ? 'chevron-up' : 'chevron-down'" :size="30" color="var(--c-ink-3)" />
            </view>
            <view v-if="habit.expanded" class="habit__body">
              <text class="habit__desc">{{ habit.desc }}</text>
              <view class="tips">
                <view class="tip" v-for="(tip, tipIdx) in habit.tips" :key="tipIdx">
                  <view class="tip__dot" />
                  <text class="tip__text">{{ tip }}</text>
                </view>
              </view>
              <view class="habit__actions">
                <app-button type="soft" size="sm" icon="bell" @click="setReminder(habit)">设为提醒</app-button>
                <app-button type="secondary" size="sm" icon="check" @click="markCompleted(habit)">标记完成</app-button>
              </view>
            </view>
          </view>
        </app-card>
      </view>

      <!-- 健康数据记录 -->
      <view class="section">
        <section-header title="健康数据记录" icon="heart-pulse" />
        <view class="data-grid">
          <app-card v-for="(data, idx) in healthData" :key="idx" padding="md" class="data-item">
            <view class="data-item__top">
              <view class="data-item__icon"><app-icon :name="dataIcon(data.title)" :size="36" color="var(--c-primary)" /></view>
              <view class="data-item__rec" hover-class="row--press" @tap="recordData(data)">
                <app-icon name="plus" :size="28" color="var(--c-primary)" />
              </view>
            </view>
            <text class="data-item__value u-num">{{ data.value }}</text>
            <text class="data-item__title">{{ data.title }}</text>
          </app-card>
        </view>
      </view>

      <!-- 健康知识 -->
      <view class="section">
        <section-header title="健康知识" icon="book" />
        <view class="knowledge-list">
          <app-card v-for="(item, idx) in knowledge" :key="idx" padding="md" clickable class="knowledge" @click="showDetail(item)">
            <view class="knowledge__icon"><app-icon :name="knowledgeIcon(item.title)" :size="40" color="var(--c-accent)" /></view>
            <view class="knowledge__content">
              <text class="knowledge__title">{{ item.title }}</text>
              <text class="knowledge__desc">{{ item.desc }}</text>
            </view>
            <app-icon name="chevron-right" :size="32" color="var(--c-ink-3)" />
          </app-card>
        </view>
      </view>
    </view>

    <app-tabbar />
  </view>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { healthApi } from '@/api'
import { checkLoginStatus } from '@/utils/auth'
import { logger } from '@/utils/logger'

const todayReminders = ref<any[]>([
  { id: '', title: '喝水提醒', desc: '今天已喝 6 杯水，还需 2 杯', completed: false },
  { id: '', title: '运动提醒', desc: '建议进行 30 分钟有氧运动', completed: false },
  { id: '', title: '睡眠提醒', desc: '建议 23:00 前入睡', completed: false },
  { id: '', title: '饮食提醒', desc: '记得吃水果补充维生素', completed: false },
])

const habits = ref<any[]>([
  { id: '', title: '充足饮水', desc: '每天至少喝 8 杯水，保持身体水分平衡', tips: ['起床后喝一杯温水', '餐前 30 分钟喝水', '运动后及时补充水分', '睡前 2 小时减少饮水'], expanded: false },
  { id: '', title: '规律运动', desc: '每周至少 150 分钟中等强度运动', tips: ['每天步行 10000 步', '每周 3-4 次有氧运动', '结合力量训练', '运动前充分热身'], expanded: false },
  { id: '', title: '优质睡眠', desc: '保证 7-9 小时高质量睡眠', tips: ['固定作息时间', '睡前 1 小时避免电子设备', '保持卧室安静黑暗', '避免睡前大量进食'], expanded: false },
  { id: '', title: '均衡饮食', desc: '多样化饮食，控制盐糖摄入', tips: ['多吃蔬菜水果', '选择全谷物', '适量优质蛋白', '减少加工食品'], expanded: false },
])

const healthData = ref<any[]>([
  { title: '血压', value: '120/80 mmHg' },
  { title: '心率', value: '72 bpm' },
  { title: '体重', value: '65 kg' },
  { title: '体温', value: '36.5 °C' },
])

const knowledge = ref<any[]>([
  { id: '', title: '心血管健康', desc: '了解心脏保护知识' },
  { id: '', title: '大脑保健', desc: '预防认知衰退的方法' },
  { id: '', title: '骨骼健康', desc: '骨质疏松预防指南' },
  { id: '', title: '眼部护理', desc: '保护视力的日常习惯' },
])

// 标题关键词 → 图标
function reminderIcon(title = '') {
  if (title.includes('水')) return 'droplet'
  if (title.includes('运动') || title.includes('锻炼')) return 'activity'
  if (title.includes('睡')) return 'moon'
  if (title.includes('食') || title.includes('饮食')) return 'utensils'
  return 'bell'
}
function dataIcon(title = '') {
  if (title.includes('血压')) return 'activity'
  if (title.includes('心率')) return 'heart-pulse'
  if (title.includes('体重')) return 'weight'
  if (title.includes('体温')) return 'thermometer'
  if (title.includes('血糖')) return 'droplet'
  return 'activity'
}
function knowledgeIcon(title = '') {
  if (title.includes('心') || title.includes('血管')) return 'heart-pulse'
  if (title.includes('脑')) return 'brain'
  if (title.includes('骨')) return 'bone'
  if (title.includes('眼') || title.includes('视')) return 'eye'
  if (title.includes('血压')) return 'activity'
  if (title.includes('饮食') || title.includes('营养')) return 'utensils'
  return 'book'
}

async function loadReminders() {
  try {
    const response = await healthApi.getReminders()
    if (response.code === 200) {
      todayReminders.value = response.data.reminders.map((item: any) => ({
        id: item.id,
        title: item.title,
        desc: item.description,
        completed: item.completed,
      }))
    }
  } catch (error) {
    logger.error('加载健康提醒失败:', error)
  }
}

async function loadHabits() {
  try {
    const response = await healthApi.getHabits()
    if (response.code === 200) {
      habits.value = response.data.habits.map((item: any) => ({
        id: item.id,
        title: item.title,
        desc: item.description,
        tips: item.tips,
        expanded: false,
      }))
    }
  } catch (error) {
    logger.error('加载生活习惯建议失败:', error)
  }
}

async function loadKnowledge() {
  try {
    const response = await healthApi.getKnowledge()
    if (response.code === 200) {
      knowledge.value = response.data.list.map((item: any) => ({
        id: item.id,
        title: item.title,
        desc: item.description,
        description: item.description,
        category: item.category,
        content: item.content,
        tags: item.tags,
        readTime: item.readTime,
        difficulty: item.difficulty,
      }))
    }
  } catch (error) {
    logger.error('加载健康知识失败:', error)
  }
}

async function loadHealthDataHistory() {
  const userId = uni.getStorageSync('userId')
  if (!userId || userId === 'test-user-001') return
  try {
    const response = await healthApi.getDataHistory({ limit: 10 })
    if (response.code === 200 && response.data && response.data.list) {
      const dataMap: Record<string, any> = {}
      response.data.list.forEach((item: any) => {
        if (!dataMap[item.type] || new Date(item.recordedAt) > new Date(dataMap[item.type].recordedAt)) {
          dataMap[item.type] = item
        }
      })
      healthData.value.forEach((data) => {
        const type = data.title.toLowerCase().replace(/\s+/g, '_')
        if (dataMap[type]) {
          data.value = dataMap[type].value + (dataMap[type].unit ? ' ' + dataMap[type].unit : '')
        }
      })
    }
  } catch (error) {
    logger.error('加载健康数据历史失败:', error)
  }
}

onMounted(() => {
  const isLoggedIn = checkLoginStatus()
  if (!isLoggedIn) {
    uni.showToast({ title: '请先登录', icon: 'none' })
    setTimeout(() => uni.navigateTo({ url: '/pages/login/index' }), 1500)
    return
  }

  const userId = uni.getStorageSync('userId')
  if (userId === 'test-user-001') {
    loadTestData()
    healthData.value.forEach((data) => {
      const saved = uni.getStorageSync(`health_data_${data.title}`)
      if (saved && saved.value) data.value = saved.value + (saved.unit ? ' ' + saved.unit : '')
    })
    return
  }

  loadReminders()
  loadHabits()
  loadKnowledge()
  loadHealthDataHistory()
})

function loadTestData() {
  todayReminders.value = [
    { id: 'reminder_001', title: '喝水提醒', desc: '今天已喝 6 杯水，还需 2 杯', completed: false },
    { id: 'reminder_002', title: '运动提醒', desc: '建议进行 30 分钟有氧运动', completed: false },
    { id: 'reminder_003', title: '睡眠提醒', desc: '建议 23:00 前入睡', completed: false },
  ]
  habits.value = [
    {
      id: 'habit_001',
      title: '充足饮水',
      desc: '每天至少喝 8 杯水，保持身体水分平衡',
      tips: ['起床后喝一杯温水', '餐前 30 分钟喝水', '运动后及时补充水分', '睡前 2 小时减少饮水'],
      expanded: false,
    },
    {
      id: 'habit_002',
      title: '规律运动',
      desc: '每周至少 150 分钟中等强度运动',
      tips: ['每天步行 10000 步', '每周 3-4 次有氧运动', '结合力量训练'],
      expanded: false,
    },
  ]
  knowledge.value = [
    {
      id: 'knowledge_001',
      title: '心血管健康基础知识',
      desc: '了解心脏和血管的基本结构和功能',
      description: '了解心脏和血管的基本结构和功能',
      category: '心血管',
      content:
        '心血管系统由心脏和血管组成，负责血液循环和氧气输送。保持心血管健康对于整体健康至关重要。\n\n心脏是一个强健的肌肉器官，每天跳动约10万次，将血液泵送到全身各个部位。\n\n保持心血管健康的关键：\n• 均衡饮食，减少饱和脂肪和盐的摄入\n• 定期进行有氧运动\n• 戒烟限酒\n• 控制体重和血压\n• 管理压力和睡眠',
      tags: ['心脏', '血管', '健康', '预防'],
      readTime: '5分钟',
      difficulty: '初级',
    },
    {
      id: 'knowledge_002',
      title: '高血压的预防与管理',
      desc: '了解高血压的危害和预防措施',
      description: '了解高血压的危害和预防措施',
      category: '血压管理',
      content:
        '高血压被称为"沉默的杀手"，通常没有明显症状，但会严重损害心脏、大脑、肾脏等重要器官。\n\n正常血压：收缩压 < 120 mmHg，舒张压 < 80 mmHg。\n\n预防措施：\n• 低盐饮食（每日 < 6 克）\n• 多吃蔬菜水果\n• 限制饮酒\n• 保持健康体重\n• 定期监测血压',
      tags: ['高血压', '预防', '健康管理'],
      readTime: '8分钟',
      difficulty: '中级',
    },
    {
      id: 'knowledge_003',
      title: '健康饮食指南',
      desc: '掌握健康饮食的基本原则',
      description: '掌握健康饮食的基本原则',
      category: '营养健康',
      content:
        '健康饮食是预防心血管疾病的重要基石：\n\n1. 均衡营养\n• 碳水 50-60%，蛋白 15-20%，脂肪 20-30%\n\n2. 多吃蔬菜水果，每天至少 5 份\n\n3. 选择健康脂肪：橄榄油、坚果、鱼类\n\n4. 控制盐分：每日 < 6 克\n\n5. 适量饮水：每天 1500-2000 毫升',
      tags: ['饮食', '营养', '健康'],
      readTime: '6分钟',
      difficulty: '初级',
    },
  ]
}

async function toggleReminder(idx: number) {
  const reminder = todayReminders.value[idx]
  const userId = uni.getStorageSync('userId')
  if (userId === 'test-user-001') {
    reminder.completed = !reminder.completed
    uni.showToast({ title: reminder.completed ? '已完成' : '已取消', icon: 'none' })
    return
  }
  try {
    const response = await healthApi.updateReminder(reminder.id, { completed: !reminder.completed })
    if (response.code === 200) {
      reminder.completed = !reminder.completed
      uni.showToast({ title: reminder.completed ? '已完成' : '已取消', icon: 'none' })
    }
  } catch (error) {
    logger.error('更新提醒状态失败:', error)
    uni.showToast({ title: '操作失败', icon: 'none' })
  }
}

function toggleHabit(idx: number) {
  habits.value[idx].expanded = !habits.value[idx].expanded
}
function setReminder(habit: any) {
  uni.showToast({ title: `已设置${habit.title}提醒`, icon: 'none' })
}
function markCompleted(habit: any) {
  uni.showToast({ title: `已标记${habit.title}完成`, icon: 'none' })
}

async function recordData(data: any) {
  const userId = uni.getStorageSync('userId')
  const token = uni.getStorageSync('token')
  if (!userId || !token) {
    uni.showToast({ title: '请先登录', icon: 'none' })
    setTimeout(() => uni.navigateTo({ url: '/pages/login/index' }), 1500)
    return
  }

  const apply = (content: string) => {
    const unitMatch = String(data.value).match(/\s+(\S+)$/)
    const unit = unitMatch ? unitMatch[1] : ''
    data.value = content + (unit ? ' ' + unit : '')
    return unit
  }

  if (userId === 'test-user-001') {
    uni.showModal({
      title: `记录${data.title}`,
      content: '请输入数值',
      editable: true,
      placeholderText: String(data.value) || '请输入数值',
      success: (res) => {
        if (res.confirm && res.content) {
          const unit = apply(res.content)
          uni.setStorageSync(`health_data_${data.title}`, {
            type: data.title.toLowerCase().replace(' ', '_'),
            value: res.content,
            unit,
            recordedAt: new Date().toISOString(),
            notes: '手动记录',
          })
          uni.showToast({ title: '记录成功', icon: 'success' })
        }
      },
    })
    return
  }

  uni.showModal({
    title: `记录${data.title}`,
    content: '请输入数值',
    editable: true,
    placeholderText: String(data.value) || '请输入数值',
    success: async (res) => {
      if (res.confirm && res.content) {
        try {
          const unitMatch = String(data.value).match(/\s+(\S+)$/)
          const unit = unitMatch ? unitMatch[1] : ''
          const response = await healthApi.recordData({
            type: data.title.toLowerCase().replace(/\s+/g, '_'),
            value: res.content,
            unit,
            recordedAt: new Date().toISOString(),
            notes: '手动记录',
          })
          if (response.code === 200) {
            data.value = res.content + (unit ? ' ' + unit : '')
            uni.showToast({ title: '记录成功', icon: 'success' })
          } else {
            throw new Error(response.message || '记录失败')
          }
        } catch (error: any) {
          logger.error('记录健康数据失败:', error)
          uni.showToast({ title: error?.message || '记录失败，请稍后重试', icon: 'none' })
        }
      }
    },
  })
}

function showDetail(item: any) {
  const knowledgeData = encodeURIComponent(JSON.stringify(item))
  uni.navigateTo({ url: `/pages/knowledge-detail/index?knowledgeData=${knowledgeData}` })
}
</script>

<style scoped lang="scss">
.page {
  min-height: 100vh;
  background: var(--c-bg);
}
.content-wrapper {
  padding: $space-3 $space-4 200rpx;
}

/* 头部 */
.hero {
  position: relative;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: $space-5;
  border-radius: $radius-xl;
  background: linear-gradient(140deg, #16b3a4, var(--c-primary));
  box-shadow: var(--shadow-primary);
}
.hero__deco {
  position: absolute;
  top: -140rpx;
  right: -100rpx;
  width: 360rpx;
  height: 360rpx;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(255, 255, 255, 0.22), transparent 65%);
}
.hero__text {
  position: relative;
}
.hero__title {
  display: block;
  font-size: $fs-2xl;
  font-weight: $fw-bold;
  color: #fff;
}
.hero__sub {
  display: block;
  font-size: $fs-sm;
  color: rgba(255, 255, 255, 0.9);
  margin-top: 4rpx;
}
.hero__badge {
  position: relative;
  width: 100rpx;
  height: 100rpx;
  border-radius: $radius-lg;
  background: rgba(255, 255, 255, 0.18);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.section {
  margin-top: $space-5;
}
.row--press {
  background: var(--c-surface-2);
}

/* 提醒 */
.reminder {
  display: flex;
  align-items: center;
  gap: $space-2;
  padding: $space-3;
  border-bottom: 2rpx solid var(--c-hairline);
}
.reminder--last {
  border-bottom: none;
}
.reminder__icon {
  width: 72rpx;
  height: 72rpx;
  border-radius: $radius-md;
  background: var(--c-primary-soft);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.reminder__content {
  flex: 1;
  min-width: 0;
}
.reminder__title {
  display: block;
  font-size: $fs-base;
  font-weight: $fw-semibold;
  color: var(--c-ink);
}
.reminder__desc {
  display: block;
  font-size: $fs-xs;
  color: var(--c-ink-3);
  margin-top: 2rpx;
}
.check {
  width: 56rpx;
  height: 56rpx;
  border-radius: 50%;
  border: 2rpx solid var(--c-hairline-strong);
  background: var(--c-surface);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  transition: all var(--dur) var(--ease);
}
.check.on {
  background: var(--c-primary);
  border-color: var(--c-primary);
}

/* 习惯 */
.habit {
  border-bottom: 2rpx solid var(--c-hairline);
}
.habit--last {
  border-bottom: none;
}
.habit__header {
  display: flex;
  align-items: center;
  gap: $space-2;
  padding: $space-3;
}
.habit__icon {
  width: 72rpx;
  height: 72rpx;
  border-radius: $radius-md;
  background: var(--c-accent-soft);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.habit__title {
  flex: 1;
  font-size: $fs-base;
  font-weight: $fw-semibold;
  color: var(--c-ink);
}
.habit__body {
  padding: 0 $space-3 $space-3 calc(#{$space-3} + 72rpx + #{$space-2});
}
.habit__desc {
  display: block;
  font-size: $fs-sm;
  color: var(--c-ink-2);
  margin-bottom: $space-2;
  line-height: 1.6;
}
.tips {
  margin-bottom: $space-3;
}
.tip {
  display: flex;
  align-items: center;
  gap: $space-2;
  padding: 6rpx 0;
}
.tip__dot {
  width: 10rpx;
  height: 10rpx;
  border-radius: 50%;
  background: var(--c-accent);
  flex-shrink: 0;
}
.tip__text {
  font-size: $fs-sm;
  color: var(--c-ink-2);
}
.habit__actions {
  display: flex;
  gap: $space-2;
}

/* 数据网格 */
.data-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: $space-3;
}
.data-item__top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: $space-2;
}
.data-item__icon {
  width: 64rpx;
  height: 64rpx;
  border-radius: $radius-md;
  background: var(--c-primary-soft);
  display: flex;
  align-items: center;
  justify-content: center;
}
.data-item__rec {
  width: 52rpx;
  height: 52rpx;
  border-radius: 50%;
  background: var(--c-primary-soft);
  display: flex;
  align-items: center;
  justify-content: center;
}
.data-item__value {
  display: block;
  font-size: $fs-lg;
  font-weight: $fw-bold;
  color: var(--c-ink);
}
.data-item__title {
  display: block;
  font-size: $fs-xs;
  color: var(--c-ink-3);
  margin-top: 4rpx;
}

/* 知识 */
.knowledge-list {
  display: flex;
  flex-direction: column;
  gap: $space-2;
}
.knowledge {
  display: flex;
  align-items: center;
  gap: $space-2;
}
.knowledge__icon {
  width: 80rpx;
  height: 80rpx;
  border-radius: $radius-md;
  background: var(--c-accent-soft);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.knowledge__content {
  flex: 1;
  min-width: 0;
}
.knowledge__title {
  display: block;
  font-size: $fs-base;
  font-weight: $fw-semibold;
  color: var(--c-ink);
}
.knowledge__desc {
  display: block;
  font-size: $fs-xs;
  color: var(--c-ink-3);
  margin-top: 2rpx;
}
</style>
