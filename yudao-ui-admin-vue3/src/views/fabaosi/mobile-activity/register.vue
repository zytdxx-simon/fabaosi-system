<template>
  <div class="mobile-register">
    <header class="top-bar">
      <button class="icon-btn" type="button" aria-label="返回" @click="goBack">
        <van-icon name="arrow-left" />
      </button>
      <div class="top-title">用户注册</div>
      <div class="icon-btn-placeholder"></div>
    </header>

    <main class="register-container">
      <div class="header-section">
        <p class="title-text">创建账号</p>
        <p class="sub-text">注册后即可报名活动和享受更多服务</p>
      </div>

      <van-form @submit="onRegister" class="register-form">
        <div class="form-group">
          <van-field
            v-model="form.name"
            name="name"
            label="姓名"
            placeholder="请输入真实姓名"
            required
            :rules="[{ required: true, message: '请输入姓名' }]"
          />
        </div>

        <div class="form-group">
          <van-field
            v-model="form.mobile"
            name="mobile"
            label="手机号"
            placeholder="请输入手机号"
            type="tel"
            maxlength="11"
            required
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
            placeholder="至少6位密码"
            required
            :rules="[
              { required: true, message: '请输入密码' },
              { pattern: /^.{6,}$/, message: '密码至少6位' }
            ]"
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

        <div class="form-group">
          <van-field
            v-model="form.confirmPassword"
            :type="showConfirmPassword ? 'text' : 'password'"
            name="confirmPassword"
            label="确认密码"
            placeholder="请再次输入密码"
            required
            :rules="[{ required: true, message: '请确认密码' }]"
          >
            <template #right-icon>
              <van-icon
                :name="showConfirmPassword ? 'eye-o' : 'closed-eye'"
                class="password-toggle"
                @click="showConfirmPassword = !showConfirmPassword"
              />
            </template>
          </van-field>
        </div>

        <div class="form-group">
          <van-field
            v-model="form.birthday"
            name="birthday"
            label="生日"
            placeholder="请选择生日（选填）"
            is-link
            readonly
            @click="showDatePicker = true"
          />
        </div>

        <div class="form-group">
          <van-field
            :model-value="form.gender === 'male' ? '男' : form.gender === 'female' ? '女' : ''"
            name="gender"
            label="性别"
            placeholder="请选择性别（选填）"
            is-link
            readonly
            @click="showGenderPicker = true"
          />
        </div>

        <div class="form-group">
          <van-field
            v-model="form.buddhistExperience"
            name="buddhistExperience"
            label="学佛经历"
            type="textarea"
            rows="3"
            autosize
            placeholder="请简要描述您的学佛经历（选填）"
            maxlength="500"
            show-word-limit
          />
        </div>

        <div class="submit-btn-wrapper">
          <van-button
            round
            block
            native-type="submit"
            :loading="loading"
            loading-text="注册中..."
            class="register-btn"
          >
            注册
          </van-button>
        </div>
      </van-form>

      <div class="login-link">
        已有账号？
        <span class="link-text" @click="goToLogin">去登录</span>
      </div>
    </main>

    <!-- 日期选择器 -->
    <van-popup v-model:show="showDatePicker" position="bottom" round>
      <van-date-picker
        v-model="currentDate"
        :min-date="minDate"
        :max-date="maxDate"
        @confirm="onDateConfirm"
        @cancel="showDatePicker = false"
      />
    </van-popup>

    <!-- 性别选择器 -->
    <van-popup v-model:show="showGenderPicker" position="bottom" round>
      <van-picker
        :columns="genderOptions"
        @confirm="onGenderConfirm"
        @cancel="showGenderPicker = false"
      />
    </van-popup>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { MobileAuthApi } from '@/api/fabaosi/mobile-auth'
import { setMobileToken } from '@/utils/mobile-auth'
import { showToast } from 'vant'

defineOptions({ name: 'MobileRegister' })

const router = useRouter()
const route = useRoute()
const loading = ref(false)
const showPassword = ref(false)
const showConfirmPassword = ref(false)
const showDatePicker = ref(false)
const showGenderPicker = ref(false)

const form = reactive({
  name: '',
  mobile: '',
  password: '',
  confirmPassword: '',
  birthday: '',
  gender: '',
  buddhistExperience: ''
})

// 日期选择器
const currentDate = ref<string[]>(['2000', '01', '01'])
const minDate = new Date(1920, 0, 1)
const maxDate = new Date()

// 性别选项
const genderOptions = ref([
  { text: '男', value: 'male' },
  { text: '女', value: 'female' }
])

const onDateConfirm = ({ selectedValues }: any) => {
  if (selectedValues) {
    const year = selectedValues[0]
    const month = String(selectedValues[1]).padStart(2, '0')
    const day = String(selectedValues[2]).padStart(2, '0')
    form.birthday = `${year}-${month}-${day}`
  }
  showDatePicker.value = false
}

const onGenderConfirm = ({ selectedOptions }: any) => {
  if (selectedOptions && selectedOptions[0]) {
    form.gender = selectedOptions[0].value
  }
  showGenderPicker.value = false
}

const onRegister = async () => {
  // 验证两次密码一致
  if (form.password !== form.confirmPassword) {
    showToast('两次密码输入不一致')
    return
  }

  loading.value = true
  try {
    const result = await MobileAuthApi.register({
      name: form.name,
      mobile: form.mobile,
      password: form.password,
      birthday: form.birthday || undefined,
      gender: form.gender || undefined,
      buddhistExperience: form.buddhistExperience || undefined
    })

    // 存储Token
    setMobileToken(result)

    showToast({
      message: '注册成功',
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
    const msg = error?.message || '注册失败'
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

const goToLogin = () => {
  const redirect = route.query.redirect as string
  if (redirect) {
    router.push(`/mobile/user/login?redirect=${encodeURIComponent(redirect)}`)
  } else {
    router.push('/mobile/user/login')
  }
}
</script>

<style scoped lang="scss">
.mobile-register {
  position: relative;
  height: 100vh;
  overflow: hidden;
  background: #1b1b1b;
  color: #f3f3f3;
}

.top-bar {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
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

.register-container {
  height: 100%;
  overflow-y: auto;
  overflow-x: hidden;
  -webkit-overflow-scrolling: touch;
  scroll-behavior: smooth;
  padding: 132px 22px 40px;
  max-width: 400px;
  margin: 0 auto;

  &::-webkit-scrollbar {
    display: none;
  }

  -ms-overflow-style: none;
  scrollbar-width: none;
}

.header-section {
  text-align: center;
  margin-bottom: 32px;
}

.title-text {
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
    width: 6em;
  }

  // 必填字段红色星号样式
  :deep(.van-field--required) {
    .van-field__label::before {
      content: '*';
      color: #ee0a24;
      margin-right: 2px;
    }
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

  :deep(.van-field__word-limit) {
    color: #777169;
  }
}

.password-toggle {
  color: #8c8c8c;
  font-size: 20px;
}

.submit-btn-wrapper {
  margin-top: 32px;
}

.register-btn {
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

.login-link {
  margin-top: 32px;
  padding-bottom: 40px;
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
