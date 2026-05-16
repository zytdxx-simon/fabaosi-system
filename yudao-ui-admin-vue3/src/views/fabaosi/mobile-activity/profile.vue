<template>
  <div class="mobile-profile">
    <!-- 顶部导航栏 -->
    <header class="profile-header">
      <h1 class="header-title">我的</h1>
      <span class="header-setting" @click="goToSettings">设置</span>
    </header>

    <!-- 可滚动区域 -->
    <main class="scroll-container">
      <!-- 用户信息卡片 -->
      <section class="user-card">
        <div class="user-info">
          <div class="user-avatar">
            <van-icon name="user-circle-o" size="48" color="#d4a853" />
          </div>
          <div class="user-detail">
            <div class="user-name">{{ userInfo.name || '未知用户' }}</div>
            <div v-if="userInfo.nickname" class="user-dharma">法名：{{ userInfo.nickname }}</div>
            <div class="user-phone">{{ userInfo.mobile || '' }}</div>
          </div>
          <button class="edit-btn" @click="goToEdit">编辑</button>
        </div>
      </section>

      <!-- 统计数字行 -->
      <section class="stats-row">
        <div class="stat-item">
          <span class="stat-num">{{ stats.activityCount }}</span>
          <span class="stat-label">报名活动</span>
        </div>
        <div class="stat-item">
          <span class="stat-num">{{ stats.trainingCount }}</span>
          <span class="stat-label">参与培训</span>
        </div>
        <div class="stat-item">
          <span class="stat-num">{{ stats.volunteerCount }}</span>
          <span class="stat-label">志工服务</span>
        </div>
      </section>

      <!-- 功能图标网格 -->
      <section class="feature-grid">
        <div class="grid-card">
          <div
            v-for="item in featureItems"
            :key="item.label"
            class="grid-item"
            @click="onFeatureClick(item)"
          >
            <div class="grid-icon" :style="{ background: item.bgColor }">
              <van-icon :name="item.icon" :color="item.iconColor" size="22" />
            </div>
            <span class="grid-label">{{ item.label }}</span>
          </div>
        </div>
      </section>

      <!-- 我的报名 -->
      <section class="my-registrations">
        <div class="section-header">
          <h3 class="section-title">我的报名</h3>
          <span class="section-more" @click="viewAllRegistrations">查看全部</span>
        </div>
        <div v-if="mySubmissions.length > 0" class="registration-list">
          <div
            v-for="item in mySubmissions"
            :key="item.id"
            class="registration-item"
            @click="goToActivityDetail(item.activityId)"
          >
            <div class="item-info">
              <h4 class="item-title">{{ item.activityTitle }}</h4>
              <p class="item-time">{{ formatTimeRange(item.startTime, item.endTime) }}</p>
            </div>
            <span class="item-status" :class="item.status">{{ getStatusLabel(item.status) }}</span>
          </div>
        </div>
        <div v-else class="empty-registrations">
          <van-empty description="暂无报名记录" />
        </div>
      </section>

      <!-- 退出登录 -->
      <div class="logout-section">
        <button class="logout-btn" @click="onLogout">退出登录</button>
      </div>

      <!-- 底部留白 -->
      <div class="bottom-spacer"></div>
    </main>

    <!-- 底部导航栏 -->
    <van-tabbar v-model="activeTab" active-color="#D4A853" inactive-color="#999" @change="onTabChange">
      <van-tabbar-item icon="fire-o" name="/mobile/buddhism">佛事</van-tabbar-item>
      <van-tabbar-item icon="calendar-o" name="/mobile/activity/list">活动</van-tabbar-item>
      <van-tabbar-item icon="notes-o" name="/mobile/training">培训</van-tabbar-item>
      <van-tabbar-item icon="friends-o" name="/mobile/recruit">招聘</van-tabbar-item>
      <van-tabbar-item icon="contact" name="/mobile/profile">我的</van-tabbar-item>
    </van-tabbar>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { showToast, showConfirmDialog } from 'vant'
import { MobileProfileApi, type UserProfileVO, type MySubmissionVO } from '@/api/fabaosi/mobile-profile'
import { MobileAuthApi } from '@/api/fabaosi/mobile-auth'
import { removeMobileToken, isMobileTokenValid, getCurrentUser } from '@/utils/mobile-auth'

defineOptions({ name: 'MobileProfile' })

const router = useRouter()
const loading = ref(false)
const userInfo = ref<UserProfileVO>({
  userId: 0,
  name: '',
  mobile: '',
  nickname: '',
  gender: '',
  birthday: '',
  buddhistExperience: '',
  avatar: ''
})
const mySubmissions = ref<MySubmissionVO[]>([])
const activeTab = ref('/mobile/profile')

// 统计数据（暂时用模拟数据，后续对接后端）
const stats = reactive({
  activityCount: 0,
  trainingCount: 0,
  volunteerCount: 0
})

// 功能网格项
interface FeatureItem {
  label: string
  icon: string
  iconColor: string
  bgColor: string
  path?: string
}
const featureItems: FeatureItem[] = [
  { label: '我的报名', icon: 'orders-o', iconColor: '#666', bgColor: '#f5f5f5' },
  { label: '住宿申请', icon: 'home-o', iconColor: '#e07c3c', bgColor: '#fef4e8' },
  { label: '培训记录', icon: 'bookmark-o', iconColor: '#52b69a', bgColor: '#e8f5f0' },
  { label: '功德记录', icon: 'like-o', iconColor: '#5b8def', bgColor: '#e8f0fe' },
  { label: '账号设置', icon: 'setting-o', iconColor: '#666', bgColor: '#f5f5f5' },
  { label: '帮助中心', icon: 'question-o', iconColor: '#e05252', bgColor: '#fde8e8' }
]

// 加载用户信息
const loadUserInfo = async () => {
  try {
    userInfo.value = await MobileProfileApi.getProfile()
    // 从token中获取额外信息
    const currentUser = getCurrentUser()
    if (currentUser && !userInfo.value.name) {
      userInfo.value.name = currentUser.name || ''
      userInfo.value.mobile = currentUser.mobile || ''
    }
  } catch (error) {
    console.error('加载用户信息失败:', error)
    // 尝试从本地缓存获取
    const currentUser = getCurrentUser()
    if (currentUser) {
      userInfo.value.name = currentUser.name || ''
      userInfo.value.mobile = currentUser.mobile || ''
    }
  }
}

// 加载我的报名列表
const loadMySubmissions = async () => {
  try {
    mySubmissions.value = await MobileProfileApi.getMySubmissions(20)
    stats.activityCount = mySubmissions.value.length
  } catch (error) {
    console.error('加载报名列表失败:', error)
  }
}

onMounted(async () => {
  // 检查登录状态
  if (!isMobileTokenValid()) {
    router.push('/mobile/user/login?redirect=' + encodeURIComponent('/mobile/profile'))
    return
  }
  
  loading.value = true
  await Promise.all([loadUserInfo(), loadMySubmissions()])
  loading.value = false
})

// 状态标签映射
const getStatusLabel = (status: string): string => {
  const map: Record<string, string> = {
    PENDING: '待确认',
    APPROVED: '已确认',
    REJECTED: '已拒绝'
  }
  return map[status] || '待确认'
}

// 时间格式化
const formatTimeRange = (startTime?: string, endTime?: string): string => {
  if (!startTime && !endTime) return ''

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
  return startStr || endStr || ''
}

// 底部导航切换
const onTabChange = (name: string) => {
  if (name === '/mobile/profile') return // 当前页面
  router.push(name)
}

// 功能项点击
const onFeatureClick = (item: FeatureItem) => {
  if (item.path) {
    router.push(item.path)
  } else {
    showToast(item.label + '功能开发中')
  }
}

// 跳转设置
const goToSettings = () => {
  showToast('设置功能开发中')
}

// 跳转编辑
const goToEdit = () => {
  showToast('编辑功能开发中')
}

// 查看全部报名
const viewAllRegistrations = () => {
  showToast('查看全部报名')
}

// 跳转活动详情
const goToActivityDetail = (activityId: number) => {
  if (activityId) {
    router.push(`/mobile/activity/detail/${activityId}`)
  }
}

// 退出登录
const onLogout = async () => {
  try {
    await showConfirmDialog({
      title: '确认退出',
      message: '确定要退出登录吗？',
      confirmButtonText: '确认退出',
      cancelButtonText: '取消',
      confirmButtonColor: '#e74c3c',
      teleport: 'body'
    })
  } catch {
    return // 取消
  }

  try {
    await MobileAuthApi.logout()
  } catch (error) {
    console.error('退出登录失败:', error)
  }

  removeMobileToken()
  showToast({
    message: '已退出登录',
    duration: 1000
  })
  // 跳转到登录页
  setTimeout(() => {
    window.location.href = '/mobile/user/login'
  }, 1000)
}
</script>

<style scoped lang="scss">
.mobile-profile {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f7f8fa;
}

// 顶部导航栏
.profile-header {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  padding: 16px 20px;
  background: #fff;

  .header-title {
    margin: 0;
    font-size: 18px;
    font-weight: 600;
    color: #333;
  }

  .header-setting {
    position: absolute;
    right: 20px;
    font-size: 14px;
    color: #999;
    cursor: pointer;

    &:active {
      opacity: 0.6;
    }
  }
}

// 滚动容器
.scroll-container {
  flex: 1;
  overflow-y: auto;
  -webkit-overflow-scrolling: touch;
  padding-bottom: 50px;
}

// 用户信息卡片
.user-card {
  margin: 12px 16px;
  background: linear-gradient(135deg, #f8f4ed 0%, #faf6f0 100%);
  border-radius: 16px;
  padding: 20px;

  .user-info {
    display: flex;
    align-items: center;
    position: relative;
  }

  .user-avatar {
    flex-shrink: 0;
    width: 56px;
    height: 56px;
    border-radius: 50%;
    background: #fff;
    display: flex;
    align-items: center;
    justify-content: center;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  }

  .user-detail {
    flex: 1;
    margin-left: 14px;

    .user-name {
      font-size: 18px;
      font-weight: 600;
      color: #333;
      margin-bottom: 4px;
    }

    .user-dharma {
      font-size: 13px;
      color: #8b7355;
      margin-bottom: 2px;
    }

    .user-phone {
      font-size: 13px;
      color: #999;
    }
  }

  .edit-btn {
    flex-shrink: 0;
    padding: 6px 16px;
    font-size: 13px;
    color: #8b7355;
    background: #fff;
    border: 1px solid #d4c5a0;
    border-radius: 20px;
    cursor: pointer;

    &:active {
      background: #f5e6d3;
    }
  }
}

// 统计数字行
.stats-row {
  display: flex;
  margin: 0 16px 12px;
  background: #fff;
  border-radius: 12px;
  padding: 16px 0;

  .stat-item {
    flex: 1;
    display: flex;
    flex-direction: column;
    align-items: center;
    border-right: 1px solid #f0f0f0;

    &:last-child {
      border-right: none;
    }

    .stat-num {
      font-size: 22px;
      font-weight: 700;
      color: #333;
      margin-bottom: 4px;
    }

    .stat-label {
      font-size: 12px;
      color: #999;
    }
  }
}

// 功能图标网格
.feature-grid {
  margin: 0 16px 12px;

  .grid-card {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    background: #fff;
    border-radius: 12px;
    padding: 16px 8px;

    .grid-item {
      display: flex;
      flex-direction: column;
      align-items: center;
      padding: 12px 4px;
      cursor: pointer;

      &:active {
        opacity: 0.7;
      }

      .grid-icon {
        width: 44px;
        height: 44px;
        border-radius: 12px;
        display: flex;
        align-items: center;
        justify-content: center;
        margin-bottom: 8px;
      }

      .grid-label {
        font-size: 12px;
        color: #666;
      }
    }
  }
}

// 我的报名
.my-registrations {
  margin: 0 16px;

  .section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 10px;
    padding: 0 4px;

    .section-title {
      margin: 0;
      font-size: 16px;
      font-weight: 600;
      color: #333;
    }

    .section-more {
      font-size: 13px;
      color: #d4a853;
      cursor: pointer;

      &:active {
        opacity: 0.6;
      }
    }
  }

  .registration-list {
    background: #fff;
    border-radius: 12px;
    overflow: hidden;

    .registration-item {
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 14px 16px;
      border-bottom: 1px solid #f5f5f5;
      cursor: pointer;

      &:last-child {
        border-bottom: none;
      }

      &:active {
        background: #fafafa;
      }

      .item-info {
        flex: 1;
        min-width: 0;

        .item-title {
          margin: 0 0 4px;
          font-size: 15px;
          font-weight: 500;
          color: #333;
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;
        }

        .item-time {
          margin: 0;
          font-size: 12px;
          color: #999;
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;
        }
      }

      .item-status {
        flex-shrink: 0;
        margin-left: 12px;
        padding: 4px 12px;
        border-radius: 12px;
        font-size: 12px;
        font-weight: 500;

        &.PENDING {
          background: #fff7e6;
          color: #d48806;
        }

        &.APPROVED {
          background: #e8f5e9;
          color: #389e0d;
        }

        &.REJECTED {
          background: #fde8e8;
          color: #cf1322;
        }
      }
    }
  }

  .empty-registrations {
    background: #fff;
    border-radius: 12px;
    padding: 20px;
  }
}

// 退出登录
.logout-section {
  margin: 24px 16px;
  display: flex;
  justify-content: center;

  .logout-btn {
    padding: 12px 48px;
    font-size: 15px;
    font-weight: 500;
    color: #fff;
    background: linear-gradient(135deg, #e74c3c 0%, #c0392b 100%);
    border: none;
    border-radius: 24px;
    cursor: pointer;
    box-shadow: 0 4px 12px rgba(231, 76, 60, 0.3);

    &:active {
      background: linear-gradient(135deg, #c0392b 0%, #a93226 100%);
      transform: scale(0.98);
    }
  }
}

// 底部留白
.bottom-spacer {
  height: 20px;
}

// 底部导航栏
:deep(.van-tabbar) {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  z-index: 100;
  background: #fff;
  box-shadow: 0 -2px 8px rgba(0, 0, 0, 0.08);
}

:deep(.van-tabbar-item--active) {
  background: linear-gradient(180deg, #f8f4ed 0%, #faf6f0 100%);

  .van-tabbar-item__icon {
    color: #D4A853 !important;
  }

  .van-tabbar-item__text {
    color: #D4A853 !important;
    font-weight: 600;
  }
}
</style>
