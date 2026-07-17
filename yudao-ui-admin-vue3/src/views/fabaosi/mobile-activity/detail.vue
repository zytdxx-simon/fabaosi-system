<template>
  <div class="mobile-activity-detail">
    <!-- 顶部导航栏 -->
    <header class="detail-nav">
      <button class="nav-btn" type="button" aria-label="返回" @click="goBack">
        <van-icon name="arrow-left" />
      </button>
      <span class="nav-title">活动详情</span>
      <span class="nav-placeholder"></span>
    </header>

    <main ref="scrollRef" class="scroll-container" v-loading="loading">
      <!-- 封面背景区域 -->
      <section class="hero-section">
        <div class="hero-cover">
          <van-image
            v-if="activity.coverImage"
            :src="activity.coverImage"
            fit="cover"
            class="hero-image"
          />
          <div v-else class="hero-placeholder"></div>
          <!-- 渐变遮罩 -->
          <div class="hero-overlay"></div>
        </div>
        <!-- 状态标签 -->
        <span v-if="activity.status" class="hero-status-badge" :class="activity.status">
          {{ getStatusText(activity.status) }}
        </span>
        <!-- 标题叠加在封面上 -->
        <h1 class="hero-title">{{ activity.title }}</h1>
      </section>

      <!-- 活动信息卡片 -->
      <section class="info-card">
        <div class="info-item">
          <van-icon name="calendar-o" class="info-icon" />
          <div class="info-content">
            <span class="info-label">活动时间</span>
            <span class="info-value">{{ formatTimeRange(activity.startTime, activity.endTime) }}</span>
          </div>
        </div>
        <div class="info-item">
          <van-icon name="location-o" class="info-icon" />
          <div class="info-content">
            <span class="info-label">活动地点</span>
            <span class="info-value">{{ activity.location || '地点待定' }}</span>
          </div>
        </div>
        <div class="info-item">
          <van-icon name="friends-o" class="info-icon" />
          <div class="info-content">
            <span class="info-label">报名人数</span>
            <span class="info-value">{{ activity.registeredCount || 0 }}/{{ formatParticipantLimit(activity.participantCount) }}<span v-if="activity.participantCount">人</span></span>
          </div>
        </div>
      </section>

      <!-- 图文内容区域 -->
      <section class="content-section">
        <div v-if="activity.graphicContent" class="rich-content" v-html="activity.graphicContent"></div>
        <div v-else class="empty-content">
          {{ activity.description || activity.introduction || '暂无活动详情' }}
        </div>
      </section>

      <!-- 报名相关区域 -->
      <section v-if="activity.hasRegistrationForm && (registrationVisible || hasRegistered || isActivityFull || isActivityExpired || registrationError || continueMode)" class="registration-section">
        <!-- 活动已过期提示 -->
        <div v-if="!registrationVisible && !hasRegistered && isActivityExpired" class="activity-expired-tip">
          <van-icon name="clock-o" size="32" color="#ee0a24" />
          <h3 class="expired-title">报名已截止</h3>
          <p class="expired-message">活动已过最后报名日期</p>
          <p class="expired-tip">请关注我们的其他活动</p>
        </div>

        <!-- 人数已满提示 -->
        <div v-if="!registrationVisible && !hasRegistered && isActivityFull" class="activity-full-tip">
          <van-icon name="info-o" size="32" color="#ff976a" />
          <h3 class="full-title">人数已满</h3>
          <p class="full-message">本次活动报名人数已达上限</p>
          <p class="full-tip">请关注其他活动或联系客服咨询</p>
        </div>

        <!-- 报名成功后显示友好提示 -->
        <div v-if="hasRegistered && !accommodationSubmitted" class="registration-success">
          <van-icon name="checked" size="48" color="#07c160" />
          <h3 class="success-title">报名成功</h3>
          <p class="success-message">您已成功报名本次活动</p>
          <p class="success-tip">请准时参加活动，如有疑问请联系客服</p>
        </div>

        <!-- 住宿申请成功后显示友好提示 -->
        <div v-if="accommodationSubmitted" class="accommodation-success">
          <van-icon name="checked" size="48" color="#07c160" />
          <h3 class="success-title">住宿申请已提交</h3>
          <p class="success-message">您已经提交住宿申请</p>
          <p class="success-tip">请等待审核后，在我的中查看</p>
        </div>

        <!-- 住宿申请重复提交警告 -->
        <div v-if="accommodationWarning" class="accommodation-warning">
          <van-icon name="warning-o" size="48" color="#ed6a0c" />
          <h3 class="warning-title">{{ accommodationWarning.title }}</h3>
          <p class="warning-message">{{ accommodationWarning.message }}</p>
        </div>

        <!-- 报名失败提示（黑名单、网络异常、系统异常等） -->
        <div v-if="registrationError && !registrationVisible" class="registration-error">
          <van-icon name="cross" size="48" color="#ee0a24" />
          <h3 class="error-title">报名失败</h3>
          <p class="error-message">{{ registrationError.name === '网络异常' || registrationError.name === '系统提示' ? registrationError.name : registrationError.name + '禁止报名活动' }}</p>
          <p class="error-reason">{{ registrationError.name === '网络异常' || registrationError.name === '系统提示' ? registrationError.reason : '原因：' + registrationError.reason }}</p>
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

            <!-- 住宿checkbox - 仅在活动允许住宿时显示 -->
            <div v-if="activity.needAccommodation && activity.accommodationFormId" class="accommodation-checkbox-wrapper">
              <van-checkbox v-model="needAccommodation" shape="square" class="accommodation-checkbox">
                我要住宿
              </van-checkbox>
            </div>

            <!-- 住宿表单 - 勾选"我要住宿"后展开 -->
            <div v-if="needAccommodation && accommodationForm" class="accommodation-section">
              <div v-for="field in accommodationForm.fields" :key="field.id" class="form-field">
                <!-- 判断是否是重复字段，如果是则隐藏 -->
                <template v-if="!isDuplicateField(field.fieldCode)">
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
                </template>
              </div>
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
        
        <!-- 住宿申请错误提示 - 红色区域 -->
        <div v-if="accommodationError" class="registration-error">
          <van-icon name="close-circle-o" size="48" color="#ee0a24" />
          <h3 class="error-title">{{ accommodationError.title }}</h3>
          <p class="error-message">{{ accommodationError.message }}</p>
        </div>
      </section>

      <!-- 底部占位，避免被固定按钮遮挡 -->
      <div class="bottom-spacer"></div>
    </main>

    <!-- 底部固定报名按钮 -->
    <footer v-if="activity.hasRegistrationForm && !registrationVisible && !hasRegistered && !isActivityFull && !isActivityExpired && !registrationError" class="bottom-bar">
      <button class="register-btn" type="button" @click="openRegistration">
        我要报名
      </button>
    </footer>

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
import { showSuccessToast, showToast } from 'vant'
import { checkAndRedirectToLogin, getCurrentUser } from '@/utils/mobile-auth'
import { autoFillFormFields } from '@/utils/user-profile-mapping'

defineOptions({ name: 'MobileActivityDetail' })

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const formLoading = ref(false)
const submitLoading = ref(false)
const activity = ref<MobileActivityVO>({} as MobileActivityVO)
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
const accommodationSubmitted = ref(false) // 住宿申请是否已提交
const accommodationWarning = ref<{ title: string; message: string } | null>(null) // 住宿申请警告信息
const accommodationError = ref<{ title: string; message: string } | null>(null) // 住宿申请错误信息
const needAccommodation = ref(false) // 是否需要住宿
const accommodationLoaded = ref(false) // 住宿表单是否已加载

// 住宿表单日期选择器
const accommodationDatePickerVisible = ref(false)
const accommodationCurrentDateField = ref<string>('')
const accommodationSelectedDate = ref<string[]>([])

// 状态文本映射
const statusTextMap: Record<string, string> = {
  REGISTRATION_OPEN: '报名开启',
  UPCOMING: '即将开始',
  REGISTRATION_CLOSED: '结束报名'
}

const getStatusText = (status?: string): string => {
  if (!status) return ''
  return statusTextMap[status] || status
}

// 格式化人数限制显示
const formatParticipantLimit = (limit?: number): string => {
  if (!limit || limit === 0) {
    return '无限制'
  }
  return String(limit)
}

const formatTimeRange = (startTime?: string | number, endTime?: string | number): string => {
  if (!startTime && !endTime) return '时间待定'

  const formatSingleDate = (dateStr?: string | number): string => {
    if (!dateStr) return ''
    // 数字时间戳直接解析
    if (typeof dateStr === 'number') {
      const date = new Date(dateStr)
      if (isNaN(date.getTime())) return String(dateStr)
      const year = date.getFullYear()
      const month = `${date.getMonth() + 1}`.padStart(2, '0')
      const day = `${date.getDate()}`.padStart(2, '0')
      return `${year}年${month}月${day}日`
    }
    const str = String(dateStr).replace('T', ' ').replace(/-/g, '/')
    const date = new Date(str)
    if (Number.isNaN(date.getTime())) {
      const parts = String(dateStr).split(/[-\s:]/)
      const y = Number(parts[0])
      const m = Number(parts[1])
      const d = Number(parts[2])
      if (!isNaN(y) && !isNaN(m) && !isNaN(d)) {
        return `${y}年${String(m).padStart(2, '0')}月${String(d).padStart(2, '0')}日`
      }
      return String(dateStr).split(' ')[0] || String(dateStr)
    }
    const year = date.getFullYear()
    const month = `${date.getMonth() + 1}`.padStart(2, '0')
    const day = `${date.getDate()}`.padStart(2, '0')
    return `${year}年${month}月${day}日`
  }

  const startStr = formatSingleDate(startTime)
  const endStr = formatSingleDate(endTime)

  if (startStr && endStr && startStr !== endStr) {
    return `${startStr} - ${endStr}`
  }
  return startStr || endStr || '时间待定'
}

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

// 判断活动是否已过期
const isActivityExpired = computed(() => {
  if (!activity.value.endTime) {
    return false // 没有结束时间，不过期
  }
  const endTimeVal = activity.value.endTime
  const endTime = typeof endTimeVal === 'number'
    ? new Date(endTimeVal).getTime()
    : new Date(String(endTimeVal).replace('T', ' ').replace(/-/g, '/')).getTime()
  const now = Date.now()
  return now > endTime
})

const loadActivity = async (id: number) => {
  if (!id) {
    showToast('活动ID无效')
    return
  }

  loading.value = true
  try {
    const detail = await MobileActivityApi.getPublicDetail(id)
    activity.value = detail
    
    // 重置报名相关状态
    hasRegistered.value = false
    continueMode.value = false
    needAccommodation.value = false
    accommodationLoaded.value = false
    nameErrorMap.name = ''
    Object.keys(dictOptionsCache).forEach(key => delete dictOptionsCache[key])
    registrationVisible.value = false
    registrationForm.value = null
    Object.keys(formData).forEach((key) => delete formData[key])
    Object.keys(accommodationFormData).forEach((key) => delete accommodationFormData[key])

    await nextTick()
    scrollRef.value?.scrollTo({ top: 0, behavior: 'auto' })
  } catch (error) {
    console.error('加载活动详情失败:', error)
    showToast('加载失败，请重试')
  } finally {
    loading.value = false
  }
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
  
  // 获取登录用户信息，使用统一映射配置自动填充
  const currentUser = getCurrentUser()
  autoFillFormFields(formDetail.fields, currentUser, formData)
}

/**
 * 判断住宿表单字段是否是报名表单的重复字段
 * 只有字段代码完全相同时才判断为重复
 */
const isDuplicateField = (fieldCode: string): boolean => {
  if (!registrationForm.value) return false
  
  const lowerFieldCode = fieldCode.toLowerCase()
  
  // 检查是否在报名表单中存在完全相同的字段代码
  for (const regField of registrationForm.value.fields) {
    const regFieldCode = regField.fieldCode.toLowerCase()
    
    // 只有完全匹配才判断为重复字段
    if (regFieldCode === lowerFieldCode) {
      return true
    }
  }
  
  return false
}

/**
 * 加载住宿表单并自动填充重复字段
 */
const loadAccommodationForm = async () => {
  if (accommodationLoaded.value || !activity.value.accommodationFormId) return
  
  formLoading.value = true
  try {
    const formDetail = await MobileFormSubmissionApi.getFormDetail(activity.value.accommodationFormId)
    accommodationForm.value = formDetail
    
    // 清空住宿表单数据
    Object.keys(accommodationFormData).forEach((key) => delete accommodationFormData[key])
    
    // 自动填充重复字段（只有字段代码完全相同时才填充）
    if (registrationForm.value && formDetail.fields) {
      for (const accField of formDetail.fields) {
        const accFieldKey = 'field_' + accField.fieldCode
        const accFieldCode = accField.fieldCode.toLowerCase()
        
        // 查找报名表单中的对应字段
        for (const regField of registrationForm.value.fields) {
          const regFieldKey = 'field_' + regField.fieldCode
          const regFieldCode = regField.fieldCode.toLowerCase()
          
          // 只有字段代码完全相同时才复制值
          if (regFieldCode === accFieldCode) {
            if (formData[regFieldKey]) {
              accommodationFormData[accFieldKey] = formData[regFieldKey]
            }
            break
          }
        }
      }
    }
    
    accommodationLoaded.value = true
  } catch (error) {
    console.error('加载住宿表单失败:', error)
    showToast('加载住宿表单失败')
  } finally {
    formLoading.value = false
  }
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
        isEmpty = true
      } else if (typeof value === 'string' && value.trim() === '') {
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

    // 移除Toast提示，因为已有成功提示卡片显示
    // showSuccessToast('报名成功')
    hasRegistered.value = true
    continueMode.value = false
    registrationVisible.value = false
    registrationForm.value = null
    Object.keys(formData).forEach((key) => delete formData[key])
    
    // 如果勾选了住宿，则提交住宿信息
    if (needAccommodation.value && activity.value.accommodationFormId) {
      await submitAccommodation()
    }
  } catch (error: any) {
    console.error('报名失败:', error)
    const errorCode = error?.code || error?.response?.data?.code
    const errorStr = error?.errorCode || error?.response?.data?.errorCode || ''
    const errorMsg = error?.message || error?.response?.data?.msg || ''
    
    // 检查字符串错误码 - 重复报名
    if (errorStr === 'FORM_SUBMISSION_DUPLICATE' || errorCode === 1200004003) {
      const match = errorMsg.match(/\[(.+?)\]/)
      const name = match ? match[1] : '您'
      hasRegistered.value = true
      registrationError.value = null
      return
    }
    
    // 检查是否是黑名单错误
    if (errorMsg.includes('已被拒绝')) {
      const nameMatch = errorMsg.match(/\[(.+?)\]/)
      const reasonMatch = errorMsg.match(/原因：(.+)$/)
      
      const name = nameMatch ? nameMatch[1] : '该用户'
      const reason = reasonMatch ? reasonMatch[1] : '未知原因'
      
      registrationError.value = { name, reason }
      registrationVisible.value = false
      hasRegistered.value = false
      return
    }
    
    // 网络异常或超时错误 - 使用红色错误卡片显示
    if (error?.message?.includes('timeout') || error?.message?.includes('Network Error') || !errorMsg) {
      registrationError.value = { 
        name: '网络异常', 
        reason: error?.message?.includes('timeout') ? '请求超时，请检查网络后重试' : '网络连接失败，请检查网络后重试' 
      }
      registrationVisible.value = false
      hasRegistered.value = false
      return
    }
    
    // 其他服务器异常 - 使用红色错误卡片显示
    registrationError.value = { 
      name: '系统提示', 
      reason: errorMsg || '服务器异常，请稍后重试' 
    }
    registrationVisible.value = false
    hasRegistered.value = false
    return
  } finally {
    submitLoading.value = false
  }
}

const goBack = () => {
  // 返回活动列表页面
  router.push('/mobile/activity/list')
}

/** 打开住宿申请表单 */
const openAccommodationForm = async () => {
  const isLoggedIn = await checkAndRedirectToLogin(route.fullPath)
  if (!isLoggedIn) return
  
  // 清空错误和警告提示
  accommodationError.value = null
  accommodationWarning.value = null
  accommodationSubmitted.value = false
  
  accommodationVisible.value = true
  formLoading.value = true
  
  try {
    accommodationForm.value = await MobileFormSubmissionApi.getFormDetail(activity.value.accommodationFormId!)
    
    Object.keys(accommodationFormData).forEach((key) => delete accommodationFormData[key])
    
    const currentUser = getCurrentUser()
    if (currentUser && accommodationForm.value?.fields) {
      for (const field of accommodationForm.value.fields) {
        const fieldKey = 'field_' + field.fieldCode
        if (field.fieldCode === 'mobile' && currentUser.mobile) {
          accommodationFormData[fieldKey] = currentUser.mobile
        }
        if (field.fieldCode === 'name' && currentUser.name) {
          accommodationFormData[fieldKey] = currentUser.name
        }
      }
    }
    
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

/** 继续申请住宿 */
const continueAccommodation = async () => {
  // 清空表单数据和警告信息
  accommodationSubmitted.value = false
  accommodationWarning.value = null
  accommodationVisible.value = false
  accommodationForm.value = null
  Object.keys(accommodationFormData).forEach((key) => delete accommodationFormData[key])
  
  // 重新打开表单
  await openAccommodationForm()
}

/** 提交住宿申请 */
const onAccommodationSubmit = async () => {
  if (!accommodationForm.value || !activity.value.id) return
  
  await submitAccommodation()
}

/**
 * 提交住宿信息（内部方法）
 */
const submitAccommodation = async () => {
  if (!accommodationForm.value || !activity.value.id) {
    // 如果住宿表单未加载，先加载
    await loadAccommodationForm()
  }
  
  if (!accommodationForm.value) {
    showToast('住宿表单加载失败')
    return
  }
  
  // 验证必填字段
  for (const field of accommodationForm.value.fields) {
    // 跳过重复字段（已隐藏）
    if (isDuplicateField(field.fieldCode)) continue
    
    if (field.required) {
      const value = accommodationFormData['field_' + field.fieldCode]
      if (!value || (typeof value === 'string' && value.trim() === '')) {
        showToast(`请填写${field.label}`)
        throw new Error(`请填写${field.label}`)
      }
    }
  }
  
  // 验证手机号格式
  const phoneRegex = /^1[3-9]\d{9}$/
  for (const field of accommodationForm.value.fields) {
    if (isDuplicateField(field.fieldCode)) continue
    
    const fieldCode = field.fieldCode.toLowerCase()
    if (fieldCode.includes('phone') || fieldCode.includes('mobile')) {
      const fieldKey = 'field_' + field.fieldCode
      const value = accommodationFormData[fieldKey]
      if (value && !phoneRegex.test(value)) {
        showToast('请输入正确的11位手机号')
        throw new Error('请输入正确的11位手机号')
      }
    }
  }
  
  try {
    const values = accommodationForm.value.fields
      .filter(field => !isDuplicateField(field.fieldCode)) // 过滤掉重复字段
      .map(field => ({
        fieldCode: field.fieldCode,
        value: String(accommodationFormData['field_' + field.fieldCode] || '')
      }))
    
    await MobileFormSubmissionApi.submit({
      formId: activity.value.accommodationFormId!,
      bizType: 'accommodation',
      bizId: activity.value.id,
      values
    })
    
    accommodationSubmitted.value = true
    accommodationVisible.value = false
    accommodationForm.value = null
    Object.keys(accommodationFormData).forEach((key) => delete accommodationFormData[key])
    accommodationLoaded.value = false // 重置加载状态
  } catch (error: any) {
    console.error('住宿申请失败:', error)
    throw error
  }
}

onMounted(async () => {
  loadActivity(Number(route.params.id))
})

watch(
  () => route.params.id,
  (id) => {
    loadActivity(Number(id))
  }
)

// 监听住宿checkbox，勾选时加载住宿表单
watch(needAccommodation, async (val) => {
  if (val && activity.value.accommodationFormId) {
    await loadAccommodationForm()
  }
})
</script>

<style scoped lang="scss">
.mobile-activity-detail {
  position: relative;
  height: 100vh;
  overflow: hidden;
  background: #f7f8fa;
  color: #333;
}

// 顶部导航
.detail-nav {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 20;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 44px;
  padding: 0 16px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid rgba(0, 0, 0, 0.06);
}

.nav-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  padding: 0;
  border: 0;
  border-radius: 50%;
  background: rgba(0, 0, 0, 0.05);
  color: #333;
  font-size: 20px;
  cursor: pointer;
  transition: all 0.2s;

  &:hover {
    background: rgba(0, 0, 0, 0.1);
  }

  &:active {
    background: rgba(0, 0, 0, 0.15);
    transform: scale(0.95);
  }
}

.nav-title {
  font-size: 17px;
  font-weight: 600;
  color: #333;
}

.nav-placeholder {
  width: 32px;
}

// 滚动容器
.scroll-container {
  height: 100%;
  padding-top: 44px;
  overflow-y: auto;
  overflow-x: hidden;
  -webkit-overflow-scrolling: touch;

  &::-webkit-scrollbar {
    display: none;
  }
  -ms-overflow-style: none;
  scrollbar-width: none;
}

// 封面英雄区域
.hero-section {
  position: relative;
  width: 100%;
  height: 260px;
  overflow: hidden;
}

.hero-cover {
  position: absolute;
  inset: 0;
}

.hero-image {
  display: block;
  width: 100%;
  height: 100%;

  :deep(img) {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
}

.hero-placeholder {
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #f5e6d3 0%, #e8d5c0 100%);
}

.hero-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(
    to bottom,
    rgba(0, 0, 0, 0.05) 0%,
    rgba(0, 0, 0, 0.1) 40%,
    rgba(0, 0, 0, 0.5) 100%
  );
}

.hero-status-badge {
  position: absolute;
  top: 16px;
  left: 16px;
  padding: 5px 14px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
  color: #fff;
  z-index: 2;

  &.REGISTRATION_OPEN {
    background: linear-gradient(135deg, #52c41a 0%, #389e0d 100%);
  }
  &.UPCOMING {
    background: linear-gradient(135deg, #faad14 0%, #d48806 100%);
  }
  &.REGISTRATION_CLOSED {
    background: rgba(0, 0, 0, 0.5);
  }
}

.hero-title {
  position: absolute;
  bottom: 20px;
  left: 16px;
  right: 16px;
  z-index: 2;
  margin: 0;
  color: #fff;
  font-size: 24px;
  font-weight: 700;
  line-height: 1.35;
  text-shadow: 0 2px 8px rgba(0, 0, 0, 0.3);
  word-break: break-word;
}

// 活动信息卡片
.info-card {
  margin: -20px 16px 0;
  position: relative;
  z-index: 3;
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.info-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 10px 0;

  &:not(:last-child) {
    border-bottom: 1px solid #f5f5f5;
  }
}

.info-icon {
  flex-shrink: 0;
  font-size: 20px;
  color: #8B4513;
  margin-top: 2px;
}

.info-content {
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
}

.info-label {
  font-size: 12px;
  color: #999;
}

.info-value {
  font-size: 15px;
  color: #333;
  font-weight: 500;
  word-break: break-word;
}

// 图文内容
.content-section {
  margin: 16px;
}

.rich-content {
  color: #333;
  font-size: 15px;
  line-height: 1.8;
  word-break: break-word;

  :deep(*) {
    max-width: 100%;
  }

  :deep(p) {
    margin: 12px 0;
  }

  :deep(img) {
    display: block;
    max-width: 100%;
    height: auto;
    margin: 16px auto;
    border-radius: 8px;
  }

  :deep(a) {
    color: #8B4513;
  }

  :deep(blockquote) {
    margin: 16px 0;
    padding: 10px 14px;
    border-left: 3px solid #8B4513;
    background: #faf6f0;
    color: #666;
  }

  :deep(table) {
    width: 100%;
    margin: 14px 0;
    border-collapse: collapse;
    border-radius: 8px;
    overflow: hidden;
  }

  :deep(td),
  :deep(th) {
    padding: 8px;
    border: 1px solid #eee;
  }
}

.empty-content {
  padding: 20px;
  border: 1px dashed #ddd;
  border-radius: 12px;
  color: #999;
  font-size: 15px;
  line-height: 1.7;
  text-align: center;
  background: #fafafa;
}

// 报名区域
.registration-section {
  margin: 16px;
  padding: 20px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

// 人数已满提示
.activity-full-tip {
  padding: 30px 20px;
  text-align: center;
  background: #fff7f0;
  border-radius: 12px;
  border: 1px solid #ffe4d0;

  .full-title {
    margin: 14px 0 10px;
    font-size: 20px;
    font-weight: bold;
    color: #ff976a;
  }
  .full-message {
    margin: 0 0 10px;
    font-size: 15px;
    color: #666;
    line-height: 1.5;
  }
  .full-tip {
    margin: 0;
    font-size: 13px;
    color: #999;
    line-height: 1.5;
  }
}

// 活动已过期提示
.activity-expired-tip {
  padding: 30px 20px;
  text-align: center;
  background: #fff0f0;
  border-radius: 12px;
  border: 1px solid #ffd0d0;

  .expired-title {
    margin: 14px 0 10px;
    font-size: 20px;
    font-weight: bold;
    color: #ee0a24;
  }
  .expired-message {
    margin: 0 0 10px;
    font-size: 15px;
    color: #666;
    line-height: 1.5;
  }
  .expired-tip {
    margin: 0;
    font-size: 13px;
    color: #999;
    line-height: 1.5;
  }
}

// 报名成功提示
.registration-success {
  padding: 30px 20px;
  text-align: center;
  background: #f0fff4;
  border-radius: 12px;
  border: 1px solid #d0f0dc;

  .success-title {
    margin: 14px 0 10px;
    font-size: 20px;
    font-weight: bold;
    color: #07c160;
  }
  .success-message {
    margin: 0 0 10px;
    font-size: 15px;
    color: #333;
    line-height: 1.5;
  }
  .success-tip {
    margin: 0 0 20px;
    font-size: 13px;
    color: #666;
    line-height: 1.5;
  }

  .continue-btn-wrapper {
    margin-top: 20px;
  }
  .continue-btn {
    height: 48px;
    border: 0;
    background: linear-gradient(135deg, #07c160 0%, #05a850 100%);
    color: #fff;
    font-weight: 500;
  }

  .accommodation-btn-wrapper {
    margin-top: 14px;
  }
  .accommodation-btn {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 6px;
    width: 100%;
    height: 48px;
    padding: 0 20px;
    border: 0;
    border-radius: 999px;
    background: linear-gradient(135deg, #d4a24e 0%, #b98023 100%);
    color: #fff;
    font-size: 16px;
    font-weight: 600;
    box-shadow: 0 4px 12px rgba(185, 128, 35, 0.25);

    &:active {
      transform: translateY(1px);
    }
  }
}

// 住宿申请成功提示
.accommodation-success {
  padding: 30px 20px;
  text-align: center;
  background: #f0fff4;
  border-radius: 12px;
  border: 1px solid #d0f0dc;

  .success-title {
    margin: 14px 0 10px;
    font-size: 20px;
    font-weight: bold;
    color: #07c160;
  }
  .success-message {
    margin: 0 0 10px;
    font-size: 15px;
    color: #333;
    line-height: 1.5;
  }
  .success-tip {
    margin: 0;
    font-size: 13px;
    color: #666;
    line-height: 1.5;
  }
}

// 住宿申请重复提交警告
.accommodation-warning {
  padding: 30px 20px;
  text-align: center;
  background: #fffbe6;
  border-radius: 12px;
  border: 1px solid #ffe58f;

  .warning-title {
    margin: 14px 0 10px;
    font-size: 20px;
    font-weight: bold;
    color: #ed6a0c;
  }
  .warning-message {
    margin: 0;
    font-size: 15px;
    color: #666;
    line-height: 1.5;
  }
}

// 报名失败提示
.registration-error {
  padding: 30px 20px;
  text-align: center;
  background: #fff0f0;
  border-radius: 12px;
  border: 1px solid #ffd0d0;

  .error-title {
    margin: 14px 0 10px;
    font-size: 20px;
    font-weight: bold;
    color: #ee0a24;
  }
  .error-message {
    margin: 0 0 6px;
    font-size: 15px;
    color: #333;
    line-height: 1.5;
    font-weight: 500;
  }
  .error-reason {
    margin: 0 0 20px;
    font-size: 13px;
    color: #ee0a24;
    line-height: 1.5;
  }

  .continue-btn-wrapper {
    margin-top: 20px;
  }
  .error-continue-btn {
    height: 48px;
    border: 0;
    background: linear-gradient(135deg, #ee0a24 0%, #d00000 100%);
    color: white;
    font-size: 16px;
    font-weight: 600;
  }
}

// 表单卡片
.form-card {
  overflow: hidden;
  background: transparent;
}

// 住宿checkbox样式
.accommodation-checkbox-wrapper {
  margin: 20px 0;
  padding: 16px;
  background: #f8f9fa;
  border-radius: 8px;
  border: 1px solid #e9ecef;

  .accommodation-checkbox {
    :deep(.van-checkbox__label) {
      font-size: 15px;
      font-weight: 500;
      color: #333;
    }

    :deep(.van-checkbox__icon) {
      font-size: 20px;
    }
  }
}

// 住宿表单区域样式
.accommodation-section {
  margin-top: 20px;
  padding: 0 0 10px;
}

.form-header {
  padding: 16px 16px 12px;
}

.form-title {
  margin: 0 0 4px;
  color: #333;
  font-size: 18px;
  font-weight: 600;
}

.form-tip {
  margin: 0;
  color: #999;
  font-size: 13px;
}

.registration-form {
  padding: 0;
}

.form-field {
  margin-bottom: 10px;
}

.option-group {
  display: grid;
  gap: 8px;
  width: 100%;
}

.submit-btn-wrapper {
  margin: 20px 16px;
}

.submit-btn {
  height: 48px;
  border: 0;
  background: linear-gradient(135deg, #d4a24e 0%, #b98023 100%);
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  box-shadow: 0 4px 12px rgba(185, 128, 35, 0.25);

  &:active {
    transform: translateY(1px);
  }
}

.form-loading {
  padding: 20px 0;
  color: #999;
  font-size: 14px;
  text-align: center;
}

// 底部占位
.bottom-spacer {
  height: 80px;
}

// 底部固定报名按钮
.bottom-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  z-index: 15;
  padding: 10px 16px;
  padding-bottom: calc(10px + env(safe-area-inset-bottom));
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-top: 1px solid rgba(0, 0, 0, 0.06);
}

.register-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 48px;
  padding: 0;
  border: 0;
  border-radius: 24px;
  background: linear-gradient(135deg, #d4a24e 0%, #b98023 100%);
  color: #fff;
  font-size: 17px;
  font-weight: 700;
  letter-spacing: 2px;
  box-shadow: 0 4px 16px rgba(185, 128, 35, 0.3);

  &:active {
    transform: translateY(1px);
    box-shadow: 0 2px 8px rgba(185, 128, 35, 0.25);
  }
}

// Vant 组件样式覆盖
:deep(.van-cell) {
  padding: 12px 16px;
  background: #fafafa;
  border-radius: 8px;
  margin: 0 16px 8px;

  &::after {
    display: none;
  }
}

:deep(.van-field__label) {
  width: 5.6em;
  color: #666;
  font-size: 14px;
}

:deep(.van-field__control) {
  color: #333;
  font-size: 14px;

  &::placeholder {
    color: #bbb;
  }
}

:deep(.van-field__right-icon) {
  color: #8B4513;
}

:deep(.van-field__error-message) {
  color: #ee0a24;
}

:deep(.van-cell--required::before) {
  color: #ee0a24;
}

:deep(.van-radio__label),
:deep(.van-checkbox__label) {
  color: #333;
  line-height: 1.5;
}

:deep(.van-radio__icon--checked .van-icon),
:deep(.van-checkbox__icon--checked .van-icon) {
  border-color: #8B4513;
  background: #8B4513;
}
</style>
