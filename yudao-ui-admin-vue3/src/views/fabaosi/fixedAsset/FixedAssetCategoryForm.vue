<template>
  <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px" :close-on-click-modal="false">
    <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
      <el-form-item label="父分类">
        <el-tree-select
          v-model="formData.parentId"
          :data="categoryTree"
          :props="{ children: 'children', label: 'name', value: 'id' }"
          placeholder="无（根分类）"
          check-strictly
          filterable
          clearable
          style="width: 100%"
        />
      </el-form-item>
      <el-form-item label="分类名称" prop="name">
        <el-input v-model="formData.name" placeholder="请输入分类名称" />
      </el-form-item>
      <el-form-item label="分类描述">
        <el-input v-model="formData.description" type="textarea" :rows="2" placeholder="请输入分类描述" />
      </el-form-item>
      <el-form-item label="排序" prop="sort">
        <el-input-number v-model="formData.sort" :min="0" style="width: 100%" />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-radio-group v-model="formData.status">
          <el-radio :value="0">正常</el-radio>
          <el-radio :value="1">禁用</el-radio>
        </el-radio-group>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialogVisible = false">取 消</el-button>
      <el-button type="primary" @click="submitForm" :loading="submitLoading">确 定</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { FixedAssetCategoryApi, FixedAssetCategoryVO, FixedAssetCategorySaveReqVO } from '@/api/fabaosi/fixedAssetCategory'

const emit = defineEmits(['success'])
const message = useMessage()

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formType = ref('create')
const submitLoading = ref(false)

const categoryTree = ref<FixedAssetCategoryVO[]>([])

const formData = ref({
  id: undefined as number | undefined,
  parentId: undefined as number | undefined,
  name: '',
  description: '',
  sort: 0,
  status: 0
})

const formRules = {
  name: [{ required: true, message: '请输入分类名称', trigger: 'blur' }],
  sort: [{ required: true, message: '请输入排序', trigger: 'blur' }]
}

const formRef = ref()

const loadCategoryTree = async () => {
  categoryTree.value = await FixedAssetCategoryApi.getFixedAssetCategoryTree()
}

const open = async (type: string, id?: number, parentId?: number) => {
  formType.value = type
  dialogVisible.value = true

  // 加载分类树
  await loadCategoryTree()

  if (type === 'create') {
    dialogTitle.value = '新增固定资产分类'
    formRef.value?.resetFields()
    formData.value.parentId = parentId || undefined
  } else if (type === 'update' && id) {
    dialogTitle.value = '修改固定资产分类'
    const data = await FixedAssetCategoryApi.getFixedAssetCategory(id)
    formData.value = {
      id: data.id,
      parentId: data.parentId,
      name: data.name,
      description: data.description || '',
      sort: data.sort,
      status: data.status
    }
  }
}

const submitForm = async () => {
  await formRef.value?.validate()
  submitLoading.value = true
  try {
    const data: FixedAssetCategorySaveReqVO = {
      ...formData.value,
      parentId: formData.value.parentId || undefined
    }
    if (formType.value === 'create') {
      await FixedAssetCategoryApi.createFixedAssetCategory(data)
      message.success('新增成功')
    } else {
      await FixedAssetCategoryApi.updateFixedAssetCategory(data)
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
