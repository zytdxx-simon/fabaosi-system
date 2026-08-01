<template>
  <div class="upload-crop-box">
    <el-upload
      :accept="fileType.join(',')"
      :before-upload="handleBeforeUpload"
      :show-file-list="false"
      class="upload-crop-trigger"
    >
      <template v-if="modelValue">
        <div class="upload-crop-preview">
          <img :src="getFullImageUrl(modelValue)" class="preview-image" />
          <div class="upload-crop-handle" @click.stop>
            <div v-if="!disabled" class="handle-icon" @click="handleEdit">
              <Icon icon="ep:edit" />
            </div>
            <div class="handle-icon" @click="handlePreview">
              <Icon icon="ep:zoom-in" />
            </div>
            <div v-if="showDelete && !disabled" class="handle-icon" @click="handleDelete">
              <Icon icon="ep:delete" />
            </div>
          </div>
        </div>
      </template>
      <template v-else>
        <div class="upload-crop-empty" :style="{ height: height, width: width }">
          <Icon icon="ep:plus" :size="24" />
          <span class="upload-tip">点击上传封面</span>
        </div>
      </template>
    </el-upload>
    <div class="el-upload__tip" v-if="tip">{{ tip }}</div>

    <!-- 裁剪弹窗 -->
    <el-dialog v-model="cropVisible" title="裁剪封面图片" width="700px" :close-on-click-modal="false">
      <div class="crop-container">
        <div class="crop-area">
          <img v-if="cropSrc" :src="cropSrc" ref="cropImgRef" class="crop-img" />
        </div>
        <div class="crop-toolbar">
          <el-upload :before-upload="handleReUpload" :fileList="[]" accept="image/*">
            <el-button size="small" type="primary">重新选择</el-button>
          </el-upload>
          <el-space>
            <el-button :disabled="!cropSrc" size="small" @click="handleRotate(-90)">
              <Icon icon="ep:refresh-left" />
            </el-button>
            <el-button :disabled="!cropSrc" size="small" @click="handleRotate(90)">
              <Icon icon="ep:refresh-right" />
            </el-button>
          </el-space>
        </div>
      </div>
      <template #footer>
        <el-button @click="cropVisible = false">取消</el-button>
        <el-button type="primary" :loading="uploading" @click="handleConfirmCrop">确认裁剪并上传</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script lang="ts" setup>
import { ref, nextTick, onBeforeUnmount } from 'vue'
import Cropper from 'cropperjs'
import 'cropperjs/dist/cropper.css'
import { createImageViewer } from '@/components/ImageViewer'
import { propTypes } from '@/utils/propTypes'
import * as FileApi from '@/api/infra/file'

/**
 * 获取完整的图片URL
 */
const getFullImageUrl = (url: string): string => {
  if (!url) return ''
  if (url.startsWith('http://') || url.startsWith('https://')) {
    return url
  }
  return import.meta.env.VITE_BASE_URL + url
}

defineOptions({ name: 'UploadImgCrop' })

const props = defineProps({
  modelValue: propTypes.string.def(''),
  disabled: propTypes.bool.def(false),
  fileSize: propTypes.number.def(10), // 默认10M
  fileType: propTypes.array.def(['image/jpeg', 'image/png', 'image/gif', 'image/webp']),
  height: propTypes.string.def('200px'), // 预览区高度
  width: propTypes.string.def('100%'), // 预览区宽度
  aspectRatio: propTypes.number.def(16 / 9), // 裁剪比例，默认16:9
  showDelete: propTypes.bool.def(true),
  tip: propTypes.string.def('建议尺寸比例 16:9，支持 JPG/PNG 格式')
})

const emit = defineEmits(['update:modelValue'])

const cropVisible = ref(false)
const cropSrc = ref('')
const cropImgRef = ref<HTMLImageElement | null>(null)
const uploading = ref(false)
let cropperInstance: Cropper | null = null
let currentFile: File | null = null

// 打开裁剪弹窗
const handleBeforeUpload = (file: File) => {
  // 校验文件类型
  const isImage = props.fileType.includes(file.type)
  if (!isImage) {
    ElMessage.error(`仅支持 ${props.fileType.map((type) => type.split('/')[1]).join('/')} 格式`)
    return false
  }
  // 校验文件大小
  const isLtSize = file.size / 1024 / 1024 < props.fileSize
  if (!isLtSize) {
    ElMessage.error(`图片大小不能超过 ${props.fileSize}MB`)
    return false
  }

  currentFile = file
  const reader = new FileReader()
  reader.readAsDataURL(file)
  reader.onload = (e) => {
    cropSrc.value = (e.target?.result as string) ?? ''
    cropVisible.value = true
    nextTick(() => {
      initCropper()
    })
  }
  return false
}

// 初始化裁剪器
const initCropper = () => {
  if (cropperInstance) {
    cropperInstance.destroy()
    cropperInstance = null
  }
  if (!cropImgRef.value) return

  cropperInstance = new Cropper(cropImgRef.value, {
    aspectRatio: props.aspectRatio,
    viewMode: 1,
    dragMode: 'move',
    autoCropArea: 0.8,
    responsive: true,
    restore: false,
    guides: true,
    center: true,
    highlight: false,
    cropBoxMovable: true,
    cropBoxResizable: true,
    toggleDragModeOnDblclick: false
  })
}

// 旋转
const handleRotate = (deg: number) => {
  cropperInstance?.rotate(deg)
}

// 重新选择文件
const handleReUpload = (file: File) => {
  const reader = new FileReader()
  reader.readAsDataURL(file)
  reader.onload = (e) => {
    cropSrc.value = (e.target?.result as string) ?? ''
    currentFile = file
    nextTick(() => {
      initCropper()
    })
  }
  return false
}

// 确认裁剪并上传
const handleConfirmCrop = async () => {
  if (!cropperInstance) return

  uploading.value = true
  try {
    // 获取裁剪后的canvas
    const canvas = cropperInstance.getCroppedCanvas({
      maxWidth: 1920,
      maxHeight: 1080,
      imageSmoothingQuality: 'high'
    })

    // 转为Blob
    const blob = await new Promise<Blob>((resolve) => {
      canvas.toBlob(
        (b) => resolve(b!),
        currentFile?.type || 'image/jpeg',
        0.9
      )
    })

    // 构造File对象
    const croppedFile = new File([blob], currentFile?.name || 'cover.jpg', {
      type: currentFile?.type || 'image/jpeg'
    })

    // 调用文件上传API
    const res = await FileApi.updateFile({ file: croppedFile })
    if (res.code === 0) {
      emit('update:modelValue', res.data)
      cropVisible.value = false
    } else {
      ElMessage.error('上传失败')
    }
  } catch (error) {
    console.error('裁剪上传失败:', error)
    ElMessage.error('裁剪上传失败')
  } finally {
    uploading.value = false
  }
}

// 编辑（重新打开裁剪）
const handleEdit = () => {
  if (props.modelValue) {
    cropSrc.value = getFullImageUrl(props.modelValue)
    cropVisible.value = true
    nextTick(() => {
      initCropper()
    })
  }
}

// 预览
const handlePreview = () => {
  if (props.modelValue) {
    createImageViewer({
      zIndex: 9999999,
      urlList: [getFullImageUrl(props.modelValue)]
    })
  }
}

// 删除
const handleDelete = () => {
  emit('update:modelValue', '')
}

onBeforeUnmount(() => {
  cropperInstance?.destroy()
})
</script>

<style lang="scss" scoped>
.upload-crop-box {
  display: inline-block;
}

.upload-crop-trigger {
  :deep(.el-upload) {
    width: auto;
    height: auto;
    border: none;
  }
}

.upload-crop-preview {
  position: relative;
  width: v-bind(width);
  height: v-bind(height);
  border-radius: 8px;
  overflow: hidden;
  border: 1px solid #dcdfe6;

  .preview-image {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }

  .upload-crop-handle {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background: rgba(0, 0, 0, 0.5);
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 12px;
    opacity: 0;
    transition: opacity 0.3s;

    .handle-icon {
      width: 32px;
      height: 32px;
      display: flex;
      align-items: center;
      justify-content: center;
      background: rgba(255, 255, 255, 0.9);
      border-radius: 50%;
      color: #333;
      cursor: pointer;
      font-size: 16px;

      &:hover {
        background: #fff;
      }
    }
  }

  &:hover .upload-crop-handle {
    opacity: 1;
  }
}

.upload-crop-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  border: 1px dashed #dcdfe6;
  border-radius: 8px;
  background: #fafafa;
  cursor: pointer;
  color: #8c939d;

  &:hover {
    border-color: #409eff;
    color: #409eff;
  }

  .upload-tip {
    font-size: 12px;
  }
}

.crop-container {
  .crop-area {
    max-height: 400px;
    overflow: hidden;
    background: #f5f5f5;
    border-radius: 4px;

    .crop-img {
      display: block;
      max-width: 100%;
    }
  }

  .crop-toolbar {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-top: 12px;
    padding-top: 12px;
    border-top: 1px solid #eee;
  }
}
</style>
