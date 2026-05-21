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
            <el-input v-model="formData.title" placeholder="请输入佛事活动标题" />
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-form-item label="佛事类型" prop="buddhismType">
        <div class="type-selector">
          <div 
            v-for="item in typeOptions" 
            :key="item.value" 
            class="type-item"
            :class="{ active: formData.buddhismType === item.value }"
            @click="formData.buddhismType = item.value"
          >
            <span class="type-icon">{{ item.icon }}</span>
            <span class="type-label">{{ item.label }}</span>
          </div>
        </div>
      </el-form-item>

      <el-row :gutter="16">
        <el-col :span="8">
          <el-form-item label="作者" prop="author">
            <el-input v-model="formData.author" placeholder="请输入作者" />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="开始时间" prop="startTime">
            <el-date-picker
              v-model="formData.startTime"
              type="date"
              value-format="YYYY-MM-DD"
              placeholder="选择开始日期"
              class="!w-100%"
            />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="结束时间" prop="endTime">
            <el-date-picker
              v-model="formData.endTime"
              type="date"
              value-format="YYYY-MM-DD"
              placeholder="选择结束日期"
              class="!w-100%"
            />
          </el-form-item>
        </el-col>
      </el-row>

      <el-form-item label="封面图片" prop="coverImage">
        <UploadImg v-model="formData.coverImage" :limit="1" />
      </el-form-item>

      <el-form-item label="图文内容" prop="content">
        <Editor v-model="formData.content" :height="300" />
      </el-form-item>

      <el-form-item label="报名表单" prop="registrationFormId">
        <el-select
          v-model="formData.registrationFormId"
          placeholder="请选择关联报名表单(可选)"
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
      
      <el-form-item label="显示财务信息" prop="showFinance">
        <el-switch v-model="formData.showFinance" :active-value="true" :inactive-value="false" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button :loading="formLoading" type="primary" @click="submitForm">确定</el-button>
      <el-button @click="dialogVisible = false">取消</el-button>
    </template>
  </Dialog>
</template>

<script lang="ts" setup>
import { BuddhismActivityApi, BuddhismActivityVO } from '@/api/fabaosi/buddhism-activity'
import { FormApi } from '@/api/fabaosi/form'

defineOptions({ name: 'FabaosiBuddhismActivityForm' })

const { t } = useI18n()
const message = useMessage()

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formLoading = ref(false)
const formType = ref('')
const formRef = ref()
const formList = ref<any[]>([])

const formData = ref<BuddhismActivityVO>({
  title: '',
  buddhismType: '',
  author: '',
  startTime: '',
  endTime: '',
  coverImage: '',
  content: '',
  registrationFormId: undefined,
  showFinance: true
})

const typeOptions = [
  { value: 'pray', label: '祈福', icon: '🙏' },
  { value: 'deliver', label: '超度', icon: '☸' },
  { value: 'meal', label: '供斋', icon: '🍚' },
  { value: 'temple', label: '建寺', icon: '🏛' },
  { value: 'statue', label: '造像', icon: '🙏' },
  { value: 'print', label: '印经', icon: '📿' },
  { value: 'release', label: '放生', icon: '🕊' },
  { value: 'monk', label: '供僧', icon: '🧘' },
  { value: 'lamp', label: '点灯', icon: '🪔' }
]

const formRules = reactive({
  title: [{ required: true, message: '标题不能为空', trigger: 'blur' }],
  buddhismType: [{ required: true, message: '佛事类型不能为空', trigger: 'change' }],
  startTime: [{ required: true, message: '开始时间不能为空', trigger: 'change' }],
  endTime: [{ required: true, message: '结束时间不能为空', trigger: 'change' }]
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
      const data = await BuddhismActivityApi.get(id)
      // 防御性处理：过滤掉空值或1970年的异常时间
      if (data.startTime && (data.startTime.startsWith('1970-01-01') || !data.startTime)) {
        data.startTime = undefined as any
      }
      if (data.endTime && (data.endTime.startsWith('1970-01-01') || !data.endTime)) {
        data.endTime = undefined as any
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
  
  // 校验结束时间不能早于开始时间
  if (formData.value.startTime && formData.value.endTime) {
    if (new Date(formData.value.endTime) < new Date(formData.value.startTime)) {
      message.error('结束时间不能早于开始时间')
      return
    }
  }
  
  formLoading.value = true
  try {
    if (formType.value === 'create') {
      await BuddhismActivityApi.create(formData.value)
      message.success(t('common.createSuccess'))
    } else {
      await BuddhismActivityApi.update(formData.value)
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
    buddhismType: '',
    author: '',
    startTime: '',
    endTime: '',
    coverImage: '',
    content: '',
    registrationFormId: undefined,
    showFinance: true
  }
  formRef.value?.resetFields()
}
</script>

<style scoped>
.type-selector {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.type-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 16px 24px;
  border: 2px solid #dcdfe6;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  min-width: 100px;
}

.type-item:hover {
  border-color: #409eff;
  background-color: #f5f7fa;
}

.type-item.active {
  border-color: #409eff;
  background-color: #ecf5ff;
}

.type-icon {
  font-size: 32px;
  margin-bottom: 8px;
}

.type-item.active .type-icon {
  transform: scale(1.1);
}

.type-label {
  font-size: 14px;
  color: #606266;
}

.type-item.active .type-label {
  color: #409eff;
  font-weight: 600;
}
</style>
