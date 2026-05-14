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
        <el-button @click="handleQuery"><Icon class="mr-5px" icon="ep:search" /> 搜索</el-button>
        <el-button @click="resetQuery"><Icon class="mr-5px" icon="ep:refresh" /> 重置</el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <ContentWrap>
    <el-table v-loading="loading" :data="list" :stripe="true" :show-overflow-tooltip="true">
      <el-table-column label="编号" align="center" prop="id" width="80" />
      <el-table-column label="床位" align="center" prop="bedDesc" min-width="150" />
      <el-table-column label="人员" align="center" prop="residentName" min-width="120" />
      <el-table-column label="入住时间" align="center" prop="checkInTime" width="180" />
      <el-table-column label="退房时间" align="center" prop="checkOutTime" width="180" />
      <el-table-column label="状态" align="center" prop="status" width="100">
        <template #default="scope">
          <el-tag :type="scope.row.status === OCCUPANCY_STATUS.ACTIVE ? 'success' : 'info'">
            {{ scope.row.status === OCCUPANCY_STATUS.ACTIVE ? '在住' : '已退' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="备注" align="center" prop="remark" min-width="200" />
    </el-table>
    <Pagination v-model:limit="queryParams.pageSize" v-model:page="queryParams.pageNo" :total="total" @pagination="getList" />
  </ContentWrap>
</template>

<script lang="ts" setup>
import { BedOccupancyApi, BedOccupancyVO } from '@/api/fabaosi/accommodation/occupancy'

defineOptions({ name: 'FabaosiOccupancyHistory' })

// 入住记录状态枚举
const OCCUPANCY_STATUS = {
  ACTIVE: 0,        // 在住
  CHECKED_OUT: 1    // 已退
} as const

const loading = ref(true)
const list = ref<BedOccupancyVO[]>([])
const total = ref(0)
const queryFormRef = ref()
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

onMounted(() => {
  getList()
})
</script>
