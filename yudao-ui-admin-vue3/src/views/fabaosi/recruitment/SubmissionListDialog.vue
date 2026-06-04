<template>
  <el-dialog
    v-model="dialogVisible"
    :title="`${recruitmentData?.title} - ${actionLabel}列表`"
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
          <Icon icon="ep:download" class="mr-5px" /> 导出{{ actionLabel }}信息
        </el-button>
        <el-button
          v-if="queryParams.bizType === 'training'"
          type="primary"
          plain
          @click="handleAddPerson"
        >
          <Icon icon="ep:plus" class="mr-5px" /> 添加人员
        </el-button>
        <el-button
          v-if="queryParams.bizType === 'training'"
          type="warning"
          plain
          @click="handleImport"
        >
          <Icon icon="ep:upload" class="mr-5px" /> 导入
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

      <!-- 应聘列表 -->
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
        
        <!-- 动态字段列 -->
        <el-table-column
          v-for="field in dynamicColumns"
          :key="field.fieldCode"
          :label="field.label"
          align="center"
          :min-width="getColumnMinWidth(field)"
        >
          <template #default="scope">
            {{ formatFieldValue(field, scope.row.valueMap?.[field.fieldCode]) }}
          </template>
        </el-table-column>

        <el-table-column label="应聘时间" align="center" prop="submitTime" width="180">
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
    :title="selectedIds.length > 1 ? '批量拒绝' : `拒绝${actionLabel}`"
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
        确定要拒绝此{{ actionLabel }}吗？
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
    </el-form>
    <template #footer>
      <el-button @click="rejectDialogVisible = false">取消</el-button>
      <el-button type="danger" @click="doBatchReject">确定拒绝</el-button>
    </template>
  </el-dialog>

  <!-- 添加人员对话框 -->
  <el-dialog
    v-model="addPersonDialogVisible"
    :title="`${recruitmentData?.title} - 添加人员`"
    width="700px"
    :close-on-click-modal="false"
  >
    <el-form
      ref="addPersonFormRef"
      :model="addPersonForm"
      label-width="100px"
      v-loading="addPersonFormLoading"
    >
      <el-row :gutter="16">
        <el-col
          v-for="field in addPersonFields"
          :key="field.fieldCode"
          :span="field.colSpan || 12"
        >
          <el-form-item
            :label="field.label"
            :required="field.required"
            :prop="'field_' + field.fieldCode"
          >
            <!-- 输入框 -->
            <el-input
              v-if="field.widgetType === 'INPUT' || field.widgetType === 'TEXTAREA'"
              v-model="addPersonForm['field_' + field.fieldCode]"
              :type="field.widgetType === 'TEXTAREA' ? 'textarea' : 'text'"
              :placeholder="field.placeholder || '请输入' + field.label"
            />
            <!-- 数字 -->
            <el-input-number
              v-else-if="field.widgetType === 'NUMBER'"
              v-model="addPersonForm['field_' + field.fieldCode]"
              :placeholder="field.placeholder || '请输入' + field.label"
              class="!w-100%"
            />
            <!-- 日期 -->
            <el-date-picker
              v-else-if="field.widgetType === 'DATE'"
              v-model="addPersonForm['field_' + field.fieldCode]"
              type="date"
              placeholder="请选择日期"
              value-format="YYYY-MM-DD"
              class="!w-100%"
            />
            <!-- 单选/下拉框 -->
            <el-select
              v-else-if="field.widgetType === 'SELECT' || field.widgetType === 'RADIO'"
              v-model="addPersonForm['field_' + field.fieldCode]"
              :placeholder="field.placeholder || '请选择' + field.label"
              class="!w-100%"
              clearable
            >
              <el-option
                v-for="opt in getFieldOptions(field)"
                :key="opt.value"
                :label="opt.label"
                :value="opt.value"
              />
            </el-select>
            <!-- 默认输入框 -->
            <el-input
              v-else
              v-model="addPersonForm['field_' + field.fieldCode]"
              :placeholder="field.placeholder || '请输入' + field.label"
            />
          </el-form-item>
        </el-col>
      </el-row>
      <el-form-item label="报名状态">
        <el-select v-model="addPersonStatus" class="!w-200px">
          <el-option label="审核通过" :value="1" />
          <el-option label="待审核" :value="0" />
          <el-option label="已拒绝" :value="2" />
        </el-select>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="addPersonDialogVisible = false">取消</el-button>
      <el-button type="primary" :loading="addPersonSubmitLoading" @click="doAddPerson">
        确定添加
      </el-button>
    </template>
  </el-dialog>

  <!-- 导入对话框 -->
  <el-dialog
    v-model="importDialogVisible"
    title="导入报名数据"
    width="500px"
    :close-on-click-modal="false"
  >
    <div class="import-steps">
      <p class="import-tip">1. 点击下方按钮下载导入模板</p>
      <el-button type="primary" plain @click="handleDownloadTemplate">
        <Icon icon="ep:download" class="mr-5px" /> 下载导入模板
      </el-button>
      <el-divider />
      <p class="import-tip">2. 按模板填写数据后，上传文件导入</p>
      <el-upload
        ref="uploadRef"
        drag
        :auto-upload="false"
        :limit="1"
        accept=".xlsx,.xls"
        :on-change="handleFileChange"
        :on-remove="handleFileRemove"
        class="import-upload"
      >
        <Icon icon="ep:upload" class="upload-icon" />
        <div class="el-upload__text">
          将文件拖到此处，或<em>点击上传</em>
        </div>
        <template #tip>
          <div class="el-upload__tip">
            支持 .xlsx、.xls 格式，单次最多导入1000条
          </div>
        </template>
      </el-upload>
    </div>
    <template #footer>
      <el-button @click="importDialogVisible = false">取消</el-button>
      <el-button
        type="primary"
        :loading="importLoading"
        :disabled="!importFile"
        @click="doImport"
      >
        开始导入
      </el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { ref, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { FormSubmissionApi, FieldValueVO } from '@/api/fabaosi/formsubmission'
import { FormApi, FormDetailVO } from '@/api/fabaosi/form'
import download from '@/utils/download'
import { getStrDictOptions } from '@/utils/dict'

// 通用招募数据（兼容 RecruitmentVO 和 VolunteerRecruitVO）
interface RecruitData {
  id?: number
  title: string
  formId?: number
  formName?: string
}

defineOptions({ name: 'RecruitmentSubmissionListDialog' })

// 应聘状态枚举
const SUBMISSION_STATUS = {
  PENDING: 0,    // 待审核
  APPROVED: 1,   // 已通过
  REJECTED: 2    // 已拒绝
} as const

const dialogVisible = ref(false)
const loading = ref(false)
const exportLoading = ref(false)
const recruitmentData = ref<RecruitData>()
const actionLabel = ref('应聘') // 操作标签（应聘/报名）
const submissionList = ref<any[]>([])
const total = ref(0)
const registrationForm = ref<FormDetailVO | null>(null)
const selectedIds = ref<number[]>([]) // 选中的ID列表
const rejectDialogVisible = ref(false) // 拒绝对话框
const rejectReason = ref('') // 拒绝原因

// 添加人员相关
const addPersonDialogVisible = ref(false)
const addPersonFormRef = ref()
const addPersonFormLoading = ref(false)
const addPersonSubmitLoading = ref(false)
const addPersonFields = ref<any[]>([])
const addPersonForm = reactive<Record<string, any>>({})
const addPersonStatus = ref(1) // 默认审核通过

// 导入相关
const importDialogVisible = ref(false)
const importLoading = ref(false)
const importFile = ref<File | null>(null)
const uploadRef = ref()

const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  formId: undefined as number | undefined,
  bizType: 'recruitment' as string,
  bizId: undefined as number | undefined
})

// 动态列定义
const dynamicColumns = ref<any[]>([])

/** 打开对话框 */
const open = async (recruitment: RecruitData, bizType?: string, label?: string) => {
  recruitmentData.value = recruitment
  actionLabel.value = label || '应聘'
  queryParams.formId = recruitment.formId
  queryParams.bizId = recruitment.id
  queryParams.bizType = bizType || 'recruitment'
  queryParams.pageNo = 1
  dialogVisible.value = true
  
  // 加载表单定义
  if (recruitment.formId) {
    await loadFormDefinition(recruitment.formId)
  }
  
  // 加载应聘列表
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

/** 获取应聘列表 */
const getList = async () => {
  loading.value = true
  try {
    const data = await FormSubmissionApi.getPage(queryParams)
    submissionList.value = data.list || []
    total.value = data.total || 0
  } catch (error) {
    console.error('加载应聘列表失败:', error)
    ElMessage.error('加载应聘列表失败')
  } finally {
    loading.value = false
  }
}

/** 格式化字段值 */
const formatFieldValue = (field: any, value: any) => {
  if (!value && value !== 0) return '-'
  
  // 日期/时间类型：将时间戳或数字转换为可读日期
  if (field.widgetType === 'DATE' || field.widgetType === 'DATETIME') {
    return formatDateValue(value)
  }
  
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

/** 将值格式化为日期字符串 */
const formatDateValue = (value: any): string => {
  if (!value) return '-'
  // 如果是数字（毫秒时间戳），转换为日期
  const num = Number(value)
  if (!isNaN(num) && num > 0) {
    const d = new Date(num)
    if (!isNaN(d.getTime())) {
      const y = d.getFullYear()
      const m = String(d.getMonth() + 1).padStart(2, '0')
      const day = String(d.getDate()).padStart(2, '0')
      return `${y}-${m}-${day}`
    }
  }
  // 如果已经是日期字符串，直接返回
  if (typeof value === 'string' && value.includes('-')) {
    return value.split(/[\sT]/)[0]
  }
  return String(value)
}

/** 根据字段类型动态计算列宽 */
const getColumnMinWidth = (field: any): number | string => {
  const label = field.label || ''
  const code = (field.fieldCode || '').toLowerCase()
  // 身份证号等长文本字段需要更大宽度
  if (code.includes('idcard') || code.includes('identity') || code.includes('shenfenzheng')
      || label.includes('身份证')) {
    return 200
  }
  // 工作经历等长文本
  if (code.includes('experience') || code.includes('jingli') || code.includes('工作经历')
      || code.includes('description') || code.includes('remark')) {
    return 180
  }
  return 120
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

/** 拒绝应聘 */
const handleReject = async (row: any) => {
  // 设置当前选中的ID
  selectedIds.value = [row.id]
  
  // 重置表单
  rejectReason.value = ''
  
  // 显示拒绝对话框
  rejectDialogVisible.value = true
}

/** 通过应聘 */
const handleApprove = async (row: any) => {
  try {
    await ElMessageBox.confirm(`确定要通过此${actionLabel.value}吗？`, '提示', {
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
    download.excel(data, `${recruitmentData.value?.title}_${actionLabel.value}信息.xls`)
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
    ElMessage.warning('请选择要通过的应聘')
    return
  }
  
  try {
    await ElMessageBox.confirm(`确定要通过选中的 ${selectedIds.value.length} 条${actionLabel.value}吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await executeBatchUpdate(SUBMISSION_STATUS.APPROVED, '')
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量通过失败:', error)
    }
  }
}

/** 批量拒绝 */
const handleBatchReject = async () => {
  if (selectedIds.value.length === 0) {
    ElMessage.warning('请选择要拒绝的应聘')
    return
  }
  
  rejectReason.value = ''
  rejectDialogVisible.value = true
}

/** 执行批量拒绝 */
const doBatchReject = async () => {
  if (!rejectReason.value.trim()) {
    ElMessage.warning('请输入拒绝原因')
    return
  }
  
  try {
    await executeBatchUpdate(SUBMISSION_STATUS.REJECTED, rejectReason.value)
    rejectDialogVisible.value = false
  } catch (error) {
    console.error('批量拒绝失败:', error)
  }
}

/** 执行批量更新 */
const executeBatchUpdate = async (status: number, reason: string) => {
  try {
    await FormSubmissionApi.batchUpdateStatus({
      ids: selectedIds.value,
      status,
      reason
    })
    
    const actionText = status === 1 ? '通过' : '拒绝'
    ElMessage.success(`批量${actionText}成功`)
    
    // 清空选中
    selectedIds.value = []
    // 刷新列表
    await getList()
  } catch (error) {
    console.error('批量更新失败:', error)
    ElMessage.error('批量更新失败')
  }
}

// ===================== 添加人员功能 =====================

/** 获取字段选项 */
const getFieldOptions = (field: any) => {
  try {
    if (field.optionSource === 'MANUAL' && field.optionItems) {
      return JSON.parse(field.optionItems)
    } else if (field.optionSource === 'DICT' && field.optionDictType) {
      return getStrDictOptions(field.optionDictType)
    }
    return []
  } catch {
    return []
  }
}

/** 打开添加人员对话框 */
const handleAddPerson = () => {
  if (!registrationForm.value || !registrationForm.value.fields) {
    ElMessage.warning('未加载表单定义')
    return
  }
  addPersonFields.value = registrationForm.value.fields || []
  // 初始化表单数据
  const formData: Record<string, any> = {}
  for (const field of addPersonFields.value) {
    const key = 'field_' + field.fieldCode
    formData[key] = field.defaultValue || ''
  }
  Object.assign(addPersonForm, formData)
  addPersonStatus.value = 1 // 默认审核通过
  addPersonDialogVisible.value = true
}

/** 执行添加人员 */
const doAddPerson = async () => {
  addPersonSubmitLoading.value = true
  try {
    const values: FieldValueVO[] = []
    for (const field of addPersonFields.value) {
      const rawValue = addPersonForm['field_' + field.fieldCode]
      // 跳过空值 (可选字段)
      if (rawValue === undefined || rawValue === null || rawValue === '') {
        if (field.required) {
          ElMessage.warning(`请填写${field.label}`)
          addPersonSubmitLoading.value = false
          return
        }
        continue
      }
      values.push({
        fieldCode: field.fieldCode,
        value: String(rawValue)
      })
    }
    if (values.length === 0) {
      ElMessage.warning('请至少填写一个字段')
      addPersonSubmitLoading.value = false
      return
    }

    await FormSubmissionApi.adminSubmit({
      formId: queryParams.formId!,
      bizType: queryParams.bizType,
      bizId: queryParams.bizId,
      values,
      status: addPersonStatus.value
    })
    ElMessage.success('添加成功')
    addPersonDialogVisible.value = false
    await getList()
  } catch (error: any) {
    console.error('添加人员失败:', error)
    const errorMsg = error?.message || error?.response?.data?.msg || '添加失败'
    ElMessage.error(errorMsg)
  } finally {
    addPersonSubmitLoading.value = false
  }
}

// ===================== 导入功能 =====================

/** 打开导入对话框 */
const handleImport = () => {
  importFile.value = null
  importDialogVisible.value = true
}

/** 下载导入模板 */
const handleDownloadTemplate = async () => {
  if (!queryParams.formId) {
    ElMessage.warning('缺少表单ID')
    return
  }
  try {
    const data = await FormSubmissionApi.downloadTemplate(queryParams.formId)
    download.excel(data, `${recruitmentData.value?.title || '培训'}_导入模板.xls`)
    ElMessage.success('模板下载成功')
  } catch (error) {
    console.error('下载模板失败:', error)
    ElMessage.error('下载模板失败')
  }
}

/** 文件选择变化 */
const handleFileChange = (file: any) => {
  importFile.value = file.raw || file
}

/** 文件移除 */
const handleFileRemove = () => {
  importFile.value = null
}

/** 执行导入 */
const doImport = async () => {
  if (!importFile.value) {
    ElMessage.warning('请先选择文件')
    return
  }
  if (!queryParams.formId) {
    ElMessage.warning('缺少表单ID')
    return
  }
  importLoading.value = true
  try {
    const result = await FormSubmissionApi.importExcel(
      importFile.value,
      queryParams.formId!,
      queryParams.bizType || 'training',
      queryParams.bizId!
    )
    const count = result?.data ?? result ?? 0
    ElMessage.success(`导入成功，共导入 ${count} 条记录`)
    importDialogVisible.value = false
    importFile.value = null
    await getList()
  } catch (error: any) {
    console.error('导入失败:', error)
    const errorMsg = error?.message || error?.response?.data?.msg || '导入失败'
    ElMessage.error(errorMsg)
  } finally {
    importLoading.value = false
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

// 导入对话框样式
.import-steps {
  .import-tip {
    margin-bottom: 10px;
    font-size: 14px;
    color: #606266;
  }
  .import-upload {
    margin-top: 10px;
  }
  .upload-icon {
    font-size: 48px;
    color: #c0c4cc;
    margin-bottom: 8px;
  }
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
