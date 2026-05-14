<template>
  <el-dialog v-model="visible" :title="title" width="600px" :close-on-click-modal="false">
    <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
      <!-- 位置显示 -->
      <el-form-item v-if="locationPath" label="位置">
        <el-input v-model="locationPath" disabled placeholder="当前位置" class="w-100%" />
      </el-form-item>
      
      <el-form-item label="所属房间" prop="roomId">
        <el-select v-model="formData.roomId" placeholder="请选择房间" class="w-100%">
          <el-option v-for="item in filteredRoomList" :key="item.id" :label="item.fullPath || item.roomNo" :value="item.id as number" />
        </el-select>
      </el-form-item>
      <el-form-item label="床位名称" prop="bedNo">
        <el-input v-model="formData.bedNo" placeholder="请输入床位名称" />
      </el-form-item>
      <el-form-item label="铺位类型" prop="positions">
        <el-checkbox-group v-model="formData.positions" @change="handlePositionChange">
          <el-checkbox :label="BED_POSITION.DEFAULT" :disabled="hasOtherPosition">一个铺位</el-checkbox>
          <el-checkbox :label="BED_POSITION.UPPER">上铺</el-checkbox>
          <el-checkbox :label="BED_POSITION.MIDDLE">中铺</el-checkbox>
          <el-checkbox :label="BED_POSITION.LOWER">下铺</el-checkbox>
        </el-checkbox-group>
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-radio-group v-model="formData.status">
          <el-radio :label="BED_STATUS.VACANT">空闲</el-radio>
          <el-radio :label="BED_STATUS.OCCUPIED">在住</el-radio>
          <el-radio :label="BED_STATUS.DISABLED">停用</el-radio>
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
import { UnitApi, UnitVO } from '@/api/fabaosi/accommodation/unit'
import { BuildingApi, BuildingVO } from '@/api/fabaosi/accommodation/building'
import { RoomTypeApi, RoomTypeVO } from '@/api/fabaosi/accommodation/roomtype'
import { ElMessage } from 'element-plus'

// 扩展房间类型，添加完整路径
interface RoomWithFullPath extends RoomVO {
  fullPath?: string
}

const emit = defineEmits(['success', 'refresh-beds'])

// 床位状态枚举
const BED_STATUS = {
  VACANT: 'VACANT',      // 空闲
  OCCUPIED: 'OCCUPIED',  // 已入住
  DISABLED: 'DISABLED'   // 停用
} as const

// 铺位位置枚举
const BED_POSITION = {
  DEFAULT: 'DEFAULT', // 默认/一个铺位
  LOWER: 'LOWER',     // 下铺
  MIDDLE: 'MIDDLE',   // 中铺
  UPPER: 'UPPER'      // 上铺
} as const

const visible = ref(false)
const title = ref('')
const formRef = ref()

// 位置路径显示
const locationPath = ref('')

// 表单数据（新增时使用positions数组，编辑时使用单个position）
const formData = ref<any>({
  roomId: undefined,
  bedNo: '',
  positions: [BED_POSITION.DEFAULT], // 默认选择"一个铺位"（字符串）
  position: BED_POSITION.LOWER, // 编辑时使用
  status: BED_STATUS.VACANT
})

const formRules = {
  roomId: [{ required: true, message: '请选择房间', trigger: 'change' }],
  bedNo: [{ required: true, message: '请输入床位名称', trigger: 'blur' }],
  positions: [{ required: true, message: '请选择铺位类型', trigger: 'change', type: 'array' as const }]
}

const roomList = ref<RoomWithFullPath[]>([])

// 过滤后的房间列表（根据当前位置过滤）
const filteredRoomList = computed(() => {
  if (!locationPath.value) {
    return roomList.value
  }
  
  // 过滤出包含当前位置路径的房间（支持多层级下级节点）
  return roomList.value.filter(room => {
    if (!room.fullPath) return false
    
    // 将路径分割成数组，检查是否包含当前位置路径的所有部分
    const roomPathParts = room.fullPath.split('/')
    const locationPathParts = locationPath.value.split('/')
    
    // 检查房间路径是否包含位置路径的所有部分（按顺序）
    if (roomPathParts.length < locationPathParts.length) return false
    
    // 找到位置路径在房间路径中的起始位置
    for (let i = 0; i <= roomPathParts.length - locationPathParts.length; i++) {
      let match = true
      for (let j = 0; j < locationPathParts.length; j++) {
        if (roomPathParts[i + j] !== locationPathParts[j]) {
          match = false
          break
        }
      }
      if (match) return true
    }
    
    return false
  })
})

// 计算属性：是否选择了上铺/中铺/下铺
const hasOtherPosition = computed(() => {
  const positions = formData.value.positions || []
  return positions.some((p: string) => p !== BED_POSITION.DEFAULT)
})

// 铺位类型变化时的处理
const handlePositionChange = (values: string[]) => {
  // 如果选择了上铺/中铺/下铺，自动移除"一个铺位"
  const hasOther = values.some(v => v !== BED_POSITION.DEFAULT)
  if (hasOther && values.includes(BED_POSITION.DEFAULT)) {
    formData.value.positions = values.filter(v => v !== BED_POSITION.DEFAULT)
  }
  // 如果什么都没选，默认选中"一个铺位"
  if (values.length === 0) {
    formData.value.positions = [BED_POSITION.DEFAULT]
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
  
  // 获取所有单元、楼栋、房型数据用于构建完整路径
  const [unitsData, buildingsData, roomTypesData] = await Promise.all([
    UnitApi.getPage({ pageNo: 1, pageSize: 200 }),
    BuildingApi.getPage({ pageNo: 1, pageSize: 200 }),
    RoomTypeApi.getPage({ pageNo: 1, pageSize: 200 })
  ])
  
  // 创建映射表
  const unitMap = new Map<number, UnitVO>(unitsData.list.map((u: UnitVO) => [u.id!, u]))
  const buildingMap = new Map<number, BuildingVO>(buildingsData.list.map((b: BuildingVO) => [b.id!, b]))
  const roomTypeMap = new Map<number, RoomTypeVO>(roomTypesData.list.map((r: RoomTypeVO) => [r.id!, r]))
  
  // 为每个房间构建完整路径
  roomList.value = data.list.map((room: RoomVO) => {
    const unit = room.unitId ? unitMap.get(room.unitId) : undefined
    const building = unit?.buildingId ? buildingMap.get(unit.buildingId) : undefined
    const roomType = building?.roomTypeId ? roomTypeMap.get(building.roomTypeId) : undefined
    
    // 构建完整路径：房型/楼栋/单元/房间
    const pathParts: string[] = []
    if (roomType) pathParts.push(roomType.name)
    if (building) pathParts.push(building.name)
    if (unit) pathParts.push(unit.name)
    pathParts.push(room.roomNo)
    
    return {
      ...room,
      fullPath: pathParts.join('/')
    }
  })
}

const resetForm = () => {
  formData.value = {
    roomId: undefined,
    bedNo: '',
    positions: [BED_POSITION.DEFAULT], // 默认选择"一个铺位"
    position: BED_POSITION.LOWER,
    status: BED_STATUS.VACANT
  }
  locationPath.value = ''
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
    const positionMap: Record<string, string> = {
      [BED_POSITION.DEFAULT]: BED_POSITION.LOWER, // "一个铺位"默认创建下铺
      [BED_POSITION.LOWER]: BED_POSITION.LOWER,
      [BED_POSITION.MIDDLE]: BED_POSITION.MIDDLE,
      [BED_POSITION.UPPER]: BED_POSITION.UPPER
    }
    
    const positions = formData.value.positions
      .filter((p: string) => p !== BED_POSITION.DEFAULT)
      .map((p: string) => positionMap[p] || BED_POSITION.LOWER)
    
    // 如果选择了"一个铺位"，则默认创建下铺
    if (formData.value.positions.includes(BED_POSITION.DEFAULT)) {
      positions.push(BED_POSITION.LOWER)
    }
    
    // 批量创建
    const createPromises = positions.map((position: string) => {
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

// 设置位置路径（用于过滤房间列表）
const setLocationPath = (path: string) => {
  locationPath.value = path
}

defineExpose({ open, setRoomId, setLocationPath })
</script>
