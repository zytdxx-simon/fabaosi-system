<template>
  <el-dialog v-model="visible" :title="title" width="600px" :close-on-click-modal="false">
    <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
      <el-form-item label="所属类型" prop="roomTypeId">
        <el-select v-model="formData.roomTypeId" placeholder="请选择住房类型" class="w-100%" @change="handleRoomTypeChange">
          <el-option v-for="item in roomTypeList" :key="item.id" :label="item.name" :value="item.id as number" />
        </el-select>
      </el-form-item>
      <el-form-item label="楼栋名称" prop="name">
        <el-input v-model="formData.name" placeholder="请输入楼栋名称" />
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
import { BuildingApi, BuildingVO } from '@/api/fabaosi/accommodation/building'
import { RoomTypeApi, RoomTypeVO } from '@/api/fabaosi/accommodation/roomtype'
import { ElMessage } from 'element-plus'

const emit = defineEmits(['success'])

const visible = ref(false)
const title = ref('')
const formRef = ref()
const formData = ref<BuildingVO>({
  roomTypeId: 0,
  name: '',
  gender: 'NOLIMIT',
  sort: 0,
  status: 0
})
const formRules = {
  roomTypeId: [{ required: true, message: '请选择住房类型', trigger: 'change' }],
  name: [{ required: true, message: '请输入楼栋名称', trigger: 'blur' }]
}
const roomTypeList = ref<RoomTypeVO[]>([])

const open = (type: string, id?: number) => {
  visible.value = true
  loadRoomTypes()
  if (type === 'create') {
    title.value = '新增楼栋'
    resetForm()
  } else {
    title.value = '编辑楼栋'
    loadData(id!)
  }
}

const loadRoomTypes = async () => {
  const data = await RoomTypeApi.getPage({ pageNo: 1, pageSize: 200 })
  roomTypeList.value = data.list
}

const resetForm = () => {
  formData.value = {
    roomTypeId: 0,
    name: '',
    gender: undefined as any,  // 不设置默认值，等待继承
    sort: 0,
    status: 0
  }
  formRef.value?.resetFields()
}

const handleRoomTypeChange = (roomTypeId: number) => {
  // 从选中的房型中获取性别默认值
  const selectedRoomType = roomTypeList.value.find(item => item.id === roomTypeId)
  if (selectedRoomType && selectedRoomType.gender !== undefined) {
    // 标准化为大写
    formData.value.gender = selectedRoomType.gender.toUpperCase()
  }
}

const loadData = async (id: number) => {
  const data = await BuildingApi.get(id)
  formData.value = data
  // 标准化gender值为大写，确保与el-option的value匹配
  if (formData.value.gender) {
    formData.value.gender = formData.value.gender.toUpperCase()
  }
}

const handleSubmit = async () => {
  await formRef.value.validate()
  if (formData.value.id) {
    await BuildingApi.update(formData.value)
    ElMessage.success('更新成功')
  } else {
    await BuildingApi.create(formData.value)
    ElMessage.success('创建成功')
  }
  visible.value = false
  emit('success')
}

const setRoomTypeId = (roomTypeId: number) => {
  formData.value.roomTypeId = roomTypeId
  // 自动继承房型的性别
  // 如果房型列表已加载，直接继承；否则等待列表加载
  const trySetGender = () => {
    const selectedRoomType = roomTypeList.value.find(item => item.id === roomTypeId)
    if (selectedRoomType && selectedRoomType.gender !== undefined) {
      formData.value.gender = selectedRoomType.gender.toUpperCase()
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

defineExpose({ open, setRoomTypeId })
</script>
