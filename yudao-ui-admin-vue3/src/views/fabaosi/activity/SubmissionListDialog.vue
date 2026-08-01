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
        border
        class="submission-table"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="序号" type="index" width="60" align="center" />
        
        <!-- 黑名单标记 -->
        <el-table-column label="黑名单" align="center" width="100" resizable>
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
          min-width="150"
          resizable
        >
          <template #default="scope">
            <!-- 注册字段：只读显示 -->
            <span v-if="isRegistrationField(field.fieldCode)">
              {{ formatFieldValue(field, scope.row.valueMap?.[field.fieldCode]) }}
            </span>
            <!-- 其他字段：可编辑 -->
            <template v-else>
              <!-- 单行文本 -->
              <el-input
                v-if="field.widgetType === 'INPUT'"
                v-model="scope.row.valueMap[field.fieldCode]"
                size="small"
                @blur="handleFieldValueChange(scope.row, field, scope.row.valueMap[field.fieldCode])"
              />
              <!-- 多行文本 -->
              <el-input
                v-else-if="field.widgetType === 'TEXTAREA'"
                v-model="scope.row.valueMap[field.fieldCode]"
                type="textarea"
                :rows="2"
                size="small"
                @blur="handleFieldValueChange(scope.row, field, scope.row.valueMap[field.fieldCode])"
              />
              <!-- 数字 -->
              <el-input-number
                v-else-if="field.widgetType === 'NUMBER'"
                v-model="scope.row.valueMap[field.fieldCode]"
                size="small"
                :controls="false"
                @blur="handleFieldValueChange(scope.row, field, scope.row.valueMap[field.fieldCode])"
              />
              <!-- 单选框 -->
              <el-select
                v-else-if="field.widgetType === 'RADIO'"
                v-model="scope.row.valueMap[field.fieldCode]"
                size="small"
                style="width: 100%"
                @change="handleFieldValueChange(scope.row, field, scope.row.valueMap[field.fieldCode])"
              >
                <el-option
                  v-for="item in parseOptions(field)"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
              <!-- 下拉框 -->
              <el-select
                v-else-if="field.widgetType === 'SELECT'"
                v-model="scope.row.valueMap[field.fieldCode]"
                size="small"
                style="width: 100%"
                @change="handleFieldValueChange(scope.row, field, scope.row.valueMap[field.fieldCode])"
              >
                <el-option
                  v-for="item in parseOptions(field)"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
              <!-- 复选框 -->
              <el-select
                v-else-if="field.widgetType === 'CHECKBOX'"
                v-model="scope.row.valueMap[field.fieldCode]"
                size="small"
                multiple
                style="width: 100%"
                @change="handleFieldValueChange(scope.row, field, scope.row.valueMap[field.fieldCode])"
              >
                <el-option
                  v-for="item in parseOptions(field)"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
              <!-- 日期 -->
              <el-date-picker
                v-else-if="field.widgetType === 'DATE'"
                v-model="scope.row.valueMap[field.fieldCode]"
                type="date"
                size="small"
                value-format="YYYY-MM-DD"
                style="width: 100%"
                @change="handleFieldValueChange(scope.row, field, scope.row.valueMap[field.fieldCode])"
              />
              <!-- 日期时间 -->
              <el-date-picker
                v-else-if="field.widgetType === 'DATETIME'"
                v-model="scope.row.valueMap[field.fieldCode]"
                type="datetime"
                size="small"
                value-format="YYYY-MM-DD HH:mm:ss"
                style="width: 100%"
                @change="handleFieldValueChange(scope.row, field, scope.row.valueMap[field.fieldCode])"
              />
              <!-- 默认文本输入 -->
              <el-input
                v-else
                v-model="scope.row.valueMap[field.fieldCode]"
                size="small"
                @blur="handleFieldValueChange(scope.row, field, scope.row.valueMap[field.fieldCode])"
              />
            </template>
          </template>
        </el-table-column>

        <el-table-column label="报名时间" align="center" prop="submitTime" width="180" resizable>
          <template #default="scope">
            {{ formatDate(scope.row.submitTime) }}
          </template>
        </el-table-column>

        <el-table-column label="状态" align="center" prop="status" width="100" resizable>
          <template #default="scope">
            <el-tag :type="scope.row.status === SUBMISSION_STATUS.APPROVED ? 'success' : scope.row.status === SUBMISSION_STATUS.REJECTED ? 'danger' : 'info'">
              {{ scope.row.status === SUBMISSION_STATUS.APPROVED ? '已通过' : scope.row.status === SUBMISSION_STATUS.REJECTED ? '已拒绝' : '待审核' }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="拒绝原因" align="center" min-width="150" resizable>
          <template #default="scope">
            <span v-if="scope.row.status === SUBMISSION_STATUS.REJECTED && scope.row.rejectReason" class="text-danger">
              {{ scope.row.rejectReason }}
            </span>
            <span v-else class="text-gray-400">-</span>
          </template>
        </el-table-column>

        <el-table-column label="操作" align="center" width="180" fixed="right">
          <template #default="scope">
            <el-button
              link
              type="primary"
              @click="handlePrint(scope.row)"
            >
              打印
            </el-button>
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

  <!-- 打印预览对话框 -->
  <el-dialog
    v-model="printDialogVisible"
    title="打印预览"
    width="860px"
    top="3vh"
    :close-on-click-modal="false"
    class="print-preview-dialog"
  >
    <div class="print-preview-wrapper">
      <!-- A4纸张模拟 -->
      <div class="a4-page" ref="printContainerRef">
        <div class="a4-header">
          <h1 class="a4-title">{{ activityData?.title }}</h1>
          <p class="a4-subtitle">报名信息登记表</p>
        </div>
        <div class="a4-meta">
          <div class="a4-meta-item">
            <span class="a4-meta-label">提交时间：</span>
            <span class="a4-meta-value">{{ formatDate(printData.submitTime) }}</span>
          </div>
          <div class="a4-meta-item">
            <span class="a4-meta-label">报名状态：</span>
            <span class="a4-meta-value a4-status" :class="'a4-status-' + printData.status">{{ printData.statusText }}</span>
          </div>
        </div>
        <div class="a4-divider"></div>
        <table class="a4-table">
          <colgroup>
            <col class="a4-col-label" />
            <col class="a4-col-value" />
          </colgroup>
          <tr v-for="(field, index) in printFields" :key="field.fieldCode" :class="{ 'a4-row-even': index % 2 === 0 }">
            <td class="a4-cell-label">{{ field.label }}</td>
            <td class="a4-cell-value">{{ formatPrintValue(field, printData.valueMap?.[field.fieldCode]) }}</td>
          </tr>
        </table>
        <div class="a4-footer">
          <p>打印时间：{{ formatDate(new Date()) }}</p>
        </div>
      </div>
    </div>
    <template #footer>
      <el-button @click="printDialogVisible = false">关闭</el-button>
      <el-button type="primary" @click="doPrint">
        <Icon icon="ep:printer" class="mr-5px" /> 打印
      </el-button>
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

// 打印相关
const printDialogVisible = ref(false)
const printData = ref<any>({})
const printFields = ref<any[]>([])
const printContainerRef = ref<HTMLElement>()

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
    const list = data.list || []
    
    // 处理复选框字段：将JSON字符串转为数组
    list.forEach((row: any) => {
      if (row.valueMap) {
        dynamicColumns.value.forEach(field => {
          if (field.widgetType === 'CHECKBOX' && row.valueMap[field.fieldCode]) {
            const value = row.valueMap[field.fieldCode]
            if (typeof value === 'string') {
              try {
                row.valueMap[field.fieldCode] = JSON.parse(value)
              } catch (e) {
                // 解析失败，保持原值
                row.valueMap[field.fieldCode] = []
              }
            }
          }
        })
      }
    })
    
    submissionList.value = list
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
  
  // 日期/日期时间字段：格式化显示
  if (field.widgetType === 'DATE' || field.widgetType === 'DATETIME') {
    return formatDateFieldValue(value, field.widgetType)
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

/** 格式化日期字段值（用于表格只读显示和打印） */
const formatDateFieldValue = (value: any, widgetType?: string): string => {
  if (!value && value !== 0) return '-'
  
  // 如果是数字（时间戳），转换为日期字符串
  if (typeof value === 'number') {
    const d = new Date(value)
    if (isNaN(d.getTime())) return String(value)
    if (widgetType === 'DATETIME') {
      return d.toLocaleString('zh-CN', { year: 'numeric', month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' })
    }
    return d.toLocaleDateString('zh-CN', { year: 'numeric', month: '2-digit', day: '2-digit' })
  }
  
  const str = String(value)
  
  // 如果包含 T（ISO 格式），截取日期部分
  if (str.includes('T')) {
    if (widgetType === 'DATETIME') {
      return str.replace('T', ' ').substring(0, 16)
    }
    return str.split('T')[0]
  }
  
  // 如果包含空格（已经是日期时间格式），直接返回
  if (str.includes(' ')) {
    if (widgetType === 'DATETIME') return str
    return str.split(' ')[0]
  }
  
  // 如果匹配 yyyy-MM-dd 格式，直接返回
  if (/^\d{4}-\d{2}-\d{2}$/.test(str)) return str
  
  // 其他情况原样返回
  return str
}

/** 判断是否为不可编辑字段（注册字段+额外配置的字段） */
const isRegistrationField = (fieldCode: string): boolean => {
  // 不可编辑的字段列表：
  // 1. 注册时填写的字段：姓名、手机号、性别、法名、生日、学历、地址、学佛经历
  // 2. 额外配置的字段：身份证号
  // 详见：doc/报名列表不可编辑字段配置说明.md
  const readOnlyFields = [
    // 姓名相关
    'name', 'Name', 'NAME', 'xingming', '姓名',
    // 手机号相关
    'mobile', 'Mobile', 'PHONE', 'shouji', '手机号', 'phone',
    // 性别相关
    'gender', 'Gender', 'xingbie', '性别', 'sex', 'Sex', 'SEX',
    // 法名相关
    'nickname', 'Nickname', 'faming', '法名',
    // 生日相关
    'birthday', 'Birthday', 'shengri', '生日',
    // 学历相关
    'education', 'Education', 'xueli', '学历',
    // 地址相关
    'address', 'Address', 'dizhi', '地址',
    // 学佛经历相关
    'buddhistExperience', 'BuddhistExperience', 'xuefojingli', '学佛经历',
    // 身份证号（额外配置）
    'idcard', 'IdCard', 'IDCARD', 'idCard', 'shenfenzheng', '身份证号', '身份证'
  ]
  return readOnlyFields.includes(fieldCode)
}

/** 处理字段值变化 */
const handleFieldValueChange = async (row: any, field: any, newValue: any) => {
  try {
    // 格式化值
    let formattedValue = newValue
    
    // 复选框：数组转JSON字符串
    if (field.widgetType === 'CHECKBOX' && Array.isArray(newValue)) {
      formattedValue = JSON.stringify(newValue)
    }
    
    // 空值处理
    if (formattedValue === undefined || formattedValue === null) {
      formattedValue = ''
    }
    
    // 调用API更新
    await FormSubmissionApi.updateFieldValue(
      row.id,
      field.fieldCode,
      String(formattedValue)
    )
    
    ElMessage.success('修改成功')
  } catch (error) {
    console.error('更新字段值失败:', error)
    ElMessage.error('修改失败，请重试')
    // 失败时重新加载列表恢复数据
    await getList()
  }
}

/** 打印报名信息 */
const handlePrint = (row: any) => {
  printData.value = {
    ...row,
    statusText: row.status === SUBMISSION_STATUS.APPROVED ? '已通过' : 
                 row.status === SUBMISSION_STATUS.REJECTED ? '已拒绝' : '待审核'
  }
  printFields.value = dynamicColumns.value
  printDialogVisible.value = true
}

/** 格式化打印字段值 */
const formatPrintValue = (field: any, value: any) => {
  if (!value && value !== 0) return '-'
  
  // 复选框：解析JSON
  if (field.widgetType === 'CHECKBOX') {
    try {
      const arr = typeof value === 'string' ? JSON.parse(value) : value
      if (Array.isArray(arr)) {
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
  
  // 日期/日期时间字段：格式化显示
  if (field.widgetType === 'DATE' || field.widgetType === 'DATETIME') {
    return formatDateFieldValue(value, field.widgetType)
  }
  
  // 数字类型（手机号、年龄等）：去掉小数点
  if (typeof value === 'number' || (typeof value === 'string' && /^\d+(\.\d+)?$/.test(value))) {
    const numValue = typeof value === 'string' ? parseFloat(value) : value
    if (!isNaN(numValue)) {
      return String(Math.round(numValue as number))
    }
  }
  
  return value
}

/** 执行打印 */
const doPrint = () => {
  const printContent = printContainerRef.value
  if (!printContent) {
    ElMessage.error('打印内容加载失败')
    return
  }
  
  // 创建打印窗口
  const printWindow = window.open('', '_blank')
  if (!printWindow) {
    ElMessage.error('无法打开打印窗口，请检查浏览器设置')
    return
  }
  
  // 构建打印HTML内容
  const activityTitle = activityData.value?.title || ''
  const submitTime = formatDate(printData.value.submitTime)
  const statusText = printData.value.statusText || ''
  const printTime = formatDate(new Date())
  
  // 生成表格行
  const tableRows = printFields.value.map((field: any, index: number) => {
    const fieldLabel = field.label || ''
    const fieldValue = formatPrintValue(field, printData.value.valueMap?.[field.fieldCode]) || '-'
    const rowClass = index % 2 === 0 ? ' class="a4-row-even"' : ''
    return '<tr' + rowClass + '><td class="a4-cell-label">' + fieldLabel + '</td><td class="a4-cell-value">' + fieldValue + '</td></tr>'
  }).join('')
  
  // 构建完整HTML
  const htmlContent = '<!DOCTYPE html>' +
    '<html>' +
    '<head>' +
    '<meta charset="UTF-8">' +
    '<title>打印报名信息</title>' +
    '<style>' +
    '@page { size: A4 portrait; margin: 20mm 18mm; }' +
    '* { box-sizing: border-box; margin: 0; padding: 0; }' +
    'body { font-family: "SimSun", "Microsoft YaHei", sans-serif; font-size: 12pt; color: #222; background: #fff; }' +
    '.a4-page { width: 100%; max-width: 174mm; margin: 0 auto; padding: 0; }' +
    '.a4-header { text-align: center; margin-bottom: 18px; padding-bottom: 14px; border-bottom: 2px solid #333; }' +
    '.a4-title { font-size: 22pt; font-weight: bold; color: #111; margin-bottom: 4px; letter-spacing: 2px; }' +
    '.a4-subtitle { font-size: 14pt; color: #555; letter-spacing: 4px; }' +
    '.a4-meta { display: flex; justify-content: space-between; margin: 12px 0; font-size: 10pt; color: #555; }' +
    '.a4-meta-item { display: flex; }' +
    '.a4-meta-label { color: #888; }' +
    '.a4-meta-value { color: #333; font-weight: 500; }' +
    '.a4-divider { border-top: 1px solid #ccc; margin: 10px 0 16px; }' +
    '.a4-table { width: 100%; border-collapse: collapse; table-layout: fixed; }' +
    '.a4-col-label { width: 30%; }' +
    '.a4-col-value { width: 70%; }' +
    '.a4-table tr { border-bottom: 1px solid #ddd; }' +
    '.a4-table tr.a4-row-even { background-color: #fafafa; }' +
    '.a4-cell-label { padding: 10px 12px; font-size: 11pt; color: #444; font-weight: 500; vertical-align: top; white-space: nowrap; }' +
    '.a4-cell-value { padding: 10px 12px; font-size: 11pt; color: #222; word-break: break-all; }' +
    '.a4-footer { margin-top: 30px; padding-top: 12px; border-top: 1px solid #ccc; font-size: 9pt; color: #999; text-align: right; }' +
    '@media print { body { -webkit-print-color-adjust: exact; print-color-adjust: exact; } }' +
    '</style>' +
    '</head>' +
    '<body>' +
    '<div class="a4-page">' +
    '<div class="a4-header">' +
    '<h1 class="a4-title">' + activityTitle + '</h1>' +
    '<p class="a4-subtitle">报名信息登记表</p>' +
    '</div>' +
    '<div class="a4-meta">' +
    '<div class="a4-meta-item"><span class="a4-meta-label">提交时间：</span><span class="a4-meta-value">' + submitTime + '</span></div>' +
    '<div class="a4-meta-item"><span class="a4-meta-label">报名状态：</span><span class="a4-meta-value">' + statusText + '</span></div>' +
    '</div>' +
    '<div class="a4-divider"></div>' +
    '<table class="a4-table">' +
    '<colgroup><col class="a4-col-label" /><col class="a4-col-value" /></colgroup>' +
    tableRows +
    '</table>' +
    '<div class="a4-footer"><p>打印时间：' + printTime + '</p></div>' +
    '</div>' +
    '<script>window.onload = function() { window.print(); window.close(); }<\/script>' +
    '</body>' +
    '</html>'
  
  // 写入打印窗口
  printWindow.document.write(htmlContent)
  printWindow.document.close()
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

// 打印预览对话框样式
.print-preview-wrapper {
  display: flex;
  justify-content: center;
  background: #e8e8e8;
  border-radius: 4px;
  padding: 20px 16px;
  max-height: calc(85vh - 120px);
  overflow-y: auto;
}

// A4纸张模拟 (210mm x 297mm, 竖向)
.a4-page {
  width: 210mm;
  min-height: 297mm;
  background: #fff;
  padding: 20mm 18mm;
  margin: 0 auto;
  box-shadow: 0 2px 12px rgb(0 0 0 / 15%);
  font-family: "SimSun", "Microsoft YaHei", sans-serif;
  color: #222;
  position: relative;
}

.a4-header {
  text-align: center;
  margin-bottom: 18px;
  padding-bottom: 14px;
  border-bottom: 2px solid #333;
}

.a4-title {
  font-size: 22pt;
  font-weight: bold;
  color: #111;
  margin: 0 0 4px;
  letter-spacing: 2px;
}

.a4-subtitle {
  font-size: 14pt;
  color: #555;
  margin: 0;
  letter-spacing: 4px;
}

.a4-meta {
  display: flex;
  justify-content: space-between;
  margin: 12px 0;
  font-size: 10pt;
  color: #555;
}

.a4-meta-item {
  display: flex;
}

.a4-meta-label {
  color: #888;
}

.a4-meta-value {
  color: #333;
  font-weight: 500;
}

.a4-status-0 {
  color: #e6a23c;
}

.a4-status-1 {
  color: #67c23a;
}

.a4-status-2 {
  color: #f56c6c;
}

.a4-divider {
  border-top: 1px solid #ccc;
  margin: 10px 0 16px;
}

.a4-table {
  width: 100%;
  border-collapse: collapse;
  table-layout: fixed;
}

.a4-col-label {
  width: 30%;
}

.a4-col-value {
  width: 70%;
}

.a4-table tr {
  border-bottom: 1px solid #ddd;
}

.a4-table tr.a4-row-even {
  background-color: #fafafa;
}

.a4-cell-label {
  padding: 10px 12px;
  font-size: 11pt;
  color: #444;
  font-weight: 500;
  vertical-align: top;
  white-space: nowrap;
}

.a4-cell-value {
  padding: 10px 12px;
  font-size: 11pt;
  color: #222;
  word-break: break-all;
}

.a4-footer {
  position: absolute;
  bottom: 20mm;
  left: 18mm;
  right: 18mm;
  padding-top: 12px;
  border-top: 1px solid #ccc;
  font-size: 9pt;
  color: #999;
  text-align: right;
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

// 打印预览对话框全局样式
.print-preview-dialog .el-dialog__body {
  padding: 12px !important;
  overflow: hidden;
}

.print-preview-wrapper::-webkit-scrollbar {
  width: 6px;
}

.print-preview-wrapper::-webkit-scrollbar-thumb {
  background: #c0c0c0;
  border-radius: 3px;
}

.print-preview-wrapper::-webkit-scrollbar-track {
  background: transparent;
}
</style>
