<script lang="ts" setup>
import { PropType } from 'vue'
import { Editor, Toolbar } from '@wangeditor-next/editor-for-vue'
import { i18nChangeLanguage, IDomEditor, IEditorConfig } from '@wangeditor-next/editor'
import { propTypes } from '@/utils/propTypes'
import { isNumber } from '@/utils/is'
import { ElMessage } from 'element-plus'
import { Loading } from '@element-plus/icons-vue'
import { useLocaleStore } from '@/store/modules/locale'
import { useUpload } from '@/components/UploadFile/src/useUpload'
import merge from 'lodash-es/merge'

defineOptions({ name: 'Editor' })

type InsertFnType = (url: string, alt: string, href: string) => void

const localeStore = useLocaleStore()

const currentLocale = computed(() => localeStore.getCurrentLocale)

i18nChangeLanguage(unref(currentLocale).lang)

const props = defineProps({
  editorId: propTypes.string.def('wangEditor-1'),
  height: propTypes.oneOfType([Number, String]).def('500px'),
  editorConfig: {
    type: Object as PropType<Partial<IEditorConfig>>,
    default: () => undefined
  },
  readonly: propTypes.bool.def(false),
  modelValue: propTypes.string.def(''),
  directory: propTypes.string.def('editor-default')
})

const emit = defineEmits(['change', 'update:modelValue', 'video-duration-change'])

// 使用项目的上传方法，实现逐个文件上传
const { httpRequest: imageHttpRequest } = useUpload(`${props.directory}-image`)
const { httpRequest: videoHttpRequest } = useUpload(`${props.directory}-video`)

// 上传进度弹层相关
const uploadingVisible = ref(false)
const uploadingSeconds = ref(0)
let uploadingTimer: ReturnType<typeof setInterval> | null = null

const startUploading = () => {
  uploadingSeconds.value = 0
  uploadingVisible.value = true
  uploadingTimer = setInterval(() => {
    uploadingSeconds.value++
  }, 1000)
}

const stopUploading = () => {
  uploadingVisible.value = false
  if (uploadingTimer) {
    clearInterval(uploadingTimer)
    uploadingTimer = null
  }
}

// 计算视频时长（秒）
const calculateVideoDuration = (url: string) => {
  const video = document.createElement('video')
  video.preload = 'metadata'
  video.crossOrigin = 'anonymous'
  video.src = url
  video.onloadedmetadata = () => {
    const durationInSeconds = video.duration
    if (durationInSeconds && isFinite(durationInSeconds)) {
      emit('video-duration-change', Math.ceil(durationInSeconds))
    }
  }
  video.onerror = () => {
    console.error('视频文件加载失败，无法计算时长')
  }
}

const uploadingTimeText = computed(() => {
  const mins = Math.floor(uploadingSeconds.value / 60)
  const secs = uploadingSeconds.value % 60
  return mins > 0 ? `${mins}分${secs}秒` : `${secs}秒`
})

// 编辑器实例，必须用 shallowRef
const editorRef = shallowRef<IDomEditor>()

const valueHtml = ref('')

watch(
  () => props.modelValue,
  (val: string) => {
    if (!val) {
      val = ''
    }
    if (val === unref(valueHtml)) return
    valueHtml.value = val
  },
  {
    immediate: true
  }
)

// 监听
watch(
  () => valueHtml.value,
  (val: string) => {
    emit('update:modelValue', val)
  }
)
watch(
  () => props.readonly,
  async (val) => {
    // 特殊：等待 editorRef 渲染完成
    if (!editorRef.value) {
      await nextTick()
    }
    if (val) {
      editorRef.value?.disable()
    } else {
      editorRef.value?.enable()
    }
  }
)

const handleCreated = (editor: IDomEditor) => {
  editorRef.value = editor
}

// 编辑器配置
const editorConfig = computed((): IEditorConfig => {
  return merge(
    {
      placeholder: '请输入内容...',
      readOnly: props.readonly,
      customAlert: (s: string, t: string) => {
        switch (t) {
          case 'success':
            ElMessage.success(s)
            break
          case 'info':
            ElMessage.info(s)
            break
          case 'warning':
            ElMessage.warning(s)
            break
          case 'error':
            ElMessage.error(s)
            break
          default:
            ElMessage.info(s)
            break
        }
      },
      autoFocus: false,
      scroll: true,
      EXTEND_CONF: {
        mentionConfig: {
          showModal: () => {},
          hideModal: () => {}
        }
      },
      MENU_CONF: {
        ['uploadImage']: {
          // 单个文件的最大体积限制，默认为 2M
          maxFileSize: 10 * 1024 * 1024,
          // 最多可上传几个文件，默认为 100
          maxNumberOfFiles: 100,
          // 选择文件时的类型限制，默认为 ['image/*'] 。如不想限制，则设置为 []
          allowedFileTypes: ['image/*'],

          // 使用 customUpload 实现逐个文件上传，复用项目的 httpRequest
          async customUpload(file: File, insertFn: InsertFnType) {
            try {
              const res = await imageHttpRequest({
                file: file as any,
                onProgress: () => {},
                onSuccess: () => {},
                onError: () => {}
              } as any)
              // 兼容前端直连上传和后端上传两种模式的返回格式
              const url = (res as any).data?.data || (res as any).data
              insertFn(url, 'image', url)
            } catch (error: any) {
              ElMessage.error(error.msg || '图片上传失败')
              console.error('Upload error:', error)
            }
          }
        },
        ['uploadVideo']: {
          // 单个文件的最大体积限制，默认为 10M
          maxFileSize: 1024 * 1024 * 1024,
          // 最多可上传几个文件，默认为 100
          maxNumberOfFiles: 10,
          // 选择文件时的类型限制，默认为 ['video/*'] 。如不想限制，则设置为 []
          allowedFileTypes: ['video/*'],

          // 使用 customUpload 实现逐个文件上传，复用项目的 httpRequest
          async customUpload(file: File, insertFn: InsertFnType) {
            startUploading()
            try {
              const res = await videoHttpRequest({
                file: file as any,
                onProgress: () => {},
                onSuccess: () => {},
                onError: () => {}
              } as any)
              // 兼容前端直连上传和后端上传两种模式的返回格式
              const url = (res as any).data?.data || (res as any).data
              insertFn(url, 'mp4', url)
              ElMessage.success('视频上传成功')
              
              // 计算视频时长
              calculateVideoDuration(url)
            } catch (error: any) {
              ElMessage.error(error.msg || '视频上传失败')
              console.error('Upload error:', error)
            } finally {
              stopUploading()
            }
          }
        }
      },
      uploadImgShowBase64: true
    },
    props.editorConfig || {}
  )
})

const editorStyle = computed(() => {
  return {
    height: isNumber(props.height) ? `${props.height}px` : props.height
  }
})

// 回调函数
const handleChange = (editor: IDomEditor) => {
  emit('change', editor)
}

// 组件销毁时，及时销毁编辑器
onBeforeUnmount(() => {
  const editor = unref(editorRef.value)
  stopUploading()
  editor?.destroy()
})

const getEditorRef = async (): Promise<IDomEditor> => {
  await nextTick()
  return unref(editorRef.value) as IDomEditor
}

defineExpose({
  getEditorRef
})
</script>

<template>
  <div class="border-1 border-solid border-[var(--tags-view-border-color)] z-10">
    <!-- 上传进度弹层 -->
    <el-dialog
      v-model="uploadingVisible"
      :show-close="false"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      width="360px"
      center
      :append-to-body="true"
      class="uploading-dialog"
    >
      <div class="uploading-content">
        <el-icon class="uploading-icon is-loading"><Loading /></el-icon>
        <div class="uploading-text">正在上传中...</div>
        <div class="uploading-time">已用时 {{ uploadingTimeText }}，请耐心等待</div>
      </div>
    </el-dialog>

    <!-- 工具栏 -->
    <Toolbar
      :editor="editorRef"
      :editorId="editorId"
      class="border-0 b-b-1 border-solid border-[var(--tags-view-border-color)]"
    />
    <!-- 编辑器 -->
    <Editor
      v-model="valueHtml"
      :defaultConfig="editorConfig"
      :editorId="editorId"
      :style="editorStyle"
      @on-change="handleChange"
      @on-created="handleCreated"
    />
  </div>
</template>

<style src="@wangeditor-next/editor/dist/css/style.css"></style>

<style scoped>
.uploading-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px 0;
}
.uploading-icon {
  font-size: 36px;
  color: var(--el-color-primary);
  margin-bottom: 16px;
}
.uploading-text {
  font-size: 16px;
  font-weight: 500;
  color: var(--el-text-color-primary);
  margin-bottom: 8px;
}
.uploading-time {
  font-size: 13px;
  color: var(--el-text-color-secondary);
}
</style>
