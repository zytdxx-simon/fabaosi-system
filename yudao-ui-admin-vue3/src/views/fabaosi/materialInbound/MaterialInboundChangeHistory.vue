<template>
  <Dialog title="变更记录" v-model="dialogVisible" width="850px">
    <div class="mb-10px">
      <span class="text-gray-500">物资名称：</span>
      <span class="font-bold">{{ materialInfo.materialName }}</span>
      <span class="text-gray-500 ml-20px">规格型号：</span>
      <span class="font-bold">{{ materialInfo.specification || '-' }}</span>
    </div>
    <el-table :data="changeHistory" v-loading="historyLoading" border style="width: 100%">
      <el-table-column label="修改人" align="center" prop="modifierName" width="100" />
      <el-table-column label="修改时间" align="center" prop="modifyTime" :formatter="dateFormatter" width="160" />
      <el-table-column label="修改前库存" align="center" prop="beforeStock" width="100" />
      <el-table-column label="修改后库存" align="center" prop="afterStock" width="100" />
      <el-table-column label="变更原因" align="center" prop="remark" min-width="200" show-overflow-tooltip />
    </el-table>
    <template #footer>
      <el-button @click="dialogVisible = false">关 闭</el-button>
    </template>
  </Dialog>
</template>

<script setup lang="ts">
import { dateFormatter } from '@/utils/formatTime'
import { MaterialInboundApi, MaterialInboundVO } from '@/api/fabaosi/materialInbound'

/** 物资入库变更记录 */
defineOptions({ name: 'FabaosiMaterialInboundChangeHistory' })

const dialogVisible = ref(false)
const materialInfo = ref<any>({})
const changeHistory = ref<any[]>([])
const historyLoading = ref(false)

/** 打开弹窗 */
const open = async (row: MaterialInboundVO) => {
  dialogVisible.value = true
  materialInfo.value = {
    materialName: row.materialName,
    specification: row.specification
  }
  await loadChangeHistory(row.id!)
}

/** 加载变更记录历史 */
const loadChangeHistory = async (id: number) => {
  historyLoading.value = true
  try {
    const data = await MaterialInboundApi.getChangeHistory(id)
    changeHistory.value = data
  } catch (error) {
    console.error('加载变更记录失败:', error)
  } finally {
    historyLoading.value = false
  }
}

defineExpose({ open })
</script>
