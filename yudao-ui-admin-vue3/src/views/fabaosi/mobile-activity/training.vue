<template>
  <div class="mobile-training">
    <main class="page-content">
      <section class="hero">
        <h1>修学次第</h1>
        <p>从结缘到信仰，从学习到实修，从自利到利他</p>
      </section>

      <section class="path-card">
        <h2>修学路线</h2>
        <div class="path-steps">
          <template v-for="(step, index) in studyPath" :key="step.name">
            <div class="path-step">
              <span class="step-dot" :class="{ active: index === 0 }">{{ step.index }}</span>
              <span class="step-name">{{ step.name }}</span>
            </div>
            <van-icon v-if="index < studyPath.length - 1" class="step-arrow" name="arrow" />
          </template>
        </div>
      </section>

      <section class="course-list" v-loading="loading">
        <article
          v-for="course in courses"
          :key="course.id"
          class="course-card"
          :class="course.theme"
        >
          <div class="course-main">
            <div class="course-copy">
              <h3>{{ course.title }}</h3>
              <p class="course-subtitle">{{ course.subtitle }}</p>
            </div>
            <div class="course-icon">
              <van-icon name="bookmark-o" />
            </div>
          </div>

          <p class="course-desc">{{ course.description }}</p>

          <div class="course-meta">
            <span v-if="course.duration">
              <van-icon name="clock-o" />
              {{ course.duration }}
            </span>
            <span v-if="course.schedule">
              <van-icon name="calendar-o" />
              {{ course.schedule }}
            </span>
            <span>
              <van-icon name="friends-o" />
              {{ course.currentParticipants || 0 }}人
            </span>
          </div>

          <div class="course-footer">
            <span class="level-tag">{{ course.level }}</span>
            <span v-if="submittedMap[course.id]" class="enrolled-tag">已报名</span>
            <button class="detail-button" type="button" @click="onViewDetail(course)">
              查看详情
              <van-icon name="arrow" />
            </button>
          </div>
        </article>

        <div v-if="!loading && courses.length === 0" class="empty-tip">暂无培训课程</div>
      </section>

      <section class="notice-card">
        <strong>报名须知：</strong>
        <span>培训班实行阶梯制学习，建议从净缘班开始。特殊情况可联系客堂咨询。</span>
      </section>
    </main>

    <!-- 详情弹层 -->
    <van-popup
      v-model:show="detailVisible"
      position="bottom"
      round
      :close-on-click-overlay="true"
      class="detail-popup-shell"
    >
      <div class="detail-popup">
        <div class="popup-header">
          <h2 class="popup-title">{{ detailCourse?.title }}</h2>
          <button class="popup-close" type="button" @click="detailVisible = false">
            <van-icon name="cross" size="20" />
          </button>
        </div>
        <div class="popup-body">
          <p v-if="detailCourse?.subtitle" class="detail-subtitle">{{ detailCourse.subtitle }}</p>
          <div v-if="detailCourse?.description" class="detail-desc">{{ detailCourse.description }}</div>

          <div class="detail-info-grid">
            <div v-if="detailCourse?.duration" class="detail-info-item">
              <van-icon name="clock-o" />
              <span>培训时长：{{ detailCourse.duration }}</span>
            </div>
            <div v-if="detailCourse?.schedule" class="detail-info-item">
              <van-icon name="calendar-o" />
              <span>培训周期：{{ detailCourse.schedule }}</span>
            </div>
            <div class="detail-info-item">
              <van-icon name="friends-o" />
              <span>已报名：{{ detailCourse?.currentParticipants || 0 }}人</span>
            </div>
            <div v-if="detailCourse?.maxParticipants" class="detail-info-item">
              <van-icon name="user-o" />
              <span>人数限制：{{ detailCourse.maxParticipants }}人</span>
            </div>
            <div v-if="detailCourse?.level" class="detail-info-item">
              <van-icon name="medal-o" />
              <span>级别：{{ detailCourse.level }}</span>
            </div>
          </div>
        </div>

        <div class="popup-footer">
          <button
            class="apply-btn"
            type="button"
            :disabled="submittedMap[detailCourse?.id ?? 0]"
            @click="onApply"
          >
            <van-icon name="edit" />
            <span v-if="submittedMap[detailCourse?.id ?? 0]">已报名</span>
            <span v-else>立即报名</span>
          </button>
        </div>
      </div>
    </van-popup>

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
          <h2 class="popup-title">{{ detailCourse?.title }}</h2>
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

              <van-field
                v-if="field.widgetType === 'TEXT' || field.widgetType === 'TEXTAREA'"
                v-model="applyFormData['field_' + field.fieldCode]"
                :placeholder="field.placeholder || '请输入' + field.label"
                :type="field.widgetType === 'TEXTAREA' ? 'textarea' : 'text'"
                :rows="field.widgetType === 'TEXTAREA' ? 3 : 1"
                :required="field.required"
              />

              <van-field
                v-else-if="field.widgetType === 'NUMBER'"
                v-model="applyFormData['field_' + field.fieldCode]"
                :placeholder="field.placeholder || '请输入' + field.label"
                type="number"
                :required="field.required"
              />

              <van-field
                v-else-if="field.widgetType === 'DATE' || field.widgetType === 'DATETIME'"
                v-model="applyFormData['field_' + field.fieldCode]"
                :placeholder="field.placeholder || '请选择' + field.label"
                readonly clickable is-link
                :required="field.required"
                @click="openApplyDatePicker(field)"
              />

              <van-field
                v-else-if="field.widgetType === 'SELECT'"
                :model-value="getApplyDisplayLabel(field, applyFormData['field_' + field.fieldCode])"
                :placeholder="field.placeholder || '请选择' + field.label"
                readonly clickable is-link
                :required="field.required"
                @click="openApplyPicker(field)"
              />

              <div v-else-if="field.widgetType === 'RADIO'" class="radio-group">
                <van-radio-group v-model="applyFormData['field_' + field.fieldCode]" direction="horizontal">
                  <van-radio v-for="opt in parseApplyOptions(field)" :key="opt.value" :name="opt.value">
                    {{ opt.text }}
                  </van-radio>
                </van-radio-group>
              </div>

              <div v-else-if="field.widgetType === 'CHECKBOX'" class="checkbox-group">
                <van-checkbox-group v-model="applyFormData['field_' + field.fieldCode]" direction="horizontal">
                  <van-checkbox v-for="opt in parseApplyOptions(field)" :key="opt.value" :name="opt.value">
                    {{ opt.text }}
                  </van-checkbox>
                </van-checkbox-group>
              </div>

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
      <van-picker :columns="applyPickerOptions" @confirm="onApplyPickerConfirm" @cancel="applyPickerVisible = false" />
    </van-popup>

    <!-- 日期选择器 -->
    <van-popup v-model:show="applyDatePickerVisible" position="bottom" round>
      <van-date-picker v-model="applySelectedDate" @confirm="onApplyDateConfirm" @cancel="applyDatePickerVisible = false" />
    </van-popup>

    <MobileTabbar active="/mobile/training" />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { showToast } from 'vant'
import MobileTabbar from './components/MobileTabbar.vue'
import { MobileRecruitmentApi, type MobileTrainingVO, type FormFieldVO, type FormDetailVO } from '@/api/fabaosi/mobile-recruitment'
import { getCurrentUser } from '@/utils/mobile-auth'
import { autoFillFormFields } from '@/utils/user-profile-mapping'
import { getStrDictOptions } from '@/utils/dict'

defineOptions({ name: 'MobileTraining' })

const loading = ref(false)
const courses = ref<MobileTrainingVO[]>([])
const submittedMap = reactive<Record<number, boolean>>({})

const studyPath = [
  { index: 1, name: '净缘' },
  { index: 2, name: '净信' },
  { index: 3, name: '净行' },
  { index: 4, name: '净果' }
]

// 详情弹层
const detailVisible = ref(false)
const detailCourse = ref<MobileTrainingVO | null>(null)

// 报名表单弹层
const applyVisible = ref(false)
const applySubmitted = ref(false)
const applySubmitLoading = ref(false)
const formLoading = ref(false)
const applyForm = ref<FormDetailVO | null>(null)
const applyFormData = reactive<Record<string, any>>({})
const applyPickerVisible = ref(false)
const applyCurrentPickerField = ref('')
const applyPickerOptions = ref<{ text: string; value: string }[]>([])
const applyDatePickerVisible = ref(false)
const applyCurrentDateField = ref('')
const applySelectedDate = ref<string[]>([])

// 加载课程列表
const loadCourses = async () => {
  loading.value = true
  try {
    courses.value = await MobileRecruitmentApi.getTrainingPublicList()
  } catch (error) {
    console.error('加载培训课程失败:', error)
  } finally {
    loading.value = false
  }
}

// 检查已报名状态
const checkSubmittedStatus = async () => {
  for (const course of courses.value) {
    if (course.formId) {
      try {
        const submitted = await MobileRecruitmentApi.checkSubmitted(course.formId, 'training', course.id)
        submittedMap[course.id] = submitted
      } catch {
        // 忽略检查失败
      }
    }
  }
}

// 查看详情
const onViewDetail = (course: MobileTrainingVO) => {
  detailCourse.value = course
  detailVisible.value = true
}

// 点击报名
const onApply = async () => {
  if (submittedMap[detailCourse.value?.id ?? 0]) {
    showToast('您已经提交过信息，请勿重复提交')
    return
  }
  // 检查是否已提交（先用 training-form 接口获取 formId）
  try {
    const trainingForm = await MobileRecruitmentApi.getTrainingForm()
    if (trainingForm?.id) {
      const alreadySubmitted = await MobileRecruitmentApi.checkSubmitted(
        trainingForm.id, 'training', detailCourse.value!.id
      )
      if (alreadySubmitted) {
        submittedMap[detailCourse.value!.id] = true
        showToast('您已经提交过信息，请勿重复提交')
        return
      }
    }
  } catch (error) {
    console.error('检查重复提交失败:', error)
  }
  // 关闭详情弹层，打开报名弹层
  detailVisible.value = false
  openApplyForm()
}

// 打开报名表单（使用 training-form 接口，按 form_type='training' 加载）
const openApplyForm = async () => {
  applySubmitted.value = false
  applyVisible.value = true
  formLoading.value = true

  try {
    applyForm.value = await MobileRecruitmentApi.getTrainingForm()
    Object.keys(applyFormData).forEach(key => delete applyFormData[key])

    const currentUser = getCurrentUser()
    if (applyForm.value?.fields) {
      autoFillFormFields(applyForm.value.fields, currentUser, applyFormData)
    }
  } catch (error) {
    console.error('加载报名表单失败:', error)
    showToast('加载报名表单失败')
    applyVisible.value = false
  } finally {
    formLoading.value = false
  }
}

// 关闭弹层
const onApplyCancel = () => {
  if (applySubmitLoading.value) return
  applyVisible.value = false
}

const onApplyClose = () => {
  applyVisible.value = false
  applySubmitted.value = false
  // 刷新列表和状态
  loadCourses()
}

// 解析选项
const parseApplyOptions = (field: FormFieldVO): { text: string; value: string }[] => {
  if (field.optionSource === 'DICT' && field.optionDictType) {
    return getStrDictOptions(field.optionDictType).map((item: any) => ({ text: item.label, value: item.value }))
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

const onApplyPickerConfirm = ({ selectedOptions }: any) => {
  if (selectedOptions && selectedOptions[0]) {
    applyFormData[applyCurrentPickerField.value] = selectedOptions[0].value
  }
  applyPickerVisible.value = false
}

// 日期选择器
const openApplyDatePicker = (field: FormFieldVO) => {
  applyCurrentDateField.value = 'field_' + field.fieldCode
  const existingValue = applyFormData[applyCurrentDateField.value] || ''
  if (existingValue && typeof existingValue === 'string' && existingValue.includes('-')) {
    applySelectedDate.value = existingValue.split('-')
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

const onApplyDateConfirm = ({ selectedValues }: any) => {
  const [year, month, day] = selectedValues
  applyFormData[applyCurrentDateField.value] = `${year}-${String(month).padStart(2, '0')}-${String(day).padStart(2, '0')}`
  applyDatePickerVisible.value = false
}

// 提交报名
const onApplySubmit = async () => {
  if (!applyForm.value) return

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
      bizId: detailCourse.value?.id,
      values
    })

    applySubmitted.value = true
    if (detailCourse.value?.id) {
      submittedMap[detailCourse.value.id] = true
    }
  } catch (error: any) {
    console.error('报名申请失败:', error)
    const errorMsg = error?.message || error?.response?.data?.msg || ''
    showToast(errorMsg || '申请失败，请重试')
  } finally {
    applySubmitLoading.value = false
  }
}

onMounted(async () => {
  await loadCourses()
  checkSubmittedStatus()
})
</script>

<style scoped lang="scss">
.mobile-training {
  display: flex;
  height: 100vh;
  overflow: hidden;
  color: #1e130d;
  background: #fbf5e8;
  flex-direction: column;
}

.page-content {
  flex: 1;
  min-height: 0;
  padding-bottom: 74px;
  overflow-y: auto;
  -webkit-overflow-scrolling: touch;
}

.hero {
  height: 147px;
  padding-top: 50px;
  text-align: center;
  background:
    linear-gradient(180deg, rgb(239 220 199 / 82%) 0%, rgb(249 238 222 / 92%) 100%),
    radial-gradient(circle at 15% 12%, rgb(255 255 255 / 70%), transparent 34%),
    #ead2b7;

  h1 { margin: 0; font-size: 18px; font-weight: 700; line-height: 25px; color: #2b1409; }
  p  { margin: 8px 18px 0; font-size: 13px; line-height: 20px; color: #80634e; }
}

.path-card {
  position: relative; z-index: 1;
  padding: 16px 15px 13px; margin: -22px 16px 15px;
  background: #fffefb; border: 1px solid #eee3d4; border-radius: 12px;
  box-shadow: 0 2px 6px rgb(73 47 27 / 16%);

  h2 {
    position: relative; padding-left: 11px; margin: 0 0 17px;
    font-size: 15px; font-weight: 700; line-height: 20px; color: #1f130d;
    &::before { position: absolute; top: 2px; left: 0; width: 3px; height: 15px; background: #a74f05; border-radius: 2px; content: ''; }
  }
}

.path-steps { display: grid; grid-template-columns: 1fr 18px 1fr 18px 1fr 18px 1fr; align-items: start; }
.path-step  { display: flex; align-items: center; min-width: 0; flex-direction: column; }

.step-dot {
  display: inline-flex; width: 37px; height: 37px;
  font-size: 14px; font-weight: 700; line-height: 1;
  color: #6f5f52; background: #f2ede5; border-radius: 50%;
  align-items: center; justify-content: center;
  &.active { color: #fff; background: #a54d04; }
}

.step-name  { margin-top: 9px; font-size: 12px; line-height: 16px; color: #6c5b4d; }
.step-arrow { margin-top: 17px; font-size: 13px; color: #a9998a; }

.course-list { padding: 0 16px; }

.course-card {
  padding: 20px 17px 15px; margin-bottom: 14px; border-radius: 12px; box-shadow: none;

  &.green  { background: #edfdf4; border: 1px solid #a9f2cb; .course-icon { color: #00a86a; background: #c3f8dc; } .level-tag { color: #766855; background: #f3fff8; } }
  &.yellow { background: #fffced; border: 1px solid #ffe08f; .course-icon { color: #ff8200; background: #fff0bb; } .level-tag { color: #766855; background: #fff9dc; } }
  &.blue   { background: #edf8ff; border: 1px solid #bae4ff; .course-icon { color: #0084ff; background: #d5f0ff; } .level-tag { color: #766855; background: #f6fbff; } }
  &.pink   { background: #fff3f6; border: 1px solid #ffcbd7; .course-icon { color: #ff1f57; background: #ffe1e8; } .level-tag { color: #766855; background: #fff9fb; } }
}

.course-main { display: flex; align-items: flex-start; justify-content: space-between; gap: 14px; }
.course-copy { min-width: 0; h3 { margin: 1px 0 4px; font-size: 17px; font-weight: 700; line-height: 24px; color: #14100c; } }
.course-subtitle { margin: 0; font-size: 14px; line-height: 20px; color: #725f4d; }
.course-icon {
  display: inline-flex; width: 44px; height: 44px; margin-top: 0;
  font-size: 21px; border-radius: 15px; align-items: center; justify-content: center; flex: 0 0 auto;
}

.course-desc  { margin: 14px 0 12px; font-size: 13px; line-height: 22px; color: #5f554c; }

.course-meta {
  display: flex; padding-bottom: 14px; font-size: 11px; line-height: 16px;
  color: #6c6157; white-space: nowrap; border-bottom: 1px solid rgb(117 91 59 / 12%);
  align-items: center; gap: 8px;
  span { display: inline-flex; align-items: center; gap: 3px; min-width: 0; }
  .van-icon { flex: 0 0 auto; font-size: 14px; color: #685b50; }
}

.course-footer { display: flex; align-items: center; justify-content: space-between; padding-top: 14px; gap: 8px; }

.level-tag {
  display: inline-flex; height: 22px; min-width: 47px; padding: 0 9px;
  font-size: 12px; line-height: 1; border-radius: 999px; align-items: center; justify-content: center;
}

.enrolled-tag {
  display: inline-flex; height: 22px; padding: 0 9px;
  font-size: 12px; line-height: 1; color: #fff; background: #07c160;
  border-radius: 999px; align-items: center; justify-content: center;
}

.detail-button {
  display: inline-flex; height: 24px; padding: 0 1px 0 8px;
  font-size: 13px; font-weight: 700; line-height: 1;
  color: #9f4a04; background: transparent; border: 0; align-items: center; gap: 3px;
  .van-icon { font-size: 14px; }
}

.empty-tip { text-align: center; padding: 40px 0; color: #9ca3af; font-size: 14px; }

.notice-card {
  padding: 14px 15px; margin: 8px 16px 16px;
  font-size: 12px; line-height: 21px; color: #6b5c4d;
  background: #f8f0e3; border: 1px solid #eadcc9; border-radius: 12px;
  strong { font-weight: 700; color: #2d2118; }
}

// ===== 详情弹层 =====
.detail-popup { max-height: 80vh; display: flex; flex-direction: column; }

.detail-subtitle { font-size: 15px; color: #725f4d; margin: 0 0 12px; line-height: 22px; }

.detail-desc {
  font-size: 14px; color: #5f554c; line-height: 24px;
  margin: 0 0 20px; padding-bottom: 16px; border-bottom: 1px solid #eee3d4;
  white-space: pre-wrap;
}

.detail-info-grid {
  display: flex; flex-wrap: wrap; gap: 12px;
}

.detail-info-item {
  display: inline-flex; align-items: center; gap: 6px;
  font-size: 13px; color: #6c6157;
  .van-icon { font-size: 16px; color: #a54d04; }
}

// ===== 弹层通用 =====
.popup-header {
  display: flex; align-items: center; justify-content: space-between;
  padding: 16px; border-bottom: 1px solid #eee3d4;
}

.popup-title { margin: 0; font-size: 17px; font-weight: 700; color: #1f130d; }
.popup-close { background: none; border: 0; color: #999; cursor: pointer; }
.popup-body  { flex: 1; overflow-y: auto; padding: 16px; }
.popup-footer { padding: 12px 16px; border-top: 1px solid #eee3d4; }

.apply-btn {
  display: flex; width: 100%; height: 44px;
  font-size: 16px; font-weight: 700; color: #fff;
  background: linear-gradient(135deg, #a54d04, #d4760a);
  border: 0; border-radius: 22px; align-items: center; justify-content: center; gap: 8px;
  &:disabled { background: #ccc; color: #fff; }
}

// ===== 报名表单 =====
.form-loading { display: flex; align-items: center; justify-content: center; gap: 8px; padding: 40px 0; color: #a64d08; }

.form-body { padding-bottom: 12px; }
.form-field { margin-bottom: 16px; }
.form-field-header { margin-bottom: 6px; }
.form-field-label { font-size: 14px; color: #333; }
.form-field-required { color: #f56c6c; margin-left: 2px; }

.radio-group, .checkbox-group { padding: 8px 0; }

.form-success {
  display: flex; flex-direction: column; align-items: center; justify-content: center;
  padding: 40px 0; gap: 12px;
  p { font-size: 16px; color: #07c160; font-weight: 700; }
}

.submit-btn {
  display: flex; width: 100%; height: 44px;
  font-size: 16px; font-weight: 700; color: #fff;
  background: linear-gradient(135deg, #a54d04, #d4760a);
  border: 0; border-radius: 22px; align-items: center; justify-content: center;
  &:disabled { background: #ccc; }
}

@media (width >= 480px) {
  .mobile-training { width: min(420px, 100vw); margin: 0 auto; }
}
</style>

<style lang="scss">
.detail-popup-shell { max-height: 80vh; }
.apply-popup-shell  { max-height: 90vh; }
</style>
