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
            label="出生年月日"
            placeholder="请选择出生年月日（选填）"
            is-link
            readonly
            @click="showDatePicker = true"
          />
        </div>

        <div class="form-group">
          <van-field
            v-model="form.genderText"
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
            v-model="form.educationText"
            name="education"
            label="文化程度"
            placeholder="请选择文化程度（选填）"
            is-link
            readonly
            @click="showEducationPicker = true"
          />
        </div>

        <div class="form-group">
          <van-field
            v-model="form.nativePlace"
            name="nativePlace"
            label="籍贯"
            placeholder="请输入籍贯（选填）"
          />
        </div>

        <div class="form-group">
          <van-field
            v-model="form.categoryText"
            name="category"
            label="分类"
            placeholder="请选择分类（选填）"
            is-link
            readonly
            @click="showCategoryPicker = true"
          />
        </div>

        <div class="form-group">
          <van-field
            v-model="form.address"
            name="address"
            label="地址"
            placeholder="请输入地址（选填）"
            rows="2"
            autosize
            type="textarea"
            maxlength="200"
            show-word-limit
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

    <!-- 文化程度选择器 -->
    <van-popup v-model:show="showEducationPicker" position="bottom" round>
      <van-picker
        :columns="educationPickerColumns"
        @confirm="onEducationConfirm"
        @cancel="showEducationPicker = false"
      />
    </van-popup>

    <!-- 分类选择器 -->
    <van-popup v-model:show="showCategoryPicker" position="bottom" round>
      <van-picker
        :columns="categoryPickerColumns"
        @confirm="onCategoryConfirm"
        @cancel="showCategoryPicker = false"
      />
    </van-popup>

    <!-- 错误提示弹层 -->
    <transition name="logout-fade">
      <div v-if="showErrorDialog" class="error-mask" @click.self="closeErrorDialog">
        <section
          class="error-dialog"
          role="dialog"
          aria-modal="true"
          aria-labelledby="errorDialogTitle"
        >
          <div class="error-dialog-icon">
            <van-icon name="warning-o" />
          </div>
          <h2 id="errorDialogTitle" class="error-dialog-title">注册失败</h2>
          <p class="error-dialog-text">{{ errorMessage }}</p>
          <div class="error-dialog-actions">
            <button
              v-if="isMobileExistsError"
              class="error-dialog-btn primary"
              type="button"
              @click="goToLogin"
            >
              去登录
            </button>
            <button
              class="error-dialog-btn cancel"
              type="button"
              @click="closeErrorDialog"
            >
              我知道了
            </button>
          </div>
        </section>
      </div>
    </transition>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { MobileAuthApi } from '@/api/fabaosi/mobile-auth'
import { MobileDictApi, type DictDataItem } from '@/api/fabaosi/mobile-dict'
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
const showEducationPicker = ref(false)
const showCategoryPicker = ref(false)

// 错误提示弹层
const showErrorDialog = ref(false)
const errorMessage = ref('')
const isMobileExistsError = ref(false)

const form = reactive({
  name: '',
  mobile: '',
  password: '',
  confirmPassword: '',
  birthday: '',
  gender: '',
  genderText: '',
  education: '',
  educationText: '',
  nativePlace: '',
  category: '',
  categoryText: '',
  address: '',
  buddhistExperience: ''
})

// 日期选择器
const currentDate = ref<string[]>(['2000', '01', '01'])
const minDate = new Date(1920, 0, 1)
const maxDate = new Date()

// 性别选项（value 与报名表单字段定义一致：man/woman，避免后续自动填充映射问题）
const genderOptions = ref([
  { text: '男', value: 'man' },
  { text: '女', value: 'woman' }
])

// 文化程度选项
const educationOptions = ref<DictDataItem[]>([])

// 分类选项
const categoryOptions = ref<DictDataItem[]>([])

// 文化程度选择器 columns
const educationPickerColumns = computed(() => {
  return educationOptions.value.map(item => ({
    text: item.label,
    value: item.value
  }))
})

// 分类选择器 columns
const categoryPickerColumns = computed(() => {
  return categoryOptions.value.map(item => ({
    text: item.label,
    value: item.value
  }))
})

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
    form.genderText = selectedOptions[0].text
  }
  showGenderPicker.value = false
}

const onEducationConfirm = ({ selectedOptions }: any) => {
  if (selectedOptions && selectedOptions[0]) {
    form.education = selectedOptions[0].value
    form.educationText = selectedOptions[0].text
  }
  showEducationPicker.value = false
}

const onCategoryConfirm = ({ selectedOptions }: any) => {
  if (selectedOptions && selectedOptions[0]) {
    form.category = selectedOptions[0].value
    form.categoryText = selectedOptions[0].text
  }
  showCategoryPicker.value = false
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
      education: form.education || undefined,
      nativePlace: form.nativePlace || undefined,
      address: form.address || undefined,
      buddhistExperience: form.buddhistExperience || undefined,
      category: form.category || undefined
    })

    // 注册成功，自动登录
    showToast({
      message: '注册成功',
      duration: 1500
    })

    // 保存token（注册接口已返回完整的登录信息，用户已自动登录）
    if (result) {
      setMobileToken(result)
    }

    // 延迟返回到之前的页面（如活动详情页）
    // 使用 window.location.href 整页跳转，确保页面重新加载后能正确读取到本地 Token
    setTimeout(() => {
      const redirect = route.query.redirect as string
      if (redirect) {
        window.location.href = decodeURIComponent(redirect)
      } else {
        window.location.href = document.referrer || '/mobile/activity/list'
      }
    }, 1500)
  } catch (error: any) {
    let msg = '注册失败'
    
    // 处理后端返回的错误信息
    if (error?.response?.data?.msg) {
      msg = error.response.data.msg
    } else if (error?.message) {
      msg = error.message
    }
    
    // 针对手机号已注册的特殊处理
    if (msg.includes('手机号') || msg.includes('已注册')) {
      errorMessage.value = '该手机号已注册，请直接登录或使用其他手机号'
      isMobileExistsError.value = true
    } else {
      errorMessage.value = msg
      isMobileExistsError.value = false
    }
    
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

const goToLogin = () => {
  const redirect = route.query.redirect as string
  if (redirect) {
    router.push(`/mobile/user/login?redirect=${encodeURIComponent(redirect)}`)
  } else {
    router.push('/mobile/user/login')
  }
}

// 关闭错误弹层
const closeErrorDialog = () => {
  showErrorDialog.value = false
}

// 加载文化程度字典数据
const loadEducationDict = async () => {
  try {
    educationOptions.value = await MobileDictApi.getDictDataByType('fabaosi_education')
  } catch (error) {
    console.error('加载文化程度字典失败:', error)
  }
}

// 加载分类字典数据
const loadCategoryDict = async () => {
  try {
    categoryOptions.value = await MobileDictApi.getDictDataByType('fabaosi_resident_category')
  } catch (error) {
    console.error('加载分类字典失败:', error)
  }
}

// 组件挂载时加载字典
onMounted(() => {
  loadEducationDict()
  loadCategoryDict()
})
</script>

<style scoped lang="scss">
.mobile-register {
  position: relative;
  height: 100vh;
  overflow: hidden;
  color: #17130f;
  background: #fbfaf5;
}

.top-bar {
  position: absolute;
  top: 0;
  right: 0;
  left: 0;
  z-index: 10;
  display: flex;
  height: 52px;
  padding: 0 16px;
  background: rgb(255 255 255 / 96%);
  border-bottom: 1px solid #eee6d7;
  align-items: center;
  justify-content: space-between;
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

.register-container {
  height: 100%;
  max-width: 400px;
  padding: 72px 16px 32px;
  margin: 0 auto;
  overflow: hidden auto;
  -webkit-overflow-scrolling: touch;
  scroll-behavior: smooth;
  -ms-overflow-style: none;
  scrollbar-width: none;

  &::-webkit-scrollbar {
    display: none;
  }
}

.header-section {
  padding: 20px 16px;
  margin-bottom: 16px;
  overflow: hidden;
  background:
    radial-gradient(circle at 18% 8%, rgb(255 255 255 / 70%), transparent 38%),
    linear-gradient(135deg, #eadcc7 0%, #f6ebdc 54%, #ebe4d6 100%);
  border-radius: 12px;
  box-shadow: inset 0 1px 0 rgb(255 255 255 / 55%);
}

.title-text {
  margin: 0;
  font-size: 20px;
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
    width: 6em;
    color: #4b4036;
  }

  // 必填字段红色星号样式
  :deep(.van-field--required) {
    .van-field__label::before {
      margin-right: 2px;
      color: #d46f14;
      content: '*';
    }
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

  :deep(.van-field__word-limit) {
    color: #8f8174;
  }
}

.password-toggle {
  font-size: 20px;
  color: #8f8174;
}

.submit-btn-wrapper {
  margin-top: 26px;
}

.register-btn {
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

.login-link {
  padding-bottom: 40px;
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

:deep(.van-popup) {
  background: #fffefb;
}

@media (width >= 480px) {
  .mobile-register {
    max-width: 420px;
    margin: 0 auto;
    border-right: 1px solid #eee5d8;
    border-left: 1px solid #eee5d8;
  }
}

// 错误提示弹层样式
.error-mask {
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

.error-dialog {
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

.error-dialog-icon {
  display: inline-flex;
  width: 50px;
  height: 50px;
  margin-bottom: 14px;
  font-size: 28px;
  color: #c96510;
  background: #fff3df;
  border-radius: 50%;
  align-items: center;
  justify-content: center;
}

.error-dialog-title {
  margin: 0;
  font-size: 18px;
  font-weight: 800;
  line-height: 1.25;
  color: #17120c;
}

.error-dialog-text {
  margin: 9px 8px 0;
  font-size: 13px;
  line-height: 1.55;
  color: #6f5f50;
}

.error-dialog-actions {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px;
  margin-top: 22px;
}

.error-dialog-btn {
  height: 42px;
  padding: 0 12px;
  font-size: 15px;
  font-weight: 700;
  border: 0;
  border-radius: 999px;

  &:disabled {
    opacity: 0.72;
  }
}

.error-dialog-btn.cancel {
  color: #6f5f52;
  background: #f7f3ea;
  border: 1px solid #eadcca;
}

.error-dialog-btn.primary {
  color: #fffdf9;
  background: linear-gradient(135deg, #f2992d 0%, #c96510 100%);
  box-shadow: 0 8px 18px rgb(201 101 16 / 22%);
}

.logout-fade-enter-active,
.logout-fade-leave-active {
  transition: opacity 0.18s ease;

  .error-dialog {
    transition:
      transform 0.18s ease,
      opacity 0.18s ease;
  }
}

.logout-fade-enter-from,
.logout-fade-leave-to {
  opacity: 0;

  .error-dialog {
    opacity: 0;
    transform: translateY(10px) scale(0.98);
  }
}
</style>
