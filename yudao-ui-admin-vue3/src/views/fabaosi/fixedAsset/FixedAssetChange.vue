<template>
  <Dialog title="固定资产变更" v-model="dialogVisible" width="1200px">
    <el-form
      ref="formRef"
      :model="formData"
      :rules="formRules"
      label-width="120px"
      v-loading="formLoading"
    >
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="资产名称">
            <span>{{ assetInfo.assetName }}</span>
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
          <el-form-item label="资产分类" prop="categoryId">
            <el-tree-select
              v-model="formData.categoryId"
              :data="categoryTree"
              :props="{ children: 'children', label: 'name', value: 'id' }"
              placeholder="请选择资产分类"
              check-strictly
              filterable
              clearable
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="变更前库存">
            <span>{{ assetInfo.quantity }}</span>
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="资产编号" prop="assetCode">
            <el-input v-model="formData.assetCode" placeholder="请输入资产编号" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="使用/保管地点" prop="locationId">
            <div class="location-row">
              <el-tree-select
                v-model="formData.locationId"
                :data="locationTree"
                :props="{ children: 'children', label: 'name', value: 'id' }"
                placeholder="请选择使用/保管地点"
                check-strictly
                filterable
                clearable
                style="flex: 1"
                @change="handleLocationChange"
              />
              <el-button link type="primary" @click="openLocationForm('create', 0, assetInfo.deptId)">
                <Icon icon="ep:edit" />
              </el-button>
            </div>
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="使用人/保管人" prop="userName">
            <el-input v-model="formData.userName" placeholder="请输入使用人/保管人" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="监管人" prop="supervisor">
            <el-input v-model="formData.supervisor" placeholder="请输入监管人" />
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="变更类型" prop="changeType">
            <el-radio-group v-model="formData.changeType">
              <el-radio label="INBOUND">入库</el-radio>
              <el-radio label="OUTBOUND">出库</el-radio>
              <el-radio label="CHECK">盘点</el-radio>
              <el-radio label="CORRECT">更正</el-radio>
              <el-radio label="OTHER">其他</el-radio>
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
  <!-- 地点编辑弹窗 -->
  <FixedAssetLocationForm ref="locationFormRef" @success="reloadLocationTree" />
</template>

<script setup lang="ts" name="FixedAssetChange">
import { changeFixedAsset, FixedAssetVO } from '@/api/fabaosi/fixedAsset'
import { getFixedAssetLocationTree, FixedAssetLocationVO } from '@/api/fabaosi/fixedAssetLocation'
import { FixedAssetCategoryApi, FixedAssetCategoryVO } from '@/api/fabaosi/fixedAssetCategory'
import FixedAssetLocationForm from './FixedAssetLocationForm.vue'

const message = useMessage()
const dialogVisible = ref(false)
const formLoading = ref(false)
const formRef = ref()
const assetInfo = ref<FixedAssetVO>({} as FixedAssetVO)

// ========== 地点树 ==========
const locationTree = ref<FixedAssetLocationVO[]>([])
const locationFormRef = ref()

// ========== 分类树 ==========
const categoryTree = ref<FixedAssetCategoryVO[]>([])

const loadCategoryTree = async () => {
  categoryTree.value = await FixedAssetCategoryApi.getFixedAssetCategoryTree()
}

const loadLocationTree = async (deptId?: number) => {
  const data = await getFixedAssetLocationTree(deptId)
  locationTree.value = data
}

const reloadLocationTree = async () => {
  await loadLocationTree(assetInfo.value.deptId)
}

const findLocationName = (nodes: FixedAssetLocationVO[], id: number): string => {
  for (const node of nodes) {
    if (node.id === id) return node.name
    if (node.children) {
      const found = findLocationName(node.children, id)
      if (found) return found
    }
  }
  return ''
}

const handleLocationChange = (id: number) => {
  formData.value.location = id ? findLocationName(locationTree.value, id) : ''
}

const openLocationForm = (type: string, id?: number, parentId?: number) => {
  locationFormRef.value?.open(type, id, parentId, assetInfo.value.deptId)
}

const formData = ref({
  id: undefined as number | undefined,
  changeType: undefined as string | undefined,
  assetCode: undefined as string | undefined,
  location: undefined as string | undefined,
  locationId: undefined as number | undefined,
  categoryId: undefined as number | undefined,
  userName: undefined as string | undefined,
  supervisor: undefined as string | undefined,
  quantity: undefined as number | undefined,
  changeQuantity: undefined as number | undefined,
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

const open = async (row: FixedAssetVO) => {
  dialogVisible.value = true
  assetInfo.value = row
  // 加载分类树和当前部门的地点树
  await Promise.all([loadCategoryTree(), loadLocationTree(row.deptId)])
  formData.value = {
    id: row.id,
    changeType: 'OTHER',
    assetCode: row.assetCode,
    location: row.location,
    locationId: row.locationId,
    categoryId: row.categoryId,
    userName: row.userName,
    supervisor: row.supervisor,
    quantity: row.quantity,
    changeQuantity: row.quantity,
    remark: undefined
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
    await changeFixedAsset(submitData as any)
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

.location-row {
  display: flex;
  align-items: center;
  gap: 8px;
  width: 100%;
}
</style>
