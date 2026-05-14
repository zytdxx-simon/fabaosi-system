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
        <el-button
          type="primary"
          plain
          :disabled="selectedIds.length === 0"
          @click="handleBatchApprove"
        >
          <Icon icon="ep:check" class="mr-5px" /> 批量通过
        </el-button>
        <el-button
          type="danger"
          plain
          :disabled="selectedIds.length === 0"
          @click="handleBatchReject"
        >
          <Icon icon="ep:close" class="mr-5px" /> 批量拒绝
        </el-button>
      </div>

      <!-- 报名列表 -->
      <el-table
        :data="submissionList"
        :stripe="true"
        :show-overflow-tooltip="true"
        height="100%"
        class="submission-table"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="序号" type="index" width="60" align="center" />
        
        <!-- 黑名单标记 -->
        <el-table-column label="黑名单" align="center" width="100">
          <template #default="scope">
            <el-tag v-if="scope.row.isBlacklisted" type="danger" size="small" effect="dark">
              黑名单
            </el-tag>
            <span v-else class="text-gray-400">-</span>
          </template>
        </el-table-column>
        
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
            <el-tag :type="scope.row.status === SUBMISSION_STATUS.APPROVED ? 'success' : scope.row.status === SUBMISSION_STATUS.REJECTED ? 'danger' : 'info'">
              {{ scope.row.status === SUBMISSION_STATUS.APPROVED ? '已通过' : scope.row.status === SUBMISSION_STATUS.REJECTED ? '已拒绝' : '待审核' }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="拒绝原因" align="center" min-width="150">
          <template #default="scope">
            <span v-if="scope.row.status === SUBMISSION_STATUS.REJECTED && scope.row.rejectReason" class="text-danger">
              {{ scope.row.rejectReason }}
            </span>
            <span v-else class="text-gray-400">-</span>
          </template>
        </el-table-column>

        <el-table-column label="操作" align="center" width="200" fixed="right">
          <template #default="scope">
            <el-button
              v-if="scope.row.status !== SUBMISSION_STATUS.APPROVED"
              link
              type="success"
              @click="handleApprove(scope.row)"
            >
              通过
            </el-button>
            <el-button
              v-if="scope.row.status !== SUBMISSION_STATUS.REJECTED"
              link
              type="danger"
              @click="handleReject(scope.row)"
            >
              拒绝
            </el-button>
            <span v-if="scope.row.status === SUBMISSION_STATUS.APPROVED && scope.row.status === SUBMISSION_STATUS.REJECTED" class="text-gray-400">-</span>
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

  <!-- 拒绝对话框 -->
  <el-dialog
    v-model="rejectDialogVisible"
    :title="selectedIds.length > 1 ? '批量拒绝' : '拒绝报名'"
    width="500px"
    :close-on-click-modal="false"
  >
    <el-alert
      v-if="selectedIds.length === 1"
      type="info"
      :closable="false"
      show-icon
      class="mb-15px"
    >
      <template #default>
        确定要拒绝此报名吗？
      </template>
    </el-alert>
    <el-form label-width="100px">
      <el-form-item label="拒绝原因" required>
        <el-input
          v-model="rejectReason"
          type="textarea"
          :rows="3"
          placeholder="请输入拒绝原因"
        />
      </el-form-item>
      <el-form-item label="黑名单类型">
        <el-radio-group v-model="blacklistType">
          <el-radio label="none">不加入黑名单</el-radio>
          <el-radio label="this_activity">当前活动黑名单</el-radio>
          <el-radio label="all_activity">所有活动黑名单</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item>
        <el-alert
          v-if="blacklistType === 'all_activity'"
          type="warning"
          :closable="false"
          show-icon
        >
          <template #default>
            选择"所有活动黑名单"后，该用户将无法报名任何活动
          </template>
        </el-alert>
        <el-alert
          v-if="blacklistType === 'this_activity'"
          type="info"
          :closable="false"
          show-icon
        >
          <template #default>
            选择"当前活动黑名单"后，该用户将无法报名此活动
          </template>
        </el-alert>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="rejectDialogVisible = false">取消</el-button>
      <el-button type="danger" @click="doBatchReject">确定拒绝</el-button>
    </template>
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

// 报名状态枚举
const SUBMISSION_STATUS = {
  PENDING: 0,    // 待审核
  APPROVED: 1,   // 已通过
  REJECTED: 2    // 已拒绝
} as const

const dialogVisible = ref(false)
const loading = ref(false)
const exportLoading = ref(false)
const activityData = ref<ActivityVO>()
const submissionList = ref<any[]>([])
const total = ref(0)
const registrationForm = ref<FormDetailVO | null>(null)
const selectedIds = ref<number[]>([]) // 选中的报名ID列表
const rejectDialogVisible = ref(false) // 拒绝对话框
const rejectReason = ref('') // 拒绝原因
const blacklistType = ref<string>('none') // 黑名单类型：none-不加入黑名单，this_activity-当前活动，all_activity-所有活动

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
  // 设置当前选中的ID
  selectedIds.value = [row.id]
  
  // 重置表单
  rejectReason.value = ''
  blacklistType.value = 'none'  // 默认为不加入黑名单
  
  // 显示拒绝对话框
  rejectDialogVisible.value = true
}

/** 通过报名 */
const handleApprove = async (row: any) => {
  try {
    await ElMessageBox.confirm('确定要通过此报名吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await FormSubmissionApi.updateStatus({
      id: row.id,
      status: SUBMISSION_STATUS.APPROVED
    })
    ElMessage.success('已通过')
    await getList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('通过失败:', error)
      ElMessage.error('通过失败')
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
  selectedIds.value = []
}

/** 选择变化 */
const handleSelectionChange = (selection: any[]) => {
  selectedIds.value = selection.map(item => item.id)
}

/** 批量通过 */
const handleBatchApprove = async () => {
  if (selectedIds.value.length === 0) {
    ElMessage.warning('请选择要通过的报名')
    return
  }
  
  try {
    await ElMessageBox.confirm(`确定要通过选中的 ${selectedIds.value.length} 条报名吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await executeBatchUpdate(SUBMISSION_STATUS.APPROVED, '', 'none')  // none表示不加入黑名单
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量通过失败:', error)
    }
  }
}

/** 批量拒绝 */
const handleBatchReject = async () => {
  if (selectedIds.value.length === 0) {
    ElMessage.warning('请选择要拒绝的报名')
    return
  }
  
  rejectReason.value = ''
  blacklistType.value = 'none'  // 默认为不加入黑名单
  rejectDialogVisible.value = true
}

/** 执行批量拒绝 */
const doBatchReject = async () => {
  if (!rejectReason.value.trim()) {
    ElMessage.warning('请输入拒绝原因')
    return
  }
  
  try {
    await executeBatchUpdate(SUBMISSION_STATUS.REJECTED, rejectReason.value, blacklistType.value)
    rejectDialogVisible.value = false
  } catch (error) {
    console.error('批量拒绝失败:', error)
  }
}

/** 执行批量更新 */
const executeBatchUpdate = async (status: number, reason: string, blacklistTypeVal: string) => {
  try {
    await FormSubmissionApi.batchUpdateStatus({
      ids: selectedIds.value,
      status,
      reason,
      addToBlacklist: blacklistTypeVal !== 'none',
      blacklistType: blacklistTypeVal !== 'none' ? blacklistTypeVal : undefined
    })
    
    const actionText = status === 1 ? '通过' : '拒绝'
    let blacklistText = ''
    if (status === 2) {
      if (blacklistTypeVal === 'all_activity') {
        blacklistText = '（已加入所有活动黑名单）'
      } else if (blacklistTypeVal === 'this_activity') {
        blacklistText = '（已加入当前活动黑名单）'
      } else {
        blacklistText = '（未加入黑名单）'
      }
    }
    ElMessage.success(`批量${actionText}成功${blacklistText}`)
    
    // 清空选中
    selectedIds.value = []
    // 刷新列表
    await getList()
  } catch (error) {
    console.error('批量更新失败:', error)
    ElMessage.error('批量更新失败')
  }
}

defineExpose({ open })
</script>

<style scoped lang="scss">
.text-gray-400 {
  color: #9ca3af;
}

.text-danger {
  color: #f56c6c;
  font-weight: 500;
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
