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
          <van-icon name="user-circle-o" size="64" color="#d46f14" />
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
  color: #17130f;
  background: #fbfaf5;
}

.top-bar {
  position: sticky;
  top: 0;
  z-index: 10;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 52px;
  padding: 0 16px;
  background: rgb(255 255 255 / 96%);
  border-bottom: 1px solid #eee6d7;
}

.top-title {
  font-size: 17px;
  font-weight: 700;
  letter-spacing: 0;
}

.icon-btn {
  display: inline-flex;
  width: 36px;
  height: 36px;
  padding: 0;
  font-size: 24px;
  color: #17130f;
  background: transparent;
  border: 0;
  align-items: center;
  justify-content: center;
}

.icon-btn-placeholder {
  width: 36px;
}

.login-container {
  max-width: 400px;
  padding: 26px 16px 0;
  margin: 0 auto;
}

.logo-section {
  padding: 26px 16px 24px;
  margin-bottom: 22px;
  overflow: hidden;
  text-align: center;
  background:
    radial-gradient(circle at 18% 8%, rgb(255 255 255 / 70%), transparent 38%),
    linear-gradient(135deg, #eadcc7 0%, #f6ebdc 54%, #ebe4d6 100%);
  border-radius: 12px;
  box-shadow: inset 0 1px 0 rgb(255 255 255 / 55%);
}

.logo-placeholder {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 86px;
  height: 86px;
  margin-bottom: 14px;
  background: #fffefb;
  border-radius: 50%;
  box-shadow: 0 1px 5px rgb(70 49 24 / 10%);
}

.welcome-text {
  margin: 0;
  font-size: 22px;
  font-weight: 800;
  color: #17120c;
}

.sub-text {
  margin: 8px 0 0;
  font-size: 14px;
  color: #6e5b4d;
}

.form-group {
  margin-bottom: 12px;
  
  :deep(.van-cell) {
    min-height: 54px;
    padding: 15px 14px;
    color: #17130f;
    background: #fffefb;
    border: 1px solid #eee4d5;
    border-radius: 12px;
    box-shadow: 0 1px 5px rgb(70 49 24 / 8%);

    &::after {
      display: none;
    }
  }

  :deep(.van-field__label) {
    width: 5em;
    color: #4b4036;
  }

  :deep(.van-field__control) {
    font-size: 15px;
    color: #17130f;

    &::placeholder {
      color: #a79a8d;
    }
  }

  :deep(.van-field__error-message) {
    color: #be3131;
  }
}

.password-toggle {
  font-size: 20px;
  color: #8f8174;
}

.submit-btn-wrapper {
  margin-top: 28px;
}

.login-btn {
  height: 52px;
  font-size: 18px;
  font-weight: 700;
  letter-spacing: 0;
  color: #fffdf9;
  background: linear-gradient(135deg, #f2992d 0%, #c96510 100%);
  border: 0;
  box-shadow: 0 8px 18px rgb(201 101 16 / 24%);

  &:active {
    transform: translateY(1px);
    box-shadow: 0 5px 12px rgb(201 101 16 / 20%);
  }
}

.register-link {
  margin-top: 32px;
  font-size: 14px;
  color: #6f5f52;
  text-align: center;
}

.link-text {
  font-weight: 700;
  color: #a64d08;
  cursor: pointer;
  
  &:active {
    opacity: 0.7;
  }
}

@media (width >= 480px) {
  .mobile-login {
    max-width: 420px;
    margin: 0 auto;
    border-right: 1px solid #eee5d8;
    border-left: 1px solid #eee5d8;
  }
}
</style>
