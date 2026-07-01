<template>
  <Dialog v-model="dialogVisible" :title="dialogTitle" width="900px">
    <el-form
      ref="formRef"
      v-loading="formLoading"
      :model="formData"
      :rules="formRules"
      label-width="120px"
    >
      <!-- 1. 标题 -->
      <el-form-item label="标题" prop="title">
        <el-input v-model="formData.title" placeholder="请输入活动标题" />
      </el-form-item>
      
      <!-- 2. 作者、活动类型 -->
      <el-row :gutter="16">
        <el-col :span="12">
          <el-form-item label="作者" prop="author">
            <el-input v-model="formData.author" placeholder="请输入作者" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="活动类型" prop="activityType">
            <el-select
              v-model="formData.activityType"
              placeholder="请选择活动类型"
              clearable
              class="!w-100%"
            >
              <el-option
                v-for="dict in activityTypeDicts"
                :key="dict.value"
                :label="dict.label"
                :value="dict.value"
              />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      
      <!-- 3. 活动时间 -->
      <el-row :gutter="16">
        <el-col :span="12">
          <el-form-item label="开始时间" prop="startTime">
            <el-date-picker
              v-model="formData.startTime"
              type="datetime"
              placeholder="选择活动开始时间"
              value-format="YYYY-MM-DD HH:mm:ss"
              class="!w-100%"
              :teleported="false"
              :popper-options="{ placement: 'bottom-start' }"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="结束时间" prop="endTime">
            <el-date-picker
              v-model="formData.endTime"
              type="datetime"
              placeholder="选择活动结束时间"
              value-format="YYYY-MM-DD HH:mm:ss"
              class="!w-100%"
              :teleported="false"
              :popper-options="{ placement: 'bottom-start' }"
            />
          </el-form-item>
        </el-col>
      </el-row>
      
      <!-- 4. 活动地点、参与人数 -->
      <el-row :gutter="16">
        <el-col :span="12">
          <el-form-item label="活动地点" prop="location">
            <el-input v-model="formData.location" placeholder="请输入活动地点" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="参与人数" prop="participantCount">
            <el-input-number
              v-model="formData.participantCount"
              :min="0"
              :precision="0"
              class="!w-100%"
              placeholder="0表示无限制"
            />
            <div class="el-form-item__tip">提示：0 表示无人数限制</div>
          </el-form-item>
        </el-col>
      </el-row>
      
      <!-- 5. 封面图片 -->
      <el-form-item label="封面图片" prop="coverImage">
        <UploadImg v-model="formData.coverImage" :limit="1" class="cover-upload" />
      </el-form-item>
      
      <!-- 6. 图文内容 -->
      <el-form-item label="图文内容" prop="graphicContent">
        <Editor
          v-model="formData.graphicContent"
          editor-id="activity-graphic-content"
          height="320px"
          directory="fabaosi-activity"
        />
      </el-form-item>
      
      <!-- 7. 报名表单开关和选择 -->
      <el-row :gutter="16">
        <el-col :span="6">
          <el-form-item label="报名表单" prop="hasRegistrationForm">
            <el-switch
              v-model="formData.hasRegistrationForm"
              active-text="是"
              inactive-text="否"
              @change="handleFormSwitchChange"
            />
          </el-form-item>
        </el-col>
        <el-col :span="18">
          <el-form-item label="选择表单" prop="registrationFormId" v-if="formData.hasRegistrationForm">
            <el-select
              v-model="formData.registrationFormId"
              placeholder="请选择报名表单"
              clearable
              filterable
              class="!w-100%"
            >
              <el-option
                v-for="form in formList"
                :key="form.id"
                :label="form.name"
                :value="form.id || 0"
              />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      
      <!-- 8. 允许住宿和住宿表单 -->
      <el-row :gutter="16">
        <el-col :span="6">
          <el-form-item label="允许住宿" prop="needAccommodation">
            <el-switch
              v-model="formData.needAccommodation"
              active-text="是"
              inactive-text="否"
              @change="handleAccommodationChange"
            />
          </el-form-item>
        </el-col>
        <el-col :span="18">
          <el-form-item label="住宿表单" prop="accommodationFormId" v-if="formData.needAccommodation">
            <el-select
              v-model="formData.accommodationFormId"
              placeholder="请选择住宿表单"
              clearable
              filterable
              class="!w-100%"
            >
              <el-option
                v-for="form in formList"
                :key="form.id"
                :label="form.name"
                :value="form.id || 0"
              />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      
      <!-- 8. 要求（隐藏） -->
      <el-form-item label="要求" prop="requirements" v-show="false">
        <el-input
          v-model="formData.requirements"
          placeholder="请输入活动要求"
          type="textarea"
          :rows="3"
        />
      </el-form-item>
      
      <!-- 隐藏的字段：描述和活动介绍 -->
      <el-form-item label="描述" prop="description" v-show="false">
        <el-input
          v-model="formData.description"
          placeholder="请输入活动描述"
          type="textarea"
          :rows="3"
        />
      </el-form-item>
      <el-form-item label="活动介绍" prop="introduction" v-show="false">
        <el-input
          v-model="formData.introduction"
          placeholder="请输入活动介绍"
          type="textarea"
          :rows="4"
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button :loading="formLoading" type="primary" @click="submitForm">确 定</el-button>
      <el-button @click="dialogVisible = false">取 消</el-button>
    </template>
  </Dialog>
</template>

<script lang="ts" setup>
import { Editor } from '@/components/Editor'
import { UploadImg } from '@/components/UploadFile'
import { ActivityApi, ActivityVO } from '@/api/fabaosi/activity'
import { FormApi, FormVO } from '@/api/fabaosi/form'
import { getStrDictOptions, DICT_TYPE } from '@/utils/dict'

defineOptions({ name: 'FabaosiActivityForm' })

const { t } = useI18n()
const message = useMessage()

// 活动类型字典
const activityTypeDicts = getStrDictOptions(DICT_TYPE.FABAOSI_ACTIVITY_TYPE)

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formLoading = ref(false)
const formType = ref('')
const formData = ref<ActivityVO>({
  id: undefined,
  title: '',
  author: '',
  coverImage: '',
  description: '',
  graphicContent: '',
  introduction: '',
  participantCount: 0,
  requirements: '',
  needAccommodation: false,
  accommodationFormId: undefined,
  hasRegistrationForm: false,
  registrationFormId: undefined,
  activityType: undefined,
  startTime: undefined,
  endTime: undefined,
  location: '',
  status: undefined
})
const formRules = reactive({
  title: [{ required: true, message: '标题不能为空', trigger: 'blur' }]
  // introduction 和 participantCount 去掉必填
})
const formRef = ref()

// 表单列表
const formList = ref<FormVO[]>([])
const formListLoading = ref(false)

/** 加载表单列表 */
const loadFormList = async () => {
  formListLoading.value = true
  try {
    const data = await FormApi.getPage({ pageNo: 1, pageSize: 200, status: 0 })
    formList.value = data.list || []
  } finally {
    formListLoading.value = false
  }
}

/** 处理住宿开关变化 */
const handleAccommodationChange = (val: boolean) => {
  if (val) {
    // 如果开启住宿，尝试自动选择名为"住宿表单"的表单
    const accommodationForm = formList.value.find(f => f.name === '住宿表单')
    if (accommodationForm && !formData.value.accommodationFormId) {
      formData.value.accommodationFormId = accommodationForm.id
    }
  } else {
    // 如果关闭开关，清空选择的表单
    formData.value.accommodationFormId = undefined
  }
}

/** 处理报名表单开关变化 */
const handleFormSwitchChange = (val: boolean) => {
  if (!val) {
    // 如果关闭开关，清空选择的表单
    formData.value.registrationFormId = undefined
  }
}

/** 打开弹窗 */
const open = async (type: string, id?: number) => {
  dialogVisible.value = true
  dialogTitle.value = t('action.' + type)
  formType.value = type
  resetForm()
  await loadFormList()
  if (id) {
    formLoading.value = true
    try {
      const data = await ActivityApi.getActivity(id)
      // 处理时间字段：如果是空字符串或无效时间，设置为 undefined
      if (!data.startTime || data.startTime === '' || data.startTime === '1970-01-01 00:00:00' || data.startTime === '1970-01-01 08:00:00') {
        data.startTime = undefined
      }
      if (!data.endTime || data.endTime === '' || data.endTime === '1970-01-01 00:00:00' || data.endTime === '1970-01-01 08:00:00') {
        data.endTime = undefined
      }
      formData.value = data
    } finally {
      formLoading.value = false
    }
  }
}
defineExpose({ open })

/** 提交表单 */
const emit = defineEmits(['success'])
const submitForm = async () => {
  if (!formRef) return
  const valid = await formRef.value.validate()
  if (!valid) return
  formLoading.value = true
  try {
    const data = formData.value as ActivityVO
    // 清除多余字段，只保留后端需要的字段
    const submitData: Record<string, any> = {
      id: data.id,
      title: data.title,
      author: data.author,
      coverImage: data.coverImage,
      description: data.description,
      graphicContent: data.graphicContent,
      introduction: data.introduction,
      participantCount: data.participantCount,
      requirements: data.requirements,
      needAccommodation: data.needAccommodation,
      accommodationFormId: data.accommodationFormId,
      hasRegistrationForm: data.hasRegistrationForm,
      registrationFormId: data.registrationFormId,
      activityType: data.activityType,
      startTime: data.startTime,
      endTime: data.endTime,
      location: data.location,
      status: data.status
    }
    
    if (formType.value === 'create') {
      await ActivityApi.createActivity(submitData as ActivityVO)
      message.success(t('common.createSuccess'))
    } else {
      await ActivityApi.updateActivity(submitData as ActivityVO)
      message.success(t('common.updateSuccess'))
    }
    dialogVisible.value = false
    emit('success')
  } finally {
    formLoading.value = false
  }
}

/** 重置表单 */
const resetForm = () => {
  formData.value = {
    id: undefined,
    title: '',
    author: '',
    coverImage: '',
    description: '',
    graphicContent: '',
    introduction: '',
    participantCount: 0,
    requirements: '',
    needAccommodation: false,
    accommodationFormId: undefined,
    hasRegistrationForm: false,
    registrationFormId: undefined,
    activityType: undefined,
    startTime: undefined,
    endTime: undefined,
    location: '',
    status: undefined
  }
  formRef.value?.resetFields()
}
</script>

<style scoped lang="scss">
// 让弹窗内容区域允许溢出，日期选择面板才能正常显示在输入框下方
:deep(.el-dialog__body) {
  overflow: visible;
}

// 封面图片上传样式（横向图片）
.cover-upload {
  :deep(.el-upload--picture-card) {
    width: 100%;
    max-width: 600px;
    height: 200px;
    border-radius: 8px;
  }

  :deep(.el-upload-list__item) {
    width: 100%;
    max-width: 600px;
    height: 200px;
    border-radius: 8px;
  }

  :deep(.el-upload-list__item-thumbnail) {
    object-fit: cover;
  }
}
</style>
