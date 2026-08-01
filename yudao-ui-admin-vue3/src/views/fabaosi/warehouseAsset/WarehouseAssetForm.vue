<template>
  <Dialog :title="dialogTitle" v-model="dialogVisible" width="1200px">
    <el-form
      ref="formRef"
      :model="formData"
      :rules="formRules"
      label-width="100px"
      v-loading="formLoading"
    >
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="资产类别" prop="categoryId">
            <el-select v-model="formData.categoryId" placeholder="请选择类别" clearable filterable class="!w-100%"
              @change="handleCategoryChange">
              <el-option v-for="item in categoryList" :key="item.id" :label="item.name" :value="item.id" />
            </el-select>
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
          <el-form-item label="资产名称" prop="materialName">
            <el-input v-model="formData.materialName" placeholder="请输入资产名称" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="规格/型号" prop="specification">
            <el-input v-model="formData.specification" placeholder="请输入规格/型号" />
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="单价（元）" prop="unitPrice">
            <el-input-number v-model="formData.unitPrice" :min="0" :precision="2" :controls="false" class="!w-100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="数量" prop="quantity">
            <el-input-number v-model="formData.quantity" :min="1" :controls="false" class="!w-100%" />
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="购入日期" prop="purchaseDate">
            <el-date-picker
              v-model="formData.purchaseDate"
              type="date"
              value-format="YYYY-MM-DD"
              placeholder="请选择购入日期"
              class="!w-100%"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="使用人" prop="userName">
            <el-input v-model="formData.userName" placeholder="请输入使用人" />
          </el-form-item>
        </el-col>
      </el-row>

      <el-form-item label="备注" prop="remark">
        <el-input v-model="formData.remark" type="textarea" :rows="3" placeholder="请输入备注" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialogVisible = false">取 消</el-button>
      <el-button type="primary" @click="submitForm" :loading="formLoading">确 定</el-button>
    </template>
  </Dialog>
</template>

<script setup lang="ts" name="WarehouseAssetForm">
import { WarehouseAssetApi, WarehouseAssetVO } from '@/api/fabaosi/warehouseAsset'
import { MaterialCategoryApi, MaterialCategoryVO } from '@/api/fabaosi/materialCategory'

const { t } = useI18n()
const message = useMessage()

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formLoading = ref(false)
const formType = ref('create')
const formRef = ref()
const categoryList = ref<MaterialCategoryVO[]>([])

const formData = ref({
  id: undefined as number | undefined,
  warehouseId: undefined as number | undefined,
  categoryId: undefined as number | undefined,
  categoryName: undefined as string | undefined,
  materialCode: undefined,
  materialName: undefined,
  specification: undefined,
  unitPrice: undefined as number | undefined,
  quantity: 1,
  purchaseDate: undefined,
  userName: undefined,
  remark: undefined
})

const formRules = {
  materialName: [{ required: true, message: '资产名称不能为空', trigger: 'blur' }]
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

const open = async (type: string, id?: number, warehouseId?: number) => {
  dialogVisible.value = true
  dialogTitle.value = type === 'create' ? '新增资产' : '编辑资产'
  formType.value = type
  resetForm()

  if (warehouseId) {
    formData.value.warehouseId = warehouseId
    await loadCategoryList(warehouseId)
  }

  if (id) {
    const data = await WarehouseAssetApi.getWarehouseAsset(id)
    formData.value = { ...data }
    if (data.warehouseId) {
      await loadCategoryList(data.warehouseId)
    }
  }
}

const resetForm = () => {
  formData.value = {
    id: undefined,
    warehouseId: undefined,
    categoryId: undefined,
    categoryName: undefined,
    materialCode: undefined,
    materialName: undefined,
    specification: undefined,
    unitPrice: undefined,
    quantity: 1,
    purchaseDate: undefined,
    userName: undefined,
    remark: undefined
  }
  formRef.value?.resetFields()
}

const submitForm = async () => {
  await formRef.value?.validate()
  formLoading.value = true
  try {
    if (formType.value === 'create') {
      await WarehouseAssetApi.createWarehouseAsset(formData.value as any)
      message.success(t('common.createSuccess'))
    } else {
      await WarehouseAssetApi.updateWarehouseAsset(formData.value as any)
      message.success(t('common.updateSuccess'))
    }
    dialogVisible.value = false
    emit('success')
  } finally {
    formLoading.value = false
  }
}

const emit = defineEmits(['success'])

defineExpose({ open })
</script>
