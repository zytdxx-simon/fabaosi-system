<template>
  <el-dialog
    v-model="dialogVisible"
    :title="`${userName} - 学习心得列表`"
    width="92%"
    top="5vh"
    class="study-notes-dialog"
    :close-on-click-modal="false"
    @close="handleClose"
  >
    <div v-loading="loading" class="study-notes-body">
      <div class="study-notes-toolbar">
        <span class="total-count">共 {{ studyNotesList.length }} 条记录</span>
      </div>

      <el-table
        :data="studyNotesList"
        :stripe="true"
        :show-overflow-tooltip="true"
        height="100%"
        class="study-notes-table"
      >
        <el-table-column label="序号" type="index" width="60" align="center" />
        <el-table-column label="课程标题" align="center" prop="courseTitle" min-width="160" />
        <el-table-column label="学习时间" align="center" prop="studyTime" width="160" />
        <el-table-column label="提交时间" align="center" prop="createTime" width="160" />
        <el-table-column label="心得内容" align="center" prop="studyNotes" min-width="400">
          <template #default="scope">
            <span v-if="scope.row.studyNotes">{{ scope.row.studyNotes }}</span>
            <span v-else class="text-gray-400">未填写</span>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </el-dialog>
</template>

<script lang="ts" setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { TrainingStatisticsApi, UserStudyNotesVO } from '@/api/fabaosi/training-statistics'

defineOptions({ name: 'UserStudyNotesDialog' })

const dialogVisible = ref(false)
const loading = ref(false)
const userName = ref('')
const studyNotesList = ref<UserStudyNotesVO[]>([])

const open = async (userId: number, trainingId: number, name: string) => {
  userName.value = name
  dialogVisible.value = true
  loading.value = true
  try {
    studyNotesList.value = await TrainingStatisticsApi.getUserStudyNotes(userId, trainingId)
  } catch (error) {
    console.error('加载学习心得列表失败:', error)
    ElMessage.error('加载学习心得列表失败')
  } finally {
    loading.value = false
  }
}

const handleClose = () => {
  dialogVisible.value = false
  studyNotesList.value = []
}

defineExpose({ open })
</script>

<style scoped lang="scss">
.text-gray-400 {
  color: #9ca3af;
}

.study-notes-body {
  display: flex;
  flex-direction: column;
  height: calc(90vh - 116px);
  min-height: 420px;
  overflow: hidden;
}

.study-notes-toolbar {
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

.study-notes-table {
  flex: 1 1 auto;
  min-height: 0;
}
</style>

<style lang="scss">
.study-notes-dialog {
  display: flex;
  flex-direction: column;
  max-height: 90vh;
  margin-bottom: 0;
}

.study-notes-dialog .el-dialog__header {
  flex: 0 0 auto;
}

.study-notes-dialog .el-dialog__body {
  flex: 1;
  overflow: hidden;
  padding-top: 12px;
}
</style>
