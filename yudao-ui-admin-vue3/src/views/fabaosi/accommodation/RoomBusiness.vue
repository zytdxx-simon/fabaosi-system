<template>
  <div class="room-business-container">
    <!-- 顶部工具栏 -->
    <div class="toolbar">
      <div class="toolbar-center">
        <h2 class="page-title">{{ selectedDate }}房间状态</h2>
      </div>
      <div class="toolbar-right">
        <el-button size="small" round type="primary" @click="openCalendar">
          <el-icon><Calendar /></el-icon>
          日历
        </el-button>
        <el-button size="small" round type="primary" @click="openReservation">
          房间预定
        </el-button>
        <el-button size="small" round type="primary" @click="handleExportExcel">
          房态导出
        </el-button>
        <el-button size="small" round type="primary" @click="handleExportResidents">
          住宿人员导出
        </el-button>
        <el-button size="small" round type="primary" :loading="snapshotLoading" :disabled="snapshotLoading"
          @click="handleGenerateSnapshot">
          <el-icon v-if="snapshotLoading"><Loading /></el-icon>
          {{ snapshotLoading ? '刷新中...' : '执行刷新' }}
        </el-button>
      </div>
    </div>

    <!-- 今日统计区域 -->
    <div class="stats-section" v-loading="loading">
      <!-- 人数统计 -->
      <div class="stat-block">
        <div class="stat-title">
          人数统计
          <span class="stat-total">{{ todayStats.totalPeople || 0 }}<em>人</em></span>
          <span class="stat-note">（不含暂时离寺）</span>
        </div>
        <div class="stat-cards">
          <div class="stat-card card-mm" :class="{ clickable: todayStats.maleMonkCount > 0 }" @click="todayStats.maleMonkCount > 0 && openResidentDialog('MALE_MONK')">
            <span class="sc-val">{{ todayStats.maleMonkCount || 0 }}</span>
            <span class="sc-lbl">出家男众</span>
          </div>
          <div class="stat-card card-mf" :class="{ clickable: todayStats.femaleMonkCount > 0 }" @click="todayStats.femaleMonkCount > 0 && openResidentDialog('FEMALE_MONK')">
            <span class="sc-val">{{ todayStats.femaleMonkCount || 0 }}</span>
            <span class="sc-lbl">出家女众</span>
          </div>
          <div class="stat-card card-lm" :class="{ clickable: todayStats.maleLaityCount > 0 }" @click="todayStats.maleLaityCount > 0 && openResidentDialog('MALE_LAITY')">
            <span class="sc-val">{{ todayStats.maleLaityCount || 0 }}</span>
            <span class="sc-lbl">在家男众</span>
          </div>
          <div class="stat-card card-lf" :class="{ clickable: todayStats.femaleLaityCount > 0 }" @click="todayStats.femaleLaityCount > 0 && openResidentDialog('FEMALE_LAITY')">
            <span class="sc-val">{{ todayStats.femaleLaityCount || 0 }}</span>
            <span class="sc-lbl">在家女众</span>
          </div>
          <div class="stat-card card-temp-leave" :class="{ clickable: todayStats.temporaryLeaveCount > 0 }" @click="todayStats.temporaryLeaveCount > 0 && openResidentDialog('TEMPORARY_LEAVE')">
            <span class="sc-val">{{ todayStats.temporaryLeaveCount || 0 }}</span>
            <span class="sc-lbl">暂时离寺</span>
          </div>
        </div>
      </div>
      <!-- 房间统计 -->
      <div class="stat-block">
        <div class="stat-title">房间统计</div>
        <div class="stat-cards">
          <div class="stat-card card-room card-occ">
            <span class="sc-val">{{ todayStats.occupiedRooms || 0 }}</span>
            <span class="sc-lbl">在住房间</span>
          </div>
          <div class="stat-card card-room card-dirty">
            <span class="sc-val">{{ todayStats.dirtyRooms || 0 }}</span>
            <span class="sc-lbl">待打扫</span>
          </div>
          <div class="stat-card card-room card-vacant">
            <span class="sc-val">{{ todayStats.vacantRooms || 0 }}</span>
            <span class="sc-lbl">空房</span>
          </div>
          <div class="stat-card card-room card-reserved">
            <span class="sc-val">{{ todayStats.reservedRooms || 0 }}</span>
            <span class="sc-lbl">已预订</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 房间列表 -->
    <div class="list-section" v-loading="roomListLoading">
      <div class="filter-pills">
        <span class="pill" :class="{ active: filterStatus === '' }" @click="setFilter('')">全部</span>
        <span class="pill pill-occ" :class="{ active: filterStatus === BED_STATUS.OCCUPIED }"
          @click="setFilter(BED_STATUS.OCCUPIED)">在住</span>
        <span class="pill pill-dirty" :class="{ active: filterStatus === BED_STATUS.DIRTY }"
          @click="setFilter(BED_STATUS.DIRTY)">待打扫</span>
        <span class="pill pill-vac" :class="{ active: filterStatus === BED_STATUS.VACANT }"
          @click="setFilter(BED_STATUS.VACANT)">空房</span>
        <span class="pill pill-res" :class="{ active: filterStatus === BED_STATUS.RESERVED }"
          @click="setFilter(BED_STATUS.RESERVED)">已预订</span>
      </div>

      <div class="room-list">
        <div v-for="room in filteredRoomList" :key="room.roomId" class="room-item">
          <div class="room-head">
            <div class="rh-main">
              <span class="rh-path">{{ room.fullPath }}</span>
              <span class="rh-gender" :class="'rg-' + (room.roomGender || 'NOLIMIT').toLowerCase()">{{ room.roomGenderName }}</span>
              <span class="rh-badge" :class="'rh-' + room.roomStatus.toLowerCase()">{{ room.roomStatusName }}</span>
            </div>
            <div class="rh-beds">
              <span class="bed-count" v-if="room.occupiedBeds">住{{ room.occupiedBeds }}</span>
              <span class="bed-count bc-dirty" v-if="room.dirtyBeds">待{{ room.dirtyBeds }}</span>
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
                <el-button v-if="bed.status === BED_STATUS.OCCUPIED" size="small" plain type="warning"
                  @click="handleCheckOut(bed.bedId)">退房</el-button>
                <el-button v-if="bed.status === BED_STATUS.DIRTY" size="small" plain type="success"
                  @click="handleMarkCleaned(bed.bedId)">打扫完成</el-button>
                <el-button v-if="bed.status === BED_STATUS.VACANT" size="small" plain type="primary"
                  @click="handleCheckIn(bed.bedId)">入住</el-button>
                <template v-if="bed.status === BED_STATUS.RESERVED">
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

    <!-- 日历弹层 -->
    <el-dialog v-model="calendarDialogVisible" title="选择日期" width="900px" top="5vh" class="calendar-dialog">
      <!-- 月份切换 -->
      <div class="calendar-header">
        <el-button :icon="ArrowLeft" text @click="changeMonth(-1)" class="nav-btn" />
        <span class="month-text">{{ currentYear }}年{{ String(currentMonth).padStart(2, '0') }}月</span>
        <el-button :icon="ArrowRight" text @click="changeMonth(1)" class="nav-btn" />
        <el-button size="small" round @click="goToday" :type="isCurrentMonth ? 'primary' : 'default'">今天</el-button>
      </div>

      <!-- 星期栏 -->
      <div class="weekday-bar">
        <div v-for="(day, idx) in weekDays" :key="idx" class="weekday">
          <span class="wd-label">{{ day }}</span>
        </div>
      </div>

      <!-- 日历网格 -->
      <div class="calendar">
        <div v-for="(cell, idx) in calendarCells" :key="idx"
          class="cal-cell"
          :class="{
            'cal-other': !cell.isCurrentMonth,
            'cal-today': cell.isToday,
            'cal-active': cell.isCurrentMonth && cell.stats && cell.stats.totalBeds > 0
          }"
          @click="cell.isCurrentMonth && selectDate(cell)">
          <div class="cal-date">
            <span class="day-num">{{ cell.day }}</span>
          </div>
          <div class="cal-info" v-if="cell.isCurrentMonth && cell.stats && cell.stats.totalBeds > 0">
            <!-- 第一行：空闲x, 待打扫y -->
            <div class="cal-row cal-bed-row-line">
              <span class="cal-tag cal-vacant">空闲{{ cell.stats.vacantBeds }}</span>
              <span class="cal-tag cal-dirty">待打扫{{ cell.stats.dirtyBeds }}</span>
            </div>
            <!-- 第二行：预订z, 在住a -->
            <div class="cal-row cal-bed-row-line">
              <span class="cal-tag cal-reserved">预订{{ cell.stats.reservedBeds }}</span>
              <span class="cal-tag cal-occupied">在住{{ cell.stats.occupiedBeds }}</span>
            </div>
            <!-- 人数统计 -->
            <div class="cal-row cal-people-row">
              <span class="people-num">{{ cell.stats.totalPeople }}<em>人</em></span>
            </div>
          </div>
        </div>
      </div>
    </el-dialog>

    <!-- 入住弹层 -->
    <el-dialog v-model="checkInDialogVisible" title="办理入住" width="500px" :close-on-click-modal="false">
      <el-form ref="checkInFormRef" :model="checkInForm" :rules="checkInRules" label-width="100px">
        <el-form-item label="床位" prop="bedDesc">
          <el-input v-model="checkInForm.bedDesc" disabled />
        </el-form-item>
        <el-form-item label="住宿人员" prop="residentId">
          <div style="display: flex; gap: 8px; width: 100%">
            <el-select 
              v-model="checkInForm.residentId" 
              filterable 
              placeholder="请选择待审核人员" 
              style="flex: 1"
              size="default"
              @change="onResidentSelect"
            >
              <el-option 
                v-for="r in pendingAuditList" 
                :key="r.id" 
                :label="r.name + (r.phone ? ' · ' + r.phone : '')" 
                :value="r.id" 
              />
            </el-select>
            <el-button type="primary" @click="openAddResident">
              <Icon icon="ep:plus" /> 直接登记
            </el-button>
          </div>
        </el-form-item>
        <el-form-item label="入住时间" prop="checkInTime">
          <el-date-picker 
            v-model="checkInForm.checkInTime" 
            type="datetime" 
            placeholder="选择入住时间" 
            value-format="YYYY-MM-DD HH:mm:ss" 
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="预计离开时间" prop="expectedCheckOutTime">
          <el-date-picker 
            v-model="checkInForm.expectedCheckOutTime" 
            type="datetime" 
            placeholder="选择预计离开时间（选填）" 
            value-format="YYYY-MM-DD HH:mm:ss" 
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="checkInForm.remark" type="textarea" :rows="3" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="checkInDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmCheckIn" :disabled="!checkInForm.residentId">确认入住</el-button>
      </template>
    </el-dialog>

    <!-- 退房弹窗 -->
    <el-dialog v-model="checkOutDialogVisible" title="办理退房" width="450px" :close-on-click-modal="false">
      <el-form :model="checkOutForm" label-width="100px">
        <el-form-item label="退房时间">
          <el-date-picker
            v-model="checkOutForm.checkOutTime"
            type="datetime"
            placeholder="选择退房时间"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="checkOutForm.remark" type="textarea" :rows="3" placeholder="请输入退房备注（选填）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="checkOutDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitCheckOut" :loading="submitLoading">确认退房</el-button>
      </template>
    </el-dialog>

    <!-- 新增住宿人员弹窗 -->
    <el-dialog v-model="addResidentVisible" title="直接登记住宿人员" width="800px" :close-on-click-modal="false">
      <el-form ref="addResidentFormRef" :model="addResidentForm" :rules="addResidentRules" label-width="120px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="姓名" prop="name">
              <el-input v-model="addResidentForm.name" placeholder="请输入姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="性别" prop="gender">
              <el-select v-model="addResidentForm.gender" placeholder="请选择性别" style="width: 100%">
                <el-option label="男" value="MAN" />
                <el-option label="女" value="WOMAN" />
                <el-option label="不限" value="NOLIMIT" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="身份证号" prop="idCard">
              <el-input v-model="addResidentForm.idCard" placeholder="请输入身份证号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="addResidentForm.phone" placeholder="请输入手机号" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="民族" prop="nation">
              <el-select v-model="addResidentForm.nation" placeholder="请选择民族" filterable style="width: 100%">
                <el-option label="汉族" value="汉族" />
                <el-option label="蒙古族" value="蒙古族" />
                <el-option label="回族" value="回族" />
                <el-option label="藏族" value="藏族" />
                <el-option label="维吾尔族" value="维吾尔族" />
                <el-option label="苗族" value="苗族" />
                <el-option label="彝族" value="彝族" />
                <el-option label="壮族" value="壮族" />
                <el-option label="布依族" value="布依族" />
                <el-option label="朝鲜族" value="朝鲜族" />
                <el-option label="满族" value="满族" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="出生日期" prop="birthDate">
              <el-date-picker
                v-model="addResidentForm.birthDate"
                type="date"
                placeholder="选择出生日期"
                value-format="YYYY-MM-DD"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="籍贯" prop="nativePlace">
              <el-input v-model="addResidentForm.nativePlace" placeholder="请输入籍贯" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="登记日期" prop="registerDate">
              <el-date-picker
                v-model="addResidentForm.registerDate"
                type="date"
                placeholder="选择登记日期"
                value-format="YYYY-MM-DD"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="分类" prop="category">
              <el-select v-model="addResidentForm.category" placeholder="请选择分类" style="width: 100%">
                <el-option label="法师" value="fashi" />
                <el-option label="居士" value="jushi" />
                <el-option label="义工" value="yigong" />
                <el-option label="访客" value="fangke" />
                <el-option label="其他" value="qita" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="地址" prop="address">
          <el-input v-model="addResidentForm.address" placeholder="请输入地址" type="textarea" :rows="2" />
        </el-form-item>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="身份证有效期限" prop="idCardValidity">
              <el-input v-model="addResidentForm.idCardValidity" placeholder="例：2020.01.01-2030.01.01" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="火种采集" prop="fireSeedCollection">
              <el-input v-model="addResidentForm.fireSeedCollection" placeholder="请输入火种采集" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="备注" prop="remark">
          <el-input v-model="addResidentForm.remark" type="textarea" :rows="2" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addResidentVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAddResident">确定</el-button>
      </template>
    </el-dialog>

    <!-- 房间预定弹窗 -->
    <el-dialog v-model="reservationDialogVisible" title="房间预定" width="900px" :close-on-click-modal="false">
      <el-form :model="reservationForm" label-width="120px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="预定开始时间" required>
              <el-date-picker
                v-model="reservationForm.startDate"
                type="datetime"
                placeholder="选择开始时间"
                value-format="YYYY-MM-DD HH:mm:ss"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="预定结束时间" required>
              <el-date-picker
                v-model="reservationForm.endDate"
                type="datetime"
                placeholder="选择结束时间"
                value-format="YYYY-MM-DD HH:mm:ss"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="性别" required>
              <el-select v-model="reservationForm.gender" placeholder="请选择性别" style="width: 100%" @change="loadAvailableBeds">
                <el-option label="男" value="MAN" />
                <el-option label="女" value="WOMAN" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="住户姓名">
              <el-input v-model="reservationForm.residentName" placeholder="选填" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="选择床位" required>
          <el-select 
            v-model="reservationForm.bedId" 
            placeholder="请先选择日期和性别" 
            style="width: 100%"
            :loading="availableBedsLoading"
            filterable
          >
            <el-option 
              v-for="bed in availableBeds" 
              :key="bed.bedId" 
              :label="bed.bedDesc + ' (' + bed.genderName + ')'" 
              :value="bed.bedId"
            />
          </el-select>
          <div v-if="reservationForm.startDate && reservationForm.endDate && reservationForm.gender" style="margin-top: 8px; color: #909399; font-size: 12px;">
            已筛选出 {{ availableBeds.length }} 个空闲床位
          </div>
        </el-form-item>
        
        <el-form-item label="备注">
          <el-input v-model="reservationForm.remark" type="textarea" :rows="3" placeholder="选填" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reservationDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReservation" :disabled="!reservationForm.bedId">确认预定</el-button>
      </template>
    </el-dialog>

    <!-- 人员列表弹层 -->
    <el-dialog v-model="residentDialogVisible" :title="residentDialogTitle" width="800px" :close-on-click-modal="false">
      <el-table :data="residentList" v-loading="residentLoading" stripe border>
        <el-table-column label="序号" type="index" width="60" align="center" />
        <el-table-column label="姓名" prop="name" align="center" min-width="100" />
        <el-table-column label="性别" prop="genderName" align="center" width="80" />
        <el-table-column label="人员类别" prop="categoryName" align="center" width="100" />
        <el-table-column label="电话" prop="phone" align="center" min-width="120" />
        <el-table-column label="入住房间" align="center" min-width="150">
          <template #default="{ row }">
            <span v-if="row.roomPath">{{ row.roomPath }}<br/><small style="color: #909399">{{ row.bedNo }}{{ row.positionName }}</small></span>
            <span v-else style="color: #909399">-</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" width="100" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="viewResident(row)">查看</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, reactive, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ArrowLeft, ArrowRight, Loading, Calendar, Download } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { RoomBusinessApi, type DailyStatsSummaryVO, type RoomBusinessDetailVO } from '@/api/fabaosi/accommodation/roomBusiness'
import { BED_STATUS } from '@/api/fabaosi/accommodation/bed'
import { AccommodationAuditApi, type AccommodationAuditVO } from '@/api/fabaosi/accommodation/audit'
import { ResidentApi } from '@/api/fabaosi/accommodation/resident'
import download from '@/utils/download'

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

// 今天的日期字符串
const todayDateStr = computed(() => {
  const today = new Date()
  return `${today.getFullYear()}-${String(today.getMonth() + 1).padStart(2, '0')}-${String(today.getDate()).padStart(2, '0')}`
})

// 弹层状态
const calendarDialogVisible = ref(false)
const selectedDate = ref<string>(todayDateStr.value)
const dayStats = ref<DailyStatsSummaryVO>({} as DailyStatsSummaryVO)
const roomList = ref<RoomBusinessDetailVO[]>([])
const roomListLoading = ref(false)
const filterStatus = ref('')
const loading = ref(false)

// 入住弹层
const checkInDialogVisible = ref(false)
const checkInBedId = ref<number>(0)
const checkInBedGender = ref<string>('')  // 当前床位的性别限制
const checkInFormRef = ref()
const checkInForm = reactive({
  bedId: 0,
  bedDesc: '',
  residentId: undefined as number | undefined,
  residentName: '',
  checkInTime: '',
  expectedCheckOutTime: '',
  remark: ''
})
const checkInRules = {
  residentId: [{ required: true, message: '请选择待审核人员', trigger: 'change' }],
  checkInTime: [{ required: true, message: '请选择入住时间', trigger: 'change' }]
}

// 待审核列表
const pendingAuditList = ref<AccommodationAuditVO[]>([])

// 新增住宿人员相关
const addResidentVisible = ref(false)
const addResidentFormRef = ref()
const addResidentForm = reactive({
  name: '',
  gender: 'MAN',
  idCard: '',
  phone: '',
  nation: '',
  nativePlace: '',
  birthDate: '',
  address: '',
  idCardValidity: '',
  fireSeedCollection: '',
  registerDate: '',
  category: 'jushi',
  remark: ''
})
const addResidentRules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  gender: [{ required: true, message: '请选择性别', trigger: 'change' }]
}

// 执行刷新状态
const snapshotLoading = ref(false)

// 今天的统计数据
const todayStats = computed(() => {
  return dayStats.value || ({} as DailyStatsSummaryVO)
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

  console.log('[日历] monthlyStats数据条数:', monthlyStats.value.length, 'todayStr:', todayStr)
  if (monthlyStats.value.length > 0) {
    console.log('[日历] monthlyStats第一条:', JSON.stringify(monthlyStats.value[0]))
  }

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

const filteredRoomList = computed(() => {
  if (!filterStatus.value) {
    // 未筛选时，返回原始房间列表，床位也保持原样
    return roomList.value.map(room => ({
      ...room,
      beds: room.beds  // 显示所有床位
    }))
  }
  
  // 根据状态过滤：房间包含指定状态的床位即可
  return roomList.value
    .map(room => {
      // 过滤出符合状态的床位
      const filteredBeds = room.beds.filter(bed => {
        switch (filterStatus.value) {
          case 'OCCUPIED': return bed.status === 'OCCUPIED'
          case 'DIRTY': return bed.status === 'DIRTY'
          case 'VACANT': return bed.status === 'VACANT'
          case 'RESERVED': return bed.status === 'RESERVED'
          default: return true
        }
      })
      
      // 只返回有符合条件床位的房间
      if (filteredBeds.length > 0) {
        return {
          ...room,
          beds: filteredBeds  // 只显示符合条件的床位
        }
      }
      return null
    })
    .filter(room => room !== null)  // 移除null项
})

// 加载月度数据
async function loadMonthlyStats() {
  try {
    const data = await RoomBusinessApi.getMonthlyStats(currentYear.value, currentMonth.value)
    console.log('[日历] 月度统计数据:', data)
    if (data && data.length > 0) {
      // 修复：如果date是数组[2026,6,1]，转为字符串"2026-06-01"
      const first = data[0] as any
      if (Array.isArray(first.date)) {
        console.warn('[日历] 日期为数组格式，执行转换修复')
        data.forEach((item: any) => {
          if (Array.isArray(item.date)) {
            const [y, m, d] = item.date
            item.date = `${y}-${String(m).padStart(2, '0')}-${String(d).padStart(2, '0')}`
          }
        })
      }
      console.log('[日历] 第一条数据示例:', JSON.stringify(data[0]))
      console.log('[日历] totalBeds值:', (data[0] as any).totalBeds, 'occupiedBeds:', (data[0] as any).occupiedBeds)
    }
    monthlyStats.value = data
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

function getWeekDay(dateStr: string): string {
  const d = new Date(dateStr)
  const days = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
  return days[d.getDay()]
}

function setFilter(status: string) {
  filterStatus.value = status
  loadRoomList()
}

// 打开日历弹层，同时加载月度统计数据
async function openCalendar() {
  calendarDialogVisible.value = true
  // 强制重新加载月度统计数据
  await loadMonthlyStats()
}

// 手动执行刷新 - 直接刷新当前页面数据
async function handleGenerateSnapshot() {
  snapshotLoading.value = true
  try {
    // 直接刷新当前选中日期的所有数据
    await loadTodayData()
    await loadMonthlyStats()
    ElMessage.success('刷新完成')
  } catch (e) {
    ElMessage.error('刷新失败，请稍后重试')
  } finally {
    snapshotLoading.value = false
  }
}

// 房态导出Excel
async function handleExportExcel() {
  try {
    const data = await RoomBusinessApi.exportAccommodationDetail()
    // console.log('[导出] 返回数据类型:', typeof data)
    // console.log('[导出] 返回数据:', data)
    // console.log('[导出] 是否为Blob:', data instanceof Blob)
    // console.log('[导出] 数据大小:', data.size)
    // console.log('[导出] 数据类型:', data.type)
    
    // 生成带时间戳的文件名
    const now = new Date()
    const timestamp = `${now.getFullYear()}${String(now.getMonth() + 1).padStart(2, '0')}${String(now.getDate()).padStart(2, '0')}${String(now.getHours()).padStart(2, '0')}${String(now.getMinutes()).padStart(2, '0')}${String(now.getSeconds()).padStart(2, '0')}`
    const fileName = `法宝寺安单明细表-${timestamp}.xlsx`
    download.excel(data, fileName)
  } catch (e) {
    // console.error('[导出] 错误:', e)
    ElMessage.error('导出失败，请稍后重试')
  }
}

// 住宿人员导出Excel
async function handleExportResidents() {
  try {
    const data = await RoomBusinessApi.exportResidents()
    
    // 生成带时间戳的文件名
    const now = new Date()
    const timestamp = `${now.getFullYear()}${String(now.getMonth() + 1).padStart(2, '0')}${String(now.getDate()).padStart(2, '0')}${String(now.getHours()).padStart(2, '0')}${String(now.getMinutes()).padStart(2, '0')}${String(now.getSeconds()).padStart(2, '0')}`
    const fileName = `法宝寺住宿人员明细表-${timestamp}.xlsx`
    download.excel(data, fileName)
  } catch (e) {
    ElMessage.error('导出失败，请稍后重试')
  }
}

// 加载今日数据
async function loadTodayData() {
  loading.value = true
  try {
    // 使用 selectedDate 而不是 todayDateStr，这样可以支持查看历史日期
    const stats = await RoomBusinessApi.getDailyStats(selectedDate.value)
    dayStats.value = stats || {} as DailyStatsSummaryVO
    await loadRoomList()
  } catch (e) {
    console.error('加载数据失败', e)
  } finally {
    loading.value = false
  }
}

// 选择日期
async function selectDate(cell: any) {
  if (!cell.dateStr) return
  selectedDate.value = cell.dateStr
  calendarDialogVisible.value = false
  
  // 加载选中日期的数据
  loading.value = true
  try {
    const stats = await RoomBusinessApi.getDailyStats(cell.dateStr)
    dayStats.value = stats || {} as DailyStatsSummaryVO
    await loadRoomList()
  } catch (e) {
    console.error('加载数据失败', e)
  } finally {
    loading.value = false
  }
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
const checkOutDialogVisible = ref(false)
const checkOutBedId = ref<number>(0)
const checkOutForm = reactive({ checkOutTime: '', remark: '' })
const submitLoading = ref(false)

async function handleCheckOut(bedId: number) {
  checkOutBedId.value = bedId
  const now = new Date()
  const y = now.getFullYear()
  const m = String(now.getMonth() + 1).padStart(2, '0')
  const d = String(now.getDate()).padStart(2, '0')
  const h = String(now.getHours()).padStart(2, '0')
  const min = String(now.getMinutes()).padStart(2, '0')
  const s = String(now.getSeconds()).padStart(2, '0')
  checkOutForm.checkOutTime = `${y}-${m}-${d} ${h}:${min}:${s}`
  checkOutForm.remark = ''
  checkOutDialogVisible.value = true
}

async function submitCheckOut() {
  submitLoading.value = true
  try {
    await RoomBusinessApi.checkOut(checkOutBedId.value, checkOutForm.checkOutTime, checkOutForm.remark)
    ElMessage.success('退房成功')
    checkOutDialogVisible.value = false
    await loadRoomList()
    await loadMonthlyStats()
  } catch (e) {
    // 错误已由拦截器处理
  } finally {
    submitLoading.value = false
  }
}

// 操作：打扫完成
async function handleMarkCleaned(bedId: number) {
  try {
    await ElMessageBox.confirm('确认该房间已打扫完成？打扫后床位将恢复空闲可预定。', '打扫确认', {
      confirmButtonText: '确认已打扫',
      cancelButtonText: '取消',
      type: 'info'
    })
  } catch {
    return
  }
  await RoomBusinessApi.markCleaned(bedId)
  ElMessage.success('打扫完成')
  await loadRoomList()
  await loadMonthlyStats()
}

// 操作：入住
async function handleCheckIn(bedId: number) {
  checkInBedId.value = bedId
  
  // 获取床位信息，构造完整路径
  const bed = roomList.value.flatMap(r => r.beds).find(b => b.bedId === bedId)
  const room = roomList.value.find(r => r.beds.some(b => b.bedId === bedId))
  
  checkInForm.bedId = bedId
  checkInForm.bedDesc = room ? `${room.fullPath} - ${bed?.bedNo || ''}` : ''
  checkInForm.residentId = undefined
  checkInForm.residentName = ''
  
  // 保存床位性别限制
  checkInBedGender.value = room?.roomGender || 'NOLIMIT'
  
  // 设置默认入住时间为当前时间
  const now = new Date()
  const year = now.getFullYear()
  const month = String(now.getMonth() + 1).padStart(2, '0')
  const day = String(now.getDate()).padStart(2, '0')
  const hours = String(now.getHours()).padStart(2, '0')
  const minutes = String(now.getMinutes()).padStart(2, '0')
  const seconds = String(now.getSeconds()).padStart(2, '0')
  checkInForm.checkInTime = `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
  checkInForm.expectedCheckOutTime = ''
  checkInForm.remark = ''
  
  checkInDialogVisible.value = true
  
  // 加载待审核列表（根据房间性别筛选）
  try {
    const res = await AccommodationAuditApi.getPage({ 
      pageNo: 1, 
      pageSize: 200,
      status: 0  // 0表示待审核
    })
    
    // 根据床位性别过滤待审核人员
    let auditList = res?.list || []
    if (checkInBedGender.value !== 'NOLIMIT') {
      // 如果房间有性别限制，只显示对应性别的待审核人员
      auditList = auditList.filter(audit => audit.gender === checkInBedGender.value)
    }
    
    pendingAuditList.value = auditList
  } catch (e) {
    pendingAuditList.value = []
  }
}

// 选择待审核人员时同步设置 residentName
function onResidentSelect(residentId: number) {
  const person = pendingAuditList.value.find(r => r.id === residentId)
  if (person) {
    checkInForm.residentName = person.name || ''
  }
}

async function confirmCheckIn() {
  if (!checkInFormRef.value) return
  
  try {
    await checkInFormRef.value.validate()
  } catch (e) {
    return
  }
  
  try {
    await RoomBusinessApi.checkIn(
      checkInForm.bedId, 
      checkInForm.residentId!,
      checkInForm.residentName || undefined,
      checkInForm.checkInTime || undefined,
      checkInForm.expectedCheckOutTime || undefined,
      checkInForm.remark || undefined
    )
    ElMessage.success('入住成功')
    checkInDialogVisible.value = false
    await loadRoomList()
    await loadMonthlyStats()
  } catch (e) {
    // 错误已由拦截器处理
  }
}

// 打开新增住宿人员弹窗
const openAddResident = () => {
  // 重置表单
  addResidentForm.name = ''
  
  // 根据床位性别设置默认值
  if (checkInBedGender.value && checkInBedGender.value !== 'NOLIMIT') {
    // 如果床位有性别限制，使用该性别
    addResidentForm.gender = checkInBedGender.value
  } else {
    // 否则默认为男
    addResidentForm.gender = 'MAN'
  }
  
  addResidentForm.idCard = ''
  addResidentForm.phone = ''
  addResidentForm.nation = ''
  addResidentForm.nativePlace = ''
  addResidentForm.birthDate = ''
  addResidentForm.address = ''
  addResidentForm.idCardValidity = ''
  addResidentForm.fireSeedCollection = ''
  addResidentForm.registerDate = new Date().toISOString().split('T')[0]
  addResidentForm.category = '居士'
  addResidentForm.remark = ''
  
  // 打开弹窗
  addResidentVisible.value = true
}

// 处理新增住宿人员
const handleAddResident = async () => {
  // 验证表单
  await addResidentFormRef.value.validate()
  
  try {
    // 调用API创建人员
    const result = await ResidentApi.create(addResidentForm)
    ElMessage.success('添加成功')
    
    // 关闭弹窗
    addResidentVisible.value = false
    
    // 回显到入住弹窗的住宿人员字段
    const residentName = addResidentForm.name
    const residentId = typeof result === 'number' ? result : (result as any)?.id
    
    checkInForm.residentId = residentId
    checkInForm.residentName = residentName
    
    // 刷新待审核列表
    const res = await AccommodationAuditApi.getPage({ 
      pageNo: 1, 
      pageSize: 200,
      status: 0
    })
    pendingAuditList.value = res?.list || []
  } catch (e) {
    // 错误已由拦截器处理
  }
}

// 操作：退订
async function handleCancelReservation(bedId: number) {
  await ElMessageBox.confirm('确认退订该预订？', '退订确认')
  await RoomBusinessApi.cancelReservation(bedId)
  ElMessage.success('退订成功')
  await loadRoomList()
  await loadMonthlyStats()
}

// 操作：已预订入住
async function handleReservedCheckIn(bedId: number) {
  await ElMessageBox.confirm('确认将预订床位转为入住？', '入住确认')
  await RoomBusinessApi.reservedCheckIn(bedId)
  ElMessage.success('入住成功')
  await loadRoomList()
  await loadMonthlyStats()
}

// ========== 房屋预定相关 ==========
const reservationDialogVisible = ref(false)
const availableBedsLoading = ref(false)
const availableBeds = ref<any[]>([])
const reservationForm = reactive({
  startDate: '',
  endDate: '',
  gender: 'MAN',
  bedId: undefined as number | undefined,
  residentName: '',
  remark: ''
})

// 打开预定弹窗
function openReservation() {
  // 重置表单
  reservationForm.startDate = ''
  reservationForm.endDate = ''
  reservationForm.gender = 'MAN'
  reservationForm.bedId = undefined
  reservationForm.residentName = ''
  reservationForm.remark = ''
  availableBeds.value = []
  reservationDialogVisible.value = true
}

// 加载空闲床位
async function loadAvailableBeds() {
  if (!reservationForm.startDate || !reservationForm.endDate || !reservationForm.gender) {
    availableBeds.value = []
    return
  }
  
  // 验证日期
  if (new Date(reservationForm.startDate) >= new Date(reservationForm.endDate)) {
    ElMessage.warning('开始时间必须早于结束时间')
    availableBeds.value = []
    return
  }
  
  availableBedsLoading.value = true
  try {
    const beds = await RoomBusinessApi.getAvailableBeds(
      reservationForm.startDate,
      reservationForm.endDate,
      reservationForm.gender
    )
    availableBeds.value = beds || []
    reservationForm.bedId = undefined
  } catch (e) {
    console.error('加载空闲床位失败', e)
    availableBeds.value = []
  } finally {
    availableBedsLoading.value = false
  }
}

// 提交预定
async function submitReservation() {
  if (!reservationForm.bedId) {
    ElMessage.warning('请选择床位')
    return
  }
  if (!reservationForm.startDate || !reservationForm.endDate) {
    ElMessage.warning('请选择预定时间')
    return
  }
  if (!reservationForm.gender) {
    ElMessage.warning('请选择性别')
    return
  }
  
  try {
    await RoomBusinessApi.reserveBed({
      bedId: reservationForm.bedId,
      startDate: reservationForm.startDate,
      endDate: reservationForm.endDate,
      residentName: reservationForm.residentName || undefined,
      residentGender: reservationForm.gender,
      remark: reservationForm.remark || undefined
    })
    ElMessage.success('预定成功')
    reservationDialogVisible.value = false
    await loadRoomList()
    await loadMonthlyStats()
  } catch (e) {
    // 错误已由拦截器处理
  }
}

// 监听日期变化，自动加载空闲床位
watch(() => [reservationForm.startDate, reservationForm.endDate, reservationForm.gender], () => {
  if (reservationForm.startDate && reservationForm.endDate && reservationForm.gender) {
    loadAvailableBeds()
  }
})

// ========== 人员列表弹层 ==========
const router = useRouter()
const residentDialogVisible = ref(false)
const residentDialogTitle = ref('')
const residentList = ref<any[]>([])
const residentLoading = ref(false)

// 类别标题映射
const categoryTitleMap: Record<string, string> = {
  MALE_MONK: '出家男众',
  FEMALE_MONK: '出家女众',
  MALE_LAITY: '在家男众',
  FEMALE_LAITY: '在家女众',
  TEMPORARY_LEAVE: '暂时离寺'
}

// 打开人员列表弹层
async function openResidentDialog(categoryType: string) {
  residentDialogTitle.value = categoryTitleMap[categoryType] || '人员列表'
  residentDialogVisible.value = true
  residentLoading.value = true
  
  try {
    const data = await RoomBusinessApi.getResidentsByCategory(categoryType)
    residentList.value = data || []
  } catch (e) {
    console.error('加载人员列表失败', e)
    residentList.value = []
  } finally {
    residentLoading.value = false
  }
}

// 查看人员详情 - 跳转到入住管理页面并搜索
function viewResident(row: any) {
  // 跳转到入住管理页面，并通过 URL 参数传递搜索关键词
  router.push({
    path: '/accommodation/checkin-management',
    query: { searchName: row.name }
  })
  residentDialogVisible.value = false
}

onMounted(() => {
  loadTodayData()
  loadMonthlyStats()
})
</script>

<style scoped lang="scss">
.room-business-container {
  padding: 10px 24px 16px;
  background: #f5f7fa;
  height: calc(100vh - 84px);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

/* ========== 顶部工具栏 ========== */
.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  padding: 12px 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  margin-bottom: 12px;
}

.toolbar-center {
  flex: 1;
  text-align: center;

  .page-title {
    margin: 0;
    font-size: 18px;
    font-weight: 700;
    color: #303133;
  }
}

.toolbar-right {
  display: flex;
  align-items: center;
  gap: 8px;
}

/* ========== 统计区 ========== */
.stats-section {
  display: flex;
  gap: 12px;
  margin-bottom: 12px;

  @media (max-width: 800px) { flex-direction: column; }
}

.stat-block {
  flex: 1;
  background: #fff;
  border-radius: 8px;
  padding: 12px 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);

  .stat-title {
    font-size: 13px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 10px;
    display: flex;
    align-items: center;
    gap: 12px;
  }
  
  .stat-total {
    font-size: 20px;
    font-weight: 800;
    color: #409eff;
    
    em {
      font-size: 13px;
      font-style: normal;
      font-weight: 600;
      margin-left: 2px;
    }
  }
  .stat-note {
    font-size: 12px;
    color: #909399;
    margin-left: 4px;
    font-weight: normal;
  }
}

.stat-cards {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 8px;

  .stat-block:nth-child(2) & {
    grid-template-columns: repeat(4, 1fr);
  }
}

.stat-card {
  text-align: center;
  padding: 10px 6px;
  border-radius: 8px;
  background: #f5f7fa;
  transition: transform 0.2s;

  &:hover { transform: translateY(-2px); }

  &.clickable {
    cursor: pointer;
    &:hover {
      background: #ecf5ff;
      box-shadow: 0 2px 8px rgba(64, 158, 255, 0.2);
    }
  }

  .sc-val {
    font-size: 22px;
    font-weight: 800;
    line-height: 1;
  }
  .sc-lbl {
    font-size: 11px;
    color: #909399;
    margin-top: 4px;
    display: block;
  }
}

.card-total { .sc-val { color: #409eff; } }
.card-mm { .sc-val { color: #67c23a; } }
.card-mf { .sc-val { color: #e6a23c; } }
.card-lm { .sc-val { color: #909399; } }
.card-lf { .sc-val { color: #f56c6c; } }
.card-temp-leave { .sc-val { color: #909399; } }

.card-occ { background: #e1f3d8; .sc-val { color: #67c23a; } }
.card-dirty { background: #fdf6ec; .sc-val { color: #e6a23c; } }
.card-vacant { background: #f4f4f5; .sc-val { color: #909399; } }
.card-reserved { background: #ecf5ff; .sc-val { color: #409eff; } }

/* ========== 列表区 ========== */
.list-section {
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  flex: 1;
  min-height: 0;
  display: flex;
  flex-direction: column;
}

.filter-pills {
  display: flex;
  gap: 8px;
  padding: 10px 16px;
  border-bottom: 1px solid #ebeef5;
  flex-shrink: 0;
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
  flex: 1;
  overflow-y: auto;
  padding: 0 8px;
  min-height: 0;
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
  .rh-gender {
    font-size: 11px;
    padding: 2px 6px;
    border-radius: 4px;
    font-weight: 600;
  }
  .rg-man { background: #ecf5ff; color: #409eff; }
  .rg-woman { background: #fef0f5; color: #f56c6c; }
  .rg-nolimit { background: #f4f4f5; color: #909399; }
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

/* ========== 日历弹层 ========== */
:deep(.calendar-dialog) {
  .el-dialog__body { padding: 20px; }
}

.calendar-header {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  margin-bottom: 16px;

  .nav-btn {
    color: #909399;
    &:hover { color: #409eff; }
  }

  .month-text {
    font-size: 18px;
    font-weight: 700;
    color: #303133;
  }
}

/* 星期栏 */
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

/* 日历网格 */
.calendar {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 2px;
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
}

.cal-cell {
  min-height: 100px;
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

  .cal-bed-row-line {
    justify-content: center;
  }

  // 文字标签样式
  .cal-tag {
    font-size: 11px;
    padding: 1px 4px;
    border-radius: 3px;
    line-height: 1.4;
    white-space: nowrap;
  }
  .cal-vacant { background: #f4f4f5; color: #909399; }
  .cal-dirty { background: #fdf6ec; color: #e6a23c; }
  .cal-reserved { background: #ecf5ff; color: #409eff; }
  .cal-occupied { background: #e1f3d8; color: #67c23a; }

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
