<template>
  <view class="page">
    <view class="header">
      <text class="title">API测试页面</text>
      <text class="subtitle">测试后端接口连接和模拟数据</text>
    </view>
    
    <view class="section">
      <text class="section-title">🔧 基础功能测试</text>
      <button class="btn" @tap="testUserLogin">测试用户登录</button>
      <button class="btn" @tap="testUserProfile">测试用户资料</button>
    </view>
    
    <view class="section">
      <text class="section-title">🏥 健康助手测试</text>
      <button class="btn" @tap="testHealthReminders">测试健康提醒</button>
      <button class="btn" @tap="testHealthHabits">测试生活习惯</button>
      <button class="btn" @tap="testHealthKnowledge">测试健康知识</button>
    </view>
    
    <view class="section">
      <text class="section-title">📝 问卷测试</text>
      <button class="btn" @tap="testQuestionnaireSubmit">测试问卷提交</button>
      <button class="btn" @tap="testQuestionnaireHistory">测试问卷历史</button>
    </view>
    
    <view class="section">
      <text class="section-title">📊 风险评估测试</text>
      <button class="btn" @tap="testRiskReport">测试风险报告</button>
      <button class="btn" @tap="testRecommendations">测试个性化建议</button>
      <view v-if="lastQuestionnaireId" class="questionnaire-id-hint">
        <text class="hint-text">📋 当前问卷ID: {{ lastQuestionnaireId }}</text>
      </view>
    </view>
    
    <view class="section">
      <text class="section-title">📈 统计测试</text>
      <button class="btn" @tap="testUserStats">测试用户统计</button>
      <button class="btn" @tap="testRiskDistribution">测试风险分布</button>
    </view>
    
    <view class="section">
      <text class="section-title">🧪 测试用户功能</text>
      <button class="btn test-btn" @tap="createTestUser">创建测试用户</button>
      <button class="btn test-btn" @tap="checkUserStatus">检查用户状态</button>
      <button class="btn test-btn" @tap="clearTestUser">清除测试用户</button>
    </view>
    
    <view class="section">
      <text class="section-title">🔧 网络诊断</text>
      <button class="btn test-btn" @tap="testNetworkDiagnostics">网络诊断</button>
      <button class="btn test-btn" @tap="testApiConnection">API连接测试</button>
    </view>
    
    <view class="section">
      <text class="label">测试结果：</text>
      <view class="result">{{ result }}</view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { authApi, userApi, healthApi, questionnaireApi, analysisApi, statisticsApi } from '@/api'
import { createTestUser as createTestUserUtil, isTestUserLoggedIn, clearTestUser as clearTestUserUtil } from '@/utils/testAuth'
import { getNetworkDiagnostics } from '@/utils/network'
import { checkLoginStatus, setLoginStatus } from '@/utils/auth'
import { logger } from '@/utils/logger'

const result = ref('点击按钮开始测试...')
// 保存最近创建的问卷ID，用于风险报告和建议测试
const lastQuestionnaireId = ref<string | null>(null)

async function testUserLogin() {
  try {
    result.value = '正在测试用户登录接口...'
    const response = await authApi.login({
      account: 'testuser',
      password: '123456'
    })
    
    if (response.code === 200) {
      // 使用统一的登录状态管理
      setLoginStatus(response.data)
      
      // 检查登录状态
      const isLoggedIn = checkLoginStatus()
      const userId = uni.getStorageSync('userId')
      const token = uni.getStorageSync('token')
      const username = uni.getStorageSync('username')
      const email = uni.getStorageSync('email')
      const refreshToken = uni.getStorageSync('refreshToken')
      
      result.value = `✅ 用户登录测试成功

📋 登录响应数据：
${JSON.stringify(response.data, null, 2)}

🔐 登录状态检查：
- 登录状态: ${isLoggedIn ? '✅ 已登录' : '❌ 未登录'}
- 用户ID: ${userId || '未保存'}
- Token: ${token ? '✅ 已保存 (' + token.substring(0, 20) + '...)' : '❌ 未保存'}
- RefreshToken: ${refreshToken ? '✅ 已保存' : '❌ 未保存'}
- 用户名: ${username || '未保存'}
- 邮箱: ${email || '未保存'}

💾 存储验证：
- userId存储: ${uni.getStorageSync('userId') ? '✅ 成功' : '❌ 失败'}
- token存储: ${uni.getStorageSync('token') ? '✅ 成功' : '❌ 失败'}`
    }
  } catch (error) {
    result.value = `❌ 用户登录测试失败：${error.message}

提示：
1. 请确认后端服务已启动
2. 请检查账号密码是否正确（默认: testuser / 123456）
3. 如果账号不存在，请先注册账号`
  }
}

async function testUserProfile() {
  try {
    result.value = '正在测试用户资料接口...'
    const response = await userApi.getProfile()
    result.value = `✅ 用户资料测试成功：\n${JSON.stringify(response.data, null, 2)}`
  } catch (error) {
    result.value = `❌ 用户资料测试失败：${error.message}`
  }
}

async function testHealthReminders() {
  try {
    result.value = '正在测试健康提醒接口...'
    const response = await healthApi.getReminders()
    result.value = `✅ 健康提醒测试成功：\n${JSON.stringify(response.data, null, 2)}`
  } catch (error) {
    result.value = `❌ 健康提醒测试失败：${error.message}`
  }
}

async function testHealthHabits() {
  try {
    result.value = '正在测试生活习惯接口...'
    const response = await healthApi.getHabits()
    result.value = `✅ 生活习惯测试成功：\n${JSON.stringify(response.data, null, 2)}`
  } catch (error) {
    result.value = `❌ 生活习惯测试失败：${error.message}`
  }
}

async function testHealthKnowledge() {
  try {
    result.value = '正在测试健康知识接口...'
    const response = await healthApi.getKnowledge()
    result.value = `✅ 健康知识测试成功：\n${JSON.stringify(response.data, null, 2)}`
  } catch (error) {
    result.value = `❌ 健康知识测试失败：${error.message}`
  }
}

async function testQuestionnaireSubmit() {
  try {
    // 检查用户状态
    const userId = uni.getStorageSync('userId')
    result.value = `正在测试问卷提交接口...\n当前用户ID: ${userId || '未设置'}`
    
    if (!userId) {
      result.value = '❌ 请先创建测试用户或登录\n\n提示：\n1. 点击"创建测试用户"按钮\n2. 或使用"测试用户登录"功能登录'
      return
    }
    
    // 使用完整的测试问卷数据
    const testData = {
      basicInfo: {
        age: 45,
        race: '汉族',
        gender: '男',
        marital: '已婚',
        education: '本科',
        income: '10k - 20k / 月',
        children: 1,
        rent: false
      },
      maleSpecific: {
        prostateHealth: '正常',
        testosterone: '正常',
        workStress: '较大'
      },
      hypertension: {
        told: false,
        gestational: false,
        prehypertension: false,
        medication: false
      },
      otherConditions: {
        hyperlipidemia: false,
        diabetes: false,
        prediabetes: false
      },
      lifestyle: {
        smoking: '从来不吸烟',
        drink30days: false,
        heavyDrinking: false,
        bingeDrinking: false
      },
      diet: {
        type: '中等',
        foods: ['蔬菜', '水果', '豆制品']
      },
      exercise: {
        level: '经常锻炼',
        frequency: '每天坚持运动一小时左右'
      },
      sleep: {
        quality: '良好'
      },
      occupation: {
        type: '脑力劳动',
        workHours: '41-50小时'
      },
      smoking: {
        habit: '从来不吸烟'
      },
      drinking: {
        frequency: '每月小于5次'
      },
      stress: {
        workStress: '较大',
        anxietyLevel: '有时'
      },
      weight: {
        status: '正常'
      },
      labTests: {
        ldlc: 2.5,
        hdlc: 1.2,
        ldlcHdlcRatio: 2.08,
        totalCholesterol: 5.0,
        triglycerides: 1.5
      },
      predictionType: 'self' as const
    }
    
    const response = await questionnaireApi.submit(testData)
    
    // 保存问卷ID
    if (response.code === 200 && response.data.questionnaireId) {
      lastQuestionnaireId.value = response.data.questionnaireId
      result.value = `✅ 问卷提交测试成功

📋 问卷信息：
- 问卷ID: ${response.data.questionnaireId}
- 风险分数: ${response.data.riskScore || 'N/A'}
- 风险等级: ${response.data.riskLevel || 'N/A'}

📊 完整响应数据：
${JSON.stringify(response.data, null, 2)}

💡 提示：问卷ID已保存，可用于测试风险报告和建议接口`
    } else {
      result.value = `✅ 问卷提交成功，但响应格式可能不完整：\n${JSON.stringify(response.data, null, 2)}`
    }
  } catch (error) {
    result.value = `❌ 问卷提交测试失败：${error.message}

可能的原因：
1. 用户未登录
2. 请求参数格式不正确
3. 后端服务未正常响应

提示：请先登录后再提交问卷`
  }
}

// 测试用户功能
function createTestUser() {
  try {
    const testUser = createTestUserUtil()
    result.value = `✅ 测试用户创建成功：\n${JSON.stringify(testUser, null, 2)}`
  } catch (error) {
    result.value = `❌ 测试用户创建失败：${error.message}`
  }
}

function checkUserStatus() {
  // 检查登录状态
  const isLoggedIn = checkLoginStatus()
  const userId = uni.getStorageSync('userId')
  const token = uni.getStorageSync('token')
  const refreshToken = uni.getStorageSync('refreshToken')
  const username = uni.getStorageSync('username')
  const email = uni.getStorageSync('email')
  
  // 检查是否为测试用户
  const isTestUser = userId === 'test-user-001'
  
  // 检查Token是否有效（简单检查：是否存在且长度合理）
  const tokenValid = token && token.length > 20
  
  result.value = `📊 用户状态详细检查

🔐 登录状态：
- 登录状态: ${isLoggedIn ? '✅ 已登录' : '❌ 未登录'}
- 用户类型: ${isTestUser ? '🧪 测试用户' : '👤 正式用户'}

📝 用户信息：
- 用户ID: ${userId || '❌ 未设置'}
- 用户名: ${username || '❌ 未设置'}
- 邮箱: ${email || '❌ 未设置'}

🔑 认证信息：
- Token: ${token ? (tokenValid ? '✅ 有效 (' + token.substring(0, 20) + '...)' : '⚠️ 存在但可能无效') : '❌ 未设置'}
- RefreshToken: ${refreshToken ? '✅ 已设置' : '❌ 未设置'}

💾 存储状态：
${Object.entries({
  'userId': userId,
  'token': token ? '已设置' : '未设置',
  'refreshToken': refreshToken ? '已设置' : '未设置',
  'username': username || '未设置',
  'email': email || '未设置'
}).map(([key, value]) => `- ${key}: ${value ? '✅' : '❌'} ${value || ''}`).join('\n')}

${!isLoggedIn ? '\n⚠️ 提示: 请先登录后再测试其他接口' : ''}
${lastQuestionnaireId.value ? `\n📋 最近创建的问卷ID: ${lastQuestionnaireId.value}` : ''}`
}

function clearTestUser() {
  try {
    clearTestUserUtil()
    lastQuestionnaireId.value = null // 同时清除问卷ID
    result.value = `✅ 测试用户信息已清除\n📋 问卷ID已清除`
  } catch (error) {
    result.value = `❌ 清除测试用户失败：${error.message}`
  }
}

// 网络诊断功能
async function testNetworkDiagnostics() {
  try {
    result.value = '正在进行网络诊断...'
    const diagnostics = await getNetworkDiagnostics()
    
    result.value = `🔧 网络诊断结果：
    
📡 网络状态：
- 类型: ${diagnostics.network.networkType}
- 连接状态: ${diagnostics.network.isConnected ? '✅ 已连接' : '❌ 未连接'}
- WiFi: ${diagnostics.network.isWifi ? '✅' : '❌'}
- 移动网络: ${diagnostics.network.isCellular ? '✅' : '❌'}

🌐 API连接：
- 状态: ${diagnostics.api.success ? '✅ 正常' : '❌ 失败'}
- 响应时间: ${diagnostics.api.responseTime || 'N/A'}ms
- 消息: ${diagnostics.api.message}

⏰ 诊断时间: ${diagnostics.timestamp}`
  } catch (error) {
    result.value = `❌ 网络诊断失败：${error.message}`
  }
}

// API连接测试
async function testApiConnection() {
  try {
    result.value = '正在测试API连接...'
    // 使用网络诊断工具测试连接
    const diagnostics = await getNetworkDiagnostics()
    
    if (diagnostics.api.success) {
      result.value = `✅ API连接测试成功：
      
网络类型: ${diagnostics.network.networkType}
连接状态: ${diagnostics.network.isConnected ? '已连接' : '未连接'}
响应时间: ${diagnostics.api.responseTime}ms
测试时间: ${new Date(diagnostics.timestamp).toLocaleString()}`
    } else {
      result.value = `❌ API连接测试失败：${diagnostics.api.message}`
    }
  } catch (error) {
    result.value = `❌ API连接测试失败：${error.message}`
  }
}

async function testQuestionnaireHistory() {
  try {
    result.value = '正在测试问卷历史接口...'
    const response = await questionnaireApi.getHistory({ page: 1, limit: 10 })
    result.value = `✅ 问卷历史测试成功：\n${JSON.stringify(response.data, null, 2)}`
  } catch (error) {
    result.value = `❌ 问卷历史测试失败：${error.message}`
  }
}

// 创建测试问卷的辅助函数
async function createTestQuestionnaire(): Promise<string | null> {
  try {
    // 检查用户是否已登录
    const userId = uni.getStorageSync('userId')
    if (!userId) {
      throw new Error('请先登录或创建测试用户')
    }
    
    // 创建完整的测试问卷数据
    const testQuestionnaireData = {
      basicInfo: {
        age: 45,
        race: '汉族',
        gender: '男',
        marital: '已婚',
        education: '本科',
        income: '10k - 20k / 月',
        children: 1,
        rent: false
      },
      maleSpecific: {
        prostateHealth: '正常',
        testosterone: '正常',
        workStress: '较大'
      },
      hypertension: {
        told: false,
        gestational: false,
        prehypertension: false,
        medication: false
      },
      otherConditions: {
        hyperlipidemia: false,
        diabetes: false,
        prediabetes: false
      },
      lifestyle: {
        smoking: '从来不吸烟',
        drink30days: false,
        heavyDrinking: false,
        bingeDrinking: false
      },
      diet: {
        type: '中等',
        foods: ['蔬菜', '水果', '豆制品']
      },
      exercise: {
        level: '经常锻炼',
        frequency: '每天坚持运动一小时左右'
      },
      sleep: {
        quality: '良好'
      },
      occupation: {
        type: '脑力劳动',
        workHours: '41-50小时'
      },
      smoking: {
        habit: '从来不吸烟'
      },
      drinking: {
        frequency: '每月小于5次'
      },
      stress: {
        workStress: '较大',
        anxietyLevel: '有时'
      },
      weight: {
        status: '正常'
      },
      labTests: {
        ldlc: 2.5,
        hdlc: 1.2,
        ldlcHdlcRatio: 2.08,
        totalCholesterol: 5.0,
        triglycerides: 1.5
      },
      predictionType: 'self' as const
    }
    
    const response = await questionnaireApi.submit(testQuestionnaireData)
    
    if (response.code === 200 && response.data.questionnaireId) {
      lastQuestionnaireId.value = response.data.questionnaireId
      return response.data.questionnaireId
    } else {
      throw new Error('问卷创建成功但未返回问卷ID')
    }
  } catch (error) {
    logger.error('创建测试问卷失败:', error)
    throw error
  }
}

async function testRiskReport() {
  try {
    result.value = '正在测试风险报告接口...\n'
    
    // 检查是否有可用的问卷ID
    let questionnaireId = lastQuestionnaireId.value
    
    if (!questionnaireId) {
      result.value += '📝 未找到现有问卷，正在创建测试问卷...\n'
      questionnaireId = await createTestQuestionnaire()
      result.value += `✅ 测试问卷创建成功，ID: ${questionnaireId}\n\n`
    } else {
      result.value += `📋 使用现有问卷ID: ${questionnaireId}\n\n`
    }
    
    result.value += '📊 正在获取风险报告...\n'
    const response = await analysisApi.getReport(questionnaireId!)
    
    result.value = `✅ 风险报告测试成功

📋 问卷ID: ${questionnaireId}

📊 风险报告数据：
${JSON.stringify(response.data, null, 2)}`
  } catch (error) {
    result.value = `❌ 风险报告测试失败：${error.message}

可能的原因：
1. 请先登录或创建测试用户
2. 问卷ID不存在或无效
3. 后端服务未正常响应

提示：系统会自动创建测试问卷，如果失败请检查登录状态`
  }
}

async function testRecommendations() {
  try {
    result.value = '正在测试个性化建议接口...\n'
    
    // 检查是否有可用的问卷ID
    let questionnaireId = lastQuestionnaireId.value
    
    if (!questionnaireId) {
      result.value += '📝 未找到现有问卷，正在创建测试问卷...\n'
      questionnaireId = await createTestQuestionnaire()
      result.value += `✅ 测试问卷创建成功，ID: ${questionnaireId}\n\n`
    } else {
      result.value += `📋 使用现有问卷ID: ${questionnaireId}\n\n`
    }
    
    result.value += '💡 正在获取个性化建议...\n'
    const response = await analysisApi.getRecommendations(questionnaireId!)
    
    result.value = `✅ 个性化建议测试成功

📋 问卷ID: ${questionnaireId}

💡 个性化建议数据：
${JSON.stringify(response.data, null, 2)}`
  } catch (error) {
    result.value = `❌ 个性化建议测试失败：${error.message}

可能的原因：
1. 请先登录或创建测试用户
2. 问卷ID不存在或无效
3. 后端服务未正常响应

提示：系统会自动创建测试问卷，如果失败请检查登录状态`
  }
}

async function testUserStats() {
  try {
    result.value = '正在测试用户统计接口...'
    const response = await statisticsApi.getUserStats()
    result.value = `✅ 用户统计测试成功：\n${JSON.stringify(response.data, null, 2)}`
  } catch (error) {
    result.value = `❌ 用户统计测试失败：${error.message}`
  }
}

async function testRiskDistribution() {
  try {
    result.value = '正在测试风险分布接口...'
    const response = await statisticsApi.getRiskDistribution()
    result.value = `✅ 风险分布测试成功：\n${JSON.stringify(response.data, null, 2)}`
  } catch (error) {
    result.value = `❌ 风险分布测试失败：${error.message}`
  }
}
</script>

<style scoped>
.page {
  padding: 20rpx;
  min-height: 100vh;
  background: linear-gradient(180deg, #e9eef9, #eef3ff);
}

.header {
  text-align: center;
  margin-bottom: 40rpx;
  background: white;
  border-radius: 20rpx;
  padding: 30rpx;
  box-shadow: 0 4rpx 20rpx rgba(0,0,0,0.1);
}

.title {
  font-size: 36rpx;
  font-weight: bold;
  color: #333;
  display: block;
  margin-bottom: 10rpx;
}

.subtitle {
  font-size: 24rpx;
  color: #666;
}

.section {
  background: white;
  border-radius: 20rpx;
  padding: 30rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 4rpx 20rpx rgba(0,0,0,0.1);
}

.section-title {
  font-size: 28rpx;
  font-weight: bold;
  color: #2b6cff;
  display: block;
  margin-bottom: 20rpx;
  padding-bottom: 10rpx;
  border-bottom: 2rpx solid #e8edf5;
}

.btn {
  width: 100%;
  height: 80rpx;
  background: linear-gradient(135deg, #2b6cff, #5e8bff);
  color: white;
  border-radius: 40rpx;
  margin-bottom: 20rpx;
  font-size: 28rpx;
  font-weight: bold;
  border: none;
  box-shadow: 0 4rpx 15rpx rgba(43, 108, 255, 0.3);
}

.test-btn {
  background: linear-gradient(135deg, #58e6d9, #8e79ff);
  box-shadow: 0 4rpx 15rpx rgba(88, 230, 217, 0.3);
}

.label {
  font-size: 28rpx;
  color: #333;
  font-weight: bold;
  display: block;
  margin-bottom: 20rpx;
}

.result {
  background: #f8f9fa;
  border: 2rpx solid #e9ecef;
  border-radius: 15rpx;
  padding: 20rpx;
  font-size: 24rpx;
  color: #495057;
  white-space: pre-wrap;
  word-break: break-all;
  max-height: 400rpx;
  overflow-y: auto;
  font-family: 'Courier New', monospace;
  line-height: 1.5;
}

.questionnaire-id-hint {
  margin-top: 20rpx;
  padding: 15rpx;
  background: linear-gradient(135deg, #e8f4f8, #f0f8ff);
  border-radius: 10rpx;
  border: 2rpx solid #5e8bff;
}

.hint-text {
  font-size: 24rpx;
  color: #2b6cff;
  font-weight: bold;
  word-break: break-all;
}
</style>
