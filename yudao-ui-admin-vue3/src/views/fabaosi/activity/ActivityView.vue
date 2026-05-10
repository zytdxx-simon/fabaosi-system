<template>
  <el-dialog
    v-model="dialogVisible"
    title="活动详情"
    width="420px"
    :close-on-click-modal="false"
    @close="handleClose"
  >
    <div v-loading="loading" class="mobile-preview">
      <!-- 活动标题 -->
      <div class="activity-header">
        <h2 class="activity-title">{{ activityData.title }}</h2>
        <p v-if="activityData.author" class="activity-author">作者：{{ activityData.author }}</p>
      </div>

      <!-- 封面图片 -->
      <div v-if="activityData.coverImage" class="cover-image-wrapper">
        <el-image
          :src="activityData.coverImage"
          fit="cover"
          class="cover-image"
          :preview-src-list="[activityData.coverImage]"
        />
      </div>

      <!-- 图文内容 -->
      <div v-if="activityData.graphicContent" class="activity-section">
        <h3 class="section-title">图文内容</h3>
        <div class="section-content rich-content" v-html="activityData.graphicContent"></div>
      </div>

      <!-- 参与人数 -->
      <div class="activity-info">
        <span class="info-label">参与人数：</span>
        <span class="info-value">{{ activityData.participantCount === 0 ? '无限制' : activityData.participantCount + '人' }}</span>
      </div>

      <!-- 允许住宿 -->
      <div v-if="activityData.needAccommodation" class="activity-info">
        <span class="info-label">住宿安排：</span>
        <el-tag type="success" size="small">提供住宿</el-tag>
      </div>

      <!-- 报名表单 -->
      <div v-if="activityData.hasRegistrationForm && registrationForm" class="registration-section">
        <h3 class="section-title">报名表单</h3>
        <el-form
          ref="formRef"
          :model="formData"
          :rules="formRules"
          label-position="top"
          class="registration-form"
        >
          <el-row :gutter="12">
            <el-col
              v-for="field in registrationForm.fields"
              :key="field.id"
              :span="field.colSpan || 24"
            >
              <el-form-item
                :label="field.label"
                :prop="'field_' + field.fieldCode"
              >
                <!-- 单行文本 -->
                <el-input
                  v-if="field.widgetType === 'INPUT'"
                  v-model="formData['field_' + field.fieldCode]"
                  :placeholder="field.placeholder || '请输入' + field.label"
                  :maxlength="field.maxLength"
                />

                <!-- 多行文本 -->
                <el-input
                  v-else-if="field.widgetType === 'TEXTAREA'"
                  v-model="formData['field_' + field.fieldCode]"
                  type="textarea"
                  :rows="3"
                  :placeholder="field.placeholder || '请输入' + field.label"
                  :maxlength="field.maxLength"
                />

                <!-- 数字 -->
                <el-input-number
                  v-else-if="field.widgetType === 'NUMBER'"
                  v-model="formData['field_' + field.fieldCode]"
                  :placeholder="field.placeholder"
                  :min="field.minValue"
                  :max="field.maxValue"
                  :controls="true"
                  style="width: 100%"
                />

                <!-- 单选框 -->
                <el-radio-group
                  v-else-if="field.widgetType === 'RADIO'"
                  v-model="formData['field_' + field.fieldCode]"
                >
                  <el-radio
                    v-for="item in parseOptions(field)"
                    :key="item.value"
                    :label="item.value"
                  >
                    {{ item.label }}
                  </el-radio>
                </el-radio-group>

                <!-- 下拉框 -->
                <el-select
                  v-else-if="field.widgetType === 'SELECT'"
                  v-model="formData['field_' + field.fieldCode]"
                  :placeholder="field.placeholder || '请选择' + field.label"
                  style="width: 100%"
                >
                  <el-option
                    v-for="item in parseOptions(field)"
                    :key="item.value"
                    :label="item.label"
                    :value="item.value"
                  />
                </el-select>

                <!-- 复选框 -->
                <el-checkbox-group
                  v-else-if="field.widgetType === 'CHECKBOX'"
                  v-model="formData['field_' + field.fieldCode]"
                >
                  <el-checkbox
                    v-for="item in parseOptions(field)"
                    :key="item.value"
                    :label="item.value"
                  >
                    {{ item.label }}
                  </el-checkbox>
                </el-checkbox-group>

                <!-- 日期 -->
                <el-date-picker
                  v-else-if="field.widgetType === 'DATE'"
                  v-model="formData['field_' + field.fieldCode]"
                  type="date"
                  :placeholder="field.placeholder || '请选择日期'"
                  value-format="YYYY-MM-DD"
                  style="width: 100%"
                />

                <!-- 日期时间 -->
                <el-date-picker
                  v-else-if="field.widgetType === 'DATETIME'"
                  v-model="formData['field_' + field.fieldCode]"
                  type="datetime"
                  :placeholder="field.placeholder || '请选择日期时间'"
                  value-format="YYYY-MM-DD HH:mm:ss"
                  style="width: 100%"
                />

                <!-- 开关 -->
                <el-switch
                  v-else-if="field.widgetType === 'SWITCH'"
                  v-model="formData['field_' + field.fieldCode]"
                />

                <!-- 默认文本输入 -->
                <el-input
                  v-else
                  v-model="formData['field_' + field.fieldCode]"
                  :placeholder="field.placeholder || '请输入' + field.label"
                />
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>

        <!-- 提交按钮 -->
        <div class="submit-btn-wrapper">
          <el-button
            type="primary"
            size="large"
            :loading="submitLoading"
            @click="handleSubmit"
            style="width: 100%"
          >
            立即报名
          </el-button>
        </div>
      </div>
    </div>
  </el-dialog>
</template>

<script lang="ts" setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { ActivityApi, ActivityVO } from '@/api/fabaosi/activity'
import { FormApi, FormDetailVO } from '@/api/fabaosi/form'
import { FormSubmissionApi } from '@/api/fabaosi/formsubmission'
import { getDictOptions } from '@/utils/dict'

defineOptions({ name: 'ActivityView' })

const dialogVisible = ref(false)
const loading = ref(false)
const submitLoading = ref(false)
const activityId = ref<number>()
const activityData = ref<ActivityVO>({} as ActivityVO)
const registrationForm = ref<FormDetailVO | null>(null)
const formRef = ref()
const formData = reactive<Record<string, any>>({})
const formRules = reactive<Record<string, any>>({})

/** 打开对话框 */
const open = async (id: number) => {
  activityId.value = id
  dialogVisible.value = true
  await loadActivityDetail()
}

/** 加载活动详情 */
const loadActivityDetail = async () => {
  if (!activityId.value) return
  
  loading.value = true
  try {
    const data = await ActivityApi.getActivity(activityId.value)
    activityData.value = data
    
    // 如果有报名表单，加载表单详情
    if (data.hasRegistrationForm && data.registrationFormId) {
      await loadRegistrationForm(data.registrationFormId)
    }
  } catch (error) {
    console.error('加载活动详情失败:', error)
    ElMessage.error('加载活动详情失败')
  } finally {
    loading.value = false
  }
}

/** 加载报名表单 */
const loadRegistrationForm = async (formId: number) => {
  try {
    const data = await FormApi.detail(formId)
    registrationForm.value = data
    
    // 初始化表单数据和验证规则
    Object.keys(formData).forEach(key => delete formData[key])
    Object.keys(formRules).forEach(key => delete formRules[key])
    
    data.fields.forEach(field => {
      const fieldKey = 'field_' + field.fieldCode
      
      // 初始化表单数据
      if (field.widgetType === 'CHECKBOX') {
        formData[fieldKey] = []
      } else if (field.defaultValue) {
        formData[fieldKey] = field.defaultValue
      } else {
        formData[fieldKey] = undefined
      }
      
      // 设置验证规则
      if (field.required) {
        formRules[fieldKey] = [
          { required: true, message: '请填写' + field.label, trigger: 'blur' }
        ]
      }
    })
  } catch (error) {
    console.error('加载报名表单失败:', error)
    ElMessage.error('加载报名表单失败')
  }
}

/** 解析选项 */
const parseOptions = (field: any) => {
  try {
    // 如果是手动选项
    if (field.optionSource === 'MANUAL' && field.optionItems) {
      return JSON.parse(field.optionItems)
    }
    // 如果是字典选项
    else if (field.optionSource === 'DICT' && field.optionDictType) {
      return getDictOptions(field.optionDictType)
    }
    return []
  } catch {
    return []
  }
}

/** 提交报名 */
const handleSubmit = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    
    submitLoading.value = true
    
    // 构建提交数据
    const values = registrationForm.value!.fields.map(field => {
      const fieldKey = 'field_' + field.fieldCode
      let value = formData[fieldKey]
      
      // 复选框转为JSON字符串
      if (field.widgetType === 'CHECKBOX' && Array.isArray(value)) {
        value = JSON.stringify(value)
      }
      
      // 数字类型转换
      if (field.widgetType === 'NUMBER' && value !== undefined && value !== null) {
        value = String(value)
      }
      
      return {
        fieldCode: field.fieldCode,
        value: value !== undefined && value !== null ? String(value) : ''
      }
    })
    
    // 提交表单
    await FormSubmissionApi.submit({
      formId: registrationForm.value!.id!,
      bizType: 'activity',
      bizId: activityId.value,
      values
    })
    
    ElMessage.success('报名成功')
    handleClose()
  } catch (error) {
    if (error !== false) {
      console.error('报名失败:', error)
      ElMessage.error('报名失败，请重试')
    }
  } finally {
    submitLoading.value = false
  }
}

/** 关闭对话框 */
const handleClose = () => {
  dialogVisible.value = false
  registrationForm.value = null
  Object.keys(formData).forEach(key => delete formData[key])
  Object.keys(formRules).forEach(key => delete formRules[key])
}

defineExpose({ open })
</script>

<style scoped lang="scss">
.mobile-preview {
  max-height: 70vh;
  overflow-y: auto;
  padding: 16px;
  background: #f5f5f5;
  border-radius: 8px;
  
  .activity-header {
    background: #fff;
    padding: 16px;
    border-radius: 8px;
    margin-bottom: 12px;
    
    .activity-title {
      margin: 0 0 8px 0;
      font-size: 20px;
      font-weight: bold;
      color: #333;
      line-height: 1.4;
    }
    
    .activity-author {
      margin: 0;
      font-size: 14px;
      color: #999;
    }
  }
  
  .cover-image-wrapper {
    background: #fff;
    padding: 12px;
    border-radius: 8px;
    margin-bottom: 12px;
    
    .cover-image {
      width: 100%;
      height: 200px;
      border-radius: 4px;
    }
  }
  
  .activity-section {
    background: #fff;
    padding: 16px;
    border-radius: 8px;
    margin-bottom: 12px;
    
    .section-title {
      margin: 0 0 12px 0;
      font-size: 16px;
      font-weight: bold;
      color: #333;
      border-left: 3px solid #409eff;
      padding-left: 8px;
    }
    
    .section-content {
      font-size: 14px;
      color: #666;
      line-height: 1.6;
      word-wrap: break-word;
      
      &.rich-content {
        :deep(img) {
          max-width: 100%;
          height: auto;
        }
      }
    }
  }
  
  .activity-info {
    background: #fff;
    padding: 12px 16px;
    border-radius: 8px;
    margin-bottom: 12px;
    display: flex;
    align-items: center;
    gap: 8px;
    
    .info-label {
      font-size: 14px;
      color: #666;
    }
    
    .info-value {
      font-size: 14px;
      color: #333;
      font-weight: 500;
    }
  }
  
  .registration-section {
    background: #fff;
    padding: 16px;
    border-radius: 8px;
    margin-bottom: 12px;
    
    .section-title {
      margin: 0 0 16px 0;
      font-size: 16px;
      font-weight: bold;
      color: #333;
      border-left: 3px solid #67c23a;
      padding-left: 8px;
    }
    
    .registration-form {
      :deep(.el-form-item__label) {
        font-weight: 500;
      }
    }
    
    .submit-btn-wrapper {
      margin-top: 20px;
      padding-top: 16px;
      border-top: 1px solid #eee;
    }
  }
}
</style>
