<template>
  <ContentWrap>
    <el-form ref="queryFormRef" :inline="true" :model="queryParams" class="-mb-15px" label-width="68px">
      <el-form-item label="标题" prop="title">
        <el-input v-model="queryParams.title" class="!w-240px" clearable placeholder="请输入标题" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="招募类型" prop="volunteerType">
        <el-select v-model="queryParams.volunteerType" class="!w-200px" clearable placeholder="请选择">
          <el-option
            v-for="item in dictOptions"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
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
      <el-button v-hasPermi="['fabaosi:volunteer-recruit:create']" type="primary" plain @click="openForm('create')">
        <Icon class="mr-5px" icon="ep:plus" />新增
      </el-button>
      <el-button v-hasPermi="['fabaosi:volunteer-recruit:delete']" type="danger" plain :disabled="checkedIds.length === 0" @click="handleDeleteBatch">
        <Icon class="mr-5px" icon="ep:delete" />批量删除
      </el-button>
      <el-button v-hasPermi="['fabaosi:volunteer-recruit:export']" type="success" plain @click="handleExport">
        <Icon class="mr-5px" icon="ep:download" />导出
      </el-button>
    </div>

    <el-table v-loading="loading" :data="list" :show-overflow-tooltip="true" :stripe="true" @selection-change="handleRowCheckboxChange">
      <el-table-column type="selection" width="55" />
      <el-table-column align="center" label="编号" prop="id" width="90" />
      <el-table-column align="center" label="标题" prop="title" min-width="140" />
      <el-table-column align="center" label="招募类型" prop="volunteerType" width="120">
        <template #default="scope">
          {{ dictLabel(scope.row.volunteerType) }}
        </template>
      </el-table-column>
      <el-table-column align="center" label="作者" prop="author" width="120" />
      <el-table-column align="center" label="发布时间" prop="publishTime" width="120" :formatter="dateFormatter2" />
      <el-table-column align="center" label="部门" prop="department" width="120" />
      <el-table-column align="center" label="关联表单" prop="formName" width="150">
        <template #default="scope">
          <span v-if="scope.row.formName">{{ scope.row.formName }}</span>
          <span v-else class="text-gray-400">-</span>
        </template>
      </el-table-column>
      <el-table-column align="center" label="创建时间" prop="createTime" width="160" :formatter="dateFormatter" />
      <el-table-column align="center" fixed="right" label="操作" width="260">
        <template #default="scope">
          <el-button v-hasPermi="['fabaosi:volunteer-recruit:update']" link type="primary" @click="openForm('update', scope.row.id)">编辑</el-button>
          <el-button v-hasPermi="['fabaosi:volunteer-recruit:query']" link type="success" @click="openSubmissionList(scope.row)" :disabled="!scope.row.formId">查看招募</el-button>
          <el-button v-hasPermi="['fabaosi:volunteer-recruit:delete']" link type="danger" @click="handleDelete(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <Pagination v-model:limit="queryParams.pageSize" v-model:page="queryParams.pageNo" :total="total" @pagination="getList" />
  </ContentWrap>

  <VolunteerRecruitForm ref="formRef" @success="getList" />
  <SubmissionListDialog ref="submissionListDialogRef" />
</template>

<script lang="ts" setup>
import download from '@/utils/download'
import { dateFormatter, dateFormatter2 } from '@/utils/formatTime'
import { VolunteerRecruitApi, VolunteerRecruitVO } from '@/api/fabaosi/volunteer-recruit'
import VolunteerRecruitForm from './VolunteerRecruitForm.vue'
import SubmissionListDialog from '../recruitment/SubmissionListDialog.vue'
import { getStrDictOptions } from '@/utils/dict'

defineOptions({ name: 'FabaosiVolunteerRecruit' })

const message = useMessage()
const { t } = useI18n()
const loading = ref(true)
const list = ref<VolunteerRecruitVO[]>([])
const total = ref(0)
const queryFormRef = ref()
const dictOptions = ref<{ label: string; value: string }[]>([])

const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  title: undefined as string | undefined,
  volunteerType: undefined as string | undefined,
  department: undefined as string | undefined,
  author: undefined as string | undefined
})

const loadDictOptions = () => {
  dictOptions.value = getStrDictOptions('volunteer_recruit_type') as any
}

const dictLabel = (val: string) => {
  const item = dictOptions.value.find((d) => d.value === val)
  return item ? item.label : val || '-'
}

const getList = async () => {
  loading.value = true
  try {
    const data = await VolunteerRecruitApi.getVolunteerRecruitPage(queryParams)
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
const openSubmissionList = (row: VolunteerRecruitVO) => {
  submissionListDialogRef.value?.open(row, 'volunteer', '报名')
}

const handleDelete = async (id: number) => {
  try {
    await message.delConfirm()
    await VolunteerRecruitApi.deleteVolunteerRecruit(id)
    message.success(t('common.delSuccess'))
    await getList()
  } catch {}
}

const checkedIds = ref<number[]>([])
const handleRowCheckboxChange = (rows: VolunteerRecruitVO[]) => {
  checkedIds.value = rows.map((row) => row.id!).filter(Boolean)
}

const handleDeleteBatch = async () => {
  try {
    await message.delConfirm()
    await VolunteerRecruitApi.deleteVolunteerRecruitList(checkedIds.value)
    checkedIds.value = []
    message.success(t('common.delSuccess'))
    await getList()
  } catch {}
}

const handleExport = async () => {
  try {
    await message.exportConfirm()
    queryParams.pageSize = 200
    const data = await VolunteerRecruitApi.getVolunteerRecruitPage(queryParams)
    download.excel(data.list || [], '志工招募.xls')
  } catch {}
}

onMounted(() => {
  loadDictOptions()
  getList()
})
</script>
