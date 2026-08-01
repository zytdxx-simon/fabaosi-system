<template>
  <div class="mobile-edit-profile">
    <header class="top-bar">
      <button class="icon-btn" type="button" aria-label="返回" @click="goBack">
        <van-icon name="arrow-left" />
      </button>
      <div class="top-title">编辑资料</div>
      <div class="icon-btn-placeholder"></div>
    </header>

    <main class="edit-container">
      <div class="header-section">
        <p class="title-text">修改个人信息</p>
        <p class="sub-text">除手机号外的其他信息均可修改</p>
      </div>

      <van-form @submit="onSubmit" class="edit-form">
        <!-- 头像上传 -->
        <div class="form-group avatar-group">
          <div class="avatar-label">头像</div>
          <div class="avatar-upload">
            <van-image
              v-if="form.avatar"
              :src="form.avatar"
              fit="cover"
              class="avatar-preview"
              @click="chooseAvatar"
            />
            <div v-else class="avatar-placeholder" @click="chooseAvatar">
              <van-icon name="photograph" size="40" />
              <span>点击上传</span>
            </div>
          </div>
        </div>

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
            v-model="displayMobile"
            name="mobile"
            label="手机号"
            placeholder="手机号不可修改"
            disabled
            readonly
          />
        </div>

        <div class="form-group">
          <van-field
            v-model="form.nickname"
            name="nickname"
            label="法名"
            placeholder="请输入法名（选填）"
          />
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
            :model-value="getEducationLabel(form.education)"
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
            v-model="form.address"
            name="address"
            label="地址"
            placeholder="请输入地址（选填）"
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
            loading-text="保存中..."
            class="save-btn"
          >
            保存修改
          </van-button>
        </div>
      </van-form>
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
        :columns="educationOptions"
        @confirm="onEducationConfirm"
        @cancel="showEducationPicker = false"
      />
    </van-popup>

    <!-- 文件上传（隐藏） -->
    <input
      ref="fileInput"
      type="file"
      accept="image/*"
      style="display: none"
      @change="onFileChange"
    />
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { MobileProfileApi, type UserProfileVO } from '@/api/fabaosi/mobile-profile'
import { showToast, showLoadingToast, closeToast } from 'vant'
import { isMobileTokenValid } from '@/utils/mobile-auth'
import axios from 'axios'
import { getMobileToken } from '@/utils/mobile-auth'
import { config } from '@/config/axios/config'

defineOptions({ name: 'MobileEditProfile' })

const router = useRouter()
const route = useRoute()
const loading = ref(false)
const showDatePicker = ref(false)
const showGenderPicker = ref(false)
const fileInput = ref<HTMLInputElement>()

const form = reactive({
  name: '',
  mobile: '',
  nickname: '',
  avatar: '',
  birthday: '',
  gender: '',
  education: '',
  address: '',
  buddhistExperience: ''
})

const displayMobile = ref('')

// 日期选择器
const currentDate = ref<string[]>(['2000', '01', '01'])
const minDate = new Date(1920, 0, 1)
const maxDate = new Date()

// 性别选项
const genderOptions = ref([
  { text: '男', value: 'male' },
  { text: '女', value: 'female' }
])

// 文化程度选择器
const showEducationPicker = ref(false)
const educationOptions = ref([
  { text: '小学', value: 'primary_school' },
  { text: '初中', value: 'junior_high_school' },
  { text: '高中', value: 'senior_high_school' },
  { text: '中专', value: 'secondary_specialized' },
  { text: '大专', value: 'junior_college' },
  { text: '本科', value: 'bachelor' },
  { text: '硕士', value: 'master' },
  { text: '博士', value: 'doctor' }
])

onMounted(async () => {
  // 检查移动端token
  if (!isMobileTokenValid()) {
    router.push('/mobile/user/login?redirect=' + encodeURIComponent('/mobile/profile/edit'))
    return
  }

  try {
    const profile = await MobileProfileApi.getProfile()
    form.name = profile.name || ''
    form.mobile = profile.mobile || ''
    displayMobile.value = profile.mobile || ''
    form.nickname = profile.nickname || ''
    form.avatar = profile.avatar || ''
    form.birthday = profile.birthday || ''
    form.gender = profile.gender || ''
    form.education = profile.education || ''
    form.address = profile.address || ''
    form.buddhistExperience = profile.buddhistExperience || ''

    if (profile.birthday) {
      // 处理多种日期格式：'1978-01-30' 或 '1978,1,30' 或 [1978,1,30]
      let birthdayStr = profile.birthday
      
      // 如果是数组格式 [1978,1,30] 或字符串 '1978,1,30'
      if (Array.isArray(birthdayStr)) {
        const year = birthdayStr[0]
        const month = String(birthdayStr[1]).padStart(2, '0')
        const day = String(birthdayStr[2]).padStart(2, '0')
        birthdayStr = `${year}-${month}-${day}`
      } else if (birthdayStr.includes(',')) {
        // 字符串格式 '1978,1,30'
        const parts = birthdayStr.split(',')
        const year = parts[0].trim()
        const month = String(parts[1].trim()).padStart(2, '0')
        const day = String(parts[2].trim()).padStart(2, '0')
        birthdayStr = `${year}-${month}-${day}`
      }
      
      const date = new Date(String(birthdayStr).replace('T', ' ').replace(/-/g, '/'))
      if (!isNaN(date.getTime())) {
        currentDate.value = [
          String(date.getFullYear()),
          String(date.getMonth() + 1).padStart(2, '0'),
          String(date.getDate()).padStart(2, '0')
        ]
        form.birthday = birthdayStr.includes(',') ? 
          `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}` : 
          birthdayStr
      }
    }
  } catch (error) {
    console.error('加载用户信息失败:', error)
    showToast('加载用户信息失败')
  }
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
  }
  showGenderPicker.value = false
}

// 获取文化程度的显示标签
const getEducationLabel = (value: string) => {
  if (!value) return ''
  const option = educationOptions.value.find(opt => opt.value === value)
  return option ? option.text : value
}

// 文化程度选择确认
const onEducationConfirm = ({ selectedOptions }: any) => {
  if (selectedOptions && selectedOptions[0]) {
    form.education = selectedOptions[0].value
  }
  showEducationPicker.value = false
}

const chooseAvatar = () => {
  fileInput.value?.click()
}

const onFileChange = async (event: Event) => {
  const input = event.target as HTMLInputElement
  const file = input.files?.[0]
  if (!file) return

  // 验证文件类型
  if (!file.type.startsWith('image/')) {
    showToast('请选择图片文件')
    return
  }

  // 验证文件大小（5MB）
  if (file.size > 5 * 1024 * 1024) {
    showToast('图片大小不能超过5MB')
    return
  }

  showLoadingToast({
    message: '上传中...',
    forbidClick: true,
    duration: 0
  })

  try {
    // 使用系统已有的文件上传接口
    const appBaseUrl = import.meta.env.VITE_BASE_URL + '/app-api'
    const formData = new FormData()
    formData.append('file', file)
    formData.append('directory', 'avatar') // 指定上传目录

    const response = await axios.post(`${appBaseUrl}/infra/file/upload`, formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
        'Authorization': `Bearer ${getMobileToken()}`
      },
      timeout: config.request_timeout
    })

    const res = response.data
    if (res.code === 0 || res.code === 200) {
      form.avatar = res.data
      showToast('上传成功')
    } else {
      throw new Error(res.msg || '上传失败')
    }
  } catch (error) {
    console.error('上传头像失败:', error)
    showToast('上传失败，请重试')
  } finally {
    closeToast()
    // 清空input，允许重复选择同一文件
    input.value = ''
  }
}

const onSubmit = async () => {
  loading.value = true
  try {
    await MobileProfileApi.updateProfile({
      name: form.name,
      nickname: form.nickname || undefined,
      avatar: form.avatar || undefined,
      birthday: form.birthday || undefined,
      gender: form.gender || undefined,
      education: form.education || undefined,
      address: form.address || undefined,
      buddhistExperience: form.buddhistExperience || undefined
    })

    showToast({
      message: '保存成功',
      duration: 1000
    })

    // 返回我的页面
    setTimeout(() => {
      router.push('/mobile/profile')
    }, 1000)
  } catch (error: any) {
    const msg = error?.message || '保存失败'
    showToast({
      message: msg,
      duration: 2000
    })
  } finally {
    loading.value = false
  }
}

const goBack = () => {
  router.push('/mobile/profile')
}
</script>

<style scoped lang="scss">


@media (width >= 480px) {
  .mobile-edit-profile {
    max-width: 420px;
    margin: 0 auto;
    border-right: 1px solid #eee5d8;
    border-left: 1px solid #eee5d8;
  }
}

.mobile-edit-profile {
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

.edit-container {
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

  :deep(.van-field__control:disabled) {
    color: #9b8c7d;
    -webkit-text-fill-color: #9b8c7d;
  }
}

// 头像上传样式
.avatar-group {
  display: flex;
  align-items: center;
  padding: 15px 14px;
  background: #fffefb;
  border: 1px solid #eee4d5;
  border-radius: 12px;
  box-shadow: 0 1px 5px rgb(70 49 24 / 8%);
}

.avatar-label {
  width: 6em;
  font-size: 15px;
  color: #4b4036;
  flex-shrink: 0;
}

.avatar-upload {
  flex: 1;
  display: flex;
  justify-content: center;
}

.avatar-preview,
.avatar-placeholder {
  width: 80px;
  height: 80px;
  overflow: hidden;
  cursor: pointer;
  border-radius: 50%;
}

.avatar-preview {
  :deep(.van-image) {
    width: 100%;
    height: 100%;
  }
}

.avatar-placeholder {
  display: flex;
  font-size: 12px;
  color: #8f8174;
  background: #f7f3ea;
  border: 1px dashed #d9c6aa;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;

  &:active {
    opacity: 0.7;
  }
}

.submit-btn-wrapper {
  margin-top: 26px;
}

.save-btn {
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

:deep(.van-popup) {
  background: #fffefb;
}
</style>
