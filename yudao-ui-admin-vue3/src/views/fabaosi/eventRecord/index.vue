<template>
  <div class="event-record-container">
    <!-- 搜索区域 -->
    <div class="right-header">
      <span>大事记录列表</span>
    </div>

    <div class="search-wrap">
      <el-form
        :model="queryParams"
        ref="queryFormRef"
        :inline="true"
        label-width="68px"
      >
        <el-form-item label="日期" prop="eventDate">
          <el-date-picker
            v-model="queryParams.eventDate"
            type="date"
            placeholder="选择日期"
            value-format="YYYY-MM-DD"
            clearable
            class="!w-200px"
          />
        </el-form-item>
        <el-form-item label="事务类型" prop="eventType">
          <el-select
            v-model="queryParams.eventType"
            placeholder="请选择事务类型"
            clearable
            class="!w-200px"
          >
            <el-option
              v-for="type in eventTypeList"
              :key="type"
              :label="type"
              :value="type"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="记录内容" prop="content">
          <el-input
            v-model="queryParams.content"
            placeholder="请输入记录内容"
            clearable
            @keyup.enter="handleQuery"
            class="!w-200px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">
            <Icon icon="ep:search" class="mr-5px" /> 搜索
          </el-button>
          <el-button @click="resetQuery">
            <Icon icon="ep:refresh" class="mr-5px" /> 重置
          </el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 列表区域 -->
    <div class="right-table">
      <!-- 操作按钮 -->
      <div class="table-toolbar">
        <el-button
          type="primary"
          @click="openForm('create')"
          v-hasPermi="['fabaosi:event-record:create']"
        >
          <Icon icon="ep:plus" class="mr-5px" /> 新增记录
        </el-button>
        <el-button
          type="primary"
          @click="handleExport"
          :loading="exportLoading"
          v-hasPermi="['fabaosi:event-record:export']"
        >
          <Icon icon="ep:upload" class="mr-5px" /> 导出
        </el-button>
        <el-button
          type="success"
          @click="openImportForm"
          v-hasPermi="['fabaosi:event-record:import']"
        >
          <Icon icon="ep:download" class="mr-5px" /> 导入
        </el-button>
      </div>

      <el-table v-loading="loading" :data="list" :stripe="true" :show-overflow-tooltip="true">
        <el-table-column label="日期" align="center" prop="eventDate" width="120" />
        <el-table-column label="星期" align="center" prop="weekday" width="80" />
        <el-table-column label="周数" align="center" prop="weekNumber" width="80">
          <template #default="{ row }">
            第{{ row.weekNumber }}周
          </template>
        </el-table-column>
        <el-table-column label="事务类型" align="center" prop="eventType" width="120">
          <template #default="{ row }">
            <span>{{ row.eventType }}</span>
          </template>
        </el-table-column>
        <el-table-column label="记录内容" align="center" prop="content" min-width="300" />
        <el-table-column label="标签" align="center" prop="tags" width="200">
          <template #default="{ row }">
            <el-tag
              v-for="(tag, index) in row.tags"
              :key="index"
              class="mr-4px"
              size="small"
            >
              {{ tag }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" width="150" fixed="right">
          <template #default="scope">
            <el-button
              link
              type="primary"
              @click="openForm('update', scope.row.id)"
              v-hasPermi="['fabaosi:event-record:update']"
            >
              编辑
            </el-button>
            <el-button
              link
              type="danger"
              @click="handleDelete(scope.row.id)"
              v-hasPermi="['fabaosi:event-record:delete']"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <Pagination
        :total="total"
        v-model:page="queryParams.pageNo"
        v-model:limit="queryParams.pageSize"
        @pagination="getList"
      />
    </div>
  </div>

  <!-- 大事记录表单弹窗 -->
  <EventRecordForm ref="formRef" @success="getList" />

  <!-- 大事记录导入弹窗 -->
  <EventRecordImportForm ref="importFormRef" @success="getList" />
</template>

<script setup lang="ts" name="FabaosiEventRecord">
import { getEventRecordPage, deleteEventRecord, exportEventRecord, getDistinctEventTypes } from '@/api/fabaosi/eventRecord'
import download from '@/utils/download'
import EventRecordForm from './EventRecordForm.vue'
import EventRecordImportForm from './EventRecordImportForm.vue'

defineOptions({ name: 'FabaosiEventRecord' })

const message = useMessage()
const { t } = useI18n()

const loading = ref(true)
const list = ref([])
const total = ref(0)
const eventTypeList = ref<string[]>([])
const queryParams = ref<any>({
  pageNo: 1,
  pageSize: 10,
  eventDate: undefined,
  eventType: undefined,
  content: undefined,
  tag: undefined,
  status: undefined
})
const queryFormRef = ref()
const exportLoading = ref(false)

/** 加载事务类型列表 */
const loadEventTypes = async () => {
  try {
    eventTypeList.value = await getDistinctEventTypes()
  } catch (e) {
    eventTypeList.value = []
  }
}

/** 查询列表 */
const getList = async () => {
  loading.value = true
  try {
    const data = await getEventRecordPage(queryParams.value)
    list.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

/** 搜索按钮操作 */
const handleQuery = () => {
  queryParams.value.pageNo = 1
  getList()
}

/** 重置按钮操作 */
const resetQuery = () => {
  queryFormRef.value?.resetFields()
  handleQuery()
}

/** 删除按钮操作 */
const handleDelete = async (id: number) => {
  try {
    await message.delConfirm()
    await deleteEventRecord(id)
    message.success(t('common.delSuccess'))
    await getList()
  } catch {}
}

/** 添加/修改操作 */
const formRef = ref()
const openForm = (type: string, id?: number) => {
  formRef.value.open(type, id)
}

/** 导出操作 */
const handleExport = async () => {
  try {
    await message.exportConfirm()
    exportLoading.value = true
    const data = await exportEventRecord(queryParams.value)
    download.excel(data, '大事记录.xls')
  } catch {
  } finally {
    exportLoading.value = false
  }
}

/** 导入操作 */
const importFormRef = ref()
const openImportForm = () => {
  importFormRef.value.open()
}

/** 初始化 */
onMounted(() => {
  getList()
  loadEventTypes()
})
</script>

<style scoped lang="scss">
.event-record-container {
  padding: 20px;
}

.right-header {
  margin-bottom: 10px;
  font-size: 18px;
  font-weight: bold;
}

.search-wrap {
  margin-bottom: 20px;
  padding: 20px;
  background: #fff;
  border-radius: 4px;
}

.right-table {
  padding: 20px;
  background: #fff;
  border-radius: 4px;
}

.table-toolbar {
  margin-bottom: 16px;
}
</style>
