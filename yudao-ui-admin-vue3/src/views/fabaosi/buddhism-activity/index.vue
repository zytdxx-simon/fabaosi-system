<template>
  <ContentWrap>
    <el-form ref="queryFormRef" :inline="true" :model="queryParams" class="-mb-15px" label-width="68px">
      <el-form-item label="标题" prop="title">
        <el-input v-model="queryParams.title" class="!w-240px" clearable placeholder="请输入标题" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="佛事类型" prop="buddhismType">
        <el-select v-model="queryParams.buddhismType" class="!w-160px" clearable placeholder="请选择">
          <el-option v-for="item in typeOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="作者" prop="author">
        <el-input v-model="queryParams.author" class="!w-200px" clearable placeholder="请输入作者" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="时间" prop="startTime">
        <el-date-picker
          v-model="queryParams.startTime"
          type="daterange"
          value-format="YYYY-MM-DD"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          class="!w-240px"
        />
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery"><Icon class="mr-5px" icon="ep:search" />搜索</el-button>
        <el-button @click="resetQuery"><Icon class="mr-5px" icon="ep:refresh" />重置</el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <ContentWrap>
    <div class="mb-15px">
      <el-button v-hasPermi="['fabaosi:buddhism-activity:create']" type="primary" plain @click="openForm('create')">
        <Icon class="mr-5px" icon="ep:plus" />新增
      </el-button>
      <el-button v-hasPermi="['fabaosi:buddhism-activity:delete']" type="danger" plain :disabled="checkedIds.length === 0" @click="handleDeleteBatch">
        <Icon class="mr-5px" icon="ep:delete" />批量删除
      </el-button>
      <el-button v-hasPermi="['fabaosi:buddhism-activity:export']" type="success" plain @click="handleExport">
        <Icon class="mr-5px" icon="ep:download" />导出
      </el-button>
    </div>

    <el-table v-loading="loading" :data="list" :show-overflow-tooltip="true" :stripe="true" @selection-change="handleRowCheckboxChange">
      <el-table-column type="selection" width="55" />
      <el-table-column align="center" label="编号" prop="id" width="90" />
      <el-table-column align="center" label="标题" prop="title" min-width="140" />
      <el-table-column align="center" label="佛事类型" prop="buddhismType" width="120">
        <template #default="scope">
          <el-tag type="info">
            {{ getTypeIcon(scope.row.buddhismType) }} {{ getTypeLabel(scope.row.buddhismType) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column align="center" label="作者" prop="author" width="120" />
      <el-table-column align="center" label="开始时间" prop="startTime" width="120" :formatter="dateFormatter2" />
      <el-table-column align="center" label="结束时间" prop="endTime" width="120" :formatter="dateFormatter2" />
      <el-table-column align="center" label="创建时间" prop="createTime" width="160" :formatter="dateFormatter" />
      <el-table-column align="center" fixed="right" label="操作" width="150">
        <template #default="scope">
          <el-button v-hasPermi="['fabaosi:buddhism-activity:update']" link type="primary" @click="openForm('update', scope.row.id)">编辑</el-button>
          <el-button v-hasPermi="['fabaosi:buddhism-activity:delete']" link type="danger" @click="handleDelete(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <Pagination v-model:limit="queryParams.pageSize" v-model:page="queryParams.pageNo" :total="total" @pagination="getList" />
  </ContentWrap>

  <BuddhismActivityForm ref="formRef" @success="getList" />
</template>

<script lang="ts" setup>
import download from '@/utils/download'
import { dateFormatter, dateFormatter2 } from '@/utils/formatTime'
import { BuddhismActivityApi, BuddhismActivityVO } from '@/api/fabaosi/buddhism-activity'
import BuddhismActivityForm from './BuddhismActivityForm.vue'

defineOptions({ name: 'FabaosiBuddhismActivity' })

const message = useMessage()
const { t } = useI18n()
const loading = ref(true)
const list = ref<BuddhismActivityVO[]>([])
const total = ref(0)
const queryFormRef = ref()

const typeOptions = [
  { value: 'pray', label: '祈福', icon: '🙏' },
  { value: 'deliver', label: '超度', icon: '☸' },
  { value: 'meal', label: '供斋', icon: '🍚' },
  { value: 'temple', label: '建寺', icon: '🏛' },
  { value: 'statue', label: '造像', icon: '🙏' },
  { value: 'print', label: '印经', icon: '📿' },
  { value: 'release', label: '放生', icon: '🕊' },
  { value: 'monk', label: '供僧', icon: '🧘' },
  { value: 'lamp', label: '点灯', icon: '🪔' }
]

const getTypeLabel = (type: string) => {
  const item = typeOptions.find((t) => t.value === type)
  return item ? item.label : type
}

const getTypeIcon = (type: string) => {
  const item = typeOptions.find((t) => t.value === type)
  return item ? item.icon : ''
}

const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  title: undefined as string | undefined,
  buddhismType: undefined as string | undefined,
  author: undefined as string | undefined,
  startTime: undefined as string[] | undefined
})

const getList = async () => {
  loading.value = true
  try {
    const data = await BuddhismActivityApi.getPage(queryParams)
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

const handleDelete = async (id: number) => {
  try {
    await message.delConfirm()
    await BuddhismActivityApi.delete(id)
    message.success(t('common.delSuccess'))
    await getList()
  } catch {}
}

const checkedIds = ref<number[]>([])
const handleRowCheckboxChange = (rows: BuddhismActivityVO[]) => {
  checkedIds.value = rows.map((row) => row.id!).filter(Boolean)
}

const handleDeleteBatch = async () => {
  try {
    await message.delConfirm()
    await BuddhismActivityApi.deleteList(checkedIds.value)
    checkedIds.value = []
    message.success(t('common.delSuccess'))
    await getList()
  } catch {}
}

const handleExport = async () => {
  try {
    await message.exportConfirm()
    const data = await BuddhismActivityApi.export(queryParams)
    download.excel(data, '佛事活动.xls')
  } catch {}
}

onMounted(getList)
</script>
