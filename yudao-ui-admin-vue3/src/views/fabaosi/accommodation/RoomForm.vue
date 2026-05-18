<template>
  <el-dialog v-model="visible" :title="title" width="600px" :close-on-click-modal="false">
    <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
      <el-form-item label="所属单元" prop="unitId">
        <el-select v-model="formData.unitId" placeholder="请选择单元" class="w-100%" @change="handleUnitChange">
          <el-option v-for="item in unitList" :key="item.id" :label="item.name" :value="item.id as number" />
        </el-select>
      </el-form-item>
      <el-form-item label="房号" prop="roomNo">
        <el-input v-model="formData.roomNo" placeholder="请输入房号" />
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
  gender: 'NOLIMIT',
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
    gender: undefined as any,  // 不设置默认值，等待继承
    sort: 0,
    status: 0
  }
  formRef.value?.resetFields()
}

const handleUnitChange = (unitId: number) => {
  // 从选中的单元中获取性别默认值
  const selectedUnit = unitList.value.find(item => item.id === unitId)
  if (selectedUnit && selectedUnit.gender !== undefined) {
    // 标准化为大写
    formData.value.gender = selectedUnit.gender.toUpperCase()
  }
}

const loadData = async (id: number) => {
  const data = await RoomApi.get(id)
  formData.value = data
  // 标准化gender值为大写，确保与el-option的value匹配
  if (formData.value.gender) {
    formData.value.gender = formData.value.gender.toUpperCase()
  }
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
  // 自动继承单元的性别
  // 如果单元列表已加载，直接继承；否则等待列表加载
  const trySetGender = () => {
    const selectedUnit = unitList.value.find(item => item.id === unitId)
    if (selectedUnit && selectedUnit.gender !== undefined) {
      formData.value.gender = selectedUnit.gender.toUpperCase()
      return true
    }
    return false
  }
  
  // 立即尝试设置
  if (!trySetGender()) {
    // 如果列表还没加载，等待一下再试
    setTimeout(() => {
      trySetGender()
    }, 200)
  }
}

defineExpose({ open, setUnitId })
</script>
