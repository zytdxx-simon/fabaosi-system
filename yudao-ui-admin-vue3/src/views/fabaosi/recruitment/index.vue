<template>
  <ContentWrap>
    <el-form ref="queryFormRef" :inline="true" :model="queryParams" class="-mb-15px" label-width="68px">
      <el-form-item label="标题" prop="title">
        <el-input v-model="queryParams.title" class="!w-240px" clearable placeholder="请输入标题" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="招聘类型" prop="recruitType">
        <el-select v-model="queryParams.recruitType" class="!w-160px" clearable placeholder="请选择">
          <el-option label="全职" value="FULL_TIME" />
          <el-option label="兼职" value="PART_TIME" />
        </el-select>
      </el-form-item>
      <el-form-item label="部门" prop="department">
        <el-input v-model="queryParams.department" class="!w-200px" clearable placeholder="请输入部门" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="作者" prop="author">
        <el-input v-model="queryParams.author" class="!w-200px" clearable placeholder="请输入作者" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery"><Icon class="mr-5px" icon="ep:search" />搜索</el-button>
        <el-button @click="resetQuery"><Icon class="mr-5px" icon="ep:refresh" />重置</el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <ContentWrap>
    <div class="mb-15px">
      <el-button v-hasPermi="['fabaosi:recruitment:create']" type="primary" plain @click="openForm('create')">
        <Icon class="mr-5px" icon="ep:plus" />新增
      </el-button>
      <el-button v-hasPermi="['fabaosi:recruitment:delete']" type="danger" plain :disabled="checkedIds.length === 0" @click="handleDeleteBatch">
        <Icon class="mr-5px" icon="ep:delete" />批量删除
      </el-button>
      <el-button v-hasPermi="['fabaosi:recruitment:export']" type="success" plain @click="handleExport">
        <Icon class="mr-5px" icon="ep:download" />导出
      </el-button>
    </div>

    <el-table v-loading="loading" :data="list" :show-overflow-tooltip="true" :stripe="true" @selection-change="handleRowCheckboxChange">
      <el-table-column type="selection" width="55" />
      <el-table-column align="center" label="编号" prop="id" width="90" />
      <el-table-column align="center" label="标题" prop="title" min-width="140" />
      <el-table-column align="center" label="招聘类型" prop="recruitType" width="120">
        <template #default="scope">
          <el-tag v-if="scope.row.recruitType === 'FULL_TIME'" type="success">全职</el-tag>
          <el-tag v-else-if="scope.row.recruitType === 'PART_TIME'" type="warning">兼职</el-tag>
          <el-tag v-else type="info">{{ scope.row.recruitType }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column align="center" label="作者" prop="author" width="120" />
      <el-table-column align="center" label="发布时间" prop="publishTime" width="120" :formatter="dateFormatter2" />
      <el-table-column align="center" label="部门" prop="department" width="120" />
      <el-table-column align="center" label="薪资" prop="salary" width="150" />
      <el-table-column align="center" label="状态" width="90">
        <template #default="scope">
          <el-tag v-if="scope.row.status === 'ENABLE'" type="success">启用</el-tag>
          <el-tag v-else-if="scope.row.status === 'DISABLE'" type="danger">停用</el-tag>
          <el-tag v-else type="info">{{ scope.row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column align="center" label="创建时间" prop="createTime" width="160" :formatter="dateFormatter" />
      <el-table-column align="center" fixed="right" label="操作" width="260">
        <template #default="scope">
          <el-button v-hasPermi="['fabaosi:recruitment:update']" link type="primary" @click="openForm('update', scope.row.id)">编辑</el-button>
          <el-button v-hasPermi="['fabaosi:recruitment:query']" link type="success" @click="openSubmissionList(scope.row)" :disabled="!scope.row.formId">查看应聘</el-button>
          <el-button
            v-if="scope.row.status === 'ENABLE'"
            v-hasPermi="['fabaosi:recruitment:update']"
            link
            type="warning"
            @click="handleUpdateStatus(scope.row.id, 'DISABLE')"
          >
            停用
          </el-button>
          <el-button
            v-else-if="scope.row.status === 'DISABLE'"
            v-hasPermi="['fabaosi:recruitment:update']"
            link
            type="success"
            @click="handleUpdateStatus(scope.row.id, 'ENABLE')"
          >
            启用
          </el-button>
          <el-button v-hasPermi="['fabaosi:recruitment:delete']" link type="danger" @click="handleDelete(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <Pagination v-model:limit="queryParams.pageSize" v-model:page="queryParams.pageNo" :total="total" @pagination="getList" />
  </ContentWrap>

  <RecruitmentForm ref="formRef" @success="getList" />
  <SubmissionListDialog ref="submissionListDialogRef" />
</template>

<script lang="ts" setup>
import download from '@/utils/download'
import { dateFormatter, dateFormatter2 } from '@/utils/formatTime'
import { RecruitmentApi, RecruitmentVO } from '@/api/fabaosi/recruitment'
import { ElMessageBox } from 'element-plus'
import RecruitmentForm from './RecruitmentForm.vue'
import SubmissionListDialog from './SubmissionListDialog.vue'

defineOptions({ name: 'FabaosiRecruitment' })

const message = useMessage()
const { t } = useI18n()
const loading = ref(true)
const list = ref<RecruitmentVO[]>([])
const total = ref(0)
const queryFormRef = ref()

const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  title: undefined as string | undefined,
  recruitType: undefined as string | undefined,
  department: undefined as string | undefined,
  author: undefined as string | undefined
})

const getList = async () => {
  loading.value = true
  try {
    const data = await RecruitmentApi.getRecruitmentPage(queryParams)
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
const openSubmissionList = (row: RecruitmentVO) => {
  submissionListDialogRef.value?.open(row)
}

const handleDelete = async (id: number) => {
  try {
    await message.delConfirm()
    await RecruitmentApi.deleteRecruitment(id)
    message.success(t('common.delSuccess'))
    await getList()
  } catch {}
}

const handleUpdateStatus = async (id: number, status: string) => {
  const statusText = status === 'ENABLE' ? '启用' : '停用'
  try {
    await ElMessageBox.confirm(`确认${statusText}该招聘信息？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await RecruitmentApi.updateStatus(id, status)
    message.success(`${statusText}成功`)
    await getList()
  } catch {}
}

const checkedIds = ref<number[]>([])
const handleRowCheckboxChange = (rows: RecruitmentVO[]) => {
  checkedIds.value = rows.map((row) => row.id!).filter(Boolean)
}

const handleDeleteBatch = async () => {
  try {
    await message.delConfirm()
    await RecruitmentApi.deleteRecruitmentList(checkedIds.value)
    checkedIds.value = []
    message.success(t('common.delSuccess'))
    await getList()
  } catch {}
}

const handleExport = async () => {
  try {
    await message.exportConfirm()
    queryParams.pageSize = 200
    const data = await RecruitmentApi.getRecruitmentPage(queryParams)
    download.excel(data.list || [], '寺院招聘.xls')
  } catch {}
}

onMounted(getList)
</script>
