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
      
      <!-- 2. 课程类型、课程标签 -->
      <el-row :gutter="16">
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
        <el-col :span="12">
          <el-form-item label="课程标签">
            <div style="display: flex; align-items: center; gap: 8px; width: 100%;">
              <el-select
                v-model="formData.courseTagId"
                placeholder="请选择课程标签"
                clearable
                filterable
                style="flex: 1;"
              >
                <el-option
                  v-for="tag in courseTagList"
                  :key="tag.id"
                  :label="tag.name"
                  :value="Number(tag.id)"
                />
              </el-select>
              <el-button type="primary" link @click="openTagManageDialog" :disabled="!formData.trainingId">
                <el-icon style="margin-right: 2px;"><Edit /></el-icon>编辑
              </el-button>
            </div>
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
          <el-form-item label="所属学修" prop="trainingId">
            <el-select
              v-model="formData.trainingId"
              placeholder="请选择学修"
              filterable
              :disabled="trainingLocked"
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
        <el-form-item label="音频来源">
          <el-radio-group v-model="audioSourceMode" @change="onAudioSourceModeChange">
            <el-radio value="upload">本地上传</el-radio>
            <el-radio value="url">网络URL</el-radio>
          </el-radio-group>
        </el-form-item>
        <!-- 本地上传模式 -->
        <el-form-item v-if="audioSourceMode === 'upload'" label="音频文件" prop="audioFile">
          <UploadFile
            v-model="formData.audioFile"
            :limit="1"
            :file-size="512"
            :file-type="['mp3', 'wav', 'aac', 'ogg', 'flac']"
            :before-remove="confirmRemoveAudioFile"
            @upload-start="isAudioUploading = true"
            @upload-end="isAudioUploading = false"
          />
          <div style="margin-top: 2px; font-size: 12px; color: #909399;">
            上传音频后保存时后端自动检测时长
          </div>
        </el-form-item>
        <!-- 网络URL模式 -->
        <el-form-item v-if="audioSourceMode === 'url'" label="音频URL地址">
          <div style="display: flex; align-items: flex-start; gap: 8px; width: 100%;">
            <el-input
              v-model="audioUrlInput"
              placeholder="请输入音频文件URL地址，如 https://example.com/audio.mp3"
              clearable
              style="flex: 1;"
              @blur="audioUrlInput && !audioUrlDetecting && handleDetectAudioUrl()"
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
            <span v-if="audioUrlStatus === 'success'" style="color: #67c23a;">
              ✓ 音频URL有效，时长：{{ formatDuration(formData.courseDuration || 0) }}
            </span>
            <span v-else-if="audioUrlStatus === 'error'" style="color: #f56c6c;">
              ✗ {{ audioUrlErrorMsg }}
            </span>
            <span v-else-if="audioUrlStatus === 'cancelled'" style="color: #e6a23c;">
              ⚠ 取消检测，请手动输入时长
            </span>
          </div>
          <div style="margin-top: 2px; font-size: 12px; color: #909399;">
            输入音频文件的直接下载URL，系统会自动检测可访问性并读取音频时长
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
            即 {{ formatDuration(formData.courseDuration) }}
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

      <!-- 5.3 讲义内容类型（仅讲义类型显示） -->
      <el-form-item v-if="formData.courseType === 'LECTURE'" label="讲义内容">
        <el-radio-group v-model="formData.lectureContentType" @change="onLectureContentTypeChange">
          <el-radio value="RICH_TEXT">图文内容</el-radio>
          <el-radio value="ATTACHMENT">上传附件</el-radio>
        </el-radio-group>
      </el-form-item>

      <!-- 5.4 讲义附件上传（仅讲义类型且选择附件模式时显示） -->
      <el-form-item v-if="formData.courseType === 'LECTURE' && formData.lectureContentType === 'ATTACHMENT'" label="讲义附件">
        <div style="width: 100%;">
          <el-upload
            ref="lectureUploadRef"
            :auto-upload="false"
            :limit="1"
            accept=".doc,.docx,.ppt,.pptx,.pdf"
            :on-change="handleLectureFileChange"
            :on-remove="handleLectureFileRemove"
            :on-preview="handleLectureFilePreview"
            :file-list="lectureFileList"
          >
            <el-button type="primary" :loading="lectureUploading">
              <el-icon style="margin-right: 4px;"><UploadFilled /></el-icon>选择文件
            </el-button>
            <template #tip>
              <div style="margin-top: 4px; font-size: 12px; color: #909399;">
                支持 Word(.doc/.docx)、PPT(.ppt/.pptx)、PDF 格式，上传后自动转为 PDF 存储
              </div>
            </template>
          </el-upload>
          <div v-if="lectureUploadStatus" style="margin-top: 4px; font-size: 12px;">
            <span v-if="lectureUploadStatus === 'success'" style="color: #67c23a;">
              ✓ 已转换并上传成功（{{ formData.attachmentName }}）
            </span>
            <span v-else-if="lectureUploadStatus === 'error'" style="color: #f56c6c;">
              ✗ {{ lectureUploadError }}
            </span>
            <span v-else-if="lectureUploadStatus === 'uploading'" style="color: #409eff;">
              ⏳ 正在转换并上传中，请稍候...
            </span>
          </div>
        </div>
      </el-form-item>
      
      <!-- 6. 图文内容/音频描述/讲义图文 -->
      <el-form-item
        v-if="formData.courseType !== 'LECTURE' || formData.lectureContentType === 'RICH_TEXT'"
        :label="formData.courseType === 'AUDIO' ? '音频描述' : '图文内容'"
        prop="content"
      >
        <Editor
          :key="currentEditorId"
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

  <!-- 音频上传中弹层（不可关闭） -->
  <el-dialog v-model="isAudioUploading" title="" width="320px" :close-on-click-modal="false" :show-close="false" align-center>
    <div style="text-align: center; padding: 20px 0;">
      <el-icon class="is-loading" :size="40" color="#409EFF"><Loading /></el-icon>
      <p style="margin-top: 16px; font-size: 16px; color: #303133;">正在上传中...</p>
      <p style="margin-top: 8px; font-size: 13px; color: #909399;">请稍候，上传完成后自动关闭</p>
    </div>
  </el-dialog>

  <!-- 网络音频时长检测弹窗 -->
  <el-dialog v-model="detectDialogVisible" title="检测音频时长" width="360px" :close-on-click-modal="false" :show-close="false" align-center>
    <div style="text-align: center; padding: 20px 0;">
      <el-icon class="is-loading" :size="40" color="#409EFF"><Loading /></el-icon>
      <p style="margin-top: 16px; font-size: 16px; color: #303133;">正在下载并检测网络音频时长...</p>
      <p style="margin-top: 8px; font-size: 13px; color: #909399;">大文件可能需要较长时间，请耐心等待</p>
    </div>
    <template #footer>
      <el-button @click="handleCancelDetect">取 消</el-button>
    </template>
  </el-dialog>

  <!-- 课程标签管理弹层 -->
  <el-dialog v-model="tagManageDialogVisible" title="管理课程标签" width="500px" align-center>
    <div style="margin-bottom: 12px; display: flex; gap: 8px; align-items: center;">
      <el-input v-model="tagFormData.name" placeholder="标签名称" style="flex: 1;" maxlength="50" />
      <el-input-number v-model="tagFormData.sort" :min="0" :max="9999" placeholder="排序" style="width: 120px;" controls-position="right" />
      <el-button type="primary" :loading="tagFormLoading" @click="handleSaveTag">
        {{ tagFormData.id ? '更新' : '新增' }}
      </el-button>
      <el-button v-if="tagFormData.id" @click="handleAddTag">取消编辑</el-button>
    </div>
    <el-table :data="tagManageList" size="small" max-height="300">
      <el-table-column prop="name" label="标签名称" />
      <el-table-column prop="sort" label="排序" width="80" align="center" />
      <el-table-column label="操作" width="140" align="center">
        <template #default="{ row }">
          <el-button type="primary" link size="small" @click="handleEditTag(row)">编辑</el-button>
          <el-button type="danger" link size="small" @click="handleDeleteTag(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div v-if="tagManageList.length === 0" style="text-align: center; color: #909399; padding: 20px 0;">
      暂无标签，请新增
    </div>
  </el-dialog>
</template>

<script lang="ts" setup>
import { CourseApi, CourseVO } from '@/api/fabaosi/course'
import { CourseTagApi, CourseTagVO } from '@/api/fabaosi/course-tag'
import { TrainingApi } from '@/api/fabaosi/training'
import { Editor } from '@/components/Editor'
import { UploadImgCrop } from '@/components/UploadFile'
import { DICT_TYPE, getStrDictOptions } from '@/utils/dict'
import { Loading, Edit, UploadFilled } from '@element-plus/icons-vue'
import { ElMessageBox } from 'element-plus'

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

// 课程标签相关
const courseTagList = ref<CourseTagVO[]>([])
// 学修班是否锁定（从列表页传入时不可修改）
const trainingLocked = ref(false)
const tagManageDialogVisible = ref(false)
const tagManageList = ref<CourseTagVO[]>([])
const tagFormRef = ref()
const tagFormData = ref<{ id?: number; name: string; sort: number }>({ name: '', sort: 0 })
const tagFormLoading = ref(false)

// 标记是否正在初始化加载表单数据，用于跳过 watch 中的自动计算
const isInitializing = ref(false)

// 编辑时保存原始音频文件路径，防止提交时意外清空
const originalAudioFile = ref('')
// 编辑时保存原始讲义附件信息，防止提交时意外清空
const originalAttachmentFile = ref('')
const originalAttachmentName = ref('')
const originalLectureContentType = ref('')

// 音频上传中状态（用于显示上传中弹层）
const isAudioUploading = ref(false)

// 音频来源模式：upload=本地上传, url=网络URL
const audioSourceMode = ref<'upload' | 'url'>('upload')
// 音频URL检测相关状态
const audioUrlInput = ref('')
const audioUrlDetecting = ref(false)
const audioUrlStatus = ref<'success' | 'error' | 'cancelled' | ''>('')
const audioUrlErrorMsg = ref('')
const detectDialogVisible = ref(false)
const detectAbortController = ref<AbortController | null>(null)

const courseTypeDicts = getStrDictOptions(DICT_TYPE.FABAOSI_COURSE_TYPE)

// 讲义附件上传相关
const lectureUploadRef = ref()
const lectureFileList = ref<any[]>([])
const lectureUploading = ref(false)
const lectureUploadStatus = ref<'success' | 'error' | 'uploading' | ''>('')
const lectureUploadError = ref('')
// 标记用户是否手动切换了讲义内容类型（区分API未返回字段导致的默认值 vs 用户主动切换）
const lectureContentTypeManuallyChanged = ref(false)

/** 将秒数格式化为 x小时x分x秒 */
const formatDuration = (seconds: number): string => {
  if (!seconds || seconds <= 0) return '0秒'
  const h = Math.floor(seconds / 3600)
  const m = Math.floor((seconds % 3600) / 60)
  const s = seconds % 60
  let result = ''
  if (h > 0) result += h + '小时'
  if (m > 0) result += m + '分'
  if (s > 0 || result === '') result += s + '秒'
  return result
}

/**
 * 规范化音频URL：
 * - 去除前端开发地址前缀（localhost:3000、127.0.0.1等）
 * - 修复双斜杠 // → /
 * - 本地上传文件只保留相对路径（/admin-api/infra/file/...）
 * - 外部URL保持不变
 */
const normalizeAudioUrl = (url: string): string => {
  if (!url) return url
  // 匹配本地地址前缀：localhost、127.0.0.1、以及生产域名 adm.fabaosi.cn
  const localPrefixRegex = /^https?:\/\/(localhost|127\.0\.0\.1|adm\.fabaosi\.cn)(:\d+)?/i
  if (localPrefixRegex.test(url)) {
    // 提取 /admin-api 或 /dev-api 开头的相对路径
    const match = url.match(/(\/(?:admin-api|dev-api)\/.*)$/)
    if (match) {
      return match[1].replace(/\/+/g, '/')
    }
    return url.replace(localPrefixRegex, '').replace(/\/+/g, '/')
  }
  // 外部URL：只修复路径中的双斜杠，保留协议头的 ://
  return url.replace(/(:\/\/)/, '___').replace(/\/+/g, '/').replace(/___/, '://')
}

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
  sortOrder: 0,
  lectureContentType: 'RICH_TEXT',
  attachmentFile: '',
  attachmentName: ''
})

const formRules = reactive({
  title: [{ required: true, message: '标题不能为空', trigger: 'blur' }],
  courseType: [{ required: true, message: '课程类型不能为空', trigger: 'change' }],
  trainingId: [{ required: true, message: '所属学修不能为空', trigger: 'change' }]
})

const loadTrainingList = async () => {
  try {
    const data = await TrainingApi.getTrainingPage({ pageNo: 1, pageSize: 200 })
    trainingList.value = data.list || []
  } catch (error) {
    console.error('加载学修班列表失败:', error)
  }
}

/** 获取指定学修班课程的下一个排序值（最大值 + 1） */
const fetchDefaultSortOrder = async (trainingId: number | undefined): Promise<number> => {
  if (!trainingId) return 0
  try {
    const data = await CourseApi.getCoursePage({ trainingId, pageNo: 1, pageSize: 200 })
    const list = data.list || []
    if (list.length === 0) return 0
    const maxSort = Math.max(...list.map((c: CourseVO) => c.sortOrder || 0))
    return maxSort + 1
  } catch {
    return 0
  }
}

const open = async (type: string, id?: number, defaultTrainingId?: number) => {
  dialogVisible.value = true
  dialogTitle.value = t('action.' + type)
  formType.value = type
  // 生成新的 editor-id，确保每次打开都是新的编辑器实例
  currentEditorId.value = 'course-content-' + Date.now()
  // 重置学修班锁定状态
  trainingLocked.value = false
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
      // 规范化音频URL：修复旧数据中的localhost前缀和双斜杠
      if (data.audioFile) {
        data.audioFile = normalizeAudioUrl(data.audioFile)
      }
      formData.value = data
      // 编辑时锁定学修班，不允许修改（从列表中传入）
      trainingLocked.value = true
      // 保存原始音频文件路径，用于提交时恢复（防止 UploadFile 组件意外清空）
      originalAudioFile.value = data.audioFile || ''
      // 保存原始讲义附件信息，用于提交时恢复
      originalAttachmentFile.value = data.attachmentFile || ''
      originalAttachmentName.value = data.attachmentName || ''
      originalLectureContentType.value = data.lectureContentType || 'RICH_TEXT'
      // 重置讲义内容类型手动切换标记（编辑模式下，以API返回的数据为准）
      lectureContentTypeManuallyChanged.value = false
      // 恢复讲义附件相关状态
      if (!formData.value.lectureContentType) {
        formData.value.lectureContentType = 'RICH_TEXT'
      }
      if (formData.value.attachmentFile) {
        const attachUrl = formData.value.attachmentFile.startsWith('http')
          ? formData.value.attachmentFile
          : (import.meta.env.VITE_BASE_URL || '') + (import.meta.env.VITE_API_URL || '/admin-api') + formData.value.attachmentFile
        lectureFileList.value = [{ name: formData.value.attachmentName || '附件', url: attachUrl }]
        lectureUploadStatus.value = 'success'
      } else {
        lectureFileList.value = []
        lectureUploadStatus.value = ''
      }
      // 编辑时，先重置音频来源模式为默认值（本地上传）
      audioSourceMode.value = 'upload'
      audioUrlInput.value = ''
      audioUrlStatus.value = ''
      audioUrlErrorMsg.value = ''
      // 判断音频来源模式：如果是 http(s) 开头的外部URL，切换到网络URL模式；相对路径为本地上传
      if (data.audioFile && data.courseType === 'AUDIO') {
        if (data.audioFile.startsWith('http://') || data.audioFile.startsWith('https://')) {
          audioSourceMode.value = 'url'
          audioUrlInput.value = data.audioFile
          audioUrlStatus.value = 'success'
        }
      }
      // 清理脏数据：如果 courseDuration 为 Infinity、NaN 或异常大值，重置为 undefined 让用户重新填写
      if (data.courseDuration != null && (!isFinite(data.courseDuration) || data.courseDuration <= 0 || data.courseDuration >= 999999)) {
        formData.value.courseDuration = undefined
      }
      isInitializing.value = false
      // 加载当前班级的标签列表，加载完成后恢复选中的标签
      if (data.trainingId) {
        const expectedTagId = data.courseTagId
        await loadCourseTags(data.trainingId)
        if (expectedTagId) {
          formData.value.courseTagId = expectedTagId
        }
      }
    } finally {
      formLoading.value = false
    }
  } else {
    // 新增：重置表单并设置默认值
    // 如果传入了学修班ID，锁定学修班选择器
    if (defaultTrainingId) {
      trainingLocked.value = true
    }
    // 设置初始化标志，阻止 watch 在 resetForm 设置 trainingId 时触发 fetchDefaultSortOrder
    isInitializing.value = true
    resetForm()
    // 如果传入了学修班ID，覆盖默认值
    if (defaultTrainingId) {
      formData.value.trainingId = defaultTrainingId
    }
    isInitializing.value = false
    // 加载该学修班的标签
    if (formData.value.trainingId) {
      await loadCourseTags(formData.value.trainingId)
    }
    // 自动填充排序值：当前学修班课程最大值 + 1
    if (formData.value.trainingId) {
      formData.value.sortOrder = await fetchDefaultSortOrder(formData.value.trainingId)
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
    // 修复bug：编辑时如果 audioFile 被意外清空，恢复原始值（仅在未切换音频模式时）
    if (formType.value === 'update' && !formData.value.audioFile && originalAudioFile.value && audioSourceMode.value === 'upload') {
      formData.value.audioFile = originalAudioFile.value
    }
    // 修复bug：编辑时如果讲义附件被意外清空，恢复原始值
    // 仅在用户没有手动切换讲义内容类型时生效（防止API未返回字段导致默认值覆盖原始数据）
    if (formType.value === 'update' && !lectureContentTypeManuallyChanged.value
        && originalAttachmentFile.value && !formData.value.attachmentFile) {
      formData.value.attachmentFile = originalAttachmentFile.value
      formData.value.attachmentName = originalAttachmentName.value
      formData.value.lectureContentType = originalLectureContentType.value
    }
    // 规范化音频URL：去除localhost前缀、修复双斜杠
    if (formData.value.audioFile) {
      formData.value.audioFile = normalizeAudioUrl(formData.value.audioFile)
    }
    // 规范化讲义附件URL：与音频URL相同的处理逻辑
    if (formData.value.attachmentFile) {
      formData.value.attachmentFile = normalizeAudioUrl(formData.value.attachmentFile)
    }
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
    sortOrder: 0,
    courseTagId: undefined,
    lectureContentType: 'RICH_TEXT',
    attachmentFile: '',
    attachmentName: ''
  }
  formRef.value?.resetFields()
  
  // 重置音频URL相关状态
  audioSourceMode.value = 'upload'
  audioUrlInput.value = ''
  audioUrlStatus.value = ''
  audioUrlErrorMsg.value = ''
  audioUrlDetecting.value = false
  detectDialogVisible.value = false
  detectAbortController.value = null
  originalAudioFile.value = ''
  originalAttachmentFile.value = ''
  originalAttachmentName.value = ''
  originalLectureContentType.value = ''
  lectureContentTypeManuallyChanged.value = false

  // 重置讲义附件相关状态
  lectureFileList.value = []
  lectureUploadStatus.value = ''
  lectureUploadError.value = ''
  lectureUploading.value = false

  // 重置课程标签（不清空 allCourseTags，避免重新加载）
  formData.value.courseTagId = undefined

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

// 切换音频来源模式
const onAudioSourceModeChange = () => {
  // 用户主动切换模式，清除原始音频路径，不再自动恢复
  originalAudioFile.value = ''
  if (audioSourceMode.value === 'url') {
    // 切换到网络URL模式：清空本地上传的文件路径
    formData.value.audioFile = ''
  } else {
    // 切换到本地上传模式：清空URL相关状态
    audioUrlInput.value = ''
    audioUrlStatus.value = ''
    audioUrlErrorMsg.value = ''
    formData.value.audioFile = ''
    formData.value.courseDuration = undefined
  }
}

// 检测音频URL是否可访问，并自动读取时长（使用后端ffprobe）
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
  audioUrlStatus.value = ''
  audioUrlErrorMsg.value = ''
  detectDialogVisible.value = true

  const controller = new AbortController()
  detectAbortController.value = controller

  try {
    // 调用后端 ffprobe 检测时长
    const duration = await CourseApi.detectAudioDuration(url, controller.signal)
    if (duration && duration > 0) {
      formData.value.courseDuration = duration
      // 同时将URL填入audioFile字段，以便保存到后端
      formData.value.audioFile = url
      audioUrlStatus.value = 'success'
    } else {
      audioUrlStatus.value = 'error'
      audioUrlErrorMsg.value = '无法识别音频时长，请手动输入'
    }
  } catch (e: any) {
    if (e?.code === 'ERR_CANCELED' || e?.name === 'CanceledError') {
      audioUrlStatus.value = 'cancelled'
    } else {
      audioUrlStatus.value = 'error'
      audioUrlErrorMsg.value = '无法访问该URL或检测失败，请检查地址是否正确、网络是否畅通'
    }
  } finally {
    audioUrlDetecting.value = false
    detectDialogVisible.value = false
    detectAbortController.value = null
  }
}

// 取消音频时长检测
const handleCancelDetect = () => {
  if (detectAbortController.value) {
    detectAbortController.value.abort()
  }
}

// 监听音频文件变化，调用后端 ffprobe 检测时长（仅本地上传模式）
watch(
  () => formData.value.audioFile,
  async (newVal, oldVal) => {
    if (isInitializing.value) {
      return
    }

    // 如果音频文件被清空，仅清空前端时长字段，不删除服务器文件
    // 服务器文件由管理员手动管理，避免误删
    if (!newVal && oldVal) {
      formData.value.courseDuration = undefined
      return
    }

    if (newVal && formData.value.courseType === 'AUDIO' && audioSourceMode.value === 'upload') {
      try {
        const duration = await CourseApi.detectAudioDuration(newVal)
        if (duration && duration > 0) {
          formData.value.courseDuration = duration
        }
      } catch (e) {
        console.error('[CourseForm] detectAudioDuration失败:', e)
        // 检测失败不影响保存，后端保存时会再次尝试
      }
    }
  }
)

/** 手动删除音频文件确认：弹确认框 → 确认后删除服务器文件 */
const confirmRemoveAudioFile = async (file: any): Promise<boolean> => {
  try {
    await ElMessageBox.confirm(
      '确认删除该音频文件？删除后服务器上的文件也会被删除，不可恢复！',
      '删除确认',
      {
        confirmButtonText: '确认删除',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
  } catch {
    return false // 用户点击取消，不删除
  }
  // 用户确认删除，调用后端删除服务器文件
  const fileUrl = file.url || file.response?.data
  if (fileUrl && (fileUrl.startsWith('/admin-api/') || fileUrl.startsWith('/dev-api/'))) {
    try {
      await CourseApi.deleteAudioFile(fileUrl)
    } catch (e) {
      console.warn('[CourseForm] 删除音频文件失败:', e)
    }
  }
  formData.value.courseDuration = undefined
  return true // 允许组件继续移除文件项
}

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

// 处理讲义内容类型切换
const onLectureContentTypeChange = () => {
  // 标记用户手动切换了讲义内容类型
  lectureContentTypeManuallyChanged.value = true
  if (formData.value.lectureContentType === 'RICH_TEXT') {
    // 切换到图文模式，清空附件
    formData.value.attachmentFile = ''
    formData.value.attachmentName = ''
    lectureFileList.value = []
    lectureUploadStatus.value = ''
  }
}

// 处理讲义附件文件选择
const handleLectureFileChange = async (uploadFile: any) => {
  const file = uploadFile.raw
  if (!file) return
  // 校验文件格式
  const name = file.name?.toLowerCase() || ''
  if (!name.endsWith('.doc') && !name.endsWith('.docx')
      && !name.endsWith('.ppt') && !name.endsWith('.pptx')
      && !name.endsWith('.pdf')) {
    message.error('仅支持 Word(.doc/.docx)、PPT(.ppt/.pptx)、PDF 格式')
    lectureFileList.value = []
    return
  }
  lectureUploading.value = true
  lectureUploadStatus.value = 'uploading'
  lectureUploadError.value = ''
  try {
    const result: any = await CourseApi.uploadLectureAttachment(file)
    // upload 返回的是完整 CommonResult，需通过 .data 访问
    const resultData = result.data || result
    const rawUrl = resultData.url || ''
    const pdfUrl = rawUrl.startsWith('http') ? rawUrl : (import.meta.env.VITE_BASE_URL || '') + (import.meta.env.VITE_API_URL || '/admin-api') + rawUrl
    formData.value.attachmentFile = pdfUrl
    formData.value.attachmentName = resultData.name || file.name
    lectureUploadStatus.value = 'success'
    lectureFileList.value = [{ name: file.name, url: pdfUrl }]
  } catch (e: any) {
    lectureUploadStatus.value = 'error'
    lectureUploadError.value = e?.message || '上传失败'
    lectureFileList.value = []
  } finally {
    lectureUploading.value = false
  }
}

// 预览讲义附件（在新标签页打开）
const handleLectureFilePreview = (file: any) => {
  const url = file.url || formData.value.attachmentFile
  if (url) {
    window.open(url, '_blank')
  }
}

// 处理讲义附件文件移除
const handleLectureFileRemove = () => {
  formData.value.attachmentFile = ''
  formData.value.attachmentName = ''
  lectureFileList.value = []
  lectureUploadStatus.value = ''
  lectureUploadError.value = ''
}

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

// 监听学修班变化，新增时自动更新排序值
watch(
  () => formData.value.trainingId,
  async (newTrainingId) => {
    // 仅新增模式下，切换学修班时自动更新排序值
    if (formType.value === 'create' && newTrainingId && !isInitializing.value) {
      formData.value.sortOrder = await fetchDefaultSortOrder(newTrainingId)
    }
  }
)

// 处理富文本中视频时长变化
const handleVideoDurationChange = (duration: number) => {
  if (duration > 0) {
    formData.value.courseDuration = duration
  }
}

// ========== 课程标签管理 ==========

// 加载当前学修班的标签列表
const loadCourseTags = async (trainingId: number | undefined) => {
  if (!trainingId) {
    courseTagList.value = []
    return
  }
  try {
    courseTagList.value = await CourseTagApi.getCourseTagList(trainingId)
  } catch (e) {
    courseTagList.value = []
  }
}

// 监听学修班变化，重新加载标签并清空已选
watch(
  () => formData.value.trainingId,
  (newTrainingId) => {
    // 初始化期间（编辑加载数据时），不清空已选标签
    if (!isInitializing.value) {
      formData.value.courseTagId = undefined
    }
    if (newTrainingId) {
      loadCourseTags(newTrainingId)
    } else {
      courseTagList.value = []
    }
  }
)

// 打开标签管理弹层
const openTagManageDialog = async () => {
  if (!formData.value.trainingId) {
    message.warning('请先选择学修班')
    return
  }
  tagManageDialogVisible.value = true
  await loadTagManageList()
}

// 加载标签管理列表
const loadTagManageList = async () => {
  try {
    tagManageList.value = await CourseTagApi.getCourseTagList(formData.value.trainingId!)
  } catch (e) {
    tagManageList.value = []
  }
}

// 新增标签
const handleAddTag = () => {
  tagFormData.value = { name: '', sort: 0 }
  tagFormRef.value?.resetFields()
}

// 编辑标签
const handleEditTag = (tag: CourseTagVO) => {
  tagFormData.value = { id: tag.id, name: tag.name, sort: tag.sort || 0 }
}

// 保存标签（新增或编辑）
const handleSaveTag = async () => {
  if (!tagFormData.value.name || !tagFormData.value.name.trim()) {
    message.warning('请输入标签名称')
    return
  }
  tagFormLoading.value = true
  try {
    const data: CourseTagVO = {
      trainingId: formData.value.trainingId!,
      name: tagFormData.value.name.trim(),
      sort: tagFormData.value.sort || 0
    }
    if (tagFormData.value.id) {
      data.id = tagFormData.value.id
      await CourseTagApi.updateCourseTag(data)
      message.success('标签更新成功')
    } else {
      await CourseTagApi.createCourseTag(data)
      message.success('标签创建成功')
    }
    tagFormData.value = { name: '', sort: 0 }
    await loadTagManageList()
    // 同步刷新标签下拉列表
    await loadCourseTags(formData.value.trainingId!)
  } catch (e) {
    // 错误已由全局拦截器处理
  } finally {
    tagFormLoading.value = false
  }
}

// 删除标签
const handleDeleteTag = async (id: number) => {
  try {
    await message.confirm('确定删除该标签？')
    await CourseTagApi.deleteCourseTag(id)
    message.success('标签删除成功')
    // 如果当前课程选中的就是这个标签，清空它
    if (formData.value.courseTagId === id) {
      formData.value.courseTagId = undefined
    }
    await loadTagManageList()
    await loadCourseTags(formData.value.trainingId!)
  } catch (e) {
    // 用户取消或错误已由全局拦截器处理
  }
}
</script>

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
