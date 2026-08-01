<template>
  <Dialog title="资产变更" v-model="dialogVisible" width="1200px">
    <el-form
      ref="formRef"
      :model="formData"
      :rules="formRules"
      label-width="100px"
      v-loading="formLoading"
    >
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="资产名称">
            <span>{{ assetInfo.materialName }}</span>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="资产编号" prop="materialCode">
            <el-input v-model="formData.materialCode" placeholder="请输入资产编号" />
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="资产类别" prop="categoryId">
            <el-select v-model="formData.categoryId" placeholder="请选择资产类别" clearable filterable class="!w-100%"
              @change="handleCategoryChange">
              <el-option v-for="item in categoryList" :key="item.id" :label="item.name" :value="item.id" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="规格/型号">
            <span>{{ assetInfo.specification || '-' }}</span>
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="变更前库存">
            <span>{{ assetInfo.quantity }}</span>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="使用人" prop="userName">
            <el-input v-model="formData.userName" placeholder="请输入使用人" />
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="变更类型" prop="changeType">
            <el-radio-group v-model="formData.changeType">
              <el-radio
                v-for="item in changeTypeOptions"
                :key="item.value"
                :value="item.value"
              >{{ item.label }}</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <!-- 入库 -->
          <el-form-item v-if="formData.changeType === 'INBOUND'" label="入库数量" prop="changeQuantity">
            <div class="quantity-row">
              <el-input-number v-model="formData.changeQuantity" :min="1" :controls="false" style="width: 150px" placeholder="请输入入库数量" />
              <span class="quantity-hint">变更后库存: <b>{{ calculatedQuantity }}</b></span>
            </div>
          </el-form-item>
          <!-- 出库 -->
          <el-form-item v-if="formData.changeType === 'OUTBOUND'" label="出库数量" prop="changeQuantity">
            <div class="quantity-row">
              <el-input-number v-model="formData.changeQuantity" :min="1" :max="assetInfo.quantity || 0" :controls="false" style="width: 150px" placeholder="请输入出库数量" />
              <span class="quantity-hint">变更后库存: <b :class="{ 'text-danger': isOutboundExceed }">{{ calculatedQuantity }}</b></span>
            </div>
            <div v-if="isOutboundExceed" class="text-danger" style="font-size: 12px; margin-top: 4px;">出库数量不能大于库存数量</div>
          </el-form-item>
          <!-- 盘点 -->
          <el-form-item v-if="formData.changeType === 'CHECK'" label="盘点后数量" prop="changeQuantity">
            <div class="quantity-row">
              <el-input-number v-model="formData.changeQuantity" :min="0" :controls="false" style="width: 150px" placeholder="请输入盘点后数量" />
              <span class="quantity-hint">变更后库存: <b>{{ calculatedQuantity }}</b></span>
            </div>
          </el-form-item>
          <!-- 更正 -->
          <el-form-item v-if="formData.changeType === 'CORRECT'" label="变更后数量" prop="changeQuantity">
            <div class="quantity-row">
              <el-input-number v-model="formData.changeQuantity" :min="0" :controls="false" style="width: 150px" placeholder="请输入变更后数量" />
              <span class="quantity-hint">变更后库存: <b>{{ calculatedQuantity }}</b></span>
            </div>
          </el-form-item>
          <!-- 其他 -->
          <el-form-item v-if="formData.changeType === 'OTHER'" label="变更后数量" prop="changeQuantity">
            <div class="quantity-row">
              <el-input-number v-model="formData.changeQuantity" :min="0" :controls="false" style="width: 150px" placeholder="请输入变更后数量" />
              <span class="quantity-hint">变更后库存: <b>{{ calculatedQuantity }}</b></span>
            </div>
          </el-form-item>
        </el-col>
      </el-row>

      <el-form-item label="变更原因" prop="remark">
        <el-input v-model="formData.remark" type="textarea" :rows="3" placeholder="请输入变更原因" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialogVisible = false">取 消</el-button>
      <el-button type="primary" @click="submitForm" :loading="formLoading">确 定</el-button>
    </template>
  </Dialog>
</template>

<script setup lang="ts" name="WarehouseAssetChange">
import { WarehouseAssetApi, WarehouseAssetVO, AssetChangeTypeDict } from '@/api/fabaosi/warehouseAsset'
import { MaterialCategoryApi, MaterialCategoryVO } from '@/api/fabaosi/materialCategory'

const message = useMessage()
const dialogVisible = ref(false)
const formLoading = ref(false)
const formRef = ref()
const assetInfo = ref<WarehouseAssetVO>({} as WarehouseAssetVO)
const changeTypeOptions = ref(AssetChangeTypeDict)
const categoryList = ref<MaterialCategoryVO[]>([])

const formData = ref({
  id: undefined as number | undefined,
  changeType: undefined as string | undefined,
  categoryId: undefined as number | undefined,
  categoryName: undefined as string | undefined,
  materialCode: undefined as string | undefined,
  quantity: undefined as number | undefined,
  changeQuantity: undefined as number | undefined,
  userName: undefined as string | undefined,
  remark: undefined as string | undefined
})

// 计算变更后库存
const calculatedQuantity = computed(() => {
  const currentQty = assetInfo.value.quantity || 0
  const changeQty = formData.value.changeQuantity
  if (changeQty === undefined || changeQty === null) return currentQty

  switch (formData.value.changeType) {
    case 'INBOUND':
      return currentQty + changeQty
    case 'OUTBOUND':
      return currentQty - changeQty
    case 'CHECK':
    case 'CORRECT':
    case 'OTHER':
      return changeQty
    default:
      return currentQty
  }
})

// 出库数量是否超过库存
const isOutboundExceed = computed(() => {
  if (formData.value.changeType !== 'OUTBOUND') return false
  const changeQty = formData.value.changeQuantity
  if (changeQty === undefined || changeQty === null) return false
  return changeQty > (assetInfo.value.quantity || 0)
})

const formRules = {
  changeType: [{ required: true, message: '请选择变更类型', trigger: 'change' }]
}

const flattenTree = (nodes: MaterialCategoryVO[]): MaterialCategoryVO[] => {
  const result: MaterialCategoryVO[] = []
  const traverse = (list: MaterialCategoryVO[]) => {
    for (const node of list) {
      result.push(node)
      if (node.children && node.children.length > 0) {
        traverse(node.children)
      }
    }
  }
  traverse(nodes)
  return result
}

const loadCategoryList = async (warehouseId: number) => {
  const data = await MaterialCategoryApi.getWarehouseCategoryTree(warehouseId)
  categoryList.value = flattenTree(data)
}

const handleCategoryChange = (val: number) => {
  const cat = categoryList.value.find(c => c.id === val)
  formData.value.categoryName = cat ? cat.name : undefined
}

const open = async (row: WarehouseAssetVO) => {
  dialogVisible.value = true
  assetInfo.value = row
  formData.value = {
    id: row.id,
    changeType: undefined,
    categoryId: row.categoryId,
    categoryName: row.categoryName,
    materialCode: row.materialCode,
    quantity: row.quantity,
    changeQuantity: undefined,
    userName: row.userName,
    remark: undefined
  }
  // 加载当前库房的分类列表
  if (row.warehouseId) {
    await loadCategoryList(row.warehouseId)
  }
}

const submitForm = async () => {
  // 出库时校验不能超过库存
  if (isOutboundExceed.value) {
    message.warning('出库数量不能大于库存数量')
    return
  }
  await formRef.value?.validate()
  formLoading.value = true
  try {
    // 将计算后的变更后库存赋值给 quantity
    const submitData = {
      ...formData.value,
      quantity: calculatedQuantity.value
    }
    await WarehouseAssetApi.changeWarehouseAsset(submitData as any)
    message.success('变更成功')
    dialogVisible.value = false
    emit('success')
  } finally {
    formLoading.value = false
  }
}

const emit = defineEmits(['success'])
defineExpose({ open })
</script>

<style scoped lang="scss">
.quantity-row {
  display: flex;
  align-items: center;
  gap: 12px;
}

.quantity-hint {
  color: var(--el-text-color-secondary);
  font-size: 13px;
  white-space: nowrap;

  b {
    color: var(--el-color-primary);
  }
}

.text-danger {
  color: var(--el-color-danger) !important;
}
</style>
