<template>
  <el-dialog
    v-model="dialogVisible"
    :title="`${courseTitle} - 学习心得列表`"
    width="92%"
    top="5vh"
    class="study-records-dialog"
    :close-on-click-modal="false"
    @close="handleClose"
  >
    <div v-loading="loading" class="study-records-body">
      <!-- 操作按钮 -->
      <div class="study-records-toolbar">
        <el-button
          type="success"
          plain
          :loading="exportLoading"
          @click="handleExport"
        >
          <Icon icon="ep:download" class="mr-5px" /> 导出学习心得
        </el-button>
        <span class="total-count">共 {{ total }} 条记录</span>
      </div>

      <!-- 学习心得列表 -->
      <el-table
        :data="studyRecordsList"
        :stripe="true"
        :show-overflow-tooltip="true"
        height="100%"
        class="study-records-table"
      >
        <el-table-column label="序号" type="index" width="60" align="center" />
        <el-table-column label="姓名" align="center" prop="userName" width="100" />
        <el-table-column label="手机号" align="center" prop="userMobile" width="140" />
        <el-table-column label="学习时间" align="center" prop="studyTime" width="180">
          <template #default="scope">
            {{ formatDate(scope.row.studyTime) }}
          </template>
        </el-table-column>
        <el-table-column label="提交时间" align="center" prop="createTime" width="180">
          <template #default="scope">
            {{ formatDate(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="心得内容" align="center" prop="studyNotes" min-width="400">
          <template #default="scope">
            <span v-if="scope.row.studyNotes">{{ scope.row.studyNotes }}</span>
            <span v-else class="text-gray-400">未填写</span>
          </template>
        </el-table-column>
      </el-table>

      <Pagination
        class="study-records-pagination"
        :total="total"
        v-model:page="queryParams.pageNo"
        v-model:limit="queryParams.pageSize"
        @pagination="getList"
      />
    </div>
  </el-dialog>
</template>

<script lang="ts" setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { CourseApi, CourseStudyRecordVO } from '@/api/fabaosi/course'
import download from '@/utils/download'

defineOptions({ name: 'StudyRecordsDialog' })

const dialogVisible = ref(false)
const loading = ref(false)
const exportLoading = ref(false)
const courseTitle = ref('')
const studyRecordsList = ref<CourseStudyRecordVO[]>([])
const total = ref(0)
const currentCourseId = ref<number>()

const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  courseId: undefined as number | undefined
})

/** 打开对话框 */
const open = async (courseId: number, title: string) => {
  currentCourseId.value = courseId
  courseTitle.value = title
  queryParams.courseId = courseId
  queryParams.pageNo = 1
  dialogVisible.value = true
  
  await getList()
}

/** 获取学习心得列表 */
const getList = async () => {
  loading.value = true
  try {
    const data = await CourseApi.getStudyRecordsPage(queryParams)
    studyRecordsList.value = data.list || []
    total.value = data.total || 0
  } catch (error) {
    console.error('加载学习心得列表失败:', error)
    ElMessage.error('加载学习心得列表失败')
  } finally {
    loading.value = false
  }
}

/** 格式化日期 */
const formatDate = (date: any) => {
  if (!date) return '-'
  const d = new Date(date)
  return d.toLocaleString('zh-CN', { 
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

/** 导出 */
const handleExport = async () => {
  try {
    exportLoading.value = true
    const data = await CourseApi.exportStudyRecords(queryParams.courseId!)
    download.excel(data, `${courseTitle.value}_学习心得.xls`)
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error('导出失败')
  } finally {
    exportLoading.value = false
  }
}

/** 关闭对话框 */
const handleClose = () => {
  dialogVisible.value = false
  studyRecordsList.value = []
}

defineExpose({ open })
</script>

<style scoped lang="scss">
.text-gray-400 {
  color: #9ca3af;
}

.study-records-body {
  display: flex;
  flex-direction: column;
  height: calc(90vh - 116px);
  min-height: 420px;
  overflow: hidden;
}

.study-records-toolbar {
  flex: 0 0 auto;
  margin-bottom: 15px;
  display: flex;
  align-items: center;
  justify-content: space-between;

  .total-count {
    color: #909399;
    font-size: 14px;
  }
}

.study-records-table {
  flex: 1 1 auto;
  min-height: 0;
}

.study-records-pagination {
  flex: 0 0 auto;
  margin-top: 12px;
  padding: 12px 0 0;
  border-top: 1px solid var(--el-border-color-lighter);
}
</style>

<style lang="scss">
.study-records-dialog {
  display: flex;
  flex-direction: column;
  max-height: 90vh;
  margin-bottom: 0;
}

.study-records-dialog .el-dialog__header {
  flex: 0 0 auto;
}

.study-records-dialog .el-dialog__body {
  flex: 1;
  overflow: hidden;
  padding-top: 12px;
}

.study-records-dialog .el-pagination {
  justify-content: flex-end;
}
</style>
