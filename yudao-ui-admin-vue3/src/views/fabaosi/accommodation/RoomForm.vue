<template>
  <el-dialog v-model="visible" :title="title" width="600px" :close-on-click-modal="false">
    <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
      <el-form-item label="所属单元" prop="unitId">
        <el-select v-model="formData.unitId" placeholder="请选择单元" class="w-100%">
          <el-option v-for="item in unitList" :key="item.id" :label="item.name" :value="item.id as number" />
        </el-select>
      </el-form-item>
      <el-form-item label="房号" prop="roomNo">
        <el-input v-model="formData.roomNo" placeholder="请输入房号" />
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
    </el-form>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" @click="handleSubmit">确定</el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { RoomApi, RoomVO } from '@/api/fabaosi/accommodation/room'
import { UnitApi, UnitVO } from '@/api/fabaosi/accommodation/unit'
import { ElMessage } from 'element-plus'

const emit = defineEmits(['success'])

const visible = ref(false)
const title = ref('')
const formRef = ref()
const formData = ref<RoomVO>({
  unitId: 0,
  roomNo: '',
  sort: 0,
  status: 0
})
const formRules = {
  unitId: [{ required: true, message: '请选择单元', trigger: 'change' }],
  roomNo: [{ required: true, message: '请输入房号', trigger: 'blur' }]
}
const unitList = ref<UnitVO[]>([])

const open = (type: string, id?: number) => {
  visible.value = true
  loadUnits()
  if (type === 'create') {
    title.value = '新增房间'
    resetForm()
  } else {
    title.value = '编辑房间'
    loadData(id!)
  }
}

const loadUnits = async () => {
  const data = await UnitApi.getPage({ pageNo: 1, pageSize: 200 })
  unitList.value = data.list
}

const resetForm = () => {
  formData.value = {
    unitId: 0,
    roomNo: '',
    sort: 0,
    status: 0
  }
  formRef.value?.resetFields()
}

const loadData = async (id: number) => {
  const data = await RoomApi.get(id)
  formData.value = data
}

const handleSubmit = async () => {
  await formRef.value.validate()
  if (formData.value.id) {
    await RoomApi.update(formData.value)
    ElMessage.success('更新成功')
  } else {
    await RoomApi.create(formData.value)
    ElMessage.success('创建成功')
  }
  visible.value = false
  emit('success')
}

const setUnitId = (unitId: number) => {
  formData.value.unitId = unitId
}

defineExpose({ open, setUnitId })
</script>
