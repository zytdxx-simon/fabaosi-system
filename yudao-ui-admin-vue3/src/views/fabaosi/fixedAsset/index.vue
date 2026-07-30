<template>
  <div class="fixed-asset-container">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-form ref="searchFormRef" :inline="true" :model="searchParams" class="compact-search-form">
        <el-form-item label="资产名称" prop="assetName">
          <el-input v-model="searchParams.assetName" placeholder="请输入资产名称" clearable style="width: 150px" />
        </el-form-item>
        <el-form-item label="规格型号" prop="specification">
          <el-input v-model="searchParams.specification" placeholder="请输入规格型号" clearable style="width: 130px" />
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

    <!-- 主体内容：左侧分类树 + 右侧列表 -->
    <div class="main-content">
      <!-- 左侧资产分类树 -->
      <div class="left-tree">
        <div class="tree-header">
          <span>资产分类</span>
          <el-button type="primary" size="small" @click="openCategoryForm('create', 0)"
            v-hasPermi="['fabaosi:fixed-asset-category:create']">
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
                    v-hasPermi="['fabaosi:fixed-asset-category:create']">
                    <Icon icon="ep:plus" />
                  </el-button>
                  <el-button link type="warning" size="small" @click.stop="openCategoryForm('update', data.id)"
                    v-hasPermi="['fabaosi:fixed-asset-category:update']">
                    <Icon icon="ep:edit" />
                  </el-button>
                  <el-button link type="danger" size="small" @click.stop="handleDeleteCategory(data.id)"
                    v-hasPermi="['fabaosi:fixed-asset-category:delete']">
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
          <el-button type="primary" @click="openAssetForm('create')" v-hasPermi="['fabaosi:fixed-asset:create']">
            <Icon icon="ep:plus" class="mr-5px" /> 新增资产
          </el-button>
          <el-upload
            :show-file-list="false"
            :before-upload="handleImport"
            accept=".xlsx,.xls"
            style="display: inline-block; margin-left: 10px"
            :disabled="importLoading"
          >
            <el-button type="success" :loading="importLoading" v-hasPermi="['fabaosi:fixed-asset:import']">
              <Icon icon="ep:upload" class="mr-5px" /> {{ importLoading ? '导入中...' : '导入' }}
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
          <el-table-column label="所在部门" align="center" prop="deptName" width="120" />
          <el-table-column label="所属类别" align="center" prop="categoryName" width="120" />
          <el-table-column label="资产编号" align="center" prop="assetCode" width="110" />
          <el-table-column label="资产名称" align="center" prop="assetName" min-width="120" />
          <el-table-column label="规格/型号" align="center" prop="specification" width="110" />
          <el-table-column label="单价（元）" align="center" prop="unitPrice" width="100">
            <template #default="scope">
              <span v-if="scope.row.unitPrice">¥{{ scope.row.unitPrice }}</span>
            </template>
          </el-table-column>
          <el-table-column label="数量" align="center" prop="quantity" width="70" />
          <el-table-column label="购入日期" align="center" prop="purchaseDate" width="110" />
          <el-table-column label="使用/保管地点" align="center" prop="location" width="120" />
          <el-table-column label="使用人/保管人" align="center" prop="userName" width="110" />
          <el-table-column label="交接日期" align="center" prop="handoverDate" width="110" />
          <el-table-column label="监管人" align="center" prop="supervisor" width="100" />
          <el-table-column label="备注" align="center" prop="remark" min-width="120" />
          <el-table-column label="操作" align="center" width="150" fixed="right">
            <template #default="scope">
              <el-button link type="primary" size="small" @click="openChangeForm(scope.row)"
                v-hasPermi="['fabaosi:fixed-asset:change']">
                变更
              </el-button>
              <el-button link type="info" size="small" @click="openChangeHistory(scope.row)"
                v-hasPermi="['fabaosi:fixed-asset:change-history']">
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
  <FixedAssetForm ref="assetFormRef" @success="getAssetList" />

  <!-- 变更弹窗 -->
  <FixedAssetChange ref="changeFormRef" @success="getAssetList" />

  <!-- 变更历史弹窗 -->
  <FixedAssetChangeHistory ref="changeHistoryRef" />

  <!-- 分类表单弹窗 -->
  <FixedAssetCategoryForm ref="categoryFormRef" @success="loadCategoryTree" />
</template>

<script setup lang="ts" name="FabaosiFixedAsset">
import { FixedAssetCategoryApi, FixedAssetCategoryVO } from '@/api/fabaosi/fixedAssetCategory'
import { getFixedAssetPage, FixedAssetVO, importFixedAssetSingleSheet } from '@/api/fabaosi/fixedAsset'
import FixedAssetForm from './FixedAssetForm.vue'
import FixedAssetChange from './FixedAssetChange.vue'
import FixedAssetChangeHistory from './FixedAssetChangeHistory.vue'
import FixedAssetCategoryForm from './FixedAssetCategoryForm.vue'

defineOptions({ name: 'FabaosiFixedAsset' })

const message = useMessage()
const { t } = useI18n()

// ========== 分类树 ==========
const treeRef = ref()
const categoryTree = ref<FixedAssetCategoryVO[]>([])
const selectedCategoryId = ref<number | undefined>(undefined)

const loadCategoryTree = async () => {
  const data = await FixedAssetCategoryApi.getFixedAssetCategoryTree()
  // 构建虚拟节点："所有"为顶级
  const allNode = { id: -1, name: '所有', parentId: null, sort: 0, status: 0, createTime: '', children: data } as unknown as FixedAssetCategoryVO
  categoryTree.value = [allNode]
  // 默认展开"所有"节点
  nextTick(() => {
    treeRef.value?.getNode(-1)?.expand()
  })
}

const handleCategoryNodeClick = (data: FixedAssetCategoryVO) => {
  // 点击"所有"时，清除分类筛选
  if (data.id === -1) {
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
const searchParams = ref({
  pageNo: 1,
  pageSize: 10,
  categoryId: undefined as number | undefined,
  assetName: undefined,
  specification: undefined,
  userName: undefined
})

const handleQuery = () => {
  searchParams.value.pageNo = 1
  getAssetList()
}

const resetQuery = () => {
  searchFormRef.value?.resetFields()
  selectedCategoryId.value = undefined
  searchParams.value.categoryId = undefined
  handleQuery()
}

// ========== 资产列表 ==========
const loading = ref(false)
const assetList = ref<FixedAssetVO[]>([])
const total = ref(0)

const getAssetList = async () => {
  loading.value = true
  try {
    const data = await getFixedAssetPage(searchParams.value)
    assetList.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

// ========== 资产表单 ==========
const assetFormRef = ref()
const openAssetForm = (type: string, id?: number) => {
  assetFormRef.value.open(type, id)
}

// ========== 变更 ==========
const changeFormRef = ref()
const openChangeForm = (row: FixedAssetVO) => {
  changeFormRef.value.open(row)
}

// ========== 变更历史 ==========
const changeHistoryRef = ref()
const openChangeHistory = (row: FixedAssetVO) => {
  changeHistoryRef.value.open(row)
}

// ========== 导入 ==========
const importLoading = ref(false)
const handleImport = async (file: File) => {
  importLoading.value = true
  try {
    const result = await importFixedAssetSingleSheet(file)
    if (result) {
      message.success(result)
    } else {
      message.success('导入成功')
    }
    await loadCategoryTree()
    await getAssetList()
  } catch (e) {
    message.error('导入失败')
  } finally {
    importLoading.value = false
  }
  return false
}

// ========== 分类表单 ==========
const categoryFormRef = ref()
const openCategoryForm = (type: string, idOrParentId: number) => {
  if (type === 'create') {
    categoryFormRef.value.open(type, undefined, idOrParentId)
  } else {
    categoryFormRef.value.open(type, idOrParentId, undefined)
  }
}

const handleDeleteCategory = async (id: number) => {
  try {
    await message.delConfirm()
  } catch {
    return
  }
  try {
    await FixedAssetCategoryApi.deleteFixedAssetCategory(id)
    message.success(t('common.delSuccess'))
    loadCategoryTree()
  } catch (e: any) {
    // 后端返回的业务错误会由框架自动提示
  }
}

// ========== 初始化 ==========
onMounted(async () => {
  await loadCategoryTree()
  await getAssetList()
})
</script>

<style scoped lang="scss">
.fixed-asset-container {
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
</style>
