<template>
  <el-drawer v-model="visible" :title="title" size="80%" direction="rtl" destroy-on-close>
    <ContentWrap>
      <!-- 字段过滤 -->
      <div class="mb-12px">
        <div class="flex items-center mb-8px">
          <span class="font-bold mr-12px">按字段筛选</span>
          <el-button size="small" @click="addFilter"><Icon icon="ep:plus" /> 添加</el-button>
          <el-button size="small" type="primary" @click="search">查询</el-button>
          <el-button size="small" @click="resetSearch">重置</el-button>
          <el-button size="small" type="success" :loading="exportLoading" @click="onExport">
            <Icon icon="ep:download" /> 导出
          </el-button>
        </div>
        <div v-for="(f, idx) in filters" :key="idx" class="flex items-center gap-8px mb-6px">
          <el-select v-model="f.fieldCode" placeholder="选择字段" class="!w-180px">
            <el-option v-for="fd in detail?.fields ?? []" :key="fd.fieldCode"
                       :label="fd.label" :value="fd.fieldCode" />
          </el-select>
          <el-select v-model="f.op" placeholder="操作" class="!w-120px">
            <el-option label="等于" value="EQ" />
            <el-option label="包含" value="LIKE" />
            <el-option label="≥" value="GE" />
            <el-option label="≤" value="LE" />
            <el-option label="区间" value="BETWEEN" />
          </el-select>
          <el-input v-model="f.value" placeholder="值" class="!w-180px" />
          <el-input v-if="f.op === 'BETWEEN'" v-model="f.value2" placeholder="右值" class="!w-180px" />
          <el-button link type="danger" @click="filters.splice(idx, 1)">删除</el-button>
        </div>
      </div>

      <el-table v-loading="loading" :data="rows" :stripe="true" :show-overflow-tooltip="true">
        <el-table-column label="编号" prop="id" width="80" align="center" />
        <el-table-column label="提交时间" prop="submitTime" width="170" align="center" :formatter="dateFormatter" />
        <el-table-column v-for="fd in detail?.fields ?? []" :key="fd.fieldCode"
                         :label="fd.label" :prop="'valueMap.' + fd.fieldCode" min-width="140" align="center">
          <template #default="scope">
            <span>{{ formatValue(scope.row.valueMap?.[fd.fieldCode]) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" fixed="right" width="100">
          <template #default="scope">
            <el-button link type="danger" @click="onDelete(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <Pagination :total="total" v-model:page="pageNo" v-model:limit="pageSize" @pagination="search" />
    </ContentWrap>
  </el-drawer>
</template>

<script lang="ts" setup>
import download from '@/utils/download'
import { dateFormatter } from '@/utils/formatTime'
import { FormApi, FormVO, FormDetailVO } from '@/api/fabaosi/form'
import { FormSubmissionApi, FieldFilterVO } from '@/api/fabaosi/form-submission'

defineOptions({ name: 'FabaosiSubmissionList' })

const message = useMessage()

const visible = ref(false)
const loading = ref(false)
const exportLoading = ref(false)
const detail = ref<FormDetailVO | null>(null)
const rows = ref<any[]>([])
const total = ref(0)
const pageNo = ref(1)
const pageSize = ref(10)
const filters = ref<FieldFilterVO[]>([])
const formId = ref<number>(0)
const title = computed(() => detail.value ? `提交记录 - ${detail.value.name}` : '提交记录')

const open = async (row: FormVO) => {
  visible.value = true
  formId.value = row.id!
  loading.value = true
  try {
    detail.value = await FormApi.detail(row.id!)
    pageNo.value = 1
    filters.value = []
    await search()
  } finally {
    loading.value = false
  }
}
defineExpose({ open })

const addFilter = () => filters.value.push({ fieldCode: '', op: 'EQ', value: '' })

const search = async () => {
  loading.value = true
  try {
    const data = await FormSubmissionApi.page({
      pageNo: pageNo.value,
      pageSize: pageSize.value,
      formId: formId.value,
      fieldFilters: filters.value.filter((f) => f.fieldCode && f.value !== '')
    })
    rows.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

const resetSearch = () => {
  filters.value = []
  pageNo.value = 1
  search()
}

const onDelete = async (id: number) => {
  try {
    await message.delConfirm()
    await FormSubmissionApi.delete(id)
    message.success('已删除')
    await search()
  } catch {}
}

const onExport = async () => {
  try {
    await message.exportConfirm()
    exportLoading.value = true
    const data = await FormSubmissionApi.exportExcel({
      pageNo: 1,
      pageSize: 99999,
      formId: formId.value,
      fieldFilters: filters.value.filter((f) => f.fieldCode && f.value !== '')
    })
    download.excel(data, (detail.value?.name ?? '提交记录') + '.xls')
  } catch {} finally {
    exportLoading.value = false
  }
}

const formatValue = (v: any) => {
  if (v == null) return ''
  if (Array.isArray(v)) return v.join(', ')
  return String(v)
}
</script>
