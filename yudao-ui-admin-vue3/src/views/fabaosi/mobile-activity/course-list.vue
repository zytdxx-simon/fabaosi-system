<template>
  <div class="mobile-course-list">
    <!-- 顶部头部区域 -->
    <header class="course-header" @click="activeCollection ? backFromCollection() : goBack()">
      <button class="nav-btn" type="button" aria-label="返回">
        <van-icon name="arrow-left" />
      </button>
      <h1 class="header-title">{{ activeCollection ? activeCollection.name : '课程列表' }}</h1>
      <span class="nav-placeholder"></span>
    </header>

    <!-- 搜索栏（合集详情时隐藏） -->
    <div v-if="!activeCollection" class="search-bar">
      <div class="search-input-wrapper">
        <van-icon name="search" class="search-icon" />
        <input
          v-model="searchKeyword"
          type="text"
          class="search-input"
          placeholder="搜索课程标题、作者..."
          @focus="searchFocused = true"
          @blur="searchFocused = false"
        />
        <van-icon
          v-if="searchKeyword"
          name="clear"
          class="clear-icon"
          @click="searchKeyword = ''"
        />
      </div>
    </div>

    <!-- 标签筛选栏（合集详情时隐藏） -->
    <div v-if="!activeCollection && tagList.length > 0" class="tag-filter-bar">
      <div class="tag-filter-scroll">
        <div
          class="tag-filter-item"
          :class="{ active: selectedTagId === null }"
          @click="selectTag(null)"
        >
          全部
        </div>
        <div
          v-for="tag in tagList"
          :key="tag.id"
          class="tag-filter-item"
          :class="{ active: selectedTagId === tag.id }"
          @click="selectTag(tag.id)"
        >
          {{ tag.name }}
        </div>
      </div>
    </div>

    <!-- 我的课程筛选栏（合集详情时隐藏） -->
    <div v-if="!activeCollection && Object.keys(myCourseStatusMap).length > 0" class="my-course-filter-bar">
      <div class="tag-filter-scroll">
        <div
          class="tag-filter-item"
          :class="{ active: myCourseFilter === null }"
          @click="myCourseFilter = null"
        >
          全部
        </div>
        <div
          class="tag-filter-item"
          :class="{ active: myCourseFilter === 'NOT_STUDIED' }"
          @click="myCourseFilter = 'NOT_STUDIED'"
        >
          未学习
        </div>
        <div
          class="tag-filter-item"
          :class="{ active: myCourseFilter === 'IN_PROGRESS' }"
          @click="myCourseFilter = 'IN_PROGRESS'"
        >
          学习中
        </div>
        <div
          class="tag-filter-item"
          :class="{ active: myCourseFilter === 'COMPLETED' }"
          @click="myCourseFilter = 'COMPLETED'"
        >
          打卡完成
        </div>
      </div>
    </div>

    <!-- 课程列表 -->
    <div class="list-container">
      <!-- 合集详情视图：独立的 van-list 支持分页滚动加载 -->
      <van-list
        v-if="activeCollection"
        v-model:loading="collectionLoading"
        :finished="collectionFinished"
        finished-text="没有更多内容"
        @load="onCollectionLoad"
      >
        <div class="course-feed">
          <article
            v-for="course in collectionCourses"
            :key="'cc-' + course.id"
            class="course-card"
            @click="goToDetail(course.id)"
          >
            <div class="card-cover">
              <van-image
                v-if="course.coverImage"
                :src="course.coverImage"
                fit="cover"
                class="cover-image"
              >
                <template #loading>
                  <div class="image-loading">
                    <van-icon name="photo-o" size="28" color="#c4b89e" />
                    <span>图片加载中...</span>
                  </div>
                </template>
                <template #error>
                  <div class="image-loading">
                    <van-icon name="photo-fail" size="28" color="#c4b89e" />
                    <span>图片加载失败</span>
                  </div>
                </template>
              </van-image>
              <div v-else class="cover-placeholder">
                <van-icon name="bookmark-o" size="40" />
              </div>
              <span v-if="course.courseType" class="type-badge">
                {{ getCourseTypeLabel(course.courseType) }}
              </span>
            </div>
            <div class="card-content">
              <h3 class="card-title">{{ course.title }}</h3>
              <div v-if="course.author" class="card-author">
                <van-icon name="user-o" />
                <span>{{ course.author }}</span>
              </div>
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
          <van-empty
            v-if="collectionFinished && collectionCourses.length === 0"
            description="该合集暂无课程"
            class="empty-state"
          />
        </div>
      </van-list>

      <!-- 主列表视图：合集 + 课程 -->
      <van-list
        v-else
        v-model:loading="loading"
        :finished="finished"
        finished-text="没有更多内容"
        @load="onLoad"
      >
          <div class="course-feed">
            <template v-for="item in filteredDisplayList" :key="item._type + '-' + item.id">
              <!-- 合集卡片 -->
              <article
                v-if="item._type === 'collection'"
                class="course-card collection-card"
                @click="goToCollectionDetail(item.id)"
              >
                <div class="card-cover">
                  <van-image
                    v-if="item.coverImage"
                    :src="item.coverImage"
                    fit="cover"
                    class="cover-image"
                  >
                    <template #loading>
                      <div class="image-loading">
                        <van-icon name="photo-o" size="28" color="#c4b89e" />
                        <span>图片加载中...</span>
                      </div>
                    </template>
                    <template #error>
                      <div class="image-loading">
                        <van-icon name="photo-fail" size="28" color="#c4b89e" />
                        <span>图片加载失败</span>
                      </div>
                    </template>
                  </van-image>
                  <div v-else class="cover-placeholder">
                    <van-icon name="apps-o" size="40" />
                  </div>
                  <span class="type-badge collection-badge">合集</span>
                </div>
                <div class="card-content">
                  <h3 class="card-title">{{ item.name }}</h3>
                  <div v-if="item.description" class="card-author">
                    <van-icon name="description" />
                    <span>{{ item.description }}</span>
                  </div>
                  <div class="card-footer">
                    <div class="card-tags">
                      <van-tag type="warning" size="medium" plain>
                        {{ item.courseCount || 0 }} 门课
                      </van-tag>
                      <van-tag v-if="item.courseTagName" type="success" size="medium" plain>
                        {{ item.courseTagName }}
                      </van-tag>
                    </div>
                  </div>
                </div>
              </article>

              <!-- 课程卡片 -->
              <article
                v-else
                class="course-card"
                @click="goToDetail((item as MobileCourseVO & { _type: 'course' }).id)"
              >
                <div class="card-cover">
                  <van-image
                    v-if="(item as any).coverImage"
                    :src="(item as any).coverImage"
                    fit="cover"
                    class="cover-image"
                  >
                    <template #loading>
                      <div class="image-loading">
                        <van-icon name="photo-o" size="28" color="#c4b89e" />
                        <span>图片加载中...</span>
                      </div>
                    </template>
                    <template #error>
                      <div class="image-loading">
                        <van-icon name="photo-fail" size="28" color="#c4b89e" />
                        <span>图片加载失败</span>
                      </div>
                    </template>
                  </van-image>
                  <div v-else class="cover-placeholder">
                    <van-icon name="bookmark-o" size="40" />
                  </div>
                  <span v-if="(item as any).courseType" class="type-badge">
                    {{ getCourseTypeLabel((item as any).courseType) }}
                  </span>
                </div>
                <div class="card-content">
                  <h3 class="card-title">{{ (item as any).title }}</h3>
                  <div v-if="(item as any).author" class="card-author">
                    <van-icon name="user-o" />
                    <span>{{ (item as any).author }}</span>
                  </div>
                  <div class="card-footer">
                    <div class="card-tags">
                      <van-tag v-if="(item as any).courseType" type="primary" size="medium" plain>
                        {{ getCourseTypeLabel((item as any).courseType) }}
                      </van-tag>
                    </div>
                    <div class="card-clicks">
                      <van-icon name="eye-o" size="14" />
                      <span>{{ (item as any).clickCount || 0 }}</span>
                    </div>
                  </div>
                </div>
              </article>
            </template>
          </div>

          <van-empty
            v-if="!loading && filteredDisplayList.length === 0"
            :description="searchKeyword ? '未找到匹配的课程' : '暂无课程内容'"
            class="empty-state"
          />
        </van-list>

      <!-- 合集内容加载中的弹层 -->
      <div v-if="collectionFirstLoading" class="collection-loading-overlay">
        <div class="collection-loading-content">
          <van-loading type="spinner" color="#c4a97d" size="48" />
          <span class="collection-loading-text">内容加载中...</span>
        </div>
      </div>
    </div>

    <MobileTabbar active="/mobile/activity/training" />
  </div>
</template>

<script setup lang="ts">
import { computed, ref, onMounted, onActivated } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { MobileCourseApi, MobileCourseVO, MobileCollectionVO, MyCourseStatusVO } from '@/api/fabaosi/mobile-course'
import MobileTabbar from './components/MobileTabbar.vue'
import { checkAndRedirectToLogin } from '@/utils/mobile-auth'

defineOptions({ name: 'MobileCourseList' })

const router = useRouter()
const route = useRoute()
const list = ref<MobileCourseVO[]>([])
const loading = ref(false)
const finished = ref(false)
let hasLoaded = false
let pageReady = false // 页面初始化完成标志，防止 van-list 在 onMounted 异步期间提前触发 onLoad
const currentPage = ref(0)
const noMoreData = ref(false)

// 合集列表
const collectionList = ref<MobileCollectionVO[]>([])

// 当前查看的合集（null 表示主列表）
const activeCollection = ref<MobileCollectionVO | null>(null)

// 合集内课程分页加载状态
const collectionCourses = ref<MobileCourseVO[]>([])
const collectionLoading = ref(false)
const collectionFinished = ref(false)
const collectionFirstLoading = ref(false) // 首次加载弹层
const COLLECTION_PAGE_SIZE = 20

// 搜索相关
const searchKeyword = ref('')
const searchFocused = ref(false)

// 课程标签筛选
interface CourseTag {
  id: number
  name: string
  sort?: number
}
const tagList = ref<CourseTag[]>([])
const selectedTagId = ref<number | null>(null) // null 表示"全部"

// 我的课程筛选
const myCourseFilter = ref<string | null>(null) // null=全部, NOT_STUDIED=未学习, IN_PROGRESS=学习中, COMPLETED=打卡完成
const myCourseStatusMap = ref<Record<number, MyCourseStatusVO>>({})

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

// 收集所有合集中包含的课程ID（用于去重）
const collectionCourseIds = computed<Set<number>>(() => {
  const ids = new Set<number>()
  for (const c of collectionList.value) {
    if (c.courseIds) {
      for (const id of c.courseIds) {
        ids.add(id)
      }
    }
  }
  return ids
})

// 合并列表：合集在前，课程在后（已排除合集内的课程）
type MergedItem = (MobileCourseVO & { _type: 'course' }) | (MobileCollectionVO & { _type: 'collection' })

const displayList = computed<MergedItem[]>(() => {
  const collections = collectionList.value.map(c => ({ ...c, _type: 'collection' as const }))
  // 排除已在合集中的课程
  const excludeIds = collectionCourseIds.value
  const courses = list.value
    .filter(c => !excludeIds.has(c.id))
    .map(c => ({ ...c, _type: 'course' as const }))
  return [...collections, ...courses]
})

// 合集内的课程列表（点击合集后通过API分页加载）
// collectionCourses 已改为 ref，由 onCollectionLoad 填充

// 搜索过滤 + 标签筛选 + 我的课程筛选
const filteredDisplayList = computed(() => {
  let result = displayList.value
  // 标签筛选（合集和课程都按 courseTagId 过滤）
  if (selectedTagId.value !== null) {
    result = result.filter(item => item.courseTagId === selectedTagId.value)
  }
  // 我的课程筛选（仅对课程生效）
  if (myCourseFilter.value !== null && Object.keys(myCourseStatusMap.value).length > 0) {
    result = result.filter(item => {
      if (item._type === 'collection') return true // 合集不受我的课程筛选影响
      const course = item as MobileCourseVO & { _type: 'course' }
      const status = myCourseStatusMap.value[course.id]?.status
      if (myCourseFilter.value === 'NOT_STUDIED') {
        return !status || status === 'NOT_STUDIED'
      }
      return status === myCourseFilter.value
    })
    // 学习中按最近浏览时间降序排列（仅课程部分）
    if (myCourseFilter.value === 'IN_PROGRESS') {
      const collections = result.filter(i => i._type === 'collection')
      const courses = result.filter(i => i._type === 'course')
      courses.sort((a, b) => {
        const timeA = String(myCourseStatusMap.value[(a as MobileCourseVO & { _type: 'course' }).id]?.lastViewTime || '')
        const timeB = String(myCourseStatusMap.value[(b as MobileCourseVO & { _type: 'course' }).id]?.lastViewTime || '')
        return timeB.localeCompare(timeA)
      })
      result = [...collections, ...courses]
    }
  }
  // 关键词搜索
  const keyword = searchKeyword.value.trim().toLowerCase()
  if (!keyword) return result
  return result.filter(item => {
    if (item._type === 'collection') {
      return (item.name && item.name.toLowerCase().includes(keyword))
    }
    const course = item as MobileCourseVO & { _type: 'course' }
    return (course.title && course.title.toLowerCase().includes(keyword)) ||
           (course.author && course.author.toLowerCase().includes(keyword))
  })
})

onMounted(async () => {
  // 检查移动端登录状态
  const isLoggedIn = await checkAndRedirectToLogin(route.fullPath)
  if (!isLoggedIn) return

  // 加载课程标签
  if (trainingId.value) {
    try {
      const tags = await MobileCourseApi.getPublicTagList(trainingId.value)
      tagList.value = tags || []
    } catch (error) {
      console.error('加载课程标签失败:', error)
    }
  }

  // 加载我的课程学习状态（已登录时）
  try {
    const statusList = await MobileCourseApi.getMyCourseStatus(trainingId.value)
    const map: Record<number, MyCourseStatusVO> = {}
    for (const item of (statusList || [])) {
      map[item.courseId] = item
    }
    myCourseStatusMap.value = map
  } catch (error) {
    console.error('[CourseList] 课程状态加载异常:', error)
  }

  pageReady = true // 异步初始化完成，允许 onLoad 执行
  if (!hasLoaded) {
    onLoad()
  }
})

// 选择标签筛选
const selectTag = (tagId: number | null) => {
  selectedTagId.value = tagId
}

const onLoad = async () => {
  // 页面未初始化完成时不加载（防止 van-list 在 onMounted 异步期间提前触发）
  if (!pageReady) {
    loading.value = false
    return
  }
  // 防止并发调用
  if (loading.value || finished.value) {
    return
  }
  loading.value = true

  try {
    const nextPage = currentPage.value + 1
    const courseData = await MobileCourseApi.getPublicList(trainingId.value, nextPage, 20)
    if (nextPage === 1) {
      // 首屏：同时加载合集列表
      const collectionData = await MobileCourseApi.getPublicCollectionList(trainingId.value)
      collectionList.value = collectionData || []
    }
    const newCourses = courseData || []
    if (newCourses.length < 20) {
      noMoreData.value = true
    }
    if (newCourses.length === 0 && nextPage > 1) {
      noMoreData.value = true
    }
    // 追加课程到列表（去重防 id 重复）
    const existingIds = new Set(list.value.map(c => c.id))
    for (const c of newCourses) {
      if (!existingIds.has(c.id)) {
        list.value.push(c)
      }
    }
    currentPage.value = nextPage
    if (noMoreData.value) {
      finished.value = true
    }
    hasLoaded = true
  } catch (error) {
    console.error('加载课程列表失败:', error)
    finished.value = true
  } finally {
    loading.value = false
  }
}

onActivated(() => {
  if (hasLoaded && pageReady) {
    list.value = []
    collectionList.value = []
    finished.value = false
    hasLoaded = false
    currentPage.value = 0
    noMoreData.value = false
    onLoad()
  }
})

// 合集课程分页加载（van-list 的 @load 回调）
const onCollectionLoad = async () => {
  if (!activeCollection.value || collectionLoading.value || collectionFinished.value) {
    collectionLoading.value = false
    return
  }
  collectionLoading.value = true
  try {
    const nextPage = (collectionCourses.value.length / COLLECTION_PAGE_SIZE) + 1
    const data = await MobileCourseApi.getCollectionCourses(
      activeCollection.value.id, Math.ceil(nextPage), COLLECTION_PAGE_SIZE
    )
    const newCourses = data || []
    collectionCourses.value.push(...newCourses)
    if (newCourses.length < COLLECTION_PAGE_SIZE) {
      collectionFinished.value = true
    }
  } catch (error) {
    console.error('加载合集课程失败:', error)
    collectionFinished.value = true
  } finally {
    collectionLoading.value = false
    collectionFirstLoading.value = false // 关闭首次加载弹层
  }
}

const getCourseTypeLabel = (value?: string): string => {
  if (!value) return ''
  return courseTypeMap[value] || value
}

const goBack = () => {
  router.push('/mobile/training')
}

const goToDetail = (id: number) => {
  router.push(`/mobile/course/detail/${id}`)
}

const goToCollectionDetail = async (id: number) => {
  const collection = collectionList.value.find(c => c.id === id)
  if (collection) {
    // 重置合集课程状态
    collectionCourses.value = []
    collectionFinished.value = false
    collectionLoading.value = false
    collectionFirstLoading.value = true // 显示加载弹层
    activeCollection.value = collection
    // 直接加载第一页（不依赖 van-list 的自动触发）
    try {
      const data = await MobileCourseApi.getCollectionCourses(collection.id, 1, COLLECTION_PAGE_SIZE)
      const newCourses = data || []
      collectionCourses.value = newCourses
      if (newCourses.length < COLLECTION_PAGE_SIZE) {
        collectionFinished.value = true
      }
    } catch (error) {
      console.error('加载合集课程失败:', error)
      collectionFinished.value = true
    } finally {
      collectionFirstLoading.value = false // 关闭加载弹层
    }
  }
}

const backFromCollection = () => {
  activeCollection.value = null
  collectionCourses.value = []
  collectionFinished.value = false
  collectionFirstLoading.value = false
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

// 搜索栏
.search-bar {
  padding: 10px 14px;
  background: #fffdf8;
  border-bottom: 1px solid #efe6d8;
  flex-shrink: 0;
}

.search-input-wrapper {
  display: flex;
  align-items: center;
  background: #f7f2ea;
  border: 1.5px solid #e8ddcf;
  border-radius: 22px;
  padding: 0 14px;
  height: 40px;
  transition: all 0.25s ease;

  &:focus-within {
    border-color: #c4a97d;
    background: #fffdf8;
    box-shadow: 0 0 0 3px rgba(196, 169, 125, 0.15);
  }
}

.search-icon {
  font-size: 16px;
  color: #b0a08a;
  margin-right: 8px;
  flex-shrink: 0;
}

.search-input {
  flex: 1;
  border: none;
  outline: none;
  background: transparent;
  font-size: 14px;
  color: #3d3226;
  line-height: 20px;

  &::placeholder {
    color: #c4b89e;
  }
}

.clear-icon {
  font-size: 16px;
  color: #c4b89e;
  margin-left: 8px;
  cursor: pointer;
  flex-shrink: 0;

  &:active {
    color: #8b775a;
  }
}

// 标签筛选栏
.tag-filter-bar {
  padding: 10px 14px;
  background: #fffdf8;
  border-bottom: 1px solid #efe6d8;
  flex-shrink: 0;
}

.tag-filter-scroll {
  display: flex;
  gap: 8px;
  overflow-x: auto;
  scrollbar-width: none;
  -ms-overflow-style: none;
  &::-webkit-scrollbar {
    display: none;
  }
}

.tag-filter-item {
  flex-shrink: 0;
  padding: 6px 14px;
  font-size: 13px;
  color: #6b5a4a;
  background: #f7f2ea;
  border: 1.5px solid #e8ddcf;
  border-radius: 16px;
  cursor: pointer;
  transition: all 0.2s ease;
  white-space: nowrap;

  &:active {
    background: #ebe4d5;
  }

  &.active {
    color: #fff;
    background: #c4a97d;
    border-color: #c4a97d;
  }
}

// 我的课程筛选栏
.my-course-filter-bar {
  padding: 10px 14px;
  background: #fffdf8;
  border-bottom: 1px solid #efe6d8;
  flex-shrink: 0;
}

// 列表容器
.list-container {
  flex: 1;
  overflow-y: auto;
  padding: 12px;
  position: relative;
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

// 图片加载中占位
.image-loading {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 6px;
  color: #b0a08a;
  background: linear-gradient(135deg, #ebe4d5, #e8ddcf);
  font-size: 12px;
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

// 合集卡片样式
.collection-card {
  border-left: 3px solid #c4a97d;
}

.collection-badge {
  background: rgba(196, 169, 125, 0.85) !important;
}

// 合集加载弹层
.collection-loading-overlay {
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

.collection-loading-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
  background: #fff;
  border-radius: 16px;
  padding: 32px 40px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.15);
}

.collection-loading-text {
  font-size: 16px;
  color: #3d3226;
  font-weight: 500;
}
</style>
