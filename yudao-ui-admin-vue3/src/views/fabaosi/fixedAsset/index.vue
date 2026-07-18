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

    <!-- 部门标签 -->
    <div class="dept-tabs">
      <el-tabs v-model="activeDeptId" @tab-change="handleDeptChange">
        <el-tab-pane
          v-for="dept in deptList"
          :key="dept.id"
          :label="dept.name"
          :name="String(dept.id)"
        />
      </el-tabs>
    </div>

    <!-- 主体内容：左侧地点树 + 右侧列表 -->
    <div class="main-content">
      <!-- 左侧地点树 -->
      <div class="left-tree">
        <div class="tree-header">
          <span>使用/保管地点</span>
          <el-button type="primary" size="small" @click="openLocationForm('create', 0)"
            v-hasPermi="['fabaosi:fixed-asset:create']">
            <Icon icon="ep:plus" />
          </el-button>
        </div>
        <div class="tree-wrap">
          <el-tree
            ref="treeRef"
            :data="locationTree"
            :props="{ children: 'children', label: 'name' }"
            node-key="id"
            :expand-on-click-node="false"
            highlight-current
            @node-click="handleLocationNodeClick"
          >
            <template #default="{ node, data }">
              <span class="tree-node">
                <span class="tree-node-label">{{ data.name }}</span>
                <span class="tree-node-actions" v-if="data.id > 0">
                  <el-button link type="primary" size="small" @click.stop="openLocationForm('create', data.id)"
                    v-hasPermi="['fabaosi:fixed-asset:create']">
                    <Icon icon="ep:plus" />
                  </el-button>
                  <el-button link type="warning" size="small" @click.stop="openLocationForm('update', data.id)"
                    v-hasPermi="['fabaosi:fixed-asset:update']">
                    <Icon icon="ep:edit" />
                  </el-button>
                  <el-button link type="danger" size="small" @click.stop="handleDeleteLocation(data.id)"
                    v-hasPermi="['fabaosi:fixed-asset:delete']">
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

  <!-- 地点表单弹窗 -->
  <FixedAssetLocationForm ref="locationFormRef" @success="loadLocationTree" />
</template>

<script setup lang="ts" name="FabaosiFixedAsset">
import { getFixedAssetDeptTree, FixedAssetDeptVO } from '@/api/fabaosi/fixedAssetDept'
import { getFixedAssetLocationTree, FixedAssetLocationVO, deleteFixedAssetLocation } from '@/api/fabaosi/fixedAssetLocation'
import { getFixedAssetPage, FixedAssetVO, importFixedAssetMultiSheet } from '@/api/fabaosi/fixedAsset'
import FixedAssetForm from './FixedAssetForm.vue'
import FixedAssetChange from './FixedAssetChange.vue'
import FixedAssetChangeHistory from './FixedAssetChangeHistory.vue'
import FixedAssetLocationForm from './FixedAssetLocationForm.vue'

defineOptions({ name: 'FabaosiFixedAsset' })

const message = useMessage()
const { t } = useI18n()

// ========== 部门标签 ==========
const deptList = ref<FixedAssetDeptVO[]>([])
const activeDeptId = ref<string>('')

const loadDeptList = async () => {
  const data = await getFixedAssetDeptTree()
  deptList.value = flattenTree(data)
  if (data.length > 0 && !activeDeptId.value) {
    activeDeptId.value = String(data[0].id)
  }
}

const flattenTree = (nodes: FixedAssetDeptVO[]): FixedAssetDeptVO[] => {
  const result: FixedAssetDeptVO[] = []
  const traverse = (list: FixedAssetDeptVO[]) => {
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

const handleDeptChange = () => {
  // 切换部门时清空已选地点
  selectedLocationId.value = undefined
  selectedLocationName.value = ''
  searchParams.value.locationId = undefined
  // 清除树组件的高亮选中状态
  treeRef.value?.setCurrentKey(null)
  loadLocationTree()
  getAssetList()
}

// ========== 地点树 ==========
const treeRef = ref()
const locationTree = ref<FixedAssetLocationVO[]>([])
const selectedLocationId = ref<number | undefined>(undefined)
const selectedLocationName = ref<string>('')

const loadLocationTree = async () => {
  const deptId = activeDeptId.value ? Number(activeDeptId.value) : undefined
  const data = await getFixedAssetLocationTree(deptId)
  // 查询当前部门是否有 location_id 为空的资产，有才显示“未填写地点”节点
  let children: FixedAssetLocationVO[] = [...data]
  if (deptId) {
    const result = await getFixedAssetPage({ deptId, locationId: -1, pageNo: 1, pageSize: 1 })
    if (result.total > 0) {
      children.unshift({ id: -1, name: '未填写地点', deptId: 0, parentId: -2, sort: 0, children: [] } as unknown as FixedAssetLocationVO)
    }
  }
  // 构建虚拟节点：“所有”为顶级
  const allNode = { id: -2, name: '所有', deptId: 0, parentId: null, sort: 0, children } as unknown as FixedAssetLocationVO
  locationTree.value = [allNode]
  // 默认展开“所有”节点
  nextTick(() => {
    treeRef.value?.getNode(-2)?.expand()
  })
}

const handleLocationNodeClick = (data: FixedAssetLocationVO) => {
  // 点击“所有”时，清除地点筛选，显示全部
  if (data.id === -2) {
    selectedLocationId.value = undefined
    selectedLocationName.value = ''
    searchParams.value.locationId = undefined
  } else {
    selectedLocationId.value = data.id
    selectedLocationName.value = data.name
    searchParams.value.locationId = data.id
  }
  getAssetList()
}

// ========== 搜索 ==========
const searchFormRef = ref()
const searchParams = ref({
  pageNo: 1,
  pageSize: 10,
  deptId: undefined as number | undefined,
  locationId: undefined as number | undefined,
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
  selectedLocationId.value = undefined
  searchParams.value.locationId = undefined
  handleQuery()
}

// ========== 资产列表 ==========
const loading = ref(false)
const assetList = ref<FixedAssetVO[]>([])
const total = ref(0)

const getAssetList = async () => {
  if (!activeDeptId.value) return
  loading.value = true
  searchParams.value.deptId = Number(activeDeptId.value)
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
  if (!activeDeptId.value) {
    message.warning('请先选择部门')
    return
  }
  const deptName = deptList.value.find(d => String(d.id) === activeDeptId.value)?.name || ''
  assetFormRef.value.open(type, id, Number(activeDeptId.value), deptName)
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
    const result = await importFixedAssetMultiSheet(file)
    // 显示详细导入结果
    if (result) {
      message.success(result)
    } else {
      message.success('导入成功')
    }
    await loadDeptList()
    await loadLocationTree()
    await getAssetList()
  } catch (e) {
    message.error('导入失败')
  } finally {
    importLoading.value = false
  }
  return false
}

// ========== 地点表单 ==========
const locationFormRef = ref()
const openLocationForm = (type: string, idOrParentId: number) => {
  const deptId = activeDeptId.value ? Number(activeDeptId.value) : undefined
  if (type === 'create') {
    locationFormRef.value.open(type, undefined, idOrParentId, deptId)
  } else {
    locationFormRef.value.open(type, idOrParentId, undefined, deptId)
  }
}

const handleDeleteLocation = async (id: number) => {
  try {
    await message.delConfirm()
  } catch {
    return // 用户取消删除
  }
  try {
    await deleteFixedAssetLocation(id)
    message.success(t('common.delSuccess'))
    loadLocationTree()
  } catch (e: any) {
    // 后端返回的业务错误会由框架自动提示，这里不需要额外处理
  }
}

// ========== 初始化 ==========
onMounted(async () => {
  await loadDeptList()
  await loadLocationTree()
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

.dept-tabs {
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
</style>
