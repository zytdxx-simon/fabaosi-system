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
        <el-col :span="24">
          <el-form-item label="标题" prop="title">
            <el-input v-model="formData.title" placeholder="请输入招募标题" />
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="16">
        <el-col :span="8">
          <el-form-item label="作者" prop="author">
            <el-input v-model="formData.author" placeholder="请输入作者" />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="发布时间" prop="publishTime">
            <el-date-picker
              v-model="formData.publishTime"
              type="date"
              value-format="YYYY-MM-DD"
              placeholder="选择发布日期"
              class="!w-100%"
            />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="部门" prop="department">
            <el-input v-model="formData.department" placeholder="请输入部门" />
          </el-form-item>
        </el-col>
      </el-row>

      <el-form-item label="招募类型" prop="volunteerType">
        <el-select v-model="formData.volunteerType" placeholder="请选择招募类型" clearable class="!w-100%">
          <el-option
            v-for="item in dictOptions"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
      </el-form-item>

      <el-form-item label="正文内容" prop="content">
        <Editor v-model="formData.content" :height="300" />
      </el-form-item>

      <el-form-item label="关联表单" prop="formId">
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
    </el-form>
    <template #footer>
      <el-button :loading="formLoading" type="primary" @click="submitForm">确定</el-button>
      <el-button @click="dialogVisible = false">取消</el-button>
    </template>
  </Dialog>
</template>

<script lang="ts" setup>
import { VolunteerRecruitApi, VolunteerRecruitVO } from '@/api/fabaosi/volunteer-recruit'
import { FormApi } from '@/api/fabaosi/form'
import { getStrDictOptions } from '@/utils/dict'

defineOptions({ name: 'FabaosiVolunteerRecruitForm' })

const { t } = useI18n()
const message = useMessage()

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formLoading = ref(false)
const formType = ref('')
const formRef = ref()
const formList = ref<any[]>([])
const dictOptions = ref<{ label: string; value: string }[]>([])

const formData = ref<VolunteerRecruitVO>({
  title: '',
  author: '',
  publishTime: '',
  department: '',
  content: '',
  formId: undefined,
  volunteerType: ''
})

const formRules = reactive({
  title: [{ required: true, message: '标题不能为空', trigger: 'blur' }],
  publishTime: [{ required: true, message: '发布时间不能为空', trigger: 'change' }],
  volunteerType: [{ required: true, message: '招募类型不能为空', trigger: 'change' }]
})

const loadDictOptions = () => {
  dictOptions.value = getStrDictOptions('volunteer_recruit_type') as any
}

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
  loadDictOptions()
  await loadFormList()

  if (id) {
    formLoading.value = true
    try {
      const data = await VolunteerRecruitApi.getVolunteerRecruit(id)
      if (data.publishTime && (data.publishTime.startsWith('1970-01-01') || !data.publishTime)) {
        data.publishTime = undefined as any
      }
      formData.value = data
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
      await VolunteerRecruitApi.createVolunteerRecruit(formData.value)
      message.success(t('common.createSuccess'))
    } else {
      await VolunteerRecruitApi.updateVolunteerRecruit(formData.value)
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
    author: '',
    publishTime: '',
    department: '',
    content: '',
    formId: undefined,
    volunteerType: ''
  }
  formRef.value?.resetFields()
}
</script>
