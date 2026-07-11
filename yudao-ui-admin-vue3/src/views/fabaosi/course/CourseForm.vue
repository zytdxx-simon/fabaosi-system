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
      
      <!-- 3. 发布时间、所属学修班 -->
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
          <el-form-item label="所属学修班" prop="trainingId">
            <el-select
              v-model="formData.trainingId"
              placeholder="请选择学修班"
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
      <template v-if="formData.courseType === 'AUDIO'">
        <el-form-item label="音频文件" prop="audioFile">
          <UploadFile
            v-model="formData.audioFile"
            :limit="1"
            :file-size="512"
            :file-type="['mp3', 'wav', 'aac', 'ogg', 'flac']"
          />
          <div style="margin-top: 2px; font-size: 12px; color: #909399;">
            上传音频后保存时后端自动检测时长
          </div>
        </el-form-item>
      </template>
      
      <!-- 5.1 课程时长 -->
      <el-form-item label="课程时长" prop="courseDuration">
        <div style="display: flex; align-items: center; gap: 8px;">
          <el-input-number
            v-model="formData.courseDuration"
            :min="0"
            :max="999999"
            :step="1"
            :precision="0"
            placeholder="请输入课程时长"
            style="width: 200px"
          />
          <span class="unit-text">（秒）</span>
          <span v-if="formData.courseDuration && formData.courseDuration >= 60" class="ml-10px text-primary">
            即 {{ Math.floor(formData.courseDuration / 60) }}分{{ formData.courseDuration % 60 }}秒
          </span>
          <span v-else-if="formData.courseType === 'AUDIO' || formData.courseType === 'VIDEO'" class="text-gray-400 text-xs">
            上传{{ formData.courseType === 'AUDIO' ? '音频' : '视频' }}后自动计算
          </span>
        </div>
      </el-form-item>
      
      <!-- 5.2 排序 -->
      <el-form-item label="排序" prop="sortOrder">
        <div style="display: flex; align-items: center; gap: 8px;">
          <el-input-number
            v-model="formData.sortOrder"
            :min="0"
            :max="9999"
            :step="1"
            :precision="0"
            placeholder="数字越大越靠后"
            style="width: 200px"
          />
          <span class="text-gray-400 text-xs">数字越大，在移动端显示越靠后</span>
        </div>
      </el-form-item>
      
      <!-- 6. 图文内容/音频描述 -->
      <el-form-item :label="formData.courseType === 'AUDIO' ? '音频描述' : '图文内容'" prop="content">
        <Editor
          v-model="formData.content"
          :editor-id="currentEditorId"
          height="320px"
          directory="fabaosi-course"
          @video-duration-change="handleVideoDurationChange"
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

// 课程时长单位样式
.unit-text {
  font-size: 14px;
  color: #606266;
  white-space: nowrap;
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

// 标记是否正在初始化加载表单数据，用于跳过 watch 中的自动计算
const isInitializing = ref(false)

const courseTypeDicts = getStrDictOptions(DICT_TYPE.FABAOSI_COURSE_TYPE)

const formData = ref<CourseVO>({
  title: '',
  author: '',
  trainingId: undefined,
  courseType: '',
  publishTime: undefined,
  coverImage: '',
  audioFile: '',
  courseDuration: undefined,
  content: '',
  sortOrder: 0
})

const formRules = reactive({
  title: [{ required: true, message: '标题不能为空', trigger: 'blur' }],
  courseType: [{ required: true, message: '课程类型不能为空', trigger: 'change' }],
  trainingId: [{ required: true, message: '所属学修班不能为空', trigger: 'change' }]
})

const loadTrainingList = async () => {
  try {
    const data = await TrainingApi.getTrainingPage({ pageNo: 1, pageSize: 200 })
    trainingList.value = data.list || []
  } catch (error) {
    console.error('加载学修班列表失败:', error)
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
      // 标记正在初始化，防止 watch 误触发自动计算
      isInitializing.value = true
      formData.value = data
      // 清理脏数据：如果 courseDuration 为 Infinity、NaN 或异常大值，重置为 undefined 让用户重新填写
      if (data.courseDuration != null && (!isFinite(data.courseDuration) || data.courseDuration <= 0 || data.courseDuration >= 999999)) {
        formData.value.courseDuration = undefined
      }
      isInitializing.value = false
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
    courseDuration: undefined,
    content: '',
    sortOrder: 0
  }
  formRef.value?.resetFields()
  
  // 重新生成 editor-id，确保编辑器实例完全重置，不携带上次的内容
  currentEditorId.value = 'course-content-' + Date.now()
  
  // 如果是新增，设置默认值
  if (formType.value === 'create') {
    // 自动设置发布时间为当前时间（时间戳）
    formData.value.publishTime = new Date().getTime()
    // 自动选择第一个学修班
    if (trainingList.value.length > 0) {
      formData.value.trainingId = trainingList.value[0].id
    }
    // 如果课程类型为讲义，设置默认时长为30秒
    if (formData.value.courseType === 'LECTURE' && !formData.value.courseDuration) {
      formData.value.courseDuration = 30
    }
  }
}

// 计算视频时长（从富文本内容中提取视频URL并计算）
const calculateVideoDurationFromContent = (content: string) => {
  // 从HTML内容中提取视频URL
  const videoRegex = /<video[^>]*src="([^"]+)"[^>]*>/gi
  const sourceRegex = /<source[^>]*src="([^"]+)"[^>]*>/gi
  let match
  const videoUrls: string[] = []
  
  while ((match = videoRegex.exec(content)) !== null) {
    if (match[1]) videoUrls.push(match[1])
  }
  while ((match = sourceRegex.exec(content)) !== null) {
    if (match[1]) videoUrls.push(match[1])
  }
  
  if (videoUrls.length > 0) {
    // 取最后一个视频URL计算
    const url = videoUrls[videoUrls.length - 1]
    if (url && (url.startsWith('http://') || url.startsWith('https://') || url.startsWith('/'))) {
      calculateVideoDuration(url)
    }
  }
}

// 计算视频时长（存秒）
const calculateVideoDuration = (url: string) => {
  const video = document.createElement('video')
  video.preload = 'metadata'
  video.crossOrigin = 'anonymous'
  video.src = url
  video.onloadedmetadata = () => {
    const durationInSeconds = video.duration
    if (durationInSeconds && isFinite(durationInSeconds)) {
      formData.value.courseDuration = Math.ceil(durationInSeconds)
    }
  }
  video.onerror = () => {
    console.error('视频文件加载失败，无法计算时长')
  }
}

// 监听音频文件变化，调用后端 ffprobe 检测时长
watch(
  () => formData.value.audioFile,
  async (newVal) => {
    if (isInitializing.value) return
    if (newVal && formData.value.courseType === 'AUDIO') {
      try {
        const duration = await CourseApi.detectAudioDuration(newVal)
        if (duration && duration > 0) {
          formData.value.courseDuration = duration
        }
      } catch (e) {
        // 检测失败不影响保存，后端保存时会再次尝试
      }
    }
  }
)

// 监听富文本内容变化，自动检测新上传的视频并计算时长（使用debounce避免频繁触发）
let videoContentTimer: ReturnType<typeof setTimeout> | null = null
watch(
  () => formData.value.content,
  (newVal) => {
    if (videoContentTimer) clearTimeout(videoContentTimer)
    videoContentTimer = setTimeout(() => {
      if (newVal && formData.value.courseType === 'VIDEO') {
        calculateVideoDurationFromContent(newVal)
      }
    }, 500)
  }
)

// 监听课程类型变化，设置默认时长
watch(
  () => formData.value.courseType,
  (newType) => {
    // 当课程类型为讲义时，设置默认时长为30秒
    if (newType === 'LECTURE') {
      if (!formData.value.courseDuration) {
        formData.value.courseDuration = 30
      }
    }
  }
)

// 处理富文本中视频时长变化
const handleVideoDurationChange = (duration: number) => {
  if (duration > 0) {
    formData.value.courseDuration = duration
  }
}
</script>
