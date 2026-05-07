<template>
  <div class="mobile-activity-detail" v-loading="loading">
    <!-- 封面图 -->
    <div v-if="activity.coverImage" class="cover-image-wrapper">
      <van-image
        :src="activity.coverImage"
        width="100%"
        height="220"
        fit="cover"
      />
    </div>

    <!-- 活动基本信息 -->
    <van-cell-group inset class="info-group">
      <div class="activity-title-section">
        <h1 class="activity-title">{{ activity.title }}</h1>
        <p v-if="activity.author" class="activity-author">
          <van-icon name="user-o" /> {{ activity.author }}
        </p>
      </div>

      <van-cell title="参与人数" :value="`${activity.participantCount || 0}人`">
        <template #icon>
          <van-icon name="friends-o" color="#1989fa" size="20" />
        </template>
      </van-cell>

      <van-cell v-if="activity.needAccommodation" title="住宿安排">
        <template #value>
          <van-tag type="success" size="medium">提供住宿</van-tag>
        </template>
      </van-cell>

      <van-cell v-if="activity.hasRegistrationForm" title="报名状态">
        <template #value>
          <van-tag type="primary" size="medium">开放报名</van-tag>
        </template>
      </van-cell>
    </van-cell-group>

    <!-- 图文内容 -->
    <van-cell-group inset v-if="activity.graphicContent" class="content-group">
      <div class="section-header">
        <h2 class="section-title">活动详情</h2>
      </div>
      <div class="rich-content" v-html="activity.graphicContent"></div>
    </van-cell-group>

    <!-- 分享提示 -->
    <van-cell-group inset class="share-group">
      <div class="share-tip">
        <van-icon name="share-o" size="20" />
        <span>点击右上角可分享给好友</span>
      </div>
    </van-cell-group>

    <!-- 底部操作栏 -->
    <van-action-bar>
      <van-action-bar-icon
        icon="share-o"
        text="分享"
        @click="handleShare"
      />
      <van-action-bar-button
        v-if="activity.hasRegistrationForm"
        type="danger"
        text="立即报名"
        @click="goToRegistration"
      />
      <van-action-bar-button
        v-else
        type="primary"
        text="返回列表"
        @click="goBack"
      />
    </van-action-bar>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { MobileActivityApi, MobileActivityVO } from '@/api/fabaosi/mobile-activity'
import { showToast } from 'vant'

defineOptions({ name: 'MobileActivityDetail' })

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const activity = ref<MobileActivityVO>({} as MobileActivityVO)

onMounted(async () => {
  const id = Number(route.params.id)
  if (!id) {
    showToast('活动ID无效')
    return
  }

  loading.value = true
  try {
    activity.value = await MobileActivityApi.getPublicDetail(id)
  } catch (error) {
    console.error('加载活动详情失败:', error)
    showToast('加载失败，请重试')
  } finally {
    loading.value = false
  }
})

const goToRegistration = () => {
  router.push(`/mobile/activity/registration/${activity.value.id}`)
}

const goBack = () => {
  router.back()
}

const handleShare = () => {
  showToast('请使用右上角分享')
}
</script>

<style scoped lang="scss">
.mobile-activity-detail {
  min-height: 100vh;
  background: #f5f5f5;
  padding-bottom: 60px;

  .cover-image-wrapper {
    width: 100%;
    overflow: hidden;
  }

  .info-group {
    margin: 12px;

    .activity-title-section {
      padding: 20px 16px 16px;
      background: white;

      .activity-title {
        margin: 0 0 12px 0;
        font-size: 22px;
        font-weight: bold;
        color: #333;
        line-height: 1.4;
      }

      .activity-author {
        margin: 0;
        font-size: 14px;
        color: #666;
        display: flex;
        align-items: center;
        gap: 4px;
      }
    }
  }

  .content-group {
    margin: 12px;
    padding: 16px;
    background: white;
    border-radius: 12px;

    .section-header {
      margin-bottom: 16px;
      padding-bottom: 12px;
      border-bottom: 2px solid #1989fa;

      .section-title {
        margin: 0;
        font-size: 18px;
        font-weight: bold;
        color: #333;
      }
    }

    .rich-content {
      font-size: 15px;
      line-height: 1.8;
      color: #666;

      :deep(img) {
        max-width: 100%;
        height: auto;
        border-radius: 8px;
        margin: 12px 0;
      }

      :deep(p) {
        margin: 12px 0;
      }
    }
  }

  .share-group {
    margin: 12px;

    .share-tip {
      padding: 16px;
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 8px;
      color: #666;
      font-size: 14px;
    }
  }
}
</style>
