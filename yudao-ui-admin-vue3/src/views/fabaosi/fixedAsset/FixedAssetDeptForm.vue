<template>
  <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px" :close-on-click-modal="false">
    <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
      <el-form-item label="父部门">
        <el-input :model-value="parentName || '根节点'" disabled />
      </el-form-item>
      <el-form-item label="部门名称" prop="name">
        <el-input v-model="formData.name" placeholder="请输入部门名称" />
      </el-form-item>
      <el-form-item label="排序" prop="sort">
        <el-input-number v-model="formData.sort" :min="0" style="width: 100%" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialogVisible = false">取 消</el-button>
      <el-button type="primary" @click="submitForm" :loading="submitLoading">确 定</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { createFixedAssetDept, updateFixedAssetDept, getFixedAssetDeptTree, FixedAssetDeptVO } from '@/api/fabaosi/fixedAssetDept'

const emit = defineEmits(['success'])
const message = useMessage()

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formType = ref('create')
const submitLoading = ref(false)
const parentName = ref('')

const formData = ref({
  id: undefined as number | undefined,
  parentId: 0,
  name: '',
  sort: 0
})

const formRules = {
  name: [{ required: true, message: '请输入部门名称', trigger: 'blur' }]
}

const formRef = ref()

const findDeptName = (nodes: FixedAssetDeptVO[], id: number): string => {
  for (const node of nodes) {
    if (node.id === id) return node.name
    if (node.children) {
      const found = findDeptName(node.children, id)
      if (found) return found
    }
  }
  return ''
}

const open = async (type: string, id?: number, parentId?: number) => {
  formType.value = type
  dialogVisible.value = true
  formRef.value?.resetFields()

  // 加载部门树用于查找父部门名称
  const tree = await getFixedAssetDeptTree()

  if (type === 'create') {
    dialogTitle.value = '新增部门'
    formData.value = {
      id: undefined,
      parentId: parentId || 0,
      name: '',
      sort: 0
    }
    parentName.value = parentId ? findDeptName(tree, parentId) : '根节点'
  } else if (type === 'update' && id) {
    dialogTitle.value = '修改部门'
    // 查找节点信息
    const node = findDeptNode(tree, id)
    if (node) {
      formData.value = {
        id: node.id,
        parentId: node.parentId,
        name: node.name,
        sort: node.sort
      }
      parentName.value = node.parentId ? findDeptName(tree, node.parentId) : '根节点'
    }
  }
}

const findDeptNode = (nodes: FixedAssetDeptVO[], id: number): FixedAssetDeptVO | null => {
  for (const node of nodes) {
    if (node.id === id) return node
    if (node.children) {
      const found = findDeptNode(node.children, id)
      if (found) return found
    }
  }
  return null
}

const submitForm = async () => {
  await formRef.value?.validate()
  submitLoading.value = true
  try {
    if (formType.value === 'create') {
      await createFixedAssetDept(formData.value)
      message.success('新增成功')
    } else {
      await updateFixedAssetDept(formData.value)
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
