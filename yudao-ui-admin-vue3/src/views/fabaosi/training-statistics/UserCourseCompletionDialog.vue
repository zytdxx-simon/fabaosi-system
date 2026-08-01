<template>
  <el-dialog
    v-model="dialogVisible"
    :title="`${userName} - 课程完成情况`"
    width="92%"
    top="5vh"
    class="course-completion-dialog"
    :close-on-click-modal="false"
    @close="handleClose"
  >
    <div v-loading="loading" class="course-completion-body">
      <div class="course-completion-toolbar">
        <span class="total-count">已完成 {{ completedCount }} / {{ courseList.length }} 门课程</span>
      </div>

      <el-table
        :data="courseList"
        :stripe="true"
        :show-overflow-tooltip="true"
        height="100%"
        class="course-completion-table"
      >
        <el-table-column label="序号" type="index" width="60" align="center" />
        <el-table-column label="课程标题" align="center" prop="courseTitle" min-width="200" />
        <el-table-column label="课程时长" align="center" width="120">
          <template #default="scope">
            {{ formatDuration(scope.row.courseDuration) }}
          </template>
        </el-table-column>
        <el-table-column label="累计学习时长" align="center" width="140">
          <template #default="scope">
            {{ formatDuration(scope.row.totalStudySeconds) }}
          </template>
        </el-table-column>
        <el-table-column label="完成百分比" align="center" width="120">
          <template #default="scope">
            <el-tag :type="scope.row.completed ? 'success' : 'info'" size="small">
              {{ scope.row.completionPercent || 0 }}%
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" align="center" width="100">
          <template #default="scope">
            <el-tag v-if="scope.row.completed" type="success" size="small">已完成</el-tag>
            <el-tag v-else type="warning" size="small">学习中</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </el-dialog>
</template>

<script lang="ts" setup>
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { TrainingStatisticsApi, UserCourseCompletionVO } from '@/api/fabaosi/training-statistics'

defineOptions({ name: 'UserCourseCompletionDialog' })

const dialogVisible = ref(false)
const loading = ref(false)
const userName = ref('')
const courseList = ref<UserCourseCompletionVO[]>([])

const completedCount = computed(() => courseList.value.filter(c => c.completed).length)

const open = async (userId: number, trainingId: number, name: string) => {
  userName.value = name
  dialogVisible.value = true
  loading.value = true
  try {
    courseList.value = await TrainingStatisticsApi.getUserCourseCompletion(userId, trainingId)
  } catch (error) {
    console.error('加载课程完成情况失败:', error)
    ElMessage.error('加载课程完成情况失败')
  } finally {
    loading.value = false
  }
}

const formatDuration = (seconds: number | undefined): string => {
  if (!seconds || seconds <= 0) return '0分钟'
  const hours = Math.floor(seconds / 3600)
  const minutes = Math.floor((seconds % 3600) / 60)
  const secs = seconds % 60
  const parts: string[] = []
  if (hours > 0) parts.push(`${hours}小时`)
  if (minutes > 0) parts.push(`${minutes}分钟`)
  if (secs > 0 && hours === 0) parts.push(`${secs}秒`)
  return parts.join('') || '0分钟'
}

const handleClose = () => {
  dialogVisible.value = false
  courseList.value = []
}

defineExpose({ open })
</script>

<style scoped lang="scss">
.course-completion-body {
  display: flex;
  flex-direction: column;
  height: calc(90vh - 116px);
  min-height: 420px;
  overflow: hidden;
}

.course-completion-toolbar {
  flex: 0 0 auto;
  margin-bottom: 15px;
  display: flex;
  align-items: center;
  justify-content: flex-end;

  .total-count {
    color: #909399;
    font-size: 14px;
  }
}

.course-completion-table {
  flex: 1 1 auto;
  min-height: 0;
}
</style>

<style lang="scss">
.course-completion-dialog {
  display: flex;
  flex-direction: column;
  max-height: 90vh;
  margin-bottom: 0;
}

.course-completion-dialog .el-dialog__header {
  flex: 0 0 auto;
}

.course-completion-dialog .el-dialog__body {
  flex: 1;
  overflow: hidden;
  padding-top: 12px;
}
</style>
