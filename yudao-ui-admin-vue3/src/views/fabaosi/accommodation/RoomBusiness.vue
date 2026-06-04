<template>
  <div class="room-business-container">
    <!-- 顶部工具栏 -->
    <div class="toolbar">
      <div class="month-selector">
        <el-button :icon="ArrowLeft" text @click="changeMonth(-1)" class="nav-btn" />
        <span class="month-text" @click="goToday">{{ currentYear }}年{{ String(currentMonth).padStart(2, '0') }}月</span>
        <el-button :icon="ArrowRight" text @click="changeMonth(1)" class="nav-btn" />
        <span v-if="currentYear === todayYear && currentMonth === todayMonth" class="current-dot"></span>
      </div>
      <div class="toolbar-right">
        <el-button size="small" round @click="goToday" :type="isCurrentMonth ? 'primary' : 'default'">今天</el-button>
        <el-button size="small" round type="success" :loading="snapshotLoading" :disabled="snapshotLoading"
          @click="handleGenerateSnapshot" :class="{ 'btn-spinning': snapshotLoading }">
          <el-icon v-if="snapshotLoading"><Loading /></el-icon>
          {{ snapshotLoading ? '刷新中...' : '执行刷新' }}
        </el-button>
        <transition name="fade">
          <div class="today-stats-bar" v-if="todayStats && !snapshotLoading">
            <span class="stats-dot">●</span>
            <span class="stats-label">今日在院</span>
            <span class="stats-value">{{ todayStats.totalPeople }}</span>
            <span class="stats-sub">人</span>
            <span class="stats-divider">|</span>
            <span class="stats-group"><i class="ico monk-m"></i>{{ todayStats.maleMonkCount }}</span>
            <span class="stats-group"><i class="ico monk-f"></i>{{ todayStats.femaleMonkCount }}</span>
            <span class="stats-group"><i class="ico laity-m"></i>{{ todayStats.maleLaityCount }}</span>
            <span class="stats-group"><i class="ico laity-f"></i>{{ todayStats.femaleLaityCount }}</span>
          </div>
        </transition>
      </div>
    </div>

    <!-- 星期栏 -->
    <div class="weekday-bar">
      <div v-for="(day, idx) in weekDays" :key="idx" class="weekday">
        <span class="wd-label">{{ day }}</span>
        <span class="wd-sub" v-if="idx >= 5">六日</span>
      </div>
    </div>

    <!-- 日历网格 -->
    <div class="calendar">
      <div v-for="(cell, idx) in calendarCells" :key="idx"
        class="cal-cell"
        :class="{
          'cal-other': !cell.isCurrentMonth,
          'cal-today': cell.isToday,
          'cal-active': cell.isCurrentMonth && cell.stats && cell.stats.totalRooms > 0
        }"
        @click="cell.isCurrentMonth && openDayDetail(cell)">
        <div class="cal-date">
          <span class="day-num">{{ cell.day }}</span>
        </div>
        <div class="cal-info" v-if="cell.isCurrentMonth && cell.stats && cell.stats.totalRooms > 0">
          <div class="cal-row cal-room-row">
            <span class="mini-dot dot-occ">{{ cell.stats.occupiedRooms }}</span>
            <span class="mini-dot dot-dir">{{ cell.stats.dirtyRooms }}</span>
            <span class="mini-dot dot-vac">{{ cell.stats.vacantRooms }}</span>
            <span class="mini-dot dot-res">{{ cell.stats.reservedRooms }}</span>
          </div>
          <div class="cal-row cal-people-row">
            <span class="people-num">{{ cell.stats.totalPeople }}<em>人</em></span>
          </div>
        </div>
      </div>
    </div>

    <!-- 日期详情弹层 -->
    <el-dialog v-model="detailDialogVisible" :show-close="false" width="960px" top="3vh"
      class="detail-dialog" :class="{ 'has-data': roomList.length > 0 }">
      <template #header>
        <div class="dialog-header">
          <div class="dh-left">
            <span class="dh-date">{{ selectedDateStr }}</span>
            <span class="dh-week">{{ getWeekDay(selectedDate) }}</span>
          </div>
          <el-button class="close-btn" text size="large" @click="detailDialogVisible = false">
            <el-icon><Close /></el-icon>
          </el-button>
        </div>
      </template>

      <!-- 统计区域：统一卡片样式 -->
      <div class="stats-section">
        <!-- 人数统计 -->
        <div class="stat-block">
          <div class="stat-title"><i class="block-ico people-ico"></i>人数统计</div>
          <div class="stat-cards">
            <div class="stat-card card-total">
              <span class="sc-val">{{ dayStats.totalPeople || 0 }}</span>
              <span class="sc-lbl">总人数</span>
            </div>
            <div class="stat-card card-mm">
              <span class="sc-val">{{ dayStats.maleMonkCount || 0 }}</span>
              <span class="sc-lbl">出家男众</span>
            </div>
            <div class="stat-card card-mf">
              <span class="sc-val">{{ dayStats.femaleMonkCount || 0 }}</span>
              <span class="sc-lbl">出家女众</span>
            </div>
            <div class="stat-card card-lm">
              <span class="sc-val">{{ dayStats.maleLaityCount || 0 }}</span>
              <span class="sc-lbl">在家男众</span>
            </div>
            <div class="stat-card card-lf">
              <span class="sc-val">{{ dayStats.femaleLaityCount || 0 }}</span>
              <span class="sc-lbl">在家女众</span>
            </div>
          </div>
        </div>
        <!-- 房间统计 -->
        <div class="stat-block">
          <div class="stat-title"><i class="block-ico room-ico"></i>房间统计</div>
          <div class="stat-cards">
            <div class="stat-card card-room card-occ">
              <span class="sc-val">{{ dayStats.occupiedRooms || 0 }}</span>
              <span class="sc-lbl">在住房间</span>
            </div>
            <div class="stat-card card-room card-dirty">
              <span class="sc-val">{{ dayStats.dirtyRooms || 0 }}</span>
              <span class="sc-lbl">脏房</span>
            </div>
            <div class="stat-card card-room card-vacant">
              <span class="sc-val">{{ dayStats.vacantRooms || 0 }}</span>
              <span class="sc-lbl">空房</span>
            </div>
            <div class="stat-card card-room card-reserved">
              <span class="sc-val">{{ dayStats.reservedRooms || 0 }}</span>
              <span class="sc-lbl">已预定</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 筛选 + 列表 -->
      <div class="list-section" v-loading="roomListLoading">
        <div class="filter-pills">
          <span class="pill" :class="{ active: filterStatus === '' }" @click="setFilter('')">全部</span>
          <span class="pill pill-occ" :class="{ active: filterStatus === 'OCCUPIED' }"
            @click="setFilter('OCCUPIED')">在住</span>
          <span class="pill pill-dirty" :class="{ active: filterStatus === 'DIRTY' }"
            @click="setFilter('DIRTY')">脏房</span>
          <span class="pill pill-vac" :class="{ active: filterStatus === 'VACANT' }"
            @click="setFilter('VACANT')">空房</span>
          <span class="pill pill-res" :class="{ active: filterStatus === 'RESERVED' }"
            @click="setFilter('RESERVED')">已预定</span>
        </div>

        <div class="room-list">
          <div v-for="room in filteredRoomList" :key="room.roomId" class="room-item">
            <div class="room-head">
              <div class="rh-main">
                <span class="rh-path">{{ room.fullPath }}</span>
                <span class="rh-badge" :class="'rh-' + room.roomStatus.toLowerCase()">{{ room.roomStatusName }}</span>
              </div>
              <div class="rh-beds">
                <span class="bed-count" v-if="room.occupiedBeds">住{{ room.occupiedBeds }}</span>
                <span class="bed-count bc-dirty" v-if="room.dirtyBeds">脏{{ room.dirtyBeds }}</span>
                <span class="bed-count bc-vac" v-if="room.vacantBeds">空{{ room.vacantBeds }}</span>
                <span class="bed-count bc-res" v-if="room.reservedBeds">订{{ room.reservedBeds }}</span>
              </div>
            </div>
            <div class="room-body">
              <div v-for="bed in room.beds" :key="bed.bedId" class="bed-row">
                <div class="br-info">
                  <span class="br-no">{{ bed.bedNo }}</span>
                  <span v-if="bed.positionName" class="br-pos">{{ bed.positionName }}</span>
                  <span class="br-status" :class="'bs-' + bed.status.toLowerCase()">{{ bed.statusName }}</span>
                  <span v-if="bed.residentName" class="br-resident">{{ bed.residentName }}</span>
                </div>
                <div class="br-actions">
                  <el-button v-if="bed.status === 'OCCUPIED'" size="small" plain type="warning"
                    @click="handleCheckOut(bed.bedId)">退房</el-button>
                  <el-button v-if="bed.status === 'DIRTY'" size="small" plain type="success"
                    @click="handleMarkCleaned(bed.bedId)">打扫完成</el-button>
                  <el-button v-if="bed.status === 'VACANT'" size="small" plain type="primary"
                    @click="handleCheckIn(bed.bedId)">入住</el-button>
                  <template v-if="bed.status === 'RESERVED'">
                    <el-button size="small" plain type="danger"
                      @click="handleCancelReservation(bed.bedId)">退订</el-button>
                    <el-button size="small" plain type="primary"
                      @click="handleReservedCheckIn(bed.bedId)">入住</el-button>
                  </template>
                </div>
              </div>
            </div>
          </div>
          <div v-if="!roomListLoading && filteredRoomList.length === 0" class="empty-tip">
            暂无房间数据
          </div>
        </div>
      </div>
    </el-dialog>

    <!-- 入住选人弹层 -->
    <el-dialog v-model="checkInDialogVisible" title="选择住户入住" width="420px" align-center>
      <el-select v-model="checkInResidentId" filterable placeholder="搜索姓名或手机号" style="width: 100%" size="large">
        <el-option v-for="r in residentOptions" :key="r.id"
          :label="r.name + (r.phone ? ' · ' + r.phone : '')" :value="r.id" />
      </el-select>
      <template #footer>
        <el-button @click="checkInDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmCheckIn" :disabled="!checkInResidentId">确认入住</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ArrowLeft, ArrowRight, Loading, Close } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { RoomBusinessApi, type DailyStatsSummaryVO, type RoomBusinessDetailVO } from '@/api/fabaosi/accommodation/roomBusiness'
import request from '@/config/axios'

defineOptions({ name: 'RoomBusiness' })

const weekDays = ['一', '二', '三', '四', '五', '六', '日']

// 月份状态
const currentYear = ref(new Date().getFullYear())
const currentMonth = ref(new Date().getMonth() + 1)
const monthlyStats = ref<DailyStatsSummaryVO[]>([])

// 今天的日期信息
const todayYear = ref(new Date().getFullYear())
const todayMonth = ref(new Date().getMonth() + 1)
const isCurrentMonth = computed(() => currentYear.value === todayYear.value && currentMonth.value === todayMonth.value)

// 弹层状态
const detailDialogVisible = ref(false)
const selectedDate = ref<string>('')
const selectedDateStr = computed(() => selectedDate.value)
const dayStats = ref<DailyStatsSummaryVO>({} as DailyStatsSummaryVO)
const roomList = ref<RoomBusinessDetailVO[]>([])
const roomListLoading = ref(false)
const filterStatus = ref('')

// 入住弹层
const checkInDialogVisible = ref(false)
const checkInBedId = ref<number>(0)
const checkInResidentId = ref<number | null>(null)
const residentOptions = ref<any[]>([])

// 执行刷新状态
const snapshotLoading = ref(false)

// 今天的统计数据
const todayStats = computed(() => {
  const today = new Date()
  const todayStr = `${today.getFullYear()}-${String(today.getMonth() + 1).padStart(2, '0')}-${String(today.getDate()).padStart(2, '0')}`
  return monthlyStats.value.find(s => s.date === todayStr) || null
})

// 计算日历格子
const calendarCells = computed(() => {
  const year = currentYear.value
  const month = currentMonth.value
  const firstDay = new Date(year, month - 1, 1)
  // getDay: 0=周日, 需转为周一起始
  let startWeekday = firstDay.getDay() - 1
  if (startWeekday < 0) startWeekday = 6

  const daysInMonth = new Date(year, month, 0).getDate()
  const daysInPrevMonth = new Date(year, month - 1, 0).getDate()

  const cells: any[] = []
  const today = new Date()
  const todayStr = `${today.getFullYear()}-${String(today.getMonth() + 1).padStart(2, '0')}-${String(today.getDate()).padStart(2, '0')}`

  // 上月填充
  for (let i = startWeekday - 1; i >= 0; i--) {
    cells.push({ day: daysInPrevMonth - i, isCurrentMonth: false, isToday: false, stats: null })
  }

  // 当月
  for (let d = 1; d <= daysInMonth; d++) {
    const dateStr = `${year}-${String(month).padStart(2, '0')}-${String(d).padStart(2, '0')}`
    const stats = monthlyStats.value.find(s => s.date === dateStr) || null
    cells.push({
      day: d,
      isCurrentMonth: true,
      isToday: dateStr === todayStr,
      dateStr,
      stats
    })
  }

  // 下月填充（凑满至少35格=5行）
  const remaining = 35 - cells.length
  for (let i = 1; i <= (remaining > 0 ? remaining : remaining + 7); i++) {
    cells.push({ day: i, isCurrentMonth: false, isToday: false, stats: null })
  }

  return cells
})

const filteredRoomList = computed(() => roomList.value)

// 加载月度数据
async function loadMonthlyStats() {
  try {
    monthlyStats.value = await RoomBusinessApi.getMonthlyStats(currentYear.value, currentMonth.value)
  } catch (e) {
    console.error('加载月度统计失败', e)
  }
}

function changeMonth(delta: number) {
  let m = currentMonth.value + delta
  let y = currentYear.value
  if (m > 12) { m = 1; y++ }
  if (m < 1) { m = 12; y-- }
  currentYear.value = y
  currentMonth.value = m
  loadMonthlyStats()
}

function goToday() {
  const now = new Date()
  currentYear.value = now.getFullYear()
  currentMonth.value = now.getMonth() + 1
  loadMonthlyStats()
}

function setFilter(status: string) {
  filterStatus.value = status
  loadRoomList()
}

function getWeekDay(dateStr: string): string {
  const d = new Date(dateStr)
  const days = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
  return days[d.getDay()]
}

// 手动执行快照刷新
async function handleGenerateSnapshot() {
  snapshotLoading.value = true
  try {
    await RoomBusinessApi.generateSnapshot()
    ElMessage.success('刷新完成')
    await loadMonthlyStats()
  } catch (e) {
    ElMessage.error('执行失败，请稍后重试')
  } finally {
    snapshotLoading.value = false
  }
}

// 打开某天详情
async function openDayDetail(cell: any) {
  if (!cell.dateStr) return
  selectedDate.value = cell.dateStr
  detailDialogVisible.value = true
  filterStatus.value = ''

  // 加载统计和房间列表
  dayStats.value = cell.stats || ({} as DailyStatsSummaryVO)
  await loadRoomList()
}

async function loadRoomList() {
  roomListLoading.value = true
  try {
    roomList.value = await RoomBusinessApi.getRoomList(selectedDate.value, filterStatus.value || undefined)
  } catch (e) {
    console.error('加载房间列表失败', e)
  } finally {
    roomListLoading.value = false
  }
}

// 操作：退房
async function handleCheckOut(bedId: number) {
  await ElMessageBox.confirm('确认办理退房？退房后床位状态变为"脏房"', '退房确认')
  await RoomBusinessApi.checkOut(bedId)
  ElMessage.success('退房成功')
  await loadRoomList()
  await loadMonthlyStats()
}

// 操作：打扫完成
async function handleMarkCleaned(bedId: number) {
  await RoomBusinessApi.markCleaned(bedId)
  ElMessage.success('打扫完成')
  await loadRoomList()
  await loadMonthlyStats()
}

// 操作：入住
async function handleCheckIn(bedId: number) {
  checkInBedId.value = bedId
  checkInResidentId.value = null
  checkInDialogVisible.value = true
  // 加载住户列表
  try {
    const res = await request.get({ url: '/fabaosi/accommodation/resident/page', params: { pageNo: 1, pageSize: 200 } })
    residentOptions.value = res?.list || []
  } catch (e) {
    residentOptions.value = []
  }
}

async function confirmCheckIn() {
  if (!checkInResidentId.value) return
  await RoomBusinessApi.checkIn(checkInBedId.value, checkInResidentId.value)
  ElMessage.success('入住成功')
  checkInDialogVisible.value = false
  await loadRoomList()
  await loadMonthlyStats()
}

// 操作：退订
async function handleCancelReservation(bedId: number) {
  await ElMessageBox.confirm('确认退订该预定？', '退订确认')
  await RoomBusinessApi.cancelReservation(bedId)
  ElMessage.success('退订成功')
  await loadRoomList()
  await loadMonthlyStats()
}

// 操作：已预订入住
async function handleReservedCheckIn(bedId: number) {
  await ElMessageBox.confirm('确认将预定床位转为入住？', '入住确认')
  await RoomBusinessApi.reservedCheckIn(bedId)
  ElMessage.success('入住成功')
  await loadRoomList()
  await loadMonthlyStats()
}

onMounted(() => {
  loadMonthlyStats()
})
</script>

<style scoped lang="scss">
.room-business-container {
  padding: 24px 32px;
  background: #f5f7fa;
  min-height: 100vh;
}

/* ========== 顶部工具栏 ========== */
.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  padding: 16px 24px;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  margin-bottom: 20px;
}

.month-selector {
  display: flex;
  align-items: center;
  gap: 8px;

  .nav-btn {
    color: #909399;
    &:hover { color: #409eff; }
  }

  .month-text {
    font-size: 22px;
    font-weight: 700;
    color: #303133;
    cursor: pointer;
    padding: 4px 8px;
    border-radius: 8px;
    transition: background 0.2s;
    &:hover { background: #f5f7fa; }
  }

  .current-dot {
    display: inline-block;
    width: 8px;
    height: 8px;
    border-radius: 50%;
    background: #67c23a;
    margin-left: 8px;
  }
}

.toolbar-right {
  display: flex;
  align-items: center;
  gap: 8px;
}

.today-stats-bar {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-left: 16px;
  padding: 6px 16px;
  background: linear-gradient(135deg, #ecf5ff 0%, #f0f9eb 100%);
  border-radius: 20px;
  font-size: 13px;
  animation: fadeIn 0.3s ease;

  .stats-dot { color: #67c23a; }
  .stats-label { color: #606266; font-weight: 500; }
  .stats-value { color: #409eff; font-size: 18px; font-weight: 700; }
  .stats-sub { color: #909399; font-size: 11px; }
  .stats-divider { color: #dcdfe6; }

  .ico {
    display: inline-block;
    width: 6px;
    height: 6px;
    border-radius: 50%;
    margin-right: 3px;
  }
  .monk-m { background: #67c23a; }
  .monk-f { background: #e6a23c; }
  .laity-m { background: #909399; }
  .laity-f { background: #f56c6c; }
}

/* ========== 星期栏 ========== */
.weekday-bar {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  margin-bottom: 2px;

  .weekday {
    text-align: center;
    padding: 10px 0;
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 2px;

    .wd-label {
      font-size: 13px;
      font-weight: 600;
      color: #606266;
      letter-spacing: 2px;
    }

    &:nth-child(6), &:nth-child(7) {
      .wd-label { color: #f56c6c; }
    }
  }
}

/* ========== 日历网格 ========== */
.calendar {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 2px;
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.cal-cell {
  min-height: 110px;
  padding: 10px 12px;
  background: #fff;
  cursor: pointer;
  transition: all 0.2s;
  position: relative;

  &:hover:not(.cal-other) {
    background: #f0f9eb;
    transform: scale(1.02);
    z-index: 1;
    box-shadow: 0 2px 16px rgba(0, 0, 0, 0.08);
    border-radius: 8px;
  }

  &.cal-other {
    opacity: 0.2;
    cursor: default;
    &:hover { background: #fff; transform: none; box-shadow: none; }
  }

  &.cal-today {
    background: linear-gradient(135deg, #ecf5ff 0%, #e1f3d8 100%);
    &::after {
      content: '';
      position: absolute;
      top: 8px;
      right: 8px;
      width: 20px;
      height: 20px;
      border-radius: 50%;
      background: #67c23a;
      opacity: 0.15;
    }
  }

  .cal-date {
    margin-bottom: 6px;

    .day-num {
      font-size: 16px;
      font-weight: 700;
      color: #303133;
    }
  }

  .cal-today .day-num {
    color: #409eff;
  }

  .cal-info {
    display: flex;
    flex-direction: column;
    gap: 4px;
  }

  .cal-row {
    display: flex;
    gap: 4px;
  }

  .mini-dot {
    flex: 1;
    text-align: center;
    font-size: 11px;
    font-weight: 600;
    padding: 3px 2px;
    border-radius: 4px;
    line-height: 1;
  }
  .dot-occ { background: #e1f3d8; color: #67c23a; }
  .dot-dir { background: #fdf6ec; color: #e6a23c; }
  .dot-vac { background: #f4f4f5; color: #909399; }
  .dot-res { background: #ecf5ff; color: #409eff; }

  .people-num {
    font-size: 13px;
    font-weight: 700;
    color: #303133;
    em {
      font-style: normal;
      font-size: 10px;
      color: #909399;
      margin-left: 1px;
    }
  }
}

/* ========== 弹层 ========== */
:deep(.detail-dialog) {
  .el-dialog__header { padding: 0; border-bottom: 1px solid #ebeef5; }
  .el-dialog__body { padding: 24px; }
}

.dialog-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 24px;

  .dh-date {
    font-size: 20px;
    font-weight: 700;
    color: #303133;
  }
  .dh-week {
    font-size: 14px;
    color: #909399;
    margin-left: 12px;
  }
  .close-btn { color: #909399; }
}

/* ========== 统计区 ========== */
.stats-section {
  display: flex;
  gap: 24px;
  margin-bottom: 20px;

  @media (max-width: 800px) { flex-direction: column; }
}

.stat-block {
  flex: 1;
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);

  .stat-title {
    font-size: 14px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 16px;
    display: flex;
    align-items: center;
    gap: 8px;

    .block-ico {
      display: inline-block;
      width: 18px;
      height: 18px;
      border-radius: 6px;
    }
    .people-ico { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
    .room-ico { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); }
  }
}

.stat-cards {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 12px;

  .stat-block:nth-child(2) & {
    grid-template-columns: repeat(4, 1fr);
  }
}

.stat-card {
  text-align: center;
  padding: 16px 8px;
  border-radius: 10px;
  background: #f5f7fa;
  transition: transform 0.2s;

  &:hover { transform: translateY(-2px); }

  .sc-val {
    font-size: 26px;
    font-weight: 800;
    line-height: 1;
  }
  .sc-lbl {
    font-size: 12px;
    color: #909399;
    margin-top: 6px;
    display: block;
  }
}

.card-total { .sc-val { color: #409eff; } }
.card-mm { .sc-val { color: #67c23a; } }
.card-mf { .sc-val { color: #e6a23c; } }
.card-lm { .sc-val { color: #909399; } }
.card-lf { .sc-val { color: #f56c6c; } }

.card-occ { background: #e1f3d8; .sc-val { color: #67c23a; } }
.card-dirty { background: #fdf6ec; .sc-val { color: #e6a23c; } }
.card-vacant { background: #f4f4f5; .sc-val { color: #909399; } }
.card-reserved { background: #ecf5ff; .sc-val { color: #409eff; } }

/* ========== 列表区 ========== */
.list-section {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
}

.filter-pills {
  display: flex;
  gap: 8px;
  padding: 16px 20px;
  border-bottom: 1px solid #ebeef5;
}

.pill {
  padding: 6px 14px;
  border-radius: 16px;
  font-size: 13px;
  cursor: pointer;
  background: #f5f7fa;
  color: #606266;
  border: 1px solid transparent;
  transition: all 0.2s;

  &:hover { opacity: 0.8; }
  &.active { border-width: 1px; }

  &.pill-occ.active { background: #e1f3d8; color: #67c23a; border-color: #67c23a; }
  &.pill-dirty.active { background: #fdf6ec; color: #e6a23c; border-color: #e6a23c; }
  &.pill-vac.active { background: #f4f4f5; color: #909399; border-color: #909399; }
  &.pill-res.active { background: #ecf5ff; color: #409eff; border-color: #409eff; }
  &.active:not([class*="pill-"]) { background: #303133; color: #fff; }
}

.room-list {
  max-height: 450px;
  overflow-y: auto;
  padding: 0 8px;
}

.room-item {
  margin: 8px 12px;
  border-radius: 10px;
  border: 1px solid #ebeef5;
  overflow: hidden;
  transition: box-shadow 0.2s;

  &:hover {
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  }
}

.room-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  background: #fafafa;
  border-bottom: 1px solid #ebeef5;
}

.rh-main {
  display: flex;
  align-items: center;
  gap: 10px;

  .rh-path {
    font-size: 14px;
    font-weight: 600;
    color: #303133;
  }
  .rh-badge {
    font-size: 12px;
    padding: 2px 8px;
    border-radius: 4px;
    font-weight: 500;
  }
  .rh-occupied { background: #e1f3d8; color: #67c23a; }
  .rh-dirty { background: #fdf6ec; color: #e6a23c; }
  .rh-vacant { background: #f4f4f5; color: #909399; }
  .rh-reserved { background: #ecf5ff; color: #409eff; }
}

.rh-beds { display: flex; gap: 6px; }

.bed-count {
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 4px;
  background: #e1f3d8;
  color: #67c23a;
}
.bc-dirty { background: #fdf6ec; color: #e6a23c; }
.bc-vac { background: #f4f4f5; color: #909399; }
.bc-res { background: #ecf5ff; color: #409eff; }

.room-body {
  padding: 4px 0;
}

.bed-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 16px;
  border-bottom: 1px dashed #f2f3f5;

  &:last-child { border-bottom: none; }

  &:hover { background: #fafbfc; }
}

.br-info {
  display: flex;
  align-items: center;
  gap: 8px;

  .br-no { font-size: 13px; font-weight: 500; }
  .br-pos { font-size: 12px; color: #909399; }
  .br-status {
    font-size: 11px;
    padding: 1px 6px;
    border-radius: 4px;
  }
  .bs-occupied { background: #e1f3d8; color: #67c23a; }
  .bs-dirty { background: #fdf6ec; color: #e6a23c; }
  .bs-vacant { background: #f4f4f5; color: #909399; }
  .bs-reserved { background: #ecf5ff; color: #409eff; }
  .br-resident {
    font-size: 13px;
    color: #303133;
    margin-left: 4px;
  }
}

.br-actions { display: flex; gap: 6px; }

.empty-tip {
  text-align: center;
  padding: 40px;
  color: #909399;
  font-size: 14px;
}

/* 动画 */
.fade-enter-active, .fade-leave-active {
  transition: opacity 0.3s;
}
.fade-enter-from, .fade-leave-to {
  opacity: 0;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateX(10px); }
  to { opacity: 1; transform: translateX(0); }
}

.btn-spinning {
  pointer-events: none;
}
</style>
