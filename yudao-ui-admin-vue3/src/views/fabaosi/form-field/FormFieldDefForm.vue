<template>
  <Dialog v-model="dialogVisible" :title="dialogTitle" width="780px">
    <el-form ref="formRef" v-loading="formLoading" :model="formData" :rules="formRules" label-width="120px">
      <el-row :gutter="16">
        <el-col :span="12">
          <el-form-item label="字段编码" prop="fieldCode">
            <el-input v-model="formData.fieldCode" placeholder="如 name / age / birthday"
                      :disabled="formType === 'update'" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="显示名称" prop="label">
            <el-input v-model="formData.label" placeholder="如 姓名" />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="16">
        <el-col :span="12">
          <el-form-item label="控件类型" prop="widgetType">
            <el-select v-model="formData.widgetType" class="!w-100%" @change="onWidgetChange">
              <el-option v-for="w in WIDGETS" :key="w.value" :label="w.label" :value="w.value" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="数据类型" prop="dataType">
            <el-select v-model="formData.dataType" class="!w-100%">
              <el-option label="字符串 STRING" value="STRING" />
              <el-option label="数值 NUMBER" value="NUMBER" />
              <el-option label="日期 DATE" value="DATE" />
              <el-option label="长文本 TEXT" value="TEXT" />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>

      <!-- 枚举型选项配置 -->
      <template v-if="isEnum">
        <el-form-item label="选项来源" prop="optionSource">
          <el-radio-group v-model="formData.optionSource">
            <el-radio value="MANUAL">手填选项</el-radio>
            <el-radio value="DICT">关联数据字典</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="formData.optionSource === 'DICT'" label="字典 type" prop="optionDictType">
          <el-input v-model="formData.optionDictType" placeholder="如 system_user_sex" />
        </el-form-item>
        <el-form-item v-if="formData.optionSource === 'MANUAL'" label="手填选项" prop="optionItems">
          <div class="w-100%">
            <div v-for="(item, idx) in manualItems" :key="idx" class="flex items-center mb-8px gap-8px">
              <el-input v-model="item.label" placeholder="显示文本" class="!w-180px" />
              <el-input v-model="item.value" placeholder="存储值" class="!w-180px" />
              <el-button link type="danger" @click="manualItems.splice(idx, 1)">删除</el-button>
            </div>
            <el-button @click="manualItems.push({ label: '', value: '' })">
              <Icon icon="ep:plus" /> 添加选项
            </el-button>
          </div>
        </el-form-item>
      </template>

      <!-- 文本场景：最大长度 -->
      <el-row v-if="formData.widgetType === 'INPUT' || formData.widgetType === 'TEXTAREA'" :gutter="16">
        <el-col :span="12">
          <el-form-item label="最大长度" prop="maxLength">
            <el-input-number v-model="formData.maxLength" :min="1" :precision="0" class="!w-100%" />
          </el-form-item>
        </el-col>
      </el-row>

      <!-- 数值场景 -->
      <el-row v-if="formData.widgetType === 'NUMBER'" :gutter="16">
        <el-col :span="12">
          <el-form-item label="最小值" prop="minValue">
            <el-input-number v-model="formData.minValue" class="!w-100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="最大值" prop="maxValue">
            <el-input-number v-model="formData.maxValue" class="!w-100%" />
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="16">
        <el-col :span="12">
          <el-form-item label="占位提示" prop="placeholder">
            <el-input v-model="formData.placeholder" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="默认值" prop="defaultValue">
            <el-input v-model="formData.defaultValue" />
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="16">
        <el-col :span="12">
          <el-form-item label="排序" prop="sort">
            <el-input-number v-model="formData.sort" :min="0" :precision="0" class="!w-100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="状态" prop="status">
            <el-radio-group v-model="formData.status">
              <el-radio :value="0">启用</el-radio>
              <el-radio :value="1">停用</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-col>
      </el-row>

      <el-form-item label="备注" prop="remark">
        <el-input v-model="formData.remark" type="textarea" :rows="2" />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button :loading="formLoading" type="primary" @click="submitForm">确 定</el-button>
      <el-button @click="dialogVisible = false">取 消</el-button>
    </template>
  </Dialog>
</template>

<script lang="ts" setup>
import { FormFieldDefApi, FormFieldDefVO } from '@/api/fabaosi/form-field'

defineOptions({ name: 'FabaosiFormFieldForm' })

const { t } = useI18n()
const message = useMessage()

const WIDGETS = [
  { value: 'INPUT', label: '文本框', dataType: 'STRING' },
  { value: 'TEXTAREA', label: '多文本', dataType: 'TEXT' },
  { value: 'NUMBER', label: '数字框', dataType: 'NUMBER' },
  { value: 'DATE', label: '日期', dataType: 'DATE' },
  { value: 'DATETIME', label: '日期时间', dataType: 'DATE' },
  { value: 'SELECT', label: '下拉', dataType: 'STRING' },
  { value: 'RADIO', label: '单选', dataType: 'STRING' },
  { value: 'CHECKBOX', label: '多选', dataType: 'TEXT' },
  { value: 'EDITOR', label: '富文本', dataType: 'TEXT' }
]

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formLoading = ref(false)
const formType = ref('')
const formData = ref<FormFieldDefVO>(emptyForm())
const manualItems = ref<{ label: string; value: string }[]>([])

const formRules = reactive({
  fieldCode: [
    { required: true, message: '字段编码不能为空', trigger: 'blur' },
    { pattern: /^[a-zA-Z][a-zA-Z0-9_]{0,63}$/, message: '只能字母数字下划线，且字母开头', trigger: 'blur' }
  ],
  label: [{ required: true, message: '显示名称不能为空', trigger: 'blur' }],
  widgetType: [{ required: true, message: '控件类型不能为空', trigger: 'change' }],
  status: [{ required: true, message: '状态不能为空', trigger: 'change' }]
})
const formRef = ref()

const isEnum = computed(() =>
  ['SELECT', 'RADIO', 'CHECKBOX'].includes(formData.value.widgetType))

function emptyForm(): FormFieldDefVO {
  return {
    id: undefined,
    fieldCode: '',
    label: '',
    widgetType: 'INPUT',
    dataType: 'STRING',
    optionSource: undefined,
    optionDictType: '',
    optionItems: '',
    placeholder: '',
    defaultValue: '',
    maxLength: undefined,
    minValue: undefined,
    maxValue: undefined,
    sort: 0,
    status: 0,
    remark: ''
  }
}

const onWidgetChange = (v: string) => {
  const meta = WIDGETS.find((w) => w.value === v)
  if (meta) formData.value.dataType = meta.dataType
  if (!isEnum.value) {
    formData.value.optionSource = undefined
    formData.value.optionDictType = ''
    formData.value.optionItems = ''
    manualItems.value = []
  } else if (!formData.value.optionSource) {
    formData.value.optionSource = 'MANUAL'
  }
}

const open = async (type: string, id?: number) => {
  dialogVisible.value = true
  dialogTitle.value = t('action.' + type)
  formType.value = type
  formData.value = emptyForm()
  manualItems.value = []
  if (id) {
    formLoading.value = true
    try {
      const v = await FormFieldDefApi.get(id)
      formData.value = v
      if (v.optionItems) {
        try { manualItems.value = JSON.parse(v.optionItems) } catch { manualItems.value = [] }
      }
    } finally {
      formLoading.value = false
    }
  }
}
defineExpose({ open })

const emit = defineEmits(['success'])
const submitForm = async () => {
  if (!formRef.value) return
  const valid = await formRef.value.validate()
  if (!valid) return
  if (isEnum.value && formData.value.optionSource === 'MANUAL') {
    formData.value.optionItems = JSON.stringify(manualItems.value.filter((i) => i.value))
  }
  formLoading.value = true
  try {
    if (formType.value === 'create') {
      await FormFieldDefApi.create(formData.value)
      message.success(t('common.createSuccess'))
    } else {
      await FormFieldDefApi.update(formData.value)
      message.success(t('common.updateSuccess'))
    }
    dialogVisible.value = false
    emit('success')
  } finally {
    formLoading.value = false
  }
}
</script>
