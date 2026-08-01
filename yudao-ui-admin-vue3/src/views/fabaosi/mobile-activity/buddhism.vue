<template>
  <div class="mobile-buddhism">
    <main class="page-content">
      <section class="panel schedule-panel">
        <h2>佛事安排</h2>
        <van-empty v-if="!loading && activities.length === 0" description="暂无佛事活动" />
        <button
          v-for="item in activities"
          :key="item.id"
          class="schedule-item"
          type="button"
          @click="goToActivityDetail(item.id)"
        >
          <div class="schedule-content">
            <h3 class="schedule-title">{{ item.title }}</h3>
            <div class="schedule-info">
              <span class="schedule-time">{{ formatDate(item.createTime) }}</span>
              <span v-if="item.author" class="schedule-author">{{ item.author }}</span>
            </div>
          </div>
          <img v-if="item.coverImage" class="schedule-image" :src="item.coverImage" :alt="item.title" />
          <div v-else class="schedule-image-placeholder"></div>
        </button>
      </section>
    </main>

    <MobileTabbar active="/mobile/buddhism" />
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { MobileBuddhismActivityApi, MobileBuddhismActivityVO } from '@/api/fabaosi/mobile-buddhism-activity'
import MobileTabbar from './components/MobileTabbar.vue'

defineOptions({ name: 'MobileBuddhism' })

const router = useRouter()
const loading = ref(false)
const activities = ref<MobileBuddhismActivityVO[]>([])

const loadList = async () => {
  loading.value = true
  try {
    activities.value = await MobileBuddhismActivityApi.getList()
  } finally {
    loading.value = false
  }
}

const goToActivityDetail = (id: number) => {
  router.push(`/mobile/buddhism/activity-detail/${id}`)
}

// 格式化日期（兼容数字时间戳和字符串，适配 iOS Safari）
const formatDate = (dateStr?: string | number) => {
  if (!dateStr) return ''
  // 数字时间戳直接解析（所有浏览器兼容）
  if (typeof dateStr === 'number') {
    const date = new Date(dateStr)
    if (isNaN(date.getTime())) return String(dateStr)
    const year = date.getFullYear()
    const month = String(date.getMonth() + 1).padStart(2, '0')
    const day = String(date.getDate()).padStart(2, '0')
    return `${year}-${month}-${day}`
  }
  const str = String(dateStr).replace('T', ' ').replace(/-/g, '/')
  const date = new Date(str)
  if (isNaN(date.getTime())) {
    const parts = String(dateStr).split(/[-\s:]/)
    const y = Number(parts[0])
    const m = Number(parts[1])
    const d = Number(parts[2])
    if (!isNaN(y) && !isNaN(m) && !isNaN(d)) {
      return `${y}-${String(m).padStart(2, '0')}-${String(d).padStart(2, '0')}`
    }
    return String(dateStr).split(' ')[0] || String(dateStr)
  }
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

onMounted(loadList)
</script>

<style scoped lang="scss">
.mobile-buddhism {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f8f2e8;
  color: #2f2118;
}

.page-content {
  flex: 1;
  padding-top: 12px;
  padding-bottom: 72px;
  overflow-y: auto;
}

.panel {
  margin: 0 16px 22px;
  padding: 16px 14px;
  background: #fffdfa;
  border: 1px solid #eadfce;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(80, 50, 25, 0.08);

  h2 {
    position: relative;
    margin: 0 0 14px;
    padding-left: 10px;
    font-size: 16px;
    font-weight: 700;

    &::before {
      position: absolute;
      left: 0;
      top: 2px;
      width: 3px;
      height: 16px;
      border-radius: 2px;
      background: #b35b08;
      content: '';
    }
  }
}

.schedule-panel {
  margin-bottom: 18px;
}

.schedule-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  width: 100%;
  min-height: 80px;
  margin-top: 12px;
  padding: 12px;
  border: 0;
  border-radius: 8px;
  background: transparent;
  color: inherit;
  text-align: left;
  border-bottom: 1px solid #e8e8e8;

  &:last-child {
    border-bottom: none;
  }
}

.schedule-content {
  flex: 1;
  min-width: 0;
}

.schedule-title {
  margin: 0 0 8px;
  font-size: 15px;
  font-weight: 600;
  line-height: 1.5;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.schedule-info {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 12px;
  color: #999;
}

.schedule-time,
.schedule-author {
  white-space: nowrap;
}

.schedule-image {
  flex-shrink: 0;
  width: 90px;
  height: 68px;
  object-fit: cover;
  border-radius: 6px;
}

.schedule-image-placeholder {
  flex-shrink: 0;
  width: 90px;
  height: 68px;
  background: #f0f0f0;
  border-radius: 6px;
}
</style>
