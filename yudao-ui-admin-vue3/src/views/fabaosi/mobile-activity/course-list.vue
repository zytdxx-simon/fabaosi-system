<template>
  <div class="mobile-course-list">
    <!-- 顶部头部区域 -->
    <header class="course-header" @click="goBack">
      <button class="nav-btn" type="button" aria-label="返回">
        <van-icon name="arrow-left" />
      </button>
      <h1 class="header-title">课程列表</h1>
      <span class="nav-placeholder"></span>
    </header>

    <!-- 课程列表 -->
    <div class="list-container">
      <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
        <van-list
          v-model:loading="loading"
          :finished="finished"
          finished-text="没有更多内容"
          @load="onLoad"
        >
          <div class="course-feed">
            <article
              v-for="course in displayList"
              :key="course.id"
              class="course-card"
              @click="goToDetail(course.id)"
            >
              <!-- 封面图 -->
              <div class="card-cover">
                <van-image
                  v-if="course.coverImage"
                  :src="course.coverImage"
                  fit="cover"
                  class="cover-image"
                />
                <div v-else class="cover-placeholder">
                  <van-icon name="bookmark-o" size="40" />
                </div>
                <!-- 类型标签 -->
                <span v-if="course.courseType" class="type-badge">
                  {{ getCourseTypeLabel(course.courseType) }}
                </span>
              </div>

              <!-- 内容区 -->
              <div class="card-content">
                <h3 class="card-title">{{ course.title }}</h3>

                <!-- 作者 -->
                <div v-if="course.author" class="card-author">
                  <van-icon name="user-o" />
                  <span>{{ course.author }}</span>
                </div>

                <!-- 底部信息 -->
                <div class="card-footer">
                  <div class="card-tags">
                    <van-tag v-if="course.courseType" type="primary" size="medium" plain>
                      {{ getCourseTypeLabel(course.courseType) }}
                    </van-tag>
                  </div>
                  <div class="card-clicks">
                    <van-icon name="eye-o" size="14" />
                    <span>{{ course.clickCount || 0 }}</span>
                  </div>
                </div>
              </div>
            </article>
          </div>

          <van-empty
            v-if="!loading && displayList.length === 0"
            description="暂无课程内容"
            class="empty-state"
          />
        </van-list>
      </van-pull-refresh>
    </div>

    <MobileTabbar active="/mobile/activity/training" />
  </div>
</template>

<script setup lang="ts">
import { computed, ref, onMounted, onActivated } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { MobileCourseApi, MobileCourseVO } from '@/api/fabaosi/mobile-course'
import MobileTabbar from './components/MobileTabbar.vue'
import { checkAndRedirectToLogin } from '@/utils/mobile-auth'

defineOptions({ name: 'MobileCourseList' })

const router = useRouter()
const route = useRoute()
const list = ref<MobileCourseVO[]>([])
const loading = ref(false)
const finished = ref(false)
const refreshing = ref(false)
let hasLoaded = false

// 获取学修班ID参数
const trainingId = computed(() => {
  const tid = route.params.trainingId || route.query.trainingId
  return tid ? Number(tid) : undefined
})

// 课程类型字典（内置映射）
const courseTypeMap: Record<string, string> = {
  'LECTURE': '讲义',
  'AUDIO': '音频',
  'VIDEO': '视频',
  'ARTICLE': '文章'
}

const displayList = computed(() => {
  return [...list.value]
})

onMounted(async () => {
  // 检查移动端登录状态
  const isLoggedIn = await checkAndRedirectToLogin(route.fullPath)
  if (!isLoggedIn) return

  if (!hasLoaded) {
    onLoad()
  }
})

const onLoad = async () => {
  if (finished.value) {
    loading.value = false
    return
  }

  try {
    const data = await MobileCourseApi.getPublicList(trainingId.value)
    list.value = data || []
    loading.value = false
    finished.value = true
    hasLoaded = true
    refreshing.value = false
  } catch (error) {
    console.error('加载课程列表失败:', error)
    loading.value = false
    finished.value = true
    refreshing.value = false
  }
}

const onRefresh = async () => {
  list.value = []
  finished.value = false
  hasLoaded = false
  await onLoad()
}

onActivated(() => {
  if (hasLoaded) {
    list.value = []
    finished.value = false
    hasLoaded = false
    onLoad()
  }
})

const getCourseTypeLabel = (value?: string): string => {
  if (!value) return ''
  return courseTypeMap[value] || value
}

const goBack = () => {
  router.back()
}

const goToDetail = (id: number) => {
  router.push(`/mobile/course/detail/${id}`)
}
</script>

<style scoped lang="scss">
.mobile-course-list {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #f7f5f0;
}

// 头部
.course-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 46px;
  padding: 0 12px;
  background: #fffdf8;
  border-bottom: 1px solid #e8ddcf;
  flex-shrink: 0;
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

.header-title {
  font-size: 17px;
  font-weight: 600;
  color: #3d3226;
  margin: 0;
}

.nav-placeholder {
  width: 36px;
}

// 列表容器
.list-container {
  flex: 1;
  overflow-y: auto;
  padding: 12px;
}

// 课程卡片
.course-feed {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.course-card {
  background: #ffffff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(139, 119, 90, 0.08);
  cursor: pointer;
  transition: transform 0.2s;

  &:active {
    transform: scale(0.98);
  }
}

.card-cover {
  position: relative;
  width: 100%;
  height: 180px;
  overflow: hidden;
  background: #e8ddcf;
}

.cover-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #c4b89e;
  background: linear-gradient(135deg, #ebe4d5, #e8ddcf);
}

.type-badge {
  position: absolute;
  top: 10px;
  right: 10px;
  padding: 3px 10px;
  background: rgba(61, 50, 38, 0.75);
  color: #fff;
  font-size: 12px;
  border-radius: 12px;
}

.card-content {
  padding: 12px 14px 14px;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #3d3226;
  margin: 0 0 8px;
  line-height: 22px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-author {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: #8b775a;
  margin-bottom: 10px;

  :deep(.van-icon) {
    font-size: 14px;
  }
}

.card-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: 8px;
  border-top: 1px solid #f0e8db;
}

.card-tags {
  display: flex;
  gap: 6px;
}

.card-clicks {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #b0a08a;

  :deep(.van-icon) {
    font-size: 14px;
  }
}

.empty-state {
  padding: 60px 0;
}
</style>
