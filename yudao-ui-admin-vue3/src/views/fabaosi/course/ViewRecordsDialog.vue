<template>
  <el-dialog
    v-model="dialogVisible"
    :title="`${courseTitle} - 浏览记录`"
    width="1200px"
    top="5vh"
    class="view-records-dialog"
    :close-on-click-modal="false"
    @close="handleClose"
  >
    <div v-loading="loading" class="view-records-body">
      <!-- 统计信息和导出按钮 -->
      <div class="view-records-toolbar">
        <el-button type="primary" @click="handleExport" :loading="exportLoading">
          <Icon icon="ep:download" class="mr-5px" /> 导出
        </el-button>
        <span class="total-count">共 {{ total }} 条记录</span>
      </div>

      <!-- 浏览记录列表 -->
      <el-table
        :data="viewRecordsList"
        :stripe="true"
        :show-overflow-tooltip="true"
        height="100%"
        class="view-records-table"
      >
        <el-table-column label="序号" type="index" width="60" align="center" />
        <el-table-column label="姓名" align="center" prop="userName" width="100">
          <template #default="scope">
            <span v-if="scope.row.userName">{{ scope.row.userName }}</span>
            <span v-else class="text-gray-400">未登录</span>
          </template>
        </el-table-column>
        <el-table-column label="手机号" align="center" prop="userMobile" width="130">
          <template #default="scope">
            <span v-if="scope.row.userMobile">{{ scope.row.userMobile }}</span>
            <span v-else class="text-gray-400">-</span>
          </template>
        </el-table-column>
        <el-table-column label="IP地址" align="center" prop="ipAddress" width="140">
          <template #default="scope">
            <span v-if="scope.row.ipAddress">{{ scope.row.ipAddress }}</span>
            <span v-else class="text-gray-400">-</span>
          </template>
        </el-table-column>
        <el-table-column label="进入时间" align="center" prop="enterTime" width="180">
          <template #default="scope">
            {{ formatDate(scope.row.enterTime) }}
          </template>
        </el-table-column>
        <el-table-column label="离开时间" align="center" prop="leaveTime" width="180">
          <template #default="scope">
            <span v-if="scope.row.leaveTime">{{ formatDate(scope.row.leaveTime) }}</span>
            <span v-else class="text-orange-400">未离开</span>
          </template>
        </el-table-column>
        <el-table-column label="停留时长" align="center" prop="viewSeconds" width="120">
          <template #default="scope">
            <span v-if="scope.row.viewSeconds">{{ formatDuration(scope.row.viewSeconds) }}</span>
            <span v-else class="text-gray-400">-</span>
          </template>
        </el-table-column>
      </el-table>

      <Pagination
        class="view-records-pagination"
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
import { CourseApi, CourseViewRecordVO } from '@/api/fabaosi/course'
import download from '@/utils/download'

defineOptions({ name: 'ViewRecordsDialog' })

const dialogVisible = ref(false)
const loading = ref(false)
const exportLoading = ref(false)
const courseTitle = ref('')
const viewRecordsList = ref<CourseViewRecordVO[]>([])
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

/** 获取浏览记录列表 */
const getList = async () => {
  loading.value = true
  try {
    const data = await CourseApi.getViewRecordsPage(queryParams)
    viewRecordsList.value = data.list || []
    total.value = data.total || 0
  } catch (error) {
    console.error('加载浏览记录列表失败:', error)
    ElMessage.error('加载浏览记录列表失败')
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

/** 格式化时长显示 */
const formatDuration = (seconds: number): string => {
  if (!seconds || seconds <= 0) return '-'
  
  const hours = Math.floor(seconds / 3600)
  const minutes = Math.floor((seconds % 3600) / 60)
  const secs = seconds % 60
  
  const parts: string[] = []
  if (hours > 0) parts.push(`${hours}小时`)
  if (minutes > 0) parts.push(`${minutes}分`)
  if (secs > 0) parts.push(`${secs}秒`)
  
  return parts.join('') || '-'
}

/** 关闭对话框 */
const handleClose = () => {
  dialogVisible.value = false
  viewRecordsList.value = []
}

/** 导出浏览记录 */
const handleExport = async () => {
  if (!currentCourseId.value) {
    ElMessage.warning('课程编号无效')
    return
  }
  
  exportLoading.value = true
  try {
    const data = await CourseApi.exportViewRecords(currentCourseId.value)
    download.excel(data, `${courseTitle.value}-浏览记录.xls`)
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出浏览记录失败:', error)
    ElMessage.error('导出浏览记录失败')
  } finally {
    exportLoading.value = false
  }
}

defineExpose({ open })
</script>

<style scoped lang="scss">
.text-gray-400 {
  color: #9ca3af;
}

.text-orange-400 {
  color: #fb923c;
}

.view-records-body {
  display: flex;
  flex-direction: column;
  height: calc(90vh - 116px);
  min-height: 420px;
  overflow: hidden;
}

.view-records-toolbar {
  flex: 0 0 auto;
  margin-bottom: 15px;
  display: flex;
  align-items: center;
  justify-content: flex-start;
  gap: 12px;

  .total-count {
    color: #909399;
    font-size: 14px;
  }
}

.view-records-table {
  flex: 1 1 auto;
  min-height: 0;
}

.view-records-pagination {
  flex: 0 0 auto;
  margin-top: 12px;
  padding: 12px 0 0;
  border-top: 1px solid var(--el-border-color-lighter);
}
</style>

<style lang="scss">
.view-records-dialog {
  display: flex;
  flex-direction: column;
  max-height: 90vh;
  margin-bottom: 0;
}

.view-records-dialog .el-dialog__header {
  flex: 0 0 auto;
}

.view-records-dialog .el-dialog__body {
  flex: 1 1 auto;
  min-height: 0;
  overflow: hidden;
  padding: 20px;
}

.view-records-dialog .el-dialog__footer {
  flex: 0 0 auto;
}
</style>
