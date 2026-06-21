<template>
  <ContentWrap>
    <!-- 搜索栏 -->
    <el-form
      ref="queryFormRef"
      :model="queryParams"
      :inline="true"
      class="mb-5px"
    >
      <el-form-item label="姓名" prop="name">
        <el-input
          v-model="queryParams.name"
          placeholder="请输入姓名"
          clearable
          class="!w-200px"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select
          v-model="queryParams.status"
          placeholder="请选择状态"
          clearable
          class="!w-200px"
        >
          <el-option label="待审核" :value="0" />
          <el-option label="已通过" :value="1" />
          <el-option label="已拒绝" :value="2" />
          <el-option label="已完成" :value="3" />
        </el-select>
      </el-form-item>
      <el-form-item class="!mb-0">
        <el-button type="primary" @click="handleQuery">
          <Icon icon="ep:search" class="mr-5px" /> 搜索
        </el-button>
        <el-button @click="resetQuery">
          <Icon icon="ep:refresh" class="mr-5px" /> 重置
        </el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <!-- 列表 -->
  <ContentWrap>
    <el-table
      v-loading="loading"
      :data="auditList"
      :stripe="true"
      :show-overflow-tooltip="true"
      size="small"
      :cell-style="{ padding: '8px 4px' }"
    >
      <el-table-column label="序号" type="index" width="60" align="center" />
      <el-table-column label="姓名" align="center" width="100">
        <template #default="scope">
          <span v-if="scope.row.submitterName">{{ scope.row.submitterName }}</span>
          <span v-else-if="scope.row.valueMap && scope.row.valueMap.name">{{ scope.row.valueMap.name }}</span>
          <span v-else class="text-gray-400">-</span>
        </template>
      </el-table-column>
      <el-table-column label="性别" align="center" width="80">
        <template #default="scope">
          <span v-if="scope.row.valueMap && (scope.row.valueMap.gender || scope.row.valueMap.sex || scope.row.valueMap.xingbie)">
            {{ scope.row.valueMap.gender || scope.row.valueMap.sex || scope.row.valueMap.xingbie }}
          </span>
          <span v-else class="text-gray-400">-</span>
        </template>
      </el-table-column>
      <el-table-column label="法名" align="center" width="100">
        <template #default="scope">
          <span v-if="scope.row.valueMap && (scope.row.valueMap.faming || scope.row.valueMap.nickname || scope.row.valueMap.dharma_name)">
            {{ scope.row.valueMap.faming || scope.row.valueMap.nickname || scope.row.valueMap.dharma_name }}
          </span>
          <span v-else class="text-gray-400">-</span>
        </template>
      </el-table-column>
      <el-table-column label="上报信息类型" align="center" width="120">
        <template #default="scope">
          <span v-if="scope.row.valueMap && (scope.row.valueMap.feedbacktype || scope.row.valueMap.feedback_type || scope.row.valueMap.type)">
            {{ scope.row.valueMap.feedbacktype || scope.row.valueMap.feedback_type || scope.row.valueMap.type }}
          </span>
          <span v-else class="text-gray-400">-</span>
        </template>
      </el-table-column>
      <el-table-column label="上报时间" align="center" width="160">
        <template #default="scope">
          <span v-if="scope.row.valueMap && (scope.row.valueMap.feedbacktime || scope.row.valueMap.feedback_time || scope.row.valueMap.reportTime)">
            {{ scope.row.valueMap.feedbacktime || scope.row.valueMap.feedback_time || scope.row.valueMap.reportTime }}
          </span>
          <span v-else class="text-gray-400">-</span>
        </template>
      </el-table-column>
      <el-table-column label="备注" align="center" min-width="150" show-overflow-tooltip>
        <template #default="scope">
          <span v-if="scope.row.valueMap && (scope.row.valueMap.remark || scope.row.valueMap.beizhu)">
            {{ scope.row.valueMap.remark || scope.row.valueMap.beizhu }}
          </span>
          <span v-else class="text-gray-400">-</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center" prop="status" width="90">
        <template #default="scope">
          <el-tag :type="statusTagType(scope.row.status)">
            {{ scope.row.statusText }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="260" fixed="right">
        <template #default="scope">
          <el-button
            link
            type="primary"
            @click="handleViewDetail(scope.row)"
          >
            查看详情
          </el-button>
          <!-- <el-button
            v-if="scope.row.status === 0 || scope.row.status === 1"
            link
            type="success"
            @click="handleApprove(scope.row)"
          >
            通过
          </el-button> -->
          <el-button
            v-if="scope.row.status === 0 || scope.row.status === 1"
            link
            type="warning"
            @click="handleComplete(scope.row)"
          >
            处理完成
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <Pagination
      :total="total"
      v-model:page="queryParams.pageNo"
      v-model:limit="queryParams.pageSize"
      @pagination="getList"
    />
  </ContentWrap>

  <!-- 详情对话框 -->
  <el-dialog
    v-model="detailVisible"
    title="信息上报详情"
    width="800px"
    :close-on-click-modal="false"
  >
    <el-descriptions :column="2" border class="mb-20px">
      <el-descriptions-item label="姓名">
        <span v-if="detailData.submitterName">{{ detailData.submitterName }}</span>
        <span v-else-if="detailData.valueMap && detailData.valueMap.name">{{ detailData.valueMap.name }}</span>
        <span v-else>-</span>
      </el-descriptions-item>
      <el-descriptions-item label="提交时间">{{ formatDate(detailData.submitTime) }}</el-descriptions-item>
      <el-descriptions-item label="状态">
        <el-tag :type="statusTagType(detailData.status)">
          {{ detailData.statusText }}
        </el-tag>
      </el-descriptions-item>
    </el-descriptions>

    <el-divider content-position="left">上报信息</el-divider>
    <el-descriptions :column="2" border>
      <!-- 动态显示所有字段，排除name（已在上方显示） -->
      <template v-for="(val, key) in detailData.valueMap" :key="key">
        <el-descriptions-item
          v-if="!['name', 'Name', 'xingming'].includes(String(key))"
          :label="getFieldLabel(String(key))"
          :span="2"
        >
          {{ val }}
        </el-descriptions-item>
      </template>
      <el-descriptions-item v-if="!detailData.valueMap || Object.keys(detailData.valueMap).length === 0" label="暂无数据">
        无上报信息
      </el-descriptions-item>
    </el-descriptions>

    <el-divider v-if="detailData.status === 3 && detailData.remark" content-position="left">处理备注</el-divider>
    <el-alert
      v-if="detailData.status === 3 && detailData.remark"
      type="success"
      :closable="false"
      show-icon
    >
      <template #default>
        {{ detailData.remark }}
      </template>
    </el-alert>
  </el-dialog>

  <!-- 处理完成对话框 -->
  <el-dialog
    v-model="completeDialogVisible"
    title="处理完成"
    width="500px"
    :close-on-click-modal="false"
  >
    <el-form label-width="100px">
      <el-form-item label="处理备注">
        <el-input
          v-model="completeRemark"
          type="textarea"
          :rows="4"
          placeholder="请输入处理备注（可选）"
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="completeDialogVisible = false">取消</el-button>
      <el-button
        type="primary"
        :loading="completeLoading"
        @click="doComplete"
      >
        确定
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { FormSubmissionApi } from '@/api/fabaosi/formsubmission'
import { formatDate } from '@/utils/formatTime'

defineOptions({ name: 'FeedbackAudit' })

// 字段 code 到中文标签的映射
const fieldLabelMap: Record<string, string> = {
  name: '姓名', Name: '姓名', xingming: '姓名',
  gender: '性别', sex: '性别', xingbie: '性别',
  mobile: '手机号', Mobile: '手机号', phone: '手机号', Phone: '手机号', shouji: '手机号',
  faming: '法名', nickname: '法名', dhammaname: '法名', dharma_name: '法名',
  feedbacktype: '上报信息类型', feedback_type: '上报信息类型', type: '上报信息类型',
  feedbacktime: '上报时间', feedback_time: '上报时间', reportTime: '上报时间',
  feedback_content: '上报内容', content: '上报内容', neirong: '上报内容',
  remark: '备注', beizhu: '备注',
  address: '地址', dizhi: '地址',
  education: '文化程度', wenhua: '文化程度',
  birthday: '生日', shengri: '生日',
}

const getFieldLabel = (fieldCode: string) => {
  return fieldLabelMap[fieldCode] || fieldCode
}

const loading = ref(false)
const total = ref(0)
const auditList = ref<any[]>([])
const queryFormRef = ref()

const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  name: '',
  status: undefined as number | undefined
})

const statusTagType = (status: number) => {
  switch (status) {
    case 0: return 'info'
    case 1: return 'success'
    case 2: return 'danger'
    case 3: return 'warning'
    default: return 'info'
  }
}

const getList = async () => {
  loading.value = true
  try {
    const data = await FormSubmissionApi.getPage({
      ...queryParams,
      bizType: 'feedback'
    })
    console.log('📋 信息上报列表查询结果:', data)
    if (data.list && data.list.length > 0) {
      console.log('📋 第一条数据的valueMap keys:', Object.keys(data.list[0].valueMap || {}))
      console.log('📋 第一条数据的完整valueMap:', data.list[0].valueMap)
    }
    auditList.value = data.list || []
    total.value = data.total || 0
  } catch (error) {
    console.error('获取信息上报列表失败:', error)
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

// 查看详情
const detailVisible = ref(false)
const detailData = ref<any>({})

const handleViewDetail = async (row: any) => {
  try {
    const data = await FormSubmissionApi.get(row.id)
    detailData.value = data
    detailVisible.value = true
  } catch (error) {
    ElMessage.error('获取详情失败')
  }
}

// 通过
const handleApprove = async (row: any) => {
  try {
    await ElMessageBox.confirm('确定要通过该信息上报吗？', '提示', {
      type: 'warning'
    })
    
    loading.value = true
    await FormSubmissionApi.updateStatus({
      id: row.id,
      status: 1
    })
    
    ElMessage.success('通过成功')
    await getList()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  } finally {
    loading.value = false
  }
}

// 处理完成
const completeDialogVisible = ref(false)
const completeRemark = ref('')
const completeLoading = ref(false)
const currentCompleteId = ref<number | null>(null)

const handleComplete = (row: any) => {
  currentCompleteId.value = row.id
  completeRemark.value = ''
  completeDialogVisible.value = true
}

const doComplete = async () => {
  try {
    completeLoading.value = true
    await FormSubmissionApi.updateStatus({
      id: currentCompleteId.value!,
      status: 3,
      remark: completeRemark.value
    })
    
    ElMessage.success('处理完成')
    completeDialogVisible.value = false
    await getList()
  } catch (error) {
    ElMessage.error('操作失败')
  } finally {
    completeLoading.value = false
  }
}

onMounted(() => {
  getList()
})
</script>

<style scoped>
.text-gray-400 {
  color: #9ca3af;
}
</style>
