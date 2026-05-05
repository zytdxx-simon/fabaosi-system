<template>
  <Dialog v-model="dialogVisible" :title="dialogTitle" width="900px">
    <el-form
      ref="formRef"
      v-loading="formLoading"
      :model="formData"
      :rules="formRules"
      label-width="120px"
    >
      <el-form-item label="标题" prop="title">
        <el-input v-model="formData.title" placeholder="请输入活动标题" />
      </el-form-item>
      <el-form-item label="描述" prop="description">
        <el-input
          v-model="formData.description"
          placeholder="请输入活动描述"
          type="textarea"
          :rows="3"
        />
      </el-form-item>
      <el-form-item label="图文内容" prop="graphicContent">
        <Editor
          v-model="formData.graphicContent"
          editor-id="activity-graphic-content"
          height="320px"
          directory="fabaosi-activity"
        />
      </el-form-item>
      <el-form-item label="活动介绍" prop="introduction">
        <el-input
          v-model="formData.introduction"
          placeholder="请输入活动介绍"
          type="textarea"
          :rows="4"
        />
      </el-form-item>
      <el-row :gutter="16">
        <el-col :span="12">
          <el-form-item label="参与人数" prop="participantCount">
            <el-input-number
              v-model="formData.participantCount"
              :min="0"
              :precision="0"
              class="!w-100%"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="是否住宿" prop="needAccommodation">
            <el-switch
              v-model="formData.needAccommodation"
              active-text="是"
              inactive-text="否"
            />
          </el-form-item>
        </el-col>
      </el-row>
      <el-form-item label="要求" prop="requirements">
        <el-input
          v-model="formData.requirements"
          placeholder="请输入活动要求"
          type="textarea"
          :rows="3"
        />
      </el-form-item>
      <el-form-item label="选择表单" prop="registrationFormId">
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
            :value="form.id"
          />
        </el-select>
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
import { ActivityApi, ActivityVO } from '@/api/fabaosi/activity'
import { FormApi, FormVO } from '@/api/fabaosi/form'

defineOptions({ name: 'FabaosiActivityForm' })

const { t } = useI18n()
const message = useMessage()

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formLoading = ref(false)
const formType = ref('')
const formData = ref<ActivityVO>({
  id: undefined,
  title: '',
  description: '',
  graphicContent: '',
  introduction: '',
  participantCount: 0,
  requirements: '',
  needAccommodation: false,
  registrationFormId: undefined
})
const formRules = reactive({
  title: [{ required: true, message: '标题不能为空', trigger: 'blur' }],
  introduction: [{ required: true, message: '活动介绍不能为空', trigger: 'blur' }],
  participantCount: [{ required: true, message: '参与人数不能为空', trigger: 'blur' }],
  needAccommodation: [{ required: true, message: '是否住宿不能为空', trigger: 'change' }]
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
      formData.value = await ActivityApi.getActivity(id)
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
    if (formType.value === 'create') {
      await ActivityApi.createActivity(data)
      message.success(t('common.createSuccess'))
    } else {
      await ActivityApi.updateActivity(data)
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
    description: '',
    graphicContent: '',
    introduction: '',
    participantCount: 0,
    requirements: '',
    needAccommodation: false,
    registrationFormId: undefined
  }
  formRef.value?.resetFields()
}
</script>
