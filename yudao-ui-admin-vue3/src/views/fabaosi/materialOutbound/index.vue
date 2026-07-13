<template>
  <div class="material-outbound-container">
    <div class="material-outbound-right">
      <div class="right-header">
        <span>物资出库列表</span>
      </div>
      <div class="search-wrap">
        <el-form ref="searchFormRef" :inline="true" :model="searchParams" class="compact-search-form">
          <el-form-item label="物资名称" prop="materialName">
            <el-input v-model="searchParams.materialName" placeholder="请输入物资名称" clearable style="width: 150px" />
          </el-form-item>
          <el-form-item label="领用人/购买人" prop="receiverName">
            <el-input v-model="searchParams.receiverName" placeholder="请输入" clearable style="width: 150px" />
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
      <div class="right-table">
        <div class="table-toolbar">
          <el-button type="primary" @click="openForm('create')" v-hasPermi="['fabaosi:material-outbound:create']">
            <Icon icon="ep:plus" class="mr-5px" /> 新增出库
          </el-button>
        </div>
        <el-table
          ref="tableRef"
          v-loading="loading"
          :data="list"
          :stripe="true"
          :border="true"
          :show-overflow-tooltip="true"
          @header-dragend="handleHeaderDragend"
        >
          <el-table-column label="物资名称" align="center" prop="materialName" width="80" resizable />
          <el-table-column label="存放库房" align="center" prop="warehouseName" width="80" resizable />
          <el-table-column label="规格型号" align="center" prop="specification" min-width="90" resizable />
          <el-table-column label="单位" align="center" prop="unit" width="55" resizable />
          <el-table-column label="数量" align="center" prop="quantity" width="60" resizable />
          <el-table-column label="领用人" align="center" prop="receiverName" width="80" resizable />
          <el-table-column label="用途" align="center" prop="purpose" min-width="150" show-overflow-tooltip resizable>
            <template #default="scope">
              <span v-if="scope.row.outboundType === 1">{{ scope.row.purpose || '-' }}</span>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column label="出库时间" align="center" prop="outboundTime" :formatter="dateFormatter" width="150" resizable />
          <el-table-column label="操作" align="center" width="120" fixed="right">
            <template #default="scope">
              <el-button
                link
                type="primary"
                size="small"
                @click="openForm('update', scope.row.id)"
                v-hasPermi="['fabaosi:material-outbound:update']"
              >
                编辑
              </el-button>
              <el-button
                link
                type="danger"
                size="small"
                @click="handleDelete(scope.row.id)"
                v-hasPermi="['fabaosi:material-outbound:delete']"
              >
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
        <!-- 分页 -->
        <Pagination
          :total="total"
          v-model:page="searchParams.pageNo"
          v-model:limit="searchParams.pageSize"
          @pagination="getList"
        />
      </div>
    </div>
  </div>

  <!-- 表单弹窗 -->
  <MaterialOutboundForm ref="formRef" @success="getList" />
</template>

<script setup lang="ts" name="FabaosiMaterialOutbound">
import { dateFormatter } from '@/utils/formatTime'
import { MaterialOutboundApi, MaterialOutboundVO } from '@/api/fabaosi/materialOutbound'
import MaterialOutboundForm from './MaterialOutboundForm.vue'

defineOptions({ name: 'FabaosiMaterialOutbound' })

const message = useMessage()
const { t } = useI18n()

const loading = ref(false)
const list = ref<MaterialOutboundVO[]>([])
const total = ref(0)
const searchFormRef = ref()
const tableRef = ref()
const COLUMN_WIDTH_STORAGE_KEY = 'fabaosi-material-outbound-column-widths'
const searchParams = ref({
  pageNo: 1,
  pageSize: 10,
  outboundType: undefined,
  materialName: undefined,
  receiverName: undefined
})

/** 查询列表 */
const getList = async () => {
  loading.value = true
  try {
    const data = await MaterialOutboundApi.getMaterialOutboundPage(searchParams.value)
    list.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

/** 搜索按钮操作 */
const handleQuery = () => {
  searchParams.value.pageNo = 1
  getList()
}

/** 重置按钮操作 */
const resetQuery = () => {
  searchFormRef.value?.resetFields()
  handleQuery()
}

/** 添加/修改操作 */
const formRef = ref()
const openForm = (type: string, id?: number) => {
  formRef.value.open(type, id)
}

/** 删除按钮操作 */
const handleDelete = async (id: number) => {
  try {
    await message.delConfirm()
    await MaterialOutboundApi.deleteMaterialOutbound(id)
    message.success(t('common.delSuccess'))
    await getList()
  } catch {}
}

/** 初始化 */
onMounted(() => {
  getList()
  applyColumnWidths()
})

/** 列宽拖拽结束，保存到localStorage */
const handleHeaderDragend = (newWidth: number, _oldWidth: number, column: any) => {
  if (!column || !column.property) return
  const widths = loadColumnWidths()
  widths[column.property] = newWidth
  localStorage.setItem(COLUMN_WIDTH_STORAGE_KEY, JSON.stringify(widths))
}

/** 从 localStorage 加载列宽 */
const loadColumnWidths = (): Record<string, number> => {
  try {
    const data = localStorage.getItem(COLUMN_WIDTH_STORAGE_KEY)
    return data ? JSON.parse(data) : {}
  } catch {
    return {}
  }
}

/** 应用保存的列宽 */
const applyColumnWidths = () => {
  nextTick(() => {
    const widths = loadColumnWidths()
    const table = tableRef.value
    if (!table) return
    const columns = table.columns
    for (const col of columns) {
      if (col.property && widths[col.property]) {
        col.width = widths[col.property]
      }
    }
  })
}
</script>

<style scoped lang="scss">
.material-outbound-container {
  display: flex;
  height: calc(100vh - 150px);
  gap: 1px;
  background-color: var(--el-border-color-lighter);
}

.material-outbound-right {
  flex: 1;
  background: #fff;
  display: flex;
  flex-direction: column;

  .right-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 12px 16px;
    border-bottom: 1px solid var(--el-border-color-lighter);
    font-weight: 600;
    font-size: 14px;
  }

  .search-wrap {
    padding: 16px;
    border-bottom: 1px solid var(--el-border-color-lighter);
  }

  .right-table {
    flex: 1;
    overflow: auto;
    padding: 16px;

    .table-toolbar {
      margin-bottom: 16px;
    }
  }
}

.compact-search-form {
  .el-form-item {
    margin-bottom: 0;
  }
}
</style>
