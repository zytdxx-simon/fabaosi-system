<template>
  <el-dialog
    v-model="dialogVisible"
    :title="`${activityData?.title} - 报名列表`"
    width="92%"
    top="5vh"
    class="submission-list-dialog"
    :close-on-click-modal="false"
    @close="handleClose"
  >
    <div v-loading="loading" class="submission-dialog-body">
      <!-- 操作按钮 -->
      <div class="submission-toolbar">
        <el-button
          type="success"
          plain
          :loading="exportLoading"
          @click="handleExport"
        >
          <Icon icon="ep:download" class="mr-5px" /> 导出报名信息
        </el-button>
      </div>

      <!-- 报名列表 -->
      <el-table
        :data="submissionList"
        :stripe="true"
        :show-overflow-tooltip="true"
        height="100%"
        class="submission-table"
      >
        <el-table-column label="序号" type="index" width="60" align="center" />
        
        <!-- 动态字段列 -->
        <el-table-column
          v-for="field in dynamicColumns"
          :key="field.fieldCode"
          :label="field.label"
          align="center"
          min-width="120"
        >
          <template #default="scope">
            {{ formatFieldValue(field, scope.row.valueMap?.[field.fieldCode]) }}
          </template>
        </el-table-column>

        <el-table-column label="报名时间" align="center" prop="submitTime" width="180">
          <template #default="scope">
            {{ formatDate(scope.row.submitTime) }}
          </template>
        </el-table-column>

        <el-table-column label="状态" align="center" prop="status" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : scope.row.status === 2 ? 'danger' : 'info'">
              {{ scope.row.status === 1 ? '已通过' : scope.row.status === 2 ? '已拒绝' : '待审核' }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="操作" align="center" width="150" fixed="right">
          <template #default="scope">
            <el-button
              v-if="scope.row.status !== 2"
              link
              type="danger"
              @click="handleReject(scope.row)"
            >
              拒绝
            </el-button>
            <span v-else class="text-gray-400">已拒绝</span>
          </template>
        </el-table-column>
      </el-table>

      <Pagination
        class="submission-pagination"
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
import { ElMessage, ElMessageBox } from 'element-plus'
import { FormSubmissionApi } from '@/api/fabaosi/formsubmission'
import { FormApi, FormDetailVO } from '@/api/fabaosi/form'
import { ActivityVO } from '@/api/fabaosi/activity'
import download from '@/utils/download'
import { getStrDictOptions } from '@/utils/dict'

defineOptions({ name: 'SubmissionListDialog' })

const dialogVisible = ref(false)
const loading = ref(false)
const exportLoading = ref(false)
const activityData = ref<ActivityVO>()
const submissionList = ref<any[]>([])
const total = ref(0)
const registrationForm = ref<FormDetailVO | null>(null)

const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  formId: undefined as number | undefined,
  bizType: 'activity',
  bizId: undefined as number | undefined
})

// 动态列定义
const dynamicColumns = ref<any[]>([])

/** 打开对话框 */
const open = async (activity: ActivityVO) => {
  activityData.value = activity
  queryParams.formId = activity.registrationFormId
  queryParams.bizId = activity.id
  queryParams.pageNo = 1
  dialogVisible.value = true
  
  // 加载表单定义
  if (activity.registrationFormId) {
    await loadFormDefinition(activity.registrationFormId)
  }
  
  // 加载报名列表
  await getList()
}

/** 加载表单定义 */
const loadFormDefinition = async (formId: number) => {
  try {
    const data = await FormApi.detail(formId)
    registrationForm.value = data
    dynamicColumns.value = data.fields
  } catch (error) {
    console.error('加载表单定义失败:', error)
  }
}

/** 获取报名列表 */
const getList = async () => {
  loading.value = true
  try {
    const data = await FormSubmissionApi.getPage(queryParams)
    submissionList.value = data.list || []
    total.value = data.total || 0
  } catch (error) {
    console.error('加载报名列表失败:', error)
    ElMessage.error('加载报名列表失败')
  } finally {
    loading.value = false
  }
}

/** 格式化字段值 */
const formatFieldValue = (field: any, value: any) => {
  if (!value && value !== 0) return '-'
  
  // 复选框：解析JSON
  if (field.widgetType === 'CHECKBOX') {
    try {
      const arr = typeof value === 'string' ? JSON.parse(value) : value
      if (Array.isArray(arr)) {
        // 查找对应的label
        const options = parseOptions(field)
        return arr.map((v: any) => {
          const opt = options.find((o: any) => o.value === v)
          return opt ? opt.label : v
        }).join(', ')
      }
    } catch {
      return value
    }
  }
  
  // 单选/下拉框：查找label
  if (field.widgetType === 'RADIO' || field.widgetType === 'SELECT') {
    const options = parseOptions(field)
    const opt = options.find((o: any) => o.value === value || o.value === String(value))
    return opt ? opt.label : value
  }
  
  return value
}

/** 解析选项 */
const parseOptions = (field: any) => {
  try {
    if (field.optionSource === 'MANUAL' && field.optionItems) {
      return JSON.parse(field.optionItems)
    } else if (field.optionSource === 'DICT' && field.optionDictType) {
      // 从数据字典加载选项
      return getStrDictOptions(field.optionDictType)
    }
    return []
  } catch {
    return []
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

/** 拒绝报名 */
const handleReject = async (row: any) => {
  try {
    await ElMessageBox.confirm('确定要拒绝此报名吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await FormSubmissionApi.updateStatus(row.id, 2) // 2表示已拒绝
    ElMessage.success('已拒绝')
    await getList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('拒绝失败:', error)
      ElMessage.error('拒绝失败')
    }
  }
}

/** 导出 */
const handleExport = async () => {
  try {
    exportLoading.value = true
    const data = await FormSubmissionApi.exportExcel({
      formId: queryParams.formId,
      bizType: queryParams.bizType,
      bizId: queryParams.bizId
    })
    download.excel(data, `${activityData.value?.title}_报名信息.xls`)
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
  submissionList.value = []
  dynamicColumns.value = []
  registrationForm.value = null
}

defineExpose({ open })
</script>

<style scoped lang="scss">
.text-gray-400 {
  color: #9ca3af;
}

.submission-dialog-body {
  display: flex;
  flex-direction: column;
  height: calc(90vh - 116px);
  min-height: 420px;
  overflow: hidden;
}

.submission-toolbar {
  flex: 0 0 auto;
  margin-bottom: 15px;
}

.submission-table {
  flex: 1 1 auto;
  min-height: 0;
}

.submission-pagination {
  flex: 0 0 auto;
  margin-top: 12px;
  padding: 12px 0 0;
  border-top: 1px solid var(--el-border-color-lighter);
}

</style>

<style lang="scss">
.submission-list-dialog {
  display: flex;
  flex-direction: column;
  max-height: 90vh;
  margin-bottom: 0;
}

.submission-list-dialog .el-dialog__header {
  flex: 0 0 auto;
}

.submission-list-dialog .el-dialog__body {
  flex: 1;
  overflow: hidden;
  padding-top: 12px;
}

.submission-list-dialog .el-pagination {
  justify-content: flex-end;
}
</style>
