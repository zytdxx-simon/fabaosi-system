<template>
  <div class="mobile-activity-list">
    <!-- 顶部头部区域 -->
    <header class="activity-header">
      <h1 class="header-title">寺院活动</h1>
      <p class="header-subtitle">共修共学 增长福慧</p>
    </header>

    <!-- 分类筛选栏 -->
    <div class="category-tabs">
      <van-tabs v-model:active="activeCategory" sticky animated swipeable @change="onCategoryChange">
        <van-tab title="全部" name="all" />
        <van-tab 
          v-for="dict in activityTypeDicts" 
          :key="dict.value" 
          :title="dict.label" 
          :name="dict.value" 
        />
      </van-tabs>
    </div>

    <!-- 字典未加载提示 -->
    <div v-if="activityTypeDicts.length === 0" class="dict-loading">
      <van-loading size="24px" vertical>加载中...</van-loading>
    </div>

    <!-- 活动列表 -->
    <div class="list-container">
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
              class="activity-card"
              @click="goToDetail(activity.id)"
            >
              <!-- 封面图 -->
              <div class="card-cover">
                <van-image
                  v-if="activity.coverImage"
                  :src="activity.coverImage"
                  fit="cover"
                  class="cover-image"
                />
                <div v-else class="cover-placeholder">
                  <van-icon name="photo-o" size="40" />
                </div>
                <!-- 状态标签 -->
                <span v-if="activity.status" class="status-badge" :class="activity.status">
                  {{ getStatusText(activity.status) }}
                </span>
              </div>

              <!-- 内容区 -->
              <div class="card-content">
                <h3 class="card-title">{{ activity.title }}</h3>

                <!-- 时间 -->
                <div class="card-time">
                  <van-icon name="calendar-o" />
                  <span>{{ formatTimeRange(activity.startTime, activity.endTime) }}</span>
                </div>

                <!-- 地点 -->
                <div class="card-location">
                  <van-icon name="location-o" />
                  <span>{{ activity.location || '地点待定' }}</span>
                </div>

                <!-- 底部信息 -->
                <div class="card-footer">
                  <div class="card-tags">
                    <van-tag v-if="activity.activityType" type="primary" size="medium" plain>
                      {{ getActivityTypeLabel(activity.activityType) }}
                    </van-tag>
                  </div>
                  <div class="card-participants">
                    {{ activity.registeredCount || 0 }}/{{ activity.participantCount || 0 }}人
                  </div>
                </div>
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

    <!-- 底部导航栏 -->
    <van-tabbar v-model="activeTab" :placeholder="false" active-color="#a64d08" inactive-color="#6f5f52" @change="onTabChange">
      <van-tabbar-item icon="fire-o" name="/mobile/buddhism">佛事</van-tabbar-item>
      <van-tabbar-item icon="calendar-o" name="/mobile/activity/list">活动</van-tabbar-item>
      <van-tabbar-item icon="notes-o" name="/mobile/training">培训</van-tabbar-item>
      <van-tabbar-item icon="friends-o" name="/mobile/recruit">招聘</van-tabbar-item>
      <van-tabbar-item icon="contact" name="/mobile/profile">我的</van-tabbar-item>
    </van-tabbar>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, onActivated, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { MobileActivityApi, MobileActivityVO } from '@/api/fabaosi/mobile-activity'
import { isMobileTokenValid } from '@/utils/mobile-auth'

defineOptions({ name: 'MobileActivityList' })

const router = useRouter()
const route = useRoute()
const list = ref<MobileActivityVO[]>([])
const loading = ref(false)
const finished = ref(false)
const refreshing = ref(false)
const pageNo = ref(1)
const pageSize = 10
const total = ref(0)
const activeCategory = ref('all')
const activeTab = ref('/mobile/activity/list')
let hasLoaded = false

// 活动分类字典数据（通过 app-api 免登录获取）
const activityTypeDicts = ref<{ label: string; value: string }[]>([])

// 通过 app-api 公开接口获取字典数据（无需登录）
const loadDictData = async () => {
  try {
    const appBaseUrl = import.meta.env.VITE_BASE_URL + '/app-api'
    const response = await fetch(`${appBaseUrl}/system/dict-data/type?type=fabaosi_activity_type`)
    const result = await response.json()
    if (result.code === 0 || result.code === 200) {
      activityTypeDicts.value = (result.data || []).map((item: any) => ({
        label: item.label,
        value: item.value
      }))
    }
  } catch (error) {
    console.error('加载活动分类字典失败:', error)
  }
}

onMounted(async () => {
  await loadDictData()
  if (!hasLoaded) {
    onLoad()
  }
})

// 状态文本映射
const statusTextMap: Record<string, string> = {
  REGISTRATION_OPEN: '报名中',
  UPCOMING: '即将开始',
  REGISTRATION_CLOSED: '结束报名'
}

const displayList = computed(() => {
  return [...list.value]
})

const onLoad = async () => {
  if (finished.value) {
    loading.value = false
    return
  }

  try {
    const params: any = {
      pageNo: pageNo.value,
      pageSize
    }

    // 如果选择了分类，添加筛选条件
    if (activeCategory.value !== 'all') {
      params.activityType = activeCategory.value
    }

    const data = await MobileActivityApi.getPublicList(params)
    total.value = data.total || 0

    if (refreshing.value) {
      list.value = data.list || []
      refreshing.value = false
    } else if (pageNo.value === 1) {
      list.value = data.list || []
    } else {
      list.value.push(...(data.list || []))
    }

    loading.value = false
    hasLoaded = true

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

const onCategoryChange = () => {
  // 切换分类时重新加载
  list.value = []
  total.value = 0
  pageNo.value = 1
  finished.value = false
  onLoad()
}

const getStatusText = (status?: string): string => {
  if (!status) return ''
  return statusTextMap[status] || status
}

const getActivityTypeLabel = (value?: string): string => {
  if (!value) return ''
  const dict = activityTypeDicts.value.find(item => item.value === value)
  return dict ? dict.label : value
}

const formatTimeRange = (startTime?: string, endTime?: string): string => {
  if (!startTime && !endTime) return '时间待定'
  
  const formatDate = (dateStr?: string): string => {
    if (!dateStr) return ''
    const date = new Date(dateStr)
    if (Number.isNaN(date.getTime())) return dateStr
    const year = date.getFullYear()
    const month = `${date.getMonth() + 1}`.padStart(2, '0')
    const day = `${date.getDate()}`.padStart(2, '0')
    return `${year}年${month}月${day}日`
  }

  const startStr = formatDate(startTime)
  const endStr = formatDate(endTime)

  if (startStr && endStr) {
    return `${startStr} - ${endStr}`
  }
  return startStr || endStr || '时间待定'
}

const goBack = () => {
  router.back()
}

const goToDetail = (id: number) => {
  router.push(`/mobile/activity/detail/${id}`)
}

const onTabChange = (name: string) => {
  // 点击"我的"需要检查登录状态
  if (name === '/mobile/profile') {
    if (!isMobileTokenValid()) {
      // 未登录，跳转到登录页
      router.push('/mobile/user/login?redirect=' + encodeURIComponent('/mobile/profile'))
      return
    }
  }
  
  // 如果点击的是当前页，刷新数据
  if (name === '/mobile/activity/list') {
    onRefresh()
  } else {
    // 否则跳转到其他页面
    router.push(name)
  }
}
</script>

<style scoped lang="scss">
.mobile-activity-list {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f7f8fa;
}

// 顶部头部区域
.activity-header {
  flex-shrink: 0;
  background: linear-gradient(135deg, #f5e6d3 0%, #faf3eb 100%);
  padding: 40px 20px 30px;
  text-align: center;

  .header-title {
    margin: 0 0 8px;
    font-size: 28px;
    font-weight: 600;
    color: #5c3d2e;
    letter-spacing: 2px;
  }

  .header-subtitle {
    margin: 0;
    font-size: 14px;
    color: #8b7355;
    letter-spacing: 1px;
  }
}

// 分类标签栏
.category-tabs {
  flex-shrink: 0;
  background: #fff;

  :deep(.van-tabs__wrap) {
    background: #fff;
  }

  :deep(.van-tabs__nav) {
    background: #fff;
    padding: 0 10px;
  }

  :deep(.van-tab) {
    color: #666;
    font-size: 15px;
    padding: 0 12px;
  }

  :deep(.van-tab--active) {
    color: #8B4513;
    font-weight: 600;
  }

  :deep(.van-tabs__line) {
    background: #8B4513;
  }
}

// 列表容器 - 关键:设置可滚动区域
.list-container {
  flex: 1;
  overflow-y: auto;
  -webkit-overflow-scrolling: touch;
  padding-bottom: 50px; // 为底部导航栏留出空间
}

// 字典加载提示
.dict-loading {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 40px 0;
  background: #fff;
}

// 活动列表
.activity-feed {
  padding: 16px;
}

// 活动卡片
.activity-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  margin-bottom: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  transition: transform 0.2s, box-shadow 0.2s;

  &:active {
    transform: scale(0.98);
    box-shadow: 0 1px 4px rgba(0, 0, 0, 0.1);
  }
}

// 封面图
.card-cover {
  position: relative;
  width: 100%;
  height: 200px;
  background: #f0f0f0;
  overflow: hidden;

  .cover-image {
    width: 100%;
    height: 100%;
  }

  .cover-placeholder {
    width: 100%;
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #ccc;
  }
}

// 状态标签
.status-badge {
  position: absolute;
  top: 12px;
  left: 12px;
  padding: 6px 14px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
  color: #fff;
  backdrop-filter: blur(4px);

  &.REGISTRATION_OPEN {
    background: linear-gradient(135deg, #52c41a 0%, #389e0d 100%);
  }

  &.UPCOMING {
    background: linear-gradient(135deg, #faad14 0%, #d48806 100%);
  }

  &.REGISTRATION_CLOSED {
    background: rgba(0, 0, 0, 0.5);
  }
}

// 卡片内容
.card-content {
  padding: 16px;
}

.card-title {
  margin: 0 0 12px;
  font-size: 18px;
  font-weight: 600;
  color: #333;
  line-height: 1.4;
  display: -webkit-box;
  overflow: hidden;
  text-overflow: ellipsis;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}

.card-time,
.card-location {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 8px;
  font-size: 14px;
  color: #666;

  :deep(.van-icon) {
    font-size: 16px;
    color: #999;
  }
}

.card-location {
  margin-bottom: 12px;
}

// 卡片底部
.card-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;
}

.card-tags {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;

  :deep(.van-tag) {
    border-radius: 12px;
    padding: 4px 10px;
  }
}

.card-participants {
  font-size: 14px;
  color: #999;
  font-weight: 500;
}

// 空状态
.empty-state {
  padding-top: 80px;
}

:deep(.van-empty__description) {
  color: #999;
}

:deep(.van-list__finished-text),
:deep(.van-pull-refresh__head) {
  color: #999;
}

// 底部导航栏
:deep(.van-tabbar) {
  position: fixed;
  right: 0;
  bottom: 0;
  left: 0;
  z-index: 100;
  height: 56px;
  background: #fffdfa;
  border-top: 1px solid #eee5d8;
  box-shadow: none;
}

:deep(.van-tabbar-item) {
  color: #6f5f52;
  font-size: 11px;
}

:deep(.van-tabbar-item__icon) {
  margin-bottom: 3px;
  font-size: 20px;
}

:deep(.van-tabbar-item--active) {
  color: #a64d08;
  background: transparent;

  .van-tabbar-item__text {
    font-weight: 700;
  }
}

@media (min-width: 480px) {
  :deep(.van-tabbar) {
    right: 50%;
    left: 50%;
    width: min(420px, 100vw);
    transform: translateX(-50%);
  }
}
</style>
