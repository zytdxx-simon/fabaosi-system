<template>
  <div class="mobile-activity-detail">
    <header class="detail-nav">
      <button class="nav-btn" type="button" aria-label="返回" @click="goBack">
        <van-icon name="arrow-left" />
      </button>
      <button class="nav-btn" type="button" aria-label="更多" @click="handleShare">
        <van-icon name="ellipsis" />
      </button>
    </header>

    <main ref="scrollRef" class="scroll-container" v-loading="loading">
      <article class="article-shell">
        <section class="article-header">
          <h1 class="article-title">{{ activity.title }}</h1>
          <div class="article-meta">
            <span v-if="activity.author" class="meta-item author">{{ activity.author }}</span>
            <span v-if="activity.createTime" class="meta-item">{{ formatDateTime(activity.createTime) }}</span>
            <span class="meta-item">参与 {{ activity.participantCount || 0 }} 人</span>
          </div>
        </section>

        <section v-if="activity.coverImage" class="cover-section">
          <van-image :src="activity.coverImage" fit="cover" class="cover-image" />
        </section>

        <section class="content-section">
          <div v-if="activity.graphicContent" class="rich-content" v-html="activity.graphicContent"></div>
          <div v-else class="empty-content">
            {{ activity.description || activity.introduction || '暂无活动详情' }}
          </div>
        </section>

        <section v-if="activity.hasRegistrationForm" class="registration-section">
          <!-- 未报名时显示报名按钮 -->
          <button v-if="!registrationVisible && !hasRegistered && !isActivityFull" class="registration-btn" type="button" @click="openRegistration">
            <span>立即报名</span>
            <van-icon name="arrow-down" />
          </button>
          <p v-if="!registrationVisible && !hasRegistered && !isActivityFull" class="registration-tip">
            点击后在当前页面填写报名表单，无需跳转页面。
          </p>

          <!-- 人数已满提示 -->
          <div v-if="!registrationVisible && !hasRegistered && isActivityFull" class="activity-full-tip">
            <van-icon name="info-o" size="32" color="#ff976a" />
            <h3 class="full-title">人数已满</h3>
            <p class="full-message">本次活动报名人数已达上限</p>
            <p class="full-tip">请关注其他活动或联系客服咨询</p>
          </div>

          <!-- 报名成功后显示友好提示 -->
          <div v-if="hasRegistered" class="registration-success">
            <van-icon name="checked" size="48" color="#07c160" />
            <h3 class="success-title">报名成功</h3>
            <p class="success-message">您已成功报名本次活动</p>
            <p class="success-tip">请准时参加活动，如有疑问请联系客服</p>
            <div class="continue-btn-wrapper">
              <van-button round block @click="continueRegistration" class="continue-btn">
                继续报名
              </van-button>
            </div>
            <!-- 如果活动允许住宿，显示申请住宿按钮 -->
            <div v-if="activity.needAccommodation && activity.accommodationFormId" class="accommodation-btn-wrapper">
              <button class="accommodation-btn" type="button" @click="openAccommodationForm">
                <span>申请住宿</span>
                <van-icon name="arrow-down" />
              </button>
            </div>
          </div>

          <!-- 报名失败提示（黑名单等） -->
          <div v-if="registrationError && !registrationVisible" class="registration-error">
            <van-icon name="cross" size="48" color="#ee0a24" />
            <h3 class="error-title">报名失败</h3>
            <p class="error-message">{{ registrationError.name }}禁止报名活动</p>
            <p class="error-reason">原因：{{ registrationError.reason }}</p>
            <div class="continue-btn-wrapper">
              <van-button round block @click="handleErrorContinue" class="error-continue-btn">
                继续报名
              </van-button>
            </div>
          </div>

          <div v-if="registrationVisible && (!hasRegistered || continueMode)" ref="registrationFormRef" class="form-card">
            <div class="form-header">
              <h2 class="form-title">填写报名信息</h2>
              <p class="form-tip">请确认信息准确，带星号字段为必填。</p>
            </div>

            <div v-if="formLoading" class="form-loading">报名表单加载中...</div>

            <van-form v-else-if="registrationForm" @submit="onSubmit" class="registration-form">
              <div v-for="field in registrationForm.fields" :key="field.id" class="form-field">
                <van-field
                  v-if="field.widgetType === 'INPUT'"
                  v-model="formData['field_' + field.fieldCode]"
                  :label="field.label"
                  :label-class="field.required ? 'required-label' : ''"
                  :placeholder="field.placeholder || '请输入' + field.label"
                  :required="field.required"
                  :maxlength="field.maxLength"
                  :error-message="nameErrorMap[field.fieldCode]"
                  @blur="checkNameDuplicate(field)"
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
                  提交报名
                </van-button>
              </div>
            </van-form>

            <div v-else class="form-loading">暂无可填写的报名表单。</div>
          </div>

          <!-- 住宿申请表单 -->
          <div v-if="accommodationVisible" ref="accommodationFormRef" class="form-card accommodation-form">
            <div class="form-header">
              <h2 class="form-title">申请住宿</h2>
              <p class="form-tip">请填写住宿信息，带星号字段为必填。</p>
            </div>

            <div v-if="formLoading" class="form-loading">住宿表单加载中...</div>

            <van-form v-else-if="accommodationForm" @submit="onAccommodationSubmit" class="accommodation-form-inner">
              <div v-for="field in accommodationForm.fields" :key="field.id" class="form-field">
                <van-field
                  v-if="field.widgetType === 'INPUT'"
                  v-model="accommodationFormData['field_' + field.fieldCode]"
                  :label="field.label"
                  :label-class="field.required ? 'required-label' : ''"
                  :placeholder="field.placeholder || '请输入' + field.label"
                  :required="field.required"
                  :maxlength="field.maxLength"
                />

                <van-field
                  v-else-if="field.widgetType === 'TEXTAREA'"
                  v-model="accommodationFormData['field_' + field.fieldCode]"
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
                  v-model="accommodationFormData['field_' + field.fieldCode]"
                  :label="field.label"
                  type="number"
                  :placeholder="field.placeholder || '请输入' + field.label"
                  :required="field.required"
                />

                <van-field
                  v-else-if="field.widgetType === 'DATE'"
                  v-model="accommodationFormData['field_' + field.fieldCode]"
                  :label="field.label"
                  :placeholder="field.placeholder || '请选择日期'"
                  :required="field.required"
                  is-link
                  readonly
                  @click="openAccommodationDatePicker(field)"
                />

                <van-field
                  v-else-if="field.widgetType === 'SELECT'"
                  v-model="accommodationFormData['field_' + field.fieldCode]"
                  :label="field.label"
                  :placeholder="field.placeholder || '请选择' + field.label"
                  :required="field.required"
                  is-link
                  readonly
                />

                <van-field
                  v-else-if="field.widgetType === 'RADIO'"
                  v-model="accommodationFormData['field_' + field.fieldCode]"
                  :label="field.label"
                  :required="field.required"
                >
                  <template #input>
                    <van-radio-group v-model="accommodationFormData['field_' + field.fieldCode]" direction="horizontal">
                      <van-radio
                        v-for="option in parseOptions(field)"
                        :key="option.value"
                        :name="option.value"
                      >
                        {{ option.label }}
                      </van-radio>
                    </van-radio-group>
                  </template>
                </van-field>

                <van-field
                  v-else-if="field.widgetType === 'CHECKBOX'"
                  v-model="accommodationFormData['field_' + field.fieldCode]"
                  :label="field.label"
                  :required="field.required"
                >
                  <template #input>
                    <van-checkbox-group v-model="accommodationFormData['field_' + field.fieldCode]">
                      <van-checkbox
                        v-for="option in parseOptions(field)"
                        :key="option.value"
                        :name="option.value"
                      >
                        {{ option.label }}
                      </van-checkbox>
                    </van-checkbox-group>
                  </template>
                </van-field>
              </div>

              <div class="submit-btn-wrapper">
                <van-button
                  round
                  block
                  type="primary"
                  native-type="submit"
                  :loading="accommodationSubmitLoading"
                  loading-text="提交中..."
                  class="submit-btn"
                >
                  提交住宿申请
                </van-button>
              </div>
            </van-form>

            <div v-else class="form-loading">暂无可填写的住宿表单。</div>
          </div>
        </section>

        <nav class="article-pager" aria-label="上一篇下一篇">
          <button
            class="pager-item"
            type="button"
            :disabled="!previousActivity"
            @click="goToNeighbor(previousActivity)"
          >
            <span class="pager-label">上一篇</span>
            <span class="pager-title">{{ previousActivity?.title || '没有上一篇了' }}</span>
          </button>
          <button
            class="pager-item"
            type="button"
            :disabled="!nextActivity"
            @click="goToNeighbor(nextActivity)"
          >
            <span class="pager-label">下一篇</span>
            <span class="pager-title">{{ nextActivity?.title || '没有下一篇了' }}</span>
          </button>
        </nav>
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

    <!-- 住宿表单日期选择器 -->
    <van-popup v-model:show="accommodationDatePickerVisible" position="bottom" round>
      <van-date-picker
        v-model="accommodationSelectedDate"
        :type="pickerType"
        @confirm="onAccommodationDateConfirm"
        @cancel="accommodationDatePickerVisible = false"
      />
    </van-popup>
  </div>
</template>

<script setup lang="ts">
import { computed, nextTick, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { MobileActivityApi, MobileActivityVO } from '@/api/fabaosi/mobile-activity'
import { MobileFormSubmissionApi } from '@/api/fabaosi/mobile-form-submission'
import type { FormDetailFieldVO, FormDetailVO } from '@/api/fabaosi/form'
import { showDialog, showSuccessToast, showToast } from 'vant'
import { checkAndRedirectToLogin, getCurrentUser } from '@/utils/mobile-auth'

defineOptions({ name: 'MobileActivityDetail' })

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const formLoading = ref(false)
const submitLoading = ref(false)
const activity = ref<MobileActivityVO>({} as MobileActivityVO)
const activityList = ref<MobileActivityVO[]>([])
const scrollRef = ref<HTMLElement | null>(null)
const registrationFormRef = ref<HTMLElement | null>(null)
const accommodationFormRef = ref<HTMLElement | null>(null)
const registrationVisible = ref(false)
const registrationForm = ref<FormDetailVO | null>(null)
const formData = reactive<Record<string, any>>({})
const showPicker = ref(false)
const showDatePicker = ref(false)
const currentField = ref('')
const datePickerType = ref<'date' | 'datetime'>('date')
const currentDateValue = ref<string[]>([])
const pickerOptions = ref<{ text: string; value: string }[]>([])

// 报名状态
const hasRegistered = ref(false)
// 继续报名模式（报名成功后点击继续报名时设为true）
const continueMode = ref(false)

// 住宿表单相关
const accommodationVisible = ref(false)
const accommodationForm = ref<FormDetailVO | null>(null)
const accommodationFormData = reactive<Record<string, any>>({})
const accommodationSubmitLoading = ref(false)

// 住宿表单日期选择器
const accommodationDatePickerVisible = ref(false)
const accommodationCurrentDateField = ref<string>('')
const accommodationSelectedDate = ref<string[]>([])

const openAccommodationDatePicker = (field: FormDetailFieldVO) => {
  accommodationCurrentDateField.value = 'field_' + field.fieldCode
  const existingValue = accommodationFormData[accommodationCurrentDateField.value] || ''
  
  // 将字符串日期转换为数组格式 ['YYYY', 'MM', 'DD']
  if (existingValue && typeof existingValue === 'string' && existingValue.includes('-')) {
    const parts = existingValue.split('-')
    accommodationSelectedDate.value = parts
  } else {
    // 默认设置为今天
    const now = new Date()
    accommodationSelectedDate.value = [
      String(now.getFullYear()),
      String(now.getMonth() + 1).padStart(2, '0'),
      String(now.getDate()).padStart(2, '0')
    ]
  }
  accommodationDatePickerVisible.value = true
}

const onAccommodationDateConfirm = ({ selectedValues }: any) => {
  const [year, month, day] = selectedValues
  const dateStr = `${year}-${String(month).padStart(2, '0')}-${String(day).padStart(2, '0')}`
  accommodationFormData[accommodationCurrentDateField.value] = dateStr
  accommodationDatePickerVisible.value = false
}

// 报名错误信息（黑名单等）
const registrationError = ref<{ name: string; reason: string } | null>(null)

// 字典选项缓存
const dictOptionsCache = reactive<Record<string, any[]>>({})

// 姓名重复检测错误提示
const nameErrorMap = reactive<Record<string, string>>({})

const pickerType = computed(() => datePickerType.value)

// 判断活动是否人数已满
const isActivityFull = computed(() => {
  if (!activity.value.participantCount || activity.value.participantCount === 0) {
    return false // 0或null表示无限制
  }
  const registered = activity.value.registeredCount || 0
  return registered >= activity.value.participantCount
})

const sortedActivityList = computed(() => {
  return [...activityList.value].sort((a, b) => {
    const timeA = new Date(a.createTime || 0).getTime()
    const timeB = new Date(b.createTime || 0).getTime()
    return timeB - timeA
  })
})

const currentIndex = computed(() => {
  return sortedActivityList.value.findIndex((item) => item.id === activity.value.id)
})

const previousActivity = computed(() => {
  if (currentIndex.value <= 0) return null
  return sortedActivityList.value[currentIndex.value - 1]
})

const nextActivity = computed(() => {
  if (currentIndex.value < 0) return null
  return sortedActivityList.value[currentIndex.value + 1] || null
})

const loadActivity = async (id: number) => {
  if (!id) {
    showToast('活动ID无效')
    return
  }

  loading.value = true
  try {
    const [detail, listData] = await Promise.all([
      MobileActivityApi.getPublicDetail(id),
      MobileActivityApi.getPublicList({
        pageNo: 1,
        pageSize: 100
      })
    ])
    activity.value = detail
    activityList.value = listData?.list || []
    
    // 重置报名相关状态
    hasRegistered.value = false // 重置报名状态
    continueMode.value = false // 重置继续报名模式
    nameErrorMap.name = '' // 清空姓名错误提示
    Object.keys(dictOptionsCache).forEach(key => delete dictOptionsCache[key]) // 清空字典缓存
    registrationVisible.value = false
    registrationForm.value = null
    Object.keys(formData).forEach((key) => delete formData[key])

    await nextTick()
    scrollRef.value?.scrollTo({ top: 0, behavior: 'auto' })
  } catch (error) {
    console.error('加载活动详情失败:', error)
    showToast('加载失败，请重试')
  } finally {
    loading.value = false
  }
}

const formatDateTime = (value?: string) => {
  if (!value) return ''
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return value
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
      // 从缓存中获取
      const cacheKey = field.optionDictType
      if (dictOptionsCache[cacheKey]) {
        return dictOptionsCache[cacheKey]
      }
      return []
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

// 加载字典选项（异步）
const loadDictOptions = async (dictType: string) => {
  if (dictOptionsCache[dictType]) return // 已缓存
  
  try {
    // 使用移动端公开 API 获取字典数据（无需登录）
    const appBaseUrl = import.meta.env.VITE_BASE_URL + '/app-api'
    const response = await fetch(`${appBaseUrl}/system/dict-data/type?type=${dictType}`)
    const result = await response.json()
    
    if (result.code === 0 || result.code === 200) {
      // 转换为前端需要的格式并缓存
      dictOptionsCache[dictType] = (result.data || []).map((item: any) => ({
        label: item.label,
        value: item.value
      }))
    } else {
      dictOptionsCache[dictType] = []
    }
  } catch (error) {
    console.error('加载字典失败:', error)
    dictOptionsCache[dictType] = []
  }
}

// 获取显示标签
const getDisplayLabel = (field: FormDetailFieldVO, value: any): string => {
  if (!value && value !== 0) return ''
  const options = parseOptions(field)
  const option = options.find((item: any) => item.value === value || item.value === String(value))
  return option ? option.label : value
}

const initFormData = (formDetail: FormDetailVO) => {
  Object.keys(formData).forEach((key) => delete formData[key])
  
  // 获取登录用户信息
  const currentUser = getCurrentUser()
  
  formDetail.fields.forEach((field) => {
    const fieldKey = 'field_' + field.fieldCode
    const fieldCode = field.fieldCode.toLowerCase()
    
    // 自动填充姓名和手机号
    if (currentUser) {
      // 姓名匹配：字段代码包含 name、姓名、xingming 等
      if (fieldCode.includes('name') || fieldCode.includes('姓名') || fieldCode.includes('xingming')) {
        formData[fieldKey] = currentUser.name || ''
        return
      }
      // 手机号匹配：字段代码包含 mobile、phone、tel、手机号 等
      if (fieldCode.includes('mobile') || fieldCode.includes('phone') || fieldCode.includes('tel') || fieldCode.includes('手机')) {
        formData[fieldKey] = currentUser.mobile || ''
        return
      }
    }
    
    // 其他字段使用默认值
    if (field.widgetType === 'CHECKBOX') {
      formData[fieldKey] = []
    } else if (field.defaultValue) {
      formData[fieldKey] = field.defaultValue
    } else {
      formData[fieldKey] = ''
    }
  })
}

const loadRegistrationForm = async () => {
  if (registrationForm.value || !activity.value.registrationFormId) return

  formLoading.value = true
  try {
    // 使用移动端公开接口，无需登录
    const formDetail = await MobileFormSubmissionApi.getFormDetail(activity.value.registrationFormId)
    registrationForm.value = formDetail
    initFormData(formDetail)
    
    // 预加载所有字典选项
    const dictTypes = new Set<string>()
    formDetail.fields.forEach(field => {
      if (field.optionSource === 'DICT' && field.optionDictType) {
        dictTypes.add(field.optionDictType)
      }
    })
    // 并行加载所有字典
    await Promise.all(Array.from(dictTypes).map(dictType => loadDictOptions(dictType)))
  } catch (error) {
    console.error('加载报名表单失败:', error)
    showToast('报名表单加载失败，请重试')
  } finally {
    formLoading.value = false
  }
}

const openRegistration = async () => {
  // 检查登录状态，未登录则跳转到移动端登录页
  const isLoggedIn = await checkAndRedirectToLogin()
  if (!isLoggedIn) return
  
  // 已登录，展开报名表单
  registrationVisible.value = true
  await loadRegistrationForm()
  await nextTick()
  registrationFormRef.value?.scrollIntoView({ behavior: 'smooth', block: 'start' })
}

// 继续报名
const continueRegistration = async () => {
  // 设置为继续报名模式
  continueMode.value = true
  // 显示报名表单
  registrationVisible.value = true
  // 清空姓名错误提示
  Object.keys(nameErrorMap).forEach(key => delete nameErrorMap[key])
  if (registrationForm.value) {
    initFormData(registrationForm.value)
  } else {
    await loadRegistrationForm()
  }
  await nextTick()
  registrationFormRef.value?.scrollIntoView({ behavior: 'smooth', block: 'start' })
}

// 错误后继续报名
const handleErrorContinue = async () => {
  // 清除错误提示
  registrationError.value = null
  // 清空姓名错误提示
  Object.keys(nameErrorMap).forEach(key => delete nameErrorMap[key])
  // 重新加载表单
  registrationVisible.value = true
  if (registrationForm.value) {
    initFormData(registrationForm.value)
  } else {
    await loadRegistrationForm()
  }
  await nextTick()
  registrationFormRef.value?.scrollIntoView({ behavior: 'smooth', block: 'start' })
}

// 检查姓名是否重复
const checkNameDuplicate = async (field: FormDetailFieldVO) => {
  // 只检查姓名字段
  const nameFieldCodes = ['name', 'Name', 'NAME', 'xingming', '姓名']
  if (!nameFieldCodes.includes(field.fieldCode)) {
    return
  }

  const nameValue = formData['field_' + field.fieldCode]
  if (!nameValue || !nameValue.trim()) {
    // 清空错误
    delete nameErrorMap[field.fieldCode]
    return
  }

  try {
    const isDuplicate = await MobileFormSubmissionApi.checkDuplicate(
      registrationForm.value!.id!,
      'activity',
      activity.value.id,
      nameValue.trim()
    )

    if (isDuplicate) {
      nameErrorMap[field.fieldCode] = `${nameValue}本次活动已经报名`
    } else {
      delete nameErrorMap[field.fieldCode]
    }
  } catch (error) {
    console.error('检查姓名重复失败:', error)
  }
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
      
      // 检查字段是否为空
      let isEmpty = false
      if (value === undefined || value === null || value === '') {
        isEmpty = true
      } else if (Array.isArray(value) && value.length === 0) {
        // 复选框等数组类型
        isEmpty = true
      } else if (typeof value === 'string' && value.trim() === '') {
        // 字符串只包含空格
        isEmpty = true
      }
      
      if (isEmpty) {
        showToast(`请填写${field.label}`)
        return
      }
    }
  }

  // 验证手机号格式（针对字段代码包含 phone 或 mobile 的字段）
  const phoneRegex = /^1[3-9]\d{9}$/
  for (const field of registrationForm.value.fields) {
    const fieldCode = field.fieldCode.toLowerCase()
    // 检查字段代码是否包含 phone 或 mobile
    if (fieldCode.includes('phone') || fieldCode.includes('mobile')) {
      const fieldKey = 'field_' + field.fieldCode
      const value = formData[fieldKey]
      if (value && !phoneRegex.test(value)) {
        showToast('请输入正确的11位手机号')
        return
      }
    }
  }

  // 提交前检查是否有姓名重复错误
  const nameFieldCodes = ['name', 'Name', 'NAME', 'xingming', '姓名']
  for (const fieldCode of nameFieldCodes) {
    if (nameErrorMap[fieldCode]) {
      showToast(nameErrorMap[fieldCode])
      return
    }
  }

  submitLoading.value = true
  try {
    const values = registrationForm.value.fields.map((field) => {
      const fieldKey = 'field_' + field.fieldCode
      let value = formData[fieldKey]

      if (field.widgetType === 'CHECKBOX' && Array.isArray(value)) {
        value = JSON.stringify(value)
      }

      return {
        fieldCode: field.fieldCode,
        value: value !== undefined && value !== null ? String(value) : ''
      }
    })

    await MobileFormSubmissionApi.submit({
      formId: registrationForm.value.id!,
      bizType: 'activity',
      bizId: activity.value.id,
      values
    })

    showSuccessToast('报名成功')
    hasRegistered.value = true // 标记已报名
    continueMode.value = false // 重置继续报名模式
    registrationVisible.value = false
    registrationForm.value = null
    Object.keys(formData).forEach((key) => delete formData[key])
  } catch (error: any) {
    console.error('报名失败:', error)
    // 处理重复报名错误
    const errorMsg = error?.message || error?.response?.data?.msg || ''
    
    // 检查是否是重复报名错误（支持多种格式）
    if (errorMsg.includes('已报名本次活动') || errorMsg.includes('已经报名')) {
      // 提取姓名：错误格式为"[张三]已报名本次活动"
      const match = errorMsg.match(/\[(.+?)\]/)
      const name = match ? match[1] : '您'
      // 显示成功样式的提示（绿色）
      hasRegistered.value = true
      registrationError.value = null
      return // 直接返回，不再显示其他提示
    }
    
    // 检查是否是黑名单错误
    // 错误格式："[张三]已被拒绝，原因：xxx"
    if (errorMsg.includes('已被拒绝')) {
      // 提取姓名和原因
      const nameMatch = errorMsg.match(/\[(.+?)\]/)
      const reasonMatch = errorMsg.match(/原因：(.+)$/)
      
      const name = nameMatch ? nameMatch[1] : '该用户'
      const reason = reasonMatch ? reasonMatch[1] : '未知原因'
      
      // 隐藏表单，显示红色错误提示卡片
      registrationError.value = { name, reason }
      registrationVisible.value = false
      hasRegistered.value = false
      return // 直接返回，不再显示其他提示
    }
    
    // 其他错误 - 不显示任何提示，直接返回
    return
  } finally {
    submitLoading.value = false
  }
}

const goToNeighbor = (target?: MobileActivityVO | null) => {
  if (!target?.id) return
  router.push(`/mobile/activity/detail/${target.id}`)
}

const goBack = () => {
  router.back()
}

const handleShare = () => {
  showToast('请使用右上角分享')
}

/** 打开住宿申请表单 */
const openAccommodationForm = async () => {
  // 检查是否已登录
  const isLoggedIn = await checkAndRedirectToLogin(route.fullPath)
  if (!isLoggedIn) return
  
  accommodationVisible.value = true
  formLoading.value = true
  
  try {
    // 加载住宿表单详情
    accommodationForm.value = await MobileFormSubmissionApi.getFormDetail(activity.value.accommodationFormId!)
    
    // 初始化表单数据
    Object.keys(accommodationFormData).forEach((key) => delete accommodationFormData[key])
    
    // 自动填充当前用户信息
    const currentUser = getCurrentUser()
    if (currentUser && accommodationForm.value?.fields) {
      for (const field of accommodationForm.value.fields) {
        const fieldKey = 'field_' + field.fieldCode
        // 手机号字段自动填充
        if (field.fieldCode === 'mobile' && currentUser.mobile) {
          accommodationFormData[fieldKey] = currentUser.mobile
        }
        // 姓名字段自动填充
        if (field.fieldCode === 'name' && currentUser.name) {
          accommodationFormData[fieldKey] = currentUser.name
        }
      }
    }
    
    // 滚动到住宿表单
    await nextTick()
    const accommodationFormElement = document.querySelector('.accommodation-form')
    if (accommodationFormElement) {
      accommodationFormElement.scrollIntoView({ behavior: 'smooth', block: 'start' })
    }
  } catch (error) {
    console.error('加载住宿表单失败:', error)
    showToast('加载住宿表单失败')
    accommodationVisible.value = false
  } finally {
    formLoading.value = false
  }
}

/** 提交住宿申请 */
const onAccommodationSubmit = async () => {
  if (!accommodationForm.value || !activity.value.id) return
  
  // 验证必填字段
  for (const field of accommodationForm.value.fields) {
    if (field.required) {
      const value = accommodationFormData['field_' + field.fieldCode]
      if (!value || (typeof value === 'string' && value.trim() === '')) {
        showToast(`请填写${field.label}`)
        return
      }
    }
  }
  
  accommodationSubmitLoading.value = true
  
  try {
    // 构建提交数据
    const values = accommodationForm.value.fields.map(field => ({
      fieldCode: field.fieldCode,
      value: String(accommodationFormData['field_' + field.fieldCode] || '')
    }))
    
    // 提交住宿申请
    await MobileFormSubmissionApi.submit({
      formId: activity.value.accommodationFormId!,
      bizType: 'accommodation',
      bizId: activity.value.id,
      values
    })
    
    showSuccessToast('住宿申请成功')
    accommodationVisible.value = false
    accommodationForm.value = null
    Object.keys(accommodationFormData).forEach((key) => delete accommodationFormData[key])
  } catch (error: any) {
    console.error('住宿申请失败:', error)
    const errorMsg = error?.message || error?.response?.data?.msg || ''
    
    // 检查是否已经申请过住宿
    if (errorMsg.includes('已报名') || errorMsg.includes('已经申请')) {
      showSuccessToast('您已提交过住宿申请')
      accommodationVisible.value = false
      return
    }
    
    showToast('住宿申请失败，请重试')
  } finally {
    accommodationSubmitLoading.value = false
  }
}

onMounted(async () => {
  // 加载活动详情
  loadActivity(Number(route.params.id))
})

watch(
  () => route.params.id,
  (id) => {
    loadActivity(Number(id))
  }
)
</script>

<style scoped lang="scss">
.mobile-activity-detail {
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
  font-size: 28px;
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

.article-shell {
  max-width: 760px;
  min-height: 100%;
  margin: 0 auto;
  padding: 108px 18px 34px;
}

.article-header {
  margin-bottom: 34px;
}

.article-title {
  margin: 0;
  color: #eee9df;
  font-size: 31px;
  font-weight: 650;
  line-height: 1.38;
  letter-spacing: 0.5px;
  word-break: break-word;
}

.article-meta {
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
  margin: 0 auto 28px;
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
  min-height: 260px;
  max-height: 560px;

  :deep(img) {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
}

.content-section {
  margin-top: 22px;
}

.rich-content {
  color: #d8d2c7;
  font-size: 17px;
  line-height: 1.9;
  word-break: break-word;

  :deep(*) {
    max-width: 100%;
  }

  :deep(p) {
    margin: 14px 0;
  }

  :deep(img) {
    display: block;
    max-width: 100%;
    height: auto;
    margin: 18px auto;
    border-radius: 14px;
  }

  :deep(a) {
    color: var(--detail-gold-strong);
  }

  :deep(blockquote) {
    margin: 18px 0;
    padding: 12px 16px;
    border-left: 3px solid var(--detail-gold);
    background: rgba(255, 255, 255, 0.05);
    color: #c9c1b3;
  }

  :deep(table) {
    width: 100%;
    margin: 16px 0;
    overflow: hidden;
    border-collapse: collapse;
    border-radius: 10px;
  }

  :deep(td),
  :deep(th) {
    padding: 9px;
    border: 1px solid rgba(255, 255, 255, 0.14);
  }
}

.empty-content {
  padding: 22px;
  border: 1px dashed rgba(215, 170, 77, 0.32);
  border-radius: 16px;
  color: #bdb4a6;
  font-size: 16px;
  line-height: 1.8;
  background: rgba(255, 255, 255, 0.035);
}

.registration-section {
  margin: 34px 0 26px;
  padding: 18px;
  border: 1px solid rgba(215, 170, 77, 0.28);
  border-radius: 20px;
  background:
    linear-gradient(135deg, rgba(215, 170, 77, 0.18), rgba(255, 255, 255, 0.04)),
    var(--detail-panel);
  box-shadow: 0 18px 40px rgba(0, 0, 0, 0.24);

  // 必填字段红色星号样式
  :deep(.van-field) {
    &[required] .van-field__label::before {
      content: '*';
      color: #ee0a24;
      margin-right: 2px;
    }
  }
}

.registration-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  width: 100%;
  height: 52px;
  padding: 0 22px;
  border: 0;
  border-radius: 999px;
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

.registration-tip {
  margin: 12px 4px 0;
  color: #9f988d;
  font-size: 13px;
  line-height: 1.5;
  text-align: center;
}

// 人数已满提示
.activity-full-tip {
  padding: 40px 20px;
  text-align: center;
  background: rgba(255, 151, 106, 0.08);
  border-radius: 16px;
  border: 2px solid rgba(255, 151, 106, 0.3);

  .full-title {
    margin: 16px 0 12px;
    font-size: 24px;
    font-weight: bold;
    color: #ff976a;
  }

  .full-message {
    margin: 0 0 12px;
    font-size: 16px;
    color: #333;
    line-height: 1.6;
  }

  .full-tip {
    margin: 0;
    font-size: 14px;
    color: #999;
    line-height: 1.5;
  }
}

// 报名成功提示
.registration-success {
  padding: 40px 20px;
  text-align: center;
  background: rgba(7, 193, 96, 0.08);
  border-radius: 16px;
  border: 2px solid rgba(7, 193, 96, 0.3);

  .success-title {
    margin: 16px 0 12px;
    font-size: 24px;
    font-weight: bold;
    color: #07c160;
  }

  .success-message {
    margin: 0 0 12px;
    font-size: 16px;
    color: #333;
    line-height: 1.6;
  }

  .success-tip {
    margin: 0 0 20px;
    font-size: 14px;
    color: #666;
    line-height: 1.5;
  }

  // 继续报名按钮包装器
  .continue-btn-wrapper {
    margin-top: 24px;
  }

  // 继续报名按钮
  .continue-btn {
    margin-top: 0;
    height: 52px;
    border: 0;
    background: linear-gradient(135deg, #07c160 0%, #05a850 100%);
    color: #fff;
    font-weight: 500;
  }

  // 申请住宿按钮包装器
  .accommodation-btn-wrapper {
    margin-top: 16px;
  }

  // 申请住宿按钮
  .accommodation-btn {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 8px;
    width: 100%;
    height: 52px;
    padding: 0 22px;
    border: 0;
    border-radius: 999px;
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
}

// 报名失败提示（红色样式）
.registration-error {
  padding: 40px 20px;
  text-align: center;
  background: rgba(238, 10, 36, 0.08);
  border-radius: 16px;
  border: 2px solid rgba(238, 10, 36, 0.3);

  .error-title {
    margin: 16px 0 12px;
    font-size: 24px;
    font-weight: bold;
    color: #ee0a24;
  }

  .error-message {
    margin: 0 0 8px;
    font-size: 16px;
    color: #333;
    line-height: 1.6;
    font-weight: 500;
  }

  .error-reason {
    margin: 0 0 20px;
    font-size: 14px;
    color: #ee0a24;
    line-height: 1.5;
    font-weight: 500;
  }

  // 继续报名按钮包装器
  .continue-btn-wrapper {
    margin-top: 24px;
  }

  // 继续报名按钮（红色）
  .error-continue-btn {
    height: 52px;
    border: 0;
    background: linear-gradient(135deg, #ee0a24 0%, #d00000 100%);
    color: white;
    font-size: 18px;
    font-weight: 700;
    letter-spacing: 1px;
    box-shadow: 0 10px 24px rgba(238, 10, 36, 0.34);

    &:active {
      transform: translateY(1px);
      box-shadow: 0 6px 16px rgba(238, 10, 36, 0.28);
    }
  }
}

.form-card {
  overflow: hidden;
  border: 1px solid rgba(215, 170, 77, 0.22);
  border-radius: 18px;
  background:
    linear-gradient(135deg, rgba(215, 170, 77, 0.14), rgba(255, 255, 255, 0.035)),
    var(--detail-panel);
}

.form-header {
  padding: 18px 2px 16px;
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
  padding: 2px 0 4px;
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

.form-loading {
  padding: 20px 0 8px;
  color: #bdb4a6;
  font-size: 15px;
  text-align: center;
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

.article-pager {
  display: grid;
  gap: 12px;
  margin-top: 28px;
  padding-top: 18px;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
}

.pager-item {
  display: grid;
  grid-template-columns: 72px 1fr;
  gap: 12px;
  align-items: center;
  width: 100%;
  min-height: 54px;
  padding: 13px 14px;
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.045);
  color: inherit;
  text-align: left;

  &:not(:disabled):active {
    background: rgba(215, 170, 77, 0.12);
  }

  &:disabled {
    color: #64615b;
  }
}

.pager-label {
  color: var(--detail-gold);
  font-size: 14px;
  white-space: nowrap;
}

.pager-title {
  overflow: hidden;
  color: currentColor;
  font-size: 15px;
  line-height: 1.45;
  text-overflow: ellipsis;
  white-space: nowrap;
}

@media (max-width: 375px) {
  .article-shell {
    padding-right: 16px;
    padding-left: 16px;
  }

  .article-title {
    font-size: 28px;
  }

  .article-meta {
    font-size: 15px;
  }
}
</style>
