<template>
  <div class="warehouse-container">
    <div class="warehouse-right">
      <div class="right-header">
        <span>库房管理列表</span>
      </div>
      <div class="search-wrap">
        <el-form ref="searchFormRef" :inline="true" :model="searchParams" class="compact-search-form">
          <el-form-item label="库房编码" prop="warehouseCode">
            <el-input v-model="searchParams.warehouseCode" placeholder="请输入库房编码" clearable style="width: 150px" />
          </el-form-item>
          <el-form-item label="库房名称" prop="warehouseName">
            <el-input v-model="searchParams.warehouseName" placeholder="请输入库房名称" clearable style="width: 150px" />
          </el-form-item>
          <el-form-item label="库房类型" prop="warehouseType">
            <el-select v-model="searchParams.warehouseType" placeholder="请选择" clearable style="width: 120px">
              <el-option label="原料库" value="原料库" />
              <el-option label="半成品库" value="半成品库" />
              <el-option label="成品库" value="成品库" />
              <el-option label="备件库" value="备件库" />
            </el-select>
          </el-form-item>
          <el-form-item label="状态" prop="status">
            <el-select v-model="searchParams.status" placeholder="请选择" clearable style="width: 100px">
              <el-option label="启用" :value="0" />
              <el-option label="停用" :value="1" />
            </el-select>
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
          <el-button type="primary" @click="openForm('create')" v-hasPermi="['fabaosi:warehouse:create']">
            <Icon icon="ep:plus" class="mr-5px" /> 新增库房
          </el-button>
        </div>
        <el-table
          v-loading="loading"
          :data="list"
          :stripe="true"
          :show-overflow-tooltip="true"
        >
          <el-table-column label="库房编码" align="center" prop="warehouseCode" width="120" />
          <el-table-column label="库房名称" align="center" prop="warehouseName" min-width="120" />
          <el-table-column label="库房类型" align="center" prop="warehouseType" width="100" />
          <el-table-column label="位置" align="center" prop="location" width="120" />
          <el-table-column label="负责人" align="center" prop="manager" width="100" />
          <el-table-column label="联系电话" align="center" prop="contactPhone" width="120" />
          <el-table-column label="状态" align="center" prop="status" width="80">
            <template #default="scope">
              <el-tag :type="scope.row.status === 0 ? 'success' : 'danger'">
                {{ scope.row.status === 0 ? '启用' : '停用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="盘点周期(天)" align="center" prop="checkCycle" width="100" />
          <el-table-column label="创建时间" align="center" prop="createTime" :formatter="dateFormatter" width="160" />
          <el-table-column label="操作" align="center" width="220" fixed="right">
            <template #default="scope">
              <el-button
                link
                type="primary"
                size="small"
                @click="openForm('update', scope.row.id)"
                v-hasPermi="['fabaosi:warehouse:update']"
              >
                编辑
              </el-button>
              <el-button
                link
                type="success"
                size="small"
                @click="openMaterialList(scope.row)"
                v-hasPermi="['fabaosi:material-inbound:query']"
              >
                库存清单
              </el-button>
              <el-button
                link
                type="danger"
                size="small"
                @click="handleDelete(scope.row.id)"
                v-hasPermi="['fabaosi:warehouse:delete']"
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
  <WarehouseForm ref="formRef" @success="getList" />

  <!-- 库存清单弹窗 -->
  <WarehouseMaterialList ref="materialListRef" />
</template>

<script setup lang="ts" name="FabaosiWarehouse">
import { dateFormatter } from '@/utils/formatTime'
import { WarehouseApi, WarehouseVO } from '@/api/fabaosi/warehouse'
import WarehouseForm from './WarehouseForm.vue'
import WarehouseMaterialList from './WarehouseMaterialList.vue'

defineOptions({ name: 'FabaosiWarehouse' })

const message = useMessage()
const { t } = useI18n()

const loading = ref(false)
const list = ref<WarehouseVO[]>([])
const total = ref(0)
const searchFormRef = ref()
const searchParams = ref({
  pageNo: 1,
  pageSize: 10,
  warehouseCode: undefined,
  warehouseName: undefined,
  warehouseType: undefined,
  status: undefined
})

/** 查询列表 */
const getList = async () => {
  loading.value = true
  try {
    const data = await WarehouseApi.getWarehousePage(searchParams.value)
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

/** 库存清单操作 */
const materialListRef = ref()
const openMaterialList = (row: WarehouseVO) => {
  materialListRef.value.open(row)
}

/** 删除按钮操作 */
const handleDelete = async (id: number) => {
  try {
    await message.delConfirm()
    await WarehouseApi.deleteWarehouse(id)
    message.success(t('common.delSuccess'))
    await getList()
  } catch {}
}

/** 初始化 */
onMounted(() => {
  getList()
})
</script>

<style scoped lang="scss">
.warehouse-container {
  display: flex;
  height: calc(100vh - 150px);
  gap: 1px;
  background-color: var(--el-border-color-lighter);
}

.warehouse-right {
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
