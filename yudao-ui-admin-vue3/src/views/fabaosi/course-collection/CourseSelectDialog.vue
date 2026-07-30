<template>
  <Dialog v-model="dialogVisible" title="选择课程" width="900px">
    <div class="course-select-dialog">
      <!-- 搜索与筛选 -->
      <div class="filter-section">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索课程标题"
          clearable
          class="!w-240px"
          @keyup.enter="handleSearch"
          @clear="handleSearch"
        >
          <template #prefix>
            <Icon icon="ep:search" />
          </template>
        </el-input>
        <!-- 仅当未锁定学修班时显示Tab筛选 -->
        <div v-if="!lockedTrainingId" class="training-tabs">
          <span
            v-for="tab in trainingList"
            :key="tab.id"
            class="training-tab"
            :class="{ active: selectedTrainingId === tab.id }"
            @click="tab.id && selectTraining(tab.id)"
          >
            {{ tab.title }}
          </span>
        </div>
        <!-- 锁定学修班时显示提示 -->
        <div v-else class="locked-training-tip">
          <Icon icon="ep:school" />
          <span>当前学修班：{{ lockedTrainingName }}</span>
        </div>
      </div>

      <!-- 课程列表 -->
      <el-table
        ref="tableRef"
        v-loading="tableLoading"
        :data="courseList"
        :row-key="(row: any) => row.id"
        @selection-change="handleSelectionChange"
        border
        height="400"
      >
        <el-table-column type="selection" width="50" reserve-selection />
        <el-table-column label="封面" width="80" align="center">
          <template #default="scope">
            <el-image
              v-if="scope.row.coverImage"
              :src="scope.row.coverImage"
              style="width: 40px; height: 40px"
              fit="cover"
            />
            <span v-else class="text-gray-400">-</span>
          </template>
        </el-table-column>
        <el-table-column label="课程标题" prop="title" min-width="200" show-overflow-tooltip />
        <el-table-column label="所属学修" prop="trainingName" width="120" show-overflow-tooltip>
          <template #default="scope">
            <span>{{ scope.row.trainingName || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="课程类型" prop="courseType" width="90" align="center">
          <template #default="scope">
            <DictTag :type="DICT_TYPE.FABAOSI_COURSE_TYPE" :value="scope.row.courseType" />
          </template>
        </el-table-column>
      </el-table>
      <Pagination
        v-model:limit="queryParams.pageSize"
        v-model:page="queryParams.pageNo"
        :total="total"
        @pagination="getCourseList"
        :page-sizes="[10, 20, 50]"
      />

      <!-- 已选课程 -->
      <div v-if="tempSelectedIds.length > 0" class="selected-summary">
        <span>已选择 <strong>{{ tempSelectedIds.length }}</strong> 门课程</span>
      </div>
    </div>

    <template #footer>
      <el-button @click="dialogVisible = false">取 消</el-button>
      <el-button type="primary" @click="handleConfirm">确 定</el-button>
    </template>
  </Dialog>
</template>

<script lang="ts" setup>
import { CourseApi, CourseVO } from '@/api/fabaosi/course'
import { TrainingApi, TrainingVO } from '@/api/fabaosi/training'
import { DICT_TYPE } from '@/utils/dict'

defineOptions({ name: 'CourseSelectDialog' })

const emit = defineEmits<{
  (e: 'confirm', courseIds: number[]): void
}>()

const dialogVisible = ref(false)
const tableLoading = ref(false)
const tableRef = ref()
const searchKeyword = ref('')
const trainingList = ref<TrainingVO[]>([])
const selectedTrainingId = ref<number | undefined>(undefined)
const courseList = ref<CourseVO[]>([])
const total = ref(0)
const tempSelectedIds = ref<number[]>([])
// 恢复选中状态期间，忽略 handleSelectionChange（防止 clearSelection 清空 tempSelectedIds）
let isRestoring = false

// 锁定的学修班ID（从外部传入，不可切换）
const lockedTrainingId = ref<number | undefined>(undefined)
const lockedTrainingName = ref('')

const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  title: undefined as string | undefined,
  trainingId: undefined as number | undefined
})

// 初始化已选ID（从外部传入）
const initialSelectedIds = ref<number[]>([])

const open = async (selectedIds: number[] = [], fixedTrainingId?: number) => {
  dialogVisible.value = true
  initialSelectedIds.value = [...selectedIds]
  tempSelectedIds.value = [...selectedIds]
  searchKeyword.value = ''
  queryParams.title = undefined
  queryParams.pageNo = 1

  // 如果传入了固定学修班ID，则锁定该学修班
  if (fixedTrainingId) {
    lockedTrainingId.value = fixedTrainingId
    queryParams.trainingId = fixedTrainingId
    selectedTrainingId.value = fixedTrainingId
    // 查询学修班名称
    try {
      const data = await TrainingApi.getTrainingPage({ pageNo: 1, pageSize: 1 })
      const training = data.list?.find(t => t.id === fixedTrainingId)
      lockedTrainingName.value = training?.title || ''
    } catch {
      lockedTrainingName.value = ''
    }
  } else {
    lockedTrainingId.value = undefined
    lockedTrainingName.value = ''
    queryParams.trainingId = undefined
    selectedTrainingId.value = undefined
    loadTrainingList()
  }

  getCourseList()
  // 等表格渲染后设置初始选中状态
  nextTick(() => {
    nextTick(() => {
      restoreSelection()
    })
  })
}

// 加载学修班列表
const loadTrainingList = async () => {
  try {
    const data = await TrainingApi.getTrainingPage({ pageNo: 1, pageSize: 100, status: 'ENABLE' })
    trainingList.value = data.list || []
  } catch (e) {
    console.error('加载学修班列表失败:', e)
  }
}

// 选择学修班
const selectTraining = (id: number) => {
  if (selectedTrainingId.value === id) {
    selectedTrainingId.value = undefined
    queryParams.trainingId = undefined
  } else {
    selectedTrainingId.value = id
    queryParams.trainingId = id
  }
  queryParams.pageNo = 1
  getCourseList()
}

// 搜索
const handleSearch = () => {
  queryParams.title = searchKeyword.value || undefined
  queryParams.pageNo = 1
  getCourseList()
}

// 加载课程列表
const getCourseList = async () => {
  tableLoading.value = true
  try {
    const data = await CourseApi.getCoursePage(queryParams)
    courseList.value = data.list || []
    total.value = data.total || 0
    // 等表格更新后恢复选中状态
    nextTick(() => {
      restoreSelection()
    })
  } finally {
    tableLoading.value = false
  }
}

// 恢复表格选中状态
const restoreSelection = () => {
  if (!tableRef.value) return
  isRestoring = true
  tableRef.value.clearSelection()
  courseList.value.forEach((row: any) => {
    if (tempSelectedIds.value.includes(row.id)) {
      tableRef.value.toggleRowSelection(row, true)
    }
  })
  isRestoring = false
}

// 表格选择变化
const handleSelectionChange = (rows: CourseVO[]) => {
  if (isRestoring) return // 恢复选中状态期间不处理
  // 获取当前页所有课程ID
  const currentPageIds = courseList.value.map(c => c.id)
  // 保留不在当前页的已选ID
  const otherSelectedIds = tempSelectedIds.value.filter(id => !currentPageIds.includes(id))
  // 加上当前页新选中的ID
  const newSelectedIds = rows.map(r => r.id as number)
  tempSelectedIds.value = [...otherSelectedIds, ...newSelectedIds]
}

// 确认
const handleConfirm = () => {
  emit('confirm', [...tempSelectedIds.value])
  dialogVisible.value = false
}

defineExpose({ open })
</script>

<style scoped lang="scss">
.course-select-dialog {
  .filter-section {
    display: flex;
    align-items: flex-start;
    gap: 16px;
    margin-bottom: 12px;
    flex-wrap: wrap;
  }

  .training-tabs {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
    flex: 1;
  }

  .training-tab {
    padding: 5px 12px;
    border-radius: 14px;
    font-size: 13px;
    cursor: pointer;
    background: #f5f7fa;
    color: #606266;
    border: 1px solid transparent;
    transition: all 0.2s;

    &:hover {
      opacity: 0.8;
    }

    &.active {
      background: #e1f3d8;
      color: #67c23a;
      border-color: #67c23a;
    }
  }

  .selected-summary {
    margin-top: 10px;
    padding: 8px 12px;
    background: #f0f9eb;
    border-radius: 4px;
    color: #67c23a;
    font-size: 14px;
  }
}

.locked-training-tip {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 14px;
  background: #ecf5ff;
  border-radius: 14px;
  color: #409eff;
  font-size: 13px;
}
</style>
