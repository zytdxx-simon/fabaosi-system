<template>
  <div class="mobile-training-detail">
    <!-- 顶部导航栏 -->
    <header class="detail-nav" @click="goBack">
      <button class="nav-btn" type="button" aria-label="返回" >
        <van-icon name="arrow-left" />
      </button>
      <span class="nav-title">学修详情</span>
      <span class="nav-placeholder"></span>
    </header>

    <main class="scroll-container" v-loading="loading">
      <!-- 顶部装饰区域 -->
      <section class="hero-section">
        <div class="hero-cover">
          <div class="hero-gradient"></div>
        </div>
        <h1 class="hero-title">{{ course.title }}</h1>
        <div class="hero-tags">
          <span v-if="course.level" class="hero-tag level">{{ course.level }}</span>
        </div>
      </section>

      <!-- 学修信息卡片 -->
      <section class="info-card">
        <div v-if="course.subtitle" class="info-item">
          <van-icon name="info-o" class="info-icon" />
          <div class="info-content">
            <span class="info-label">副标题</span>
            <span class="info-value">{{ course.subtitle }}</span>
          </div>
        </div>
        <div v-if="course.duration" class="info-item">
          <van-icon name="clock-o" class="info-icon" />
          <div class="info-content">
            <span class="info-label">学修时长</span>
            <span class="info-value">{{ course.duration }}</span>
          </div>
        </div>
        <!-- <div v-if="course.schedule" class="info-item">
          <van-icon name="calendar-o" class="info-icon" />
          <div class="info-content">
            <span class="info-label">学修周期</span>
            <span class="info-value">{{ course.schedule }}</span>
          </div>
        </div>
        <div class="info-item">
          <van-icon name="friends-o" class="info-icon" />
          <div class="info-content">
            <span class="info-label">已报名</span>
            <span class="info-value">{{ course.currentParticipants || 0 }}/{{ formatParticipantLimit(course.maxParticipants) }}人</span>
          </div>
        </div> -->
      </section>

      <!-- 详情内容区域 -->
      <section class="content-section">
        <h2 class="section-title">课程介绍</h2>
        <div v-if="course.description" class="rich-content" v-html="course.description"></div>
        <div v-else class="empty-content">暂无详细内容</div>
      </section>

      <!-- 审核状态提示 -->
      <div v-if="submissionStatus?.submitted" class="status-notice" :class="statusClass">
        <van-icon :name="statusIcon" class="status-icon" />
        <div class="status-content">
          <span class="status-text">{{ submissionStatus.statusText }}</span>
          <span v-if="submissionStatus.remark" class="status-remark">{{ submissionStatus.remark }}</span>
        </div>
      </div>

      <!-- 底部留白 -->
      <div class="bottom-spacer"></div>
    </main>

    <!-- 底部固定报名按钮 -->
    <footer class="fixed-footer">
      <button v-if="isApproved" class="apply-btn btn-learning" type="button" @click="goToCourseList">
        <van-icon name="bookmark-o" />
        <span>立即学习</span>
      </button>
      <button v-else class="apply-btn" type="button" @click="onApply" :disabled="submitted || isTrainingFull">
        <van-icon name="edit" />
        <span v-if="isTrainingFull">人数已满</span>
        <span v-else-if="submitted">已报名</span>
        <span v-else>立即报名</span>
      </button>
    </footer>

    <!-- 报名表单弹层 -->
    <van-popup
      v-model:show="applyVisible"
      class="apply-popup-shell"
      position="bottom"
      round
      :close-on-click-overlay="false"
      @click-overlay="onApplyCancel"
    >
      <div class="apply-popup">
        <div class="popup-header">
          <h2 class="popup-title">{{ course.title }}</h2>
          <button class="popup-close" type="button" @click="onApplyCancel" :disabled="applySubmitLoading">
            <van-icon name="cross" size="20" />
          </button>
        </div>

        <div class="popup-body" v-if="!applySubmitted">
          <div v-if="formLoading" class="form-loading">
            <van-loading size="24" color="#a64d08" />
            <span>加载报名表单...</span>
          </div>

          <div v-else-if="applyForm && applyForm.fields" class="form-body">
            <div v-for="field in applyForm.fields" :key="field.fieldCode" class="form-field">
              <div class="form-field-header">
                <label class="form-field-label">
                  {{ field.label }}
                  <span v-if="field.required" class="form-field-required">*</span>
                </label>
              </div>

              <!-- 文本输入 -->
              <van-field
                v-if="field.widgetType === 'TEXT' || field.widgetType === 'TEXTAREA'"
                v-model="applyFormData['field_' + field.fieldCode]"
                :placeholder="field.placeholder || '请输入' + field.label"
                :type="field.widgetType === 'TEXTAREA' ? 'textarea' : 'text'"
                :rows="field.widgetType === 'TEXTAREA' ? 3 : 1"
                :required="field.required"
              />

              <!-- 数字输入 -->
              <van-field
                v-else-if="field.widgetType === 'NUMBER'"
                v-model="applyFormData['field_' + field.fieldCode]"
                :placeholder="field.placeholder || '请输入' + field.label"
                type="number"
                :required="field.required"
              />

              <!-- 日期选择 -->
              <van-field
                v-else-if="field.widgetType === 'DATE' || field.widgetType === 'DATETIME'"
                v-model="applyFormData['field_' + field.fieldCode]"
                :placeholder="field.placeholder || '请选择' + field.label"
                readonly
                clickable
                is-link
                :required="field.required"
                @click="openApplyDatePicker(field)"
              />

              <!-- 选择器 -->
              <van-field
                v-else-if="field.widgetType === 'SELECT'"
                :model-value="getApplyDisplayLabel(field, applyFormData['field_' + field.fieldCode])"
                :placeholder="field.placeholder || '请选择' + field.label"
                readonly
                clickable
                is-link
                :required="field.required"
                @click="openApplyPicker(field)"
              />

              <!-- 单选框 -->
              <div v-else-if="field.widgetType === 'RADIO'" class="radio-group">
                <van-radio-group v-model="applyFormData['field_' + field.fieldCode]" direction="horizontal">
                  <van-radio v-for="opt in parseApplyOptions(field)" :key="opt.value" :name="opt.value">
                    {{ opt.text }}
                  </van-radio>
                </van-radio-group>
              </div>

              <!-- 复选框 -->
              <div v-else-if="field.widgetType === 'CHECKBOX'" class="checkbox-group">
                <van-checkbox-group v-model="applyFormData['field_' + field.fieldCode]" direction="horizontal">
                  <van-checkbox v-for="opt in parseApplyOptions(field)" :key="opt.value" :name="opt.value">
                    {{ opt.text }}
                  </van-checkbox>
                </van-checkbox-group>
              </div>

              <!-- 其他类型：默认文本输入 -->
              <van-field
                v-else
                v-model="applyFormData['field_' + field.fieldCode]"
                :placeholder="field.placeholder || '请输入' + field.label"
                type="text"
                :required="field.required"
              />
            </div>
          </div>
        </div>

        <!-- 提交成功 -->
        <div v-else class="form-success">
          <van-icon name="checked" size="48" color="#07c160" />
          <p>报名申请已提交!</p>
        </div>

        <div class="popup-footer" v-if="applyForm && !applySubmitted">
          <button class="submit-btn" type="button" :disabled="applySubmitLoading || formLoading" @click="onApplySubmit">
            {{ applySubmitLoading ? '提交中...' : '提交申请' }}
          </button>
        </div>
        <div class="popup-footer" v-else-if="applySubmitted">
          <button class="submit-btn" type="button" @click="onApplyClose">关闭</button>
        </div>
      </div>
    </van-popup>

    <!-- 选择器 -->
    <van-popup v-model:show="applyPickerVisible" position="bottom" round>
      <van-picker
        :columns="applyPickerOptions"
        @confirm="onApplyPickerConfirm"
        @cancel="applyPickerVisible = false"
      />
    </van-popup>

    <!-- 日期选择器 -->
    <van-popup v-model:show="applyDatePickerVisible" position="bottom" round>
      <van-date-picker
        v-model="applySelectedDate"
        @confirm="onApplyDateConfirm"
        @cancel="applyDatePickerVisible = false"
      />
    </van-popup>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, reactive, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast } from 'vant'
import { MobileRecruitmentApi, type MobileTrainingVO, type FormFieldVO, type FormDetailVO, type SubmissionStatusVO } from '@/api/fabaosi/mobile-recruitment'
import { getCurrentUser, checkAndRedirectToLogin } from '@/utils/mobile-auth'
import { autoFillFormFields } from '@/utils/user-profile-mapping'

defineOptions({ name: 'MobileTrainingDetail' })

const route = useRoute()
const router = useRouter()
const loading = ref(false)

// 学修数据
const course = ref<MobileTrainingVO>({
  id: 0,
  title: '',
  subtitle: '',
  description: '',
  duration: '',
  schedule: '',
  maxParticipants: undefined,
  currentParticipants: 0,
  level: '',
  theme: 'green',
  sort: 0,
  formId: undefined,
  status: ''
})

// 是否已报名
const submitted = ref(false)

// 提交状态
const submissionStatus = ref<SubmissionStatusVO | null>(null)

// 审核是否通过
const isApproved = computed(() => submissionStatus.value?.submitted && submissionStatus.value?.status === 1)

// 审核是否拒绝
const isRejected = computed(() => submissionStatus.value?.submitted && submissionStatus.value?.status === 2)

// 学修班是否已满
const isTrainingFull = computed(() => {
  if (!course.value.maxParticipants || course.value.maxParticipants === 0) {
    return false // 无限制
  }
  return (course.value.currentParticipants || 0) >= course.value.maxParticipants
})

// 格式化人数限制显示
const formatParticipantLimit = (limit?: number): string => {
  if (!limit || limit === 0) {
    return '无限制'
  }
  return String(limit)
}

// 状态样式类名
const statusClass = computed(() => {
  if (!submissionStatus.value?.submitted) return ''
  const status = submissionStatus.value.status
  if (status === 1) return 'status-approved'
  if (status === 2) return 'status-rejected'
  return 'status-pending'
})

// 状态图标
const statusIcon = computed(() => {
  if (!submissionStatus.value?.submitted) return 'info-o'
  const status = submissionStatus.value.status
  if (status === 1) return 'passed'
  if (status === 2) return 'warning-o'
  return 'clock-o'
})

// 报名表单弹层相关
const applyVisible = ref(false)
const applySubmitted = ref(false)
const applySubmitLoading = ref(false)
const formLoading = ref(false)
const applyForm = ref<FormDetailVO | null>(null)
const applyFormData = reactive<Record<string, any>>({})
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

// 选择器
const applyPickerVisible = ref(false)
const applyCurrentPickerField = ref('')
const applyPickerOptions = ref<{ text: string; value: string }[]>([])
// 日期选择器
const applyDatePickerVisible = ref(false)
const applyCurrentDateField = ref('')
const applySelectedDate = ref<string[]>([])

// 返回学修列表
const goBack = () => {
  router.replace({ name: 'MobileTraining' })
}

// 跳转到课程列表页
const goToCourseList = async () => {
  // 检查移动端登录状态
  const isLoggedIn = await checkAndRedirectToLogin()
  if (!isLoggedIn) return

  const trainingId = Number(route.params.id)
  router.push(`/mobile/course/list/${trainingId}`)
}

// 加载课程详情
const loadCourseDetail = async () => {
  const id = Number(route.params.id)
  if (!id) {
    showToast('无效的学修ID')
    goBack()
    return
  }

  loading.value = true
  try {
    course.value = await MobileRecruitmentApi.getTrainingDetail(id)
    
    // 检查是否已报名 + 获取提交状态
    try {
      const statusResult = await MobileRecruitmentApi.getSubmissionStatus('training', course.value.id)
      submissionStatus.value = statusResult
      submitted.value = statusResult.submitted
    } catch {
      // 新接口失败时，降级用 checkSubmitted 检查是否已报名
      try {
        const trainingForm = await MobileRecruitmentApi.getTrainingForm()
        if (trainingForm?.id) {
          submitted.value = await MobileRecruitmentApi.checkSubmitted(
            trainingForm.id, 'training', course.value.id
          )
        }
      } catch {
        // 忽略
      }
    }
  } catch (error) {
    console.error('加载课程详情失败:', error)
    showToast('加载失败，请重试')
  } finally {
    loading.value = false
  }
}

// 点击报名
const onApply = async () => {
  // 检查登录状态，未登录则跳转到移动端登录页
  const isLoggedIn = await checkAndRedirectToLogin()
  if (!isLoggedIn) return

  // 检查是否已满
  if (isTrainingFull.value) {
    showToast('该学修班人数已满，无法报名')
    return
  }

  if (submitted.value) {
    showToast('您已经提交过信息，请勿重复提交')
    return
  }
  // 检查是否已提交（先用 training-form 接口获取 formId）
  try {
    const trainingForm = await MobileRecruitmentApi.getTrainingForm()
    if (trainingForm?.id) {
      const alreadySubmitted = await MobileRecruitmentApi.checkSubmitted(
        trainingForm.id, 'training', course.value.id
      )
      if (alreadySubmitted) {
        submitted.value = true
        showToast('您已经提交过信息，请勿重复提交')
        return
      }
    }
  } catch (error) {
    console.error('检查重复提交失败:', error)
  }
  openApplyForm()
}

// 打开报名表单
const openApplyForm = async () => {
  applySubmitted.value = false
  applyVisible.value = true
  formLoading.value = true

  try {
    applyForm.value = await MobileRecruitmentApi.getTrainingForm()

    // 清空表单数据
    Object.keys(applyFormData).forEach(key => delete applyFormData[key])
    // 清空字典缓存
    Object.keys(dictOptionsCache).forEach(key => delete dictOptionsCache[key])

    // 自动填充当前用户信息
    const currentUser = getCurrentUser()
    if (applyForm.value?.fields) {
      autoFillFormFields(applyForm.value.fields, currentUser, applyFormData)

      // 预加载所有字典选项（使用移动端API）
      const dictTypes = new Set<string>()
      applyForm.value.fields.forEach(field => {
        if (field.optionSource === 'DICT' && field.optionDictType) {
          dictTypes.add(field.optionDictType)
        }
      })
      await Promise.all(Array.from(dictTypes).map(dictType => loadDictOptions(dictType)))
    }
  } catch (error) {
    console.error('加载报名表单失败:', error)
    showToast('加载报名表单失败')
    applyVisible.value = false
  } finally {
    formLoading.value = false
  }
}

// 关闭报名弹层
const onApplyCancel = () => {
  if (applySubmitLoading.value) return
  applyVisible.value = false
}

// 提交后关闭
const onApplyClose = () => {
  applyVisible.value = false
  applySubmitted.value = false
}

// 解析选择项（手动或字典）
const parseApplyOptions = (field: FormFieldVO): { text: string; value: string }[] => {
  if (field.optionSource === 'DICT' && field.optionDictType) {
    return dictOptionsCache[field.optionDictType] || []
  }
  if (field.optionSource === 'MANUAL' && field.optionItems) {
    try {
      return JSON.parse(field.optionItems).map((item: any) => ({ text: item.label, value: item.value }))
    } catch {
      return []
    }
  }
  return []
}

// 获取选项显示标签
const getApplyDisplayLabel = (field: FormFieldVO, value: any): string => {
  if (!value && value !== 0) return ''
  const options = parseApplyOptions(field)
  const option = options.find(item => item.value === value || item.value === String(value))
  return option ? option.text : String(value)
}

// 打开选择器
const openApplyPicker = (field: FormFieldVO) => {
  applyCurrentPickerField.value = 'field_' + field.fieldCode
  applyPickerOptions.value = parseApplyOptions(field)
  applyPickerVisible.value = true
}

// 确认选择
const onApplyPickerConfirm = ({ selectedOptions }: any) => {
  if (selectedOptions && selectedOptions[0]) {
    applyFormData[applyCurrentPickerField.value] = selectedOptions[0].value
  }
  applyPickerVisible.value = false
}

// 打开日期选择器
const openApplyDatePicker = (field: FormFieldVO) => {
  applyCurrentDateField.value = 'field_' + field.fieldCode
  const existingValue = applyFormData[applyCurrentDateField.value] || ''
  if (existingValue && typeof existingValue === 'string' && existingValue.includes('-')) {
    const parts = existingValue.split('-')
    applySelectedDate.value = parts
  } else {
    const now = new Date()
    applySelectedDate.value = [
      String(now.getFullYear()),
      String(now.getMonth() + 1).padStart(2, '0'),
      String(now.getDate()).padStart(2, '0')
    ]
  }
  applyDatePickerVisible.value = true
}

// 确认日期选择
const onApplyDateConfirm = ({ selectedValues }: any) => {
  const [year, month, day] = selectedValues
  const dateStr = `${year}-${String(month).padStart(2, '0')}-${String(day).padStart(2, '0')}`
  applyFormData[applyCurrentDateField.value] = dateStr
  applyDatePickerVisible.value = false
}

// 提交报名
const onApplySubmit = async () => {
  if (!applyForm.value) return

  // 验证必填字段
  for (const field of applyForm.value.fields) {
    if (field.required) {
      const value = applyFormData['field_' + field.fieldCode]
      if (!value || (typeof value === 'string' && value.trim() === '')) {
        showToast(`请填写${field.label}`)
        return
      }
    }
  }

  applySubmitLoading.value = true

  try {
    const values = applyForm.value.fields.map(field => ({
      fieldCode: field.fieldCode,
      value: String(applyFormData['field_' + field.fieldCode] || '')
    }))

    await MobileRecruitmentApi.submitForm({
      formId: applyForm.value.id,
      bizType: 'training',
      bizId: course.value.id,
      values
    })

    applySubmitted.value = true
    submitted.value = true
    // 更新提交状态
    submissionStatus.value = {
      submitted: true,
      status: 0,
      statusText: '待审核',
      remark: ''
    }
  } catch (error: any) {
    console.error('报名申请失败:', error)
    const errorMsg = error?.message || error?.response?.data?.msg || ''
    showToast(errorMsg || '申请失败，请重试')
  } finally {
    applySubmitLoading.value = false
  }
}

onMounted(() => {
  loadCourseDetail()
})
</script>

<style scoped lang="scss">
.mobile-training-detail {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: #fffdf8;
  color: #4d3324;
}

// 顶部导航栏
.detail-nav {
  position: sticky;
  top: 0;
  z-index: 100;
  pointer-events: none;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 48px;
  padding: 0 12px;
  background: #fffdf8;
  border-bottom: 1px solid #e8ddcf;
}

.nav-btn {
  pointer-events: auto;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  padding: 0;
  color: #5e493c;
  background: transparent;
  border: 0;
  border-radius: 50%;
  font-size: 20px;
  cursor: pointer;

  &:active {
    background: #f4eee5;
  }
}

.nav-title {
  font-size: 18px;
  font-weight: 700;
  color: #3f2718;
}

.nav-placeholder {
  width: 36px;
}

// 主内容区
.scroll-container {
  position: relative;
  z-index: 1;
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  -webkit-overflow-scrolling: touch;
  padding-bottom: 72px;
}

// 顶部装饰区域
.hero-section {
  position: relative;
  padding: 40px 20px 36px;
  text-align: center;
  background: linear-gradient(180deg, #f0e1cd 0%, #f8efe5 100%);
}

.hero-cover {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  overflow: hidden;
  pointer-events: none;
}

.hero-gradient {
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, rgba(177, 90, 10, 0.08) 0%, rgba(134, 64, 3, 0.05) 100%);
}

.hero-title {
  position: relative;
  z-index: 1;
  margin: 0 0 16px;
  font-size: 24px;
  font-weight: 800;
  line-height: 1.3;
  color: #2f1d14;
}

.hero-tags {
  position: relative;
  z-index: 1;
  display: flex;
  gap: 10px;
  justify-content: center;
  flex-wrap: wrap;
}

.hero-tag {
  display: inline-flex;
  align-items: center;
  height: 26px;
  padding: 0 14px;
  border-radius: 999px;
  background: #f5eadf;
  color: #9a6b45;
  font-size: 13px;
  font-weight: 600;

  &.level {
    background: #f0e6d8;
    color: #8b6245;
  }
}

// 信息卡片
.info-card {
  margin: 16px;
  padding: 18px;
  background: #fffdfa;
  border: 1px solid #e2d7ca;
  border-radius: 16px;
  box-shadow: 0 2px 10px rgba(86, 56, 32, 0.08);
}

.info-item {
  display: flex;
  gap: 12px;
  align-items: flex-start;
  padding: 10px 0;

  &:not(:last-child) {
    border-bottom: 1px solid #f0e6d8;
  }
}

.info-icon {
  flex-shrink: 0;
  width: 24px;
  height: 24px;
  color: #a64d08;
  font-size: 20px;
  margin-top: 2px;
}

.info-content {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.info-label {
  font-size: 13px;
  color: #8b735e;
}

.info-value {
  font-size: 15px;
  font-weight: 600;
  color: #2f1d14;
  line-height: 1.4;
}

// 内容区域
.content-section {
  margin: 0 16px 20px;
}

.section-title {
  margin: 0 0 16px;
  font-size: 18px;
  font-weight: 700;
  color: #3f2a1d;
  padding-bottom: 10px;
  border-bottom: 2px solid #e2d7ca;
}

.rich-content {
  font-size: 15px;
  line-height: 1.8;
  color: #4d3324;

  :deep(p) {
    margin: 0 0 12px;
  }

  :deep(img) {
    max-width: 100%;
    height: auto;
    border-radius: 8px;
    margin: 12px 0;
  }
}

.empty-content {
  padding: 40px 0;
  text-align: center;
  font-size: 14px;
  color: #9d9389;
}

.bottom-spacer {
  height: 20px;
}

// 审核状态提示
.status-notice {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  margin: 16px;
  padding: 14px 16px;
  border-radius: 12px;
  font-size: 14px;
  line-height: 22px;

  &.status-approved {
    background: #f0f9eb;
    border: 1px solid #b3e19d;
    .status-icon { color: #67c23a; }
    .status-text { color: #3a9c1f; }
  }

  &.status-rejected {
    background: #fef0f0;
    border: 1px solid #fbc4c4;
    .status-icon { color: #f56c6c; }
    .status-text { color: #d63031; }
  }

  &.status-pending {
    background: #fdf6ec;
    border: 1px solid #f3d19e;
    .status-icon { color: #e6a23c; }
    .status-text { color: #b8860b; }
  }
}

.status-icon {
  flex-shrink: 0;
  font-size: 20px;
  margin-top: 1px;
}

.status-content {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.status-text {
  font-weight: 700;
}

.status-remark {
  font-size: 13px;
  color: #6b5c4d;
  line-height: 20px;
}

// 立即学习按钮
.btn-learning {
  background: linear-gradient(180deg, #e8f5e9 0%, #c8e6c9 100%);
  border-color: #a5d6a7;
  color: #2e7d32;
}

// 底部固定按钮
.fixed-footer {
  position: fixed;
  right: 0;
  bottom: 0;
  left: 0;
  z-index: 99;
  padding: 12px 16px calc(12px + env(safe-area-inset-bottom));
  background: #fffdf8;
  border-top: 1px solid #e8ddcf;
}

.apply-btn {
  width: 100%;
  height: 38px;
  margin-top: 0;
  border: 1px solid #dfceb6;
  border-radius: 10px;
  background: linear-gradient(180deg, #fbf6ef 0%, #f3ece2 100%);
  color: #5f3c1f;
  font-size: 14px;
  font-weight: 700;
  cursor: pointer;

  &:disabled {
    opacity: 0.68;
    cursor: not-allowed;
  }

  &:active:not(:disabled) {
    transform: translateY(1px);
    box-shadow: 0 5px 12px rgba(86, 56, 32, 0.12);
  }
}

// ===== 报名弹窗样式（与招聘详情页一致） =====
.apply-popup-shell {
  overflow: hidden;
  background: #fffdf9;
  border-radius: 20px 20px 0 0;
}

:deep(.apply-popup-shell.van-popup--bottom) {
  left: 50%;
  width: min(420px, 100vw);
  margin-left: calc(min(420px, 100vw) / -2);
}

.apply-popup {
  display: flex;
  flex-direction: column;
  max-height: min(78vh, 620px);
  padding: 24px 22px 0;
  color: #17120c;
  background: #fffdf9;
}

.popup-header {
  display: flex;
  flex: 0 0 auto;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
  margin-bottom: 22px;
}

.popup-title {
  margin: 0;
  font-size: 18px;
  font-weight: 800;
  line-height: 1.25;
  color: #17120c;
}

.popup-close {
  display: inline-flex;
  flex: 0 0 auto;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  padding: 0;
  color: #4f463e;
  background: #f4eee5;
  border: 0;
  border-radius: 50%;
  cursor: pointer;

  &:disabled {
    opacity: 0.56;
  }
}

.popup-body {
  flex: 1 1 auto;
  min-height: 0;
  padding-right: 1px;
  overflow-y: auto;
  -webkit-overflow-scrolling: touch;

  &::-webkit-scrollbar {
    display: none;
  }
}

.form-body {
  display: grid;
  gap: 15px;
}

.form-field {
  min-width: 0;
}

.form-field-header {
  margin-bottom: 7px;
}

.form-field-label {
  display: inline-flex;
  align-items: center;
  font-size: 14px;
  font-weight: 700;
  line-height: 1.2;
  color: #17120c;
}

.form-field-required {
  margin-left: 4px;
}

.radio-group,
.checkbox-group {
  min-height: 24px;
  padding: 1px 0 0;
}

.popup-footer {
  flex: 0 0 auto;
  padding: 20px 0 calc(18px + env(safe-area-inset-bottom));
  background: #fffdf9;
}

.submit-btn {
  width: 100%;
  height: 42px;
  padding: 0 12px;
  font-size: 15px;
  font-weight: 700;
  line-height: 1;
  color: #fffdf9;
  background: linear-gradient(135deg, #f2992d 0%, #c96510 100%);
  border: 0;
  border-radius: 999px;
  box-shadow: 0 8px 18px rgb(201 101 16 / 22%);

  &:disabled {
    opacity: 0.72;
  }
}

.form-loading,
.form-success {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 180px;
  font-size: 14px;
  color: #806c5b;
  text-align: center;
}

.form-loading {
  gap: 10px;
}

.form-success {
  flex-direction: column;
  gap: 12px;
  padding: 24px 0;

  p {
    margin: 0;
    font-size: 15px;
    font-weight: 700;
    color: #17120c;
  }
}

:deep(.apply-popup .van-cell) {
  align-items: center;
  min-height: 34px;
  padding: 0 12px;
  overflow: hidden;
  background: #fffdf9;
  border: 1px solid #eee4d7;
  border-radius: 8px;
  box-shadow: 0 2px 7px rgb(73 50 22 / 5%);
}

:deep(.apply-popup .van-cell::after) {
  display: none;
}

:deep(.apply-popup .van-field__control) {
  min-height: 32px;
  font-size: 14px;
  line-height: 1.45;
  color: #17120c;
}

:deep(.apply-popup .van-field__control::placeholder) {
  color: #9d9389;
}

:deep(.apply-popup textarea.van-field__control) {
  min-height: 58px;
  padding: 9px 0;
  resize: none;
}

:deep(.apply-popup .van-field__right-icon) {
  color: #a9a19a;
}

:deep(.apply-popup .van-radio-group--horizontal),
:deep(.apply-popup .van-checkbox-group--horizontal) {
  flex-wrap: wrap;
  gap: 12px 18px;
}

:deep(.apply-popup .van-radio),
:deep(.apply-popup .van-checkbox) {
  margin: 0;
  overflow: visible;
}

:deep(.apply-popup .van-radio__label),
:deep(.apply-popup .van-checkbox__label) {
  margin-left: 7px;
  font-size: 14px;
  line-height: 1.3;
  color: #2a231d;
}

:deep(.apply-popup .van-radio__icon),
:deep(.apply-popup .van-checkbox__icon) {
  font-size: 16px;
}

:deep(.apply-popup .van-radio__icon--checked .van-icon),
:deep(.apply-popup .van-checkbox__icon--checked .van-icon) {
  color: #fff;
  background-color: #a64d08;
  border-color: #a64d08;
}

@media (min-width: 480px) {
  .mobile-training-detail {
    max-width: 420px;
    margin: 0 auto;
    border-right: 1px solid #eee5d8;
    border-left: 1px solid #eee5d8;
  }

  .fixed-footer {
    left: 50%;
    width: min(420px, 100vw);
    margin-left: calc(min(420px, 100vw) / -2);
  }
}
</style>
