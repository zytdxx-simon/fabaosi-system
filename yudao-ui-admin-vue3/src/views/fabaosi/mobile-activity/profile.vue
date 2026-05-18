<template>
  <div class="mobile-profile">
    <header class="profile-header">
      <h1 class="header-title">我的</h1>
     <!-- <button class="setting-btn" type="button" @click="goToSettings">设置</button>-->
    </header>

    <main class="scroll-container" v-loading="loading">
      <section class="user-card">
        <div class="user-info">
          <div class="avatar-wrap">
            <span class="avatar-symbol">🙏</span>
          </div>
          <div class="user-detail">
            <div class="user-name">{{ userInfo.name || '张居士' }}</div>
            <div class="user-dharma">法名：{{ userInfo.nickname || '净心' }}</div>
            <div class="user-phone">{{ maskMobile(userInfo.mobile) || '138****8888' }}</div>
          </div>
          <button class="edit-btn" type="button" @click="goToEdit">编辑</button>
        </div>

        <div class="stats-row">
          <div class="stat-item">
            <span class="stat-num">{{ displayStats.activityCount }}</span>
            <span class="stat-label">报名活动</span>
          </div>
          <div class="stat-item">
            <span class="stat-num">{{ displayStats.trainingCount }}</span>
            <span class="stat-label">参与培训</span>
          </div>
          <div class="stat-item">
            <span class="stat-num">{{ displayStats.volunteerCount }}</span>
            <span class="stat-label">志工服务</span>
          </div>
        </div>
      </section>
    <!-- 
      <section class="feature-card" aria-label="个人功能">
        <button
          v-for="item in featureItems"
          :key="item.label"
          class="feature-item"
          type="button"
          @click="onFeatureClick(item)"
        >
          <van-icon class="feature-icon" :class="item.className" :name="item.icon" />
          <span class="feature-label">{{ item.label }}</span>
        </button>
      </section>
    -->
      <section class="content-card">
        <div class="section-header">
          <h2 class="section-title">我的报名</h2>
          <button class="section-action" type="button" @click="viewAllRegistrations">查看全部</button>
        </div>
        <div class="record-list">
          <button
            v-for="item in displayRegistrations"
            :key="item.id"
            class="record-item"
            type="button"
            @click="viewSubmissionDetail(item)"
          >
            <span class="record-main">
              <strong class="record-title">{{ item.title }}</strong>
              <span class="record-desc">{{ item.time }}</span>
            </span>
            <span class="status-pill" :class="item.statusType">{{ item.statusLabel }}</span>
          </button>
        </div>
      </section>

      <section class="content-card">
        <div class="section-header">
          <h2 class="section-title">住宿申请</h2>
          <button class="section-action" type="button" @click="applyAccommodation">申请住宿</button>
        </div>
        <div class="record-list compact">
          <button
            v-for="item in accommodationRecords"
            :key="item.id"
            class="record-item"
            type="button"
            @click="applyAccommodation"
          >
            <span class="record-main">
              <strong class="record-title">{{ item.title }}</strong>
              <span class="record-desc">
                入住：{{ item.checkIn }}
                <span class="inline-gap">离寺：{{ item.checkOut }}</span>
              </span>
              <span v-if="item.bedPath" class="record-desc bed-path">床位：{{ item.bedPath }}</span>
            </span>
            <span class="status-pill" :class="getAccommodationStatusType(item.status)">{{ item.status }}</span>
          </button>
        </div>
      </section>

      <section class="content-card feedback-card">
        <div class="section-header">
          <h2 class="section-title">培训反馈</h2>
        </div>
        <div class="feedback-panel">
          <div class="feedback-top">
            <strong class="record-title">净缘培训班</strong>
            <span class="status-group">
              <span class="status-pill excellent">优秀</span>
              <span class="status-pill finished">已结业</span>
            </span>
          </div>
          <div class="record-desc">结业时间：2024年12月</div>
          <p class="feedback-text">法师评语：学习认真，积极参与课堂讨论，修行态度端正。</p>
        </div>
      </section>

      <div class="logout-section">
        <button class="logout-btn" type="button" @click="onLogout">退出登录</button>
      </div>

      <div class="bottom-spacer"></div>
    </main>

    <transition name="logout-fade">
      <div v-if="showLogoutConfirm" class="logout-mask" @click.self="cancelLogout">
        <section
          class="logout-dialog"
          role="dialog"
          aria-modal="true"
          aria-labelledby="logoutDialogTitle"
        >
          <div class="logout-dialog-icon">
            <van-icon name="warning-o" />
          </div>
          <h2 id="logoutDialogTitle" class="logout-dialog-title">确认退出登录？</h2>
          <p class="logout-dialog-text">退出后需要重新登录，才能查看个人报名和资料。</p>
          <div class="logout-dialog-actions">
            <button
              class="logout-dialog-btn cancel"
              type="button"
              :disabled="logoutLoading"
              @click="cancelLogout"
            >
              取消
            </button>
            <button
              class="logout-dialog-btn confirm"
              type="button"
              :disabled="logoutLoading"
              @click="confirmLogout"
            >
              {{ logoutLoading ? '退出中...' : '确认退出' }}
            </button>
          </div>
        </section>
      </div>
    </transition>

    <!-- 报名详情弹层 -->
    <transition name="logout-fade">
      <div v-if="showDetailDialog" class="logout-mask" @click.self="closeDetailDialog">
        <section
          class="logout-dialog detail-dialog"
          role="dialog"
          aria-modal="true"
          aria-labelledby="detailDialogTitle"
        >
          <div class="detail-dialog-header">
            <h2 id="detailDialogTitle" class="detail-dialog-title">{{ detailData.activityTitle }}</h2>
            <span class="status-pill" :class="detailData.statusType">{{ detailData.statusLabel }}</span>
          </div>
          
          <div class="detail-dialog-content">
            <div v-if="detailData.fieldValues && detailData.fieldValues.length > 0" class="detail-fields">
              <div v-for="field in detailData.fieldValues" :key="field.fieldCode" class="detail-field-item">
                <div class="detail-field-label">{{ field.fieldName }}</div>
                <div class="detail-field-value">{{ field.fieldValue || '-' }}</div>
              </div>
            </div>
            <div v-else class="detail-empty">暂无报名信息</div>
            
            <div v-if="detailData.rejectReason" class="detail-reject-reason">
              <div class="detail-field-label">拒绝原因</div>
              <div class="detail-field-value reject">{{ detailData.rejectReason }}</div>
            </div>
          </div>

          <div class="detail-dialog-actions">
            <button
              class="logout-dialog-btn confirm"
              type="button"
              @click="closeDetailDialog"
            >
              关闭
            </button>
          </div>
        </section>
      </div>
    </transition>

    <van-tabbar
      v-model="activeTab"
      active-color="#a64d08"
      inactive-color="#6f5f52"
      @change="onTabChange"
    >
      <van-tabbar-item icon="fire-o" name="/mobile/buddhism">佛事</van-tabbar-item>
      <van-tabbar-item icon="calendar-o" name="/mobile/activity/list">活动</van-tabbar-item>
      <van-tabbar-item icon="notes-o" name="/mobile/training">培训</van-tabbar-item>
      <van-tabbar-item icon="friends-o" name="/mobile/recruit">招聘</van-tabbar-item>
      <van-tabbar-item icon="contact" name="/mobile/profile">我的</van-tabbar-item>
    </van-tabbar>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, onActivated, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { showToast, showLoadingToast, closeToast } from 'vant'
import { MobileProfileApi, type MySubmissionVO, type UserProfileVO, type MySubmissionDetailVO, type MyAccommodationVO } from '@/api/fabaosi/mobile-profile'
import { MobileAuthApi } from '@/api/fabaosi/mobile-auth'
import { getCurrentUser, isMobileTokenValid, removeMobileToken } from '@/utils/mobile-auth'

defineOptions({ name: 'MobileProfile' })

interface FeatureItem {
  label: string
  icon: string
  className: string
  path?: string
}

interface RegistrationDisplay {
  id: string | number
  activityId: number
  title: string
  time: string
  statusLabel: string
  statusType: string
}

const router = useRouter()
const loading = ref(false)
const logoutLoading = ref(false)
const showLogoutConfirm = ref(false)
const activeTab = ref('/mobile/profile')

// 报名详情弹层
const showDetailDialog = ref(false)
const detailData = reactive({
  id: 0,
  activityTitle: '',
  statusLabel: '',
  statusType: '',
  rejectReason: '',
  fieldValues: [] as Array<{ fieldCode: string; fieldName: string; fieldValue: string }>
})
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
const myAccommodations = ref<MyAccommodationVO[]>([])

const stats = reactive({
  activityCount: 0,
  trainingCount: 0,
  volunteerCount: 0
})

const featureItems: FeatureItem[] = [
  { label: '我的报名', icon: 'orders-o', className: 'clipboard' },
  { label: '住宿申请', icon: 'wap-home-o', className: 'home' },
  { label: '培训记录', icon: 'notes-o', className: 'books' },
  { label: '功德记录', icon: 'like-o', className: 'pray' },
  { label: '账号设置', icon: 'setting-o', className: 'gear' },
  { label: '帮助中心', icon: 'question-o', className: 'help' }
]

const fallbackRegistrations: RegistrationDisplay[] = [
  {
    id: 'sample-1',
    activityId: 0,
    title: '春季禅修营',
    time: '2025年4月15日 - 4月21日',
    statusLabel: '已确认',
    statusType: 'confirmed'
  },
  {
    id: 'sample-2',
    activityId: 0,
    title: '净信培训班',
    time: '2025年3月 - 2025年9月',
    statusLabel: '学习中',
    statusType: 'learning'
  },
  {
    id: 'sample-3',
    activityId: 0,
    title: '浴佛节法会',
    time: '2025年5月12日',
    statusLabel: '待确认',
    statusType: 'pending'
  }
]

const accommodationRecords = computed(() => {
  if (!myAccommodations.value.length) {
    return []
  }
  
  return myAccommodations.value.slice(0, 3).map(item => ({
    id: item.id,
    title: `${item.activityName} - ${item.guestName}`,
    checkIn: formatDate(item.checkInDate),
    checkOut: formatDate(item.checkOutDate),
    status: getAccommodationStatusLabel(item.status),
    bedPath: item.bedPath
  }))
})

const displayStats = computed(() => ({
  activityCount: stats.activityCount || 3,
  trainingCount: stats.trainingCount || 1,
  volunteerCount: stats.volunteerCount || 5
}))

const displayRegistrations = computed<RegistrationDisplay[]>(() => {
  if (!mySubmissions.value.length) {
    return fallbackRegistrations
  }

  return mySubmissions.value.slice(0, 3).map((item) => ({
    id: item.id,
    activityId: item.activityId,
    title: item.activityTitle,
    time: formatTimeRange(item.startTime, item.endTime),
    statusLabel: getStatusLabel(item.status),
    statusType: getStatusType(item.status)
  }))
})

const loadUserInfo = async () => {
  try {
    userInfo.value = await MobileProfileApi.getProfile()
    const currentUser = getCurrentUser()
    if (currentUser && !userInfo.value.name) {
      userInfo.value.name = currentUser.name || ''
      userInfo.value.mobile = currentUser.mobile || ''
    }
  } catch (error) {
    console.error('加载用户信息失败:', error)
    const currentUser = getCurrentUser()
    if (currentUser) {
      userInfo.value.name = currentUser.name || ''
      userInfo.value.mobile = currentUser.mobile || ''
    }
  }
}

const loadMySubmissions = async () => {
  try {
    mySubmissions.value = await MobileProfileApi.getMySubmissions(20)
    stats.activityCount = mySubmissions.value.length
  } catch (error) {
    console.error('加载报名列表失败:', error)
  }
}

const loadMyAccommodations = async () => {
  try {
    myAccommodations.value = await MobileProfileApi.getMyAccommodations(20)
  } catch (error) {
    console.error('加载住宿申请列表失败:', error)
  }
}

const formatDate = (dateStr?: string): string => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  if (Number.isNaN(date.getTime())) return dateStr
  const year = date.getFullYear()
  const month = date.getMonth() + 1
  const day = date.getDate()
  return `${year}年${month}月${day}日`
}

const getAccommodationStatusLabel = (status: string): string => {
  const map: Record<string, string> = {
    PENDING: '待审核',
    APPROVED: '已审核通过',
    REJECTED: '已拒绝',
    ARRANGED: '已安排'
  }
  return map[status] || '待审核'
}

const getAccommodationStatusType = (status: string): string => {
  const map: Record<string, string> = {
    PENDING: 'pending',
    APPROVED: 'confirmed',
    REJECTED: 'rejected',
    ARRANGED: 'confirmed'
  }
  return map[status] || 'pending'
}

onMounted(async () => {
  if (!isMobileTokenValid()) {
    router.push('/mobile/user/login?redirect=' + encodeURIComponent('/mobile/profile'))
    return
  }

  loading.value = true
  await Promise.all([loadUserInfo(), loadMySubmissions(), loadMyAccommodations()])
  loading.value = false
})

// 页面激活时刷新数据（从编辑页面返回时）
onActivated(async () => {
  if (isMobileTokenValid()) {
    loading.value = true
    await Promise.all([loadUserInfo(), loadMySubmissions(), loadMyAccommodations()])
    loading.value = false
  }
})

const maskMobile = (mobile?: string): string => {
  if (!mobile) return ''
  return mobile.replace(/^(\d{3})\d{4}(\d{4})$/, '$1****$2')
}

const getStatusLabel = (status: string): string => {
  const map: Record<string, string> = {
    PENDING: '待确认',
    APPROVED: '已确认',
    REJECTED: '已拒绝'
  }
  return map[status] || '待确认'
}

const getStatusType = (status: string): string => {
  const map: Record<string, string> = {
    PENDING: 'pending',
    APPROVED: 'confirmed',
    REJECTED: 'rejected'
  }
  return map[status] || 'pending'
}

const formatTimeRange = (startTime?: string, endTime?: string): string => {
  if (!startTime && !endTime) return ''

  const formatDate = (dateStr?: string, omitYear = false): string => {
    if (!dateStr) return ''
    const date = new Date(dateStr)
    if (Number.isNaN(date.getTime())) return dateStr
    const year = date.getFullYear()
    const month = date.getMonth() + 1
    const day = date.getDate()
    return omitYear ? `${month}月${day}日` : `${year}年${month}月${day}日`
  }

  const startDate = startTime ? new Date(startTime) : null
  const endDate = endTime ? new Date(endTime) : null
  const sameYear =
    startDate &&
    endDate &&
    !Number.isNaN(startDate.getTime()) &&
    !Number.isNaN(endDate.getTime()) &&
    startDate.getFullYear() === endDate.getFullYear()

  const startStr = formatDate(startTime)
  const endStr = formatDate(endTime, Boolean(sameYear))

  if (startStr && endStr) {
    return `${startStr} - ${endStr}`
  }
  return startStr || endStr || ''
}

const onTabChange = (name: string) => {
  if (name === '/mobile/profile') return
  router.push(name)
}

const onFeatureClick = (item: FeatureItem) => {
  if (item.label === '我的报名') {
    document.querySelector('.content-card')?.scrollIntoView({ behavior: 'smooth', block: 'start' })
    return
  }

  if (item.label === '账号设置') {
    goToSettings()
    return
  }

  if (item.path) {
    router.push(item.path)
    return
  }

  showToast(`${item.label}功能开发中`)
}

const goToSettings = () => {
  showToast('设置功能开发中')
}

const goToEdit = () => {
  router.push('/mobile/profile/edit')
}

const viewAllRegistrations = () => {
  showToast('查看全部报名')
}

// 查看报名详情
const viewSubmissionDetail = async (item: RegistrationDisplay) => {
  showLoadingToast({ message: '加载中...', forbidClick: true, duration: 0 })
  
  try {
    const detail = await MobileProfileApi.getSubmissionDetail(Number(item.id))
    
    detailData.id = detail.id
    detailData.activityTitle = detail.activityTitle
    detailData.rejectReason = detail.rejectReason || ''
    detailData.fieldValues = detail.fieldValues || []
    
    // 转换状态显示
    const statusMap: Record<string, { label: string; type: string }> = {
      'PENDING': { label: '待确认', type: 'pending' },
      'APPROVED': { label: '已确认', type: 'confirmed' },
      'REJECTED': { label: '已拒绝', type: 'rejected' }
    }
    const statusInfo = statusMap[detail.status] || { label: detail.status, type: 'pending' }
    detailData.statusLabel = statusInfo.label
    detailData.statusType = statusInfo.type
    
    showDetailDialog.value = true
  } catch (error) {
    console.error('获取报名详情失败:', error)
    showToast('加载失败，请重试')
  } finally {
    closeToast()
  }
}

// 关闭详情弹层
const closeDetailDialog = () => {
  showDetailDialog.value = false
}

const applyAccommodation = () => {
  showToast('住宿申请功能开发中')
}

const goToActivityDetail = (activityId: number) => {
  if (activityId) {
    router.push(`/mobile/activity/detail/${activityId}`)
  }
}

const onLogout = () => {
  showLogoutConfirm.value = true
}

const cancelLogout = () => {
  if (logoutLoading.value) return
  showLogoutConfirm.value = false
}

const confirmLogout = async () => {
  if (logoutLoading.value) return
  logoutLoading.value = true
  try {
    await MobileAuthApi.logout()
  } catch (error) {
    console.error('退出登录失败:', error)
  }

  removeMobileToken()
  showLogoutConfirm.value = false
  showToast({
    message: '已退出登录',
    duration: 1000
  })
  setTimeout(() => {
    window.location.href = '/mobile/user/login'
  }, 1000)
  logoutLoading.value = false
}
</script>

<style scoped lang="scss">
.mobile-profile {
  position: relative;
  display: flex;
  flex-direction: column;
  height: 100vh;
  overflow: hidden;
  background: #fbfaf5;
  color: #17130f;
}

.profile-header {
  position: relative;
  z-index: 2;
  display: flex;
  flex-shrink: 0;
  align-items: center;
  justify-content: center;
  height: 52px;
  padding: 0 18px;
  background: rgba(255, 255, 255, 0.94);
  border-bottom: 1px solid #eee6d7;
}

.header-title {
  margin: 0;
  font-size: 17px;
  font-weight: 700;
  line-height: 1;
}

.setting-btn {
  position: absolute;
  right: 17px;
  height: 32px;
  padding: 0;
  color: #6e6259;
  font-size: 12px;
  background: transparent;
  border: 0;
}

.scroll-container {
  flex: 1;
  padding: 14px 16px 0;
  overflow-y: auto;
  overflow-x: hidden;
  -webkit-overflow-scrolling: touch;

  &::-webkit-scrollbar {
    display: none;
  }
}

.user-card {
  padding: 18px 14px 16px;
  overflow: hidden;
  background:
    radial-gradient(circle at 18% 8%, rgba(255, 255, 255, 0.68), transparent 38%),
    linear-gradient(135deg, #eadcc7 0%, #f6ebdc 54%, #ebe4d6 100%);
  border-radius: 12px;
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.5);
}

.user-info {
  display: flex;
  align-items: center;
  min-height: 72px;
}

.avatar-wrap {
  display: flex;
  flex: 0 0 auto;
  align-items: center;
  justify-content: center;
  width: 58px;
  height: 58px;
  background: #fff;
  border-radius: 50%;
}

.avatar-symbol {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 42px;
  height: 42px;
  font-size: 24px;
  line-height: 1;
}

.user-detail {
  flex: 1;
  min-width: 0;
  margin-left: 14px;
}

.user-name {
  margin-bottom: 4px;
  overflow: hidden;
  color: #111;
  font-size: 17px;
  font-weight: 700;
  line-height: 1.2;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.user-dharma,
.user-phone {
  color: #614f40;
  font-size: 12px;
  line-height: 1.45;
}

.edit-btn {
  flex: 0 0 auto;
  min-width: 47px;
  height: 28px;
  padding: 0 13px;
  color: #86521b;
  font-size: 12px;
  background: rgba(255, 255, 255, 0.9);
  border: 0;
  border-radius: 15px;
}

.stats-row {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  margin-top: 16px;
  padding-top: 15px;
  border-top: 1px solid rgba(215, 198, 176, 0.52);
}

.stat-item {
  display: flex;
  align-items: center;
  flex-direction: column;
  justify-content: center;
}

.stat-num {
  color: #080706;
  font-size: 16px;
  font-weight: 800;
  line-height: 1.1;
}

.stat-label {
  margin-top: 5px;
  color: #6e5b4d;
  font-size: 12px;
  line-height: 1.2;
}

.feature-card,
.content-card,
.logout-btn {
  border: 1px solid #eee4d5;
  box-shadow: 0 1px 5px rgba(70, 49, 24, 0.13);
}

.feature-card {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 22px 8px;
  margin-top: 14px;
  padding: 24px 16px 22px;
  background: #fffefb;
  border-radius: 12px;
}

.feature-item {
  display: flex;
  align-items: center;
  flex-direction: column;
  min-width: 0;
  padding: 0;
  color: inherit;
  background: transparent;
  border: 0;

  &:active {
    opacity: 0.72;
  }
}

.feature-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 28px;
  height: 28px;
  font-size: 20px;
  line-height: 1;
  color: #17130f;
}

.feature-label {
  margin-top: 8px;
  color: #4b4036;
  font-size: 12px;
  line-height: 1.2;
  white-space: nowrap;
}

.content-card {
  margin-top: 14px;
  padding: 15px 12px 14px;
  background: #fffefb;
  border-radius: 12px;
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14px;
}

.section-title {
  position: relative;
  margin: 0;
  padding-left: 12px;
  color: #17120c;
  font-size: 15px;
  font-weight: 800;
  line-height: 1.2;

  &::before {
    position: absolute;
    top: 1px;
    bottom: 1px;
    left: 0;
    width: 4px;
    content: '';
    background: #d46f14;
    border-radius: 2px;
  }
}

.section-action {
  padding: 0;
  color: #9a5a07;
  font-size: 12px;
  background: transparent;
  border: 0;
}

.record-list {
  display: grid;
  gap: 9px;
}

.record-list.compact {
  gap: 0;
}

.record-item,
.feedback-panel {
  width: 100%;
  min-height: 56px;
  padding: 11px 12px;
  text-align: left;
  background: #f7f3ea;
  border: 0;
  border-radius: 13px;
}

.record-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;

  &:active {
    background: #f1eadf;
  }
}

.record-main {
  display: grid;
  min-width: 0;
  gap: 4px;
}

.record-title {
  overflow: hidden;
  color: #18120b;
  font-size: 13px;
  font-weight: 800;
  line-height: 1.25;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.record-desc {
  overflow: hidden;
  color: #6f5f50;
  font-size: 12px;
  line-height: 1.4;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.inline-gap {
  margin-left: 14px;
}

.status-pill {
  display: inline-flex;
  flex: 0 0 auto;
  align-items: center;
  justify-content: center;
  min-width: 48px;
  height: 24px;
  padding: 0 9px;
  font-size: 12px;
  line-height: 1;
  border-radius: 999px;
}

.confirmed,
.excellent {
  color: #009b45;
  background: #d9ffeb;
}

.learning {
  color: #2678e5;
  background: #ddecff;
}

.pending {
  color: #c77400;
  background: #fff0cc;
}

.rejected {
  color: #be3131;
  background: #ffe0de;
}

.finished {
  color: #a65c2a;
  background: #eee1d0;
}

.feedback-card {
  padding-bottom: 14px;
}

.feedback-panel {
  padding: 16px 14px 17px;
}

.feedback-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  margin-bottom: 8px;
}

.status-group {
  display: inline-flex;
  flex: 0 0 auto;
  gap: 7px;
}

.feedback-text {
  margin: 16px 6px 0 8px;
  color: #765d49;
  font-size: 13px;
  line-height: 1.65;
}

.logout-section {
  margin-top: 14px;
}

.logout-btn {
  width: 100%;
  height: 33px;
  color: #8a520f;
  font-size: 13px;
  background: #fffdf9;
  border-radius: 9px;
}

.logout-mask {
  position: fixed;
  inset: 0;
  z-index: 300;
  display: flex;
  padding: 22px;
  background: rgb(20 16 12 / 46%);
  backdrop-filter: blur(2px);
  align-items: center;
  justify-content: center;
}

.logout-dialog {
  width: min(310px, 100%);
  padding: 24px 18px 18px;
  overflow: hidden;
  text-align: center;
  background:
    radial-gradient(circle at 18% 8%, rgb(255 255 255 / 72%), transparent 38%),
    linear-gradient(135deg, #fffefb 0%, #f6ecdd 100%);
  border: 1px solid #eadcca;
  border-radius: 16px;
  box-shadow: 0 18px 42px rgb(70 49 24 / 24%);
}

.logout-dialog-icon {
  display: inline-flex;
  width: 50px;
  height: 50px;
  margin-bottom: 14px;
  font-size: 28px;
  color: #c96510;
  background: #fff3df;
  border-radius: 50%;
  align-items: center;
  justify-content: center;
}

.logout-dialog-title {
  margin: 0;
  font-size: 18px;
  font-weight: 800;
  line-height: 1.25;
  color: #17120c;
}

.logout-dialog-text {
  margin: 9px 8px 0;
  font-size: 13px;
  line-height: 1.55;
  color: #6f5f50;
}

.logout-dialog-actions {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px;
  margin-top: 22px;
}

.logout-dialog-btn {
  height: 42px;
  padding: 0 12px;
  font-size: 15px;
  font-weight: 700;
  border: 0;
  border-radius: 999px;

  &:disabled {
    opacity: 0.72;
  }
}

.logout-dialog-btn.cancel {
  color: #6f5f52;
  background: #f7f3ea;
  border: 1px solid #eadcca;
}

.logout-dialog-btn.confirm {
  color: #fffdf9;
  background: linear-gradient(135deg, #f2992d 0%, #c96510 100%);
  box-shadow: 0 8px 18px rgb(201 101 16 / 22%);
}

.logout-fade-enter-active,
.logout-fade-leave-active {
  transition: opacity 0.18s ease;

  .logout-dialog {
    transition:
      transform 0.18s ease,
      opacity 0.18s ease;
  }
}

.logout-fade-enter-from,
.logout-fade-leave-to {
  opacity: 0;

  .logout-dialog {
    opacity: 0;
    transform: translateY(10px) scale(0.98);
  }
}

// 报名详情弹层样式
.detail-dialog {
  width: min(360px, 90%);
  max-height: 75vh;
  padding: 0;
  overflow: hidden;
  text-align: left;
  display: flex;
  flex-direction: column;
}

.detail-dialog-header {
  padding: 20px 18px 14px;
  border-bottom: 1px solid #e8dcc8;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.detail-dialog-title {
  margin: 0;
  font-size: 16px;
  font-weight: 700;
  line-height: 1.3;
  color: #17120c;
  flex: 1;
}

.detail-dialog-content {
  padding: 16px 18px;
  overflow-y: auto;
  flex: 1;
  max-height: 50vh;
}

.detail-fields {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.detail-field-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.detail-field-label {
  font-size: 12px;
  color: #8a7a6a;
  font-weight: 600;
}

.detail-field-value {
  font-size: 14px;
  color: #17120c;
  line-height: 1.5;
  word-break: break-word;

  &.reject {
    color: #c96510;
    font-weight: 600;
  }
}

.detail-empty {
  text-align: center;
  padding: 24px 0;
  font-size: 14px;
  color: #8a7a6a;
}

.detail-reject-reason {
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px dashed #e8dcc8;
}

.detail-dialog-actions {
  padding: 14px 18px 18px;
  border-top: 1px solid #e8dcc8;
}

.detail-dialog-actions .logout-dialog-btn {
  width: 100%;
}

.bottom-spacer {
  height: 70px;
}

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
  .mobile-profile {
    max-width: 420px;
    margin: 0 auto;
    border-right: 1px solid #eee5d8;
    border-left: 1px solid #eee5d8;
  }

  :deep(.van-tabbar) {
    right: 50%;
    left: 50%;
    width: min(420px, 100vw);
    transform: translateX(-50%);
  }
}
</style>
