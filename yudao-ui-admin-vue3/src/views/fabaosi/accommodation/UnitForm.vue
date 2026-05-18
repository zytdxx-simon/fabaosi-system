<template>
  <el-dialog v-model="visible" :title="title" width="600px" :close-on-click-modal="false">
    <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
      <el-form-item label="所属楼栋" prop="buildingId">
        <el-select v-model="formData.buildingId" placeholder="请选择楼栋" class="w-100%" @change="handleBuildingChange">
          <el-option v-for="item in buildingList" :key="item.id" :label="item.name" :value="item.id as number" />
        </el-select>
      </el-form-item>
      <el-form-item label="单元名称" prop="name">
        <el-input v-model="formData.name" placeholder="请输入单元名称" />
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
import { UnitApi, UnitVO } from '@/api/fabaosi/accommodation/unit'
import { BuildingApi, BuildingVO } from '@/api/fabaosi/accommodation/building'
import { ElMessage } from 'element-plus'

const emit = defineEmits(['success'])

const visible = ref(false)
const title = ref('')
const formRef = ref()
const formData = ref<UnitVO>({
  buildingId: 0,
  name: '',
  gender: 'NOLIMIT',
  sort: 0,
  status: 0
})
const formRules = {
  buildingId: [{ required: true, message: '请选择楼栋', trigger: 'change' }],
  name: [{ required: true, message: '请输入单元名称', trigger: 'blur' }]
}
const buildingList = ref<BuildingVO[]>([])

const open = (type: string, id?: number) => {
  visible.value = true
  loadBuildings()
  if (type === 'create') {
    title.value = '新增单元'
    resetForm()
  } else {
    title.value = '编辑单元'
    loadData(id!)
  }
}

const loadBuildings = async () => {
  const data = await BuildingApi.getPage({ pageNo: 1, pageSize: 200 })
  buildingList.value = data.list
}

const resetForm = () => {
  formData.value = {
    buildingId: 0,
    name: '',
    gender: undefined as any,  // 不设置默认值，等待继承
    sort: 0,
    status: 0
  }
  formRef.value?.resetFields()
}

const handleBuildingChange = (buildingId: number) => {
  // 从选中的楼栋中获取性别默认值
  const selectedBuilding = buildingList.value.find(item => item.id === buildingId)
  if (selectedBuilding && selectedBuilding.gender !== undefined) {
    // 标准化为大写
    formData.value.gender = selectedBuilding.gender.toUpperCase()
  }
}

const loadData = async (id: number) => {
  const data = await UnitApi.get(id)
  formData.value = data
  // 标准化gender值为大写，确保与el-option的value匹配
  if (formData.value.gender) {
    formData.value.gender = formData.value.gender.toUpperCase()
  }
}

const handleSubmit = async () => {
  await formRef.value.validate()
  if (formData.value.id) {
    await UnitApi.update(formData.value)
    ElMessage.success('更新成功')
  } else {
    await UnitApi.create(formData.value)
    ElMessage.success('创建成功')
  }
  visible.value = false
  emit('success')
}

const setBuildingId = (buildingId: number) => {
  formData.value.buildingId = buildingId
  // 自动继承楼栋的性别
  // 如果楼栋列表已加载，直接继承；否则等待列表加载
  const trySetGender = () => {
    const selectedBuilding = buildingList.value.find(item => item.id === buildingId)
    if (selectedBuilding && selectedBuilding.gender !== undefined) {
      formData.value.gender = selectedBuilding.gender.toUpperCase()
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

defineExpose({ open, setBuildingId })
</script>
