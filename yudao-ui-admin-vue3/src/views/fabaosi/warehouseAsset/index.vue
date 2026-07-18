<template>
  <div class="warehouse-asset-container">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-form ref="searchFormRef" :inline="true" :model="searchParams" class="compact-search-form">
        <el-form-item label="资产名称" prop="materialName">
          <el-input v-model="searchParams.materialName" placeholder="请输入资产名称" clearable style="width: 150px" />
        </el-form-item>
        <el-form-item label="资产类别" prop="categoryId">
          <el-select v-model="searchParams.categoryId" placeholder="请选择类别" clearable style="width: 130px">
            <el-option v-for="item in flatCategoryList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="购入日期" prop="purchaseDate">
          <el-date-picker
            v-model="purchaseDateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            style="width: 240px"
          />
        </el-form-item>
        <el-form-item label="使用人" prop="userName">
          <el-input v-model="searchParams.userName" placeholder="请输入使用人" clearable style="width: 120px" />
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

    <!-- 库房标签 -->
    <div class="warehouse-tabs">
      <el-tabs v-model="activeWarehouseId" @tab-change="handleWarehouseChange">
        <el-tab-pane
          v-for="wh in warehouseList"
          :key="wh.id"
          :label="wh.warehouseName"
          :name="String(wh.id)"
        />
      </el-tabs>
    </div>

    <!-- 主体内容：左侧类别树 + 右侧列表 -->
    <div class="main-content">
      <!-- 左侧类别树 -->
      <div class="left-tree">
        <div class="tree-header">
          <span>资产类别</span>
          <el-button type="primary" size="small" @click="openCategoryForm('create', 0)"
            v-hasPermi="['fabaosi:warehouse-asset:create']">
            <Icon icon="ep:plus" />
          </el-button>
        </div>
        <div class="tree-wrap">
          <el-tree
            ref="treeRef"
            :data="categoryTree"
            :props="{ children: 'children', label: 'name' }"
            node-key="id"
            :expand-on-click-node="false"
            highlight-current
            @node-click="handleCategoryNodeClick"
          >
            <template #default="{ node, data }">
              <span class="tree-node">
                <span class="tree-node-label">{{ data.name }}</span>
                <span class="tree-node-actions" v-if="data.id > 0">
                  <el-button link type="primary" size="small" @click.stop="openCategoryForm('create', data.id)"
                    v-hasPermi="['fabaosi:warehouse-asset:create']">
                    <Icon icon="ep:plus" />
                  </el-button>
                  <el-button link type="warning" size="small" @click.stop="openCategoryForm('update', data.id)"
                    v-hasPermi="['fabaosi:warehouse-asset:update']">
                    <Icon icon="ep:edit" />
                  </el-button>
                  <el-button link type="danger" size="small" @click.stop="handleDeleteCategory(data.id)"
                    v-hasPermi="['fabaosi:warehouse-asset:delete']">
                    <Icon icon="ep:delete" />
                  </el-button>
                </span>
              </span>
            </template>
          </el-tree>
        </div>
      </div>

      <!-- 右侧资产列表 -->
      <div class="right-list">
        <div class="list-toolbar">
          <el-button type="primary" @click="openAssetForm('create')" v-hasPermi="['fabaosi:warehouse-asset:create']">
            <Icon icon="ep:plus" class="mr-5px" /> 新增资产
          </el-button>
          <el-upload
            :show-file-list="false"
            :before-upload="handleImport"
            accept=".xlsx,.xls"
            style="display: inline-block; margin-left: 10px"
          >
            <el-button type="success" v-hasPermi="['fabaosi:warehouse-asset:import']">
              <Icon icon="ep:upload" class="mr-5px" /> 导入
            </el-button>
          </el-upload>
        </div>
        <el-table
          v-loading="loading"
          :data="assetList"
          :stripe="true"
          :show-overflow-tooltip="true"
        >
          <el-table-column label="序号" align="center" prop="id" width="70" />
          <el-table-column label="资产类别" align="center" prop="categoryName" width="110" />
          <el-table-column label="资产编号" align="center" prop="materialCode" width="110" />
          <el-table-column label="资产名称" align="center" prop="materialName" min-width="120" />
          <el-table-column label="规格/型号" align="center" prop="specification" width="110" />
          <el-table-column label="单价" align="center" prop="unitPrice" width="90">
            <template #default="scope">
              <span v-if="scope.row.unitPrice">¥{{ scope.row.unitPrice }}</span>
            </template>
          </el-table-column>
          <el-table-column label="数量" align="center" prop="quantity" width="70" />
          <el-table-column label="购入日期" align="center" prop="purchaseDate" width="110" />
          <el-table-column label="使用人" align="center" prop="userName" width="90" />
          <el-table-column label="备注" align="center" prop="remark" min-width="120" />
          <el-table-column label="操作" align="center" width="150" fixed="right">
            <template #default="scope">
              <el-button link type="primary" size="small" @click="openChangeForm(scope.row)"
                v-hasPermi="['fabaosi:warehouse-asset:update']">
                变更
              </el-button>
              <el-button link type="info" size="small" @click="openChangeHistory(scope.row)"
                v-hasPermi="['fabaosi:warehouse-asset:query']">
                变更历史
              </el-button>
            </template>
          </el-table-column>
        </el-table>
        <!-- 分页 -->
        <Pagination
          :total="total"
          v-model:page="searchParams.pageNo"
          v-model:limit="searchParams.pageSize"
          @pagination="getAssetList"
        />
      </div>
    </div>
  </div>

  <!-- 资产表单弹窗 -->
  <WarehouseAssetForm ref="assetFormRef" @success="getAssetList" />

  <!-- 变更弹窗 -->
  <WarehouseAssetChange ref="changeFormRef" @success="getAssetList" />

  <!-- 变更历史弹窗 -->
  <WarehouseAssetChangeHistory ref="changeHistoryRef" />

  <!-- 资产类别表单弹窗 -->
  <AssetCategoryForm ref="categoryFormRef" @success="loadCategoryTree" />

  <!-- 导入遮罩层 -->
  <div v-if="importLoading" class="import-overlay">
    <div class="import-overlay-content">
      <el-icon class="is-loading" :size="40"><Loading /></el-icon>
      <span class="import-overlay-text">正在导入，请稍候...</span>
    </div>
  </div>
</template>

<script setup lang="ts" name="FabaosiWarehouseAsset">
import { WarehouseApi, WarehouseVO } from '@/api/fabaosi/warehouse'
import { MaterialCategoryApi, MaterialCategoryVO } from '@/api/fabaosi/materialCategory'
import { WarehouseAssetApi, WarehouseAssetVO } from '@/api/fabaosi/warehouseAsset'
import { Loading } from '@element-plus/icons-vue'
import WarehouseAssetForm from './WarehouseAssetForm.vue'
import WarehouseAssetChange from './WarehouseAssetChange.vue'
import WarehouseAssetChangeHistory from './WarehouseAssetChangeHistory.vue'
import AssetCategoryForm from './AssetCategoryForm.vue'

defineOptions({ name: 'FabaosiWarehouseAsset' })

const message = useMessage()
const { t } = useI18n()

// ========== 库房标签 ==========
const warehouseList = ref<WarehouseVO[]>([])
const activeWarehouseId = ref<string>('')

const loadWarehouseList = async () => {
  const data = await WarehouseApi.getWarehouseSimpleList()
  warehouseList.value = data
  if (data.length > 0 && !activeWarehouseId.value) {
    activeWarehouseId.value = String(data[0].id)
  }
}

const handleWarehouseChange = () => {
  // 切换库房时清空已选类别
  selectedCategoryId.value = undefined
  searchParams.value.categoryId = undefined
  loadCategoryTree()
  getAssetList()
}

// ========== 类别树 ==========
const treeRef = ref()
const categoryTree = ref<MaterialCategoryVO[]>([])
const flatCategoryList = ref<MaterialCategoryVO[]>([])
const selectedCategoryId = ref<number | undefined>(undefined)

const loadCategoryTree = async () => {
  if (!activeWarehouseId.value) return
  const warehouseId = Number(activeWarehouseId.value)
  const data = await MaterialCategoryApi.getWarehouseCategoryTree(warehouseId)
  // 在类别树顶部插入“所有”虚拟节点（id=-2）
  const allNode = { id: -2, name: '所有', parentId: null, sort: 0, children: data } as unknown as MaterialCategoryVO
  categoryTree.value = [allNode]
  // 扁平化类别列表用于搜索下拉（不含虚拟节点）
  flatCategoryList.value = flattenTree(data)
  // 默认展开“所有”节点
  nextTick(() => {
    treeRef.value?.getNode(-2)?.expand()
  })
}

const flattenTree = (nodes: MaterialCategoryVO[]): MaterialCategoryVO[] => {
  const result: MaterialCategoryVO[] = []
  const traverse = (list: MaterialCategoryVO[]) => {
    for (const node of list) {
      result.push(node)
      if (node.children && node.children.length > 0) {
        traverse(node.children)
      }
    }
  }
  traverse(nodes)
  return result
}

const handleCategoryNodeClick = (data: MaterialCategoryVO) => {
  // 点击“所有”时，清除类别筛选，显示全部
  if (data.id === -2) {
    selectedCategoryId.value = undefined
    searchParams.value.categoryId = undefined
  } else {
    selectedCategoryId.value = data.id
    searchParams.value.categoryId = data.id
  }
  getAssetList()
}

// ========== 搜索 ==========
const searchFormRef = ref()
const purchaseDateRange = ref<string[]>([])
const searchParams = ref({
  pageNo: 1,
  pageSize: 10,
  warehouseId: undefined as number | undefined,
  categoryId: undefined as number | undefined,
  materialName: undefined,
  userName: undefined,
  purchaseDateStart: undefined as string | undefined,
  purchaseDateEnd: undefined as string | undefined
})

const handleQuery = () => {
  searchParams.value.pageNo = 1
  if (purchaseDateRange.value && purchaseDateRange.value.length === 2) {
    searchParams.value.purchaseDateStart = purchaseDateRange.value[0]
    searchParams.value.purchaseDateEnd = purchaseDateRange.value[1]
  } else {
    searchParams.value.purchaseDateStart = undefined
    searchParams.value.purchaseDateEnd = undefined
  }
  getAssetList()
}

const resetQuery = () => {
  searchFormRef.value?.resetFields()
  purchaseDateRange.value = []
  selectedCategoryId.value = undefined
  searchParams.value.categoryId = undefined
  searchParams.value.purchaseDateStart = undefined
  searchParams.value.purchaseDateEnd = undefined
  handleQuery()
}

// ========== 资产列表 ==========
const loading = ref(false)
const assetList = ref<WarehouseAssetVO[]>([])
const total = ref(0)

const getAssetList = async () => {
  if (!activeWarehouseId.value) return
  loading.value = true
  searchParams.value.warehouseId = Number(activeWarehouseId.value)
  try {
    const data = await WarehouseAssetApi.getWarehouseAssetPage(searchParams.value)
    assetList.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

// ========== 资产表单 ==========
const assetFormRef = ref()
const openAssetForm = (type: string, id?: number) => {
  assetFormRef.value.open(type, id, Number(activeWarehouseId.value))
}

// ========== 变更 ==========
const changeFormRef = ref()
const openChangeForm = (row: WarehouseAssetVO) => {
  changeFormRef.value.open(row)
}

// ========== 变更历史 ==========
const changeHistoryRef = ref()
const openChangeHistory = (row: WarehouseAssetVO) => {
  changeHistoryRef.value.open(row)
}

// ========== 导入 ==========
const importLoading = ref(false)
const handleImport = async (file: File) => {
  if (!activeWarehouseId.value) {
    message.warning('请先选择库房')
    return false
  }
  importLoading.value = true
  try {
    await WarehouseAssetApi.importWarehouseAsset(Number(activeWarehouseId.value), file)
    message.success('导入成功')
    // 刷新类别树和资产列表（导入可能自动创建了新类别）
    await loadCategoryTree()
    await getAssetList()
  } catch (e) {
    message.error('导入失败')
  } finally {
    importLoading.value = false
  }
  return false
}

// ========== 类别表单 ==========
const categoryFormRef = ref()
const openCategoryForm = (type: string, idOrParentId: number) => {
  if (!activeWarehouseId.value) {
    message.warning('请先选择库房')
    return
  }
  const warehouseId = Number(activeWarehouseId.value)
  if (type === 'create') {
    categoryFormRef.value.open(type, undefined, idOrParentId, warehouseId)
  } else {
    categoryFormRef.value.open(type, idOrParentId, undefined, warehouseId)
  }
}

const handleDeleteCategory = async (id: number) => {
  try {
    await message.delConfirm()
    await MaterialCategoryApi.deleteMaterialCategory(id)
    message.success(t('common.delSuccess'))
    loadCategoryTree()
  } catch {}
}

// ========== 初始化 ==========
onMounted(async () => {
  await loadWarehouseList()
  if (activeWarehouseId.value) {
    await loadCategoryTree()
    await getAssetList()
  }
})
</script>

<style scoped lang="scss">
.warehouse-asset-container {
  display: flex;
  flex-direction: column;
  height: calc(100vh - 150px);
  background: #fff;
}

.search-bar {
  padding: 12px 16px;
  border-bottom: 1px solid var(--el-border-color-lighter);
}

.compact-search-form {
  .el-form-item {
    margin-bottom: 0;
  }
}

.warehouse-tabs {
  padding: 0 16px;
  border-bottom: 1px solid var(--el-border-color-lighter);

  :deep(.el-tabs__header) {
    margin-bottom: 0;
  }
}

.main-content {
  flex: 1;
  display: flex;
  overflow: hidden;
}

.left-tree {
  width: 250px;
  min-width: 250px;
  border-right: 1px solid var(--el-border-color-lighter);
  display: flex;
  flex-direction: column;

  .tree-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 10px 12px;
    border-bottom: 1px solid var(--el-border-color-lighter);
    font-weight: 600;
    font-size: 13px;
  }

  .tree-wrap {
    flex: 1;
    overflow: auto;
    padding: 8px;
  }
}

.right-list {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;

  .list-toolbar {
    padding: 12px 16px;
    border-bottom: 1px solid var(--el-border-color-lighter);
  }

  :deep(.el-table) {
    flex: 1;
  }

  :deep(.pagination) {
    padding: 8px 16px;
  }
}

.tree-node {
  display: flex;
  align-items: center;
  flex: 1;
  min-width: 0;

  .tree-node-label {
    flex: 1;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
    margin-right: 4px;
  }

  .tree-node-actions {
    display: none;
    white-space: nowrap;
  }

  &:hover .tree-node-actions {
    display: inline-flex;
  }
}

:deep(.el-tree-node__content:hover) {
  .tree-node-actions {
    display: inline-flex;
  }
}

.import-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  z-index: 9999;
  display: flex;
  align-items: center;
  justify-content: center;

  .import-overlay-content {
    background: #fff;
    border-radius: 8px;
    padding: 32px 48px;
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 16px;
  }

  .import-overlay-text {
    font-size: 16px;
    color: var(--el-text-color-primary);
  }
}
</style>
