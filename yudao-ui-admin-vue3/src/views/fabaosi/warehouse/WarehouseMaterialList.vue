<template>
  <Dialog title="库存清单" v-model="dialogVisible" width="900px">
    <div class="mb-10px">
      <span class="text-gray-500">库房名称：</span>
      <span class="font-bold">{{ warehouseName }}</span>
      <span class="text-gray-400 ml-10px">共 {{ materialList.length }} 种物资</span>
    </div>
    <el-table :data="materialList" v-loading="listLoading" border style="width: 100%">
      <el-table-column label="物资名称" align="center" prop="materialName" min-width="120" />
      <el-table-column label="规格型号" align="center" prop="specification" width="100" />
      <el-table-column label="单位" align="center" prop="unit" width="80" />
      <el-table-column label="库存数量" align="center" prop="stockQuantity" width="100" />
      <el-table-column label="警戒库存" align="center" prop="warningStock" width="100" />
      <el-table-column label="所属分类" align="center" prop="categoryName" width="120" />
      <el-table-column label="采购单价" align="center" prop="purchasePrice" width="100">
        <template #default="scope">
          <span v-if="scope.row.purchasePrice">¥{{ scope.row.purchasePrice }}</span>
        </template>
      </el-table-column>
    </el-table>
    <template #footer>
      <el-button @click="dialogVisible = false">关 闭</el-button>
    </template>
  </Dialog>
</template>

<script setup lang="ts">
import { MaterialInboundApi } from '@/api/fabaosi/materialInbound'
import type { MaterialInboundVO } from '@/api/fabaosi/materialInbound'

/** 库房库存清单弹窗 */
defineOptions({ name: 'WarehouseMaterialList' })

const dialogVisible = ref(false)
const warehouseName = ref('')
const materialList = ref<MaterialInboundVO[]>([])
const listLoading = ref(false)

/** 打开弹窗 */
const open = async (row: { warehouseName: string }) => {
  dialogVisible.value = true
  warehouseName.value = row.warehouseName
  await loadMaterialList(row.warehouseName)
}

/** 加载库存清单 */
const loadMaterialList = async (name: string) => {
  listLoading.value = true
  try {
    const data = await MaterialInboundApi.getMaterialListByWarehouse(name)
    materialList.value = data
  } catch (error) {
    console.error('加载库存清单失败:', error)
  } finally {
    listLoading.value = false
  }
}

defineExpose({ open })
</script>
