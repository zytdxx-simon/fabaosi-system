<template>
  <ContentWrap>
    <el-form ref="queryFormRef" :inline="true" :model="queryParams" class="-mb-15px" label-width="68px">
      <el-form-item label="标题" prop="title">
        <el-input v-model="queryParams.title" class="!w-240px" clearable placeholder="请输入标题" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="级别" prop="level">
        <el-select v-model="queryParams.level" class="!w-200px" clearable placeholder="请选择">
          <el-option label="入门级" value="入门级" />
          <el-option label="进阶级" value="进阶级" />
          <el-option label="实修级" value="实修级" />
          <el-option label="高级" value="高级" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" class="!w-200px" clearable placeholder="请选择">
          <el-option label="启用" value="ENABLE" />
          <el-option label="停用" value="DISABLE" />
        </el-select>
      </el-form-item>
      <el-form-item label="报名状态" prop="openRegistration">
        <el-select v-model="queryParams.openRegistration" class="!w-200px" clearable placeholder="请选择">
          <el-option label="开放报名" value="OPEN" />
          <el-option label="关闭报名" value="CLOSED" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery"><Icon class="mr-5px" icon="ep:search" />搜索</el-button>
        <el-button @click="resetQuery"><Icon class="mr-5px" icon="ep:refresh" />重置</el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <ContentWrap>
    <div class="mb-15px">
      <el-button v-hasPermi="['fabaosi:training:create']" type="primary" plain @click="openForm('create')">
        <Icon class="mr-5px" icon="ep:plus" />新增
      </el-button>
    </div>

    <el-table v-loading="loading" :data="list" :show-overflow-tooltip="true" :stripe="true">
      <el-table-column align="center" label="编号" prop="id" width="80" />
      <el-table-column align="center" label="标题" prop="title" min-width="140" />
      <el-table-column align="center" label="副标题" prop="subtitle" min-width="120" />
      <el-table-column align="center" label="级别" prop="level" width="90" />
      <el-table-column align="center" label="学修时长" prop="duration" width="100" />
      <el-table-column align="center" label="学修周期" prop="schedule" width="150" />
      <el-table-column align="center" label="人数限制" prop="maxParticipants" width="90" />
      <el-table-column align="center" label="已报名" prop="currentParticipants" width="80" />
      <el-table-column align="center" label="主题色" prop="theme" width="80">
        <template #default="scope">
          <el-tag :type="themeTagType(scope.row.theme)">{{ scope.row.theme }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column align="center" label="排序" prop="sort" width="70" />
      <el-table-column align="center" label="关联表单" prop="formName" width="150">
        <template #default="scope">
          <span v-if="scope.row.formName">{{ scope.row.formName }}</span>
          <span v-else class="text-gray-400">-</span>
        </template>
      </el-table-column>
      <el-table-column align="center" label="状态" width="90">
        <template #default="scope">
          <el-tag v-if="scope.row.status === 'ENABLE'" type="success">启用</el-tag>
          <el-tag v-else-if="scope.row.status === 'DISABLE'" type="danger">停用</el-tag>
        </template>
      </el-table-column>
      <el-table-column align="center" label="报名状态" width="100">
        <template #default="scope">
          <el-tag v-if="scope.row.openRegistration === 'OPEN'" type="success">开放报名</el-tag>
          <el-tag v-else-if="scope.row.openRegistration === 'CLOSED'" type="info">关闭报名</el-tag>
        </template>
      </el-table-column>
      <el-table-column align="center" label="创建时间" prop="createTime" width="160" :formatter="dateFormatter" />
      <el-table-column align="center" fixed="right" label="操作" width="280">
        <template #default="scope">
          <el-button v-hasPermi="['fabaosi:training:update']" link type="primary" @click="openForm('update', scope.row.id)">编辑</el-button>
          <el-button v-hasPermi="['fabaosi:training:query']" link type="success" @click="openSubmissionList(scope.row)" :disabled="!scope.row.formId">查看报名</el-button>
          <!-- <el-button v-if="scope.row.status === 'ENABLE'" v-hasPermi="['fabaosi:training:update']" link type="warning" @click="handleUpdateStatus(scope.row.id, 'DISABLE')">停用</el-button> -->
          <!-- <el-button v-if="scope.row.status === 'DISABLE'" v-hasPermi="['fabaosi:training:update']" link type="success" @click="handleUpdateStatus(scope.row.id, 'ENABLE')">启用</el-button> -->
          <el-button v-hasPermi="['fabaosi:training:delete']" link type="danger" @click="handleDelete(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <Pagination v-model:limit="queryParams.pageSize" v-model:page="queryParams.pageNo" :total="total" @pagination="getList" />
  </ContentWrap>

  <TrainingForm ref="formRef" @success="getList" />
  <SubmissionListDialog ref="submissionListDialogRef" />
</template>

<script lang="ts" setup>
import { dateFormatter } from '@/utils/formatTime'
import { TrainingApi, TrainingVO } from '@/api/fabaosi/training'
import TrainingForm from './TrainingForm.vue'
import SubmissionListDialog from '../recruitment/SubmissionListDialog.vue'
import { ElMessageBox } from 'element-plus'

defineOptions({ name: 'FabaosiTraining' })

const message = useMessage()
const { t } = useI18n()
const loading = ref(true)
const list = ref<TrainingVO[]>([])
const total = ref(0)
const queryFormRef = ref()

const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  title: undefined as string | undefined,
  level: undefined as string | undefined,
  status: undefined as string | undefined,
  openRegistration: undefined as string | undefined
})

const getList = async () => {
  loading.value = true
  try {
    const data = await TrainingApi.getTrainingPage(queryParams)
    list.value = data.list || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  queryParams.pageNo = 1
  getList()
}

const resetQuery = () => {
  queryFormRef.value.resetFields()
  handleQuery()
}

const formRef = ref()
const openForm = (type: string, id?: number) => formRef.value.open(type, id)

const submissionListDialogRef = ref()
  const openSubmissionList = (row: TrainingVO) => {
  submissionListDialogRef.value?.open(row, 'training', '报名')
}

const handleUpdateStatus = async (id: number, status: string) => {
  const statusText = status === 'ENABLE' ? '启用' : '停用'
  try {
    await ElMessageBox.confirm(`确认${statusText}该学修课程？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await TrainingApi.updateStatus(id, status)
    message.success(`${statusText}成功`)
    await getList()
  } catch {}
}

const handleDelete = async (id: number) => {
  try {
    await message.delConfirm()
    await TrainingApi.deleteTraining(id)
    message.success(t('common.delSuccess'))
    await getList()
  } catch {}
}

const themeTagType = (theme: string) => {
  const map: Record<string, string> = { green: 'success', yellow: 'warning', blue: '', pink: 'danger' }
  return map[theme] || ''
}

onMounted(() => {
  getList()
})
</script>
