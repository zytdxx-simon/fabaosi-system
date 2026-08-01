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
          placeholder="搜索课程标题..."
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
    <div ref="listContainerRef" class="list-container">
      <!-- 合集详情视图：独立的 van-list 支持分页滚动加载 -->
      <van-list
        v-if="activeCollection"
        v-model:loading="collectionLoading"
        :finished="collectionFinished"
        loading-text="加载中..."
        finished-text="已达底部"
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

          <!-- 自定义加载状态提示 -->
          <div
            v-if="collectionCourses.length > 0"
            class="list-status-hint"
            :class="{
              'is-loading': collectionLoading,
              'is-finished': collectionFinished && !collectionLoading,
              'is-more': !collectionLoading && !collectionFinished
            }"
          >
            <template v-if="collectionLoading">
              <van-loading type="circular" size="14" color="#a64d08" />
              <span>加载中...</span>
            </template>
            <template v-else-if="collectionFinished">
              <span>已达底部</span>
            </template>
            <template v-else>
              <span>向上滑动加载更多</span>
            </template>
          </div>
        </div>
      </van-list>

      <!-- 主列表视图：合集 + 课程 -->
      <van-list
        v-else
        v-model:loading="loading"
        :finished="finished"
        loading-text="加载中..."
        finished-text="已达底部"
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

          <!-- 自定义加载状态提示：van-list 默认在"非loading且非finished"时无任何文字提示 -->
          <div
            v-if="filteredDisplayList.length > 0"
            class="list-status-hint"
            :class="{
              'is-loading': loading,
              'is-finished': finished && !loading,
              'is-more': !loading && !finished
            }"
          >
            <template v-if="loading">
              <van-loading type="circular" size="14" color="#a64d08" />
              <span>加载中...</span>
            </template>
            <template v-else-if="finished">
              <span>已达底部</span>
            </template>
            <template v-else>
              <span>向上滑动加载更多</span>
            </template>
          </div>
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
import { computed, ref, onMounted, onActivated, onUnmounted, watch, nextTick } from 'vue'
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
let isFetching = false // 独立的并发控制标志，不依赖 van-list 的 v-model:loading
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
// 服务端搜索结果（当本地无匹配时，从数据库全量搜索）
const serverSearchResults = ref<MobileCourseVO[]>([])
const serverSearchLoading = ref(false)
let searchDebounceTimer: number | null = null

// 列表容器引用
const listContainerRef = ref<HTMLElement | null>(null)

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

// ==================== localStorage 缓存层（30天有效期）====================
const CACHE_PREFIX = 'course_list_cache_'
const CACHE_TTL = 30 * 24 * 60 * 60 * 1000 // 30天

interface CourseListCache {
  courses: MobileCourseVO[]
  collections: MobileCollectionVO[]
  tags: CourseTag[]
  timestamp: number
  maxUpdateTime: string // 所有课程和合集中最大的 updateTime
  trainingId?: number
}

const getCacheKey = (tid?: number) => `${CACHE_PREFIX}${tid || 'default'}`

const getCachedData = (tid?: number): CourseListCache | null => {
  try {
    const raw = localStorage.getItem(getCacheKey(tid))
    if (!raw) return null
    const cache: CourseListCache = JSON.parse(raw)
    if (Date.now() - cache.timestamp > CACHE_TTL) {
      localStorage.removeItem(getCacheKey(tid))
      return null
    }
    return cache
  } catch {
    return null
  }
}

const setCachedData = (tid?: number) => {
  try {
    // 计算所有课程和合集中最大的 updateTime
    let maxUpdateTime = ''
    for (const c of list.value) {
      if (c.updateTime && c.updateTime > maxUpdateTime) maxUpdateTime = c.updateTime
    }
    for (const c of collectionList.value) {
      if (c.updateTime && c.updateTime > maxUpdateTime) maxUpdateTime = c.updateTime
    }
    const cache: CourseListCache = {
      courses: list.value,
      collections: collectionList.value,
      tags: tagList.value,
      timestamp: Date.now(),
      maxUpdateTime,
      trainingId: tid
    }
    localStorage.setItem(getCacheKey(tid), JSON.stringify(cache))
  } catch {
    // localStorage 满了或不可用，忽略
  }
}

const clearCachedData = (tid?: number) => {
  try {
    localStorage.removeItem(getCacheKey(tid))
  } catch {
    // 忽略
  }
}

// 记录上一次的 trainingId，用于检测参数变化
let lastCachedTrainingId: number | undefined = undefined
// 后台静默刷新 Promise（跨页面导航保持有效）
let silentRefreshPromise: Promise<void> | null = null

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
  const keyword = searchKeyword.value.trim().toLowerCase()
  // 有搜索关键词时，以服务端搜索结果为基础（如果已有结果），否则用本地列表先做即时过滤
  let baseList: MergedItem[]
  if (keyword && serverSearchResults.value.length > 0) {
    // 服务端已返回结果，用服务端数据（已按标题匹配），排除已在合集内的课程
    const excludeIds = collectionCourseIds.value
    baseList = serverSearchResults.value
      .filter(c => !excludeIds.has(c.id))
      .map(c => ({ ...c, _type: 'course' as const }))
    // 合集也加到前面（符合搜索条件的合集）
    const matchedCollections = collectionList.value
      .filter(c => c.name && c.name.toLowerCase().includes(keyword))
      .map(c => ({ ...c, _type: 'collection' as const }))
    baseList = [...matchedCollections, ...baseList]
  } else if (keyword) {
    // 服务端还未返回，先用本地列表即时过滤（仅标题）
    baseList = displayList.value.filter(item => {
      if (item._type === 'collection') {
        return item.name && item.name.toLowerCase().includes(keyword)
      }
      const course = item as MobileCourseVO & { _type: 'course' }
      return course.title && course.title.toLowerCase().includes(keyword)
    })
  } else {
    baseList = displayList.value
  }

  let result = baseList
  // 我的课程筛选（仅对课程生效，纯客户端过滤）
  if (myCourseFilter.value !== null && Object.keys(myCourseStatusMap.value).length > 0) {
    result = result.filter(item => {
      if (item._type === 'collection') return true
      const course = item as MobileCourseVO & { _type: 'course' }
      const status = myCourseStatusMap.value[course.id]?.status
      if (myCourseFilter.value === 'NOT_STUDIED') {
        return !status || status === 'NOT_STUDIED'
      }
      return status === myCourseFilter.value
    })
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
  return result
})

onMounted(async () => {
  // 检查移动端登录状态
  const isLoggedIn = await checkAndRedirectToLogin(route.fullPath)
  if (!isLoggedIn) return

  const tid = trainingId.value
  lastCachedTrainingId = tid

  // 1. 先从 localStorage 恢复缓存数据（秒开）
  const cached = getCachedData(tid)
  if (cached && cached.courses.length > 0) {
    list.value = cached.courses
    collectionList.value = cached.collections || []
    tagList.value = cached.tags || []
    finished.value = true
    noMoreData.value = true
    hasLoaded = true
    currentPage.value = Math.ceil(cached.courses.length / 20)
  }

  // 2. 加载课程标签（轻量请求，始终刷新）
  if (tid) {
    try {
      const tags = await MobileCourseApi.getPublicTagList(tid)
      tagList.value = tags || []
    } catch (error) {
      console.error('[CourseList] 加载课程标签失败:', error)
    }
  }

  // 3. 加载我的课程学习状态
  try {
    const statusList = await MobileCourseApi.getMyCourseStatus(tid)
    const map: Record<number, MyCourseStatusVO> = {}
    for (const item of (statusList || [])) {
      map[item.courseId] = item
    }
    myCourseStatusMap.value = map
  } catch (error) {
    console.error('[CourseList] 课程状态加载异常:', error)
  }

  pageReady = true

  // 4. 如果有缓存数据，不重新加载列表；否则首次加载
  if (!cached || cached.courses.length === 0) {
    if (!hasLoaded) {
      onLoad()
    }
  } else {
    // 有缓存，启动后台静默刷新（检查是否有新数据）
    startSilentRefresh(tid, cached.maxUpdateTime)
  }
})

// 监听搜索关键词变化，防抖后调用后端搜索
watch(searchKeyword, (newVal) => {
  // 清除之前的定时器
  if (searchDebounceTimer) {
    clearTimeout(searchDebounceTimer)
  }
  const keyword = (newVal || '').trim()
  // 清空关键词时，清除服务端搜索结果
  if (!keyword) {
    serverSearchResults.value = []
    serverSearchLoading.value = false
    return
  }
  // 先检查本地是否有匹配结果（即时反馈）
  // 延迟执行服务端搜索，优先响应用户输入
  searchDebounceTimer = window.setTimeout(async () => {
    // 再次检查关键词是否已变化（防止快速输入时的竞态）
    const currentKeyword = searchKeyword.value.trim()
    if (!currentKeyword || currentKeyword !== keyword) return
    
    serverSearchLoading.value = true
    try {
      const tagId = selectedTagId.value ?? undefined
      const results = await MobileCourseApi.getPublicList(trainingId.value, 1, 200, currentKeyword, tagId)
      serverSearchResults.value = results || []
    } catch (error) {
      console.error('服务端搜索失败:', error)
      serverSearchResults.value = []
    } finally {
      serverSearchLoading.value = false
    }
  }, 300) // 300ms 防抖
})

// 请求序列号（防止快速切换标签时的脏数据写入）
let loadRequestSeq = 0

// 选择标签筛选（直接走后台查询，支持翻页）
const selectTag = (tagId: number | null) => {
  // 切换标签时清除缓存（筛选条件变了）
  clearCachedData(trainingId.value)
  // 自增请求序列号，使所有在途请求失效，防止旧标签的脏数据写入
  loadRequestSeq++
  selectedTagId.value = tagId
  // 重置课程列表和分页状态，重新加载
  list.value = []
  currentPage.value = 0
  noMoreData.value = false
  finished.value = false
  isFetching = false
  loading.value = false // 解除 van-list 的 loading 锁定，允许 onLoad 重新触发
  // 重新加载合集列表（合集也按标签过滤）
  loadCollectionList()
  // 等下一帧 Vue 完成状态同步后，触发课程列表重新加载，确保 van-list 内部 watcher 已感知到 reset
  nextTick(() => {
    onLoad()
  })
}

// 加载合集列表（按当前学修班和标签过滤）
const loadCollectionList = async () => {
  const mySeq = loadRequestSeq
  // 8 秒安全超时
  let timeoutHandle: number | null = null
  const timeoutPromise = new Promise<never>((_, reject) => {
    timeoutHandle = window.setTimeout(() => {
      reject(new Error('LOAD_TIMEOUT'))
    }, 8000)
  })
  try {
    const data = await Promise.race([
      MobileCourseApi.getPublicCollectionList(trainingId.value, selectedTagId.value ?? undefined),
      timeoutPromise
    ])
    if (timeoutHandle !== null) {
      clearTimeout(timeoutHandle)
      timeoutHandle = null
    }
    // 仅当未被新的请求失效时才写入
    if (mySeq !== loadRequestSeq) {
      return
    }
    collectionList.value = data || []
  } catch (error) {
    if (mySeq !== loadRequestSeq) {
      return
    }
    if (error instanceof Error && error.message === 'LOAD_TIMEOUT') {
      console.warn('[CourseList][loadCollectionList] 合集列表加载超时')
    } else {
      console.error('[CourseList][loadCollectionList] 加载合集列表失败:', error)
    }
    collectionList.value = []
  }
}

const onLoad = async () => {
  // 页面未初始化完成时不加载（防止 van-list 在 onMounted 异步期间提前触发）
  if (!pageReady) {
    loading.value = false
    return
  }
  // 防止并发调用：用 isFetching 而非 loading.value
  // 原因：van-list 通过 v-model:loading 在触发 @load 前已将 loading 设为 true
  // 所以检查 loading.value 会永远为 true，导致翻页永远被跳过
  if (isFetching || finished.value) {
    return
  }
  isFetching = true
  loading.value = true
  const mySeq = loadRequestSeq
  const tagIdAtStart = selectedTagId.value

  // 8 秒安全超时：避免后端慢/挂起时 loading 状态永远卡住
  let timeoutHandle: number | null = null
  const timeoutPromise = new Promise<never>((_, reject) => {
    timeoutHandle = window.setTimeout(() => {
      reject(new Error('LOAD_TIMEOUT'))
    }, 8000)
  })

  try {
    const nextPage = currentPage.value + 1
    const tagId = tagIdAtStart ?? undefined
    const courseData = await Promise.race([
      MobileCourseApi.getPublicList(trainingId.value, nextPage, 20, undefined, tagId),
      timeoutPromise
    ])
    if (timeoutHandle !== null) {
      clearTimeout(timeoutHandle)
      timeoutHandle = null
    }
    // 已被新请求失效，丢弃数据
    if (mySeq !== loadRequestSeq) {
      return
    }
    if (nextPage === 1) {
      // 首屏：同时加载合集列表（按当前标签过滤）
      await loadCollectionList()
    }
    // 再次校验（loadCollectionList 内部也有校验，但保持防御性）
    if (mySeq !== loadRequestSeq) {
      return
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
    // 写入 localStorage 缓存
    setCachedData(trainingId.value)
  } catch (error) {
    if (mySeq !== loadRequestSeq) {
      return // 已失效，丢弃
    }
    if (error instanceof Error && error.message === 'LOAD_TIMEOUT') {
      console.warn('[CourseList][onLoad] 课程列表加载超时，停止翻页')
    } else {
      console.error('[CourseList][onLoad] 加载课程列表失败:', error)
    }
    noMoreData.value = true
    finished.value = true
  } finally {
    // 重置内部并发标志
    isFetching = false
    // 通知 van-list 加载完成（van-list 检测到 loading=false 后会自动检查是否需要触发下一页）
    if (mySeq === loadRequestSeq) {
      loading.value = false
    }
  }
}

// 后台静默刷新：比较 updateTime 判断是否有新数据，跨页面导航仍保持有效
const startSilentRefresh = (tid: number | undefined, cachedMaxUpdateTime: string) => {
  if (silentRefreshPromise) return // 已有静默刷新在运行
  silentRefreshPromise = (async () => {
    try {
      // 获取第一页课程（最新的20条）
      const [freshCourses, freshCollections] = await Promise.all([
        MobileCourseApi.getPublicList(tid, 1, 200, undefined, selectedTagId.value ?? undefined),
        MobileCourseApi.getPublicCollectionList(tid, selectedTagId.value ?? undefined)
      ])
      // 计算新数据的最大 updateTime
      let freshMaxUpdateTime = ''
      for (const c of (freshCourses || [])) {
        if (c.updateTime && c.updateTime > freshMaxUpdateTime) freshMaxUpdateTime = c.updateTime
      }
      for (const c of (freshCollections || [])) {
        if (c.updateTime && c.updateTime > freshMaxUpdateTime) freshMaxUpdateTime = c.updateTime
      }
      // 比较 updateTime，有新数据才更新
      if (freshMaxUpdateTime > cachedMaxUpdateTime) {
        list.value = freshCourses || []
        collectionList.value = freshCollections || []
        finished.value = (freshCourses || []).length < 200
        currentPage.value = Math.ceil((freshCourses || []).length / 20)
        noMoreData.value = finished.value
        // 更新 localStorage 缓存
        setCachedData(tid)
      }
    } catch {
      // 静默刷新失败不影响现有显示
    } finally {
      silentRefreshPromise = null
    }
  })()
}

onActivated(() => {
  // trainingId 变化时，需要重置并重新加载
  const tid = trainingId.value
  if (tid !== lastCachedTrainingId) {
    lastCachedTrainingId = tid
    hasLoaded = false
    pageReady = false
    list.value = []
    collectionList.value = []
    finished.value = false
    currentPage.value = 0
    noMoreData.value = false
    isFetching = false
    loading.value = false
    // 重新走初始化逻辑
    reinitialize()
    return
  }

  // trainingId 未变：keep-alive 保留了状态，有数据就什么都不做
  if (hasLoaded && pageReady && list.value.length > 0) {
    return
  }

  // 兆底：数据为空但初始化已完成
  if (!hasLoaded && pageReady) {
    onLoad()
  }
})

// trainingId 变化时重新初始化
const reinitialize = async () => {
  const isLoggedIn = await checkAndRedirectToLogin(route.fullPath)
  if (!isLoggedIn) return

  const tid = trainingId.value

  // 尝试从缓存恢复
  const cached = getCachedData(tid)
  if (cached && cached.courses.length > 0) {
    list.value = cached.courses
    collectionList.value = cached.collections || []
    tagList.value = cached.tags || []
    finished.value = true
    noMoreData.value = true
    hasLoaded = true
    currentPage.value = Math.ceil(cached.courses.length / 20)
    pageReady = true
    startSilentRefresh(tid, cached.maxUpdateTime)
    return
  }

  // 无缓存，加载标签
  if (tid) {
    try {
      const tags = await MobileCourseApi.getPublicTagList(tid)
      tagList.value = tags || []
    } catch (error) {
      console.error('[CourseList] 加载标签失败:', error)
    }
  }

  try {
    const statusList = await MobileCourseApi.getMyCourseStatus(tid)
    const map: Record<number, MyCourseStatusVO> = {}
    for (const item of (statusList || [])) {
      map[item.courseId] = item
    }
    myCourseStatusMap.value = map
  } catch (error) {
    console.error('[CourseList] 课程状态加载失败:', error)
  }

  pageReady = true
  if (!hasLoaded) {
    onLoad()
  }
}

onUnmounted(() => {
  if (searchDebounceTimer) {
    clearTimeout(searchDebounceTimer)
    searchDebounceTimer = null
  }
})

// 合集课程分页加载（van-list 的 @load 回调）
const onCollectionLoad = async () => {
  if (!activeCollection.value || collectionLoading.value || collectionFinished.value) {
    collectionLoading.value = false
    return
  }
  collectionLoading.value = true
  // 8 秒安全超时
  let timeoutHandle: number | null = null
  const timeoutPromise = new Promise<never>((_, reject) => {
    timeoutHandle = window.setTimeout(() => {
      reject(new Error('LOAD_TIMEOUT'))
    }, 8000)
  })
  try {
    const nextPage = (collectionCourses.value.length / COLLECTION_PAGE_SIZE) + 1
    const data = await Promise.race([
      MobileCourseApi.getCollectionCourses(
        activeCollection.value.id, Math.ceil(nextPage), COLLECTION_PAGE_SIZE
      ),
      timeoutPromise
    ])
    if (timeoutHandle !== null) {
      clearTimeout(timeoutHandle)
      timeoutHandle = null
    }
    const newCourses = data || []
    collectionCourses.value.push(...newCourses)
    if (newCourses.length < COLLECTION_PAGE_SIZE) {
      collectionFinished.value = true
    }
  } catch (error) {
    if (error instanceof Error && error.message === 'LOAD_TIMEOUT') {
      console.warn('[CourseList][onCollectionLoad] 合集课程加载超时')
    } else {
      console.error('[CourseList][onCollectionLoad] 加载合集课程失败:', error)
    }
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
  min-height: 0; // Flex 子元素必须设置，否则 overflow 不生效
  overflow-y: auto;
  overflow-x: hidden;
  -webkit-overflow-scrolling: touch; // iOS 平滑滚动
  padding: 12px 12px 110px; // 底部留 110px = Tabbar 59px + 提示文字高度(约 42px) + 缓冲，避免被底部 Tabbar 遮挡
  position: relative;
}

// 底部哨兵：1px 高度，跟随内容滚动，IntersectionObserver 监听其是否进入视口
.load-sentinel {
  width: 100%;
  height: 1px;
  pointer-events: none;
}

// 隐藏 van-list 自带的底部状态文字（已用自定义 .list-status-hint 替代）
.list-container :deep(.van-list__finished-text),
.list-container :deep(.van-list__loading) {
  display: none !important;
}

// 列表底部加载状态提示（替代 van-list 默认文字提示）
.list-status-hint {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  padding: 16px 0 8px;
  font-size: 13px;
  color: #a8987a;
  text-align: center;
  user-select: none;

  &.is-loading {
    color: #a64d08;
  }

  &.is-finished {
    color: #c4b89e;

    &::before,
    &::after {
      content: '—';
      margin: 0 8px;
      color: #ddd0bb;
    }
  }

  &.is-more {
    color: #8b775a;

    &::before,
    &::after {
      content: '·';
      margin: 0 8px;
      color: #c4b89e;
    }
  }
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
