<template>
  <el-dialog v-model="visible" :title="title" width="600px" :close-on-click-modal="false">
    <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
      <el-form-item label="所属房间" prop="roomId">
        <el-select v-model="formData.roomId" placeholder="请选择房间" class="w-100%">
          <el-option v-for="item in roomList" :key="item.id" :label="item.roomNo" :value="item.id as number" />
        </el-select>
      </el-form-item>
      <el-form-item label="床位名称" prop="bedNo">
        <el-input v-model="formData.bedNo" placeholder="请输入床位名称" />
      </el-form-item>
      <el-form-item label="铺位类型" prop="positions">
        <el-checkbox-group v-model="formData.positions" @change="handlePositionChange">
          <el-checkbox :label="'0'" :disabled="hasOtherPosition">一个铺位</el-checkbox>
          <el-checkbox :label="'3'">上铺</el-checkbox>
          <el-checkbox :label="'2'">中铺</el-checkbox>
          <el-checkbox :label="'1'">下铺</el-checkbox>
        </el-checkbox-group>
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-radio-group v-model="formData.status">
          <el-radio :label="0">空闲</el-radio>
          <el-radio :label="1">在住</el-radio>
          <el-radio :label="2">停用</el-radio>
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
import { BedApi, BedVO } from '@/api/fabaosi/accommodation/bed'
import { RoomApi, RoomVO } from '@/api/fabaosi/accommodation/room'
import { ElMessage } from 'element-plus'

const emit = defineEmits(['success', 'refresh-beds'])

const visible = ref(false)
const title = ref('')
const formRef = ref()

// 表单数据（新增时使用positions数组，编辑时使用单个position）
const formData = ref<any>({
  roomId: 0,
  bedNo: '',
  positions: ['0'], // 默认选择"一个铺位"（字符串）
  position: 1, // 编辑时使用
  status: 0
})

const formRules = {
  roomId: [{ required: true, message: '请选择房间', trigger: 'change' }],
  bedNo: [{ required: true, message: '请输入床位名称', trigger: 'blur' }],
  positions: [{ required: true, message: '请选择铺位类型', trigger: 'change', type: 'array' as const }]
}

const roomList = ref<RoomVO[]>([])

// 计算属性：是否选择了上铺/中铺/下铺
const hasOtherPosition = computed(() => {
  const positions = formData.value.positions || []
  return positions.some((p: string) => p !== '0')
})

// 铺位类型变化时的处理
const handlePositionChange = (values: string[]) => {
  // 如果选择了上铺/中铺/下铺，自动移除"一个铺位"
  const hasOther = values.some(v => v !== '0')
  if (hasOther && values.includes('0')) {
    formData.value.positions = values.filter(v => v !== '0')
  }
  // 如果什么都没选，默认选中"一个铺位"
  if (values.length === 0) {
    formData.value.positions = ['0']
  }
}

const open = (type: string, id?: number) => {
  visible.value = true
  loadRooms()
  if (type === 'create') {
    title.value = '新增床位'
    resetForm()
  } else {
    title.value = '编辑床位'
    loadData(id!)
  }
}

const loadRooms = async () => {
  const data = await RoomApi.getPage({ pageNo: 1, pageSize: 200 })
  roomList.value = data.list
}

const resetForm = () => {
  formData.value = {
    roomId: 0,
    bedNo: '',
    positions: ['0'], // 默认选择"一个铺位"（字符串）
    position: 1,
    status: 0
  }
  formRef.value?.resetFields()
}

const loadData = async (id: number) => {
  const data = await BedApi.get(id)
  formData.value = {
    ...data,
    positions: [String(data.position)] // 编辑时将单个position转为字符串数组
  }
}

const handleSubmit = async () => {
  await formRef.value.validate()
  
  if (formData.value.id) {
    // 编辑模式：更新单个铺位
    await BedApi.update({
      id: formData.value.id,
      roomId: formData.value.roomId,
      bedNo: formData.value.bedNo,
      position: formData.value.position,
      status: formData.value.status
    })
    ElMessage.success('更新成功')
  } else {
    // 新增模式：批量创建铺位
    const positions = formData.value.positions
      .filter((p: string) => p !== '0')
      .map((p: string) => Number(p))
    
    // 如果选择了"一个铺位"，则默认创建下铺
    if (formData.value.positions.includes('0')) {
      positions.push(1)
    }
    
    // 批量创建
    const createPromises = positions.map((position: number) => {
      return BedApi.create({
        roomId: formData.value.roomId,
        bedNo: formData.value.bedNo,
        position: position,
        status: formData.value.status
      })
    })
    
    await Promise.all(createPromises)
    ElMessage.success(`成功创建 ${positions.length} 个铺位`)
  }
  
  visible.value = false
  emit('success')
  emit('refresh-beds')
}

const setRoomId = (roomId: number) => {
  formData.value.roomId = roomId
}

defineExpose({ open, setRoomId })
</script>
