<template>
  <div class="material-inbound-container">
    <div class="material-inbound-right">
      <div class="right-header">
        <span>物资入库列表</span>
      </div>
      <div class="search-wrap">
        <el-form ref="searchFormRef" :inline="true" :model="searchParams" class="compact-search-form">
          <el-form-item label="物资名称" prop="materialName">
            <el-input v-model="searchParams.materialName" placeholder="请输入物资名称" clearable style="width: 150px" />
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
          <el-button type="primary" @click="openForm('create')" v-hasPermi="['fabaosi:material-inbound:create']">
            <Icon icon="ep:plus" class="mr-5px" /> 新增入库
          </el-button>
          <el-button type="success" @click="openStockList">
            <Icon icon="ep:document" class="mr-5px" /> 物资库存清单
          </el-button>
        </div>
        <el-table
          v-loading="loading"
          :data="list"
          :stripe="true"
          :show-overflow-tooltip="true"
        >
          <el-table-column label="物资名称" align="center" prop="materialName" min-width="120">
            <template #default="scope">
              <span>{{ scope.row.materialName }}</span>
              <!-- <el-tag v-if="scope.row.reversed === 1" size="small" type="danger" style="margin-left: 4px; font-size: 11px; transform: scale(0.9);">
                红冲
              </el-tag> -->
            </template>
          </el-table-column>
          <el-table-column label="规格型号" align="center" prop="specification" width="100" />
          <el-table-column label="单位" align="center" prop="unit" width="80" />
          <el-table-column label="采购单价" align="center" prop="purchasePrice" width="100">
            <template #default="scope">
              <span v-if="scope.row.purchasePrice">¥{{ scope.row.purchasePrice }}</span>
            </template>
          </el-table-column>
          <el-table-column label="警戒库存" align="center" prop="warningStock" width="100" />
          <el-table-column label="所属分类" align="center" prop="categoryName" width="120" />
          <el-table-column label="库存数量" align="center" prop="stockQuantity" width="100" />
          <el-table-column label="存放库房" align="center" prop="storageRoom" width="120" />
          <el-table-column label="创建时间" align="center" prop="createTime" :formatter="dateFormatter" width="160" />
          <el-table-column label="操作" align="center" width="160" fixed="right">
            <template #default="scope">
              <el-button
                link
                type="primary"
                size="small"
                @click="openChangeForm(scope.row)"
                v-hasPermi="['fabaosi:material-inbound:update']"
              >
                变更
              </el-button>
              <el-button
                link
                type="info"
                size="small"
                @click="openChangeHistory(scope.row)"
                v-hasPermi="['fabaosi:material-inbound:query']"
              >
                变更记录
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
  <MaterialInboundForm ref="formRef" @success="getList" />
  
  <!-- 变更弹窗 -->
  <MaterialInboundChange ref="changeFormRef" @success="getList" />

  <!-- 变更记录弹窗 -->
  <MaterialInboundChangeHistory ref="changeHistoryRef" />

  <!-- 物资库存清单弹窗 -->
  <MaterialStockList ref="stockListRef" />
</template>

<script setup lang="ts" name="FabaosiMaterialInbound">
import { dateFormatter } from '@/utils/formatTime'
import { MaterialInboundApi, MaterialInboundVO } from '@/api/fabaosi/materialInbound'
import MaterialInboundForm from './MaterialInboundForm.vue'
import MaterialInboundChange from './MaterialInboundChange.vue'
import MaterialInboundChangeHistory from './MaterialInboundChangeHistory.vue'
import MaterialStockList from './MaterialStockList.vue'
import { ElMessageBox } from 'element-plus'

defineOptions({ name: 'FabaosiMaterialInbound' })

const message = useMessage()
const { t } = useI18n()

const loading = ref(false)
const list = ref<MaterialInboundVO[]>([])
const total = ref(0)
const searchFormRef = ref()
const searchParams = ref({
  pageNo: 1,
  pageSize: 10,
  materialName: undefined,
  categoryId: undefined
})

/** 查询列表 */
const getList = async () => {
  loading.value = true
  try {
    const data = await MaterialInboundApi.getMaterialInboundPage(searchParams.value)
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

/** 物资库存清单 */
const stockListRef = ref()
const openStockList = () => {
  stockListRef.value.open()
}

/** 变更操作 */
const changeFormRef = ref()
const openChangeForm = (row: MaterialInboundVO) => {
  changeFormRef.value.open(row)
}

/** 变更记录操作 */
const changeHistoryRef = ref()
const openChangeHistory = (row: MaterialInboundVO) => {
  changeHistoryRef.value.open(row)
}

/** 红冲操作 */
const handleReverse = async (id: number) => {
  try {
    await ElMessageBox.confirm(
      '确定要红冲该入库记录吗？将反向扣减库存数量，操作后不可恢复。',
      '红冲确认',
      { confirmButtonText: '确定红冲', cancelButtonText: '取消', type: 'warning' }
    )
    await MaterialInboundApi.reverseMaterialInbound(id)
    message.success('红冲成功')
    await getList()
  } catch {}
}

/** 初始化 */
onMounted(() => {
  getList()
})
</script>

<style scoped lang="scss">
.material-inbound-container {
  display: flex;
  height: calc(100vh - 150px);
  gap: 1px;
  background-color: var(--el-border-color-lighter);
}

.material-inbound-right {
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
