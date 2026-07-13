<template>
  <Dialog title="物资库存清单" v-model="dialogVisible" width="900px">
    <el-table
      v-loading="listLoading"
      :data="materialStockList"
      :stripe="true"
      :border="true"
      :show-overflow-tooltip="true"
    >
      <el-table-column label="物资名称" align="center" prop="materialName" min-width="120" />
      <el-table-column label="规格型号" align="center" prop="specification" width="100" />
      <el-table-column label="单位" align="center" prop="unit" width="70" />
      <el-table-column label="总库存" align="center" prop="totalStock" width="80">
        <template #default="scope">
          <span :style="{ color: scope.row.totalStock <= 0 ? '#f56c6c' : '', fontWeight: 'bold' }">
            {{ scope.row.totalStock }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="存放库房" align="center" prop="warehouseDetail" min-width="200">
        <template #default="scope">
          <span v-if="scope.row.warehouses && scope.row.warehouses.length > 0">
            {{ scope.row.warehouses.map((w: any) => `${w.storageRoom}（${w.stockQuantity}）`).join('、') }}
          </span>
          <span v-else style="color: #999">-</span>
        </template>
      </el-table-column>
      <el-table-column label="分类" align="center" prop="categoryName" width="100" />
    </el-table>
  </Dialog>
</template>

<script setup lang="ts">
import { MaterialInboundApi } from '@/api/fabaosi/materialInbound'

/** 物资库存清单弹窗（按物资维度汇总） */
defineOptions({ name: 'MaterialStockList' })

const dialogVisible = ref(false)
const listLoading = ref(false)
const materialStockList = ref<any[]>([])

/** 加载库存数据并按物资维度汇总 */
const loadStockList = async () => {
  listLoading.value = true
  try {
    // 获取所有入库记录（库存>0），分页限制最大200
    const data = await MaterialInboundApi.getMaterialInboundPage({ pageNo: 1, pageSize: 200 })
    const records = (data.list || []).filter((item: any) => item.stockQuantity > 0)

    // 按物资名称分组汇总
    const groupMap: Record<string, any> = {}
    for (const record of records) {
      const key = record.materialName
      if (!groupMap[key]) {
        groupMap[key] = {
          materialName: record.materialName,
          specification: record.specification,
          unit: record.unit,
          categoryName: record.categoryName,
          totalStock: 0,
          warehouses: []
        }
      }
      groupMap[key].totalStock += record.stockQuantity || 0
      groupMap[key].warehouses.push({
        storageRoom: record.storageRoom,
        stockQuantity: record.stockQuantity
      })
    }

    // 按物资名称排序
    materialStockList.value = Object.values(groupMap).sort((a, b) =>
      a.materialName.localeCompare(b.materialName, 'zh-CN')
    )
  } catch (error) {
    console.error('加载库存清单失败:', error)
  } finally {
    listLoading.value = false
  }
}

/** 打开弹窗 */
const open = () => {
  dialogVisible.value = true
  loadStockList()
}

defineExpose({ open })
</script>
