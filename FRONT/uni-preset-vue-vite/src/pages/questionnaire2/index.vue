<template>
  <view class="page">
    <view class="content-wrapper">
      <view class="hero">
        <view class="hero__deco" />
        <text class="hero__title">详细指标评估</text>
        <text class="hero__sub">基于临床研究的关键指标，未知项可留空</text>
      </view>

      <!-- 基本信息确认 -->
      <view class="section">
        <section-header title="基本信息确认" icon="user" />
        <app-card padding="none">
          <view class="info"><text class="info__label">姓名</text><text class="info__value">{{ predictionData?.name || '未填写' }}</text></view>
          <view class="info"><text class="info__label">性别</text><text class="info__value">{{ predictionData?.gender || '未填写' }}</text></view>
          <view class="info"><text class="info__label">年龄</text><text class="info__value">{{ predictionData?.age || '未填写' }} 岁</text></view>
          <view class="info info--last"><text class="info__label">住址</text><text class="info__value">{{ predictionData?.address || predictionData?.region || '未填写' }}</text></view>
        </app-card>
      </view>

      <!-- 独立危险因素 -->
      <view class="section">
        <section-header title="独立危险因素" icon="alert-triangle" />
        <app-card padding="lg" class="group">
          <view class="q-block"><text class="q-label">高血压病史</text><app-segmented v-model="hypertension" :options="['是', '否']" /></view>
          <view class="q-block"><text class="q-label">糖尿病病史</text><app-segmented v-model="diabetes" :options="['是', '否']" /></view>
          <view class="q-block"><text class="q-label">高血压家族史</text><app-segmented v-model="familyHistoryHypertension" :options="['是', '否']" /></view>
        </app-card>
      </view>

      <!-- 实验室检查指标 -->
      <view class="section">
        <section-header title="实验室检查指标" icon="file-text" />
        <app-card padding="none">
          <view class="lab"><text class="lab__label">载脂蛋白 A1</text><input class="lab__input" type="number" v-model.number="apoA1" placeholder="—" /><text class="lab__unit">g/L</text></view>
          <view class="lab"><text class="lab__label">脂蛋白(a)</text><input class="lab__input" type="number" v-model.number="lpA" placeholder="—" /><text class="lab__unit">mg/dl</text></view>
          <view class="lab"><text class="lab__label">随机血糖</text><input class="lab__input" type="number" v-model.number="randomGlucose" placeholder="—" /><text class="lab__unit">mmol/L</text></view>
          <view class="lab"><text class="lab__label">天冬氨酸氨基转移酶</text><input class="lab__input" type="number" v-model.number="ast" placeholder="—" /><text class="lab__unit">U/L</text></view>
          <view class="lab lab--last"><text class="lab__label">超敏 C 反应蛋白</text><input class="lab__input" type="number" v-model.number="hsCrp" placeholder="—" /><text class="lab__unit">mg/L</text></view>
        </app-card>
      </view>

      <!-- 血脂相关 -->
      <view class="section">
        <section-header title="血脂相关指标" icon="bar-chart" />
        <app-card padding="none">
          <view class="lab"><text class="lab__label">总胆固醇</text><input class="lab__input" type="number" v-model.number="totalCholesterol" placeholder="—" /><text class="lab__unit">mmol/L</text></view>
          <view class="lab"><text class="lab__label">甘油三酯</text><input class="lab__input" type="number" v-model.number="triglycerides" placeholder="—" /><text class="lab__unit">mmol/L</text></view>
          <view class="lab"><text class="lab__label">高密度脂蛋白</text><input class="lab__input" type="number" v-model.number="hdlC" placeholder="—" /><text class="lab__unit">mmol/L</text></view>
          <view class="lab lab--last"><text class="lab__label">低密度脂蛋白</text><input class="lab__input" type="number" v-model.number="ldlC" placeholder="—" /><text class="lab__unit">mmol/L</text></view>
        </app-card>
      </view>

      <!-- 血压与血糖 -->
      <view class="section">
        <section-header title="血压与血糖" icon="activity" />
        <app-card padding="none">
          <view class="lab"><text class="lab__label">收缩压</text><input class="lab__input" type="number" v-model.number="systolicBloodPressure" placeholder="—" /><text class="lab__unit">mmHg</text></view>
          <view class="lab"><text class="lab__label">舒张压</text><input class="lab__input" type="number" v-model.number="diastolicBloodPressure" placeholder="—" /><text class="lab__unit">mmHg</text></view>
          <view class="lab"><text class="lab__label">空腹血糖</text><input class="lab__input" type="number" v-model.number="fastingGlucose" placeholder="—" /><text class="lab__unit">mmol/L</text></view>
          <view class="lab"><text class="lab__label">餐后 2 小时血糖</text><input class="lab__input" type="number" v-model.number="postprandialGlucose" placeholder="—" /><text class="lab__unit">mmol/L</text></view>
          <view class="lab lab--last"><text class="lab__label">糖化血红蛋白</text><input class="lab__input" type="number" v-model.number="hba1c" placeholder="—" /><text class="lab__unit">%</text></view>
        </app-card>
      </view>

      <!-- 其他重要指标 -->
      <view class="section">
        <section-header title="其他重要指标" icon="droplet" />
        <app-card padding="none">
          <view class="lab"><text class="lab__label">载脂蛋白 B</text><input class="lab__input" type="number" v-model.number="apoB" placeholder="—" /><text class="lab__unit">g/L</text></view>
          <view class="lab"><text class="lab__label">A1/B 比值</text><input class="lab__input" type="number" v-model.number="apoa1ApobRatio" placeholder="自动/手动" /><text class="lab__unit"></text></view>
          <view class="lab"><text class="lab__label">尿酸</text><input class="lab__input" type="number" v-model.number="uricAcid" placeholder="—" /><text class="lab__unit">µmol/L</text></view>
          <view class="lab"><text class="lab__label">同型半胱氨酸</text><input class="lab__input" type="number" v-model.number="homocysteine" placeholder="—" /><text class="lab__unit">µmol/L</text></view>
          <view class="lab lab--last"><text class="lab__label">纤维蛋白原</text><input class="lab__input" type="number" v-model.number="fibrinogen" placeholder="—" /><text class="lab__unit">g/L</text></view>
        </app-card>
      </view>

      <!-- 心肌损伤标志物 -->
      <view class="section">
        <section-header title="心肌损伤标志物" icon="heart-pulse" />
        <app-card padding="none">
          <view class="lab"><text class="lab__label">肌钙蛋白 T</text><input class="lab__input" type="number" v-model.number="troponinT" placeholder="—" /><text class="lab__unit">ng/mL</text></view>
          <view class="lab"><text class="lab__label">肌钙蛋白 I</text><input class="lab__input" type="number" v-model.number="troponinI" placeholder="—" /><text class="lab__unit">ng/mL</text></view>
          <view class="lab"><text class="lab__label">CK-MB</text><input class="lab__input" type="number" v-model.number="ckMb" placeholder="—" /><text class="lab__unit">U/L</text></view>
          <view class="lab lab--last"><text class="lab__label">CK-MB 百分比</text><input class="lab__input" type="number" v-model.number="ckMbPercentage" placeholder="—" /><text class="lab__unit">%</text></view>
        </app-card>
      </view>

      <!-- 心血管功能 + 血液 + 肾功能 -->
      <view class="section">
        <section-header title="功能与血液指标" icon="gauge" />
        <app-card padding="none">
          <view class="lab"><text class="lab__label">左心室射血分数</text><input class="lab__input" type="number" v-model.number="ejectionFraction" placeholder="—" /><text class="lab__unit">%</text></view>
          <view class="lab"><text class="lab__label">体重指数 BMI</text><input class="lab__input" type="number" v-model.number="bmi" placeholder="—" /><text class="lab__unit">kg/m²</text></view>
          <view class="lab"><text class="lab__label">红细胞计数</text><input class="lab__input" type="number" v-model.number="redBloodCells" placeholder="—" /><text class="lab__unit">×10¹²/L</text></view>
          <view class="lab"><text class="lab__label">白细胞计数</text><input class="lab__input" type="number" v-model.number="whiteBloodCells" placeholder="—" /><text class="lab__unit">×10⁹/L</text></view>
          <view class="lab"><text class="lab__label">肌酐</text><input class="lab__input" type="number" v-model.number="creatinine" placeholder="—" /><text class="lab__unit">µmol/L</text></view>
          <view class="lab lab--last"><text class="lab__label">肾小球滤过率</text><input class="lab__input" type="number" v-model.number="gfr" placeholder="—" /><text class="lab__unit">ml/min</text></view>
        </app-card>
      </view>

      <!-- 影像学检查 -->
      <view class="section">
        <section-header title="影像学检查" icon="search" />
        <app-card padding="lg" class="group">
          <app-field label="心电图结果"><input v-model="ecgResult" placeholder="请输入结果描述" placeholder-class="ph" /></app-field>
          <app-field label="冠脉 CTA / 造影结果"><input v-model="coronaryImagingResult" placeholder="请输入结果描述" placeholder-class="ph" /></app-field>
          <view class="lab lab--last lab--bare"><text class="lab__label">血管狭窄程度</text><input class="lab__input" type="number" v-model.number="stenosisPercentage" placeholder="—" /><text class="lab__unit">%</text></view>
        </app-card>
      </view>

      <!-- 冠脉病变 -->
      <view class="section">
        <section-header title="冠状动脉病变信息" icon="pill" />
        <app-card padding="lg" class="group">
          <view class="lab lab--bare"><text class="lab__label">病变支数 (0-3)</text><input class="lab__input" type="number" v-model.number="diseasedBranches" placeholder="—" /><text class="lab__unit"></text></view>
          <view class="lab lab--bare"><text class="lab__label">SYNTAX 评分</text><input class="lab__input" type="number" v-model.number="syntaxScore" placeholder="0-100" /><text class="lab__unit"></text></view>
          <view class="lab lab--bare"><text class="lab__label">靶病变数量</text><input class="lab__input" type="number" v-model.number="targetLesions" placeholder="—" /><text class="lab__unit"></text></view>
          <view class="q-block"><text class="q-label">左主干病变</text><app-segmented v-model="leftMainLesion" :options="boolOptions" /></view>
          <view class="q-block"><text class="q-label">三支病变</text><app-segmented v-model="threeVesselDisease" :options="boolOptions" /></view>
        </app-card>
      </view>

      <!-- 备注 -->
      <view class="section">
        <section-header title="备注信息" icon="edit" />
        <app-card padding="lg" class="group">
          <app-field label="检查日期" icon="calendar">
            <picker mode="date" @change="onDateChange">
              <view class="picker-val" :class="{ placeholder: !checkDate }">{{ checkDate || '请选择检查日期' }}</view>
            </picker>
            <template #suffix><app-icon name="chevron-down" :size="30" color="var(--c-ink-3)" /></template>
          </app-field>
          <app-field label="备注"><textarea v-model="notes" placeholder="可填写其他相关信息" placeholder-class="ph" class="ta" /></app-field>
        </app-card>
      </view>
    </view>

    <view class="submit-bar">
      <app-button type="primary" size="lg" block :loading="submitting" :disabled="!canSubmit" @click="submit">提交问卷</app-button>
      <text class="submit-bar__hint">未知项目可留空，留空时按低风险处理</text>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { questionnaireApi } from '@/api'
import { checkLoginStatus } from '@/utils/auth'
import { logger } from '@/utils/logger'

const predictionData = ref<any>(null)
const submitting = ref(false)
const boolOptions = [
  { label: '是', value: true },
  { label: '否', value: false },
]

const hypertension = ref('')
const diabetes = ref('')
const familyHistoryHypertension = ref('')

const apoA1 = ref<number | null>(null)
const apoB = ref<number | null>(null)
const apoa1ApobRatio = ref<number | null>(null)
const lpA = ref<number | null>(null)
const totalCholesterol = ref<number | null>(null)
const triglycerides = ref<number | null>(null)
const hdlC = ref<number | null>(null)
const ldlC = ref<number | null>(null)

const systolicBloodPressure = ref<number | null>(null)
const diastolicBloodPressure = ref<number | null>(null)
const fastingGlucose = ref<number | null>(null)
const postprandialGlucose = ref<number | null>(null)
const randomGlucose = ref<number | null>(null)
const hba1c = ref<number | null>(null)

const troponinT = ref<number | null>(null)
const troponinI = ref<number | null>(null)
const ckMb = ref<number | null>(null)
const ckMbPercentage = ref<number | null>(null)

const ast = ref<number | null>(null)
const uricAcid = ref<number | null>(null)
const homocysteine = ref<number | null>(null)
const hsCrp = ref<number | null>(null)

const ejectionFraction = ref<number | null>(null)
const bmi = ref<number | null>(null)
const redBloodCells = ref<number | null>(null)
const whiteBloodCells = ref<number | null>(null)
const creatinine = ref<number | null>(null)
const gfr = ref<number | null>(null)
const fibrinogen = ref<number | null>(null)

const ecgResult = ref('')
const coronaryImagingResult = ref('')
const stenosisPercentage = ref<number | null>(null)

const diseasedBranches = ref<number | null>(null)
const syntaxScore = ref<number | null>(null)
const targetLesions = ref<number | null>(null)
const leftMainLesion = ref(false)
const threeVesselDisease = ref(false)

const checkDate = ref('')
const notes = ref('')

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
})

const canSubmit = computed(() => !!(predictionData.value?.gender && predictionData.value?.age))

function onDateChange(e: any) {
  checkDate.value = e.detail.value
}

function computeMockScore() {
  let s = 18
  if (hypertension.value === '是') s += 14
  if (diabetes.value === '是') s += 14
  if (familyHistoryHypertension.value === '是') s += 8
  if ((ldlC.value ?? 0) >= 3.4) s += 10
  if ((systolicBloodPressure.value ?? 0) >= 140) s += 10
  if ((hba1c.value ?? 0) >= 6.5) s += 8
  if ((syntaxScore.value ?? 0) >= 22) s += 12
  if (threeVesselDisease.value) s += 12
  if (leftMainLesion.value) s += 10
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
    uni.showToast({ title: '请先填写基本信息（性别和年龄）', icon: 'none' })
    setTimeout(() => uni.switchTab({ url: '/pages/home/index' }), 1500)
    return
  }
  const userId = uni.getStorageSync('userId')
  if (!userId) {
    uni.showToast({ title: '请先登录', icon: 'none' })
    setTimeout(() => uni.navigateTo({ url: '/pages/login/index' }), 1500)
    return
  }

  submitting.value = true

  if (userId === 'test-user-001') {
    const score = computeMockScore()
    const mockResult = {
      questionnaireId: `q2_${Date.now()}`,
      riskScore: score,
      riskLevel: levelFromScore(score),
      recommendations: [
        { category: '实验室指标', title: '定期监测血脂', description: '您的血脂指标需要密切关注', priority: 'high' },
      ],
      submittedAt: Date.now(),
    }
    uni.setStorageSync('lastQuestionnaireResult', mockResult)
    uni.setStorageSync('lastQuestionnaire2Result', mockResult)
    uni.showToast({ title: '提交成功', icon: 'success' })
    setTimeout(() => {
      submitting.value = false
      uni.navigateTo({ url: '/pages/result/index' })
    }, 800)
    return
  }

  try {
    const labTests: any = {}
    const setIf = (cond: boolean, key: string, val: any) => {
      if (cond) labTests[key] = val
    }
    setIf(totalCholesterol.value != null, 'totalCholesterol', totalCholesterol.value)
    setIf(ldlC.value != null, 'ldlc', ldlC.value)
    setIf(hdlC.value != null, 'hdlc', hdlC.value)
    setIf(triglycerides.value != null, 'triglycerides', triglycerides.value)
    setIf(apoA1.value != null, 'apoa1', apoA1.value)
    setIf(apoB.value != null, 'apob', apoB.value)
    if (apoA1.value != null && apoB.value != null && apoB.value !== 0) {
      labTests.apoa1ApobRatio = apoa1ApobRatio.value ?? Number((apoA1.value / apoB.value).toFixed(2))
    } else if (apoa1ApobRatio.value != null) {
      labTests.apoa1ApobRatio = apoa1ApobRatio.value
    }
    setIf(lpA.value != null, 'lpa', lpA.value)
    setIf(systolicBloodPressure.value != null, 'systolicBloodPressure', systolicBloodPressure.value)
    setIf(diastolicBloodPressure.value != null, 'diastolicBloodPressure', diastolicBloodPressure.value)
    setIf(fastingGlucose.value != null, 'fastingGlucose', fastingGlucose.value)
    setIf(postprandialGlucose.value != null, 'postprandialGlucose', postprandialGlucose.value)
    setIf(randomGlucose.value != null, 'randomGlucose', randomGlucose.value)
    setIf(hba1c.value != null, 'hba1c', hba1c.value)
    setIf(troponinT.value != null, 'troponinT', troponinT.value)
    setIf(troponinI.value != null, 'troponinI', troponinI.value)
    setIf(ckMb.value != null, 'ckMb', ckMb.value)
    setIf(ckMbPercentage.value != null, 'ckMbPercentage', ckMbPercentage.value)
    setIf(ast.value != null, 'ast', ast.value)
    setIf(uricAcid.value != null, 'uricAcid', uricAcid.value)
    setIf(homocysteine.value != null, 'homocysteine', homocysteine.value)
    setIf(hsCrp.value != null, 'hsCrp', hsCrp.value)
    setIf(ejectionFraction.value != null, 'lvef', ejectionFraction.value)
    setIf(bmi.value != null, 'bmi', bmi.value)
    setIf(redBloodCells.value != null, 'rbc', redBloodCells.value)
    setIf(whiteBloodCells.value != null, 'wbc', whiteBloodCells.value)
    setIf(creatinine.value != null, 'creatinine', creatinine.value)
    setIf(gfr.value != null, 'egfr', gfr.value)
    setIf(fibrinogen.value != null, 'fibrinogen', fibrinogen.value)
    if (ecgResult.value && ecgResult.value.trim()) labTests.ecgResult = ecgResult.value.trim()
    if (coronaryImagingResult.value && coronaryImagingResult.value.trim()) labTests.coronaryImagingResult = coronaryImagingResult.value.trim()
    setIf(stenosisPercentage.value != null, 'stenosisPercentage', stenosisPercentage.value)

    const coronaryLesion: any = {}
    if (diseasedBranches.value != null) coronaryLesion.diseasedBranches = diseasedBranches.value
    if (syntaxScore.value != null) coronaryLesion.syntaxScore = syntaxScore.value
    if (targetLesions.value != null) coronaryLesion.targetLesions = targetLesions.value
    coronaryLesion.leftMainLesion = leftMainLesion.value
    coronaryLesion.threeVesselDisease = threeVesselDisease.value

    const data: any = {
      predictionType: 'self',
      basicInfo: { gender: predictionData.value?.gender || '', age: predictionData.value?.age || null },
    }
    if (predictionData.value?.name) data.basicInfo.name = predictionData.value.name
    if (predictionData.value?.address || predictionData.value?.region) data.basicInfo.address = predictionData.value?.address || predictionData.value?.region
    if (predictionData.value?.race) data.basicInfo.race = predictionData.value.race
    if (predictionData.value?.marital) data.basicInfo.marital = predictionData.value.marital
    if (predictionData.value?.education) data.basicInfo.education = predictionData.value.education
    if (predictionData.value?.income) data.basicInfo.income = predictionData.value.income
    if (predictionData.value?.children !== undefined) data.basicInfo.children = predictionData.value.children
    if (predictionData.value?.rent !== undefined) data.basicInfo.rent = predictionData.value.rent

    const otherConditions: any = {}
    if (diabetes.value === '是') otherConditions.diabetes = true
    const hypertensionInfo: any = {}
    if (hypertension.value === '是') hypertensionInfo.told = true
    if (Object.keys(otherConditions).length) data.otherConditions = otherConditions
    if (Object.keys(hypertensionInfo).length) data.hypertension = hypertensionInfo
    if (Object.keys(labTests).length) data.labTests = labTests
    if (Object.keys(coronaryLesion).length) data.coronaryLesion = coronaryLesion

    uni.showLoading({ title: '提交中…' })
    const response = await questionnaireApi.submitQuestionnaire2(data)
    uni.hideLoading()

    if (response.code === 200) {
      uni.showToast({ title: '提交成功', icon: 'success' })
      const resultData = {
        questionnaireId: response.data.questionnaireId,
        riskScore: response.data.riskScore,
        riskLevel: response.data.riskLevel,
        recommendations: response.data.recommendations,
        submittedAt: Date.now(),
      }
      uni.setStorageSync('lastQuestionnaireResult', resultData)
      uni.setStorageSync('lastQuestionnaire2Result', resultData)
      setTimeout(() => {
        submitting.value = false
        uni.navigateTo({ url: '/pages/result/index' })
      }, 1200)
    } else {
      submitting.value = false
      uni.showToast({ title: response.message || '提交失败，请重试', icon: 'none' })
    }
  } catch (error: any) {
    logger.error('问卷二提交失败:', error)
    uni.hideLoading()
    submitting.value = false
    uni.showToast({ title: error?.message || error?.data?.message || '提交失败，请重试', icon: 'none' })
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
  background: linear-gradient(140deg, #5b54e0, var(--c-primary));
  box-shadow: var(--shadow-primary);
}
.hero__deco {
  position: absolute;
  top: -130rpx;
  right: -90rpx;
  width: 340rpx;
  height: 340rpx;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(255, 255, 255, 0.2), transparent 65%);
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
}

.section {
  margin-top: $space-5;
}
.group {
  display: flex;
  flex-direction: column;
  gap: $space-3;
}

/* 只读信息 */
.info {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: $space-3;
  border-bottom: 2rpx solid var(--c-hairline);
}
.info--last {
  border-bottom: none;
}
.info__label {
  font-size: $fs-base;
  color: var(--c-ink-2);
}
.info__value {
  font-size: $fs-base;
  font-weight: $fw-semibold;
  color: var(--c-ink);
}

/* 化验行 */
.lab {
  display: flex;
  align-items: center;
  gap: $space-2;
  min-height: 92rpx;
  padding: $space-2 $space-3;
  border-bottom: 2rpx solid var(--c-hairline);
}
.lab--last {
  border-bottom: none;
}
.lab--bare {
  padding: $space-2 0;
}
.lab__label {
  flex: 1;
  font-size: $fs-base;
  color: var(--c-ink);
  min-width: 0;
}
.lab__input {
  width: 200rpx;
  text-align: right;
  font-size: $fs-base;
  font-weight: $fw-semibold;
  color: var(--c-ink);
}
.lab__unit {
  width: 120rpx;
  text-align: right;
  font-size: $fs-xs;
  color: var(--c-ink-3);
  flex-shrink: 0;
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

.submit-bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 50;
  padding: $space-3 $space-4;
  padding-bottom: calc(env(safe-area-inset-bottom) + #{$space-2});
  background: var(--c-surface);
  border-top: 2rpx solid var(--c-hairline);
  box-shadow: 0 -6rpx 24rpx rgba(16, 30, 54, 0.06);
}
.submit-bar__hint {
  display: block;
  text-align: center;
  font-size: $fs-xs;
  color: var(--c-ink-3);
  margin-top: $space-1;
}
</style>
