<template>
  <el-dialog v-model="visible" :title="title" width="600px" :close-on-click-modal="false">
    <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
      <el-form-item label="所属楼栋" prop="buildingId">
        <el-select v-model="formData.buildingId" placeholder="请选择楼栋" class="w-100%">
          <el-option v-for="item in buildingList" :key="item.id" :label="item.name" :value="item.id as number" />
        </el-select>
      </el-form-item>
      <el-form-item label="单元名称" prop="name">
        <el-input v-model="formData.name" placeholder="请输入单元名称" />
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
    sort: 0,
    status: 0
  }
  formRef.value?.resetFields()
}

const loadData = async (id: number) => {
  const data = await UnitApi.get(id)
  formData.value = data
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
}

defineExpose({ open, setBuildingId })
</script>
