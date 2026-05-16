<template>
  <ContentWrap>
    <el-form ref="queryFormRef" :inline="true" :model="queryParams" class="-mb-15px" label-width="80px">
      <el-form-item label="床位编号" prop="bedId">
        <el-input v-model="queryParams.bedId" class="!w-240px" clearable placeholder="请输入床位编号" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="人员姓名" prop="residentId">
        <el-input v-model="queryParams.residentId" class="!w-240px" clearable placeholder="请输入人员姓名" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" class="!w-240px" clearable placeholder="请选择状态">
          <el-option label="在住" :value="OCCUPANCY_STATUS.ACTIVE" />
          <el-option label="已退" :value="OCCUPANCY_STATUS.CHECKED_OUT" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleQuery"><Icon class="mr-5px" icon="ep:search" /> 搜索</el-button>
        <el-button @click="resetQuery"><Icon class="mr-5px" icon="ep:refresh" /> 重置</el-button>
        <el-button type="success" @click="handleExport" :loading="exportLoading"><Icon class="mr-5px" icon="ep:download" /> 导出</el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <ContentWrap>
    <el-table v-loading="loading" :data="list" :stripe="true" :show-overflow-tooltip="true" border ref="tableRef">
      <el-table-column label="编号" align="center" prop="id" width="80" />
      <el-table-column label="床位" align="center" prop="bedDesc" width="250" resizable />
      <el-table-column label="人员" align="center" prop="residentName" width="120" resizable />
      <el-table-column label="入住时间" align="center" width="180" resizable>
        <template #default="{ row }">
          {{ formatDateTime(row.checkInTime) }}
        </template>
      </el-table-column>
      <el-table-column label="退房时间" align="center" width="180" resizable>
        <template #default="{ row }">
          {{ row.checkOutTime ? formatDateTime(row.checkOutTime) : '-' }}
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center" prop="status" width="100" resizable>
        <template #default="scope">
          <el-tag :type="scope.row.status === OCCUPANCY_STATUS.ACTIVE ? 'success' : 'info'">
            {{ scope.row.status === OCCUPANCY_STATUS.ACTIVE ? '在住' : '已退' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="备注" align="center" prop="remark" width="200" resizable />
    </el-table>
    <Pagination v-model:limit="queryParams.pageSize" v-model:page="queryParams.pageNo" :total="total" @pagination="getList" />
  </ContentWrap>
</template>

<script lang="ts" setup>
import { BedOccupancyApi, BedOccupancyVO } from '@/api/fabaosi/accommodation/occupancy'
import download from '@/utils/download'

defineOptions({ name: 'FabaosiOccupancyHistory' })

// 入住记录状态枚举
const OCCUPANCY_STATUS = {
  ACTIVE: 0,        // 在住
  CHECKED_OUT: 1    // 已退
} as const

const loading = ref(true)
const exportLoading = ref(false)
const list = ref<BedOccupancyVO[]>([])
const total = ref(0)
const queryFormRef = ref()
const tableRef = ref()
const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  bedId: undefined as number | undefined,
  residentId: undefined as number | undefined,
  status: undefined as number | undefined
})

const getList = async () => {
  loading.value = true
  try {
    const data = await BedOccupancyApi.getPage(queryParams)
    list.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  queryParams.pageNo = 1
  getList()
}

const resetQuery = () => {
  queryFormRef.value.resetFields()
  handleQuery()
}

// 格式化日期时间
const formatDateTime = (dateTime: any) => {
  if (!dateTime) return '-'
  // 如果是时间戳（数字），转换为日期字符串
  if (typeof dateTime === 'number') {
    const date = new Date(dateTime)
    const year = date.getFullYear()
    const month = String(date.getMonth() + 1).padStart(2, '0')
    const day = String(date.getDate()).padStart(2, '0')
    const hours = String(date.getHours()).padStart(2, '0')
    const minutes = String(date.getMinutes()).padStart(2, '0')
    const seconds = String(date.getSeconds()).padStart(2, '0')
    return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
  }
  // 如果是字符串格式的时间（如 2024-01-15T10:30:00 或 2024-01-15 10:30:00）
  if (typeof dateTime === 'string') {
    // 如果已经是格式化好的时间字符串，直接返回
    if (dateTime.match(/^\d{4}-\d{2}-\d{2} \d{2}:\d{2}:\d{2}$/)) {
      return dateTime
    }
    // 如果是 ISO 格式（包含 T），转换为本地时间格式
    if (dateTime.includes('T')) {
      const date = new Date(dateTime)
      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      const hours = String(date.getHours()).padStart(2, '0')
      const minutes = String(date.getMinutes()).padStart(2, '0')
      const seconds = String(date.getSeconds()).padStart(2, '0')
      return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
    }
    // 其他字符串格式直接返回
    return dateTime
  }
  // 如果是 Date 对象
  if (dateTime instanceof Date) {
    const year = dateTime.getFullYear()
    const month = String(dateTime.getMonth() + 1).padStart(2, '0')
    const day = String(dateTime.getDate()).padStart(2, '0')
    const hours = String(dateTime.getHours()).padStart(2, '0')
    const minutes = String(dateTime.getMinutes()).padStart(2, '0')
    const seconds = String(dateTime.getSeconds()).padStart(2, '0')
    return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
  }
  return String(dateTime)
}

// 导出Excel
const handleExport = async () => {
  exportLoading.value = true
  try {
    const data = await BedOccupancyApi.export(queryParams)
    download.excel(data, '入住历史.xlsx')
  } catch (error) {
    console.error('导出失败:', error)
  } finally {
    exportLoading.value = false
  }
}

onMounted(() => {
  getList()
})
</script>
