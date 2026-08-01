<template>
  <Dialog title="变更历史" v-model="dialogVisible" width="1200px">
    <el-table :data="changeList" v-loading="loading" :stripe="true" :show-overflow-tooltip="true">
      <el-table-column label="修改人" align="center" prop="modifierName" width="100" />
      <el-table-column label="修改时间" align="center" prop="modifyTime" :formatter="dateFormatter" width="170" />
      <el-table-column label="变更类型" align="center" width="100">
        <template #default="scope">
          <span>{{ getChangeTypeName(scope.row.changeType) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="变更前" align="center" min-width="220">
        <template #default="scope">
          <span>{{ formatJson(scope.row.beforeData) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="变更后" align="center" min-width="220">
        <template #default="scope">
          <span>{{ formatJson(scope.row.afterData) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="变更原因" align="center" prop="remark" min-width="180" />
    </el-table>
  </Dialog>
</template>

<script setup lang="ts" name="WarehouseAssetChangeHistory">
import { dateFormatter } from '@/utils/formatTime'
import { WarehouseAssetApi, getChangeTypeName } from '@/api/fabaosi/warehouseAsset'

const dialogVisible = ref(false)
const loading = ref(false)
const changeList = ref<any[]>([])

const fieldMap: Record<string, string> = {
  categoryId: '资产类别ID',
  categoryName: '资产类别',
  materialCode: '资产编号',
  materialName: '资产名称',
  specification: '规格/型号',
  unitPrice: '单价',
  quantity: '数量',
  purchaseDate: '购入日期',
  userName: '使用人',
  location: '使用/保管地点',
  handoverDate: '交接日期',
  supervisor: '监管人'
}

const formatJson = (data: string) => {
  if (!data) return ''
  try {
    const obj = JSON.parse(data)
    return Object.entries(obj).map(([k, v]) => `${fieldMap[k] || k}: ${v ?? '-'}`).join('; ')
  } catch {
    return data
  }
}

const open = async (row: any) => {
  dialogVisible.value = true
  loading.value = true
  try {
    changeList.value = await WarehouseAssetApi.getChangeHistory(row.id)
  } finally {
    loading.value = false
  }
}

defineExpose({ open })
</script>
