<template>
  <div class="mobile-activity-registration">
    <header class="detail-nav">
      <button class="nav-btn" type="button" aria-label="返回" @click="goBack">
        <van-icon name="arrow-left" />
      </button>
      <button class="nav-btn" type="button" aria-label="活动详情" @click="goToDetail">
        <van-icon name="description-o" />
      </button>
    </header>

    <main class="scroll-container" v-loading="loading">
      <article class="registration-shell">
        <section class="activity-hero">
          <p class="eyebrow">活动报名</p>
          <h1 class="activity-title">{{ activity.title }}</h1>
          <div class="activity-meta">
            <span v-if="activity.author" class="meta-item author">{{ activity.author }}</span>
            <span v-if="activity.createTime" class="meta-item">{{ formatDateTime(activity.createTime) }}</span>
            <span class="meta-item">参与 {{ activity.participantCount || 0 }} 人</span>
          </div>
        </section>

        <section v-if="activity.coverImage" class="cover-section">
          <van-image :src="activity.coverImage" fit="cover" class="cover-image" />
        </section>

        <section v-if="registrationForm" class="form-card">
          <div class="form-header">
            <span class="form-kicker">Registration</span>
            <h2 class="form-title">填写报名信息</h2>
            <p class="form-tip">请确认信息准确，带星号字段为必填。</p>
          </div>

          <!-- 调试信息：显示当前用户的学佛经历 -->
          <div class="debug-info" style="background: #fff3cd; padding: 10px; margin-bottom: 15px; border-radius: 8px; font-size: 12px;">
            <strong>调试信息：</strong><br>
            用户学佛经历: {{ currentUser?.buddhistExperience || '(空)' }}<br>
            <button @click="showDebugDetails = !showDebugDetails" style="margin-top: 5px; padding: 4px 8px; background: #007bff; color: white; border: none; border-radius: 4px; cursor: pointer;">
              {{ showDebugDetails ? '隐藏' : '显示' }}详细信息
            </button>
            <div v-if="showDebugDetails" style="margin-top: 8px; background: white; padding: 8px; border-radius: 4px;">
              <pre style="margin: 0; font-size: 11px; overflow-x: auto;">{{ JSON.stringify(currentUser, null, 2) }}</pre>
            </div>
          </div>

          <van-form @submit="onSubmit" class="registration-form">
            <div v-for="field in registrationForm.fields" :key="field.id" class="form-field">
              <van-field
                v-if="field.widgetType === 'INPUT'"
                v-model="formData['field_' + field.fieldCode]"
                :label="field.label"
                :placeholder="field.placeholder || '请输入' + field.label"
                :required="field.required"
                :maxlength="field.maxLength"
              />

              <van-field
                v-else-if="field.widgetType === 'TEXTAREA'"
                v-model="formData['field_' + field.fieldCode]"
                :label="field.label"
                type="textarea"
                :rows="4"
                autosize
                :placeholder="field.placeholder || '请输入' + field.label"
                :required="field.required"
                :maxlength="field.maxLength"
              />

              <van-field
                v-else-if="field.widgetType === 'NUMBER'"
                v-model="formData['field_' + field.fieldCode]"
                :label="field.label"
                type="number"
                :placeholder="field.placeholder || '请输入' + field.label"
                :required="field.required"
              />

              <van-field
                v-else-if="field.widgetType === 'RADIO'"
                :label="field.label"
                :required="field.required"
              >
                <template #input>
                  <van-radio-group v-model="formData['field_' + field.fieldCode]" class="option-group">
                    <van-radio v-for="item in parseOptions(field)" :key="item.value" :name="item.value">
                      {{ item.label }}
                    </van-radio>
                  </van-radio-group>
                </template>
              </van-field>

              <van-field
                v-else-if="field.widgetType === 'SELECT'"
                :model-value="getDisplayLabel(field, formData['field_' + field.fieldCode])"
                :label="field.label"
                :placeholder="field.placeholder || '请选择' + field.label"
                :required="field.required"
                is-link
                readonly
                @click="openPicker(field)"
              />

              <van-field
                v-else-if="field.widgetType === 'CHECKBOX'"
                :label="field.label"
                :required="field.required"
              >
                <template #input>
                  <van-checkbox-group
                    v-model="formData['field_' + field.fieldCode]"
                    class="option-group"
                  >
                    <van-checkbox v-for="item in parseOptions(field)" :key="item.value" :name="item.value">
                      {{ item.label }}
                    </van-checkbox>
                  </van-checkbox-group>
                </template>
              </van-field>

              <van-field
                v-else-if="field.widgetType === 'DATE'"
                v-model="formData['field_' + field.fieldCode]"
                :label="field.label"
                :placeholder="field.placeholder || '请选择日期'"
                :required="field.required"
                is-link
                readonly
                @click="openDatePicker(field.fieldCode, 'date')"
              />

              <van-field
                v-else-if="field.widgetType === 'DATETIME'"
                v-model="formData['field_' + field.fieldCode]"
                :label="field.label"
                :placeholder="field.placeholder || '请选择日期时间'"
                :required="field.required"
                is-link
                readonly
                @click="openDatePicker(field.fieldCode, 'datetime')"
              />

              <van-field
                v-else
                v-model="formData['field_' + field.fieldCode]"
                :label="field.label"
                :placeholder="field.placeholder || '请输入' + field.label"
                :required="field.required"
              />
            </div>

            <div class="submit-btn-wrapper">
              <van-button
                round
                block
                native-type="submit"
                :loading="submitLoading"
                loading-text="提交中..."
                class="submit-btn"
              >
                确认报名
              </van-button>
            </div>
          </van-form>
        </section>
      </article>
    </main>

    <van-popup v-model:show="showDatePicker" position="bottom" round>
      <van-date-picker
        v-model="currentDateValue"
        :type="pickerType"
        @confirm="onDateConfirm"
        @cancel="showDatePicker = false"
      />
    </van-popup>

    <van-popup v-model:show="showPicker" position="bottom" round>
      <van-picker
        :columns="pickerOptions"
        @confirm="onPickerConfirm"
        @cancel="showPicker = false"
      />
    </van-popup>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { MobileActivityApi, MobileActivityVO } from '@/api/fabaosi/mobile-activity'
import { FormApi, FormDetailFieldVO, FormDetailVO } from '@/api/fabaosi/form'
import { FormSubmissionApi } from '@/api/fabaosi/formsubmission'
import { showToast, showSuccessToast } from 'vant'
import { getCurrentUser } from '@/utils/mobile-auth'
import { autoFillFormFields } from '@/utils/user-profile-mapping'

// 字典选项缓存
const dictOptionsCache = reactive<Record<string, any[]>>({})

// 加载字典选项（使用移动端API，无需登录）
const loadDictOptions = async (dictType: string) => {
  if (dictOptionsCache[dictType]) return // 已缓存
  try {
    const appBaseUrl = import.meta.env.VITE_BASE_URL + '/app-api'
    const response = await fetch(`${appBaseUrl}/system/dict-data/type?type=${dictType}`)
    const result = await response.json()
    if (result.code === 0 || result.code === 200) {
      dictOptionsCache[dictType] = (result.data || []).map((item: any) => ({ text: item.label, value: item.value }))
    } else {
      dictOptionsCache[dictType] = []
    }
  } catch (error) {
    console.error('加载字典失败:', error)
    dictOptionsCache[dictType] = []
  }
}

defineOptions({ name: 'MobileActivityRegistration' })

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const submitLoading = ref(false)
const activity = ref<MobileActivityVO>({} as MobileActivityVO)
const registrationForm = ref<FormDetailVO | null>(null)
const formData = reactive<Record<string, any>>({})
const showDebugDetails = ref(false)

// 获取当前用户信息用于调试
const currentUser = computed(() => getCurrentUser())

// 选择器相关
const showPicker = ref(false)
const showDatePicker = ref(false)
const currentField = ref('')
const datePickerType = ref<'date' | 'datetime'>('date')
const currentDateValue = ref<string[]>([])
const pickerOptions = ref<{ text: string; value: string }[]>([])

// 计算属性：日期选择器类型
const pickerType = computed(() => datePickerType.value)

onMounted(async () => {
  const activityId = Number(route.params.activityId)
  if (!activityId) {
    showToast('活动ID无效')
    return
  }

  loading.value = true
  try {
    // 加载活动详情
    activity.value = await MobileActivityApi.getPublicDetail(activityId)
    
    // 加载报名表单
    if (activity.value.hasRegistrationForm && activity.value.registrationFormId) {
      const formDetail = await FormApi.detail(activity.value.registrationFormId)
      registrationForm.value = formDetail
      
      // 初始化表单数据(使用统一映射配置自动填充用户信息)
      const currentUser = getCurrentUser()
      console.log('🔍=== 活动报名调试信息 ===')
      console.log('🔍 当前用户信息:', currentUser)
      console.log(' 用户education字段:', currentUser?.education)
      console.log(' 用户buddhistExperience字段:', currentUser?.buddhistExperience)
      console.log('🔍 表单字段列表:', formDetail.fields)
      console.log('🔍 填充前formData:', JSON.stringify(formData))
      autoFillFormFields(formDetail.fields, currentUser, formData)
      console.log('✅ 填充后formData:', JSON.stringify(formData))
      console.log('✅ field_education的值:', formData['field_education'])
      console.log('✅ field_xuefojingli的值:', formData['field_xuefojingli'])
      console.log('✅ field_buddhistExperience的值:', formData['field_buddhistExperience'])
            
      // 查找学佛经历字段
      const buddhistField = formDetail.fields.find(f => 
        f.fieldCode.toLowerCase().includes('xuefo') || 
        f.fieldCode.toLowerCase().includes('buddhist') ||
        f.label.includes('学佛')
      )
      if (buddhistField) {
        console.log('🎯 找到学佛经历字段:', buddhistField)
        console.log('  字段代码:', buddhistField.fieldCode)
        console.log('  填充后的值:', formData['field_' + buddhistField.fieldCode])
      } else {
        console.log('⚠️ 未找到学佛经历字段')
      }
      console.log('🔍========================')

      // 预加载所有字典选项（使用移动端API）
      const dictTypes = new Set<string>()
      formDetail.fields.forEach(field => {
        if (field.optionSource === 'DICT' && field.optionDictType) {
          dictTypes.add(field.optionDictType)
        }
      })
      await Promise.all(Array.from(dictTypes).map(dictType => loadDictOptions(dictType)))
    } else {
      showToast('该活动无需报名')
      if (activity.value.id) {
        router.push(`/mobile/activity/detail/${activity.value.id}`)
      } else {
        router.push('/mobile/activity/list')
      }
    }
  } catch (error) {
    console.error('加载失败:', error)
    showToast('加载失败，请重试')
  } finally {
    loading.value = false
  }
})

const formatDateTime = (value?: string | number) => {
  if (!value) return ''
  // 数字时间戳直接解析
  if (typeof value === 'number') {
    const date = new Date(value)
    if (isNaN(date.getTime())) return String(value)
    const year = date.getFullYear()
    const month = `${date.getMonth() + 1}`.padStart(2, '0')
    const day = `${date.getDate()}`.padStart(2, '0')
    const hours = `${date.getHours()}`.padStart(2, '0')
    const minutes = `${date.getMinutes()}`.padStart(2, '0')
    return `${year}年${month}月${day}日 ${hours}:${minutes}`
  }
  const str = String(value).replace('T', ' ').replace(/-/g, '/')
  const date = new Date(str)
  if (Number.isNaN(date.getTime())) {
    const parts = String(value).split(/[-\s:]/)
    const y = Number(parts[0])
    const m = Number(parts[1])
    const d = Number(parts[2])
    const h = Number(parts[3] || '0')
    const min = Number(parts[4] || '0')
    if (!isNaN(y) && !isNaN(m) && !isNaN(d)) {
      return `${y}年${String(m).padStart(2, '0')}月${String(d).padStart(2, '0')}日 ${String(h).padStart(2, '0')}:${String(min).padStart(2, '0')}`
    }
    return String(value).split(' ')[0] || String(value)
  }
  const year = date.getFullYear()
  const month = `${date.getMonth() + 1}`.padStart(2, '0')
  const day = `${date.getDate()}`.padStart(2, '0')
  const hours = `${date.getHours()}`.padStart(2, '0')
  const minutes = `${date.getMinutes()}`.padStart(2, '0')
  return `${year}年${month}月${day}日 ${hours}:${minutes}`
}

const parseOptions = (field: FormDetailFieldVO) => {
  try {
    // 如果是字典选项
    if (field.optionSource === 'DICT' && field.optionDictType) {
      return dictOptionsCache[field.optionDictType] || []
    }
    // 如果是手动选项
    if (field.optionSource === 'MANUAL' && field.optionItems) {
      return JSON.parse(field.optionItems)
    }
    return []
  } catch {
    return []
  }
}

// 获取显示标签
const getDisplayLabel = (field: FormDetailFieldVO, value: any): string => {
  if (!value && value !== 0) return ''
  const options = parseOptions(field)
  // 调试：打印文化程度字段的信息
  if (field.fieldCode.toLowerCase() === 'education') {
    console.log('🎓 文化程度字段调试:', {
      fieldCode: field.fieldCode,
      value,
      options,
      optionSource: field.optionSource,
      optionDictType: field.optionDictType
    })
  }
  const option = options.find((item: any) => item.value === value || item.value === String(value))
  return option ? option.label : value
}

const openPicker = (field: FormDetailFieldVO) => {
  currentField.value = field.fieldCode
  pickerOptions.value = parseOptions(field).map((item: any) => ({
    text: item.label,
    value: item.value
  }))
  showPicker.value = true
}

const openDatePicker = (fieldCode: string, type: 'date' | 'datetime') => {
  showDatePicker.value = true
  datePickerType.value = type
  currentField.value = fieldCode
  initCurrentDateValue(type)
}

const onPickerConfirm = ({ selectedOptions }: any) => {
  if (selectedOptions && selectedOptions[0]) {
    formData['field_' + currentField.value] = selectedOptions[0].value
  }
  showPicker.value = false
}

const onDateConfirm = ({ selectedValues }: any) => {
  if (selectedValues) {
    const year = Number(selectedValues[0])
    const month = Number(selectedValues[1])
    const day = Number(selectedValues[2]) || 1
    const hour = Number(selectedValues[3]) || 0
    const minute = Number(selectedValues[4]) || 0
    
    const date = new Date(year, month - 1, day, hour, minute)
    
    if (datePickerType.value === 'date') {
      formData['field_' + currentField.value] = formatDate(date, 'YYYY-MM-DD')
    } else {
      formData['field_' + currentField.value] = formatDate(date, 'YYYY-MM-DD HH:mm:ss')
    }
  }
  showDatePicker.value = false
}

const formatDate = (date: Date, format: string) => {
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  const seconds = String(date.getSeconds()).padStart(2, '0')
  
  return format
    .replace('YYYY', String(year))
    .replace('MM', month)
    .replace('DD', day)
    .replace('HH', hours)
    .replace('mm', minutes)
    .replace('ss', seconds)
}

// 初始化日期选择器的值
const initCurrentDateValue = (type: 'date' | 'datetime') => {
  const now = new Date()
  if (type === 'date') {
    currentDateValue.value = [
      String(now.getFullYear()),
      String(now.getMonth() + 1).padStart(2, '0'),
      String(now.getDate()).padStart(2, '0')
    ]
  } else {
    currentDateValue.value = [
      String(now.getFullYear()),
      String(now.getMonth() + 1).padStart(2, '0'),
      String(now.getDate()).padStart(2, '0'),
      String(now.getHours()).padStart(2, '0'),
      String(now.getMinutes()).padStart(2, '0')
    ]
  }
}

const onSubmit = async () => {
  if (!registrationForm.value) return

  // 验证必填字段
  for (const field of registrationForm.value.fields) {
    if (field.required) {
      const fieldKey = 'field_' + field.fieldCode
      const value = formData[fieldKey]
      if (!value || (Array.isArray(value) && value.length === 0)) {
        showToast(`请填写${field.label}`)
        return
      }
    }
  }

  // 验证手机号格式（针对字段代码包含 phone 或 mobile 的字段）
  const phoneRegex = /^1[3-9]\d{9}$/
  for (const field of registrationForm.value.fields) {
    const fieldCode = field.fieldCode.toLowerCase()
    console.log('检查字段:', field.fieldCode, '转换为小写:', fieldCode)
    // 检查字段代码是否包含 phone 或 mobile
    if (fieldCode.includes('phone') || fieldCode.includes('mobile')) {
      const fieldKey = 'field_' + field.fieldCode
      const value = formData[fieldKey]
      console.log('手机号字段:', field.fieldCode, '值:', value)
      if (value && !phoneRegex.test(value)) {
        console.log('手机号格式错误:', value)
        showToast('请输入正确的11位手机号')
        return
      }
    }
  }

  submitLoading.value = true
  try {
    // 构建提交数据
    const values = registrationForm.value.fields.map(field => {
      const fieldKey = 'field_' + field.fieldCode
      let value = formData[fieldKey]
      
      // 复选框转为JSON字符串
      if (field.widgetType === 'CHECKBOX' && Array.isArray(value)) {
        value = JSON.stringify(value)
      }
      
      return {
        fieldCode: field.fieldCode,
        value: value !== undefined && value !== null ? String(value) : ''
      }
    })

    // 提交报名
    await FormSubmissionApi.submit({
      formId: registrationForm.value.id!,
      bizType: 'activity',
      bizId: activity.value.id,
      values
    })

    showSuccessToast('报名成功')
    setTimeout(() => {
      router.push(`/mobile/activity/detail/${activity.value.id}`)
    }, 1500)
  } catch (error) {
    console.error('报名失败:', error)
    showToast('报名失败，请重试')
  } finally {
    submitLoading.value = false
  }
}

const goBack = () => {
  if (activity.value.id) {
    router.push(`/mobile/activity/detail/${activity.value.id}`)
  } else {
    router.push('/mobile/activity/list')
  }
}

const goToDetail = () => {
  if (!activity.value.id) return
  router.push(`/mobile/activity/detail/${activity.value.id}`)
}
</script>

<style scoped lang="scss">
.mobile-activity-registration {
  --detail-bg: #151515;
  --detail-panel: #1f1d19;
  --detail-text: #e9e4da;
  --detail-muted: #8c8982;
  --detail-gold: #d7aa4d;
  --detail-gold-strong: #f2c45b;
  --field-bg: rgba(255, 255, 255, 0.06);

  position: relative;
  height: 100vh;
  overflow: hidden;
  background:
    radial-gradient(circle at 18% 18%, rgba(215, 170, 77, 0.14), transparent 28%),
    linear-gradient(180deg, #181818 0%, var(--detail-bg) 58%, #101010 100%);
  color: var(--detail-text);
}

.detail-nav {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  z-index: 10;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 72px;
  padding: 18px 18px 0;
  pointer-events: none;
}

.nav-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 38px;
  height: 38px;
  padding: 0;
  border: 0;
  border-radius: 999px;
  background: rgba(0, 0, 0, 0.18);
  color: #f2f0ea;
  font-size: 25px;
  pointer-events: auto;
  backdrop-filter: blur(8px);

  &:active {
    transform: scale(0.96);
    opacity: 0.78;
  }
}

.scroll-container {
  height: 100%;
  overflow-y: auto;
  overflow-x: hidden;
  -webkit-overflow-scrolling: touch;
  scroll-behavior: smooth;

  &::-webkit-scrollbar {
    display: none;
  }

  -ms-overflow-style: none;
  scrollbar-width: none;
}

.registration-shell {
  max-width: 760px;
  min-height: 100%;
  margin: 0 auto;
  padding: 104px 18px 34px;
}

.activity-hero {
  margin-bottom: 26px;
}

.eyebrow {
  display: inline-flex;
  margin: 0 0 12px;
  padding: 5px 12px;
  border: 1px solid rgba(215, 170, 77, 0.3);
  border-radius: 999px;
  background: rgba(215, 170, 77, 0.1);
  color: var(--detail-gold-strong);
  font-size: 13px;
  letter-spacing: 1.5px;
}

.activity-title {
  margin: 0;
  color: #eee9df;
  font-size: 30px;
  font-weight: 650;
  line-height: 1.38;
  letter-spacing: 0.5px;
  word-break: break-word;
}

.activity-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 12px 16px;
  margin-top: 18px;
  color: var(--detail-muted);
  font-size: 16px;
  line-height: 1.5;
}

.meta-item.author {
  color: #b8d4e8;
}

.cover-section {
  position: relative;
  margin: 0 auto 24px;
  overflow: hidden;
  border-radius: 18px;
  background: #2a261f;
  box-shadow: 0 18px 44px rgba(0, 0, 0, 0.36);

  &::before {
    position: absolute;
    inset: 0;
    z-index: 1;
    pointer-events: none;
    content: '';
    box-shadow: inset 0 0 0 1px rgba(255, 255, 255, 0.06);
  }
}

.cover-image {
  display: block;
  width: 100%;
  min-height: 180px;
  max-height: 360px;

  :deep(img) {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
}

.form-card {
  overflow: hidden;
  border: 1px solid rgba(215, 170, 77, 0.22);
  border-radius: 22px;
  background:
    linear-gradient(135deg, rgba(215, 170, 77, 0.14), rgba(255, 255, 255, 0.035)),
    var(--detail-panel);
  box-shadow: 0 20px 48px rgba(0, 0, 0, 0.28);
}

.form-header {
  padding: 22px 20px 16px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.form-kicker {
  color: var(--detail-gold);
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 1.4px;
  text-transform: uppercase;
}

.form-title {
  margin: 8px 0 6px;
  color: #efe8dc;
  font-size: 22px;
  font-weight: 650;
  line-height: 1.3;
}

.form-tip {
  margin: 0;
  color: #9f988d;
  font-size: 14px;
  line-height: 1.5;
}

.registration-form {
  padding: 18px 16px 20px;
}

.form-field {
  margin-bottom: 14px;
}

.option-group {
  display: grid;
  gap: 10px;
  width: 100%;
}

.submit-btn-wrapper {
  margin-top: 24px;
}

.submit-btn {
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

:deep(.van-cell) {
  align-items: flex-start;
  padding: 14px 14px;
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 16px;
  background: var(--field-bg);
  color: var(--detail-text);

  &::after {
    display: none;
  }
}

:deep(.van-field__label) {
  width: 6.4em;
  color: #cfc6b8;
  font-size: 15px;
  line-height: 26px;
}

:deep(.van-field__control) {
  color: #f3efe7;
  font-size: 15px;

  &::placeholder {
    color: #777169;
  }
}

:deep(.van-field__right-icon) {
  color: var(--detail-gold);
}

:deep(.van-field__error-message) {
  color: #ffb3a7;
}

:deep(.van-cell--required::before) {
  color: var(--detail-gold-strong);
}

:deep(.van-radio__label),
:deep(.van-checkbox__label) {
  color: #d8d2c7;
  line-height: 1.5;
}

:deep(.van-radio__icon--checked .van-icon),
:deep(.van-checkbox__icon--checked .van-icon) {
  border-color: var(--detail-gold);
  background: var(--detail-gold);
}

:deep(.van-popup) {
  background: #f7f1e6;
}

@media (max-width: 375px) {
  .registration-shell {
    padding-right: 16px;
    padding-left: 16px;
  }

  .activity-title {
    font-size: 28px;
  }

  .activity-meta {
    font-size: 15px;
  }
}
</style>
