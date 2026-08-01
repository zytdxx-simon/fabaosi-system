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

    <!-- 错误弹层 -->
    <transition name="logout-fade">
      <div v-if="showErrorDialog" class="logout-mask" @click.self="closeErrorDialog">
        <section
          class="logout-dialog error-dialog"
          role="dialog"
          aria-modal="true"
        >
          <div class="error-dialog-header">
            <van-icon name="warning-o" size="24" color="#ee0a24" />
            <h2 class="error-dialog-title">登录失败</h2>
          </div>
          
          <div class="error-dialog-content">
            <p class="error-message">{{ errorMessage }}</p>
          </div>

          <div class="error-dialog-actions">
            <button
              class="logout-dialog-btn confirm"
              type="button"
              @click="closeErrorDialog"
            >
              知道了
            </button>
          </div>
        </section>
      </div>
    </transition>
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

// 错误弹层
const showErrorDialog = ref(false)
const errorMessage = ref('')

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
    // 获取错误信息
    errorMessage.value = error?.message || error?.response?.data?.msg || '登录失败，请稍后重试'
    showErrorDialog.value = true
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

// 关闭错误弹层
const closeErrorDialog = () => {
  showErrorDialog.value = false
  errorMessage.value = ''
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

// 错误弹层样式
.logout-mask {
  position: fixed;
  inset: 0;
  z-index: 300;
  display: flex;
  padding: 22px;
  background: rgb(20 16 12 / 46%);
  backdrop-filter: blur(2px);
  align-items: center;
  justify-content: center;
}

.logout-dialog {
  width: min(310px, 100%);
  padding: 24px 18px 18px;
  overflow: hidden;
  text-align: center;
  background:
    radial-gradient(circle at 18% 8%, rgb(255 255 255 / 72%), transparent 38%),
    linear-gradient(135deg, #fffefb 0%, #f6ecdd 100%);
  border: 1px solid #eadcca;
  border-radius: 16px;
  box-shadow: 0 18px 42px rgb(70 49 24 / 24%);
}

.error-dialog {
  width: min(340px, 90%);
  padding: 0;
  text-align: left;
}

.error-dialog-header {
  padding: 20px 18px 14px;
  border-bottom: 1px solid #e8dcc8;
  display: flex;
  align-items: center;
  gap: 10px;
}

.error-dialog-title {
  margin: 0;
  font-size: 16px;
  font-weight: 700;
  line-height: 1.3;
  color: #17120c;
  flex: 1;
}

.error-dialog-content {
  padding: 20px 18px;
  min-height: 60px;
}

.error-message {
  margin: 0;
  font-size: 14px;
  line-height: 1.6;
  color: #c96510;
  font-weight: 600;
  word-break: break-word;
}

.error-dialog-actions {
  padding: 14px 18px 18px;
  border-top: 1px solid #e8dcc8;
}

.error-dialog-actions .logout-dialog-btn {
  width: 100%;
}

.logout-dialog-btn {
  height: 42px;
  padding: 0 12px;
  font-size: 15px;
  font-weight: 700;
  border: 0;
  border-radius: 999px;
  cursor: pointer;
  transition: all 0.2s ease;

  &:disabled {
    opacity: 0.72;
  }

  &:active {
    transform: scale(0.98);
  }
}

.logout-dialog-btn.confirm {
  color: #fffdf9;
  background: linear-gradient(135deg, #f2992d 0%, #c96510 100%);
  box-shadow: 0 8px 18px rgb(201 101 16 / 22%);
}

.logout-fade-enter-active,
.logout-fade-leave-active {
  transition: opacity 0.18s ease;

  .logout-dialog {
    transition:
      transform 0.18s ease,
      opacity 0.18s ease;
  }
}

.logout-fade-enter-from,
.logout-fade-leave-to {
  opacity: 0;

  .logout-dialog {
    opacity: 0;
    transform: translateY(10px) scale(0.98);
  }
}
</style>
