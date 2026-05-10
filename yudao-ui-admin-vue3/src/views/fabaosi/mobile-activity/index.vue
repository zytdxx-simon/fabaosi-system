<template>
  <div class="mobile-activity-list">
    <header class="top-bar">
      <button class="icon-btn" type="button" aria-label="返回" @click="goBack">
        <van-icon name="arrow-left" />
      </button>
      <div class="top-title">寺院活动</div>
      <button class="icon-btn" type="button" aria-label="更多">
        <van-icon name="ellipsis" />
      </button>
    </header>

    <section class="list-toolbar">
      <div class="content-count">{{ total }} 篇内容</div>
      <button class="sort-btn" type="button" @click="toggleSortOrder">
        <span class="sort-icon" :class="{ asc: sortOrder === 'asc' }">
          <i></i>
          <i></i>
          <i></i>
        </span>
        <span>{{ sortOrder === 'desc' ? '倒序' : '正序' }}</span>
      </button>
    </section>

    <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
      <van-list
        v-model:loading="loading"
        :finished="finished"
        finished-text="没有更多内容"
        @load="onLoad"
      >
        <div class="activity-feed">
          <article
            v-for="activity in displayList"
            :key="activity.id"
            class="activity-item"
            @click="goToDetail(activity.id)"
          >
            <div class="activity-copy">
              <h3 class="activity-title">{{ activity.title }}</h3>
              <div class="activity-meta">
                <span>{{ formatDate(activity.createTime) }}</span>
                <span>参与{{ activity.participantCount || 0 }}</span>
              </div>
            </div>

            <div class="thumb-wrap">
              <van-image
                v-if="activity.coverImage"
                :src="activity.coverImage"
                fit="cover"
                class="thumb-image"
              />
              <div v-else class="thumb-placeholder">暂无</div>
            </div>
          </article>
        </div>

        <van-empty
          v-if="!loading && displayList.length === 0"
          description="暂无活动内容"
          class="empty-state"
        />
      </van-list>
    </van-pull-refresh>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, onActivated } from 'vue'
import { useRouter } from 'vue-router'
import { MobileActivityApi, MobileActivityVO } from '@/api/fabaosi/mobile-activity'

defineOptions({ name: 'MobileActivityList' })

type SortOrder = 'desc' | 'asc'

const router = useRouter()
const list = ref<MobileActivityVO[]>([])
const loading = ref(false)
const finished = ref(false)
const refreshing = ref(false)
const pageNo = ref(1)
const pageSize = 10
const sortOrder = ref<SortOrder>('desc')
const total = ref(0)
let hasLoaded = false // 标记是否已经加载过数据

const displayList = computed(() => {
  const sorted = [...list.value]
  sorted.sort((a, b) => {
    const timeA = new Date(a.createTime || 0).getTime()
    const timeB = new Date(b.createTime || 0).getTime()
    return sortOrder.value === 'desc' ? timeB - timeA : timeA - timeB
  })
  return sorted
})

const onLoad = async () => {
  // 如果已经加载完成所有数据，不再加载
  if (finished.value) {
    loading.value = false
    return
  }

  try {
    const data = await MobileActivityApi.getPublicList({
      pageNo: pageNo.value,
      pageSize
    })
    total.value = data.total || 0

    if (refreshing.value) {
      // 下拉刷新：替换数据
      list.value = data.list || []
      refreshing.value = false
    } else if (pageNo.value === 1) {
      // 首次加载：替换数据
      list.value = data.list || []
    } else {
      // 加载更多：追加数据
      list.value.push(...(data.list || []))
    }

    loading.value = false
    hasLoaded = true

    // 判断是否还有更多数据
    if (list.value.length >= data.total || (data.list || []).length === 0) {
      finished.value = true
    } else {
      pageNo.value++
    }
  } catch (error) {
    console.error('加载活动列表失败:', error)
    loading.value = false
    finished.value = true
    refreshing.value = false
  }
}

const onRefresh = async () => {
  list.value = []
  total.value = 0
  pageNo.value = 1
  finished.value = false
  hasLoaded = false
  await onLoad()
}

// 组件激活时重置状态（针对 keep-alive）
onActivated(() => {
  if (hasLoaded) {
    list.value = []
    total.value = 0
    pageNo.value = 1
    finished.value = false
    hasLoaded = false
    onLoad()
  }
})

const toggleSortOrder = () => {
  sortOrder.value = sortOrder.value === 'desc' ? 'asc' : 'desc'
}

const formatDate = (value?: string) => {
  if (!value) return ''
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return value
  const year = date.getFullYear()
  const month = `${date.getMonth() + 1}`.padStart(2, '0')
  const day = `${date.getDate()}`.padStart(2, '0')
  return `${year}-${month}-${day}`
}

const goBack = () => {
  router.back()
}

const goToDetail = (id: number) => {
  router.push(`/mobile/activity/detail/${id}`)
}
</script>

<style scoped lang="scss">
.mobile-activity-list {
  min-height: 100vh;
  background: #1b1b1b;
  color: #f3f3f3;
}

.top-bar {
  position: sticky;
  top: 0;
  z-index: 10;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 92px;
  padding: 28px 18px 0;
  background: #5a5a5a;
}

.top-title {
  font-size: 22px;
  font-weight: 500;
  letter-spacing: 1px;
}

.icon-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  padding: 0;
  border: 0;
  background: transparent;
  color: #f5f5f5;
  font-size: 28px;
}

.list-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24px 22px 18px;
  background: #1b1b1b;
}

.content-count {
  font-size: 26px;
  font-weight: 600;
  color: #f2f2f2;
}

.sort-btn {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  border: 0;
  padding: 0;
  background: transparent;
  color: #969696;
  font-size: 18px;
}

.sort-icon {
  display: inline-flex;
  flex-direction: column;
  gap: 4px;

  i {
    display: block;
    height: 2px;
    background: currentColor;
    border-radius: 999px;

    &:nth-child(1) {
      width: 24px;
    }

    &:nth-child(2) {
      width: 18px;
    }

    &:nth-child(3) {
      width: 12px;
    }
  }

  &.asc {
    transform: rotate(180deg);
  }
}

.activity-feed {
  padding-bottom: 28px;
}

.activity-item {
  display: flex;
  align-items: flex-start;
  gap: 18px;
  padding: 22px 22px 26px;
  background: #1b1b1b;

  &:active {
    background: #303030;
  }
}

.activity-copy {
  flex: 1;
  min-width: 0;
}

.activity-title {
  margin: 0;
  color: #ececec;
  font-size: 22px;
  font-weight: 500;
  line-height: 1.45;
  word-break: break-word;
  display: -webkit-box;
  overflow: hidden;
  text-overflow: ellipsis;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}

.activity-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 14px;
  margin-top: 12px;
  color: #7d7d7d;
  font-size: 16px;
  line-height: 1.4;
}

.thumb-wrap {
  flex: 0 0 110px;
  width: 110px;
  height: 82px;
  border-radius: 6px;
  overflow: hidden;
  background: #353535;
}

.thumb-image,
.thumb-placeholder {
  width: 100%;
  height: 100%;
}

.thumb-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  color: #9a9a9a;
  font-size: 14px;
}

.empty-state {
  padding-top: 80px;
}

:deep(.van-empty__description) {
  color: #8c8c8c;
}

:deep(.van-list__finished-text),
:deep(.van-pull-refresh__head) {
  color: #8c8c8c;
}
</style>
