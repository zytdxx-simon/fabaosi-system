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
      <!-- 封面背景区域 -->
      <section class="hero-section">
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

      <!-- 课程信息卡片 -->
      <section class="info-card">
        <div v-if="course.author" class="info-item">
          <van-icon name="user-o" class="info-icon" />
          <div class="info-content">
            <span class="info-label">作者</span>
            <span class="info-value">{{ course.author }}</span>
          </div>
        </div>
        <div v-if="course.trainingName" class="info-item">
          <van-icon name="label-o" class="info-icon" />
          <div class="info-content">
            <span class="info-label">所属培训班</span>
            <span class="info-value">{{ course.trainingName }}</span>
          </div>
        </div>
        <div class="info-item">
          <van-icon name="eye-o" class="info-icon" />
          <div class="info-content">
            <span class="info-label">学习人次</span>
            <span class="info-value">{{ course.clickCount || 0 }}</span>
          </div>
        </div>
      </section>

      <!-- 视频播放器（视频类型） -->
      <section v-if="course.courseType === 'VIDEO' && course.content" class="video-section">
        <div class="video-wrapper">
          <video
            ref="videoRef"
            class="course-video"
            :src="extractFirstVideoUrl(course.content)"
            controls
            controlslist="nodownload"
            playsinline
            preload="metadata"
            poster=""
            @play="handleVideoPlay"
          >
            您的浏览器不支持视频播放
          </video>
        </div>
      </section>

      <!-- 音频播放器（音频类型） -->
      <section v-if="course.courseType === 'AUDIO' && course.audioFile" class="audio-section">
        <div class="audio-player-wrapper">
          <div class="audio-icon">
            <van-icon name="music-o" size="28" />
          </div>
          <audio
            ref="audioRef"
            class="course-audio"
            :src="course.audioFile"
            controls
            controlslist="nodownload"
            preload="metadata"
            @play="handleAudioPlay"
          >
            您的浏览器不支持音频播放
          </audio>
        </div>
      </section>

      <!-- 内容区域 -->
      <section class="content-section">
        <div class="content-label">
          {{ course.courseType === 'AUDIO' ? '音频描述' : '课程内容' }}
        </div>
        <div v-if="displayContent" class="rich-content" v-html="displayContent"></div>
        <div v-else class="empty-content">暂无课程内容</div>
      </section>

      <div class="bottom-spacer"></div>
    </main>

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
      </div>
    </footer>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { showToast } from 'vant'
import { MobileCourseApi, MobileCourseVO } from '@/api/fabaosi/mobile-course'
import { getMobileToken, checkAndRedirectToLogin } from '@/utils/mobile-auth'

defineOptions({ name: 'MobileCourseDetail' })

const router = useRouter()
const route = useRoute()

const loading = ref(false)
const course = ref<MobileCourseVO>({ id: 0, title: '' })
const checkingIn = ref(false)
const checkinExpanded = ref(false)
const studyNotes = ref('')
const videoRef = ref<HTMLVideoElement | null>(null)
const audioRef = ref<HTMLAudioElement | null>(null)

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
  router.back()
}

const loadCourse = async () => {
  const id = Number(route.params.id)
  if (!id) return

  loading.value = true
  try {
    const data = await MobileCourseApi.getPublicDetail(id)
    course.value = data
  } catch (error) {
    console.error('加载课程详情失败:', error)
    showToast('加载课程详情失败')
  } finally {
    loading.value = false
  }
}

const handleVideoPlay = () => {
  // 视频播放时可以增加点击计数等操作
}

const handleAudioPlay = () => {
  // 音频播放时可以增加点击计数等操作
}

// 切换打卡区域展开/收起
const toggleCheckin = () => {
  checkinExpanded.value = !checkinExpanded.value
  if (!checkinExpanded.value) {
    studyNotes.value = ''
  }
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
      showToast('打卡成功')
      checkinExpanded.value = false
      studyNotes.value = ''
    } else {
      showToast(result.msg || '打卡失败，请先登录')
    }
  } catch (error) {
    console.error('打卡失败:', error)
    showToast('打卡失败，请重试')
  } finally {
    checkingIn.value = false
  }
}

onMounted(async () => {
  // 检查移动端登录状态
  const isLoggedIn = await checkAndRedirectToLogin(route.fullPath)
  if (!isLoggedIn) return

  loadCourse()
})
</script>

<style scoped lang="scss">
.mobile-course-detail {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #f7f5f0;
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
  margin: -16px 12px 0;
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  box-shadow: 0 2px 12px rgba(139, 119, 90, 0.1);
  position: relative;
  z-index: 3;
}

.info-item {
  display: flex;
  align-items: flex-start;
  padding: 8px 0;

  & + & {
    border-top: 1px solid #f2ede3;
  }
}

.info-icon {
  margin-top: 2px;
  margin-right: 10px;
  color: #8b775a;
  font-size: 18px;
  flex-shrink: 0;
}

.info-content {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.info-label {
  font-size: 12px;
  color: #b0a08a;
}

.info-value {
  font-size: 14px;
  color: #3d3226;
  line-height: 20px;
}

// 视频区域
.video-section {
  margin: 16px 12px 0;
}

.video-wrapper {
  background: #000;
  border-radius: 12px;
  overflow: hidden;
  aspect-ratio: 16 / 9;

  .course-video {
    width: 100%;
    height: 100%;
    object-fit: contain;
  }
}

// 音频区域
.audio-section {
  margin: 16px 12px 0;
}

.audio-player-wrapper {
  display: flex;
  align-items: center;
  gap: 12px;
  background: linear-gradient(135deg, #f5f0e6, #ebe0cd);
  border-radius: 12px;
  padding: 16px;
}

.audio-icon {
  width: 48px;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #d4c5a9;
  border-radius: 50%;
  color: #fff;
  flex-shrink: 0;
}

.course-audio {
  flex: 1;
  height: 36px;
}

// 内容区域
.content-section {
  margin: 16px 12px;
  padding: 16px;
  background: #fff;
  border-radius: 12px;
}

.content-label {
  font-size: 15px;
  font-weight: 600;
  color: #3d3226;
  margin-bottom: 12px;
  padding-bottom: 10px;
  border-bottom: 2px solid #d4c5a9;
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
  padding: 40px 0;
  color: #b0a08a;
  font-size: 14px;
}

.bottom-spacer {
  height: 80px;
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
</style>
