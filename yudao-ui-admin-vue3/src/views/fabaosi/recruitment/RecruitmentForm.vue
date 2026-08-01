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
            <el-input v-model="formData.title" placeholder="请输入招聘标题" />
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

      <el-form-item label="招聘类型" prop="recruitType">
        <el-radio-group v-model="formData.recruitType">
          <el-radio label="FULL_TIME">全职</el-radio>
          <el-radio label="PART_TIME">兼职</el-radio>
        </el-radio-group>
      </el-form-item>

      <el-form-item label="薪资" prop="salary">
        <el-input v-model="formData.salary" placeholder="如:面议/12000至15000" />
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
import { RecruitmentApi, RecruitmentVO } from '@/api/fabaosi/recruitment'
import { FormApi } from '@/api/fabaosi/form'

defineOptions({ name: 'FabaosiRecruitmentForm' })

const { t } = useI18n()
const message = useMessage()

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formLoading = ref(false)
const formType = ref('')
const formRef = ref()
const formList = ref<any[]>([])

const formData = ref<RecruitmentVO>({
  title: '',
  author: '',
  publishTime: '',
  department: '',
  recruitType: 'FULL_TIME',
  salary: '',
  content: '',
  formId: undefined
})

const formRules = reactive({
  title: [{ required: true, message: '标题不能为空', trigger: 'blur' }],
  publishTime: [{ required: true, message: '发布时间不能为空', trigger: 'change' }],
  recruitType: [{ required: true, message: '招聘类型不能为空', trigger: 'change' }]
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
      const data = await RecruitmentApi.getRecruitment(id)
      // 防御性处理:过滤掉空值或1970年的异常时间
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
      await RecruitmentApi.createRecruitment(formData.value)
      message.success(t('common.createSuccess'))
    } else {
      await RecruitmentApi.updateRecruitment(formData.value)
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
    recruitType: 'FULL_TIME',
    salary: '',
    content: '',
    formId: undefined
  }
  formRef.value?.resetFields()
}
</script>
