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
        <el-input v-model="formData.title" placeholder="请输入课程标题" />
      </el-form-item>
      
      <!-- 2. 作者、课程类型 -->
      <el-row :gutter="16">
        <el-col :span="12">
          <el-form-item label="作者" prop="author">
            <el-input v-model="formData.author" placeholder="请输入作者" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="课程类型" prop="courseType">
            <el-select
              v-model="formData.courseType"
              placeholder="请选择课程类型"
              clearable
              class="!w-100%"
            >
              <el-option
                v-for="dict in courseTypeDicts"
                :key="dict.value"
                :label="dict.label"
                :value="dict.value"
              />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      
      <!-- 3. 发布时间、所属培训班 -->
      <el-row :gutter="16">
        <el-col :span="12">
          <el-form-item label="发布时间" prop="publishTime">
            <el-date-picker
              v-model="formData.publishTime"
              type="datetime"
              placeholder="选择发布时间"
              value-format="x"
              class="!w-100%"
              :teleported="false"
              :popper-options="{ placement: 'bottom-start' }"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="所属培训班" prop="trainingId">
            <el-select
              v-model="formData.trainingId"
              placeholder="请选择培训班"
              filterable
              class="!w-100%"
            >
              <el-option
                v-for="item in trainingList"
                :key="item.id"
                :label="item.title"
                :value="item.id"
              />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      
      <!-- 4. 封面图片 -->
      <el-form-item label="封面图片" prop="coverImage">
        <UploadImgCrop v-model="formData.coverImage" :aspect-ratio="16 / 9" height="200px" width="356px" />
      </el-form-item>
      
      <!-- 5. 音频文件（仅音频类型显示） -->
      <el-form-item v-if="formData.courseType === 'AUDIO'" label="音频文件" prop="audioFile">
        <UploadFile
          v-model="formData.audioFile"
          :limit="1"
          :file-size="100"
          :file-type="['mp3', 'wav', 'aac', 'ogg', 'flac']"
        />
      </el-form-item>
      
      <!-- 6. 图文内容/音频描述 -->
      <el-form-item :label="formData.courseType === 'AUDIO' ? '音频描述' : '图文内容'" prop="content">
        <Editor
          v-model="formData.content"
          :editor-id="currentEditorId"
          height="320px"
          directory="fabaosi-course"
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button :loading="formLoading" type="primary" @click="submitForm">确 定</el-button>
      <el-button @click="dialogVisible = false">取 消</el-button>
    </template>
  </Dialog>
</template>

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

<script lang="ts" setup>
import { CourseApi, CourseVO } from '@/api/fabaosi/course'
import { TrainingApi } from '@/api/fabaosi/training'
import { Editor } from '@/components/Editor'
import { UploadImgCrop } from '@/components/UploadFile'
import { DICT_TYPE, getStrDictOptions } from '@/utils/dict'

defineOptions({ name: 'FabaosiCourseForm' })

const { t } = useI18n()
const message = useMessage()

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formLoading = ref(false)
const formType = ref('')
const formRef = ref()
const trainingList = ref<any[]>([])
const currentEditorId = ref('course-content-' + Date.now())

const courseTypeDicts = getStrDictOptions(DICT_TYPE.FABAOSI_COURSE_TYPE)

const formData = ref<CourseVO>({
  title: '',
  author: '',
  trainingId: undefined,
  courseType: '',
  publishTime: undefined,
  coverImage: '',
  audioFile: '',
  content: ''
})

const formRules = reactive({
  title: [{ required: true, message: '标题不能为空', trigger: 'blur' }],
  courseType: [{ required: true, message: '课程类型不能为空', trigger: 'change' }],
  trainingId: [{ required: true, message: '所属培训班不能为空', trigger: 'change' }]
})

const loadTrainingList = async () => {
  try {
    const data = await TrainingApi.getTrainingPage({ pageNo: 1, pageSize: 200 })
    trainingList.value = data.list || []
  } catch (error) {
    console.error('加载培训班列表失败:', error)
  }
}

const open = async (type: string, id?: number) => {
  dialogVisible.value = true
  dialogTitle.value = t('action.' + type)
  formType.value = type
  // 生成新的 editor-id，确保每次打开都是新的编辑器实例
  currentEditorId.value = 'course-content-' + Date.now()
  await loadTrainingList()
  
  if (id) {
    // 编辑：加载数据
    formLoading.value = true
    try {
      const data = await CourseApi.getCourse(id)
      // 处理时间字段：如果是无效时间戳（1970年），设置为 undefined
      if (data.publishTime && typeof data.publishTime === 'number') {
        // 时间戳在 1970-01-02 之前的，认为是无效时间
        if (data.publishTime < 86400000) {
          data.publishTime = undefined
        }
      } else if (!data.publishTime || data.publishTime === '' || 
                 data.publishTime === '1970-01-01 00:00:00' || 
                 data.publishTime === '1970-01-01 08:00:00') {
        data.publishTime = undefined
      }
      formData.value = data
    } finally {
      formLoading.value = false
    }
  } else {
    // 新增：重置表单并设置默认发布时间
    resetForm()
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
      await CourseApi.createCourse(formData.value)
      message.success(t('common.createSuccess'))
    } else {
      await CourseApi.updateCourse(formData.value)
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
    trainingId: undefined,
    courseType: '',
    publishTime: undefined,
    coverImage: '',
    audioFile: '',
    content: ''
  }
  formRef.value?.resetFields()
  
  // 如果是新增，设置默认值
  if (formType.value === 'create') {
    // 自动设置发布时间为当前时间（时间戳）
    formData.value.publishTime = new Date().getTime()
    // 自动选择第一个培训班
    if (trainingList.value.length > 0) {
      formData.value.trainingId = trainingList.value[0].id
    }
  }
}
</script>
