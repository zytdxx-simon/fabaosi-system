<template>
  <el-dialog v-model="visible" :title="title" width="600px" :close-on-click-modal="false">
    <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
      <!-- 位置显示 -->
      <el-form-item v-if="locationPath" label="位置">
        <el-input v-model="locationPath" disabled placeholder="当前位置" class="w-100%" />
      </el-form-item>
      
      <!-- 挂载层级选择 -->
      <el-form-item v-if="!isDefaultParentType" label="挂载层级" prop="parentType">
        <el-select v-model="formData.parentType" placeholder="请选择挂载层级" class="w-100%" @change="handleParentTypeChange">
          <el-option label="楼栋" value="BUILDING" />
          <el-option label="单元" value="UNIT" />
          <el-option label="房间" value="ROOM" />
        </el-select>
      </el-form-item>
      
      <!-- 挂载节点选择（根据parentType动态显示） -->
      <el-form-item :label="parentTypeLabel" prop="parentId">
        <!-- 楼栋选择 -->
        <el-select v-if="formData.parentType === 'BUILDING'" v-model="formData.parentId" placeholder="请选择楼栋" class="w-100%" filterable>
          <el-option v-for="item in buildingList" :key="item.id" :label="item.fullPath || item.name" :value="item.id as number" />
        </el-select>
        
        <!-- 单元选择 -->
        <el-select v-else-if="formData.parentType === 'UNIT'" v-model="formData.parentId" placeholder="请选择单元" class="w-100%" filterable>
          <el-option v-for="item in unitList" :key="item.id" :label="item.fullPath || item.name" :value="item.id as number" />
        </el-select>
        
        <!-- 房间选择 -->
        <el-select v-else-if="formData.parentType === 'ROOM'" v-model="formData.parentId" placeholder="请选择房间" class="w-100%" filterable>
          <el-option v-for="item in filteredRoomList" :key="item.id" :label="item.fullPath || item.roomNo" :value="item.id as number" />
        </el-select>
        
        <!-- 默认空选择 -->
        <el-select v-else v-model="formData.parentId" placeholder="请先选择挂载层级" class="w-100%" disabled />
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
      <!-- 状态字段：新增时隐藏，默认为"空闲"；编辑时显示 -->
      <el-form-item v-if="formData.id" label="状态" prop="status">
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

// 扩展楼栋类型
interface BuildingWithFullPath extends BuildingVO {
  fullPath?: string
}

// 扩展单元类型
interface UnitWithFullPath extends UnitVO {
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

// 是否使用默认层级（隐藏层级选择）
const isDefaultParentType = ref(false)

// 表单数据
const formData = ref<any>({
  parentType: 'ROOM',  // 默认房间层级
  parentId: undefined,
  roomId: undefined,   // 保留roomId用于兼容
  bedNo: '',
  positions: [BED_POSITION.DEFAULT],
  position: BED_POSITION.DEFAULT,
  status: BED_STATUS.VACANT
})

const formRules = {
  parentType: [{ required: true, message: '请选择挂载层级', trigger: 'change' }],
  parentId: [{ required: true, message: '请选择挂载节点', trigger: 'change' }],
  bedNo: [{ required: true, message: '请输入床位名称', trigger: 'blur' }],
  positions: [{ required: true, message: '请选择铺位类型', trigger: 'change', type: 'array' as const }]
}

// 根据parentType获取标签
const parentTypeLabel = computed(() => {
  switch (formData.value.parentType) {
    case 'BUILDING': return '所属楼栋'
    case 'UNIT': return '所属单元'
    case 'ROOM': return '所属房间'
    default: return '挂载节点'
  }
})

// 下拉列表数据
const buildingList = ref<BuildingWithFullPath[]>([])
const unitList = ref<UnitWithFullPath[]>([])
const roomList = ref<RoomWithFullPath[]>([])
const unitMap = ref<Map<number, UnitVO>>(new Map())
const buildingMap = ref<Map<number, BuildingVO>>(new Map())
const roomTypeMap = ref<Map<number, RoomTypeVO>>(new Map())

// 过滤后的房间列表（根据当前位置过滤）
const filteredRoomList = computed(() => {
  if (!locationPath.value) {
    return roomList.value
  }
  
  return roomList.value.filter(room => {
    if (!room.fullPath) return false
    const roomPathParts = room.fullPath.split('/')
    const locationPathParts = locationPath.value.split('/')
    
    if (roomPathParts.length < locationPathParts.length) return false
    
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
  const hasOther = values.some(v => v !== BED_POSITION.DEFAULT)
  if (hasOther && values.includes(BED_POSITION.DEFAULT)) {
    formData.value.positions = values.filter(v => v !== BED_POSITION.DEFAULT)
  }
  if (values.length === 0) {
    formData.value.positions = [BED_POSITION.DEFAULT]
  }
}

// 挂载层级变化时清空parentId
const handleParentTypeChange = () => {
  formData.value.parentId = undefined
}

const open = (type: string, id?: number, defaultParentType?: string) => {
  visible.value = true
  loadAllData()
  if (type === 'create') {
    title.value = '新增床位'
    resetForm()
    
    // 如果传入了默认层级，设置并隐藏层级选择
    if (defaultParentType) {
      isDefaultParentType.value = true
      formData.value.parentType = defaultParentType
    } else {
      isDefaultParentType.value = false
    }
  } else {
    title.value = '编辑床位'
    isDefaultParentType.value = false
    loadData(id!)
  }
}

const loadAllData = async () => {
  // 加载所有层级数据
  const [roomsData, unitsData, buildingsData, roomTypesData] = await Promise.all([
    RoomApi.getPage({ pageNo: 1, pageSize: 200 }),
    UnitApi.getPage({ pageNo: 1, pageSize: 200 }),
    BuildingApi.getPage({ pageNo: 1, pageSize: 200 }),
    RoomTypeApi.getPage({ pageNo: 1, pageSize: 200 })
  ])
  
  // 构建映射表
  unitMap.value = new Map(unitsData.list.map((u: UnitVO) => [u.id!, u]))
  buildingMap.value = new Map(buildingsData.list.map((b: BuildingVO) => [b.id!, b]))
  roomTypeMap.value = new Map(roomTypesData.list.map((r: RoomTypeVO) => [r.id!, r]))
  
  // 处理房间列表
  roomList.value = roomsData.list.map((room: RoomVO) => {
    const unit = room.unitId ? unitMap.value.get(room.unitId) : undefined
    const building = unit?.buildingId ? buildingMap.value.get(unit.buildingId) : undefined
    const roomType = building?.roomTypeId ? roomTypeMap.value.get(building.roomTypeId) : undefined
    
    const pathParts: string[] = []
    if (roomType) pathParts.push(roomType.name)
    if (building) pathParts.push(building.name)
    if (unit) pathParts.push(unit.name)
    pathParts.push(room.roomNo)
    
    return { ...room, fullPath: pathParts.join('/') }
  })
  
  // 处理楼栋列表
  buildingList.value = buildingsData.list.map((b: BuildingVO) => {
    const building = b as BuildingWithFullPath
    const roomType = building.roomTypeId ? roomTypeMap.value.get(building.roomTypeId) : undefined
    const pathParts: string[] = []
    if (roomType) pathParts.push(roomType.name)
    pathParts.push(building.name)
    return { ...building, fullPath: pathParts.join('/') }
  })
  
  // 处理单元列表
  unitList.value = unitsData.list.map((u: UnitVO) => {
    const unit = u as UnitWithFullPath
    const building = unit.buildingId ? buildingMap.value.get(unit.buildingId) : undefined
    const roomType = building?.roomTypeId ? roomTypeMap.value.get(building.roomTypeId) : undefined
    
    const pathParts: string[] = []
    if (roomType) pathParts.push(roomType.name)
    if (building) pathParts.push(building.name)
    pathParts.push(unit.name)
    
    return { ...unit, fullPath: pathParts.join('/') }
  })
}

const resetForm = () => {
  formData.value = {
    parentType: 'ROOM',
    parentId: undefined,
    roomId: undefined,
    bedNo: '',
    positions: [BED_POSITION.DEFAULT],
    position: BED_POSITION.DEFAULT,
    status: BED_STATUS.VACANT
  }
  locationPath.value = ''
  isDefaultParentType.value = false
  formRef.value?.resetFields()
}

const loadData = async (id: number) => {
  const data = await BedApi.get(id)
  formData.value = {
    ...data,
    parentType: data.parentType || 'ROOM',
    parentId: data.parentId,
    roomId: data.roomId,
    positions: data.position ? [String(data.position)] : [BED_POSITION.DEFAULT]
  }
}

const handleSubmit = async () => {
  await formRef.value.validate()
  
  // 根据parentType设置roomId（用于兼容）
  if (formData.value.parentType === 'ROOM') {
    formData.value.roomId = formData.value.parentId
  } else {
    // 非房间层级时，roomId设为null
    formData.value.roomId = null
  }
  
  if (formData.value.id) {
    // 编辑模式：更新单个铺位
    await BedApi.update({
      id: formData.value.id,
      roomId: formData.value.roomId,
      parentType: formData.value.parentType,
      parentId: formData.value.parentId,
      bedNo: formData.value.bedNo,
      position: formData.value.position,
      status: formData.value.status
    })
    ElMessage.success('更新成功')
  } else {
    // 新增模式：批量创建铺位
    const positions = formData.value.positions.map((p: string) => p)
    
    const createPromises = positions.map((position: string) => {
      return BedApi.create({
        roomId: formData.value.roomId,
        parentType: formData.value.parentType,
        parentId: formData.value.parentId,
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
  formData.value.parentId = roomId
  formData.value.parentType = 'ROOM'
  formData.value.roomId = roomId
}

const setParentId = (parentId: number, parentType: string) => {
  formData.value.parentId = parentId
  formData.value.parentType = parentType
  if (parentType === 'ROOM') {
    formData.value.roomId = parentId
  }
}

// 设置位置路径（用于过滤房间列表）
const setLocationPath = (path: string) => {
  locationPath.value = path
}

defineExpose({ open, setRoomId, setParentId, setLocationPath, isDefaultParentType })
</script>
