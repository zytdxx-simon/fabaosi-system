<template>
  <ContentWrap>
    <el-form ref="queryFormRef" class="-mb-15px" :model="queryParams" :inline="true" label-width="88px">
      <el-form-item label="编码" prop="fieldCode">
        <el-input v-model="queryParams.fieldCode" placeholder="请输入字段编码" clearable class="!w-200px"
                  @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="名称" prop="label">
        <el-input v-model="queryParams.label" placeholder="请输入显示名称" clearable class="!w-200px"
                  @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="控件类型" prop="widgetType">
        <el-select v-model="queryParams.widgetType" placeholder="全部" clearable class="!w-200px">
          <el-option v-for="w in WIDGETS" :key="w.value" :value="w.value" :label="w.label" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="全部" clearable class="!w-150px">
          <el-option :value="0" label="启用" />
          <el-option :value="1" label="停用" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery"><Icon icon="ep:search" class="mr-5px" /> 搜索</el-button>
        <el-button @click="resetQuery"><Icon icon="ep:refresh" class="mr-5px" /> 重置</el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <ContentWrap>
    <div class="mb-15px">
      <el-button type="primary" plain @click="openForm('create')" v-hasPermi="['fabaosi:form-field:create']">
        <Icon icon="ep:plus" class="mr-5px" /> 新增
      </el-button>
      <el-button type="danger" plain :disabled="checkedIds.length === 0"
                 @click="handleDeleteBatch" v-hasPermi="['fabaosi:form-field:delete']">
        <Icon icon="ep:delete" class="mr-5px" /> 批量删除
      </el-button>
      <el-button type="success" plain :loading="exportLoading" @click="handleExport"
                 v-hasPermi="['fabaosi:form-field:export']">
        <Icon icon="ep:download" class="mr-5px" /> 导出
      </el-button>
    </div>

    <el-table v-loading="loading" :data="list" :stripe="true" :show-overflow-tooltip="true"
              @selection-change="handleRowCheckboxChange">
      <el-table-column type="selection" width="55" />
      <el-table-column label="编号" align="center" prop="id" width="80" />
      <el-table-column label="编码" align="center" prop="fieldCode" min-width="140" />
      <el-table-column label="显示名称" align="center" prop="label" min-width="140" />
      <el-table-column label="控件类型" align="center" prop="widgetType" width="120">
        <template #default="scope">{{ widgetLabel(scope.row.widgetType) }}</template>
      </el-table-column>
      <el-table-column label="数据类型" align="center" prop="dataType" width="100" />
      <el-table-column label="选项来源" align="center" width="180">
        <template #default="scope">
          <span v-if="scope.row.optionSource === 'DICT'">字典：{{ scope.row.optionDictType }}</span>
          <span v-else-if="scope.row.optionSource === 'MANUAL'">手填</span>
          <span v-else>—</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center" prop="status" width="80">
        <template #default="scope">
          <el-tag :type="scope.row.status === 0 ? 'success' : 'info'">
            {{ scope.row.status === 0 ? '启用' : '停用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="排序" align="center" prop="sort" width="80" />
      <el-table-column label="创建时间" align="center" prop="createTime" width="180" :formatter="dateFormatter" />
      <el-table-column label="操作" align="center" fixed="right" width="150">
        <template #default="scope">
          <el-button link type="primary" @click="openForm('update', scope.row.id)"
                     v-hasPermi="['fabaosi:form-field:update']">编辑</el-button>
          <el-button link type="danger" @click="handleDelete(scope.row.id)"
                     v-hasPermi="['fabaosi:form-field:delete']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <Pagination :total="total" v-model:page="queryParams.pageNo"
                v-model:limit="queryParams.pageSize" @pagination="getList" />
  </ContentWrap>

  <FormFieldDefForm ref="formRef" @success="getList" />
</template>

<script lang="ts" setup>
import { dateFormatter } from '@/utils/formatTime'
import download from '@/utils/download'
import { FormFieldDefApi, FormFieldDefVO } from '@/api/fabaosi/form-field'
import FormFieldDefForm from './FormFieldDefForm.vue'

defineOptions({ name: 'FabaosiFormField' })

const message = useMessage()
const { t } = useI18n()

const WIDGETS = [
  { value: 'INPUT', label: '文本框' },
  { value: 'NUMBER', label: '数字框' },
  { value: 'DATE', label: '日期' },
  { value: 'DATETIME', label: '日期时间' },
  { value: 'SELECT', label: '下拉' },
  { value: 'RADIO', label: '单选' },
  { value: 'CHECKBOX', label: '多选' },
  { value: 'EDITOR', label: '富文本' }
]
const widgetLabel = (v: string) => WIDGETS.find((w) => w.value === v)?.label ?? v

const loading = ref(true)
const total = ref(0)
const list = ref<FormFieldDefVO[]>([])
const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  fieldCode: undefined,
  label: undefined,
  widgetType: undefined,
  status: undefined
})
const queryFormRef = ref()
const exportLoading = ref(false)

const getList = async () => {
  loading.value = true
  try {
    const data = await FormFieldDefApi.getPage(queryParams)
    list.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

const handleQuery = () => { queryParams.pageNo = 1; getList() }
const resetQuery = () => { queryFormRef.value.resetFields(); handleQuery() }

const formRef = ref()
const openForm = (type: string, id?: number) => formRef.value.open(type, id)

const handleDelete = async (id: number) => {
  try {
    await message.delConfirm()
    await FormFieldDefApi.delete(id)
    message.success(t('common.delSuccess'))
    await getList()
  } catch {}
}

const checkedIds = ref<number[]>([])
const handleRowCheckboxChange = (rows: FormFieldDefVO[]) => {
  checkedIds.value = rows.map((r) => r.id!).filter(Boolean)
}
const handleDeleteBatch = async () => {
  try {
    await message.delConfirm()
    await FormFieldDefApi.deleteList(checkedIds.value)
    checkedIds.value = []
    message.success(t('common.delSuccess'))
    await getList()
  } catch {}
}
const handleExport = async () => {
  try {
    await message.exportConfirm()
    exportLoading.value = true
    const data = await FormFieldDefApi.export(queryParams)
    download.excel(data, '基础字段.xls')
  } catch {} finally {
    exportLoading.value = false
  }
}

onMounted(() => { getList() })
</script>
