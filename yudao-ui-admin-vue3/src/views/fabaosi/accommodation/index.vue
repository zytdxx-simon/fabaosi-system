<template>
  <div class="accommodation-container">
    <!-- 左侧树形导航 -->
    <div class="left-panel">
      <el-card shadow="never" class="tree-card">
        <template #header>
          <div class="card-header">
            <span>层级导航</span>
            <div class="header-actions">
              <el-button type="primary" size="small" @click="handleAddRoomType">
                <Icon icon="ep:plus" /> 新增类型
              </el-button>
              <el-button type="info" size="small" @click="handleRefreshTree">
                <Icon icon="ep:refresh" /> 刷新
              </el-button>
            </div>
          </div>
        </template>
        <el-tree
          v-loading="treeLoading"
          :data="treeData"
          :props="treeProps"
          node-key="id"
          default-expand-all
          highlight-current
          @node-click="handleNodeClick"
        >
          <template #default="{ node, data }">
            <div class="tree-node-wrapper">
              <span class="tree-node">
                <Icon :icon="data.icon" class="mr-5px" />
                <span>{{ node.label }}</span>
                <el-tag v-if="data.status !== undefined" size="small" :type="data.status === 0 ? 'success' : 'info'" class="ml-5px">
                  {{ data.status === 0 ? '启用' : '停用' }}
                </el-tag>
              </span>
              <div class="tree-node-actions">
                <el-button v-if="data.type === 'roomType'" type="primary" link size="small" @click.stop="handleAddBuilding(data)">
                  <Icon icon="ep:plus" />
                </el-button>
                <el-button v-if="data.type === 'building'" type="primary" link size="small" @click.stop="handleAddUnit(data)">
                  <Icon icon="ep:plus" />
                </el-button>
                <el-button v-if="data.type === 'unit'" type="primary" link size="small" @click.stop="handleAddRoom(data)">
                  <Icon icon="ep:plus" />
                </el-button>
                <el-button v-if="data.type === 'room'" type="primary" link size="small" @click.stop="handleAddBed(data)">
                  <Icon icon="ep:plus" />
                </el-button>
                <el-button type="warning" link size="small" @click.stop="handleEdit(data)">
                  <Icon icon="ep:edit" />
                </el-button>
                <el-button type="danger" link size="small" @click.stop="handleDelete(data)">
                  <Icon icon="ep:delete" />
                </el-button>
              </div>
            </div>
          </template>
        </el-tree>
      </el-card>
    </div>

    <!-- 右侧床位视图 -->
    <div class="right-panel">
      <el-card shadow="never">
        <template #header>
          <div class="card-header">
            <span>{{ currentTitle }}</span>
            <div class="header-actions">
              <el-button v-if="currentNode && currentNode.type === 'room'" type="primary" size="small" @click="openAddBed">
                <Icon icon="ep:plus" /> 新增床位
              </el-button>
            </div>
          </div>
        </template>

        <!-- 未选择节点提示 -->
        <el-empty v-if="!currentNode" description="请从左侧选择房间或床位" />

        <!-- 房间床位网格 -->
        <div v-else-if="currentNode.type === 'room'" class="bed-grid">
          <el-row :gutter="20">
            <el-col v-for="bedGroup in groupedBedList" :key="bedGroup.bedNo" :xs="12" :sm="8" :md="6" :lg="6" :xl="4">
              <el-card
                shadow="hover"
                class="bed-card"
                :class="{ 
                  'bed-fully-occupied': bedGroup.isFullyOccupied,
                  'bed-partial-occupied': bedGroup.hasOccupied && !bedGroup.isFullyOccupied
                }"
              >
                <!-- 删除按钮 -->
                <div class="bed-delete-btn" @click.stop="handleDeleteBedGroup(bedGroup)">
                  <Icon icon="ep:delete" :size="18" />
                </div>
                
                <div class="bed-card-content" @click="handleBedGroupClick(bedGroup)">
                  <!-- 床位头部 -->
                  <div class="bed-header">
                    <div class="bed-title">
                      <div class="bed-no">{{ bedGroup.bedNo }}</div>
                      <div class="bed-subtitle">{{ bedGroup.beds.length }}个铺位</div>
                    </div>
                  </div>
                  
                  <!-- 铺位列表 -->
                  <div class="bed-positions">
                    <div v-for="bed in bedGroup.beds" :key="bed.id" class="bed-position-item" :class="`position-${bed.position}`">
                      <div class="position-info">
                        <span class="position-label">
                          {{ getPositionLabel(bed.position) }}
                        </span>
                      </div>
                      <div class="position-status">
                        <span v-if="bed.status === 0" class="status-text status-available">空闲</span>
                        <span v-else-if="bed.status === 1" class="status-text status-occupied">{{ bed.currentResidentName || '占用' }}</span>
                        <span v-else class="status-text status-disabled">停用</span>
                      </div>
                    </div>
                  </div>

                  <!-- 快捷操作 -->
                  <div class="bed-actions" v-if="!bedGroup.isFullyOccupied">
                    <el-button 
                      type="primary" 
                      size="small" 
                      round
                      @click.stop="handleQuickCheckIn(bedGroup)"
                    >
                      <Icon icon="ep:plus" /> 入住
                    </el-button>
                  </div>
                </div>
              </el-card>
            </el-col>
          </el-row>
          <el-empty v-if="groupedBedList.length === 0" description="该房间暂无床位" />
        </div>
      </el-card>
    </div>
  </div>

  <!-- 入住弹窗 -->
  <el-dialog v-model="checkInVisible" title="办理入住" width="500px" :close-on-click-modal="false">
    <el-form ref="checkInFormRef" :model="checkInForm" label-width="100px">
      <el-form-item label="床位" required>
        <el-input v-model="checkInForm.bedDesc" disabled />
      </el-form-item>
      <el-form-item label="住宿人员" prop="residentId" required>
        <el-select v-model="checkInForm.residentId" filterable placeholder="请选择住宿人员" class="w-100%">
          <el-option v-for="resident in residentList" :key="resident.id" :label="resident.name" :value="Number(resident.id)" />
        </el-select>
      </el-form-item>
      <el-form-item label="入住时间" prop="checkInTime">
        <el-date-picker v-model="checkInForm.checkInTime" type="datetime" placeholder="选择入住时间" value-format="YYYY-MM-DD HH:mm:ss" class="w-100%" />
      </el-form-item>
      <el-form-item label="备注" prop="remark">
        <el-input v-model="checkInForm.remark" type="textarea" :rows="3" placeholder="请输入备注" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="checkInVisible = false">取消</el-button>
      <el-button type="primary" @click="handleCheckIn">确定</el-button>
    </template>
  </el-dialog>

  <!-- 退房弹窗 -->
  <el-dialog v-model="checkOutVisible" title="办理退房" width="500px" :close-on-click-modal="false">
    <el-form ref="checkOutFormRef" :model="checkOutForm" label-width="100px">
      <el-form-item label="床位" required>
        <el-input v-model="checkOutForm.bedDesc" disabled />
      </el-form-item>
      <el-form-item label="当前住户">
        <el-input v-model="checkOutForm.residentName" disabled />
      </el-form-item>
      <el-form-item label="退房时间" prop="checkOutTime">
        <el-date-picker v-model="checkOutForm.checkOutTime" type="datetime" placeholder="选择退房时间" value-format="YYYY-MM-DD HH:mm:ss" class="w-100%" />
      </el-form-item>
      <el-form-item label="备注" prop="remark">
        <el-input v-model="checkOutForm.remark" type="textarea" :rows="3" placeholder="请输入备注" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="checkOutVisible = false">取消</el-button>
      <el-button type="primary" @click="handleCheckOut">确定</el-button>
    </template>
  </el-dialog>

  <!-- 管理床位弹窗 -->
  <el-dialog v-model="manageBedsVisible" :title="`管理床位 - ${currentRoomInfo}`" width="800px" :close-on-click-modal="false">
    <div class="manage-beds-container">
      <div class="toolbar">
        <el-button type="primary" size="small" @click="handleAddBedInManage">
          <Icon icon="ep:plus" /> 新增床位
        </el-button>
      </div>
      <el-table v-loading="bedsLoading" :data="manageBedList" border>
        <el-table-column label="床位编号" prop="bedNo" width="150" />
        <el-table-column label="铺位类型" width="120">
          <template #default="{ row }">
            {{ getDictLabel(DICT_TYPE.FABAOSI_BED_POSITION, row.position) }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 0 ? 'success' : row.status === 1 ? 'warning' : 'info'" size="small">
              {{ row.status === 0 ? '空闲' : row.status === 1 ? '在住' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="当前住户" prop="currentResidentName" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" :disabled="row.status === 1" @click="handleEditBedInManage(row)">
              <Icon icon="ep:edit" /> 编辑
            </el-button>
            <el-button type="danger" link size="small" :disabled="row.status === 1" @click="handleDeleteBedInManage(row)">
              <Icon icon="ep:delete" /> 删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="manageBedList.length === 0 && !bedsLoading" description="该房间暂无床位" />
    </div>
  </el-dialog>

  <!-- 各类表单弹窗 -->
  <RoomTypeForm ref="roomTypeFormRef" @success="handleRefreshTree" />
  <BuildingForm ref="buildingFormRef" @success="handleRefreshTree" />
  <UnitForm ref="unitFormRef" @success="handleRefreshTree" />
  <RoomForm ref="roomFormRef" @success="handleRefreshTree" />
  <BedForm ref="bedFormRef" @success="handleRefreshTree" @refresh-beds="handleRefreshBeds" />
</template>

<script lang="ts" setup>
import { DICT_TYPE, getDictLabel } from '@/utils/dict'
import { RoomTypeApi, RoomTypeVO } from '@/api/fabaosi/accommodation/roomtype'
import { BuildingApi, BuildingVO } from '@/api/fabaosi/accommodation/building'
import { UnitApi, UnitVO } from '@/api/fabaosi/accommodation/unit'
import { RoomApi, RoomVO } from '@/api/fabaosi/accommodation/room'
import { BedApi, BedVO } from '@/api/fabaosi/accommodation/bed'
import { ResidentApi, ResidentVO } from '@/api/fabaosi/accommodation/resident'
import { ElMessage, ElMessageBox } from 'element-plus'
import RoomTypeForm from './RoomTypeForm.vue'
import BuildingForm from './BuildingForm.vue'
import UnitForm from './UnitForm.vue'
import RoomForm from './RoomForm.vue'
import BedForm from './BedForm.vue'

defineOptions({ name: 'FabaosiAccommodation' })

const message = useMessage()

// 树形数据
const treeLoading = ref(false)
const treeData = ref<any[]>([])
const treeProps = {
  children: 'children',
  label: 'label'
}

// 当前选中节点
const currentNode = ref<any>(null)
const currentTitle = ref('床位视图')

// 床位列表
const bedList = ref<BedVO[]>([])
const currentBed = ref<BedVO | null>(null)
const currentBedStatus = ref<number>(0)

// 床位分组（按床号分组）
const groupedBedList = computed(() => {
  const groups: Record<string, { bedNo: string; beds: BedVO[]; isFullyOccupied: boolean; hasOccupied: boolean }> = {}
  
  bedList.value.forEach(bed => {
    if (!groups[bed.bedNo!]) {
      groups[bed.bedNo!] = {
        bedNo: bed.bedNo!,
        beds: [],
        isFullyOccupied: false,
        hasOccupied: false
      }
    }
    groups[bed.bedNo!].beds.push(bed)
  })
  
  // 按床号排序
  const sortedGroups = Object.values(groups).sort((a, b) => {
    const numA = parseInt(a.bedNo) || 0
    const numB = parseInt(b.bedNo) || 0
    return numA - numB
  })
  
  // 每个床位组内的铺位按position降序排列（上铺在上，下铺在下）
  sortedGroups.forEach(group => {
    group.beds.sort((a, b) => {
      const posA = Number(a.position) || 0
      const posB = Number(b.position) || 0
      return posB - posA // 降序：3(上铺) > 2(中铺) > 1(下铺)
    })
  })
  
  // 判断占用状态
  sortedGroups.forEach(group => {
    group.isFullyOccupied = group.beds.every(bed => bed.status === 1)
    group.hasOccupied = group.beds.some(bed => bed.status === 1)
  })
  
  return sortedGroups
})

// 表单ref
const roomTypeFormRef = ref()
const buildingFormRef = ref()
const unitFormRef = ref()
const roomFormRef = ref()
const bedFormRef = ref()

// 管理床位相关
const manageBedsVisible = ref(false)
const manageBedList = ref<BedVO[]>([])
const bedsLoading = ref(false)
const currentRoomInfo = ref('')
const currentRoomId = ref<number>(0)

// 加载树形数据
const loadTree = async () => {
  treeLoading.value = true
  try {
    const roomTypes = await RoomTypeApi.getPage({ pageNo: 1, pageSize: 200 })
    treeData.value = await buildTree(roomTypes.list)
  } finally {
    treeLoading.value = false
  }
}

// 构建树形结构（只显示到房间级别）
const buildTree = async (roomTypes: RoomTypeVO[]) => {
  const nodes: any[] = []
  for (const rt of roomTypes) {
    const node: any = {
      id: `rt_${rt.id}`,
      type: 'roomType',
      label: rt.name,
      icon: 'ep:office-building',
      status: rt.status,
      data: rt,
      children: []
    }

    // 加载楼栋
    const buildings = await BuildingApi.getPage({ pageNo: 1, pageSize: 200, roomTypeId: rt.id })
    for (const b of buildings.list) {
      const bNode: any = {
        id: `b_${b.id}`,
        type: 'building',
        label: b.name,
        icon: 'ep:house',
        status: b.status,
        data: b,
        children: []
      }

      // 加载单元
      const units = await UnitApi.getPage({ pageNo: 1, pageSize: 200, buildingId: b.id })
      for (const u of units.list) {
        const uNode: any = {
          id: `u_${u.id}`,
          type: 'unit',
          label: u.name,
          icon: 'ep:menu',
          status: u.status,
          data: u,
          children: []
        }

        // 加载房间（不再加载床位）
        const rooms = await RoomApi.getPage({ pageNo: 1, pageSize: 200, unitId: u.id })
        for (const r of rooms.list) {
          const rNode: any = {
            id: `r_${r.id}`,
            type: 'room',
            label: r.roomNo,
            icon: 'ep:door',
            status: r.status,
            data: r,
            children: []
            // 不再加载床位子节点
          }

          uNode.children.push(rNode)
        }

        bNode.children.push(uNode)
      }

      node.children.push(bNode)
    }

    nodes.push(node)
  }
  return nodes
}

// 点击树节点
const handleNodeClick = async (data: any) => {
  currentNode.value = data

  if (data.type === 'room') {
    currentTitle.value = `房间 ${data.data.roomNo} - 床位视图`
    const beds = await BedApi.getPage({ pageNo: 1, pageSize: 200, roomId: data.data.id })
    bedList.value = beds.list
  } else {
    currentTitle.value = data.label
    bedList.value = []
    currentBed.value = null
  }
}

// 点击床位卡片（床位组）
const handleBedGroupClick = (bedGroup: any) => {
  // 点击床位组时，显示该组的第一个床位详情
  if (bedGroup.beds && bedGroup.beds.length > 0) {
    handleBedClick(bedGroup.beds[0])
  }
}

// 获取铺位图标
const getPositionIcon = (position: number | undefined) => {
  if (position === 1) return 'ep:bottom-left' // 下铺
  if (position === 2) return 'ep:menu' // 中铺
  if (position === 3) return 'ep:top-left' // 上铺
  return 'ep:avatar'
}

// 获取铺位标签
const getPositionLabel = (position: number | string | undefined) => {
  const pos = Number(position)
  if (pos === 1) return '下铺'
  if (pos === 2) return '中铺'
  if (pos === 3) return '上铺'
  return '床位'
}

// 获取状态类型
const getStatusType = (status: number | undefined) => {
  if (status === 0) return 'success' // 空闲
  if (status === 1) return 'warning' // 占用
  return 'info' // 停用
}

// 获取状态文本
const getStatusText = (bed: BedVO, status: number | undefined) => {
  if (status === 0) return '空闲'
  if (status === 1) return bed.currentResidentName || '占用'
  return '停用'
}

// 快捷入住
const handleQuickCheckIn = (bedGroup: any) => {
  // 找到第一个空闲的铺位
  const availableBed = bedGroup.beds.find((bed: BedVO) => bed.status === 0)
  if (availableBed) {
    handleBedClick(availableBed)
    // 这里可以打开入住弹窗
    setTimeout(() => {
      openCheckIn()
    }, 100)
  }
}

// 删除床位组（整个床位）
const handleDeleteBedGroup = async (bedGroup: any) => {
  // 检查是否所有铺位都空闲
  const hasOccupied = bedGroup.beds.some((bed: BedVO) => bed.status === 1)
  
  if (hasOccupied) {
    ElMessage.warning('该床位有铺位已入住，无法删除')
    return
  }
  
  try {
    await ElMessageBox.confirm(
      `确认删除"${bedGroup.bedNo}"的所有铺位吗？`,
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    // 批量删除所有铺位
    const bedIds = bedGroup.beds.map((bed: BedVO) => bed.id).filter((id: any) => id)
    if (bedIds.length > 0) {
      await BedApi.deleteList(bedIds)
    }
    
    ElMessage.success('删除成功')
    // 刷新床位列表
    await refreshCurrentRoomBeds()
  } catch (e) {
    // 用户取消或错误处理
  }
}

// 刷新当前房间的床位列表
const refreshCurrentRoomBeds = async () => {
  if (currentNode.value && currentNode.value.type === 'room') {
    const beds = await BedApi.getPage({ 
      pageNo: 1, 
      pageSize: 200, 
      roomId: currentNode.value.data.id 
    })
    bedList.value = beds.list
  }
}

// 点击床位卡片
const handleBedClick = async (bed: BedVO) => {
  const bedData = await BedApi.get(bed.id!)
  currentBed.value = bedData
  currentBedStatus.value = bedData.status || 0
  currentNode.value = { type: 'bed', data: bedData }
  currentTitle.value = `床位 ${bed.bedNo} - 详情`
}

// 刷新树
const handleRefreshTree = () => {
  loadTree()
}

// 刷新床位列表（用于新增/编辑床位后）
const handleRefreshBeds = async () => {
  // 如果当前选中的是房间，则刷新床位列表
  if (currentNode.value && currentNode.value.type === 'room') {
    await refreshCurrentRoomBeds()
  }
}

// 新增房间类型
const handleAddRoomType = () => {
  roomTypeFormRef.value?.open('create')
}

// 新增楼栋
const handleAddBuilding = (data: any) => {
  buildingFormRef.value?.open('create')
  // 设置默认的房间类型ID
  setTimeout(() => {
    buildingFormRef.value?.setRoomTypeId(data.data.id)
  }, 100)
}

// 新增单元
const handleAddUnit = (data: any) => {
  unitFormRef.value?.open('create')
  // 设置默认的楼栋ID
  setTimeout(() => {
    unitFormRef.value?.setBuildingId(data.data.id)
  }, 100)
}

// 新增房间
const handleAddRoom = (data: any) => {
  roomFormRef.value?.open('create')
  // 设置默认的单元ID
  setTimeout(() => {
    roomFormRef.value?.setUnitId(data.data.id)
  }, 100)
}

// 新增床位
const handleAddBed = (data: any) => {
  bedFormRef.value?.open('create')
  // 设置默认的房间ID
  setTimeout(() => {
    bedFormRef.value?.setRoomId(data.data.id)
  }, 100)
}

// 编辑
const handleEdit = (data: any) => {
  const type = data.type
  const id = data.data.id
  
  if (type === 'roomType') {
    roomTypeFormRef.value?.open('update', id)
  } else if (type === 'building') {
    buildingFormRef.value?.open('update', id)
  } else if (type === 'unit') {
    unitFormRef.value?.open('update', id)
  } else if (type === 'room') {
    roomFormRef.value?.open('update', id)
  } else if (type === 'bed') {
    bedFormRef.value?.open('update', id)
  }
}

// 删除
const handleDelete = async (data: any) => {
  const type = data.type
  const id = data.data.id
  const name = data.label
  
  try {
    await ElMessageBox.confirm(`确认删除"${name}"吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    if (type === 'roomType') {
      await RoomTypeApi.delete(id)
    } else if (type === 'building') {
      await BuildingApi.delete(id)
    } else if (type === 'unit') {
      await UnitApi.delete(id)
    } else if (type === 'room') {
      await RoomApi.delete(id)
    } else if (type === 'bed') {
      await BedApi.delete(id)
    }
    
    ElMessage.success('删除成功')
    await handleRefreshTree()
  } catch (e) {
    // 用户取消或错误处理
  }
}

// 管理床位
const openManageBeds = async () => {
  if (!currentNode.value || currentNode.value.type !== 'room') {
    ElMessage.warning('请先选择一个房间')
    return
  }
  
  currentRoomId.value = currentNode.value.data.id
  currentRoomInfo.value = currentNode.value.data.roomNo
  manageBedsVisible.value = true
  
  await loadManageBeds()
}

// 新增床位
const openAddBed = () => {
  if (!currentNode.value || currentNode.value.type !== 'room') {
    ElMessage.warning('请先选择一个房间')
    return
  }
  
  bedFormRef.value?.open('create')
  // 设置默认的房间ID
  setTimeout(() => {
    bedFormRef.value?.setRoomId(currentNode.value.data.id)
  }, 100)
}

const loadManageBeds = async () => {
  bedsLoading.value = true
  try {
    const data = await BedApi.getPage({ pageNo: 1, pageSize: 200, roomId: currentRoomId.value })
    manageBedList.value = data.list
  } finally {
    bedsLoading.value = false
  }
}

const handleAddBedInManage = () => {
  bedFormRef.value?.open('create')
  // 设置默认的房间ID
  setTimeout(() => {
    bedFormRef.value?.setRoomId(currentRoomId.value)
  }, 100)
  // 表单提交成功后刷新床位列表
  // 需要在BedForm的success事件中处理
}

const handleEditBedInManage = (row: BedVO) => {
  bedFormRef.value?.open('update', row.id)
}

const handleDeleteBedInManage = async (row: BedVO) => {
  try {
    await ElMessageBox.confirm(`确认删除床位"${row.bedNo}"吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await BedApi.delete(row.id!)
    ElMessage.success('删除成功')
    await loadManageBeds()
    await handleRefreshTree()
  } catch (e) {
    // 用户取消或错误处理
  }
}

// 入住
const checkInVisible = ref(false)
const checkInFormRef = ref()
const checkInForm = reactive({
  bedId: 0,
  bedDesc: '',
  residentId: undefined as number | undefined,
  checkInTime: '',
  remark: ''
})
const residentList = ref<ResidentVO[]>([])

const openCheckIn = async () => {
  checkInForm.bedId = currentBed.value!.id!
  checkInForm.bedDesc = `${currentBed.value!.bedNo} - ${getDictLabel(DICT_TYPE.FABAOSI_BED_POSITION, currentBed.value!.position)}`
  checkInForm.residentId = undefined
  checkInForm.checkInTime = ''
  checkInForm.remark = ''

  // 加载未入住人员
  const residents = await ResidentApi.getPage({ pageNo: 1, pageSize: 200 })
  residentList.value = residents.list.filter(r => !r.currentBedId)

  checkInVisible.value = true
}

const handleCheckIn = async () => {
  if (!checkInForm.residentId) {
    ElMessage.warning('请选择住宿人员')
    return
  }
  try {
    await BedApi.checkIn(checkInForm.bedId, checkInForm.residentId, checkInForm.checkInTime || undefined, checkInForm.remark)
    ElMessage.success('入住成功')
    checkInVisible.value = false
    await handleRefreshTree()
  } catch (e) {
    // 错误已由拦截器处理
  }
}

// 退房
const checkOutVisible = ref(false)
const checkOutFormRef = ref()
const checkOutForm = reactive({
  bedId: 0,
  bedDesc: '',
  residentName: '',
  checkOutTime: '',
  remark: ''
})

const openCheckOut = () => {
  checkOutForm.bedId = currentBed.value!.id!
  checkOutForm.bedDesc = `${currentBed.value!.bedNo} - ${getDictLabel(DICT_TYPE.FABAOSI_BED_POSITION, currentBed.value!.position)}`
  checkOutForm.residentName = currentBed.value!.currentResidentName || ''
  checkOutForm.checkOutTime = ''
  checkOutForm.remark = ''
  checkOutVisible.value = true
}

const handleCheckOut = async () => {
  try {
    await message.confirm('确认办理退房？')
    await BedApi.checkOut(checkOutForm.bedId, checkOutForm.checkOutTime || undefined, checkOutForm.remark)
    ElMessage.success('退房成功')
    checkOutVisible.value = false
    await handleRefreshTree()
  } catch (e) {
    // 错误已由拦截器处理
  }
}

onMounted(() => {
  loadTree()
})
</script>

<style scoped lang="scss">
.accommodation-container {
  display: flex;
  gap: 16px;
  height: calc(100vh - 120px);

  .left-panel {
    width: 320px;
    flex-shrink: 0;
    overflow-y: auto;

    .tree-card {
      height: 100%;

      .card-header {
        display: flex;
        justify-content: space-between;
        align-items: center;

        .header-actions {
          display: flex;
          gap: 8px;
        }
      }

      .tree-node-wrapper {
        display: flex;
        justify-content: space-between;
        align-items: center;
        width: 100%;
        padding-right: 8px;

        &:hover {
          .tree-node-actions {
            opacity: 1;
          }
        }
      }

      .tree-node {
        display: flex;
        align-items: center;
        flex: 1;
      }

      .tree-node-actions {
        display: flex;
        gap: 4px;
        opacity: 0;
        transition: opacity 0.2s;
      }
    }
  }

  .right-panel {
    flex: 1;
    overflow-y: auto;

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;

      .header-actions {
        display: flex;
        gap: 8px;
      }
    }

    .bed-grid {
      .bed-card {
        margin-bottom: 20px;
        cursor: pointer;
        transition: all 0.3s ease;
        border: 2px solid #e4e7ed;
        border-radius: 8px;
        min-height: 180px;
        position: relative;
        
        &:hover {
          transform: translateY(-6px);
          box-shadow: 0 6px 16px rgba(0, 0, 0, 0.12);
        }

        &.bed-fully-occupied {
          border-color: #e6a23c;
          background: linear-gradient(135deg, #fdf6ec 0%, #fef0d7 100%);
        }

        &.bed-partial-occupied {
          border-color: #67c23a;
          background: linear-gradient(135deg, #f0f9eb 0%, #e1f3d8 100%);
        }

        .bed-delete-btn {
          position: absolute;
          top: 12px;
          right: 12px;
          width: 28px;
          height: 28px;
          border-radius: 50%;
          background: #fff;
          border: 1px solid #e4e7ed;
          display: flex;
          align-items: center;
          justify-content: center;
          cursor: pointer;
          opacity: 1;
          transition: all 0.3s ease;
          color: #909399;
          z-index: 10;
          
          &:hover {
            background: #fef0f0;
            border-color: #f56c6c;
            color: #f56c6c;
          }
        }

        .bed-card-content {
          padding: 4px 0;
        }

        .bed-header {
          text-align: center;
          margin-bottom: 16px;
          padding-bottom: 12px;
          border-bottom: 1px solid #ebeef5;

          .bed-title {
            .bed-no {
              font-size: 22px;
              font-weight: bold;
              color: #303133;
              margin-bottom: 6px;
              letter-spacing: 2px;
            }

            .bed-subtitle {
              font-size: 13px;
              color: #909399;
            }
          }
        }

        .bed-positions {
          .bed-position-item {
            display: flex;
            justify-content: space-between;
            align-items: center;
            padding: 12px 16px;
            margin-bottom: 10px;
            background: #f5f7fa;
            border-radius: 6px;
            transition: all 0.2s;

            &:hover {
              background: #ecf5ff;
            }

            &.position-1 {
              // 下铺
              .position-label {
                color: #409eff;
              }
            }

            &.position-2 {
              // 中铺
              .position-label {
                color: #67c23a;
              }
            }

            &.position-3 {
              // 上铺
              .position-label {
                color: #e6a23c;
              }
            }

            .position-info {
              flex: 1;
              display: flex;
              align-items: center;
              justify-content: flex-start;
              min-width: 60px;

              .position-label {
                font-size: 14px;
                font-weight: 500;
                color: #303133 !important;
                white-space: nowrap;
                min-width: 40px;
              }
            }

            .position-status {
              .status-text {
                font-size: 14px;
                font-weight: 500;
                white-space: nowrap;
              }

              .status-available {
                color: #67c23a; // 绿色 - 空闲
              }

              .status-occupied {
                color: #409eff; // 蓝色 - 已入住（显示姓名）
                font-weight: 600;
              }

              .status-disabled {
                color: #909399; // 灰色 - 停用
              }
            }
          }
        }

        .bed-actions {
          margin-top: 12px;
          padding-top: 12px;
          border-top: 1px solid #ebeef5;
          display: flex;
          justify-content: center;

          .el-button {
            width: 100%;
          }
        }
      }
    }

    .bed-detail {
      padding: 20px;
    }
  }
}

.manage-beds-container {
  .toolbar {
    margin-bottom: 16px;
  }
}
</style>
