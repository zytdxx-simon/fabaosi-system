<template>
  <Dialog v-model="visible" title="活动二维码" width="500px">
    <div class="qrcode-container">
      <!-- 活动名称 -->
      <div class="activity-title">{{ activityTitle }}</div>
      
      <!-- 二维码显示 -->
      <div class="qrcode-wrapper">
        <Qrcode
          :text="qrcodeUrl"
          :width="300"
          tag="canvas"
        />
      </div>
      
      <!-- 链接前缀输入 -->
      <div class="prefix-input-wrapper">
        <label class="prefix-label">链接前缀：</label>
        <el-input 
          v-model="urlPrefix" 
          placeholder="例如：http://localhost:3000"
          class="prefix-input"
        >
          <template #append>
            <el-button type="primary" @click="regenerateQrcode">重新生成</el-button>
          </template>
        </el-input>
      </div>
      
      <!-- 移动端链接 -->
      <div class="url-info">
        <p class="url-label">移动端链接：</p>
        <el-input v-model="qrcodeUrl" readonly>
          <template #append>
            <el-button @click="copyUrl">复制</el-button>
          </template>
        </el-input>
      </div>
    </div>
  </Dialog>
</template>

<script lang="ts" setup>
import { Qrcode } from '@/components/Qrcode'
import { useClipboard } from '@vueuse/core'

defineOptions({ name: 'ActivityQrcodeDialog' })

const message = useMessage()

const visible = ref(false)
const activityId = ref<number>()
const activityTitle = ref<string>('')
const urlPrefix = ref('')
const qrcodeUrl = ref('')

/** 打开弹窗 */
const open = (row: { id: number; title: string }) => {
  activityId.value = row.id
  activityTitle.value = row.title
  
  // 默认从环境变量读取链接前缀
  urlPrefix.value = import.meta.env.VITE_MOBILE_BASE_URL || 'http://localhost:3000'
  
  // 生成二维码URL
  generateQrcodeUrl()
  
  visible.value = true
}

/** 生成二维码URL */
const generateQrcodeUrl = () => {
  // 移除末尾的斜杠
  let prefix = urlPrefix.value.trim()
  if (prefix.endsWith('/')) {
    prefix = prefix.slice(0, -1)
  }
  qrcodeUrl.value = `${prefix}/mobile/activity/detail/${activityId.value}`
}

/** 重新生成二维码 */
const regenerateQrcode = () => {
  if (!urlPrefix.value.trim()) {
    message.warning('请输入链接前缀')
    return
  }
  generateQrcodeUrl()
  message.success('二维码已重新生成')
}

/** 复制链接 */
const copyUrl = async () => {
  const { copy, copied } = useClipboard()
  await copy(qrcodeUrl.value)
  
  if (copied.value) {
    message.success('链接已复制到剪贴板')
  }
}

defineExpose({ open })
</script>

<style scoped lang="scss">
.qrcode-container {
  padding: 0;
  text-align: center;
  
  .activity-title {
    font-size: 16px;
    color: #303133;
    font-weight: 600;
    margin-bottom: 16px;
  }
  
  .qrcode-wrapper {
    display: inline-block;
    padding: 16px;
    background: #fff;
    border-radius: 8px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
    margin-bottom: 24px;
  }
  
  .prefix-input-wrapper {
    margin-bottom: 24px;
    text-align: left;
    
    .prefix-label {
      display: block;
      margin-bottom: 8px;
      font-size: 14px;
      color: #606266;
      font-weight: 500;
    }
    
    .prefix-input {
      :deep(.el-input-group__append) {
        padding: 0 15px;
      }
    }
  }
  
  .url-info {
    text-align: left;
    
    .url-label {
      margin: 0 0 8px 0;
      font-size: 14px;
      color: #606266;
      font-weight: 500;
    }
  }
}
</style>
