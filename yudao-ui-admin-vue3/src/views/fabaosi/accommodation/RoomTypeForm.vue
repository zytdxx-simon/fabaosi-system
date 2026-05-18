<template>
  <el-dialog v-model="visible" :title="title" width="600px" :close-on-click-modal="false">
    <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
      <el-form-item label="类型名称" prop="name">
        <el-input v-model="formData.name" placeholder="请输入类型名称" />
      </el-form-item>
      <el-form-item label="适用性别" prop="gender">
        <el-select v-model="formData.gender" placeholder="请选择适用性别" class="w-100%">
          <el-option label="不限" value="NOLIMIT" />
          <el-option label="女众" value="WOMAN" />
          <el-option label="男众" value="MAN" />
        </el-select>
      </el-form-item>
      <el-form-item label="排序" prop="sort">
        <el-input-number v-model="formData.sort" :min="0" class="w-100%" />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-radio-group v-model="formData.status">
          <el-radio :label="0">启用</el-radio>
          <el-radio :label="1">停用</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="备注" prop="remark">
        <el-input v-model="formData.remark" type="textarea" :rows="3" placeholder="请输入备注" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" @click="handleSubmit">确定</el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { RoomTypeApi, RoomTypeVO } from '@/api/fabaosi/accommodation/roomtype'
import { ElMessage } from 'element-plus'

const emit = defineEmits(['success'])

const visible = ref(false)
const title = ref('')
const formRef = ref()
const formData = ref<RoomTypeVO>({
  name: '',
  gender: 'NOLIMIT',
  sort: 0,
  status: 0,
  remark: ''
})
const formRules = {
  name: [{ required: true, message: '请输入类型名称', trigger: 'blur' }]
}

const open = (type: string, id?: number) => {
  visible.value = true
  if (type === 'create') {
    title.value = '新增住房类型'
    resetForm()
  } else {
    title.value = '编辑住房类型'
    loadData(id!)
  }
}

const resetForm = () => {
  formData.value = {
    name: '',
    gender: 'NOLIMIT',
    sort: 0,
    status: 0,
    remark: ''
  }
  formRef.value?.resetFields()
}

const loadData = async (id: number) => {
  const data = await RoomTypeApi.get(id)
  formData.value = data
  // 标准化gender值为大写，确保与el-option的value匹配
  if (formData.value.gender) {
    formData.value.gender = formData.value.gender.toUpperCase()
  }
}

const handleSubmit = async () => {
  await formRef.value.validate()
  if (formData.value.id) {
    await RoomTypeApi.update(formData.value)
    ElMessage.success('更新成功')
  } else {
    await RoomTypeApi.create(formData.value)
    ElMessage.success('创建成功')
  }
  visible.value = false
  emit('success')
}

defineExpose({ open })
</script>
