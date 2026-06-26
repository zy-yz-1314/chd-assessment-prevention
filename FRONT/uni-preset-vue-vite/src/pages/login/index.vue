<template>
  <view class="auth">
    <view class="auth__deco" />

    <view class="auth__head">
      <view class="brand">
        <view class="brand__mark">
          <app-icon name="heart-pulse" :size="46" color="#fff" />
        </view>
        <view class="brand__meta">
          <text class="brand__name">心衡</text>
          <text class="brand__tag">冠心病风险评估与预防</text>
        </view>
      </view>
      <text class="auth__title">欢迎回来</text>
      <text class="auth__subtitle">登录以继续管理你的心血管健康</text>
    </view>

    <app-card padding="lg" class="auth__card">
      <app-field label="账号" icon="user" :error="touched.account ? accountError : ''" :focused="focus === 'account'">
        <input
          v-model.trim="account"
          placeholder="手机号 / 邮箱 / 用户名"
          maxlength="60"
          placeholder-class="ph"
          @focus="focus = 'account'"
          @blur="onBlur('account')"
        />
        <template #suffix>
          <view v-if="account" class="suffix" hover-class="suffix--press" @tap="account = ''">
            <app-icon name="x" :size="30" color="var(--c-ink-3)" />
          </view>
        </template>
      </app-field>

      <app-field label="密码" icon="lock" :error="touched.password ? passwordError : ''" :focused="focus === 'password'">
        <input
          :password="!showPwd"
          v-model="password"
          placeholder="请输入密码"
          maxlength="60"
          placeholder-class="ph"
          @focus="focus = 'password'"
          @blur="onBlur('password')"
          @confirm="doLogin"
        />
        <template #suffix>
          <view class="suffix" hover-class="suffix--press" @tap="showPwd = !showPwd">
            <app-icon :name="showPwd ? 'eye-off' : 'eye'" :size="36" color="var(--c-ink-3)" />
          </view>
        </template>
      </app-field>

      <view class="auth__row">
        <view class="remember" @tap="remember = !remember">
          <view class="checkbox" :class="{ on: remember }">
            <app-icon v-if="remember" name="check" :size="24" color="#fff" />
          </view>
          <text>记住我</text>
        </view>
        <text class="link" @tap="toast('请联系管理员重置密码')">忘记密码？</text>
      </view>

      <app-button type="primary" size="lg" block :loading="loading" :disabled="!canSubmit" @click="doLogin">
        登录
      </app-button>

      <app-button v-if="debug" type="ghost" size="md" block icon="sparkles" @click="quickLogin">
        快速测试登录（开发）
      </app-button>
    </app-card>

    <view class="auth__foot">
      <text class="auth__foot-text">还没有账号？</text>
      <text class="link" @tap="toRegister">立即注册</text>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
import { authApi } from '@/api'
import { createTestUser } from '@/utils/testAuth'
import { setLoginStatus } from '@/utils/auth'
import appConfig from '@/config'

const account = ref('')
const password = ref('')
const remember = ref(true)
const showPwd = ref(false)
const loading = ref(false)
const focus = ref('')
const debug = appConfig.enableDebug

const touched = reactive({ account: false, password: false })
const accountError = ref('')
const passwordError = ref('')

const emailRe = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
const phoneRe = /^(\+?\d{1,3})?\d{7,12}$/

function checkAccount() {
  const ok = !!account.value && (emailRe.test(account.value) || phoneRe.test(account.value) || account.value.length >= 3)
  accountError.value = ok ? '' : '请输入有效账号（手机号/邮箱/用户名≥3位）'
  return ok
}
function checkPassword() {
  const ok = !!password.value && password.value.length >= 6
  passwordError.value = ok ? '' : '密码不少于 6 位'
  return ok
}

const canSubmit = computed(() => {
  const ok = !!account.value && (emailRe.test(account.value) || phoneRe.test(account.value) || account.value.length >= 3)
  return ok && password.value.length >= 6
})

function onBlur(field: 'account' | 'password') {
  focus.value = ''
  touched[field] = true
  field === 'account' ? checkAccount() : checkPassword()
}

function toast(msg: string) {
  uni.showToast({ title: msg, icon: 'none' })
}

async function doLogin() {
  touched.account = true
  touched.password = true
  const ok = checkAccount() && checkPassword()
  if (!ok) return

  loading.value = true
  try {
    const response = await authApi.login({ account: account.value, password: password.value })
    if (response.code === 200) {
      setLoginStatus(response.data)
      toast('登录成功')
      setTimeout(() => uni.switchTab({ url: '/pages/home/index' }), 250)
    }
  } catch (error) {
    toast('登录失败，请检查账号密码')
  } finally {
    loading.value = false
  }
}

async function quickLogin() {
  try {
    setLoginStatus(createTestUser())
    toast('测试登录成功')
    setTimeout(() => uni.switchTab({ url: '/pages/home/index' }), 800)
  } catch (error) {
    toast('快速登录失败')
  }
}

function toRegister() {
  uni.navigateTo({ url: '/pages/register/index' })
}
</script>

<style scoped lang="scss">
.auth {
  position: relative;
  min-height: 100vh;
  padding: 0 $space-4 $space-6;
  box-sizing: border-box;
  overflow: hidden;
}
.auth__deco {
  position: absolute;
  top: -260rpx;
  left: -120rpx;
  right: -120rpx;
  height: 620rpx;
  background: radial-gradient(120% 100% at 50% 0%, var(--c-primary-soft) 0%, transparent 70%);
  pointer-events: none;
}

.auth__head {
  position: relative;
  padding: 140rpx 8rpx $space-6;
}
.brand {
  display: flex;
  align-items: center;
  gap: $space-2;
  margin-bottom: $space-6;
}
.brand__mark {
  width: 92rpx;
  height: 92rpx;
  border-radius: $radius-lg;
  background: linear-gradient(140deg, var(--c-primary), #3f8bf2);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: var(--shadow-primary);
}
.brand__name {
  display: block;
  font-size: $fs-xl;
  font-weight: $fw-bold;
  color: var(--c-ink);
  letter-spacing: 4rpx;
}
.brand__tag {
  display: block;
  font-size: $fs-xs;
  color: var(--c-ink-3);
  margin-top: 4rpx;
}
.auth__title {
  display: block;
  font-size: $fs-3xl;
  font-weight: $fw-bold;
  color: var(--c-ink);
  line-height: 1.2;
}
.auth__subtitle {
  display: block;
  font-size: $fs-base;
  color: var(--c-ink-2);
  margin-top: $space-1;
}

.auth__card {
  position: relative;
  display: flex;
  flex-direction: column;
  gap: $space-3;
}

.ph {
  color: var(--c-ink-3);
}
.suffix {
  width: 56rpx;
  height: 56rpx;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}
.suffix--press {
  background: var(--c-surface-2);
}

.auth__row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin: $space-1 2rpx $space-2;
}
.remember {
  display: flex;
  align-items: center;
  gap: $space-2;
  color: var(--c-ink-2);
  font-size: $fs-sm;
}
.checkbox {
  width: 40rpx;
  height: 40rpx;
  border-radius: $radius-xs;
  border: 2rpx solid var(--c-hairline-strong);
  background: var(--c-surface);
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all var(--dur) var(--ease);
}
.checkbox.on {
  background: var(--c-primary);
  border-color: var(--c-primary);
}
.link {
  color: var(--c-primary);
  font-size: $fs-sm;
  font-weight: $fw-medium;
}

.auth__foot {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
  margin-top: $space-5;
}
.auth__foot-text {
  color: var(--c-ink-3);
  font-size: $fs-sm;
}
</style>
