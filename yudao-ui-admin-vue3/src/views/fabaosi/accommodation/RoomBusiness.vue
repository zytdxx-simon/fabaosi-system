<template>
  <div class="room-business-container">
    <!-- 月份切换 -->
    <div class="month-header">
      <el-button :icon="ArrowLeft" circle @click="changeMonth(-1)" />
      <span class="month-title">{{ currentYear }}年{{ currentMonth }}月</span>
      <el-button :icon="ArrowRight" circle @click="changeMonth(1)" />
      <el-button type="primary" plain size="small" style="margin-left: 16px" @click="goToday">今天</el-button>
      <el-button type="success" plain size="small" style="margin-left: 8px" :loading="snapshotLoading"
        :disabled="snapshotLoading" @click="handleGenerateSnapshot">
        {{ snapshotLoading ? '任务执行中...' : '执行刷新' }}
      </el-button>
      <span class="today-stats" v-if="todayStats">
        今日：总 <b>{{ todayStats.totalPeople }}</b>人
        | 出家男众 <b>{{ todayStats.maleMonkCount }}</b>
        | 出家女众 <b>{{ todayStats.femaleMonkCount }}</b>
        | 在家男众 <b>{{ todayStats.maleLaityCount }}</b>
        | 在家女众 <b>{{ todayStats.femaleLaityCount }}</b>
      </span>
    </div>

    <!-- 星期标题 -->
    <div class="weekday-header">
      <div v-for="day in weekDays" :key="day" class="weekday-cell">{{ day }}</div>
    </div>

    <!-- 日历网格 -->
    <div class="calendar-grid">
      <div
        v-for="(cell, index) in calendarCells"
        :key="index"
        class="calendar-cell"
        :class="{
          'other-month': !cell.isCurrentMonth,
          'is-today': cell.isToday,
          'has-data': cell.stats && cell.stats.totalRooms > 0
        }"
        @click="cell.isCurrentMonth && openDayDetail(cell)"
      >
        <div class="cell-date">{{ cell.day }}</div>
        <template v-if="cell.isCurrentMonth && cell.stats && cell.stats.totalRooms > 0">
          <div class="cell-room-stats">
            <span class="stat-tag occupied">住{{ cell.stats.occupiedRooms }}</span>
            <span class="stat-tag dirty">脏{{ cell.stats.dirtyRooms }}</span>
            <span class="stat-tag vacant">空{{ cell.stats.vacantRooms }}</span>
            <span class="stat-tag reserved">订{{ cell.stats.reservedRooms }}</span>
          </div>
          <div class="cell-people-stats">
            <span class="people-total">{{ cell.stats.totalPeople }}人</span>
          </div>
        </template>
      </div>
    </div>

    <!-- 日期详情弹层 -->
    <el-dialog
      v-model="detailDialogVisible"
      :title="selectedDateStr + ' 房间业务详情'"
      width="900px"
      top="5vh"
    >
      <!-- 人数统计卡片 -->
      <div class="people-summary">
        <div class="summary-card total">
          <div class="card-value">{{ dayStats.totalPeople || 0 }}</div>
          <div class="card-label">总人数</div>
        </div>
        <div class="summary-card monk-male">
          <div class="card-value">{{ dayStats.maleMonkCount || 0 }}</div>
          <div class="card-label">出家男众</div>
        </div>
        <div class="summary-card monk-female">
          <div class="card-value">{{ dayStats.femaleMonkCount || 0 }}</div>
          <div class="card-label">出家女众</div>
        </div>
        <div class="summary-card laity-male">
          <div class="card-value">{{ dayStats.maleLaityCount || 0 }}</div>
          <div class="card-label">在家男众</div>
        </div>
        <div class="summary-card laity-female">
          <div class="card-value">{{ dayStats.femaleLaityCount || 0 }}</div>
          <div class="card-label">在家女众</div>
        </div>
      </div>

      <!-- 房间状态统计 -->
      <div class="room-summary">
        <el-tag type="success" size="large">在住 {{ dayStats.occupiedRooms || 0 }}</el-tag>
        <el-tag type="warning" size="large">脏房 {{ dayStats.dirtyRooms || 0 }}</el-tag>
        <el-tag type="info" size="large">空房 {{ dayStats.vacantRooms || 0 }}</el-tag>
        <el-tag type="primary" size="large">已预定 {{ dayStats.reservedRooms || 0 }}</el-tag>
      </div>

      <!-- 状态筛选 -->
      <div class="filter-bar">
        <el-radio-group v-model="filterStatus" @change="onFilterChange">
          <el-radio-button label="">全部房间</el-radio-button>
          <el-radio-button label="OCCUPIED">在住房间</el-radio-button>
          <el-radio-button label="DIRTY">脏房</el-radio-button>
          <el-radio-button label="VACANT">空房</el-radio-button>
          <el-radio-button label="RESERVED">已预定房</el-radio-button>
        </el-radio-group>
      </div>

      <!-- 房间列表 -->
      <el-table :data="filteredRoomList" style="width: 100%" max-height="400" v-loading="roomListLoading">
        <el-table-column label="房间" min-width="160">
          <template #default="{ row }">
            <div>{{ row.fullPath }}</div>
            <div style="color: #909399; font-size: 12px">
              {{ row.roomStatusName }} | 共{{ row.totalBeds }}床
            </div>
          </template>
        </el-table-column>
        <el-table-column label="床位状态" min-width="200">
          <template #default="{ row }">
            <span v-if="row.occupiedBeds" class="bed-stat occupied">住{{ row.occupiedBeds }}</span>
            <span v-if="row.dirtyBeds" class="bed-stat dirty">脏{{ row.dirtyBeds }}</span>
            <span v-if="row.vacantBeds" class="bed-stat vacant">空{{ row.vacantBeds }}</span>
            <span v-if="row.reservedBeds" class="bed-stat reserved">订{{ row.reservedBeds }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" min-width="200">
          <template #default="{ row }">
            <!-- 展开床位操作 -->
            <div v-for="bed in row.beds" :key="bed.bedId" class="bed-action-row">
              <span class="bed-info">
                {{ bed.bedNo }}{{ bed.positionName ? '(' + bed.positionName + ')' : '' }}
                <el-tag size="small" :type="getBedTagType(bed.status)">{{ bed.statusName }}</el-tag>
                <span v-if="bed.residentName" style="color:#606266;margin-left:4px">{{ bed.residentName }}</span>
              </span>
              <span class="bed-actions">
                <el-button v-if="bed.status === 'OCCUPIED'" type="warning" size="small" link
                  @click="handleCheckOut(bed.bedId)">退房</el-button>
                <el-button v-if="bed.status === 'DIRTY'" type="success" size="small" link
                  @click="handleMarkCleaned(bed.bedId)">打扫完成</el-button>
                <el-button v-if="bed.status === 'VACANT'" type="primary" size="small" link
                  @click="handleCheckIn(bed.bedId)">入住</el-button>
                <template v-if="bed.status === 'RESERVED'">
                  <el-button type="danger" size="small" link
                    @click="handleCancelReservation(bed.bedId)">退订</el-button>
                  <el-button type="primary" size="small" link
                    @click="handleReservedCheckIn(bed.bedId)">入住</el-button>
                </template>
              </span>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- 入住选人弹层 -->
    <el-dialog v-model="checkInDialogVisible" title="选择住户入住" width="400px">
      <el-form label-width="80px">
        <el-form-item label="住户">
          <el-select v-model="checkInResidentId" filterable placeholder="请选择住户" style="width: 100%">
            <el-option
              v-for="r in residentOptions"
              :key="r.id"
              :label="r.name + (r.phone ? ' (' + r.phone + ')' : '')"
              :value="r.id"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="checkInDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmCheckIn" :disabled="!checkInResidentId">确认入住</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ArrowLeft, ArrowRight } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { RoomBusinessApi, type DailyStatsSummaryVO, type RoomBusinessDetailVO } from '@/api/fabaosi/accommodation/roomBusiness'
import request from '@/config/axios'

defineOptions({ name: 'RoomBusiness' })

const weekDays = ['一', '二', '三', '四', '五', '六', '日']

// 月份状态
const currentYear = ref(new Date().getFullYear())
const currentMonth = ref(new Date().getMonth() + 1)
const monthlyStats = ref<DailyStatsSummaryVO[]>([])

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

function onFilterChange() {
  loadRoomList()
}

function getBedTagType(status: string): 'success' | 'warning' | 'info' | 'primary' | 'danger' {
  switch (status) {
    case 'OCCUPIED': return 'success'
    case 'DIRTY': return 'warning'
    case 'VACANT': return 'info'
    case 'RESERVED': return 'primary'
    default: return 'info'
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
  padding: 20px;
  background: #fff;
  border-radius: 8px;
}

.month-header {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 16px;

  .month-title {
    font-size: 20px;
    font-weight: 600;
    margin: 0 16px;
  }

  .today-stats {
    margin-left: 20px;
    font-size: 13px;
    color: #606266;
    b {
      color: #409eff;
      font-size: 14px;
    }
  }
}

.weekday-header {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  text-align: center;
  font-weight: 600;
  color: #606266;
  margin-bottom: 4px;

  .weekday-cell {
    padding: 8px 0;
    background: #f5f7fa;
    border-radius: 4px;
  }
}

.calendar-grid {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 4px;
}

.calendar-cell {
  border: 1px solid #ebeef5;
  border-radius: 6px;
  padding: 6px;
  min-height: 90px;
  cursor: pointer;
  transition: all 0.2s;

  &:hover {
    border-color: #409eff;
    box-shadow: 0 2px 8px rgba(64, 158, 255, 0.15);
  }

  &.other-month {
    opacity: 0.3;
    cursor: default;
    &:hover {
      border-color: #ebeef5;
      box-shadow: none;
    }
  }

  &.is-today {
    border-color: #409eff;
    background: #ecf5ff;
  }

  .cell-date {
    font-weight: 600;
    font-size: 14px;
    margin-bottom: 4px;
  }

  .cell-room-stats {
    display: flex;
    flex-wrap: wrap;
    gap: 2px;

    .stat-tag {
      font-size: 11px;
      padding: 1px 4px;
      border-radius: 3px;
      line-height: 16px;

      &.occupied { background: #e1f3d8; color: #67c23a; }
      &.dirty { background: #fdf6ec; color: #e6a23c; }
      &.vacant { background: #f4f4f5; color: #909399; }
      &.reserved { background: #ecf5ff; color: #409eff; }
    }
  }

  .cell-people-stats {
    margin-top: 2px;
    .people-total {
      font-size: 11px;
      color: #606266;
    }
  }
}

.people-summary {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;

  .summary-card {
    flex: 1;
    text-align: center;
    padding: 12px 8px;
    border-radius: 8px;
    border: 1px solid #ebeef5;

    .card-value {
      font-size: 24px;
      font-weight: 700;
    }
    .card-label {
      font-size: 12px;
      color: #909399;
      margin-top: 4px;
    }

    &.total { border-color: #409eff; .card-value { color: #409eff; } }
    &.monk-male { border-color: #67c23a; .card-value { color: #67c23a; } }
    &.monk-female { border-color: #e6a23c; .card-value { color: #e6a23c; } }
    &.laity-male { border-color: #909399; .card-value { color: #606266; } }
    &.laity-female { border-color: #f56c6c; .card-value { color: #f56c6c; } }
  }
}

.room-summary {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}

.filter-bar {
  margin-bottom: 12px;
}

.bed-action-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 4px 0;
  border-bottom: 1px dashed #ebeef5;

  &:last-child {
    border-bottom: none;
  }

  .bed-info {
    font-size: 13px;
  }
}

.bed-stat {
  font-size: 12px;
  padding: 2px 6px;
  border-radius: 4px;
  margin-right: 4px;

  &.occupied { background: #e1f3d8; color: #67c23a; }
  &.dirty { background: #fdf6ec; color: #e6a23c; }
  &.vacant { background: #f4f4f5; color: #909399; }
  &.reserved { background: #ecf5ff; color: #409eff; }
}
</style>
