<template>
  <ContentWrap>
    <el-form ref="queryFormRef" :inline="true" :model="queryParams" class="-mb-15px" label-width="68px">
      <el-form-item label="姓名" prop="name">
        <el-input v-model="queryParams.name" class="!w-200px" clearable placeholder="请输入姓名" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="手机号" prop="mobile">
        <el-input v-model="queryParams.mobile" class="!w-200px" clearable placeholder="请输入手机号" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="完成比率" prop="minCompletionPercent">
        <el-input-number
          v-model="queryParams.minCompletionPercent"
          :min="0"
          :max="100"
          :precision="0"
          class="!w-200px"
          controls-position="right"
          placeholder="最小完成比率"
        />
        <span class="ml-4px text-gray-400">%</span>
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery"><Icon class="mr-5px" icon="ep:search" />搜索</el-button>
        <el-button @click="resetQuery"><Icon class="mr-5px" icon="ep:refresh" />重置</el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <ContentWrap>
    <div class="action-bar">
      <!-- 学修班筛选标签 -->
      <div class="training-tabs">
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
    </div>

    <!-- 统计汇总区域 -->
    <div v-if="summary" class="summary-bar">
      <span class="summary-item">
        <span class="summary-label">总人数：</span>
        <span class="summary-value">{{ summary.totalCount || 0 }}</span>
      </span>
      <span class="summary-divider">|</span>
      <span class="summary-item">
        <span class="summary-label">完成：</span>
        <span class="summary-value completed">{{ summary.completedCount || 0 }}</span>
      </span>
      <span class="summary-item">
        <span class="summary-label">未完成：</span>
        <span class="summary-value uncompleted">{{ summary.uncompletedCount || 0 }}</span>
      </span>
      <span class="summary-divider">|</span>
      <span class="summary-item">
        <span class="summary-label">完成比例：</span>
        <span class="summary-value percent">{{ summary.completionPercent || 0 }}%</span>
      </span>
    </div>

    <el-table v-loading="loading" :data="list" :show-overflow-tooltip="true" :stripe="true">
      <el-table-column align="center" label="姓名" prop="name" width="100" />
      <el-table-column align="center" label="性别" prop="gender" width="70">
        <template #default="scope">
          <span v-if="scope.row.gender === 'male'">男</span>
          <span v-else-if="scope.row.gender === 'female'">女</span>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column align="center" label="法名/昵称" prop="nickname" width="100">
        <template #default="scope">
          <span v-if="scope.row.nickname">{{ scope.row.nickname }}</span>
          <span v-else class="text-gray-400">-</span>
        </template>
      </el-table-column>
      <el-table-column align="center" label="手机号" prop="mobile" width="120" />
      <el-table-column align="center" label="文化程度" prop="education" width="100">
        <template #default="scope">
          <span v-if="scope.row.education">{{ getDictLabel('fabaosi_education', scope.row.education) || scope.row.education }}</span>
          <span v-else class="text-gray-400">-</span>
        </template>
      </el-table-column>
      <el-table-column align="center" label="地址" prop="address" min-width="150">
        <template #default="scope">
          <span v-if="scope.row.address">{{ scope.row.address }}</span>
          <span v-else class="text-gray-400">-</span>
        </template>
      </el-table-column>
      <el-table-column align="center" label="学习心得" width="140">
        <template #default="scope">
          <el-link type="primary" @click="openStudyNotes(scope.row)">
            {{ scope.row.studyNotesCount || 0 }}/{{ scope.row.totalCourseCount || 0 }}
            <span class="text-gray-400 ml-4px">({{ calculatePercent(scope.row.studyNotesCount, scope.row.totalCourseCount) }}%)</span>
          </el-link>
        </template>
      </el-table-column>
      <el-table-column align="center" label="完成情况" width="140">
        <template #default="scope">
          <el-link type="primary" @click="openCourseCompletion(scope.row)">
            {{ scope.row.completedCourseCount || 0 }}/{{ scope.row.totalCourseCount || 0 }}
            <span class="text-gray-400 ml-4px">({{ calculatePercent(scope.row.completedCourseCount, scope.row.totalCourseCount) }}%)</span>
          </el-link>
        </template>
      </el-table-column>
    </el-table>
    <Pagination v-model:limit="queryParams.pageSize" v-model:page="queryParams.pageNo" :total="total" @pagination="getList" />
  </ContentWrap>

  <!-- 学习心得弹窗 -->
  <UserStudyNotesDialog ref="studyNotesDialogRef" />
  <!-- 完成情况弹窗 -->
  <UserCourseCompletionDialog ref="courseCompletionDialogRef" />
</template>

<script lang="ts" setup>
import { TrainingStatisticsApi, TrainingStatisticsVO, TrainingStatisticsSummaryVO } from '@/api/fabaosi/training-statistics'
import { TrainingApi, TrainingVO } from '@/api/fabaosi/training'
import { getDictLabel } from '@/utils/dict'
import UserStudyNotesDialog from './UserStudyNotesDialog.vue'
import UserCourseCompletionDialog from './UserCourseCompletionDialog.vue'

defineOptions({ name: 'FabaosiTrainingStatistics' })

const loading = ref(true)
const list = ref<TrainingStatisticsVO[]>([])
const total = ref(0)
const queryFormRef = ref()
const trainingList = ref<TrainingVO[]>([])
const selectedTrainingId = ref<number | undefined>(undefined)
const studyNotesDialogRef = ref()
const courseCompletionDialogRef = ref()
const summary = ref<TrainingStatisticsSummaryVO | null>(null)

const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  trainingId: undefined as number | undefined,
  name: undefined as string | undefined,
  mobile: undefined as string | undefined,
  minCompletionPercent: undefined as number | undefined
})

// 加载学修班列表
const loadTrainingList = async () => {
  try {
    const data = await TrainingApi.getTrainingPage({ pageNo: 1, pageSize: 100, status: 'ENABLE' })
    trainingList.value = data.list || []
    // 默认选择第一个学修班
    if (trainingList.value.length > 0) {
      selectedTrainingId.value = trainingList.value[0].id
      queryParams.trainingId = trainingList.value[0].id
    }
  } catch (e) {
    console.error('加载学修班列表失败:', e)
  }
}

// 选择学修班
const selectTraining = (id: number) => {
  selectedTrainingId.value = id
  queryParams.trainingId = id
  queryParams.pageNo = 1
  getList()
  loadSummary()
}

const getList = async () => {
  loading.value = true
  try {
    const data = await TrainingStatisticsApi.getPage(queryParams)
    list.value = data.list || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  queryParams.pageNo = 1
  getList()
}

const resetQuery = () => {
  queryFormRef.value?.resetFields()
  // 保留学修班选择
  const currentTrainingId = selectedTrainingId.value
  queryParams.trainingId = currentTrainingId
  handleQuery()
}

// 计算百分比
const calculatePercent = (count: number | undefined, total: number | undefined): string => {
  if (!count || !total || total === 0) return '0'
  return Math.round((count / total) * 100).toString()
}

// 加载统计汇总
const loadSummary = async () => {
  if (!selectedTrainingId.value) return
  try {
    summary.value = await TrainingStatisticsApi.getSummary(selectedTrainingId.value)
  } catch (e) {
    console.error('加载统计汇总失败:', e)
  }
}

// 打开学习心得弹窗
const openStudyNotes = (row: TrainingStatisticsVO) => {
  if (row.userId && selectedTrainingId.value) {
    studyNotesDialogRef.value.open(row.userId, selectedTrainingId.value, row.name || '')
  }
}

// 打开完成情况弹窗
const openCourseCompletion = (row: TrainingStatisticsVO) => {
  if (row.userId && selectedTrainingId.value) {
    courseCompletionDialogRef.value.open(row.userId, selectedTrainingId.value, row.name || '')
  }
}

onMounted(async () => {
  await loadTrainingList()
  await getList()
  await loadSummary()
})
</script>

<style scoped lang="scss">
.action-bar {
  display: flex;
  align-items: center;
  margin-bottom: 15px;
}

.training-tabs {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.training-tab {
  padding: 6px 14px;
  border-radius: 16px;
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

.summary-bar {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  margin-bottom: 15px;
  background: #f8f9fa;
  border-radius: 6px;
  font-size: 14px;

  .summary-item {
    display: inline-flex;
    align-items: center;
    margin-right: 16px;
  }

  .summary-label {
    color: #909399;
  }

  .summary-value {
    font-weight: 600;
    color: #303133;

    &.completed {
      color: #67c23a;
    }

    &.uncompleted {
      color: #e6a23c;
    }

    &.percent {
      color: #409eff;
    }
  }

  .summary-divider {
    margin: 0 24px;
    color: #dcdfe6;
  }
}
</style>
