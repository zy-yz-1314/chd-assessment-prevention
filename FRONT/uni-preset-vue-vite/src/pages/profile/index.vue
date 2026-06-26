<template>
  <view class="page">
    <view class="content-wrapper">
      <!-- 头部 -->
      <view class="profile-head">
        <view class="profile-head__deco" />
        <view class="avatar" @tap="pickAvatar">
          <image v-if="avatar" :src="avatar" mode="aspectFill" class="avatar__img" />
          <app-icon v-else name="user" :size="56" color="#fff" />
          <view class="avatar__badge"><app-icon name="camera" :size="26" color="#fff" /></view>
        </view>
        <view class="profile-head__meta">
          <text class="profile-head__name">{{ isLoggedIn ? (nickname || '未设置昵称') : '未登录' }}</text>
          <text class="profile-head__sub">{{ isLoggedIn ? (email || phone || '完善你的健康档案') : '登录后管理你的健康数据' }}</text>
        </view>
      </view>

      <!-- 未登录 -->
      <app-card v-if="!isLoggedIn" padding="lg" class="login-prompt">
        <view class="login-prompt__icon"><app-icon name="lock" :size="56" color="var(--c-primary)" /></view>
        <text class="login-prompt__title">请先登录</text>
        <text class="login-prompt__desc">登录后可管理你的个人资料和健康数据</text>
        <view class="login-prompt__btns">
          <app-button type="primary" size="md" block icon="log-in" @click="goToLogin">登录</app-button>
          <app-button type="secondary" size="md" block icon="user" @click="goToRegister">注册</app-button>
        </view>
      </app-card>

      <!-- 已登录 -->
      <template v-else>
        <view class="section">
          <section-header title="基础信息" icon="user" />
          <app-card padding="none">
            <view class="row">
              <text class="row__label">昵称</text>
              <input class="row__input" v-model="nickname" placeholder="支持 2-16 位" placeholder-class="ph" />
            </view>
            <view class="row">
              <text class="row__label">手机</text>
              <input class="row__input" v-model="phone" type="number" placeholder="手机号" placeholder-class="ph" />
            </view>
            <view class="row">
              <text class="row__label">邮箱</text>
              <input class="row__input" v-model="email" placeholder="you@example.com" placeholder-class="ph" />
            </view>
            <view class="row">
              <text class="row__label">性别</text>
              <view class="row__control">
                <app-segmented v-model="gender" :options="['男', '女', '其他']" :block="false" />
              </view>
            </view>
            <view class="row">
              <text class="row__label">生日</text>
              <picker class="row__control" mode="date" :value="birth" :end="today" @change="birth = $event.detail.value; markDirty()">
                <view class="picker-val" :class="{ placeholder: !birth }">{{ birth || '请选择生日' }}</view>
              </picker>
              <app-icon name="chevron-right" :size="30" color="var(--c-ink-3)" />
            </view>
            <view class="row">
              <text class="row__label">地区</text>
              <picker class="row__control" mode="region" @change="onRegionChange">
                <view class="picker-val" :class="{ placeholder: !region }">{{ region || '请选择地区' }}</view>
              </picker>
              <app-icon name="chevron-right" :size="30" color="var(--c-ink-3)" />
            </view>
            <view class="row row--last">
              <text class="row__label">地址</text>
              <input class="row__input" v-model="address" placeholder="详细地址" placeholder-class="ph" />
            </view>
          </app-card>
        </view>

        <view class="section">
          <section-header title="安全设置" icon="lock" />
          <app-card padding="none">
            <view class="row" :class="{ 'row--last': !expand }" hover-class="row--press" @tap="expand = !expand">
              <text class="row__label">修改密码</text>
              <view class="row__trailing">
                <text class="row__hint">{{ expand ? '收起' : '展开' }}</text>
                <app-icon :name="expand ? 'chevron-up' : 'chevron-down'" :size="30" color="var(--c-ink-3)" />
              </view>
            </view>
            <template v-if="expand">
              <view class="row">
                <text class="row__label">当前密码</text>
                <input class="row__input" v-model="pwdOld" :password="true" placeholder="当前密码" placeholder-class="ph" />
              </view>
              <view class="row">
                <text class="row__label">新密码</text>
                <input class="row__input" v-model="pwdNew" :password="true" placeholder="至少 6 位" placeholder-class="ph" />
              </view>
              <view class="row row--last">
                <text class="row__label">确认</text>
                <input class="row__input" v-model="pwdNew2" :password="true" placeholder="再次输入" placeholder-class="ph" />
              </view>
            </template>
          </app-card>
        </view>

        <view class="section">
          <section-header title="通知与偏好" icon="settings" />
          <app-card padding="none">
            <view class="row">
              <view class="row__lead"><app-icon name="bell" :size="36" color="var(--c-ink-2)" /><text class="row__label">消息通知</text></view>
              <switch :checked="pref.msg" color="#1f6feb" @change="pref.msg = $event.detail.value; markDirty()" />
            </view>
            <view class="row">
              <view class="row__lead"><app-icon name="mail" :size="36" color="var(--c-ink-2)" /><text class="row__label">邮件订阅</text></view>
              <switch :checked="pref.mail" color="#1f6feb" @change="pref.mail = $event.detail.value; markDirty()" />
            </view>
            <view class="row row--last">
              <view class="row__lead"><app-icon name="moon" :size="36" color="var(--c-ink-2)" /><text class="row__label">深色模式</text></view>
              <switch :checked="pref.dark" color="#1f6feb" @change="onToggleDark" />
            </view>
          </app-card>
        </view>

        <view class="footer">
          <view class="footer__row">
            <app-button type="ghost" size="md" block @click="reset">重置更改</app-button>
            <app-button type="primary" size="md" block :disabled="pristine" @click="save">保存修改</app-button>
          </view>
          <text class="footer__hint">修改后才可保存；草稿保存在本地</text>
          <app-button type="danger" size="md" block icon="log-out" @click="logout">退出登录</app-button>
        </view>
      </template>
    </view>

    <app-tabbar />
  </view>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, watchEffect } from 'vue'
import { userApi } from '@/api'
import { isLoggedIn, checkLoginStatus, clearLoginStatus } from '@/utils/auth'
import { logger } from '@/utils/logger'
import { getThemeMode, setDarkEnabled } from '@/utils/theme'

const avatar = ref('')
const nickname = ref('')
const phone = ref('')
const email = ref('')
const gender = ref<'男' | '女' | '其他'>('男')
const birth = ref('')
const region = ref('')
const address = ref('')
const pref = reactive({ msg: true, mail: false, dark: false })
const expand = ref(false)
const pwdOld = ref('')
const pwdNew = ref('')
const pwdNew2 = ref('')
const pristine = ref(true)

const today = (() => {
  const d = new Date()
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
})()

function markDirty() {
  pristine.value = false
}
;[nickname, phone, email, gender, birth, region, address].forEach((s) =>
  watchEffect(() => {
    s.value
    pristine.value = false
  })
)

function toast(t: string) {
  uni.showToast({ title: t, icon: 'none' })
}
function goToLogin() {
  uni.navigateTo({ url: '/pages/login/index' })
}
function goToRegister() {
  uni.navigateTo({ url: '/pages/register/index' })
}
function onRegionChange(e: any) {
  region.value = e.detail.value.join(' ')
  markDirty()
}
function onToggleDark(e: any) {
  pref.dark = e.detail.value
  setDarkEnabled(pref.dark) // 立即应用主题（H5）
}

async function loadProfile() {
  try {
    const response = await userApi.getProfile()
    if (response.code === 200) {
      const data = response.data
      avatar.value = data.avatar || ''
      nickname.value = data.nickname || ''
      phone.value = data.phone || ''
      email.value = data.email || ''
      gender.value = data.gender || '男'
      birth.value = data.birth || ''
      region.value = data.region || ''
      address.value = data.address || ''
      if (data.preferences) {
        pref.msg = data.preferences.msgNotification ?? true
        pref.mail = data.preferences.emailSubscription ?? false
      }
    }
  } catch (error) {
    logger.error('加载用户资料失败:', error)
    toast('加载用户资料失败')
  }
}

onMounted(() => {
  checkLoginStatus()
  // 同步深色模式偏好
  pref.dark = getThemeMode() === 'dark'

  if (!isLoggedIn.value) return

  const userId = uni.getStorageSync('userId')
  if (userId === 'test-user-001') {
    nickname.value = '测试用户'
    phone.value = '13800138000'
    email.value = 'test@example.com'
    gender.value = '男'
    birth.value = '1990-01-01'
    region.value = '北京市'
    address.value = '北京市朝阳区'
    pristine.value = true
    return
  }
  loadProfile().then(() => (pristine.value = true))
})

async function pickAvatar() {
  if (!isLoggedIn.value) {
    toast('请先登录')
    return
  }
  try {
    const res = await new Promise<any>((resolve, reject) => {
      uni.chooseImage({ count: 1, success: resolve, fail: reject })
    })
    if (res.tempFilePaths && res.tempFilePaths.length > 0) {
      const uploadResponse = await userApi.uploadAvatar(res.tempFilePaths[0])
      if (uploadResponse.code === 200) {
        avatar.value = uploadResponse.data.avatarUrl
        toast('头像上传成功')
      }
    }
  } catch (error) {
    logger.error('头像上传失败:', error)
    toast('头像上传失败')
  }
}

function reset() {
  avatar.value = ''
  nickname.value = ''
  phone.value = ''
  email.value = ''
  gender.value = '男'
  birth.value = ''
  region.value = ''
  address.value = ''
  pref.msg = true
  pref.mail = false
  expand.value = false
  pwdOld.value = pwdNew.value = pwdNew2.value = ''
  pristine.value = true
}

async function save() {
  if (!checkLoginStatus()) {
    toast('登录已失效，请重新登录')
    setTimeout(() => uni.navigateTo({ url: '/pages/login/index' }), 1200)
    return
  }

  if (!pristine.value) {
    if (email.value && !/^([^\s@]+)@([^\s@]+)\.[^\s@]+$/.test(email.value)) {
      toast('邮箱格式不正确')
      return
    }
    if (phone.value && !/^(\+?\d{1,3})?\d{6,12}$/.test(phone.value)) {
      toast('手机格式不正确')
      return
    }
    try {
      const response = await userApi.updateProfile({
        nickname: nickname.value,
        phone: phone.value,
        email: email.value,
        gender: gender.value,
        birth: birth.value,
        region: region.value,
        address: address.value,
        preferences: {
          msgNotification: pref.msg,
          emailSubscription: pref.mail,
          darkMode: pref.dark,
        },
      })
      if (response.code === 200) {
        toast('保存成功')
        pristine.value = true
      }
    } catch (error: any) {
      logger.error('保存失败:', error)
      toast(formatError(error, '保存失败'))
    }
  }

  const wantPwd = pwdOld.value || pwdNew.value || pwdNew2.value
  if (wantPwd) {
    if (!pwdOld.value || pwdNew.value.length < 6 || pwdNew.value !== pwdNew2.value) {
      toast('请检查密码填写')
      return
    }
    try {
      const response = await userApi.changePassword({ oldPassword: pwdOld.value, newPassword: pwdNew.value })
      if (response.code === 200) {
        toast('密码修改成功')
        pwdOld.value = pwdNew.value = pwdNew2.value = ''
        expand.value = false
      }
    } catch (error: any) {
      logger.error('密码修改失败:', error)
      toast(formatError(error, '密码修改失败'))
    }
  }
}

function formatError(error: any, fallback: string) {
  const msg = error?.message || ''
  if (msg.includes('网络')) return '网络连接失败，请检查网络设置'
  if (msg.includes('登录') || msg.includes('过期')) return '登录已过期，请重新登录'
  if (msg.includes('服务器')) return '服务器错误，请稍后重试'
  if (msg.includes('原密码')) return '原密码错误，请重新输入'
  return msg ? `${fallback}: ${msg}` : fallback
}

function logout() {
  uni.showModal({
    title: '退出登录',
    content: '确定要退出当前账号吗？',
    success: (res) => {
      if (res.confirm) {
        clearLoginStatus()
        toast('已退出登录')
        setTimeout(() => uni.switchTab({ url: '/pages/home/index' }), 600)
      }
    },
  })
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
.profile-head {
  position: relative;
  overflow: hidden;
  display: flex;
  align-items: center;
  gap: $space-3;
  padding: $space-5 $space-4;
  border-radius: $radius-xl;
  background: linear-gradient(140deg, var(--c-primary), #3f86f1);
  box-shadow: var(--shadow-primary);
}
.profile-head__deco {
  position: absolute;
  top: -120rpx;
  right: -80rpx;
  width: 320rpx;
  height: 320rpx;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(255, 255, 255, 0.22), transparent 65%);
}
.avatar {
  position: relative;
  width: 132rpx;
  height: 132rpx;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.2);
  border: 4rpx solid rgba(255, 255, 255, 0.6);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  overflow: hidden;
}
.avatar__img {
  width: 100%;
  height: 100%;
}
.avatar__badge {
  position: absolute;
  right: -2rpx;
  bottom: -2rpx;
  width: 48rpx;
  height: 48rpx;
  border-radius: 50%;
  background: var(--c-accent);
  border: 3rpx solid #fff;
  display: flex;
  align-items: center;
  justify-content: center;
}
.profile-head__meta {
  position: relative;
  flex: 1;
  min-width: 0;
}
.profile-head__name {
  display: block;
  font-size: $fs-xl;
  font-weight: $fw-bold;
  color: #fff;
}
.profile-head__sub {
  display: block;
  font-size: $fs-sm;
  color: rgba(255, 255, 255, 0.9);
  margin-top: 4rpx;
}

/* 未登录 */
.login-prompt {
  margin-top: $space-4;
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
}
.login-prompt__icon {
  width: 120rpx;
  height: 120rpx;
  border-radius: 50%;
  background: var(--c-primary-soft);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: $space-3;
}
.login-prompt__title {
  font-size: $fs-lg;
  font-weight: $fw-bold;
  color: var(--c-ink);
}
.login-prompt__desc {
  font-size: $fs-sm;
  color: var(--c-ink-2);
  margin: $space-1 0 $space-4;
}
.login-prompt__btns {
  display: flex;
  gap: $space-2;
  width: 100%;
}

/* 区块 */
.section {
  margin-top: $space-5;
}
.row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: $space-2;
  min-height: 96rpx;
  padding: $space-2 $space-3;
  border-bottom: 2rpx solid var(--c-hairline);
}
.row--last {
  border-bottom: none;
}
.row--press {
  background: var(--c-surface-2);
}
.row__label {
  font-size: $fs-base;
  color: var(--c-ink);
  font-weight: $fw-medium;
  flex-shrink: 0;
}
.row__lead {
  display: flex;
  align-items: center;
  gap: $space-2;
}
.row__input {
  flex: 1;
  text-align: right;
  font-size: $fs-base;
  color: var(--c-ink);
}
.row__control {
  flex: 1;
  display: flex;
  justify-content: flex-end;
}
.row__trailing {
  display: flex;
  align-items: center;
  gap: 6rpx;
}
.row__hint {
  font-size: $fs-sm;
  color: var(--c-ink-3);
}
.picker-val {
  font-size: $fs-base;
  color: var(--c-ink);
  text-align: right;
}
.picker-val.placeholder {
  color: var(--c-ink-3);
}
.ph {
  color: var(--c-ink-3);
}

/* 底部 */
.footer {
  margin-top: $space-6;
  display: flex;
  flex-direction: column;
  gap: $space-3;
}
.footer__row {
  display: flex;
  gap: $space-2;
}
.footer__hint {
  text-align: center;
  font-size: $fs-xs;
  color: var(--c-ink-3);
}
</style>
