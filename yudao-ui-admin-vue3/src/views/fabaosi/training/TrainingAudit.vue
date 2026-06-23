<template>
  <ContentWrap>
    <!-- 搜索栏 -->
    <el-form ref="queryFormRef" :model="queryParams" :inline="true" class="mb-5px">
      <el-form-item label="姓名" prop="name">
        <el-input v-model="queryParams.name" placeholder="请输入姓名" clearable class="!w-200px" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="手机号" prop="phone">
        <el-input v-model="queryParams.phone" placeholder="请输入手机号" clearable class="!w-200px" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="学修课程" prop="bizId">
        <el-select v-model="queryParams.bizId" placeholder="请选择" clearable class="!w-200px">
          <el-option v-for="course in trainingList" :key="course.id" :label="course.title" :value="course.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择状态" clearable class="!w-200px">
          <el-option label="待审核" :value="0" />
          <el-option label="已通过" :value="1" />
          <el-option label="已拒绝" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item class="!mb-0">
        <el-button type="primary" @click="handleQuery"><Icon icon="ep:search" class="mr-5px" /> 搜索</el-button>
        <el-button @click="resetQuery"><Icon icon="ep:refresh" class="mr-5px" /> 重置</el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <!-- 列表 -->
  <ContentWrap>
    <el-table v-loading="loading" :data="auditList" :stripe="true" :show-overflow-tooltip="true" size="small" :cell-style="{ padding: '8px 4px' }">
      <el-table-column label="序号" type="index" width="60" align="center" />
      <el-table-column label="姓名" align="center" width="100">
        <template #default="scope">
          <span v-if="scope.row.valueMap && scope.row.valueMap.name">{{ scope.row.valueMap.name }}</span>
          <span v-else class="text-gray-400">-</span>
        </template>
      </el-table-column>
      <el-table-column label="性别" align="center" width="70">
        <template #default="scope">
          <span v-if="scope.row.valueMap && scope.row.valueMap.gender">{{ getDisplayLabel('gender', scope.row.valueMap.gender) }}</span>
          <span v-else class="text-gray-400">-</span>
        </template>
      </el-table-column>
      <el-table-column label="法名" align="center" width="100">
        <template #default="scope">
          <span v-if="scope.row.valueMap && scope.row.valueMap.faming">{{ scope.row.valueMap.faming }}</span>
          <span v-else class="text-gray-400">-</span>
        </template>
      </el-table-column>
      <el-table-column label="手机号" align="center" width="130">
        <template #default="scope">
          <span v-if="scope.row.valueMap && scope.row.valueMap.mobile">{{ String(scope.row.valueMap.mobile).split('.')[0] }}</span>
          <span v-else class="text-gray-400">-</span>
        </template>
      </el-table-column>
      <el-table-column label="学修课程" align="center" width="130">
        <template #default="scope">
          <span>{{ getTrainingTitle(scope.row.bizId) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="文化程度" align="center" width="100">
        <template #default="scope">
          <span v-if="scope.row.valueMap && scope.row.valueMap.education">{{ getDisplayLabel('education', scope.row.valueMap.education) }}</span>
          <span v-else class="text-gray-400">-</span>
        </template>
      </el-table-column>
      <el-table-column label="提交时间" align="center" prop="submitTime" width="160">
        <template #default="scope">
          {{ formatDate(scope.row.submitTime) }}
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center" prop="status" width="90">
        <template #default="scope">
          <el-tag :type="scope.row.status === 1 ? 'success' : scope.row.status === 2 ? 'danger' : 'info'">
            {{ scope.row.statusText }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="拒绝原因" align="center" width="120" show-overflow-tooltip>
        <template #default="scope">
          <span v-if="scope.row.status === 2 && scope.row.rejectReason" class="text-danger">{{ scope.row.rejectReason }}</span>
          <span v-else class="text-gray-400">-</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="220" fixed="right">
        <template #default="scope">
          <el-button link type="primary" @click="handleViewDetail(scope.row)">查看详情</el-button>
          <el-button v-if="scope.row.status !== 1" link type="success" @click="handleApprove(scope.row)">通过</el-button>
          <el-button v-if="scope.row.status === 0" link type="danger" @click="handleReject(scope.row)">拒绝</el-button>
        </template>
      </el-table-column>
    </el-table>

    <Pagination :total="total" v-model:page="queryParams.pageNo" v-model:limit="queryParams.pageSize" @pagination="getList" />
  </ContentWrap>

  <!-- 详情对话框 -->
  <el-dialog v-model="detailVisible" title="学修报名详情" width="800px" :close-on-click-modal="false">
    <el-descriptions :column="2" border class="mb-20px">
      <el-descriptions-item label="姓名">
        <span v-if="detailData.valueMap && detailData.valueMap.name">{{ detailData.valueMap.name }}</span>
        <span v-else>-</span>
      </el-descriptions-item>
      <el-descriptions-item label="手机号">
        <span v-if="detailData.valueMap && detailData.valueMap.mobile">{{ String(detailData.valueMap.mobile).split('.')[0] }}</span>
        <span v-else>-</span>
      </el-descriptions-item>
      <el-descriptions-item label="学修课程">{{ getTrainingTitle(detailData.bizId) }}</el-descriptions-item>
      <el-descriptions-item label="提交时间">{{ formatDate(detailData.submitTime) }}</el-descriptions-item>
      <el-descriptions-item label="状态">
        <el-tag :type="detailData.status === 1 ? 'success' : detailData.status === 2 ? 'danger' : 'info'">
          {{ detailData.statusText }}
        </el-tag>
      </el-descriptions-item>
    </el-descriptions>

    <el-divider content-position="left">报名信息</el-divider>
    <el-descriptions :column="2" border>
      <el-descriptions-item v-for="field in detailFields" :key="field.code" :label="field.label">
        <span v-if="detailData.valueMap && detailData.valueMap[field.code]">
          {{ getDisplayLabel(field.code, detailData.valueMap[field.code]) }}
        </span>
        <span v-else>-</span>
      </el-descriptions-item>
    </el-descriptions>

    <el-divider v-if="detailData.status === 2" content-position="left">拒绝信息</el-divider>
    <el-alert v-if="detailData.status === 2 && detailData.rejectReason" type="error" :closable="false" show-icon>
      <template #default>拒绝原因：{{ detailData.rejectReason }}</template>
    </el-alert>
  </el-dialog>

  <!-- 审核对话框 -->
  <el-dialog v-model="auditDialogVisible" :title="auditType === 'approve' ? '通过申请' : '拒绝申请'" width="500px" :close-on-click-modal="false">
    <el-form label-width="100px">
      <el-form-item v-if="auditType === 'reject'" label="拒绝原因" required>
        <el-input v-model="auditReason" type="textarea" :rows="4" placeholder="请输入拒绝原因" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="auditDialogVisible = false">取消</el-button>
      <el-button type="primary" :loading="auditLoading" @click="doAudit">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { FormSubmissionApi } from '@/api/fabaosi/formsubmission'
import { TrainingApi, TrainingVO } from '@/api/fabaosi/training'
import { formatDate } from '@/utils/formatTime'
import { getStrDictOptions } from '@/utils/dict'

defineOptions({ name: 'TrainingAudit' })

const loading = ref(false)
const total = ref(0)
const auditList = ref<any[]>([])
const trainingList = ref<TrainingVO[]>([])
const queryFormRef = ref()

const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  name: '',
  phone: '',
  bizId: undefined as number | undefined,
  status: undefined as number | undefined
})

// 字典映射缓存
const dictCache: Record<string, { label: string; value: string }[]> = {}

const getDisplayLabel = (fieldCode: string, value: any): string => {
  if (!value) return '-'
  // 性别字典
  if (fieldCode === 'gender') {
    const map: Record<string, string> = { '1': '男', '2': '女', 'male': '男', 'female': '女', '男': '男', '女': '女' }
    return map[String(value)] || String(value)
  }
  // 文化程度字典
  if (fieldCode === 'education') {
    if (!dictCache['fabaosi_education']) {
      dictCache['fabaosi_education'] = getStrDictOptions('fabaosi_education') as any
    }
    const opts = dictCache['fabaosi_education']
    const opt = opts.find((o: any) => o.value === String(value))
    return opt ? opt.label : String(value)
  }
  return String(value)
}

// 加载学修课程列表（用于下拉和显示）
const loadTrainingList = async () => {
  try {
    const data = await TrainingApi.getTrainingPage({ pageNo: 1, pageSize: 200 })
    trainingList.value = data.list || []
  } catch (error) {
    console.error('加载学修课程列表失败:', error)
  }
}

const getTrainingTitle = (bizId: number): string => {
  if (!bizId) return '-'
  const course = trainingList.value.find(t => t.id === bizId)
  return course ? course.title : '-'
}

const getList = async () => {
  loading.value = true
  try {
    const data = await FormSubmissionApi.getPage({
      ...queryParams,
      bizType: 'training'
    })
    auditList.value = data.list || []
    total.value = data.total || 0
  } catch (error) {
    console.error('获取学修报名列表失败:', error)
    ElMessage.error('获取列表失败')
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
  handleQuery()
}

// 详情弹层
const detailVisible = ref(false)
const detailData = ref<any>({})

// 详情弹层动态字段（排除已固定显示的字段）
const detailFields = ref<{ code: string; label: string }[]>([])

const handleViewDetail = async (row: any) => {
  try {
    const data = await FormSubmissionApi.get(row.id)
    detailData.value = data
    // 构建动态字段（排除姓名name、手机号mobile、性别gender这些已在固定位置展示的）
    const fixedFields = ['name', 'mobile', 'gender']
    const fields: { code: string; label: string }[] = []
    if (data.valueMap) {
      for (const [code, value] of Object.entries(data.valueMap)) {
        if (!fixedFields.includes(code) && value) {
          fields.push({ code, label: getFieldLabel(code) })
        }
      }
    }
    detailFields.value = fields
    detailVisible.value = true
  } catch (error) {
    ElMessage.error('获取详情失败')
  }
}

const getFieldLabel = (code: string): string => {
  const labelMap: Record<string, string> = {
    faming: '法名',
    age: '年龄',
    birthday: '生日',
    education: '文化程度',
    address: '地址',
    idcard: '身份证号',
    fashiname: '法名',
    volunteerGroup: '报名组',
    experience: '经历',
    remark: '备注'
  }
  return labelMap[code] || code
}

// 审核
const auditDialogVisible = ref(false)
const auditType = ref<'approve' | 'reject'>('approve')
const auditReason = ref('')
const auditLoading = ref(false)
const currentAuditId = ref<number | null>(null)

const handleApprove = async (row: any) => {
  try {
    await ElMessageBox.confirm('确定要通过该学修报名吗？', '提示', { type: 'warning' })
    auditLoading.value = true
    await FormSubmissionApi.updateStatus({ id: row.id, status: 1 })
    ElMessage.success('通过成功')
    await getList()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  } finally {
    auditLoading.value = false
  }
}

const handleReject = (row: any) => {
  currentAuditId.value = row.id
  auditType.value = 'reject'
  auditReason.value = ''
  auditDialogVisible.value = true
}

const doAudit = async () => {
  if (auditType.value === 'reject' && !auditReason.value.trim()) {
    ElMessage.warning('请输入拒绝原因')
    return
  }
  try {
    auditLoading.value = true
    await FormSubmissionApi.updateStatus({
      id: currentAuditId.value!,
      status: auditType.value === 'approve' ? 1 : 2,
      reason: auditReason.value
    })
    ElMessage.success('操作成功')
    auditDialogVisible.value = false
    await getList()
  } catch (error) {
    ElMessage.error('操作失败')
  } finally {
    auditLoading.value = false
  }
}

onMounted(() => {
  loadTrainingList()
  getList()
})
</script>

<style scoped>
.text-gray-400 {
  color: #9ca3af;
}
.text-danger {
  color: #f56c6c;
  font-weight: 500;
}
</style>
