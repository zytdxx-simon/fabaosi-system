<template>
  <Dialog :title="dialogTitle" v-model="dialogVisible" width="450px">
    <el-form
      ref="formRef"
      :model="formData"
      :rules="formRules"
      label-width="100px"
      v-loading="formLoading"
    >
      <el-form-item label="上级分类">
        <span>{{ parentName }}</span>
      </el-form-item>
      <el-form-item label="分类名称" prop="name">
        <el-input v-model="formData.name" placeholder="请输入分类名称" />
      </el-form-item>
      <el-form-item label="排序" prop="sort">
        <el-input-number v-model="formData.sort" :min="0" :controls="false" style="width: 100%" />
      </el-form-item>
      <el-form-item label="描述" prop="description">
        <el-input v-model="formData.description" type="textarea" :rows="2" placeholder="请输入描述" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialogVisible = false">取 消</el-button>
      <el-button type="primary" @click="submitForm" :loading="formLoading">确 定</el-button>
    </template>
  </Dialog>
</template>

<script setup lang="ts" name="AssetCategoryForm">
import { MaterialCategoryApi, MaterialCategoryVO } from '@/api/fabaosi/materialCategory'

const { t } = useI18n()
const message = useMessage()

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formLoading = ref(false)
const formType = ref('create')
const formRef = ref()
const parentName = ref('根分类')
const warehouseIdRef = ref<number>(0)

const formData = ref({
  id: undefined as number | undefined,
  parentId: undefined as number | undefined,
  name: undefined as string | undefined,
  description: undefined as string | undefined,
  sort: 0,
  status: 0,
  warehouseId: undefined as number | undefined
})

const formRules = {
  name: [{ required: true, message: '分类名称不能为空', trigger: 'blur' }]
}

const open = async (type: string, id?: number, parentId?: number, warehouseId?: number) => {
  dialogVisible.value = true
  formType.value = type
  resetForm()

  if (warehouseId) {
    warehouseIdRef.value = warehouseId
    formData.value.warehouseId = warehouseId
  }

  if (type === 'create') {
    dialogTitle.value = '新增资产类别'
    formData.value.parentId = parentId === 0 ? undefined : parentId
    if (parentId && parentId > 0) {
      try {
        const parent = await MaterialCategoryApi.getMaterialCategory(parentId)
        parentName.value = parent?.name || '根分类'
      } catch {
        parentName.value = '根分类'
      }
    } else {
      parentName.value = '根分类'
    }
  } else {
    dialogTitle.value = '编辑资产类别'
    if (id) {
      const data = await MaterialCategoryApi.getMaterialCategory(id)
      formData.value.id = data.id
      formData.value.name = data.name
      formData.value.description = data.description
      formData.value.sort = data.sort
      formData.value.status = data.status
      formData.value.warehouseId = data.warehouseId || warehouseIdRef.value
      if (data.parentId) {
        try {
          const parent = await MaterialCategoryApi.getMaterialCategory(data.parentId)
          parentName.value = parent?.name || '根分类'
        } catch {
          parentName.value = '根分类'
        }
      }
    }
  }
}

const resetForm = () => {
  formData.value = {
    id: undefined,
    parentId: undefined,
    name: undefined,
    description: undefined,
    sort: 0,
    status: 0,
    warehouseId: warehouseIdRef.value || undefined
  }
  formRef.value?.resetFields()
}

const submitForm = async () => {
  await formRef.value?.validate()
  formLoading.value = true
  try {
    if (formType.value === 'create') {
      await MaterialCategoryApi.createMaterialCategory(formData.value as any)
      message.success(t('common.createSuccess'))
    } else {
      await MaterialCategoryApi.updateMaterialCategory(formData.value as any)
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
