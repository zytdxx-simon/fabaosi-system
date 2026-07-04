<template>
  <ContentWrap>
    <!-- 搜索栏 -->
    <el-form
      ref="queryFormRef"
      :model="queryParams"
      :inline="true"
      class="mb-5px"
    >
      <el-form-item label="姓名" prop="name">
        <el-input
          v-model="queryParams.name"
          placeholder="请输入姓名"
          clearable
          class="!w-200px"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="手机号" prop="phone">
        <el-input
          v-model="queryParams.phone"
          placeholder="请输入手机号"
          clearable
          class="!w-200px"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="来源" prop="sourceType">
        <el-select
          v-model="queryParams.sourceType"
          placeholder="请选择来源"
          clearable
          class="!w-200px"
        >
          <el-option label="活动报名" value="activity_registration" />
          <el-option label="手动申请" value="manual" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select
          v-model="queryParams.status"
          placeholder="请选择状态"
          clearable
          class="!w-200px"
        >
          <el-option label="待审核" :value="0" />
          <el-option label="已通过" :value="1" />
          <el-option label="已拒绝" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item class="!mb-0">
        <el-button type="primary" @click="handleQuery">
          <Icon icon="ep:search" class="mr-5px" /> 搜索
        </el-button>
        <el-button @click="resetQuery">
          <Icon icon="ep:refresh" class="mr-5px" /> 重置
        </el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <!-- 列表 -->
  <ContentWrap>
    <!-- 操作按钮 -->
    <div class="mb-5px">
      <el-button
        type="success"
        plain
        :disabled="selectedIds.length === 0"
        @click="handleBatchApprove"
      >
        <Icon icon="ep:check" class="mr-5px" /> 批量通过
      </el-button>
      <el-button
        type="danger"
        plain
        :disabled="selectedIds.length === 0"
        @click="handleBatchReject"
      >
        <Icon icon="ep:close" class="mr-5px" /> 批量拒绝
      </el-button>
      <el-button
        type="warning"
        plain
        @click="handleExport"
      >
        <Icon icon="ep:download" class="mr-5px" /> 导出
      </el-button>
      <el-button
        type="warning"
        plain
        @click="openBlacklistDialog"
      >
        <Icon icon="ep:warning" class="mr-5px" /> 查看黑名单
      </el-button>
      <span v-if="selectedIds.length > 0" class="ml-10px text-gray-500">
        已选择 {{ selectedIds.length }} 条
      </span>
    </div>

    <el-table
      v-loading="loading"
      :data="auditList"
      :stripe="true"
      :show-overflow-tooltip="true"
      size="small"
      :cell-style="{ padding: '8px 4px' }"
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="序号" type="index" width="60" align="center" />
      <el-table-column label="姓名" align="center" prop="name" width="100" />
      <el-table-column label="性别" align="center" prop="gender" width="80">
        <template #default="scope">
          <el-tag v-if="scope.row.gender?.toUpperCase() === 'MAN'" type="primary" size="small">男</el-tag>
          <el-tag v-else-if="scope.row.gender?.toUpperCase() === 'WOMAN'" type="danger" size="small">女</el-tag>
          <span v-else class="text-gray-400">-</span>
        </template>
      </el-table-column>
      <el-table-column label="手机号" align="center" prop="phone" width="120" />
      <el-table-column label="入住开始时间" align="center" width="130">
        <template #default="scope">
          <span v-if="scope.row.valueMap && scope.row.valueMap.livebegindate">
            {{ formatDate(scope.row.valueMap.livebegindate) }}
          </span>
          <span v-else class="text-gray-400">-</span>
        </template>
      </el-table-column>
      <el-table-column label="入住离开时间" align="center" width="130">
        <template #default="scope">
          <span v-if="scope.row.valueMap && scope.row.valueMap.ruzhuenddate">
            {{ formatDate(scope.row.valueMap.ruzhuenddate) }}
          </span>
          <span v-else class="text-gray-400">-</span>
        </template>
      </el-table-column>
      <el-table-column label="来源" align="center" prop="sourceTypeText" width="100" />
      <el-table-column label="关联活动" align="center" prop="activityName" width="150" show-overflow-tooltip>
        <template #default="scope">
          <span v-if="scope.row.activityName">{{ scope.row.activityName }}</span>
          <span v-else class="text-gray-400">-</span>
        </template>
      </el-table-column>
      <el-table-column label="提交时间" align="center" prop="submitTime" width="160">
        <template #default="scope">
          {{ formatDate(scope.row.submitTime) }}
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center" prop="status" width="90">
        <template #default="scope">
          <el-tag :type="scope.row.status === 1 ? 'success' : scope.row.status === 2 ? 'danger' : 'info'">
            {{ scope.row.statusText }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="拒绝原因" align="center" width="120" show-overflow-tooltip>
        <template #default="scope">
          <span v-if="scope.row.status === 2 && scope.row.rejectReason" class="text-danger">
            {{ scope.row.rejectReason }}
          </span>
          <span v-else class="text-gray-400">-</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="180" fixed="right">
        <template #default="scope">
          <el-button
            link
            type="primary"
            @click="handleViewDetail(scope.row)"
          >
            查看详情
          </el-button>
          <el-button
            v-if="scope.row.status !== 1"
            link
            type="success"
            @click="handleApprove(scope.row)"
          >
            通过
          </el-button>
          <el-button
            v-if="scope.row.status === 0"
            link
            type="danger"
            @click="handleReject(scope.row)"
          >
            拒绝
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <Pagination
      :total="total"
      v-model:page="queryParams.pageNo"
      v-model:limit="queryParams.pageSize"
      @pagination="getList"
    />
  </ContentWrap>

  <!-- 详情对话框 -->
  <el-dialog
    v-model="detailVisible"
    title="住宿申请详情"
    width="800px"
    :close-on-click-modal="false"
  >
    <el-descriptions :column="2" border class="mb-20px">
      <el-descriptions-item label="姓名">{{ detailData.name }}</el-descriptions-item>
      <el-descriptions-item label="手机号">{{ detailData.phone }}</el-descriptions-item>
      <el-descriptions-item label="来源">{{ detailData.sourceTypeText }}</el-descriptions-item>
      <el-descriptions-item label="关联活动">{{ detailData.activityName || '-' }}</el-descriptions-item>
      <el-descriptions-item label="提交时间">{{ formatDate(detailData.submitTime) }}</el-descriptions-item>
      <el-descriptions-item label="状态">
        <el-tag :type="detailData.status === 1 ? 'success' : detailData.status === 2 ? 'danger' : 'info'">
          {{ detailData.statusText }}
        </el-tag>
      </el-descriptions-item>
    </el-descriptions>

    <el-divider content-position="left">入住房间</el-divider>
    <el-descriptions :column="1" border>
      <el-descriptions-item label="房间路径">
        <span v-if="detailData.liveRoomDesc">
          {{ detailData.liveRoomDesc }}
        </span>
        <span v-else class="text-gray-400">暂未分配房间</span>
      </el-descriptions-item>
      <el-descriptions-item label="入住开始时间">
        <span v-if="detailData.liveBeginDate">
          {{ detailData.liveBeginDate }}
        </span>
        <span v-else class="text-gray-400">-</span>
      </el-descriptions-item>
      <el-descriptions-item label="预计离开时间">
        <span v-if="detailData.liveEndDate">
          {{ detailData.liveEndDate }}
        </span>
        <span v-else class="text-gray-400">-</span>
      </el-descriptions-item>
      <el-descriptions-item label="备注">
        <span v-if="detailData.remark">
          {{ detailData.remark }}
        </span>
        <span v-else class="text-gray-400">-</span>
      </el-descriptions-item>
    </el-descriptions>

    <el-divider v-if="detailData.status === 2" content-position="left">拒绝信息</el-divider>
    <el-alert
      v-if="detailData.status === 2 && detailData.rejectReason"
      type="error"
      :closable="false"
      show-icon
    >
      <template #default>
        拒绝原因：{{ detailData.rejectReason }}
      </template>
    </el-alert>
  </el-dialog>

  <!-- 审核对话框 -->
  <el-dialog
    v-model="auditDialogVisible"
    :title="auditType === 'approve' ? (isBatch ? '批量通过' : '通过申请') : (isBatch ? '批量拒绝' : '拒绝申请')"
    width="500px"
    :close-on-click-modal="false"
  >
    <el-alert
      v-if="isBatch && auditType === 'approve'"
      type="info"
      :closable="false"
      show-icon
      class="mb-15px"
    >
      <template #default>
        确定要通过选中的 {{ selectedIds.length }} 条住宿申请吗？
      </template>
    </el-alert>
    <el-alert
      v-if="isBatch && auditType === 'reject'"
      type="warning"
      :closable="false"
      show-icon
      class="mb-15px"
    >
      <template #default>
        确定要拒绝选中的 {{ selectedIds.length }} 条住宿申请吗？
      </template>
    </el-alert>
    <el-form label-width="100px">
      <el-form-item v-if="auditType === 'reject'" label="拒绝原因" required>
        <el-input
          v-model="auditReason"
          type="textarea"
          :rows="4"
          placeholder="请输入拒绝原因"
        />
      </el-form-item>
      <el-form-item v-if="auditType === 'reject'" label="加入黑名单">
        <el-switch
          v-model="addToBlacklist"
          active-text="是"
          inactive-text="否"
        />
      </el-form-item>
      <el-alert
        v-if="addToBlacklist"
        type="warning"
        :closable="false"
        show-icon
        class="mt-10px"
      >
        <template #default>
          加入黑名单后，该用户将无法申请住宿
        </template>
      </el-alert>
    </el-form>
    <template #footer>
      <el-button @click="auditDialogVisible = false">取消</el-button>
      <el-button
        type="primary"
        :loading="auditLoading"
        @click="doAudit"
      >
        确定
      </el-button>
    </template>
  </el-dialog>

  <!-- 床位选择对话框 -->
  <el-dialog
    v-model="roomSelectVisible"
    title="选择床位"
    width="600px"
    :close-on-click-modal="false"
    class="bed-select-dialog"
  >
    <div class="mb-15px">
      <el-alert type="info" :closable="false" show-icon>
        <template #default>
          为 <strong>{{ currentApplicant.name }}</strong> 
          选择床位（性别：<el-tag :type="currentApplicant.gender?.toUpperCase() === 'MAN' ? 'primary' : 'danger'" size="small">
            {{ currentApplicant.gender?.toUpperCase() === 'MAN' ? '男' : '女' }}
          </el-tag>）
        </template>
      </el-alert>
    </div>

    <el-form label-width="80px" class="bed-select-form">
      <el-form-item label="选择床位" required>
        <el-select
          v-model="selectedBedId"
          placeholder="请选择空闲床位"
          style="width: 100%"
          filterable
        >
          <el-option
            v-for="bed in availableBeds"
            :key="bed.id"
            :label="bed.fullPath"
            :value="bed.id"
          >
            <div class="flex items-center justify-between">
              <span class="truncate" style="max-width: 350px">{{ bed.fullPath }}</span>
              <el-tag type="success" size="small">空闲</el-tag>
            </div>
          </el-option>
        </el-select>
        <div v-if="availableBeds.length === 0" class="text-danger mt-5px">
          <Icon icon="ep:warning" class="mr-5px" />
          没有可用的空闲床位
        </div>
      </el-form-item>
      
      <el-form-item label="入住时间">
        <el-date-picker
          v-model="liveBeginDate"
          type="date"
          placeholder="选择入住开始时间"
          value-format="YYYY-MM-DD"
          style="width: 100%"
        />
      </el-form-item>
      
      <el-form-item label="离开时间">
        <el-date-picker
          v-model="liveEndDate"
          type="date"
          placeholder="选择预计离开时间"
          value-format="YYYY-MM-DD"
          style="width: 100%"
        />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="roomSelectVisible = false">取消</el-button>
      <el-button
        type="primary"
        :loading="auditLoading"
        :disabled="!selectedBedId || availableBeds.length === 0"
        @click="confirmApproveWithRoom"
      >
        确定
      </el-button>
    </template>
  </el-dialog>

  <!-- 住宿黑名单对话框 -->
  <AccommodationBlacklistDialog ref="blacklistDialogRef" />
</template>

<script lang="ts" setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { AccommodationAuditApi, AccommodationAuditVO } from '@/api/fabaosi/accommodation/audit'
import { ElMessage, ElMessageBox } from 'element-plus'
import download from '@/utils/download'
import AccommodationBlacklistDialog from './AccommodationBlacklistDialog.vue'

defineOptions({ name: 'FabaosiAccommodationAudit' })

const loading = ref(false)
const auditList = ref<AccommodationAuditVO[]>([])
const total = ref(0)
const queryFormRef = ref()

const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  name: undefined as string | undefined,
  phone: undefined as string | undefined,
  sourceType: undefined as string | undefined,
  status: undefined as number | undefined
})

const detailVisible = ref(false)
const detailData = ref<AccommodationAuditVO>({} as AccommodationAuditVO)
const formFields = ref<any[]>([])

const auditDialogVisible = ref(false)
const auditType = ref<'approve' | 'reject'>('approve')
const isBatch = ref(false) // 是否批量操作
const auditReason = ref('')
const addToBlacklist = ref(false)
const auditLoading = ref(false)
const currentAuditId = ref<number>(0)
const selectedIds = ref<number[]>([]) // 选中的ID列表

// 房间选择相关
const roomSelectVisible = ref(false)
const currentApplicant = ref<{ name: string; gender: string; id: number }>({ name: '', gender: '', id: 0 })
const selectedBedId = ref<number | undefined>(undefined)
const availableBeds = ref<any[]>([])
const liveBeginDate = ref<string | undefined>(undefined)
const liveEndDate = ref<string | undefined>(undefined)

// 黑名单对话框
const blacklistDialogRef = ref()

const handleSelectionChange = (selection: any[]) => {
  selectedIds.value = selection.map(item => item.id)
}

onMounted(() => {
  getList()
})

const getList = async () => {
  loading.value = true
  try {
    const data = await AccommodationAuditApi.getPage(queryParams)
    auditList.value = data.list
    total.value = data.total
  } catch (error) {
    console.error('获取住宿审核列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  queryParams.pageNo = 1
  getList()
}

const resetQuery = () => {
  queryFormRef.value?.resetFields()
  handleQuery()
}

/** 导出 */
const handleExport = async () => {
  try {
    await ElMessageBox.confirm('确定要导出当前搜索结果吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const data = await AccommodationAuditApi.exportExcel(queryParams)
    download.excel(data, '住宿审核列表.xls')
    ElMessage.success('导出成功')
  } catch (error) {
    if (error !== 'cancel') {
      console.error('导出失败:', error)
    }
  }
}

/** 打开黑名单对话框 */
const openBlacklistDialog = () => {
  blacklistDialogRef.value?.open()
}

const handleViewDetail = async (row: AccommodationAuditVO) => {
  try {
    const data = await AccommodationAuditApi.get(row.id)
    detailData.value = data
    
    // 加载表单定义
    if (data.formId) {
      const { FormApi } = await import('@/api/fabaosi/form')
      const formDetail = await FormApi.detail(data.formId)
      formFields.value = formDetail.fields || []
    }
    
    detailVisible.value = true
  } catch (error) {
    console.error('获取住宿申请详情失败:', error)
    ElMessage.error('获取详情失败')
  }
}

const handleApprove = async (row: AccommodationAuditVO) => {
  currentAuditId.value = row.id
  
  // 检查是否有性别信息
  if (!row.gender) {
    ElMessage.warning('该申请没有性别信息，无法分配房间')
    return
  }
  
  // 保存当前申请人信息
  currentApplicant.value = {
    id: row.id,
    name: row.name || '',
    gender: row.gender
  }
  
  // 从表单中读取入住开始时间和预计离开时间作为默认值
  // 注意：valueMap 中的日期可能是时间戳（毫秒），需要转换为 YYYY-MM-DD 格式
  const parseDate = (dateValue: any): string | undefined => {
    if (!dateValue) return undefined
    // 如果是字符串且已经是 YYYY-MM-DD 格式，直接返回
    if (typeof dateValue === 'string' && dateValue.includes('-')) return dateValue
    // 如果是时间戳（数字或数字字符串），转换为日期
    const timestamp = typeof dateValue === 'string' ? parseInt(dateValue) : dateValue
    if (!isNaN(timestamp)) {
      const date = new Date(timestamp)
      if (!isNaN(date.getTime())) {
        return date.toISOString().split('T')[0] // YYYY-MM-DD
      }
    }
    return undefined
  }
  
  liveBeginDate.value = parseDate(row.valueMap?.livebegindate || row.valueMap?.liveBeginDate)
  liveEndDate.value = parseDate(row.valueMap?.ruzhuenddate || row.valueMap?.liveEndDate)
  
  // 加载床位列表（传入性别 + 入住时间段）
  await loadAvailableBeds()
  
  // 无论是否有床位，都打开对话框
  selectedBedId.value = undefined
  roomSelectVisible.value = true
}

/** 根据当前性别和日期加载可用床位 */
const loadAvailableBeds = async () => {
  const gender = currentApplicant.value.gender
  if (!gender) return
  try {
    auditLoading.value = true
    const beds = await AccommodationAuditApi.getAvailableRooms(
      gender,
      liveBeginDate.value || undefined,
      liveEndDate.value || undefined
    )
    availableBeds.value = beds || []
  } catch (error) {
    console.error('加载床位列表失败:', error)
    ElMessage.error('加载床位列表失败')
  } finally {
    auditLoading.value = false
  }
}

// 日期变化时重新加载可用床位（仅在床位选择弹窗打开时生效）
watch([liveBeginDate, liveEndDate], () => {
  if (roomSelectVisible.value && currentApplicant.value.gender) {
    selectedBedId.value = undefined // 清空已选床位，需要重新选择
    loadAvailableBeds()
  }
})

const handleReject = (row: AccommodationAuditVO) => {
  currentAuditId.value = row.id
  auditType.value = 'reject'
  isBatch.value = false
  auditReason.value = ''
  addToBlacklist.value = false
  auditDialogVisible.value = true
}

/** 确认通过并分配床位 */
const confirmApproveWithRoom = async () => {
  if (!selectedBedId.value) {
    ElMessage.warning('请选择床位')
    return
  }
  
  try {
    auditLoading.value = true
    await AccommodationAuditApi.audit({
      id: currentApplicant.value.id,
      status: 1,
      reason: undefined,
      addToBlacklist: false,
      roomId: selectedBedId.value,
      liveBeginDate: liveBeginDate.value || undefined,
      liveEndDate: liveEndDate.value || undefined
    })
    
    ElMessage.success('审核通过并分配床位成功')
    roomSelectVisible.value = false
    await getList()
  } catch (error) {
    console.error('审核失败:', error)
    ElMessage.error('审核失败')
  } finally {
    auditLoading.value = false
  }
}

/** 批量通过 */
const handleBatchApprove = async () => {
  if (selectedIds.value.length === 0) {
    ElMessage.warning('请选择要通过的住宿申请')
    return
  }
  
  try {
    await ElMessageBox.confirm(`确定要通过选中的 ${selectedIds.value.length} 条住宿申请吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    auditLoading.value = true
    // 批量通过
    for (const id of selectedIds.value) {
      await AccommodationAuditApi.audit({
        id,
        status: 1,
        reason: undefined,
        addToBlacklist: false
      })
    }
    
    ElMessage.success('批量通过成功')
    selectedIds.value = []
    await getList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量通过失败:', error)
    }
  } finally {
    auditLoading.value = false
  }
}

/** 批量拒绝 */
const handleBatchReject = () => {
  if (selectedIds.value.length === 0) {
    ElMessage.warning('请选择要拒绝的住宿申请')
    return
  }
  
  auditType.value = 'reject'
  isBatch.value = true
  auditReason.value = ''
  addToBlacklist.value = false
  auditDialogVisible.value = true
}

const doAudit = async () => {
  if (auditType.value === 'reject' && !auditReason.value.trim()) {
    ElMessage.warning('请输入拒绝原因')
    return
  }

  try {
    auditLoading.value = true
    
    if (isBatch.value) {
      // 批量拒绝
      for (const id of selectedIds.value) {
        await AccommodationAuditApi.audit({
          id,
          status: auditType.value === 'approve' ? 1 : 2,
          reason: auditType.value === 'reject' ? auditReason.value : undefined,
          addToBlacklist: auditType.value === 'reject' ? addToBlacklist.value : false
        })
      }
      ElMessage.success(`批量${auditType.value === 'approve' ? '通过' : '拒绝'}成功`)
      selectedIds.value = []
    } else {
      // 单个审核
      await AccommodationAuditApi.audit({
        id: currentAuditId.value,
        status: auditType.value === 'approve' ? 1 : 2,
        reason: auditType.value === 'reject' ? auditReason.value : undefined,
        addToBlacklist: auditType.value === 'reject' ? addToBlacklist.value : false
      })
      ElMessage.success(auditType.value === 'approve' ? '通过成功' : '拒绝成功')
    }
    
    auditDialogVisible.value = false
    await getList()
  } catch (error) {
    console.error('审核失败:', error)
  } finally {
    auditLoading.value = false
  }
}

const formatDate = (date: any) => {
  if (!date) return '-'
  const d = new Date(date)
  return d.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const formatFieldValue = (field: any, value: any) => {
  if (!value) return '-'
  
  // 根据字段类型格式化
  if (field.widgetType === 'DATE' || field.widgetType === 'DATETIME') {
    return formatDate(value)
  }
  
  // 如果是选项类型，尝试解析选项
  if (field.widgetType === 'SELECT' || field.widgetType === 'RADIO') {
    try {
      const options = parseOptions(field)
      const option = options.find((opt: any) => opt.value === value)
      return option ? option.label : value
    } catch {
      return value
    }
  }
  
  // 多选
  if (field.widgetType === 'CHECKBOX') {
    try {
      if (Array.isArray(value)) {
        const options = parseOptions(field)
        return value.map((v: any) => {
          const option = options.find((opt: any) => opt.value === v)
          return option ? option.label : v
        }).join(', ')
      }
      return value
    } catch {
      return value
    }
  }
  
  return value
}

const parseOptions = (field: any) => {
  try {
    if (field.optionSource === 'MANUAL' && field.optionItems) {
      return JSON.parse(field.optionItems)
    } else if (field.optionSource === 'DICT' && field.optionDictType) {
      const { getStrDictOptions } = require('@/utils/dict')
      return getStrDictOptions(field.optionDictType)
    }
    return []
  } catch {
    return []
  }
}
</script>

<style scoped lang="scss">
.text-gray-400 {
  color: #9ca3af;
}

.text-danger {
  color: #ef4444;
}

// 床位选择表单样式
.bed-select-form {
  @media (max-width: 768px) {
    :deep(.el-form-item__label) {
      width: 100% !important;
      text-align: left !important;
      margin-bottom: 8px;
    }
    
    :deep(.el-form-item__content) {
      margin-left: 0 !important;
    }
  }
}
</style>

<style lang="scss">
// 床位选择对话框的移动端适配（不使用scoped，因为el-dialog的DOM不在组件内）
.bed-select-dialog {
  // 移动端适配
  @media (max-width: 768px) {
    width: 95% !important;
    margin: 0 auto;
    
    .el-dialog {
      margin: 20px auto !important;
      max-height: 90vh;
      display: flex;
      flex-direction: column;
    }
    
    .el-dialog__header {
      padding: 15px;
      flex-shrink: 0;
    }
    
    .el-dialog__body {
      padding: 15px;
      flex: 1;
      overflow-y: auto;
      -webkit-overflow-scrolling: touch;
    }
    
    .el-dialog__footer {
      padding: 15px;
      flex-shrink: 0;
      border-top: 1px solid #ebeef5;
      background: #fff;
    }
    
    // 表单标签适配 - 左对齐，与上方提示信息对齐
    .bed-select-form {
      .el-form-item {
        display: block !important;
        
        .el-form-item__label {
          width: 100% !important;
          text-align: left !important;
          padding: 0 !important;
          margin-bottom: 8px;
          font-size: 14px;
          color: #606266;
        }
        
        .el-form-item__content {
          margin-left: 0 !important;
          width: 100% !important;
        }
      }
    }
    
    // 单独适配label宽度（如果有其他表单项）
    .el-form-item__label {
      width: 70px !important;
      font-size: 14px;
    }
    
    .el-form-item__content {
      margin-left: 70px !important;
    }
    
    // 下拉框适配
    .el-select {
      width: 100% !important;
    }
    
    // 按钮适配 - 确保按钮足够大易于点击
    .el-dialog__footer {
      display: flex;
      gap: 10px;
      
      .el-button {
        flex: 1;
        min-width: 0;
        padding: 12px 20px;
        font-size: 15px;
      }
    }
  }
}
</style>
