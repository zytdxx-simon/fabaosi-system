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
      <el-form-item v-if="formData.courseType === 'AUDIO'" label="音频文件" prop="audioFile">
        <UploadFile
          v-model="formData.audioFile"
          :limit="1"
          :file-size="100"
          :file-type="['mp3', 'wav', 'aac', 'ogg', 'flac']"
        />
      </el-form-item>

      <!-- 5.0 音频URL地址（仅音频类型显示） -->
      <el-form-item v-if="formData.courseType === 'AUDIO'" label="音频URL地址">
        <div style="display: flex; align-items: flex-start; gap: 8px; width: 100%;">
          <el-input
            v-model="audioUrlInput"
            placeholder="请输入音频文件URL地址，如 https://example.com/audio.mp3"
            clearable
            style="flex: 1;"
            @blur="audioUrlInput && handleDetectAudioUrl()"
          />
          <el-button
            type="primary"
            :loading="audioUrlDetecting"
            :disabled="!audioUrlInput || audioUrlDetecting"
            @click="handleDetectAudioUrl"
          >
            {{ audioUrlDetecting ? '检测中...' : '检测' }}
          </el-button>
        </div>
        <!-- 检测状态提示 -->
        <div v-if="audioUrlStatus" style="margin-top: 4px; font-size: 12px;">
          <span v-if="audioUrlStatus === 'loading'" style="color: #409eff;">
            正在检测音频URL是否可访问...
          </span>
          <span v-else-if="audioUrlStatus === 'success'" style="color: #67c23a;">
            ✓ 音频URL有效，时长：{{ formatDuration(formData.courseDuration || 0) || (formData.courseDuration + '秒') }}
          </span>
          <span v-else-if="audioUrlStatus === 'error'" style="color: #f56c6c;">
            ✗ {{ audioUrlErrorMsg }}
          </span>
        </div>
        <div style="margin-top: 2px; font-size: 12px; color: #909399;">
          输入音频文件的直接下载URL，系统会自动检测可访问性并读取音频时长
        </div>
      </el-form-item>
      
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
            即 {{ formatDuration(formData.courseDuration) }}
          </span>
          <span v-else-if="formData.courseType === 'AUDIO' || formData.courseType === 'VIDEO'" class="text-gray-400 text-xs">
            上传{{ formData.courseType === 'AUDIO' ? '音频' : '视频' }}后自动计算
          </span>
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

// 音频URL检测相关状态
const audioUrlInput = ref('')
const audioUrlDetecting = ref(false)
const audioUrlStatus = ref<'loading' | 'success' | 'error' | ''>('')
const audioUrlErrorMsg = ref('')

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
  content: ''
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
      formData.value = data
      // 编辑时，如果已有音频文件URL，回填到URL输入框
      if (data.audioFile && data.courseType === 'AUDIO') {
        // 判断是否是http(s)开头的URL（而非上传的相对路径）
        if (data.audioFile.startsWith('http://') || data.audioFile.startsWith('https://')) {
          audioUrlInput.value = data.audioFile
          audioUrlStatus.value = 'success'
        }
      }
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
    content: ''
  }
  // 重置音频URL相关状态
  audioUrlInput.value = ''
  audioUrlStatus.value = ''
  audioUrlErrorMsg.value = ''
  audioUrlDetecting.value = false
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

// 处理音频文件变更，自动计算时长 - 已移除，改用 watch 监听

// 检测音频URL是否可访问，并自动读取时长
const handleDetectAudioUrl = async () => {
  const url = audioUrlInput.value?.trim()
  if (!url) return

  // 基本URL格式校验
  try {
    new URL(url)
  } catch {
    audioUrlStatus.value = 'error'
    audioUrlErrorMsg.value = '请输入有效的URL地址'
    return
  }

  audioUrlDetecting.value = true
  audioUrlStatus.value = 'loading'
  audioUrlErrorMsg.value = ''

  try {
    // 使用 Audio 元素加载并读取时长
    // 注意：不设置 crossOrigin，因为读取 duration 元数据不需要 CORS，
    // 设置 crossOrigin 反而会导致不支持 CORS 的远程服务器直接报错
    const audio = new Audio()
    audio.preload = 'metadata'

    await new Promise<void>((resolve, reject) => {
      // 超时处理（15秒）
      const timeout = setTimeout(() => {
        audio.src = ''
        reject(new Error('TIMEOUT'))
      }, 15000)

      audio.onloadedmetadata = () => {
        clearTimeout(timeout)
        resolve()
      }
      audio.onerror = () => {
        clearTimeout(timeout)
        reject(new Error('LOAD_ERROR'))
      }
      audio.src = url
    })

    const duration = audio.duration
    if (!duration || !isFinite(duration) || duration <= 0) {
      throw new Error('INVALID_DURATION')
    }

    const durationSeconds = Math.ceil(duration)
    formData.value.courseDuration = durationSeconds
    // 同时将URL填入audioFile字段，以便保存到后端
    formData.value.audioFile = url
    audioUrlStatus.value = 'success'
  } catch (e: any) {
    audioUrlStatus.value = 'error'
    if (e?.message === 'TIMEOUT') {
      audioUrlErrorMsg.value = '检测超时（15秒），请检查URL是否正确或网络是否畅通'
    } else if (e?.message === 'INVALID_DURATION') {
      audioUrlErrorMsg.value = '无法读取音频时长，请确认该URL指向的是有效音频文件'
    } else {
      audioUrlErrorMsg.value = '无法访问该URL，请检查地址是否正确或是否存在跨域限制'
    }
  } finally {
    audioUrlDetecting.value = false
  }
}

// 格式化时长显示：智能换算，不显示0单位
const formatDuration = (seconds: number): string => {
  if (!seconds || seconds <= 0) return ''
  
  const hours = Math.floor(seconds / 3600)
  const minutes = Math.floor((seconds % 3600) / 60)
  const secs = seconds % 60
  
  const parts: string[] = []
  if (hours > 0) parts.push(`${hours}小时`)
  if (minutes > 0) parts.push(`${minutes}分`)
  if (secs > 0) parts.push(`${secs}秒`)
  
  return parts.join('')
}

// 计算音频时长（存秒）
const calculateAudioDuration = (url: string) => {
  const audio = new Audio()
  audio.src = url
  audio.onloadedmetadata = () => {
    const durationInSeconds = Math.ceil(audio.duration)
    formData.value.courseDuration = durationInSeconds
  }
  audio.onerror = () => {
    console.error('音频文件加载失败，无法计算时长')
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

// 监听音频文件URL变化，自动计算时长
watch(
  () => formData.value.audioFile,
  (newVal) => {
    if (newVal && formData.value.courseType === 'AUDIO') {
      calculateAudioDuration(newVal)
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
    // 切换课程类型时重置音频URL状态
    if (newType !== 'AUDIO') {
      audioUrlInput.value = ''
      audioUrlStatus.value = ''
      audioUrlErrorMsg.value = ''
    }
  }
)

// 监听音频URL输入框清空
watch(audioUrlInput, (newVal) => {
  if (!newVal) {
    audioUrlStatus.value = ''
    audioUrlErrorMsg.value = ''
  }
})

// 处理富文本中视频时长变化
const handleVideoDurationChange = (duration: number) => {
  if (duration > 0) {
    formData.value.courseDuration = duration
  }
}
</script>
