<template>
  <div class="mobile-course-detail">
    <!-- 顶部导航栏 -->
    <header class="detail-nav">
      <button class="nav-btn" type="button" aria-label="返回" @click="goBack">
        <van-icon name="arrow-left" />
      </button>
      <span class="nav-title">课程详情</span>
      <span class="nav-placeholder"></span>
    </header>

    <main class="scroll-container" v-loading="loading">
      <!-- 封面背景区域（非视频类型显示） -->
      <section v-if="course.courseType !== 'VIDEO'" class="hero-section">
        <div class="hero-cover">
          <van-image
            v-if="course.coverImage"
            :src="course.coverImage"
            fit="cover"
            class="hero-image"
          />
          <div v-else class="hero-placeholder"></div>
          <div class="hero-overlay"></div>
        </div>
        <!-- 类型标签 -->
        <span v-if="course.courseType" class="hero-type-badge">
          {{ getCourseTypeLabel(course.courseType) }}
        </span>
        <h1 class="hero-title">{{ course.title }}</h1>
      </section>

      <!-- 视频播放器（视频类型，置顶显示） -->
      <section v-if="course.courseType === 'VIDEO' && course.content" class="video-section video-top">
        <div class="video-wrapper">
          <!-- 视频内容区域（点击切换控制条） -->
          <div class="video-content-area" @click="handleVideoAreaClick">
            <video
              ref="videoRef"
              class="course-video"
              :src="extractFirstVideoUrl(course.content)"
              controlslist="nodownload"
              playsinline
              preload="metadata"
              poster=""
              @play="handleVideoPlay"
              @pause="handleVideoPause"
              @ended="handleVideoEnded"
              @timeupdate="handleVideoTimeUpdate"
              @loadedmetadata="handleVideoLoadedMetadata"
              @canplay="handleVideoCanPlay"
            >
              您的浏览器不支持视频播放
            </video>
          </div>
          
          <!-- 自定义视频控制条 -->
          <div v-show="showVideoControls" class="video-controls-overlay">
            <button class="video-play-btn" type="button" @click.stop="toggleVideoPlay">
              <van-icon :name="isVideoPlaying ? 'pause' : 'play'" size="32" />
            </button>
            <div class="video-progress-section">
              <span class="video-time">{{ formatVideoTime(videoCurrentTime) }}</span>
              <div class="video-progress-bar" @click.stop="seekVideo">
                <div class="video-buffered-bar" :style="{ width: `${videoBufferedPercent}%` }"></div>
                <div class="video-progress-fill" :style="{ width: `${videoProgress}%` }">
                  <div class="video-progress-thumb"></div>
                </div>
              </div>
              <span class="video-time">{{ formatVideoTime(videoDuration) }}</span>
            </div>
          </div>
        </div>
        <!-- 视频类型的标题 -->
        <h1 class="video-title">{{ course.title }}</h1>
      </section>

      <!-- 音频播放器（音频类型） -->
      <section v-if="course.courseType === 'AUDIO' && resolvedAudioUrl" class="audio-section">
        <!-- 隐藏原生音频控件 -->
        <audio
          ref="audioRef"
          :src="resolvedAudioUrl"
          preload="metadata"
          @play="handleAudioPlay"
          @pause="handleAudioPause"
          @ended="handleAudioEnded"
          @timeupdate="handleAudioTimeUpdate"
          @loadedmetadata="handleAudioLoadedMetadata"
          @canplay="handleAudioCanPlay"
          @ratechange="handleAudioRateChange"
          style="display: none;"
        >
          您的浏览器不支持音频播放
        </audio>
        
        <!-- 自定义音频控制条 -->
        <div class="audio-controls">
          <button class="audio-play-btn" type="button" @click="toggleAudioPlay">
            <van-icon :name="isAudioPlaying ? 'pause' : 'play'" size="32" />
          </button>
          <div class="audio-progress-section">
            <span class="audio-time">{{ formatAudioTime(currentTime) }}</span>
            <div
              class="audio-progress-bar"
              ref="progressBarRef"
              @mousedown="handleProgressDragStart"
              @touchstart.prevent="handleProgressDragStart"
            >
              <div class="audio-buffered-bar" :style="{ width: `${audioBufferedPercent}%` }"></div>
              <div class="audio-progress-fill" :style="{ width: `${audioProgress}%` }">
                <div class="progress-thumb"></div>
              </div>
            </div>
            <span class="audio-time">{{ formatAudioTime(duration) }}</span>
          </div>
          <!-- 倍速按钮 -->
          <div class="audio-speed-wrapper">
            <button class="audio-speed-btn" type="button" @click.stop="showSpeedMenu = !showSpeedMenu">
              {{ currentSpeed }}x
            </button>
            <div v-if="showSpeedMenu" class="audio-speed-menu" @click.stop>
              <div
                v-for="speed in speedOptions"
                :key="speed"
                class="audio-speed-menu-item"
                :class="{ active: currentSpeed === speed }"
                @click="selectPlaybackSpeed(speed)"
              >
                {{ speed }}x
              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- 课程信息卡片 -->
      <section class="info-card">
        <div class="info-row">
          <span v-if="course.author" class="info-inline-item">
            <van-icon name="user-o" class="info-inline-icon" />
            <span class="info-label">作者：</span>
            <span class="info-inline-text">{{ course.author }}</span>
          </span>
          <span v-if="course.trainingName" class="info-inline-item">
            <van-icon name="label-o" class="info-inline-icon" />
            <span class="info-label">学修班：</span>
            <span class="info-inline-text">{{ course.trainingName }}</span>
          </span>
        </div>
        <div class="info-row">
          <span class="info-inline-item">
            <van-icon name="clock-o" class="info-inline-icon" />
            <span class="info-label">已浏览：</span>
            <span class="info-inline-text study-time">{{ studyTimeText }}</span>
          </span>
          <span class="info-inline-item">
            <van-icon name="eye-o" class="info-inline-icon" />
            <span class="info-label">共浏览：</span>
            <span class="info-inline-text">{{ course.viewCount || 0 }}人次</span>
          </span>
        </div>
      </section>

      <!-- 内容区域 -->
      <section class="content-section" :class="{ 'pdf-mode': course.courseType === 'LECTURE' && course.lectureContentType === 'ATTACHMENT' && resolvedAttachmentUrl }">
        <div class="content-label">
          {{ course.courseType === 'AUDIO' ? '音频描述' : '课程内容' }}
        </div>
        <!-- 讲义附件模式：展示 PDF 预览 -->
        <div v-if="course.courseType === 'LECTURE' && course.lectureContentType === 'ATTACHMENT' && resolvedAttachmentUrl" class="pdf-viewer-section">
          <div class="pdf-attachment-info">
            <van-icon name="description" class="pdf-icon" />
            <span class="pdf-file-name">{{ course.attachmentName || '讲义附件' }}</span>
          </div>
          <iframe
            :src="resolvedAttachmentUrl"
            class="pdf-iframe"
            frameborder="0"
            allowfullscreen
          ></iframe>
        </div>
        <!-- 其他模式：富文本内容 -->
        <template v-else>
          <div v-if="displayContent" class="rich-content" v-html="displayContent"></div>
          <div v-else class="empty-content">暂无课程内容</div>
        </template>
      </section>

      <div class="bottom-spacer"></div>
    </main>

    <!-- 音/视频内容加载中弹层（参考合集点击加载样式） -->
    <div v-if="mediaLoading" class="media-loading-overlay">
      <div class="media-loading-content">
        <van-loading type="spinner" color="#c4a97d" size="48" />
        <span class="media-loading-text">内容加载中...</span>
      </div>
    </div>

    <!-- 底部固定打卡区域 -->
    <footer class="fixed-footer">
      <!-- 打卡按钮 -->
      <button class="checkin-btn" type="button" :disabled="checkingIn" @click="toggleCheckin">
        <van-icon name="checked" />
        <span>{{ checkinExpanded ? '收起' : '学习打卡' }}</span>
      </button>

      <!-- 内联展开的学习心得区域 -->
      <div v-if="checkinExpanded" class="checkin-panel">
        <div class="checkin-panel-header">
          <span class="checkin-panel-title">学习心得</span>
          <span class="checkin-panel-hint">（非必填）</span>
        </div>
        <textarea
          v-model="studyNotes"
          class="checkin-textarea"
          placeholder="记录一下你的学习收获吧..."
          rows="3"
          maxlength="500"
        ></textarea>
        <div class="checkin-panel-footer">
          <span class="checkin-word-count">{{ studyNotes.length }}/500</span>
          <button class="checkin-submit-btn" type="button" :disabled="checkingIn" @click="handleCheckin">
            {{ checkingIn ? '提交中...' : '提交打卡' }}
          </button>
        </div>

        <!-- 历史学习心得 -->
        <div v-if="studyRecords.length > 0" class="study-records-history">
          <div class="history-title">历史学习心得</div>
          <div
            v-for="record in studyRecords"
            :key="record.id"
            class="history-record-item"
          >
            <div class="history-record-time">{{ formatRecordTime(record.studyTime) }}</div>
            <div v-if="record.studyNotes" class="history-record-notes">{{ record.studyNotes }}</div>
            <div v-else class="history-record-notes history-record-empty">无心得内容</div>
          </div>
        </div>
      </div>
    </footer>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, computed, nextTick } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { showNotify } from 'vant'
import { MobileCourseApi, MobileCourseVO, StudyRecordVO } from '@/api/fabaosi/mobile-course'
import { getMobileToken, checkAndRedirectToLogin, getCurrentUser } from '@/utils/mobile-auth'

defineOptions({ name: 'MobileCourseDetail' })

const router = useRouter()
const route = useRoute()

const loading = ref(false)
const course = ref<MobileCourseVO>({ id: 0, title: '' })
const checkingIn = ref(false)

// 音/视频内容加载状态（课程加载完成后开启，加载完成后关闭）
const mediaLoading = ref(false)
let mediaLoadingTimer: number | null = null
const checkinExpanded = ref(false)
const studyNotes = ref('')

// 历史学习心得
const studyRecords = ref<StudyRecordVO[]>([])
const loadingRecords = ref(false)
const videoRef = ref<HTMLVideoElement | null>(null)
const audioRef = ref<HTMLAudioElement | null>(null)

// 浏览时长计时
const studySeconds = ref(0)
let studyTimer: number | null = null

// 自动打卡标记（防止重复打卡）
const autoCheckinTriggered = ref(false)

// 定时保存浏览记录（每30秒保存一次，防止数据丢失）
let autoSaveTimer: number | null = null
const AUTO_SAVE_INTERVAL = 30000 // 30秒

// 浏览记录ID
const viewRecordId = ref<number | null>(null)

// 音频控制
const isAudioPlaying = ref(false)
const currentTime = ref(0)
const duration = ref(0)
const audioProgress = computed(() => {
  if (duration.value === 0) return 0
  return (currentTime.value / duration.value) * 100
})
const progressBarRef = ref<HTMLElement | null>(null)

// 播放倍速
const speedOptions = [0.5, 0.75, 1, 1.25, 1.5, 2, 2.5, 3]
const speedIndex = ref(2) // 默认 1x，对应 speedOptions[2]
const currentSpeed = computed(() => speedOptions[speedIndex.value])
const showSpeedMenu = ref(false)

// 视频控制
const isVideoPlaying = ref(false)
const videoCurrentTime = ref(0)
const videoDuration = ref(0)
const videoProgress = computed(() => {
  if (videoDuration.value === 0) return 0
  return (videoCurrentTime.value / videoDuration.value) * 100
})

// 视频缓冲百分比（基于 buffered 属性）
const videoBufferedPercent = ref(0)

// 音频缓冲百分比（基于 buffered 属性）
const audioBufferedPercent = ref(0)

// 视频控制条显示控制
const showVideoControls = ref(true)
let videoControlsTimer: number | null = null
const VIDEO_CONTROLS_AUTO_HIDE_DELAY = 5000 // 5秒后自动隐藏

// 课程类型映射
const courseTypeMap: Record<string, string> = {
  'LECTURE': '讲义',
  'AUDIO': '音频',
  'VIDEO': '视频',
  'ARTICLE': '文章'
}

// 显示的内容：视频类型过滤掉video标签避免双加载，音频类型过滤掉audio标签
const displayContent = computed(() => {
  const content = course.value.content
  if (!content) return ''
  if (course.value.courseType === 'VIDEO') {
    return content.replace(/<video[\s\S]*?<\/video>/gi, '')
  }
  if (course.value.courseType === 'AUDIO') {
    return content.replace(/<audio[\s\S]*?<\/audio>/gi, '')
  }
  return content
})

// 解析音频URL：本地相对路径拼接后端地址，外部URL直接使用
const resolvedAudioUrl = computed(() => {
  let audioFile = course.value.audioFile
  if (!audioFile) return ''
  
  // 如果是本地开发地址或生产域名前缀，提取相对路径
  const localPrefixRegex = /^https?:\/\/(localhost|127\.0\.0\.1|adm\.fabaosi\.cn)(:\d+)?/i
  if (localPrefixRegex.test(audioFile)) {
    const match = audioFile.match(/(\/(?:admin-api|dev-api)\/.*)$/)
    if (match) {
      audioFile = match[1].replace(/\/+/g, '/')
    } else {
      audioFile = audioFile.replace(localPrefixRegex, '').replace(/\/+/g, '/')
    }
  }
  // 已经是完整外部URL（http/https开头），修复路径中的双斜杠但保护协议头
  if (audioFile.startsWith('http://') || audioFile.startsWith('https://')) {
    return audioFile.replace(/(:\/\/)/, '___').replace(/\/+/g, '/').replace(/___/, '://')
  }
  // 修复相对路径中的双斜杠
  audioFile = audioFile.replace(/\/+/g, '/')
  // 修复可能的重复路径（如 /admin-api/infra/file/admin-api/infra/file/...）
  audioFile = audioFile.replace(/(\/admin-api\/infra\/file)+\/admin-api\/infra\/file/g, '/admin-api/infra/file')
  // 相对路径，拼接后端地址
  const baseUrl = import.meta.env.VITE_BASE_URL || ''
  return baseUrl + audioFile
})

// 解析讲义附件URL：与音频URL解析逻辑相同
const resolvedAttachmentUrl = computed(() => {
  let attachmentFile = course.value.attachmentFile
  if (!attachmentFile) return ''
  
  const localPrefixRegex = /^https?:\/\/(localhost|127\.0\.0\.1|adm\.fabaosi\.cn)(:\d+)?/i
  if (localPrefixRegex.test(attachmentFile)) {
    const match = attachmentFile.match(/(\/(?:admin-api|dev-api)\/.*)$/)
    if (match) {
      attachmentFile = match[1].replace(/\/+/g, '/')
    } else {
      attachmentFile = attachmentFile.replace(localPrefixRegex, '').replace(/\/+/g, '/')
    }
  }
  if (attachmentFile.startsWith('http://') || attachmentFile.startsWith('https://')) {
    return attachmentFile.replace(/(:\/\/)/, '___').replace(/\/+/g, '/').replace(/___/, '://')
  }
  attachmentFile = attachmentFile.replace(/\/+/g, '/')
  attachmentFile = attachmentFile.replace(/(\/admin-api\/infra\/file)+\/admin-api\/infra\/file/g, '/admin-api/infra/file')
  const baseUrl = import.meta.env.VITE_BASE_URL || ''
  return baseUrl + attachmentFile
})

// 浏览时长文本格式化
const studyTimeText = computed(() => {
  const seconds = studySeconds.value
  if (seconds < 60) {
    return `${seconds}秒`
  } else if (seconds < 3600) {
    const minutes = Math.floor(seconds / 60)
    const secs = seconds % 60
    return `${minutes}分${secs}秒`
  } else {
    const hours = Math.floor(seconds / 3600)
    const minutes = Math.floor((seconds % 3600) / 60)
    const secs = seconds % 60
    return `${hours}小时${minutes}分${secs}秒`
  }
})

// 开始计时
const startStudyTimer = () => {
  if (studyTimer) return
  studyTimer = window.setInterval(() => {
    studySeconds.value++
    // 检查是否达到课程时长的 95%，触发自动打卡
    checkAutoCheckin()
  }, 1000)
}

// 检查自动打卡条件
const checkAutoCheckin = () => {
  // 如果已经触发过自动打卡，不再重复触发
  if (autoCheckinTriggered.value) return
  
  // 获取课程时长（秒）
  const courseDuration = course.value.courseDuration
  
  if (!courseDuration || courseDuration <= 0) {
    return
  }
  
  // 计算 95% 时长
  const threshold = Math.floor(courseDuration * 0.95)
  
  // 如果当前浏览时长达到阈值，触发自动打卡
  if (studySeconds.value >= threshold) {
    autoCheckinTriggered.value = true
    triggerAutoCheckin()
  }
}

// 触发自动打卡
const triggerAutoCheckin = async () => {
  try {
    // 格式化学习时长
    const seconds = studySeconds.value
    let durationText = ''
    if (seconds < 60) {
      durationText = `${seconds}秒`
    } else if (seconds < 3600) {
      const minutes = Math.floor(seconds / 60)
      const secs = seconds % 60
      durationText = `${minutes}分${secs}秒`
    } else {
      const hours = Math.floor(seconds / 3600)
      const minutes = Math.floor((seconds % 3600) / 60)
      const secs = seconds % 60
      durationText = `${hours}小时${minutes}分${secs}秒`
    }
    
    // 自动填写学习心得
    const autoNotes = `学习时长${durationText}，自动打卡`
    
    // 调用打卡接口
    const fabaoToken = getMobileToken() || ''
    const baseUrl = import.meta.env.VITE_BASE_URL
    const apiUrl = `${baseUrl}/app-api/fabaosi/course/study-record/create`
    
    const response = await fetch(apiUrl, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json; charset=UTF-8',
        'X-Fabao-Token': fabaoToken
      },
      body: JSON.stringify({
        courseId: course.value.id,
        studyNotes: autoNotes
      })
    })
    
    const result = await response.json()
    if (result.code === 0 || result.code === 200) {
      showNotify({
        type: 'success',
        message: `学习时长${durationText}，自动打卡成功`,
        duration: 3000
      })
    }
  } catch (error) {
    // 静默处理异常
  }
}

// 停止计时
const stopStudyTimer = () => {
  if (studyTimer) {
    clearInterval(studyTimer)
    studyTimer = null
  }
}

// 开始定时保存
const startAutoSaveTimer = () => {
  stopAutoSaveTimer()
  autoSaveTimer = window.setInterval(() => {
    if (studySeconds.value > 0) {
      saveViewRecord()
    }
  }, AUTO_SAVE_INTERVAL)
}

// 停止定时保存
const stopAutoSaveTimer = () => {
  if (autoSaveTimer) {
    clearInterval(autoSaveTimer)
    autoSaveTimer = null
  }
}

const getCourseTypeLabel = (value?: string): string => {
  if (!value) return ''
  return courseTypeMap[value] || value
}

// 从富文本内容中提取第一个视频URL
const extractFirstVideoUrl = (content: string): string => {
  if (!content) return ''
  // 匹配 src="..." 中的视频URL（支持各种视频格式和路径格式）
  const srcMatch = content.match(/src=["']([^"']*?\.(?:mp4|webm|ogg|mov|avi|mkv)[^"']*?)["']/i)
  if (srcMatch) {
    return srcMatch[1]
  }
  // 如果content本身就是视频URL
  if (/\.(mp4|webm|ogg|mov|avi|mkv)/i.test(content.trim())) {
    return content.trim()
  }
  return ''
}

const goBack = () => {
  if (course.value.trainingId) {
    router.push(`/mobile/course/list/${course.value.trainingId}`)
  } else {
    router.push('/mobile/course/list/1')
  }
}

const loadCourse = async () => {
  const id = Number(route.params.id)
  if (!id) return

  loading.value = true
  try {
    const data = await MobileCourseApi.getPublicDetail(id)
    course.value = data
    // 立即用后端 ffprobe 检测的时长显示（不等 loadedmetadata 事件）
    if (data.courseDuration && data.courseDuration > 0) {
      duration.value = data.courseDuration
      videoDuration.value = data.courseDuration
    }
    // 如果是音频或视频类型，开启加载弹层
    if (data.courseType === 'AUDIO' || data.courseType === 'VIDEO') {
      showMediaLoading()
      // 主动触发媒体加载（preload="metadata" 只下载头部元数据，几KB即可触发 canplay）
      if (data.courseType === 'AUDIO') {
        nextTick(() => {
          audioRef.value?.load()
        })
      }
    }
  } catch (error) {
    showNotify({
      type: 'danger',
      message: '加载课程详情失败',
      duration: 3000
    })
  } finally {
    loading.value = false
  }

  // ===== 以下统计类请求均为 fire-and-forget，不阻塞页面加载 =====

  // 增加浏览人次
  MobileCourseApi.incrementViewCount(id).catch(() => {})

  // 创建浏览记录（IP地址由后端获取）
  const currentUser = getCurrentUser()
  MobileCourseApi.createViewRecord({
    courseId: id,
    userId: currentUser?.userId || undefined,
    userName: currentUser?.name || undefined,
    userMobile: currentUser?.mobile || undefined
  }).then(recordId => {
    viewRecordId.value = recordId
  }).catch(() => {})
}

const handleVideoPlay = () => {
  isVideoPlaying.value = true
  // 播放后启动自动隐藏计时器
  startVideoControlsHideTimer()
}

const handleVideoPause = () => {
  isVideoPlaying.value = false
  // 暂停时清除计时器，保持控制条显示
  clearVideoControlsHideTimer()
  showVideoControls.value = true
}

const handleVideoEnded = () => {
  isVideoPlaying.value = false
  videoCurrentTime.value = 0
}

const handleVideoTimeUpdate = (e: Event) => {
  const video = e.target as HTMLVideoElement
  videoCurrentTime.value = video.currentTime
  if (!videoDuration.value && video.duration) {
    videoDuration.value = video.duration
  }
  // 更新缓冲百分比
  updateVideoBuffer(video)
}

const handleVideoLoadedMetadata = (e: Event) => {
  const video = e.target as HTMLVideoElement
  if (video.duration && !isNaN(video.duration)) {
    videoDuration.value = video.duration
  }
}

// 视频可播放时关闭弹层（时长已确定、可拖动）
const handleVideoCanPlay = () => {
  hideMediaLoading()
}

// 开启音/视频加载弹层
const showMediaLoading = () => {
  mediaLoading.value = true
  // 安全超时：8秒后强制关闭弹层（preload="metadata"下加载通常1-3秒完成）
  if (mediaLoadingTimer) {
    clearTimeout(mediaLoadingTimer)
  }
  mediaLoadingTimer = window.setTimeout(() => {
    mediaLoading.value = false
    mediaLoadingTimer = null
  }, 8000)
}

// 关闭音/视频加载弹层
const hideMediaLoading = () => {
  if (mediaLoadingTimer) {
    clearTimeout(mediaLoadingTimer)
    mediaLoadingTimer = null
  }
  mediaLoading.value = false
}

// 切换视频播放/暂停
const toggleVideoPlay = () => {
  const video = videoRef.value
  if (!video) return
  
  // 显示控制条并重置计时器
  showVideoControls.value = true
  clearVideoControlsHideTimer()
  
  if (isVideoPlaying.value) {
    video.pause()
  } else {
    video.play().catch(err => {
      // 静默处理播放错误
    })
  }
}

// 启动控制条自动隐藏计时器
const startVideoControlsHideTimer = () => {
  clearVideoControlsHideTimer()
  videoControlsTimer = window.setTimeout(() => {
    if (isVideoPlaying.value) {
      showVideoControls.value = false
    }
  }, VIDEO_CONTROLS_AUTO_HIDE_DELAY)
}

// 清除控制条自动隐藏计时器
const clearVideoControlsHideTimer = () => {
  if (videoControlsTimer) {
    clearTimeout(videoControlsTimer)
    videoControlsTimer = null
  }
}

// 点击视频区域切换控制条显示/隐藏
const handleVideoAreaClick = () => {
  if (isVideoPlaying.value) {
    showVideoControls.value = !showVideoControls.value
    if (showVideoControls.value) {
      startVideoControlsHideTimer()
    } else {
      clearVideoControlsHideTimer()
    }
  }
}

// 格式化视频时间
const formatVideoTime = (seconds: number): string => {
  if (!seconds || isNaN(seconds)) return '00:00'
  const mins = Math.floor(seconds / 60)
  const secs = Math.floor(seconds % 60)
  return `${String(mins).padStart(2, '0')}:${String(secs).padStart(2, '0')}`
}

// 跳转视频进度
const seekVideo = (e: MouseEvent) => {
  const video = videoRef.value
  if (!video || !videoDuration.value || video.readyState < 2) return
  
  // 操控后重新显示并重置计时器
  showVideoControls.value = true
  clearVideoControlsHideTimer()
  if (isVideoPlaying.value) {
    startVideoControlsHideTimer()
  }
  
  const progressBar = e.currentTarget as HTMLElement
  const rect = progressBar.getBoundingClientRect()
  const clickX = e.clientX - rect.left
  const progress = clickX / rect.width
  
  const targetTime = progress * videoDuration.value
  // 检查目标位置是否可seek（服务器支持Range时整段可seek）
  if (video.seekable.length > 0) {
    const seekableEnd = video.seekable.end(video.seekable.length - 1)
    if (targetTime <= seekableEnd) {
      video.currentTime = targetTime
    }
  } else {
    video.currentTime = targetTime
  }
}

const handleAudioPlay = () => {
  isAudioPlaying.value = true
}

const handleAudioPause = () => {
  isAudioPlaying.value = false
}

const handleAudioEnded = () => {
  isAudioPlaying.value = false
  currentTime.value = 0
}

const handleAudioTimeUpdate = (e: Event) => {
  const audio = e.target as HTMLAudioElement
  currentTime.value = audio.currentTime
  if (!duration.value && audio.duration) {
    duration.value = audio.duration
  }
  // 更新缓冲百分比
  updateAudioBuffer(audio)
}

const handleAudioLoadedMetadata = (e: Event) => {
  const audio = e.target as HTMLAudioElement
  // 优先使用后端检测的时长（ffprobe），其次使用音频元素自身时长
  if (course.value.courseDuration && course.value.courseDuration > 0) {
    duration.value = course.value.courseDuration
  } else if (audio.duration && !isNaN(audio.duration) && isFinite(audio.duration)) {
    duration.value = audio.duration
  }
}

// 音频可播放时关闭弹层（时长已确定、可拖动）
const handleAudioCanPlay = () => {
  hideMediaLoading()
}

// 更新视频缓冲百分比
const updateVideoBuffer = (video: HTMLVideoElement) => {
  if (!videoDuration.value || videoDuration.value <= 0) return
  const buffered = video.buffered
  if (buffered.length > 0) {
    const bufferedEnd = buffered.end(buffered.length - 1)
    videoBufferedPercent.value = Math.min((bufferedEnd / videoDuration.value) * 100, 100)
  }
}

// 更新音频缓冲百分比
const updateAudioBuffer = (audio: HTMLAudioElement) => {
  if (!duration.value || duration.value <= 0) return
  const buffered = audio.buffered
  if (buffered.length > 0) {
    const bufferedEnd = buffered.end(buffered.length - 1)
    audioBufferedPercent.value = Math.min((bufferedEnd / duration.value) * 100, 100)
  }
}

// 切换播放/暂停
const toggleAudioPlay = () => {
  const audio = audioRef.value
  if (!audio) return
  
  if (isAudioPlaying.value) {
    audio.pause()
  } else {
    audio.play().catch(err => {
      // 静默处理播放错误
    })
  }
}

// 格式化音频时间
const formatAudioTime = (seconds: number): string => {
  if (!seconds || isNaN(seconds)) return '00:00'
  const mins = Math.floor(seconds / 60)
  const secs = Math.floor(seconds % 60)
  return `${String(mins).padStart(2, '0')}:${String(secs).padStart(2, '0')}`
}

// 拖动/点击进度条（支持鼠标和触摸）
let isDragging = false

const getProgressFromEvent = (clientX: number): number => {
  const bar = progressBarRef.value
  if (!bar || !duration.value) return 0
  const rect = bar.getBoundingClientRect()
  let progress = (clientX - rect.left) / rect.width
  return Math.max(0, Math.min(1, progress))
}

const seekToProgress = (progress: number) => {
  const audio = audioRef.value
  if (!audio || audio.readyState < 2) return
  const targetTime = progress * duration.value
  // 检查目标位置是否可seek（服务器支持Range时整段可seek）
  if (audio.seekable.length > 0) {
    const seekableEnd = audio.seekable.end(audio.seekable.length - 1)
    if (targetTime <= seekableEnd) {
      audio.currentTime = targetTime
    }
  } else {
    audio.currentTime = targetTime
  }
  currentTime.value = audio.currentTime
}

const handleProgressDragStart = (e: MouseEvent | TouchEvent) => {
  isDragging = true
  const clientX = 'touches' in e ? e.touches[0].clientX : e.clientX
  seekToProgress(getProgressFromEvent(clientX))

  const onMove = (moveEvent: MouseEvent | TouchEvent) => {
    if (!isDragging) return
    const moveX = 'touches' in moveEvent ? moveEvent.touches[0].clientX : moveEvent.clientX
    seekToProgress(getProgressFromEvent(moveX))
  }

  const onEnd = () => {
    isDragging = false
    document.removeEventListener('mousemove', onMove)
    document.removeEventListener('mouseup', onEnd)
    document.removeEventListener('touchmove', onMove)
    document.removeEventListener('touchend', onEnd)
  }

  document.addEventListener('mousemove', onMove)
  document.addEventListener('mouseup', onEnd)
  document.addEventListener('touchmove', onMove, { passive: false })
  document.addEventListener('touchend', onEnd)
}

// 倍速播放：选择指定倍速
const selectPlaybackSpeed = (speed: number) => {
  const audio = audioRef.value
  if (!audio) return
  const idx = speedOptions.indexOf(speed)
  if (idx >= 0) {
    speedIndex.value = idx
    audio.playbackRate = speed
  }
  showSpeedMenu.value = false
}

const handleAudioRateChange = (e: Event) => {
  const audio = e.target as HTMLAudioElement
  // 同步倍速按钮状态
  const idx = speedOptions.indexOf(audio.playbackRate)
  if (idx >= 0) {
    speedIndex.value = idx
  }
}

// 切换打卡区域展开/收起
const toggleCheckin = () => {
  checkinExpanded.value = !checkinExpanded.value
  if (!checkinExpanded.value) {
    studyNotes.value = ''
  } else {
    // 展开时加载历史学习心得
    loadStudyRecords()
  }
}

// 加载历史学习心得
const loadStudyRecords = async () => {
  if (!course.value.id) return
  loadingRecords.value = true
  try {
    studyRecords.value = await MobileCourseApi.getMyStudyRecords(course.value.id)
  } catch (error) {
    // 静默处理
  } finally {
    loadingRecords.value = false
  }
}

// 格式化学习记录时间
const formatRecordTime = (time: string | number): string => {
  if (!time) return ''
  // 数字时间戳直接解析
  if (typeof time === 'number') {
    const date = new Date(time)
    if (isNaN(date.getTime())) return String(time)
    const month = String(date.getMonth() + 1).padStart(2, '0')
    const day = String(date.getDate()).padStart(2, '0')
    const hours = String(date.getHours()).padStart(2, '0')
    const mins = String(date.getMinutes()).padStart(2, '0')
    return `${month}-${day} ${hours}:${mins}`
  }
  const timeStr = String(time).replace('T', ' ').replace(/-/g, '/')
  const date = new Date(timeStr)
  if (isNaN(date.getTime())) {
    const parts = String(time).split(/[-\s:]/)
    const m = Number(parts[1])
    const d = Number(parts[2])
    const h = Number(parts[3] || '0')
    const min = Number(parts[4] || '0')
    if (!isNaN(m) && !isNaN(d)) {
      return `${String(m).padStart(2, '0')}-${String(d).padStart(2, '0')} ${String(h).padStart(2, '0')}:${String(min).padStart(2, '0')}`
    }
    return String(time).split(' ')[0] || String(time)
  }
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const mins = String(date.getMinutes()).padStart(2, '0')
  return `${month}-${day} ${hours}:${mins}`
}

// 提交打卡
const handleCheckin = async () => {
  checkingIn.value = true
  try {
    const fabaoToken = getMobileToken() || ''
    
    const baseUrl = import.meta.env.VITE_BASE_URL
    const apiUrl = `${baseUrl}/app-api/fabaosi/course/study-record/create`
    
    const response = await fetch(apiUrl, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json; charset=UTF-8',
        'X-Fabao-Token': fabaoToken
      },
      body: JSON.stringify({
        courseId: course.value.id,
        studyNotes: studyNotes.value || ''
      })
    })
    
    const result = await response.json()
    if (result.code === 0 || result.code === 200) {
      showNotify({
        type: 'success',
        message: '打卡成功',
        duration: 3000
      })
      checkinExpanded.value = false
      studyNotes.value = ''
      // 刷新历史学习心得
      loadStudyRecords()
    } else {
      showNotify({
        type: 'danger',
        message: result.msg || '打卡失败，请先登录',
        duration: 3000
      })
    }
  } catch (error) {
    showNotify({
      type: 'danger',
      message: '打卡失败，请重试',
      duration: 3000
    })
  } finally {
    checkingIn.value = false
  }
}

onMounted(async () => {
  // 检查移动端登录状态
  const isLoggedIn = await checkAndRedirectToLogin(route.fullPath)
  if (!isLoggedIn) return

  // 重置自动打卡标记
  autoCheckinTriggered.value = false
  
  await loadCourse()
  // 开始浏览时长计时
  startStudyTimer()
  // 开始定时保存
  startAutoSaveTimer()

  // 点击页面其他区域时关闭倍速菜单
  document.addEventListener('click', closeSpeedMenuOnClickOutside)
})

// 关闭倍速菜单（点击外部时）
const closeSpeedMenuOnClickOutside = () => {
  showSpeedMenu.value = false
}

// 组件卸载时清理计时器并保存浏览记录
onUnmounted(() => {
  stopStudyTimer()
  stopAutoSaveTimer()

  // 清理视频控制条计时器
  clearVideoControlsHideTimer()

  // 清理音/视频加载弹层定时器
  if (mediaLoadingTimer) {
    clearTimeout(mediaLoadingTimer)
    mediaLoadingTimer = null
  }
  
  // 移除倍速菜单外部点击监听
  document.removeEventListener('click', closeSpeedMenuOnClickOutside)
  
  // 保存浏览记录
  saveViewRecord()
  
  // 移除事件监听
  if (typeof document !== 'undefined') {
    document.removeEventListener('visibilitychange', handleVisibilityChange)
  }
  if (typeof window !== 'undefined') {
    window.removeEventListener('beforeunload', handleBeforeUnload)
    window.removeEventListener('pagehide', handlePageHide)
  }
})

// 异步保存浏览记录（用于正常场景）
const saveViewRecord = () => {
  if (viewRecordId.value && studySeconds.value > 0) {
    MobileCourseApi.updateViewRecord(viewRecordId.value, studySeconds.value).catch(err => {
      // 静默处理错误
    })
  }
}

// 同步保存浏览记录（用于页面关闭等紧急场景）
const saveViewRecordSync = () => {
  if (viewRecordId.value && studySeconds.value > 0) {
    // 使用 sendBeacon 确保请求能发送出去（即使页面关闭）
    const baseUrl = import.meta.env.VITE_BASE_URL
    const url = `${baseUrl}/app-api/fabaosi/course/view-record/update?recordId=${viewRecordId.value}&viewSeconds=${studySeconds.value}`
    navigator.sendBeacon(url)
  }
}

// 监听页面可见性变化（用户切换标签页或最小化浏览器）
const handleVisibilityChange = () => {
  if (document.hidden) {
    // 页面隐藏，停止计时并保存记录
    stopStudyTimer()
    stopAutoSaveTimer()
    saveViewRecord()
  } else {
    // 页面重新可见，继续计时
    startStudyTimer()
    startAutoSaveTimer()
  }
}

// 监听页面前卸载（关闭标签页、导航到其他页面）
const handleBeforeUnload = () => {
  saveViewRecordSync()
}

// 监听页面隐藏（移动端更可靠）
const handlePageHide = () => {
  saveViewRecordSync()
}

// 注册事件监听
if (typeof document !== 'undefined') {
  document.addEventListener('visibilitychange', handleVisibilityChange)
}
if (typeof window !== 'undefined') {
  window.addEventListener('beforeunload', handleBeforeUnload)
  // pagehide在移动端比beforeunload更可靠
  window.addEventListener('pagehide', handlePageHide)
}
</script>

<style scoped lang="scss">
.mobile-course-detail {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #f7f5f0;
  position: relative;
}

// 音/视频内容加载中弹层（样式参考合集点击加载弹层）
.media-loading-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.35);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 20;
}

.media-loading-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
  background: #fff;
  border-radius: 16px;
  padding: 32px 40px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.15);
}

.media-loading-text {
  font-size: 16px;
  color: #3d3226;
  font-weight: 500;
}

// 导航栏
.detail-nav {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 46px;
  padding: 0 12px;
  background: #fffdf8;
  border-bottom: 1px solid #e8ddcf;
  flex-shrink: 0;
  z-index: 10;
}

.nav-btn {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: none;
  border: none;
  border-radius: 50%;
  color: #5c4a3a;
  font-size: 20px;
  cursor: pointer;

  &:active {
    background: #f0e8db;
  }
}

.nav-title {
  font-size: 17px;
  font-weight: 600;
  color: #3d3226;
}

.nav-placeholder {
  width: 36px;
}

// 滚动容器
.scroll-container {
  flex: 1;
  overflow-y: auto;
  -webkit-overflow-scrolling: touch;
}

// 封面区域
.hero-section {
  position: relative;
}

.hero-cover {
  position: relative;
  width: 100%;
  height: 220px;
  overflow: hidden;
  background: #e8ddcf;
}

.hero-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.hero-placeholder {
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #d4c5a9 0%, #c4b59a 50%, #b8a584 100%);
}

.hero-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 90px;
  background: linear-gradient(transparent, rgba(0, 0, 0, 0.6));
}

.hero-type-badge {
  position: absolute;
  top: 12px;
  right: 12px;
  padding: 4px 12px;
  background: rgba(61, 50, 38, 0.75);
  color: #fff;
  font-size: 12px;
  border-radius: 12px;
  z-index: 2;
}

.hero-title {
  position: absolute;
  bottom: 16px;
  left: 16px;
  right: 16px;
  font-size: 20px;
  font-weight: 700;
  color: #fff;
  margin: 0;
  text-shadow: 0 1px 3px rgba(0, 0, 0, 0.5);
  line-height: 28px;
  z-index: 2;
}

// 信息卡片
.info-card {
  margin: 0 12px;
  background: #fff;
  border-radius: 12px;
  padding: 14px 16px;
  box-shadow: 0 2px 12px rgba(139, 119, 90, 0.1);
  position: relative;
  z-index: 3;
}

.info-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  
  & + & {
    margin-top: 10px;
    padding-top: 10px;
    border-top: 1px solid #f2ede3;
  }
}

.info-inline-item {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: #5c4a3a;
  white-space: nowrap;
  flex-shrink: 1;
  min-width: 0;
  overflow: hidden;
  flex: 1;
}

.info-label {
  color: #b0a08a;
  font-size: 12px;
  flex-shrink: 0;
}

.info-inline-icon {
  color: #8b775a;
  font-size: 15px;
  flex-shrink: 0;
}

.info-inline-text {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  
  &.study-time {
    color: #d4a24e;
    font-weight: 600;
  }
}

// 视频区域
.video-section {
  margin: 0;
  
  &.video-top {
    background: #000;
    
    .video-wrapper {
      margin: 0;
      border-radius: 0;
    }
  }
}

.video-title {
  padding: 12px 16px;
  margin: 0;
  font-size: 18px;
  font-weight: 700;
  color: #3d3226;
  line-height: 26px;
  background: #fff;
}

.video-wrapper {
  background: #000;
  border-radius: 12px;
  overflow: hidden;
  aspect-ratio: 16 / 9;
  position: relative;

  .video-content-area {
    width: 100%;
    height: 100%;
    position: relative;
  }

  .course-video {
    width: 100%;
    height: 100%;
    object-fit: contain;
  }
}

// 视频控制条覆盖层
.video-controls-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 12px 16px;
  background: linear-gradient(transparent, rgba(0, 0, 0, 0.7));
  display: flex;
  align-items: center;
  gap: 12px;
  transition: opacity 0.3s ease;
}

.video-play-btn {
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #d4a24e;
  border: 2px solid #b98023;
  border-radius: 50%;
  color: #fff;
  cursor: pointer;
  flex-shrink: 0;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.15);
  transition: all 0.2s ease;
  position: relative;
  
  &:hover {
    background: #e5b35e;
    transform: scale(1.05);
    box-shadow: 0 3px 8px rgba(0, 0, 0, 0.2);
  }
  
  &:active {
    transform: scale(0.95);
    box-shadow: 0 1px 3px rgba(0, 0, 0, 0.15);
  }
  
  :deep(.van-icon) {
    position: relative;
    z-index: 1;
    color: #fff !important;
    filter: drop-shadow(0 1px 2px rgba(0, 0, 0, 0.3));
  }
}

.video-progress-section {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 8px;
}

.video-time {
  font-size: 11px;
  color: #fff;
  font-family: 'SF Mono', 'Monaco', 'Inconsolata', monospace;
  font-weight: 500;
  flex-shrink: 0;
  min-width: 38px;
  text-align: center;
  letter-spacing: 0.5px;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.5);
}

.video-progress-bar {
  flex: 1;
  height: 6px;
  background: rgba(255, 255, 255, 0.3);
  border-radius: 3px;
  overflow: hidden;
  cursor: pointer;
  position: relative;
  transition: height 0.2s;
  
  &:hover {
    height: 8px;
  }
  
  &:hover .video-progress-thumb {
    transform: translateY(-50%) scale(1.2);
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.3);
  }
}

// 视频缓冲区域（灰色，表示已下载到本地的部分）
.video-buffered-bar {
  position: absolute;
  top: 0;
  left: 0;
  height: 100%;
  background: rgba(255, 255, 255, 0.4);
  border-radius: 3px;
  transition: width 0.3s ease;
  pointer-events: none;
}

.video-progress-fill {
  height: 100%;
  background: #d4a24e;
  border-radius: 3px;
  transition: width 0.1s linear;
  position: relative;
}

.video-progress-thumb {
  position: absolute;
  right: -6px;
  top: 50%;
  transform: translateY(-50%);
  width: 12px;
  height: 12px;
  background: #fff;
  border: 2px solid #d4a24e;
  border-radius: 50%;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.2);
  transition: all 0.2s ease;
  pointer-events: none;
}

// 音频区域
.audio-section {
  margin: 0;
  background: #faf7f1;
  padding: 12px 16px;
  border-bottom: 1px solid #e8ddcf;
}

// 自定义音频控制条
.audio-controls {
  display: flex;
  align-items: center;
  gap: 12px;
}

.audio-play-btn {
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #d4a24e;
  border: 2px solid #b98023;
  border-radius: 50%;
  color: #fff;
  cursor: pointer;
  flex-shrink: 0;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.15);
  transition: all 0.2s ease;
  position: relative;
  
  &:hover {
    background: #e5b35e;
    transform: scale(1.05);
    box-shadow: 0 3px 8px rgba(0, 0, 0, 0.2);
  }
  
  &:active {
    transform: scale(0.95);
    box-shadow: 0 1px 3px rgba(0, 0, 0, 0.15);
  }
  
  :deep(.van-icon) {
    position: relative;
    z-index: 1;
    color: #fff !important;
    filter: drop-shadow(0 1px 2px rgba(0, 0, 0, 0.3));
  }
}

.audio-progress-section {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 8px;
}

.audio-time {
  font-size: 11px;
  color: #8b775a;
  font-family: 'SF Mono', 'Monaco', 'Inconsolata', monospace;
  font-weight: 500;
  flex-shrink: 0;
  min-width: 38px;
  text-align: center;
  letter-spacing: 0.5px;
}

.audio-progress-bar {
  flex: 1;
  height: 6px;
  background: #e5d5b8;
  border-radius: 3px;
  overflow: hidden;
  cursor: pointer;
  position: relative;
  box-shadow: inset 0 1px 2px rgba(0, 0, 0, 0.1);
  transition: height 0.2s;
  
  &:hover {
    height: 8px;
  }
  
  &:hover .progress-thumb {
    transform: translateY(-50%) scale(1.2);
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
  }
}

// 音频缓冲区域（灰色，表示已下载到本地的部分）
.audio-buffered-bar {
  position: absolute;
  top: 0;
  left: 0;
  height: 100%;
  background: #c4b59a;
  border-radius: 3px;
  transition: width 0.3s ease;
  pointer-events: none;
}

.audio-progress-fill {
  height: 100%;
  background: #d4a24e;
  border-radius: 3px;
  transition: width 0.1s linear;
  position: relative;
}

.progress-thumb {
  position: absolute;
  right: -6px;
  top: 50%;
  transform: translateY(-50%);
  width: 12px;
  height: 12px;
  background: #fff;
  border: 2px solid #d4a24e;
  border-radius: 50%;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.2);
  transition: all 0.2s ease;
  pointer-events: none;
}

// 倍速按钮
.audio-speed-wrapper {
  flex-shrink: 0;
  margin-left: 4px;
  position: relative;
}

.audio-speed-btn {
  min-width: 44px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5efe5;
  border: 1.5px solid #d4a24e;
  border-radius: 15px;
  color: #8b6914;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  padding: 0 10px;
  transition: all 0.2s ease;
  
  &:active {
    background: #d4a24e;
    color: #fff;
  }
}

.audio-speed-menu {
  position: absolute;
  bottom: 38px;
  right: 0;
  background: #fff;
  border-radius: 10px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
  padding: 6px 0;
  z-index: 100;
  min-width: 80px;
}

.audio-speed-menu-item {
  padding: 8px 16px;
  text-align: center;
  font-size: 14px;
  color: #333;
  cursor: pointer;
  transition: all 0.15s ease;
  
  &:active {
    background: #f5efe5;
  }
  
  &.active {
    color: #d4a24e;
    font-weight: 600;
  }
}

// 内容区域
.content-section {
  margin: 16px 12px;
  padding: 16px;
  background: #fff;
  border-radius: 12px;

  // PDF模式下减少内边距，让PDF内容尽量占满
  &.pdf-mode {
    padding: 8px;
  }
}

.content-label {
  font-size: 15px;
  font-weight: 600;
  color: #3d3226;
  margin-bottom: 12px;
  padding-bottom: 10px;
  border-bottom: 2px solid #d4c5a9;

  .pdf-mode & {
    margin-bottom: 6px;
    padding-bottom: 6px;
  }
}

.rich-content {
  font-size: 14px;
  line-height: 24px;
  color: #5c4a3a;
  word-break: break-word;

  :deep(img) {
    max-width: 100%;
    border-radius: 8px;
    margin: 8px 0;
  }

  :deep(video) {
    max-width: 100%;
    border-radius: 8px;
    margin: 8px 0;
  }

  :deep(audio) {
    width: 100%;
    margin: 8px 0;
  }

  :deep(p) {
    margin: 8px 0;
  }
}

.empty-content {
  text-align: center;
  padding: 20px 0;
  color: #b0a08a;
  font-size: 14px;
}

// PDF 讲义附件查看器
.pdf-viewer-section {
  width: 100%;

  .pdf-attachment-info {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 8px 10px;
    background: #f9f5ee;
    border-radius: 6px;
    margin-bottom: 6px;
    border: 1px solid #e8ddcf;
  }

  .pdf-icon {
    color: #d4a24e;
    font-size: 18px;
    flex-shrink: 0;
  }

  .pdf-file-name {
    font-size: 13px;
    color: #5c4a3a;
    font-weight: 500;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .pdf-iframe {
    width: 100%;
    height: 75vh;
    min-height: 500px;
    border: none;
    border-radius: 4px;
    background: #fff;
    display: block;
  }
}

.bottom-spacer {
  height: 20px;
}

// 底部固定打卡区域
.fixed-footer {
  position: fixed;
  right: 0;
  bottom: 0;
  left: 0;
  z-index: 99;
  padding: 12px 16px calc(12px + env(safe-area-inset-bottom));
  background: #fffdf8;
  border-top: 1px solid #e8ddcf;
}

// 打卡按钮（模仿活动详情提交按钮）
.checkin-btn {
  width: 100%;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  background: linear-gradient(135deg, #d4a24e 0%, #b98023 100%);
  border: 0;
  border-radius: 24px;
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  box-shadow: 0 4px 12px rgba(185, 128, 35, 0.25);
  cursor: pointer;
  transition: opacity 0.2s;

  &:disabled {
    opacity: 0.68;
    cursor: not-allowed;
  }

  &:active:not(:disabled) {
    transform: translateY(1px);
    box-shadow: 0 2px 6px rgba(185, 128, 35, 0.2);
  }

  :deep(.van-icon) {
    font-size: 20px;
  }
}

// 内联展开的学习心得面板
.checkin-panel {
  margin-top: 12px;
  padding: 14px;
  background: #fffdf8;
  border: 1px solid #e8ddcf;
  border-radius: 12px;
  animation: slideDown 0.2s ease-out;
}

@keyframes slideDown {
  from {
    opacity: 0;
    transform: translateY(-8px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.checkin-panel-header {
  display: flex;
  align-items: baseline;
  margin-bottom: 8px;
}

.checkin-panel-title {
  font-size: 14px;
  font-weight: 600;
  color: #3d3226;
}

.checkin-panel-hint {
  font-size: 12px;
  color: #b0a08a;
  margin-left: 4px;
}

.checkin-textarea {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid #e8ddcf;
  border-radius: 8px;
  background: #faf7f1;
  font-size: 14px;
  color: #3d3226;
  line-height: 20px;
  resize: none;
  outline: none;
  box-sizing: border-box;
  font-family: inherit;

  &::placeholder {
    color: #c4b89e;
  }

  &:focus {
    border-color: #d4a24e;
    background: #fff;
  }
}

.checkin-panel-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 10px;
}

.checkin-word-count {
  font-size: 12px;
  color: #b0a08a;
}

.checkin-submit-btn {
  height: 34px;
  padding: 0 20px;
  background: linear-gradient(135deg, #d4a24e 0%, #b98023 100%);
  border: 0;
  border-radius: 17px;
  color: #fff;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;

  &:disabled {
    opacity: 0.68;
    cursor: not-allowed;
  }

  &:active:not(:disabled) {
    transform: translateY(1px);
  }
}

// 历史学习心得
.study-records-history {
  margin-top: 14px;
  padding-top: 12px;
  border-top: 1px solid #efe6d8;
}

.history-title {
  font-size: 13px;
  font-weight: 600;
  color: #8b775a;
  margin-bottom: 10px;
}

.history-record-item {
  padding: 10px 12px;
  background: #faf7f2;
  border-radius: 8px;
  margin-bottom: 8px;
}

.history-record-time {
  font-size: 12px;
  color: #b0a08a;
  margin-bottom: 4px;
}

.history-record-notes {
  font-size: 13px;
  color: #5c4a3a;
  line-height: 1.6;
  word-break: break-word;
}

.history-record-empty {
  color: #c4b89e;
  font-style: italic;
}
</style>
