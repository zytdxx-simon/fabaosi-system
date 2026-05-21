<template>
  <ContentWrap>
    <el-form ref="queryFormRef" :inline="true" :model="queryParams" class="-mb-15px" label-width="90px">
      <el-form-item label="联系人" prop="contactName">
        <el-input v-model="queryParams.contactName" class="!w-220px" clearable placeholder="请输入联系人" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="户名" prop="accountName">
        <el-input v-model="queryParams.accountName" class="!w-220px" clearable placeholder="请输入户名" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" class="!w-160px" clearable placeholder="请选择">
          <el-option label="启用" :value="0" />
          <el-option label="停用" :value="1" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery"><Icon class="mr-5px" icon="ep:search" />搜索</el-button>
        <el-button @click="resetQuery"><Icon class="mr-5px" icon="ep:refresh" />重置</el-button>
        <el-button v-hasPermi="['fabaosi:finance-info:create']" plain type="primary" @click="openForm('create')">
          <Icon class="mr-5px" icon="ep:plus" />新增
        </el-button>
        <el-button v-hasPermi="['fabaosi:finance-info:delete']" :disabled="checkedIds.length === 0" plain type="danger" @click="handleDeleteBatch">
          <Icon class="mr-5px" icon="ep:delete" />批量删除
        </el-button>
        <el-button v-hasPermi="['fabaosi:finance-info:export']" plain type="success" @click="handleExport">
          <Icon class="mr-5px" icon="ep:download" />导出
        </el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <ContentWrap>
    <el-table v-loading="loading" :data="list" :show-overflow-tooltip="true" :stripe="true" @selection-change="handleRowCheckboxChange">
      <el-table-column type="selection" width="55" />
      <el-table-column align="center" label="编号" prop="id" width="90" />
      <el-table-column align="center" label="联系人" prop="contactName" min-width="120" />
      <el-table-column align="center" label="电话" prop="contactPhone" min-width="130" />
      <el-table-column align="center" label="户名" prop="accountName" min-width="140" />
      <el-table-column align="center" label="开户行" prop="bankName" min-width="180" />
      <el-table-column align="center" label="账号" prop="bankAccountNo" min-width="160" />
      <el-table-column align="center" label="状态" prop="status" width="90">
        <template #default="scope">
          <el-tag :type="scope.row.status === 0 ? 'success' : 'info'">{{ scope.row.status === 0 ? '启用' : '停用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column align="center" label="创建时间" prop="createTime" width="180" />
      <el-table-column align="center" fixed="right" label="操作" width="150">
        <template #default="scope">
          <el-button v-hasPermi="['fabaosi:finance-info:update']" link type="primary" @click="openForm('update', scope.row.id)">编辑</el-button>
          <el-button v-hasPermi="['fabaosi:finance-info:delete']" link type="danger" @click="handleDelete(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <Pagination v-model:limit="queryParams.pageSize" v-model:page="queryParams.pageNo" :total="total" @pagination="getList" />
  </ContentWrap>

  <FinanceInfoForm ref="formRef" @success="getList" />
</template>

<script lang="ts" setup>
import download from '@/utils/download'
import { FinanceInfoApi, FinanceInfoVO } from '@/api/fabaosi/finance-info'
import FinanceInfoForm from './FinanceInfoForm.vue'

defineOptions({ name: 'FabaosiFinanceInfo' })

const message = useMessage()
const { t } = useI18n()
const loading = ref(true)
const list = ref<FinanceInfoVO[]>([])
const total = ref(0)
const queryFormRef = ref()
const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  contactName: undefined as string | undefined,
  accountName: undefined as string | undefined,
  status: undefined as number | undefined
})

const getList = async () => {
  loading.value = true
  try {
    const data = await FinanceInfoApi.getPage(queryParams)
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
    await FinanceInfoApi.delete(id)
    message.success(t('common.delSuccess'))
    await getList()
  } catch {}
}

const checkedIds = ref<number[]>([])
const handleRowCheckboxChange = (rows: FinanceInfoVO[]) => {
  checkedIds.value = rows.map((row) => row.id!).filter(Boolean)
}

const handleDeleteBatch = async () => {
  try {
    await message.delConfirm()
    await FinanceInfoApi.deleteList(checkedIds.value)
    checkedIds.value = []
    message.success(t('common.delSuccess'))
    await getList()
  } catch {}
}

const handleExport = async () => {
  try {
    await message.exportConfirm()
    const data = await FinanceInfoApi.export(queryParams)
    download.excel(data, '财务信息.xls')
  } catch {}
}

onMounted(getList)
</script>
