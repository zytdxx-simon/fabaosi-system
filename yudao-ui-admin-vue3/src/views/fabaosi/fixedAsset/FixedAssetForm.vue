<template>
  <el-dialog v-model="dialogVisible" :title="dialogTitle" width="1200px" :close-on-click-modal="false">
    <el-form ref="formRef" :model="formData" :rules="formRules" label-width="120px">
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="所属部门" prop="deptId">
            <el-tree-select
              v-model="formData.deptId"
              :data="deptTree"
              :props="{ children: 'children', label: 'name', value: 'id' }"
              placeholder="请选择所属部门"
              check-strictly
              filterable
              clearable
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="资产编号" prop="assetCode">
            <el-input v-model="formData.assetCode" placeholder="请输入资产编号" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="资产名称" prop="assetName">
            <el-input v-model="formData.assetName" placeholder="请输入资产名称" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="规格/型号" prop="specification">
            <el-input v-model="formData.specification" placeholder="请输入规格/型号" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="单价（元）" prop="unitPrice">
            <el-input-number v-model="formData.unitPrice" :min="0" :precision="2" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="数量" prop="quantity">
            <el-input-number v-model="formData.quantity" :min="1" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="购入日期" prop="purchaseDate">
            <el-date-picker v-model="formData.purchaseDate" type="date" value-format="YYYY-MM-DD"
              placeholder="请选择购入日期" style="width: 100%" />
          </el-form-item>
        </el-col>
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
          <el-form-item label="使用/保管地点" prop="locationId">
            <el-tree-select
              v-model="formData.locationId"
              :data="locationTree"
              :props="{ children: 'children', label: 'name', value: 'id' }"
              placeholder="请选择使用/保管地点"
              check-strictly
              filterable
              clearable
              style="width: 100%"
              @change="handleLocationChange"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="使用人/保管人" prop="userName">
            <el-input v-model="formData.userName" placeholder="请输入使用人/保管人" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="交接日期" prop="handoverDate">
            <el-date-picker v-model="formData.handoverDate" type="date" value-format="YYYY-MM-DD"
              placeholder="请选择交接日期" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="监管人" prop="supervisor">
            <el-input v-model="formData.supervisor" placeholder="请输入监管人" />
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="备注" prop="remark">
            <el-input v-model="formData.remark" type="textarea" :rows="2" placeholder="请输入备注" />
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>
    <template #footer>
      <el-button @click="dialogVisible = false">取 消</el-button>
      <el-button type="primary" @click="submitForm" :loading="submitLoading">确 定</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { createFixedAsset, updateFixedAsset, getFixedAsset } from '@/api/fabaosi/fixedAsset'
import { getFixedAssetDeptTree, FixedAssetDeptVO } from '@/api/fabaosi/fixedAssetDept'
import { getFixedAssetLocationTree, FixedAssetLocationVO } from '@/api/fabaosi/fixedAssetLocation'
import { FixedAssetCategoryApi, FixedAssetCategoryVO } from '@/api/fabaosi/fixedAssetCategory'

const emit = defineEmits(['success'])
const message = useMessage()

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formType = ref('create')
const submitLoading = ref(false)

// ========== 部门树 ==========
const deptTree = ref<FixedAssetDeptVO[]>([])
const loadDeptTree = async () => {
  deptTree.value = await getFixedAssetDeptTree()
}

// ========== 地点树 ==========
const locationTree = ref<FixedAssetLocationVO[]>([])
const loadLocationTree = async () => {
  const data = await getFixedAssetLocationTree()
  locationTree.value = data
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

// ========== 分类树 ==========
const categoryTree = ref<FixedAssetCategoryVO[]>([])
const loadCategoryTree = async () => {
  categoryTree.value = await FixedAssetCategoryApi.getFixedAssetCategoryTree()
}

const formData = ref({
  id: undefined as number | undefined,
  deptId: undefined as number | undefined,
  assetCode: '' as string | undefined,
  assetName: '',
  specification: '' as string | undefined,
  unitPrice: undefined as number | undefined,
  quantity: 1,
  purchaseDate: '' as string | undefined,
  location: '' as string | undefined,
  locationId: undefined as number | undefined,
  categoryId: undefined as number | undefined,
  userName: '' as string | undefined,
  handoverDate: '' as string | undefined,
  supervisor: '' as string | undefined,
  remark: '' as string | undefined
})

const formRules = {
  assetName: [{ required: true, message: '请输入资产名称', trigger: 'blur' }],
  deptId: [{ required: true, message: '请选择所属部门', trigger: 'change' }]
}

const formRef = ref()

const open = async (type: string, id?: number) => {
  formType.value = type
  dialogVisible.value = true

  // 加载部门树、地点树、分类树
  await Promise.all([loadDeptTree(), loadLocationTree(), loadCategoryTree()])

  if (type === 'create') {
    dialogTitle.value = '新增固定资产'
    formRef.value?.resetFields()
  } else if (type === 'update' && id) {
    dialogTitle.value = '修改固定资产'
    const data = await getFixedAsset(id)
    formData.value = {
      id: data.id,
      deptId: data.deptId,
      assetCode: data.assetCode,
      assetName: data.assetName,
      specification: data.specification,
      unitPrice: data.unitPrice,
      quantity: data.quantity,
      purchaseDate: data.purchaseDate,
      location: data.location,
      locationId: data.locationId,
      categoryId: data.categoryId,
      userName: data.userName,
      handoverDate: data.handoverDate,
      supervisor: data.supervisor,
      remark: data.remark
    }
  }
}

const submitForm = async () => {
  await formRef.value?.validate()
  submitLoading.value = true
  try {
    if (formType.value === 'create') {
      await createFixedAsset(formData.value as any)
      message.success('新增成功')
    } else {
      await updateFixedAsset(formData.value as any)
      message.success('修改成功')
    }
    dialogVisible.value = false
    emit('success')
  } finally {
    submitLoading.value = false
  }
}

defineExpose({ open })
</script>
