<template>
  <div class="mobile-login">
    <header class="top-bar">
      <button class="icon-btn" type="button" aria-label="返回" @click="goBack">
        <van-icon name="arrow-left" />
      </button>
      <div class="top-title">用户登录</div>
      <div class="icon-btn-placeholder"></div>
    </header>

    <main class="login-container">
      <div class="logo-section">
        <div class="logo-placeholder">
          <van-icon name="user-circle-o" size="64" color="#d7aa4d" />
        </div>
        <p class="welcome-text">欢迎回来</p>
        <p class="sub-text">登录后享受更多服务</p>
      </div>

      <van-form @submit="onLogin" class="login-form">
        <div class="form-group">
          <van-field
            v-model="form.mobile"
            name="mobile"
            label="手机号"
            placeholder="请输入手机号"
            type="tel"
            maxlength="11"
            :rules="[
              { required: true, message: '请输入手机号' },
              { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号' }
            ]"
          />
        </div>

        <div class="form-group">
          <van-field
            v-model="form.password"
            :type="showPassword ? 'text' : 'password'"
            name="password"
            label="密码"
            placeholder="请输入密码"
            :rules="[{ required: true, message: '请输入密码' }]"
          >
            <template #right-icon>
              <van-icon
                :name="showPassword ? 'eye-o' : 'closed-eye'"
                class="password-toggle"
                @click="showPassword = !showPassword"
              />
            </template>
          </van-field>
        </div>

        <div class="submit-btn-wrapper">
          <van-button
            round
            block
            native-type="submit"
            :loading="loading"
            loading-text="登录中..."
            class="login-btn"
          >
            登录
          </van-button>
        </div>
      </van-form>

      <div class="register-link">
        没有账号？
        <span class="link-text" @click="goToRegister">立即注册</span>
      </div>
    </main>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { MobileAuthApi } from '@/api/fabaosi/mobile-auth'
import { setMobileToken } from '@/utils/mobile-auth'
import { showToast } from 'vant'

defineOptions({ name: 'MobileLogin' })

const router = useRouter()
const route = useRoute()
const loading = ref(false)
const showPassword = ref(false)

const form = reactive({
  mobile: '',
  password: ''
})

const onLogin = async () => {
  loading.value = true
  try {
    const result = await MobileAuthApi.login({
      mobile: form.mobile,
      password: form.password
    })

    // 存储Token
    setMobileToken(result)

    showToast({
      message: '登录成功',
      duration: 1000
    })

    // 跳转到来源页面或活动列表
    const redirect = route.query.redirect as string
    if (redirect) {
      window.location.href = decodeURIComponent(redirect)
    } else {
      window.location.href = '/mobile/activity/list'
    }
  } catch (error: any) {
    const msg = error?.message || '登录失败'
    showToast({
      message: msg,
      duration: 2000
    })
  } finally {
    loading.value = false
  }
}

const goBack = () => {
  const redirect = route.query.redirect as string
  if (redirect) {
    window.location.href = decodeURIComponent(redirect)
  } else {
    router.back()
  }
}

const goToRegister = () => {
  const redirect = route.query.redirect as string
  if (redirect) {
    router.push(`/mobile/user/register?redirect=${encodeURIComponent(redirect)}`)
  } else {
    router.push('/mobile/user/register')
  }
}
</script>

<style scoped lang="scss">
.mobile-login {
  min-height: 100vh;
  background: #1b1b1b;
  color: #f3f3f3;
}

.top-bar {
  position: sticky;
  top: 0;
  z-index: 10;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 92px;
  padding: 28px 18px 0;
  background: #5a5a5a;
}

.top-title {
  font-size: 22px;
  font-weight: 500;
  letter-spacing: 1px;
}

.icon-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  padding: 0;
  border: 0;
  background: transparent;
  color: #f5f5f5;
  font-size: 28px;
}

.icon-btn-placeholder {
  width: 36px;
}

.login-container {
  padding: 40px 22px 0;
  max-width: 400px;
  margin: 0 auto;
}

.logo-section {
  text-align: center;
  margin-bottom: 40px;
}

.logo-placeholder {
  margin-bottom: 16px;
}

.welcome-text {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
  color: #f2f2f2;
}

.sub-text {
  margin: 8px 0 0;
  font-size: 14px;
  color: #8c8c8c;
}

.form-group {
  margin-bottom: 16px;
  
  :deep(.van-cell) {
    background: rgba(255, 255, 255, 0.06);
    border: 1px solid rgba(255, 255, 255, 0.08);
    border-radius: 16px;
    color: #f3efe7;
    padding: 14px;

    &::after {
      display: none;
    }
  }

  :deep(.van-field__label) {
    color: #cfc6b8;
    width: 5em;
  }

  :deep(.van-field__control) {
    color: #f3efe7;
    font-size: 15px;

    &::placeholder {
      color: #777169;
    }
  }

  :deep(.van-field__error-message) {
    color: #ffb3a7;
  }
}

.password-toggle {
  color: #8c8c8c;
  font-size: 20px;
}

.submit-btn-wrapper {
  margin-top: 32px;
}

.login-btn {
  height: 52px;
  border: 0;
  background: linear-gradient(135deg, #f0c35f 0%, #b98023 100%);
  color: #1d1609;
  font-size: 18px;
  font-weight: 700;
  letter-spacing: 1px;
  box-shadow: 0 10px 24px rgba(185, 128, 35, 0.34);

  &:active {
    transform: translateY(1px);
    box-shadow: 0 6px 16px rgba(185, 128, 35, 0.28);
  }
}

.register-link {
  margin-top: 32px;
  text-align: center;
  font-size: 14px;
  color: #8c8c8c;
}

.link-text {
  color: #d7aa4d;
  font-weight: 500;
  cursor: pointer;
  
  &:active {
    opacity: 0.7;
  }
}
</style>
