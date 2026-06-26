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
      <text class="auth__title">创建账户</text>
      <text class="auth__subtitle">几步即可开启你的健康管理</text>
    </view>

    <app-card padding="lg" class="auth__card">
      <app-field label="用户名" icon="user" :error="touched.username ? usernameError : ''" :focused="focus === 'username'">
        <input
          v-model.trim="username"
          placeholder="3-16 位，字母数字下划线"
          maxlength="16"
          placeholder-class="ph"
          @focus="focus = 'username'"
          @blur="onBlur('username')"
        />
        <template #suffix>
          <view v-if="username" class="suffix" hover-class="suffix--press" @tap="username = ''">
            <app-icon name="x" :size="30" color="var(--c-ink-3)" />
          </view>
        </template>
      </app-field>

      <app-field label="邮箱" icon="mail" :error="touched.email ? emailError : ''" :focused="focus === 'email'">
        <input
          v-model.trim="email"
          placeholder="you@example.com"
          maxlength="60"
          placeholder-class="ph"
          @focus="focus = 'email'"
          @blur="onBlur('email')"
        />
      </app-field>

      <app-field label="密码" icon="lock" :error="touched.password ? passwordError : ''" :focused="focus === 'password'">
        <input
          :password="!showPwd"
          v-model="password"
          placeholder="至少 6 位，含字母数字"
          maxlength="60"
          placeholder-class="ph"
          @focus="focus = 'password'"
          @blur="onBlur('password')"
        />
        <template #suffix>
          <view class="suffix" hover-class="suffix--press" @tap="showPwd = !showPwd">
            <app-icon :name="showPwd ? 'eye-off' : 'eye'" :size="36" color="var(--c-ink-3)" />
          </view>
        </template>
      </app-field>

      <app-field label="确认密码" icon="shield-check" :error="touched.confirm ? confirmError : ''" :focused="focus === 'confirm'">
        <input
          :password="true"
          v-model="confirm"
          placeholder="再次输入密码"
          maxlength="60"
          placeholder-class="ph"
          @focus="focus = 'confirm'"
          @blur="onBlur('confirm')"
        />
      </app-field>

      <view class="agree" @tap="agree = !agree">
        <view class="checkbox" :class="{ on: agree }">
          <app-icon v-if="agree" name="check" :size="24" color="#fff" />
        </view>
        <text class="agree__text">我已阅读并同意<text class="link">服务协议</text>与<text class="link">隐私政策</text></text>
      </view>

      <app-button type="primary" size="lg" block :loading="loading" :disabled="!canSubmit" @click="doRegister">
        注册
      </app-button>
    </app-card>

    <view class="auth__foot">
      <text class="auth__foot-text">已有账号？</text>
      <text class="link" @tap="toLogin">去登录</text>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
import { authApi } from '@/api'
import { setLoginStatus } from '@/utils/auth'

const username = ref('')
const email = ref('')
const password = ref('')
const confirm = ref('')
const agree = ref(false)
const showPwd = ref(false)
const loading = ref(false)
const focus = ref('')

const touched = reactive({ username: false, email: false, password: false, confirm: false })
const usernameError = ref('')
const emailError = ref('')
const passwordError = ref('')
const confirmError = ref('')

const userRe = /^[a-zA-Z0-9_]{3,16}$/
const emailRe = /^[^\s@]+@[^\s@]+\.[^\s@]+$/

function checkUsername() {
  usernameError.value = userRe.test(username.value) ? '' : '用户名需 3-16 位字母数字下划线'
  return !usernameError.value
}
function checkEmail() {
  emailError.value = emailRe.test(email.value) ? '' : '请输入有效邮箱地址'
  return !emailError.value
}
function checkPassword() {
  passwordError.value = password.value.length >= 6 ? '' : '密码至少 6 位'
  if (touched.confirm) checkConfirm()
  return !passwordError.value
}
function checkConfirm() {
  confirmError.value = confirm.value === password.value ? '' : '两次输入不一致'
  return !confirmError.value
}

const canSubmit = computed(
  () =>
    userRe.test(username.value) &&
    emailRe.test(email.value) &&
    password.value.length >= 6 &&
    confirm.value === password.value &&
    agree.value
)

function onBlur(field: 'username' | 'email' | 'password' | 'confirm') {
  focus.value = ''
  touched[field] = true
  if (field === 'username') checkUsername()
  else if (field === 'email') checkEmail()
  else if (field === 'password') checkPassword()
  else checkConfirm()
}

function toast(msg: string) {
  uni.showToast({ title: msg, icon: 'none' })
}

async function doRegister() {
  touched.username = touched.email = touched.password = touched.confirm = true
  const ok = checkUsername() && checkEmail() && checkPassword() && checkConfirm()
  if (!ok) return
  if (!agree.value) {
    toast('请先同意服务协议与隐私政策')
    return
  }

  loading.value = true
  try {
    const response = await authApi.register({
      username: username.value,
      email: email.value,
      password: password.value,
      confirmPassword: confirm.value,
    })
    if (response.code === 200) {
      setLoginStatus(response.data)
      toast('注册成功')
      setTimeout(() => uni.switchTab({ url: '/pages/home/index' }), 250)
    }
  } catch (error) {
    toast('注册失败，请检查信息')
  } finally {
    loading.value = false
  }
}

function toLogin() {
  uni.navigateTo({ url: '/pages/login/index' })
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
  padding: 120rpx 8rpx $space-5;
}
.brand {
  display: flex;
  align-items: center;
  gap: $space-2;
  margin-bottom: $space-5;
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
.agree {
  display: flex;
  align-items: flex-start;
  gap: $space-2;
  margin: $space-1 2rpx $space-1;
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
  flex-shrink: 0;
  margin-top: 2rpx;
  transition: all var(--dur) var(--ease);
}
.checkbox.on {
  background: var(--c-primary);
  border-color: var(--c-primary);
}
.agree__text {
  flex: 1;
  font-size: $fs-sm;
  color: var(--c-ink-2);
  line-height: 1.5;
}
.link {
  color: var(--c-primary);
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
