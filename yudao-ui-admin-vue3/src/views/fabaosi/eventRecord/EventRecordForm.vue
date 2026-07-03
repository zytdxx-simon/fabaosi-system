<template>
  <Dialog :title="dialogTitle" v-model="dialogVisible" width="800px">
    <el-form
      ref="formRef"
      :model="formData"
      :rules="formRules"
      label-width="100px"
      v-loading="formLoading"
    >
      <el-row :gutter="20">
        <el-col :span="8">
          <el-form-item label="日期" prop="eventDate">
            <el-date-picker
              v-model="formData.eventDate"
              type="date"
              placeholder="选择日期"
              value-format="YYYY-MM-DD"
              style="width: 100%"
              @change="handleDateChange"
            />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="星期" prop="weekday">
            <el-input v-model="formData.weekday" placeholder="自动填充" disabled />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="第几周" prop="weekNumber">
            <el-input v-model="formData.weekNumber" placeholder="自动填充" disabled />
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="事务类型" prop="eventType">
            <el-select v-model="formData.eventType" placeholder="请选择事务类型" style="width: 100%">
              <el-option
                v-for="dict in getStrDictOptions(DICT_TYPE.FABAOSI_EVENT_TYPE)"
                :key="dict.value"
                :label="dict.label"
                :value="dict.value"
              />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="状态" prop="status">
            <el-radio-group v-model="formData.status">
              <el-radio :label="0">正常</el-radio>
              <el-radio :label="1">停用</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-col>
      </el-row>

      <el-form-item label="记录内容" prop="content">
        <el-input
          v-model="formData.content"
          type="textarea"
          :rows="4"
          placeholder="请输入记录内容，例如：15:40全体出坡整理新大殿、山门处物品，打扫卫生"
        />
      </el-form-item>

      <el-form-item label="标签" prop="tags">
        <div style="width: 100%">
          <el-tag
            v-for="(tag, index) in formData.tags"
            :key="index"
            closable
            @close="handleRemoveTag(index)"
            class="mr-8px mb-8px"
          >
            {{ tag }}
          </el-tag>
          <el-input
            v-if="tagInputVisible"
            ref="tagInputRef"
            v-model="tagInputValue"
            class="ml-2px w-150px"
            size="small"
            @keyup.enter="handleAddTag"
            @blur="handleAddTag"
          />
          <el-button
            v-else
            class="button-new-tag ml-2px"
            size="small"
            @click="showTagInput"
          >
            + 新增标签
          </el-button>
        </div>
      </el-form-item>

      <el-form-item label="备注" prop="remark">
        <el-input
          v-model="formData.remark"
          type="textarea"
          :rows="3"
          placeholder="请输入备注"
        />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="dialogVisible = false">取 消</el-button>
      <el-button type="primary" @click="submitForm" :loading="formLoading">确 定</el-button>
    </template>
  </Dialog>
</template>

<script setup lang="ts">
import { getEventRecord, createEventRecord, updateEventRecord } from '@/api/fabaosi/eventRecord'
import { DICT_TYPE, getStrDictOptions } from '@/utils/dict'

defineOptions({ name: 'EventRecordForm' })

const { t } = useI18n()
const message = useMessage()

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formLoading = ref(false)
const formType = ref('')

const formData = ref({
  id: undefined,
  eventDate: '',
  weekday: '',
  weekNumber: undefined,
  eventType: '',
  content: '',
  tags: [] as string[],
  status: 0,
  remark: ''
})

const formRules = reactive({
  eventDate: [{ required: true, message: '日期不能为空', trigger: 'change' }],
  eventType: [{ required: true, message: '事务类型不能为空', trigger: 'change' }],
  content: [{ required: true, message: '记录内容不能为空', trigger: 'blur' }]
})

const formRef = ref()

// 标签输入相关
const tagInputVisible = ref(false)
const tagInputValue = ref('')
const tagInputRef = ref()

/** 日期变化时自动计算星期和周数 */
const handleDateChange = (date: string) => {
  if (!date) {
    formData.value.weekday = ''
    formData.value.weekNumber = undefined
    return
  }

  const dateObj = new Date(date)
  const dayOfWeek = dateObj.getDay()
  const weekdays = ['星期日', '星期一', '星期二', '星期三', '星期四', '星期五', '星期六']
  formData.value.weekday = weekdays[dayOfWeek]

  // 计算是一年中的第几周
  const startDate = new Date(dateObj.getFullYear(), 0, 1)
  const days = Math.floor((dateObj.getTime() - startDate.getTime()) / (24 * 60 * 60 * 1000))
  const weekNumber = Math.ceil((days + startDate.getDay() + 1) / 7)
  formData.value.weekNumber = weekNumber
}

/** 显示标签输入框 */
const showTagInput = () => {
  tagInputVisible.value = true
  nextTick(() => {
    tagInputRef.value?.focus()
  })
}

/** 添加标签 */
const handleAddTag = () => {
  if (tagInputValue.value && !formData.value.tags.includes(tagInputValue.value)) {
    formData.value.tags.push(tagInputValue.value)
  }
  tagInputVisible.value = false
  tagInputValue.value = ''
}

/** 删除标签 */
const handleRemoveTag = (index: number) => {
  formData.value.tags.splice(index, 1)
}

/** 打开弹窗 */
const open = async (type: string, id?: number) => {
  dialogVisible.value = true
  dialogTitle.value = type === 'create' ? '新增大事记录' : '修改大事记录'
  formType.value = type

  resetForm()

  // 修改时，设置数据
  if (id) {
    formLoading.value = true
    try {
      const data = await getEventRecord(id)
      formData.value = data
    } finally {
      formLoading.value = false
    }
  }
}

/** 提交表单 */
const emit = defineEmits(['success'])
const submitForm = async () => {
  const valid = await formRef.value.validate()
  if (!valid) return

  formLoading.value = true
  try {
    const data = formData.value as any
    if (formType.value === 'create') {
      await createEventRecord(data)
      message.success(t('common.createSuccess'))
    } else {
      await updateEventRecord(data)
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
    eventDate: '',
    weekday: '',
    weekNumber: undefined,
    eventType: '',
    content: '',
    tags: [],
    status: 0,
    remark: ''
  }
  formRef.value?.resetFields()
}

defineExpose({ open })
</script>

<style scoped lang="scss">
.mr-8px {
  margin-right: 8px;
}

.mb-8px {
  margin-bottom: 8px;
}

.ml-2px {
  margin-left: 2px;
}

.w-150px {
  width: 150px;
}
</style>
