<template>
  <div class="buddhism-activity-detail">
    <!-- 顶部导航栏 -->
    <header class="detail-nav">
      <button class="nav-btn" type="button" aria-label="返回" @click="goBack">
        <van-icon name="arrow-left" />
      </button>
      <span class="nav-title">佛事活动详情</span>
      <span class="nav-placeholder"></span>
    </header>

    <main class="scroll-container" v-loading="loading">
      <!-- 封面背景区域 -->
      <section class="hero-section">
        <div class="hero-cover">
          <van-image
            v-if="activity.coverImage"
            :src="activity.coverImage"
            fit="cover"
            class="hero-image"
          />
          <div v-else class="hero-placeholder"></div>
          <!-- 渐变遮罩 -->
          <div class="hero-overlay"></div>
        </div>
        <!-- 标题叠加在封面上 -->
        <h1 class="hero-title">{{ activity.title }}</h1>
      </section>

      <!-- 活动信息卡片 -->
      <section class="info-card">
        <div class="info-item">
          <van-icon name="calendar-o" class="info-icon" />
          <div class="info-content">
            <span class="info-label">活动时间</span>
            <span class="info-value">{{ formatTimeRange(activity.startTime, activity.endTime) }}</span>
          </div>
        </div>
        <div v-if="activity.author" class="info-item">
          <van-icon name="user-o" class="info-icon" />
          <div class="info-content">
            <span class="info-label">发布作者</span>
            <span class="info-value">{{ activity.author }}</span>
          </div>
        </div>
      </section>

      <!-- 图文内容区域 -->
      <section class="content-section">
        <div v-if="activity.content" class="rich-content" v-html="activity.content"></div>
        <div v-else class="empty-content">
          暂无活动详情
        </div>
      </section>

      <!-- 财务信息区域 -->
      <section v-if="activity.showFinance && activity.financeInfo" class="finance-card">
        <h2 class="finance-title">财务信息</h2>
        <div class="finance-contact">
          <div v-if="activity.financeInfo.contactWechatQr" class="qr-box">
            <van-image :src="activity.financeInfo.contactWechatQr" fit="cover" />
            <span>财务联系人微信</span>
          </div>
          <div class="contact-info">
            <p v-if="activity.financeInfo.contactName">
              <b>联系人</b>
              <span>{{ activity.financeInfo.contactName }}</span>
            </p>
            <p v-if="activity.financeInfo.contactPhone">
              <b>联系电话</b>
              <a :href="`tel:${activity.financeInfo.contactPhone}`">{{ activity.financeInfo.contactPhone }}</a>
            </p>
          </div>
        </div>

        <div class="account-info">
          <p v-if="activity.financeInfo.accountName">
            <b>户名</b>
            <span>{{ activity.financeInfo.accountName }}</span>
          </p>
          <p v-if="activity.financeInfo.bankCardNo">
            <b>卡号</b>
            <span>{{ activity.financeInfo.bankCardNo }}</span>
          </p>
          <p v-if="activity.financeInfo.bankName">
            <b>开户行</b>
            <span>{{ activity.financeInfo.bankName }}</span>
          </p>
          <p v-if="activity.financeInfo.bankAccountNo">
            <b>账号</b>
            <span>{{ activity.financeInfo.bankAccountNo }}</span>
          </p>
        </div>

        <div v-if="activity.financeInfo.corporateQr" class="corporate-qr">
          <van-image :src="activity.financeInfo.corporateQr" fit="cover" />
          <span>对公收款码</span>
        </div>
      </section>

      <!-- 底部占位 -->
      <div class="bottom-spacer"></div>
    </main>

    <MobileTabbar active="/mobile/buddhism" />
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { MobileBuddhismActivityApi, MobileBuddhismActivityDetailVO } from '@/api/fabaosi/mobile-buddhism-activity'
import MobileTabbar from './components/MobileTabbar.vue'

defineOptions({ name: 'MobileBuddhismActivityDetail' })

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const activity = ref<MobileBuddhismActivityDetailVO>({} as MobileBuddhismActivityDetailVO)

// 格式化时间范围
const formatTimeRange = (startTime?: string, endTime?: string) => {
  if (!startTime && !endTime) return '暂无时间'
  const fmtDate = (dateStr?: string) => {
    if (!dateStr) return ''
    const date = new Date(dateStr)
    const year = date.getFullYear()
    const month = String(date.getMonth() + 1).padStart(2, '0')
    const day = String(date.getDate()).padStart(2, '0')
    return `${year}年${month}月${day}日`
  }
  const start = fmtDate(startTime)
  const end = fmtDate(endTime)
  if (start && end && start !== end) {
    return `${start} 至 ${end}`
  }
  return start || end
}

const loadDetail = async (id: number) => {
  if (!id) return
  loading.value = true
  try {
    activity.value = await MobileBuddhismActivityApi.getDetail(id)
  } finally {
    loading.value = false
  }
}

const goBack = () => router.push('/mobile/buddhism')

onMounted(() => loadDetail(Number(route.params.id)))
watch(
  () => route.params.id,
  (id) => loadDetail(Number(id))
)
</script>

<style scoped lang="scss">
.buddhism-activity-detail {
  position: relative;
  height: 100vh;
  overflow: hidden;
  background: #f7f8fa;
  color: #333;
}

// 顶部导航
.detail-nav {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 20;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 44px;
  padding: 0 16px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid rgba(0, 0, 0, 0.06);
}

.nav-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  padding: 0;
  border: 0;
  border-radius: 50%;
  background: transparent;
  color: #333;
  font-size: 20px;

  &:active {
    background: rgba(0, 0, 0, 0.05);
  }
}

.nav-title {
  font-size: 17px;
  font-weight: 600;
  color: #333;
}

.nav-placeholder {
  width: 32px;
}

// 滚动容器
.scroll-container {
  height: 100%;
  padding-top: 44px;
  padding-bottom: 60px;
  overflow-y: auto;
  overflow-x: hidden;
  -webkit-overflow-scrolling: touch;

  &::-webkit-scrollbar {
    display: none;
  }
  -ms-overflow-style: none;
  scrollbar-width: none;
}

// 封面英雄区域
.hero-section {
  position: relative;
  width: 100%;
  height: 260px;
  overflow: hidden;
}

.hero-cover {
  position: absolute;
  inset: 0;
}

.hero-image {
  display: block;
  width: 100%;
  height: 100%;

  :deep(img) {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
}

.hero-placeholder {
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #f5e6d3 0%, #e8d5c0 100%);
}

.hero-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(
    to bottom,
    rgba(0, 0, 0, 0.05) 0%,
    rgba(0, 0, 0, 0.1) 40%,
    rgba(0, 0, 0, 0.5) 100%
  );
}

.hero-title {
  position: absolute;
  bottom: 20px;
  left: 16px;
  right: 16px;
  z-index: 2;
  margin: 0;
  color: #fff;
  font-size: 24px;
  font-weight: 700;
  line-height: 1.35;
  text-shadow: 0 2px 8px rgba(0, 0, 0, 0.3);
  word-break: break-word;
}

// 活动信息卡片
.info-card {
  margin: -20px 16px 0;
  position: relative;
  z-index: 3;
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.info-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 10px 0;

  &:not(:last-child) {
    border-bottom: 1px solid #f5f5f5;
  }
}

.info-icon {
  flex-shrink: 0;
  font-size: 20px;
  color: #8B4513;
  margin-top: 2px;
}

.info-content {
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
}

.info-label {
  font-size: 12px;
  color: #999;
}

.info-value {
  font-size: 15px;
  color: #333;
  font-weight: 500;
  word-break: break-word;
}

// 图文内容
.content-section {
  margin: 16px;
}

.rich-content {
  color: #333;
  font-size: 15px;
  line-height: 1.8;
  word-break: break-word;

  :deep(*) {
    max-width: 100%;
  }

  :deep(p) {
    margin: 12px 0;
  }

  :deep(img) {
    display: block;
    max-width: 100%;
    height: auto;
    margin: 16px auto;
    border-radius: 8px;
  }

  :deep(a) {
    color: #8B4513;
  }

  :deep(blockquote) {
    margin: 16px 0;
    padding: 10px 14px;
    border-left: 3px solid #8B4513;
    background: #faf6f0;
    color: #666;
  }

  :deep(table) {
    width: 100%;
    margin: 14px 0;
    border-collapse: collapse;
    border-radius: 8px;
    overflow: hidden;
  }

  :deep(td),
  :deep(th) {
    padding: 8px;
    border: 1px solid #eee;
  }
}

.empty-content {
  padding: 20px;
  border: 1px dashed #ddd;
  border-radius: 12px;
  color: #999;
  font-size: 15px;
  line-height: 1.7;
  text-align: center;
  background: #fafafa;
}

// 底部占位
.bottom-spacer {
  height: 20px;
}

// 财务信息卡片
.finance-card {
  margin: 16px;
  padding: 18px;
  background: #fffdfa;
  border: 1px solid #eadfce;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(80, 50, 25, 0.08);

  .finance-title {
    margin: 0 0 14px;
    font-size: 16px;
    font-weight: 700;
    color: #2f2118;
  }
}

.finance-contact {
  display: flex;
  gap: 14px;
  align-items: center;
}

.qr-box,
.corporate-qr {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  color: #8a7869;
  font-size: 12px;

  :deep(.van-image) {
    width: 108px;
    height: 108px;
    overflow: hidden;
    border: 1px solid #eadfce;
    border-radius: 8px;
  }
}

.contact-info,
.account-info {
  min-width: 0;
  flex: 1;

  p {
    display: flex;
    justify-content: space-between;
    gap: 12px;
    padding: 9px 0;
    border-bottom: 1px solid #f0e5d8;
    line-height: 1.5;
  }

  b {
    flex: 0 0 68px;
    color: #8a7869;
    font-weight: 500;
  }

  span,
  a {
    min-width: 0;
    flex: 1;
    color: #2f2118;
    text-align: right;
    word-break: break-all;
  }
}

.account-info {
  margin-top: 12px;
}

.corporate-qr {
  margin-top: 16px;
}
</style>
