<template>
  <div class="mobile-activity-registration" v-loading="loading">
    <!-- 活动信息卡片 -->
    <van-cell-group inset class="activity-info-card">
      <div class="activity-header">
        <h2 class="activity-title">{{ activity.title }}</h2>
        <p v-if="activity.author" class="activity-author">{{ activity.author }}</p>
      </div>
    </van-cell-group>

    <!-- 报名表单 -->
    <van-cell-group inset v-if="registrationForm" class="form-card">
      <div class="form-header">
        <h3 class="form-title">报名信息</h3>
        <p class="form-tip">请认真填写以下信息</p>
      </div>

      <van-form @submit="onSubmit" class="registration-form">
        <div v-for="field in registrationForm.fields" :key="field.id" class="form-field">
          <!-- 单行文本 -->
          <van-field
            v-if="field.widgetType === 'INPUT'"
            v-model="formData['field_' + field.fieldCode]"
            :label="field.label"
            :placeholder="field.placeholder || '请输入' + field.label"
            :required="field.required"
            :maxlength="field.maxLength"
          />

          <!-- 多行文本 -->
          <van-field
            v-else-if="field.widgetType === 'TEXTAREA'"
            v-model="formData['field_' + field.fieldCode]"
            :label="field.label"
            type="textarea"
            :rows="3"
            :placeholder="field.placeholder || '请输入' + field.label"
            :required="field.required"
            :maxlength="field.maxLength"
          />

          <!-- 数字 -->
          <van-field
            v-else-if="field.widgetType === 'NUMBER'"
            v-model="formData['field_' + field.fieldCode]"
            :label="field.label"
            type="number"
            :placeholder="field.placeholder || '请输入' + field.label"
            :required="field.required"
          />

          <!-- 单选框 -->
          <van-field
            v-else-if="field.widgetType === 'RADIO'"
            :label="field.label"
            :required="field.required"
          >
            <template #input>
              <van-radio-group v-model="formData['field_' + field.fieldCode]">
                <van-radio
                  v-for="item in parseOptions(field)"
                  :key="item.value"
                  :name="item.value"
                >
                  {{ item.label }}
                </van-radio>
              </van-radio-group>
            </template>
          </van-field>

          <!-- 下拉框 -->
          <van-field
            v-else-if="field.widgetType === 'SELECT'"
            v-model="formData['field_' + field.fieldCode]"
            :label="field.label"
            :placeholder="field.placeholder || '请选择' + field.label"
            :required="field.required"
            is-link
            readonly
            @click="showPicker = true; currentField = field.fieldCode"
          />

          <!-- 复选框 -->
          <van-field
            v-else-if="field.widgetType === 'CHECKBOX'"
            :label="field.label"
            :required="field.required"
          >
            <template #input>
              <van-checkbox-group v-model="formData['field_' + field.fieldCode]">
                <van-checkbox
                  v-for="item in parseOptions(field)"
                  :key="item.value"
                  :name="item.value"
                >
                  {{ item.label }}
                </van-checkbox>
              </van-checkbox-group>
            </template>
          </van-field>

          <!-- 日期 -->
          <van-field
            v-else-if="field.widgetType === 'DATE'"
            v-model="formData['field_' + field.fieldCode]"
            :label="field.label"
            :placeholder="field.placeholder || '请选择日期'"
            :required="field.required"
            is-link
            readonly
            @click="showDatePicker = true; datePickerType = 'date'; currentField = field.fieldCode"
          />

          <!-- 日期时间 -->
          <van-field
            v-else-if="field.widgetType === 'DATETIME'"
            v-model="formData['field_' + field.fieldCode]"
            :label="field.label"
            :placeholder="field.placeholder || '请选择日期时间'"
            :required="field.required"
            is-link
            readonly
            @click="showDatePicker = true; datePickerType = 'datetime'; currentField = field.fieldCode"
          />

          <!-- 默认文本输入 -->
          <van-field
            v-else
            v-model="formData['field_' + field.fieldCode]"
            :label="field.label"
            :placeholder="field.placeholder || '请输入' + field.label"
            :required="field.required"
          />
        </div>

        <!-- 提交按钮 -->
        <div class="submit-btn-wrapper">
          <van-button
            round
            block
            type="primary"
            native-type="submit"
            :loading="submitLoading"
            loading-text="提交中..."
          >
            确认报名
          </van-button>
        </div>
      </van-form>
    </van-cell-group>

    <!-- 日期选择器 -->
    <van-popup v-model:show="showDatePicker" position="bottom">
      <van-date-picker
        v-if="datePickerType === 'date'"
        v-model="currentDateValue"
        @confirm="onDateConfirm"
        @cancel="showDatePicker = false"
      />
      <van-datetime-picker
        v-else
        v-model="currentDateValue"
        type="datetime"
        @confirm="onDateConfirm"
        @cancel="showDatePicker = false"
      />
    </van-popup>

    <!-- 下拉选择器 -->
    <van-popup v-model:show="showPicker" position="bottom">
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
import { FormApi, FormDetailVO } from '@/api/fabaosi/form'
import { FormSubmissionApi } from '@/api/fabaosi/formsubmission'
import { showToast, showSuccessToast } from 'vant'

defineOptions({ name: 'MobileActivityRegistration' })

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const submitLoading = ref(false)
const activity = ref<MobileActivityVO>({} as MobileActivityVO)
const registrationForm = ref<FormDetailVO | null>(null)
const formData = reactive<Record<string, any>>({})

// 选择器相关
const showPicker = ref(false)
const showDatePicker = ref(false)
const currentField = ref('')
const datePickerType = ref('date')
const currentDateValue = ref(new Date())
const pickerOptions = ref<{ text: string; value: string }[]>([])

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
      
      // 初始化表单数据
      formDetail.fields.forEach(field => {
        const fieldKey = 'field_' + field.fieldCode
        if (field.widgetType === 'CHECKBOX') {
          formData[fieldKey] = []
        } else if (field.defaultValue) {
          formData[fieldKey] = field.defaultValue
        } else {
          formData[fieldKey] = ''
        }
      })
    } else {
      showToast('该活动无需报名')
      router.back()
    }
  } catch (error) {
    console.error('加载失败:', error)
    showToast('加载失败，请重试')
  } finally {
    loading.value = false
  }
})

const parseOptions = (field: any) => {
  try {
    if (field.optionItems) {
      return JSON.parse(field.optionItems)
    }
    return []
  } catch {
    return []
  }
}

const onPickerConfirm = ({ selectedOptions }: any) => {
  if (selectedOptions && selectedOptions[0]) {
    formData['field_' + currentField.value] = selectedOptions[0].value
  }
  showPicker.value = false
}

const onDateConfirm = ({ selectedValues }: any) => {
  if (selectedValues) {
    const date = new Date(selectedValues[0], selectedValues[1] - 1, selectedValues[2] || 1)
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
</script>

<style scoped lang="scss">
.mobile-activity-registration {
  min-height: 100vh;
  background: #f5f5f5;
  padding-bottom: 20px;

  .activity-info-card {
    margin: 12px;

    .activity-header {
      padding: 16px;
      background: white;

      .activity-title {
        margin: 0 0 8px 0;
        font-size: 20px;
        font-weight: bold;
        color: #333;
      }

      .activity-author {
        margin: 0;
        font-size: 14px;
        color: #666;
      }
    }
  }

  .form-card {
    margin: 12px;

    .form-header {
      padding: 16px;
      background: white;
      border-bottom: 1px solid #f0f0f0;

      .form-title {
        margin: 0 0 4px 0;
        font-size: 18px;
        font-weight: bold;
        color: #333;
      }

      .form-tip {
        margin: 0;
        font-size: 13px;
        color: #999;
      }
    }

    .registration-form {
      padding: 16px;
      background: white;

      .form-field {
        margin-bottom: 16px;
      }

      .submit-btn-wrapper {
        margin-top: 24px;
        padding-top: 16px;
      }
    }
  }
}
</style>
