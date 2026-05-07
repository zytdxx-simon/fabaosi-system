<template>
  <div class="mobile-activity-list">
    <!-- 顶部标题 -->
    <div class="page-header">
      <h1 class="page-title">法报寺活动</h1>
      <p class="page-subtitle">精选禅修活动，共修佛法</p>
    </div>

    <!-- 搜索栏 -->
    <van-search
      v-model="searchText"
      placeholder="搜索活动标题"
      show-action
      @search="onSearch"
      @cancel="onCancel"
    >
      <template #action>
        <div @click="onSearch">搜索</div>
      </template>
    </van-search>

    <!-- 活动列表 -->
    <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
      <van-list
        v-model:loading="loading"
        :finished="finished"
        finished-text="没有更多活动了"
        @load="onLoad"
      >
        <div
          v-for="activity in list"
          :key="activity.id"
          class="activity-card"
          @click="goToDetail(activity.id)"
        >
          <!-- 封面图 -->
          <div class="card-image-wrapper">
            <van-image
              v-if="activity.coverImage"
              :src="activity.coverImage"
              fit="cover"
              class="card-image"
            />
            <div v-else class="card-image-placeholder">
              <van-icon name="photo" size="40" color="#ccc" />
            </div>
          </div>

          <!-- 活动信息 -->
          <div class="card-content">
            <h3 class="card-title">{{ activity.title }}</h3>
            <p v-if="activity.author" class="card-author">
              <van-icon name="user-o" /> {{ activity.author }}
            </p>
            
            <!-- 标签 -->
            <div class="card-tags">
              <van-tag type="success" size="medium" v-if="activity.needAccommodation">
                提供住宿
              </van-tag>
              <van-tag type="primary" size="medium" v-if="activity.hasRegistrationForm">
                可报名
              </van-tag>
            </div>

            <!-- 底部信息 -->
            <div class="card-footer">
              <span class="participant-count">
                <van-icon name="friends-o" />
                {{ activity.participantCount || 0 }}人参与
              </span>
              <van-icon name="arrow" class="arrow-icon" />
            </div>
          </div>
        </div>

        <!-- 空状态 -->
        <van-empty
          v-if="!loading && list.length === 0"
          description="暂无活动"
        />
      </van-list>
    </van-pull-refresh>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { MobileActivityApi, MobileActivityVO } from '@/api/fabaosi/mobile-activity'

defineOptions({ name: 'MobileActivityList' })

const router = useRouter()
const list = ref<MobileActivityVO[]>([])
const loading = ref(false)
const finished = ref(false)
const refreshing = ref(false)
const searchText = ref('')
const pageNo = ref(1)
const pageSize = 10

const onLoad = async () => {
  try {
    const data = await MobileActivityApi.getPublicList({
      pageNo: pageNo.value,
      pageSize: pageSize,
      title: searchText.value || undefined
    })
    
    if (refreshing.value) {
      list.value = data.list || []
      refreshing.value = false
    } else {
      list.value.push(...(data.list || []))
    }
    
    loading.value = false
    
    if (list.value.length >= data.total) {
      finished.value = true
    } else {
      pageNo.value++
    }
  } catch (error) {
    console.error('加载活动列表失败:', error)
    loading.value = false
    finished.value = true
  }
}

const onRefresh = async () => {
  list.value = []
  pageNo.value = 1
  finished.value = false
  await onLoad()
}

const onSearch = () => {
  list.value = []
  pageNo.value = 1
  finished.value = false
  onLoad()
}

const onCancel = () => {
  searchText.value = ''
  onSearch()
}

const goToDetail = (id: number) => {
  router.push(`/mobile/activity/detail/${id}`)
}
</script>

<style scoped lang="scss">
.mobile-activity-list {
  min-height: 100vh;
  background: #f5f5f5;
  padding-bottom: 20px;

  .page-header {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    padding: 30px 20px 20px;
    text-align: center;
    color: white;

    .page-title {
      margin: 0 0 8px 0;
      font-size: 24px;
      font-weight: bold;
    }

    .page-subtitle {
      margin: 0;
      font-size: 14px;
      opacity: 0.9;
    }
  }

  .activity-card {
    background: white;
    margin: 12px;
    border-radius: 12px;
    overflow: hidden;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
    transition: transform 0.2s;

    &:active {
      transform: scale(0.98);
    }

    .card-image-wrapper {
      width: 100%;
      height: 180px;
      overflow: hidden;

      .card-image {
        width: 100%;
        height: 100%;
      }

      .card-image-placeholder {
        width: 100%;
        height: 100%;
        background: #f0f0f0;
        display: flex;
        align-items: center;
        justify-content: center;
      }
    }

    .card-content {
      padding: 16px;

      .card-title {
        margin: 0 0 12px 0;
        font-size: 18px;
        font-weight: bold;
        color: #333;
        line-height: 1.4;
        overflow: hidden;
        text-overflow: ellipsis;
        display: -webkit-box;
        -webkit-line-clamp: 2;
        -webkit-box-orient: vertical;
      }

      .card-author {
        margin: 0 0 12px 0;
        font-size: 14px;
        color: #666;
        display: flex;
        align-items: center;
        gap: 4px;
      }

      .card-tags {
        display: flex;
        gap: 8px;
        margin-bottom: 12px;
        flex-wrap: wrap;
      }

      .card-footer {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding-top: 12px;
        border-top: 1px solid #f0f0f0;

        .participant-count {
          font-size: 13px;
          color: #999;
          display: flex;
          align-items: center;
          gap: 4px;
        }

        .arrow-icon {
          color: #ccc;
          font-size: 16px;
        }
      }
    }
  }
}
</style>
