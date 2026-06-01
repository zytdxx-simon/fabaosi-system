<template>
  <ContentWrap>
    <el-form ref="queryFormRef" class="-mb-15px" :model="queryParams" :inline="true" label-width="88px">
      <el-form-item label="表单名称" prop="name">
        <el-input v-model="queryParams.name" placeholder="请输入名称" clearable class="!w-200px"
                  @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="表单类型" prop="formType">
        <el-select v-model="queryParams.formType" placeholder="全部" clearable class="!w-180px">
          <el-option v-for="d in formTypeOptions" :key="d.value" :label="d.label" :value="d.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="全部" clearable class="!w-150px">
          <el-option :value="0" label="启用" />
          <el-option :value="1" label="停用" />
        </el-select>
      </el-form-item>
      <el-form-item label="创建时间" prop="createTime">
        <el-date-picker v-model="queryParams.createTime" value-format="YYYY-MM-DD HH:mm:ss"
                        type="daterange" start-placeholder="开始" end-placeholder="结束" class="!w-240px" />
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery"><Icon icon="ep:search" class="mr-5px" /> 搜索</el-button>
        <el-button @click="resetQuery"><Icon icon="ep:refresh" class="mr-5px" /> 重置</el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <ContentWrap>
    <div class="mb-15px">
      <el-button type="primary" plain @click="openDesigner()" v-hasPermi="['fabaosi:form:create']">
        <Icon icon="ep:plus" class="mr-5px" /> 新增表单
      </el-button>
      <el-button type="primary" plain @click="openFieldManagement">
        <Icon icon="ep:setting" class="mr-5px" /> 基础字段管理
      </el-button>
      <el-button type="danger" plain :disabled="checkedIds.length === 0"
                 @click="handleDeleteBatch" v-hasPermi="['fabaosi:form:delete']">
        <Icon icon="ep:delete" class="mr-5px" /> 批量删除
      </el-button>
      <!-- <el-button type="success" plain :loading="exportLoading" @click="handleExport"
                 v-hasPermi="['fabaosi:form:export']">
        <Icon icon="ep:download" class="mr-5px" /> 导出
      </el-button> -->
    </div>

    <el-table v-loading="loading" :data="list" :stripe="true" :show-overflow-tooltip="true"
              @selection-change="handleRowCheckboxChange">
      <el-table-column type="selection" width="55" />
      <el-table-column label="编号" align="center" prop="id" width="80" />
      <el-table-column label="表单名称" align="center" prop="name" min-width="180" />
      <el-table-column label="类型" align="center" prop="formType" width="120">
        <template #default="scope">
          <DictTag :type="DICT_TYPE.FABAOSI_FORM_TYPE" :value="scope.row.formType" />
        </template>
      </el-table-column>
      <el-table-column label="备注" align="center" prop="remark" min-width="200" />
      <el-table-column label="状态" align="center" prop="status" width="80">
        <template #default="scope">
          <el-tag :type="scope.row.status === 0 ? 'success' : 'info'">
            {{ scope.row.status === 0 ? '启用' : '停用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="创建人" align="center" prop="creator" width="120" />
      <el-table-column label="创建时间" align="center" prop="createTime" width="180" :formatter="dateFormatter" />
      <el-table-column label="操作" align="center" fixed="right" width="260">
        <template #default="scope">
          <el-button link type="primary" @click="openDesigner(scope.row.id)"
                     v-hasPermi="['fabaosi:form:update']">设计</el-button>
          <!-- <el-button link type="primary" @click="openFill(scope.row.id)">填写</el-button> -->
          <!-- <el-button link type="primary" @click="openSubmissions(scope.row)"
                     v-hasPermi="['fabaosi:form:submission:query']">提交记录</el-button> -->
          <el-button link type="primary" @click="openRelatedActivities(scope.row)">关联活动</el-button>
          <el-button link type="danger" @click="handleDelete(scope.row.id)"
                     v-hasPermi="['fabaosi:form:delete']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <Pagination :total="total" v-model:page="queryParams.pageNo"
                v-model:limit="queryParams.pageSize" @pagination="getList" />
  </ContentWrap>

  <SubmissionList ref="submissionListRef" />
  <FieldManagementDialog ref="fieldManagementDialogRef" />
  <FormRelatedActivitiesDialog ref="relatedActivitiesDialogRef" />
</template>

<script lang="ts" setup>
import { dateFormatter } from '@/utils/formatTime'
import download from '@/utils/download'
import { useRouter } from 'vue-router'
import { FormApi, FormVO } from '@/api/fabaosi/form'
import { DICT_TYPE, getStrDictOptions } from '@/utils/dict'
import SubmissionList from './SubmissionList.vue'
import FieldManagementDialog from '../form-field/FieldManagementDialog.vue'
import FormRelatedActivitiesDialog from './FormRelatedActivitiesDialog.vue'

defineOptions({ name: 'FabaosiForm' })

const router = useRouter()
const message = useMessage()
const { t } = useI18n()

const formTypeOptions = getStrDictOptions(DICT_TYPE.FABAOSI_FORM_TYPE)

const loading = ref(true)
const total = ref(0)
const list = ref<FormVO[]>([])
const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  name: undefined,
  formType: undefined,
  status: undefined,
  createTime: []
})
const queryFormRef = ref()
const exportLoading = ref(false)

const getList = async () => {
  loading.value = true
  try {
    const data = await FormApi.getPage(queryParams)
    list.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

const handleQuery = () => { queryParams.pageNo = 1; getList() }
const resetQuery = () => { queryFormRef.value.resetFields(); handleQuery() }

const openDesigner = (id?: number) => {
  router.push({ name: 'FabaosiFormDesigner', params: { id: id ?? 0 } })
}
const openFill = (id: number) => {
  router.push({ name: 'FabaosiFormFill', params: { id } })
}
const submissionListRef = ref()
const openSubmissions = (row: FormVO) => submissionListRef.value.open(row)

const fieldManagementDialogRef = ref()
const openFieldManagement = () => fieldManagementDialogRef.value.open()

const relatedActivitiesDialogRef = ref()
const openRelatedActivities = (row: FormVO) => relatedActivitiesDialogRef.value.open({ id: row.id!, name: row.name! })

const handleDelete = async (id: number) => {
  try {
    await message.delConfirm()
    await FormApi.delete(id)
    message.success(t('common.delSuccess'))
    await getList()
  } catch {}
}

const checkedIds = ref<number[]>([])
const handleRowCheckboxChange = (rows: FormVO[]) => {
  checkedIds.value = rows.map((r) => r.id!).filter(Boolean)
}
const handleDeleteBatch = async () => {
  try {
    await message.delConfirm()
    await FormApi.deleteList(checkedIds.value)
    checkedIds.value = []
    message.success(t('common.delSuccess'))
    await getList()
  } catch {}
}
const handleExport = async () => {
  try {
    await message.exportConfirm()
    exportLoading.value = true
    const data = await FormApi.export(queryParams)
    download.excel(data, '表单.xls')
  } catch {} finally {
    exportLoading.value = false
  }
}

// 页面挂载时加载列表
onMounted(() => { getList() })

// 页面激活时刷新列表（从设计器返回时）
onActivated(() => { getList() })

// 页面每次进入前都刷新（确保从设计器返回时更新）
onBeforeMount(() => { 
  // 只在不是首次挂载时刷新（避免重复请求）
  if (list.value.length > 0) {
    getList()
  }
})
</script>
