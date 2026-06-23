<template>
  <Dialog v-model="dialogVisible" :title="dialogTitle" width="900px">
    <el-form
      ref="formRef"
      v-loading="formLoading"
      :model="formData"
      :rules="formRules"
      label-width="120px"
    >
      <el-row :gutter="16">
        <el-col :span="12">
          <el-form-item label="标题" prop="title">
            <el-input v-model="formData.title" placeholder="请输入学修标题" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="副标题" prop="subtitle">
            <el-input v-model="formData.subtitle" placeholder="请输入介绍语" />
          </el-form-item>
        </el-col>
      </el-row>

      <el-form-item label="详细介绍" prop="description">
        <el-input v-model="formData.description" type="textarea" :rows="4" placeholder="请输入详细介绍" />
      </el-form-item>

      <el-row :gutter="16">
        <el-col :span="8">
          <el-form-item label="学修时长" prop="duration">
            <el-input v-model="formData.duration" placeholder="如：3个月" />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="学修周期" prop="schedule">
            <el-input v-model="formData.schedule" placeholder="如：每周日 9:00-11:30" />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="人数限制" prop="maxParticipants">
            <el-input-number v-model="formData.maxParticipants" :min="0" placeholder="不限则留空" class="!w-100%" />
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="16">
        <el-col :span="8">
          <el-form-item label="级别" prop="level">
            <el-select v-model="formData.level" placeholder="请选择" clearable class="!w-100%">
              <el-option label="入门级" value="入门级" />
              <el-option label="进阶级" value="进阶级" />
              <el-option label="实修级" value="实修级" />
              <el-option label="高级" value="高级" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="主题色" prop="theme">
            <el-select v-model="formData.theme" placeholder="请选择" class="!w-100%">
              <el-option label="绿色" value="green" />
              <el-option label="黄色" value="yellow" />
              <el-option label="蓝色" value="blue" />
              <el-option label="粉色" value="pink" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="排序号" prop="sort">
            <el-input-number v-model="formData.sort" :min="0" class="!w-100%" />
          </el-form-item>
        </el-col>
      </el-row>

      <el-form-item label="关联报名表单" prop="formId">
        <el-select
          v-model="formData.formId"
          placeholder="请选择关联表单(可选)"
          clearable
          filterable
          class="!w-100%"
        >
          <el-option
            v-for="form in formList"
            :key="form.id"
            :label="form.name"
            :value="form.id"
          />
        </el-select>
      </el-form-item>

      <el-form-item label="是否开放报名" prop="openRegistration">
        <el-radio-group v-model="formData.openRegistration">
          <el-radio label="OPEN">是</el-radio>
          <el-radio label="CLOSED">否</el-radio>
        </el-radio-group>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button :loading="formLoading" type="primary" @click="submitForm">确定</el-button>
      <el-button @click="dialogVisible = false">取消</el-button>
    </template>
  </Dialog>
</template>

<script lang="ts" setup>
import { TrainingApi, TrainingVO } from '@/api/fabaosi/training'
import { FormApi } from '@/api/fabaosi/form'

defineOptions({ name: 'FabaosiTrainingForm' })

const { t } = useI18n()
const message = useMessage()

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formLoading = ref(false)
const formType = ref('')
const formRef = ref()
const formList = ref<any[]>([])

const formData = ref<TrainingVO>({
  title: '',
  subtitle: '',
  description: '',
  duration: '',
  schedule: '',
  maxParticipants: undefined,
  level: '',
  theme: 'green',
  sort: 0,
  formId: undefined,
  openRegistration: 'OPEN'
})

const formRules = reactive({
  title: [{ required: true, message: '标题不能为空', trigger: 'blur' }]
})

const loadFormList = async () => {
  try {
    const data = await FormApi.getPage({ pageNo: 1, pageSize: 200 })
    formList.value = data.list || []
  } catch (error) {
    console.error('加载表单列表失败:', error)
  }
}

const open = async (type: string, id?: number) => {
  dialogVisible.value = true
  dialogTitle.value = t('action.' + type)
  formType.value = type
  resetForm()
  await loadFormList()

  if (id) {
    formLoading.value = true
    try {
      const data = await TrainingApi.getTraining(id)
      // 确保 openRegistration 有默认值
      formData.value = {
        ...data,
        openRegistration: data.openRegistration || 'OPEN'
      }
    } finally {
      formLoading.value = false
    }
  }
}
defineExpose({ open })

const emit = defineEmits(['success'])
const submitForm = async () => {
  const valid = await formRef.value.validate()
  if (!valid) return

  formLoading.value = true
  try {
    if (formType.value === 'create') {
      await TrainingApi.createTraining(formData.value)
      message.success(t('common.createSuccess'))
    } else {
      await TrainingApi.updateTraining(formData.value)
      message.success(t('common.updateSuccess'))
    }
    dialogVisible.value = false
    emit('success')
  } finally {
    formLoading.value = false
  }
}

const resetForm = () => {
  formData.value = {
    title: '',
    subtitle: '',
    description: '',
    duration: '',
    schedule: '',
    maxParticipants: undefined,
    level: '',
    theme: 'green',
    sort: 0,
    formId: undefined,
    openRegistration: 'OPEN'
  }
  formRef.value?.resetFields()
}
</script>
