<template>
  <Dialog v-model="dialogVisible" :title="dialogTitle" width="860px">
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
            <el-input v-model="formData.title" placeholder="请输入佛事标题" />
          </el-form-item>
        </el-col>
      </el-row>
      <el-form-item label="类型" prop="type">
        <div class="type-selector">
          <div 
            v-for="item in typeOptions" 
            :key="item.value" 
            class="type-item"
            :class="{ active: formData.type === item.value }"
            @click="formData.type = item.value"
          >
            <span class="type-icon">{{ item.icon }}</span>
            <span class="type-label">{{ item.label }}</span>
          </div>
        </div>
      </el-form-item>
      <el-form-item label="佛事简介" prop="summary">
        <el-input v-model="formData.summary" type="textarea" :rows="3" placeholder="请输入佛事简介" />
      </el-form-item>
      <el-form-item label="详情介绍" prop="introduction">
        <el-input v-model="formData.introduction" type="textarea" :rows="5" placeholder="请输入详情介绍" />
      </el-form-item>
      <el-form-item label="功德利益" prop="benefits">
        <el-input v-model="formData.benefits" type="textarea" :rows="4" placeholder="每行一个，例如：消除业障" />
      </el-form-item>
      <el-form-item label="参与流程" prop="process">
        <el-input v-model="formData.process" type="textarea" :rows="4" placeholder="每行一步，例如：填写祈福登记表" />
      </el-form-item>
      <el-form-item label="显示财务信息" prop="showFinance">
        <el-switch v-model="formData.showFinance" active-text="显示" inactive-text="不显示" />
      </el-form-item>
      <el-form-item label="排序" prop="sort">
        <el-input-number v-model="formData.sort" :min="0" :max="999" class="!w-200px" />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-radio-group v-model="formData.status">
          <el-radio :label="0">启用</el-radio>
          <el-radio :label="1">停用</el-radio>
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
import { BuddhismApi, BuddhismVO } from '@/api/fabaosi/buddhism'

defineOptions({ name: 'FabaosiBuddhismForm' })

const { t } = useI18n()
const message = useMessage()

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formLoading = ref(false)
const formType = ref('')
const formRef = ref()
const formData = ref<BuddhismVO>({
  title: '',
  type: '',
  icon: '',
  summary: '',
  introduction: '',
  benefits: '',
  process: '',
  showFinance: true,
  sort: 0,
  status: 0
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
  type: [{ required: true, message: '类型不能为空', trigger: 'change' }],
  summary: [{ required: true, message: '佛事简介不能为空', trigger: 'blur' }]
})

const open = async (type: string, id?: number) => {
  dialogVisible.value = true
  dialogTitle.value = t('action.' + type)
  formType.value = type
  resetForm()
  if (id) {
    formLoading.value = true
    try {
      formData.value = await BuddhismApi.get(id)
      if (formData.value.showFinance === undefined || formData.value.showFinance === null) {
        formData.value.showFinance = true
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
      await BuddhismApi.create(formData.value)
      message.success(t('common.createSuccess'))
    } else {
      await BuddhismApi.update(formData.value)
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
    type: '',
    icon: '',
    summary: '',
    introduction: '',
    benefits: '',
    process: '',
    showFinance: true,
    sort: 0,
    status: 0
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
