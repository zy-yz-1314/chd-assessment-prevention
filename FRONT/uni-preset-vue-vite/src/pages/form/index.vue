<template>
  <view class="page">
    <view class="content-wrapper">
      <!-- 头部 -->
      <view class="hero">
        <view class="hero__deco" />
        <text class="hero__title">冠心病风险评估问卷</text>
        <text class="hero__sub">基于临床研究的综合评估体系，请按实际情况填写</text>
        <view class="hero__person" v-if="predictionData">
          <app-icon name="user" :size="28" color="#fff" />
          <text>{{ predictionData.name || '本人' }} · {{ gender }} · {{ age || '—' }} 岁</text>
        </view>
      </view>

      <!-- 基本信息 -->
      <view class="section">
        <section-header title="基本信息" icon="user" />
        <app-card padding="lg" class="group">
          <view class="q-block">
            <text class="q-label">性别 <text class="req">*</text></text>
            <app-segmented v-model="gender" :options="['男', '女']" />
          </view>
          <app-field label="年龄" icon="calendar" required>
            <input type="number" v-model.number="age" placeholder="20-85" placeholder-class="ph" />
          </app-field>
          <app-field label="民族" icon="user">
            <picker mode="selector" :range="races" @change="race = races[$event.detail.value]">
              <view class="picker-val" :class="{ placeholder: !race }">{{ race || '请选择' }}</view>
            </picker>
            <template #suffix><app-icon name="chevron-down" :size="30" color="var(--c-ink-3)" /></template>
          </app-field>
          <view class="q-block">
            <text class="q-label">婚姻</text>
            <app-segmented v-model="marital" :options="['未婚', '已婚', '其他']" />
          </view>
          <app-field label="教育" icon="book">
            <picker mode="selector" :range="edus" @change="edu = edus[$event.detail.value]">
              <view class="picker-val" :class="{ placeholder: !edu }">{{ edu || '请选择' }}</view>
            </picker>
            <template #suffix><app-icon name="chevron-down" :size="30" color="var(--c-ink-3)" /></template>
          </app-field>
          <app-field label="收入" icon="briefcase">
            <picker mode="selector" :range="incomes" @change="income = incomes[$event.detail.value]">
              <view class="picker-val" :class="{ placeholder: !income }">{{ income || '请选择' }}</view>
            </picker>
            <template #suffix><app-icon name="chevron-down" :size="30" color="var(--c-ink-3)" /></template>
          </app-field>
          <app-field label="子女数量" icon="user">
            <input type="number" v-model.number="children" placeholder="家里有几个孩子" placeholder-class="ph" />
          </app-field>
          <view class="q-row">
            <text class="q-row__label">是否租房</text>
            <switch :checked="rent" color="#1f6feb" @change="rent = $event.detail.value" />
          </view>
        </app-card>
      </view>

      <!-- 性别特有 -->
      <view class="section" v-if="isMale">
        <section-header title="男性健康评估" icon="user" />
        <app-card padding="lg" class="group">
          <view class="q-block"><text class="q-label">前列腺健康</text><app-segmented v-model="prostateHealth" :options="['正常', '异常', '未检查']" /></view>
          <view class="q-block"><text class="q-label">睾酮水平</text><app-segmented v-model="testosterone" :options="['正常', '偏低', '未检查']" /></view>
          <view class="q-block"><text class="q-label">职业压力</text><app-segmented v-model="workStress" :options="['低', '中', '高']" /></view>
        </app-card>
      </view>
      <view class="section" v-else>
        <section-header title="女性健康评估" icon="user" />
        <app-card padding="lg" class="group">
          <view class="q-block"><text class="q-label">月经周期</text><app-segmented v-model="menstrualCycle" :options="['规律', '不规律', '已绝经']" /></view>
          <view class="q-block"><text class="q-label">怀孕史</text><app-segmented v-model="pregnancyHistory" :options="['无', '有']" /></view>
          <view class="q-block"><text class="q-label">哺乳史</text><app-segmented v-model="breastfeeding" :options="['无', '有']" /></view>
          <view class="q-block"><text class="q-label">激素水平</text><app-segmented v-model="hormoneLevel" :options="['正常', '异常', '未检查']" /></view>
        </app-card>
      </view>

      <!-- 高血压相关 -->
      <view class="section">
        <section-header title="高血压相关" icon="activity" />
        <app-card padding="lg" class="group">
          <view class="q-row"><text class="q-row__label">被告知患高血压</text><switch :checked="hx.told" color="#1f6feb" @change="hx.told = $event.detail.value" /></view>
          <view class="q-row"><text class="q-row__label">妊娠高血压</text><switch :checked="hx.gest" color="#1f6feb" @change="hx.gest = $event.detail.value" /></view>
          <view class="q-row"><text class="q-row__label">前期高血压</text><switch :checked="hx.pre" color="#1f6feb" @change="hx.pre = $event.detail.value" /></view>
          <view class="q-row"><text class="q-row__label">服用降压药</text><switch :checked="hx.med" color="#1f6feb" @change="hx.med = $event.detail.value" /></view>
        </app-card>
      </view>

      <!-- 其他慢性病 -->
      <view class="section">
        <section-header title="其他慢性病" icon="pill" />
        <app-card padding="lg" class="group">
          <view class="q-row"><text class="q-row__label">高脂血症</text><switch :checked="oth.hlp" color="#1f6feb" @change="oth.hlp = $event.detail.value" /></view>
          <view class="q-row"><text class="q-row__label">糖尿病</text><switch :checked="oth.dm" color="#1f6feb" @change="oth.dm = $event.detail.value" /></view>
          <view class="q-row"><text class="q-row__label">糖前期</text><switch :checked="oth.dmPre" color="#1f6feb" @change="oth.dmPre = $event.detail.value" /></view>
        </app-card>
      </view>

      <!-- 健康行为评估 -->
      <view class="section">
        <section-header title="健康行为评估" icon="heart-pulse" />
        <app-card padding="lg" class="group">
          <app-field label="饮食类型" icon="utensils">
            <picker mode="selector" :range="dietTypes" @change="dietType = dietTypes[$event.detail.value]">
              <view class="picker-val" :class="{ placeholder: !dietType }">{{ dietType || '请选择' }}</view>
            </picker>
            <template #suffix><app-icon name="chevron-down" :size="30" color="var(--c-ink-3)" /></template>
          </app-field>

          <view class="q-block">
            <text class="q-label">常吃食物（可多选）</text>
            <view class="chips">
              <view
                v-for="(food, idx) in foodOptions"
                :key="idx"
                class="chip"
                :class="{ on: food.checked }"
                @tap="food.checked = !food.checked"
              >
                <app-icon v-if="food.checked" name="check" :size="24" color="var(--c-primary)" />
                <text>{{ food.name }}</text>
              </view>
            </view>
          </view>

          <app-field label="运动强度" icon="activity">
            <picker mode="selector" :range="exerciseLevels" @change="exercise = exerciseLevels[$event.detail.value]">
              <view class="picker-val" :class="{ placeholder: !exercise }">{{ exercise || '请选择' }}</view>
            </picker>
            <template #suffix><app-icon name="chevron-down" :size="30" color="var(--c-ink-3)" /></template>
          </app-field>
          <app-field label="运动频率" icon="refresh">
            <picker mode="selector" :range="exerciseFreqs" @change="exerciseFreq = exerciseFreqs[$event.detail.value]">
              <view class="picker-val" :class="{ placeholder: !exerciseFreq }">{{ exerciseFreq || '请选择' }}</view>
            </picker>
            <template #suffix><app-icon name="chevron-down" :size="30" color="var(--c-ink-3)" /></template>
          </app-field>

          <view class="q-block"><text class="q-label">睡眠质量</text><app-segmented v-model="sleep" :options="['良好', '一般', '较差']" /></view>

          <app-field label="职业类型" icon="briefcase">
            <picker mode="selector" :range="occupationTypes" @change="occupation = occupationTypes[$event.detail.value]">
              <view class="picker-val" :class="{ placeholder: !occupation }">{{ occupation || '请选择' }}</view>
            </picker>
            <template #suffix><app-icon name="chevron-down" :size="30" color="var(--c-ink-3)" /></template>
          </app-field>
          <app-field label="工作时长" icon="clock">
            <picker mode="selector" :range="workHoursOptions" @change="workHours = workHoursOptions[$event.detail.value]">
              <view class="picker-val" :class="{ placeholder: !workHours }">{{ workHours || '请选择' }}</view>
            </picker>
            <template #suffix><app-icon name="chevron-down" :size="30" color="var(--c-ink-3)" /></template>
          </app-field>

          <view class="q-block">
            <text class="q-label">吸烟习惯</text>
            <app-segmented v-model="smokingHabit" :options="smokingHabitOptions" />
          </view>
          <view class="q-block">
            <text class="q-label">饮酒频率</text>
            <app-segmented v-model="drinkingFreq" :options="drinkingFreqOptions" />
          </view>
          <view class="q-block">
            <text class="q-label">工作压力</text>
            <app-segmented v-model="workStressLevel" :options="workStressOptions" />
          </view>
          <view class="q-block">
            <text class="q-label">体型状态</text>
            <app-segmented v-model="weightStatus" :options="['偏瘦', '正常', '超重', '肥胖']" />
          </view>
        </app-card>
      </view>

      <!-- 吸烟详细 -->
      <view class="section" v-if="smokingHabit === '一直在吸烟'">
        <section-header title="吸烟详细情况" icon="cigarette" />
        <app-card padding="lg" class="group">
          <view class="q-block"><text class="q-label">累计吸烟年限</text><app-segmented v-model="smokingYears" :options="['1年内', '1-5年', '6-10年', '10年以上']" /></view>
          <view class="q-block"><text class="q-label">每天吸烟量</text><app-segmented v-model="dailySmoking" :options="dailySmokingOptions" /></view>
        </app-card>
      </view>

      <!-- 压力 -->
      <view class="section">
        <section-header title="精神压力" icon="brain" />
        <app-card padding="lg" class="group">
          <view class="q-block">
            <text class="q-label">是否经常感到紧张、焦虑或压力较大</text>
            <app-segmented v-model="anxietyLevel" :options="['从不或偶尔', '有时', '经常', '总是']" />
          </view>
        </app-card>
      </view>
    </view>

    <!-- 固定提交栏 -->
    <view class="submit-bar">
      <app-button type="primary" size="lg" block :loading="submitting" :disabled="!canSubmit" @click="submit">提交问卷</app-button>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { questionnaireApi } from '@/api'
import { checkLoginStatus } from '@/utils/auth'
import { logger } from '@/utils/logger'

const predictionData = ref<any>(null)
const isMale = ref(true)
const submitting = ref(false)

const age = ref<number | null>(null)
const race = ref('')
const gender = ref<'男' | '女'>('男')
const marital = ref<'未婚' | '已婚' | '其他'>('未婚')
const edu = ref('')
const income = ref('')
const children = ref<number | null>(null)
const rent = ref(false)

const prostateHealth = ref('')
const testosterone = ref('')
const workStress = ref('')
const menstrualCycle = ref('')
const pregnancyHistory = ref('')
const breastfeeding = ref('')
const hormoneLevel = ref('')

const hx = reactive({ told: false, gest: false, pre: false, med: false })
const oth = reactive({ hlp: false, dm: false, dmPre: false })
const smoke = ref<'从不' | '已戒' | '偶尔' | '每天'>('从不')
const drink30d = ref(false)
const drinkHeavy = ref(false)
const drinkBinge = ref(false)

const dietType = ref('')
const foodOptions = ref([
  { name: '肉类（瘦肉、禽类）', checked: false },
  { name: '脂肪类（内脏、肥肉）', checked: false },
  { name: '豆制品', checked: false },
  { name: '鱼类', checked: false },
  { name: '蛋类', checked: false },
  { name: '蔬菜', checked: false },
  { name: '奶类', checked: false },
  { name: '甜食', checked: false },
  { name: '水果', checked: false },
])

const exercise = ref('')
const exerciseFreq = ref('')
const sleep = ref('')
const occupation = ref('')
const workHours = ref('')
const smokingHabit = ref('')
const smokingYears = ref('')
const dailySmoking = ref('')
const drinkingFreq = ref('')
const workStressLevel = ref('')
const weightStatus = ref('')
const anxietyLevel = ref('')

const races = ['汉族', '回族', '藏族', '维吾尔族', '蒙古族', '其他']
const edus = ['高中及以下', '大专', '本科', '硕士', '博士及以上']
const incomes = ['< 5k / 月', '5k - 10k / 月', '10k - 20k / 月', '> 20k / 月']
const dietTypes = ['高盐、高脂肪', '低盐、低脂肪', '中等', '其他']
const exerciseLevels = ['低强度', '中等强度', '高强度']
const exerciseFreqs = ['每天', '每周', '每月', '很少']
const occupationTypes = ['体力劳动为主', '脑力劳动为主', '其他（学生或退休）']
const workHoursOptions = ['40小时以下', '41-50小时', '51-60小时', '60小时以上']

const smokingHabitOptions = [
  { label: '不吸', value: '从来不吸烟' },
  { label: '已戒', value: '过去吸现在已戒' },
  { label: '在吸', value: '一直在吸烟' },
]
const drinkingFreqOptions = [
  { label: '从不', value: '从不' },
  { label: '偶尔', value: '每月小于5次' },
  { label: '经常', value: '每周2次以上' },
]
const workStressOptions = [
  { label: '无', value: '不大' },
  { label: '轻微', value: '较大' },
  { label: '中度', value: '很大' },
  { label: '严重', value: '非常大' },
]
const dailySmokingOptions = [
  { label: '偶尔', value: '偶尔' },
  { label: '5-10支', value: '5-10支' },
  { label: '11-20支', value: '11-20支' },
  { label: '20+支', value: '20支以上' },
]

const canSubmit = computed(() => !!age.value && !!gender.value)

onMounted(() => {
  const isLoggedIn = checkLoginStatus()
  if (!isLoggedIn) {
    uni.showToast({ title: '请先登录', icon: 'none' })
    setTimeout(() => uni.navigateTo({ url: '/pages/login/index' }), 1500)
    return
  }
  const data = uni.getStorageSync('predictionData')
  if (!data) {
    uni.showToast({ title: '请先填写基本信息', icon: 'none' })
    setTimeout(() => uni.switchTab({ url: '/pages/home/index' }), 1500)
    return
  }
  predictionData.value = data
  isMale.value = data.gender === '男'
  if (data.age) age.value = data.age
  if (data.gender) gender.value = data.gender
})

// 测试用户的演示评分：根据答案给出可解释的分数（替代随机数）
function computeMockScore() {
  let s = 12
  if (smokingHabit.value === '一直在吸烟') s += 22
  else if (smokingHabit.value === '过去吸现在已戒') s += 8
  if (weightStatus.value === '超重') s += 12
  else if (weightStatus.value === '肥胖') s += 20
  if (sleep.value === '较差') s += 10
  else if (sleep.value === '一般') s += 4
  if (anxietyLevel.value === '经常') s += 10
  else if (anxietyLevel.value === '总是') s += 16
  if (hx.told) s += 12
  if (oth.dm) s += 12
  if (oth.hlp) s += 8
  if ((age.value || 0) >= 60) s += 12
  else if ((age.value || 0) >= 45) s += 6
  if (exercise.value === '低强度' || exerciseFreq.value === '很少') s += 6
  return Math.max(0, Math.min(100, s))
}
function levelFromScore(s: number) {
  if (s < 30) return '低风险'
  if (s < 60) return '中等风险'
  if (s < 80) return '高风险'
  return '极高风险'
}

async function submit() {
  if (!canSubmit.value) {
    uni.showToast({ title: '请完善必填项（年龄、性别）', icon: 'none' })
    return
  }
  const userId = uni.getStorageSync('userId')
  if (!userId) {
    uni.showToast({ title: '请先登录', icon: 'none' })
    setTimeout(() => uni.navigateTo({ url: '/pages/login/index' }), 1500)
    return
  }

  submitting.value = true

  // 测试用户：本地演示
  if (userId === 'test-user-001') {
    const score = computeMockScore()
    const mockResult = {
      questionnaireId: `q_${Date.now()}`,
      riskScore: score,
      riskLevel: levelFromScore(score),
      recommendations: [
        { category: '生活方式', title: '建议戒烟', description: '吸烟是心血管疾病的重要危险因素', priority: 'high' },
        { category: '运动', title: '规律运动', description: '每周至少 150 分钟中等强度运动', priority: 'medium' },
      ],
      submittedAt: Date.now(),
    }
    uni.setStorageSync('lastQuestionnaireResult', mockResult)
    uni.showToast({ title: '提交成功', icon: 'success' })
    setTimeout(() => {
      submitting.value = false
      uni.navigateTo({ url: '/pages/result/index' })
    }, 800)
    return
  }

  try {
    const data: any = {
      basicInfo: {
        name: predictionData.value?.name || '',
        age: predictionData.value?.age || age.value,
        gender: predictionData.value?.gender || gender.value,
        address: predictionData.value?.address || predictionData.value?.region || '',
        race: race.value,
        marital: marital.value,
        education: edu.value,
        income: income.value,
        children: children.value,
        rent: rent.value,
      },
      hypertension: { told: hx.told, gestational: hx.gest, prehypertension: hx.pre, medication: hx.med },
      otherConditions: { hyperlipidemia: oth.hlp, diabetes: oth.dm, prediabetes: oth.dmPre },
      lifestyle: { smoking: smoke.value, drink30days: drink30d.value, heavyDrinking: drinkHeavy.value, bingeDrinking: drinkBinge.value },
      diet: { type: dietType.value, foods: foodOptions.value.filter((f) => f.checked).map((f) => f.name) },
      exercise: { level: exercise.value, frequency: exerciseFreq.value },
      sleep: { quality: sleep.value },
      occupation: { type: occupation.value, workHours: workHours.value },
      smoking: { habit: smokingHabit.value, years: smokingYears.value, dailyAmount: dailySmoking.value },
      drinking: { frequency: drinkingFreq.value },
      stress: { workStress: workStressLevel.value, anxietyLevel: anxietyLevel.value },
      weight: { status: weightStatus.value },
      predictionType: predictionData.value?.type || 'self',
      targetInfo:
        predictionData.value?.type === 'other'
          ? { name: predictionData.value.name, relation: predictionData.value.relation || '', note: predictionData.value.note || '' }
          : undefined,
      ...(isMale.value
        ? { maleSpecific: { prostateHealth: prostateHealth.value, testosterone: testosterone.value, workStress: workStress.value } }
        : {
            femaleSpecific: {
              menstrualCycle: menstrualCycle.value,
              pregnancyHistory: pregnancyHistory.value,
              breastfeeding: breastfeeding.value,
              hormoneLevel: hormoneLevel.value,
            },
          }),
    }

    const response = await questionnaireApi.submit(data)
    if (response.code === 200) {
      uni.showToast({ title: '提交成功', icon: 'success' })
      uni.setStorageSync('lastQuestionnaireResult', {
        questionnaireId: response.data.questionnaireId,
        riskScore: response.data.riskScore,
        riskLevel: response.data.riskLevel,
        recommendations: response.data.recommendations,
        submittedAt: Date.now(),
      })
      setTimeout(() => {
        submitting.value = false
        uni.navigateTo({ url: '/pages/result/index' })
      }, 1500)
    } else {
      throw new Error(response.message || '提交失败')
    }
  } catch (error) {
    logger.error('问卷提交失败:', error)
    uni.showToast({ title: '提交失败，请重试', icon: 'none' })
    submitting.value = false
  }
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

.hero {
  position: relative;
  overflow: hidden;
  padding: $space-5;
  border-radius: $radius-xl;
  background: linear-gradient(140deg, var(--c-primary), #3f86f1);
  box-shadow: var(--shadow-primary);
}
.hero__deco {
  position: absolute;
  top: -130rpx;
  right: -90rpx;
  width: 340rpx;
  height: 340rpx;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(255, 255, 255, 0.22), transparent 65%);
}
.hero__title {
  position: relative;
  display: block;
  font-size: $fs-2xl;
  font-weight: $fw-bold;
  color: #fff;
}
.hero__sub {
  position: relative;
  display: block;
  font-size: $fs-sm;
  color: rgba(255, 255, 255, 0.9);
  margin-top: $space-1;
  line-height: 1.5;
}
.hero__person {
  position: relative;
  display: inline-flex;
  align-items: center;
  gap: 8rpx;
  margin-top: $space-3;
  height: 56rpx;
  padding: 0 $space-2;
  border-radius: $radius-pill;
  background: rgba(255, 255, 255, 0.18);
  color: #fff;
  font-size: $fs-xs;
}

.section {
  margin-top: $space-5;
}
.group {
  display: flex;
  flex-direction: column;
  gap: $space-3;
}
.q-block {
  display: flex;
  flex-direction: column;
  gap: $space-1;
}
.q-label {
  font-size: $fs-sm;
  font-weight: $fw-medium;
  color: var(--c-ink-2);
  padding-left: 4rpx;
  line-height: 1.5;
}
.req {
  color: var(--c-high);
}
.q-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  min-height: 72rpx;
}
.q-row__label {
  font-size: $fs-base;
  color: var(--c-ink);
  font-weight: $fw-medium;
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

.chips {
  display: flex;
  flex-wrap: wrap;
  gap: $space-2;
}
.chip {
  display: inline-flex;
  align-items: center;
  gap: 6rpx;
  height: 64rpx;
  padding: 0 $space-3;
  border-radius: $radius-pill;
  border: 2rpx solid var(--c-hairline);
  background: var(--c-surface);
  color: var(--c-ink-2);
  font-size: $fs-sm;
  transition: all var(--dur) var(--ease);
}
.chip.on {
  border-color: var(--c-primary);
  background: var(--c-primary-soft);
  color: var(--c-primary-ink);
  font-weight: $fw-medium;
}

/* 固定提交栏 */
.submit-bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 50;
  padding: $space-3 $space-4;
  padding-bottom: calc(env(safe-area-inset-bottom) + #{$space-3});
  background: var(--c-surface);
  border-top: 2rpx solid var(--c-hairline);
  box-shadow: 0 -6rpx 24rpx rgba(16, 30, 54, 0.06);
}
</style>
