<template>
  <ContentWrap>
    <el-form
      ref="queryFormRef"
      class="-mb-15px"
      :model="queryParams"
      :inline="true"
      label-width="88px"
    >
      <el-form-item label="标题" prop="title">
        <el-input
          v-model="queryParams.title"
          placeholder="请输入活动标题"
          clearable
          class="!w-240px"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="允许住宿" prop="needAccommodation">
        <el-select
          v-model="queryParams.needAccommodation"
          placeholder="请选择"
          clearable
          class="!w-240px"
        >
          <el-option :value="true" label="是" />
          <el-option :value="false" label="否" />
        </el-select>
      </el-form-item>
      <el-form-item label="报名表单" prop="registrationFormId">
        <el-select
          v-model="queryParams.registrationFormId"
          placeholder="请选择表单"
          clearable
          filterable
          class="!w-240px"
        >
          <el-option
            v-for="form in formList"
            :key="form.id"
            :label="form.name"
            :value="form.id"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="创建时间" prop="createTime">
        <el-date-picker
          v-model="queryParams.createTime"
          value-format="YYYY-MM-DD HH:mm:ss"
          type="daterange"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          :default-time="[new Date('1 00:00:00'), new Date('1 23:59:59')]"
          class="!w-240px"
        />
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery">
          <Icon icon="ep:search" class="mr-5px" /> 搜索
        </el-button>
        <el-button @click="resetQuery">
          <Icon icon="ep:refresh" class="mr-5px" /> 重置
        </el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <ContentWrap>
    <div class="mb-15px">
      <el-button
        type="primary"
        plain
        @click="openForm('create')"
        v-hasPermi="['fabaosi:activity:create']"
      >
        <Icon icon="ep:plus" class="mr-5px" /> 新增
      </el-button>
      <el-button
        type="danger"
        plain
        :disabled="checkedIds.length === 0"
        @click="handleDeleteBatch"
        v-hasPermi="['fabaosi:activity:delete']"
      >
        <Icon icon="ep:delete" class="mr-5px" /> 批量删除
      </el-button>
      <el-button
        type="success"
        plain
        :loading="exportLoading"
        @click="handleExport"
        v-hasPermi="['fabaosi:activity:export']"
      >
        <Icon icon="ep:download" class="mr-5px" /> 导出
      </el-button>
      <el-button
        type="warning"
        plain
        @click="openBlacklistDialog"
      >
        <Icon icon="ep:warning" class="mr-5px" /> 查看黑名单
      </el-button>
    </div>

    <el-table
      v-loading="loading"
      :data="list"
      :stripe="true"
      :show-overflow-tooltip="true"
      @selection-change="handleRowCheckboxChange"
    >
      <el-table-column type="selection" width="55" />
      <el-table-column label="编号" align="center" prop="id" width="90" />
      <el-table-column label="标题" align="center" prop="title" min-width="180" />
      <el-table-column label="参与人数" align="center" prop="participantCount" width="100">
        <template #default="scope">
          {{ scope.row.participantCount === 0 ? '无限制' : scope.row.participantCount }}
        </template>
      </el-table-column>
      <el-table-column label="允许住宿" align="center" prop="needAccommodation" width="100">
        <template #default="scope">
          <el-tag :type="scope.row.needAccommodation ? 'success' : 'info'">
            {{ scope.row.needAccommodation ? '是' : '否' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="报名表单" align="center" prop="registrationFormId" width="150">
        <template #default="scope">
          {{ getFormName(scope.row.registrationFormId) }}
        </template>
      </el-table-column>
      <el-table-column
        label="创建时间"
        align="center"
        prop="createTime"
        width="180"
        :formatter="dateFormatter"
      />
      <el-table-column label="操作" align="center" fixed="right" width="280">
        <template #default="scope">
          <el-button
            link
            type="success"
            @click="openSubmissionList(scope.row)"
          >
            查看报名
          </el-button>
          <el-button
            link
            type="warning"
            @click="openQrcode(scope.row)"
          >
            二维码
          </el-button>
          <el-button
            link
            type="primary"
            @click="openForm('update', scope.row.id)"
            v-hasPermi="['fabaosi:activity:update']"
          >
            编辑
          </el-button>
          <el-button
            link
            type="danger"
            @click="handleDelete(scope.row.id)"
            v-hasPermi="['fabaosi:activity:delete']"
          >
            删除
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

  <ActivityForm ref="formRef" @success="getList" />
  <ActivityView ref="viewRef" />
  <SubmissionListDialog ref="submissionListRef" />
  <ActivityQrcodeDialog ref="qrcodeDialogRef" />
  <BlacklistDialog ref="blacklistDialogRef" />
</template>

<script lang="ts" setup>
import { dateFormatter } from '@/utils/formatTime'
import download from '@/utils/download'
import { ActivityApi, ActivityVO } from '@/api/fabaosi/activity'
import { FormApi, FormVO } from '@/api/fabaosi/form'
import ActivityForm from './ActivityForm.vue'
import ActivityView from './ActivityView.vue'
import SubmissionListDialog from './SubmissionListDialog.vue'
import ActivityQrcodeDialog from './ActivityQrcodeDialog.vue'
import BlacklistDialog from './BlacklistDialog.vue'

defineOptions({ name: 'FabaosiActivity' })

const message = useMessage()
const { t } = useI18n()

const loading = ref(true)
const total = ref(0)
const list = ref<ActivityVO[]>([])
const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  title: undefined,
  needAccommodation: undefined,
  registrationFormId: undefined,
  createTime: []
})
const queryFormRef = ref()
const exportLoading = ref(false)

// 表单列表
const formList = ref<FormVO[]>([])

/** 加载表单列表 */
const loadFormList = async () => {
  try {
    const data = await FormApi.getPage({ pageNo: 1, pageSize: 200, status: 0 })
    formList.value = data.list || []
  } catch (error) {
    console.error('加载表单列表失败:', error)
  }
}

/** 获取表单名称 */
const getFormName = (formId: number | undefined) => {
  if (!formId) return '-'
  const form = formList.value.find(f => f.id === formId)
  return form ? form.name : '-'
}

/** 查询列表 */
const getList = async () => {
  loading.value = true
  try {
    const data = await ActivityApi.getActivityPage(queryParams)
    list.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

/** 搜索 */
const handleQuery = () => {
  queryParams.pageNo = 1
  getList()
}

/** 重置 */
const resetQuery = () => {
  queryFormRef.value.resetFields()
  handleQuery()
}

/** 新增/修改 */
const formRef = ref()
const openForm = (type: string, id?: number) => {
  formRef.value.open(type, id)
}

/** 查看 */
const viewRef = ref()
const openView = (id: number) => {
  viewRef.value.open(id)
}

/** 查看报名列表 */
const submissionListRef = ref()
const openSubmissionList = (activity: ActivityVO) => {
  submissionListRef.value.open(activity)
}

/** 删除 */
const handleDelete = async (id: number) => {
  try {
    await message.delConfirm()
    await ActivityApi.deleteActivity(id)
    message.success(t('common.delSuccess'))
    await getList()
  } catch {}
}

/** 批量删除 */
const checkedIds = ref<number[]>([])
const handleRowCheckboxChange = (rows: ActivityVO[]) => {
  checkedIds.value = rows.map((row) => row.id!).filter(Boolean)
}

const handleDeleteBatch = async () => {
  try {
    await message.delConfirm()
    await ActivityApi.deleteActivityList(checkedIds.value)
    checkedIds.value = []
    message.success(t('common.delSuccess'))
    await getList()
  } catch {}
}

/** 导出 */
const handleExport = async () => {
  try {
    await message.exportConfirm()
    exportLoading.value = true
    const data = await ActivityApi.exportActivity(queryParams)
    download.excel(data, '活动.xls')
  } catch {
  } finally {
    exportLoading.value = false
  }
}

/** 打开二维码弹窗 */
const qrcodeDialogRef = ref()
const openQrcode = (row: ActivityVO) => {
  qrcodeDialogRef.value.open({ id: row.id!, title: row.title })
}

/** 打开黑名单弹窗 */
const blacklistDialogRef = ref()
const openBlacklistDialog = () => {
  blacklistDialogRef.value.open()
}

onMounted(() => {
  getList()
  loadFormList()
})
</script>
