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
        <el-tab-pane label="所有库房" name="all" />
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
          <el-button type="warning" plain @click="handlePrint" style="margin-left: 10px">
            <Icon icon="ep:printer" class="mr-5px" /> 打印
          </el-button>
        </div>
        <el-table
          v-loading="loading"
          :data="assetList"
          :stripe="true"
          :show-overflow-tooltip="true"
        >
          <el-table-column label="序号" align="center" prop="id" width="70" />
          <el-table-column label="资产类别" align="center" prop="categoryName" width="110" />
          <el-table-column v-if="activeWarehouseId === 'all'" label="所在库房" align="center" prop="warehouseName" width="110" />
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

  <!-- 打印预览对话框 -->
  <el-dialog
    v-model="printDialogVisible"
    title="打印预览"
    width="90%"
    top="3vh"
    :close-on-click-modal="false"
    class="print-preview-dialog"
  >
    <div v-loading="printLoading" class="print-preview-wrapper">
      <div class="a4-page" ref="printContainerRef">
        <div class="a4-header">
          <h1 class="a4-title">{{ printTitle }}</h1>
          <p class="a4-subtitle">物资清单</p>
        </div>
        <div class="a4-meta">
          <div class="a4-meta-item">
            <span class="a4-meta-label">打印时间：</span>
            <span class="a4-meta-value">{{ formatDate(new Date()) }}</span>
          </div>
          <div class="a4-meta-item">
            <span class="a4-meta-label">共 {{ printAssetList.length }} 项</span>
          </div>
        </div>
        <div class="a4-divider"></div>
        <table class="a4-table">
          <thead>
            <tr>
              <th>序号</th>
              <th v-if="isAllWarehouse">所在库房</th>
              <th>资产类别</th>
              <th>资产编号</th>
              <th>资产名称</th>
              <th>规格/型号</th>
              <th>单价</th>
              <th>数量</th>
              <th>购入日期</th>
              <th>使用人</th>
              <th>备注</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="(item, index) in printAssetList" :key="item.id">
              <td>{{ index + 1 }}</td>
              <td v-if="isAllWarehouse">{{ item.warehouseName || '-' }}</td>
              <td>{{ item.categoryName || '-' }}</td>
              <td>{{ item.materialCode || '-' }}</td>
              <td>{{ item.materialName || '-' }}</td>
              <td>{{ item.specification || '-' }}</td>
              <td>{{ item.unitPrice ? '¥' + item.unitPrice : '-' }}</td>
              <td>{{ item.quantity || '-' }}</td>
              <td>{{ formatPurchaseDate(item.purchaseDate) }}</td>
              <td>{{ item.userName || '-' }}</td>
              <td>{{ item.remark || '-' }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
    <template #footer>
      <el-button @click="printDialogVisible = false">关闭</el-button>
      <el-button type="primary" :loading="printLoading" @click="doPrint">
        <Icon icon="ep:printer" class="mr-5px" /> 打印
      </el-button>
    </template>
  </el-dialog>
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
const ALL_WAREHOUSE_KEY = 'all' // 所有库房的特殊标识
const warehouseList = ref<WarehouseVO[]>([])
const activeWarehouseId = ref<string>(ALL_WAREHOUSE_KEY) // 默认选中所有库房

const loadWarehouseList = async () => {
  const data = await WarehouseApi.getWarehouseSimpleList()
  warehouseList.value = data
}

const isAllWarehouse = computed(() => activeWarehouseId.value === ALL_WAREHOUSE_KEY)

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
  let data: MaterialCategoryVO[]
  if (isAllWarehouse.value) {
    // 所有库房：加载所有库房的分类
    data = await MaterialCategoryApi.getAllWarehouseCategoryTree()
  } else {
    const warehouseId = Number(activeWarehouseId.value)
    data = await MaterialCategoryApi.getWarehouseCategoryTree(warehouseId)
  }
  // 在类别树顶部插入"所有"虚拟节点（id=-2）
  const allNode = { id: -2, name: '所有', parentId: null, sort: 0, children: data } as unknown as MaterialCategoryVO
  categoryTree.value = [allNode]
  // 扁平化类别列表用于搜索下拉（不含虚拟节点）
  flatCategoryList.value = flattenTree(data)
  // 默认展开"所有"节点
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
  loading.value = true
  // 所有库房时不传warehouseId，查询所有库房的资产
  if (!isAllWarehouse.value) {
    searchParams.value.warehouseId = Number(activeWarehouseId.value)
  } else {
    searchParams.value.warehouseId = undefined
  }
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
  if (isAllWarehouse.value) {
    message.warning('请先选择具体库房后再新增资产')
    return
  }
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
  if (isAllWarehouse.value) {
    message.warning('请先选择具体库房后再导入')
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

// ========== 打印 ==========
const printDialogVisible = ref(false)
const printLoading = ref(false)
const printAssetList = ref<WarehouseAssetVO[]>([])
const printContainerRef = ref<HTMLElement>()

const printTitle = computed(() => {
  if (isAllWarehouse.value) {
    return '所有库房'
  }
  const wh = warehouseList.value.find(w => String(w.id) === activeWarehouseId.value)
  return wh ? wh.warehouseName : '物资清单'
})

const formatDate = (date: any) => {
  if (!date) return '-'
  const d = new Date(date)
  return d.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 格式化日期为 YYYY-MM-DD（兼容数组 [2026,7,15] 和字符串格式）
const formatPurchaseDate = (val: any): string => {
  if (!val) return '-'
  if (Array.isArray(val)) {
    const y = String(val[0]).padStart(4, '0')
    const m = String(val[1]).padStart(2, '0')
    const d = String(val[2]).padStart(2, '0')
    return `${y}-${m}-${d}`
  }
  return String(val)
}

const handlePrint = async () => {
  printLoading.value = true
  printDialogVisible.value = true
  try {
    // 获取当前筛选条件下的所有资产（最大200条）
    const params = { ...searchParams.value, pageNo: 1, pageSize: 200 }
    if (!isAllWarehouse.value) {
      params.warehouseId = Number(activeWarehouseId.value)
    } else {
      params.warehouseId = undefined
    }
    const data = await WarehouseAssetApi.getWarehouseAssetPage(params)
    printAssetList.value = data.list || []
  } catch (e) {
    message.error('加载打印数据失败')
  } finally {
    printLoading.value = false
  }
}

const doPrint = () => {
  const printContent = printContainerRef.value
  if (!printContent) {
    message.error('打印内容加载失败')
    return
  }
  const printWindow = window.open('', '_blank')
  if (!printWindow) {
    message.error('无法打开打印窗口，请检查浏览器设置')
    return
  }
  // 构建打印HTML
  const title = printTitle.value
  const printTime = formatDate(new Date())
  const showWarehouse = isAllWarehouse.value
  const tableRows = printAssetList.value.map((item, index) => {
    return '<tr>' +
      '<td>' + (index + 1) + '</td>' +
      (showWarehouse ? '<td>' + (item.warehouseName || '-') + '</td>' : '') +
      '<td>' + (item.categoryName || '-') + '</td>' +
      '<td>' + (item.materialCode || '-') + '</td>' +
      '<td>' + (item.materialName || '-') + '</td>' +
      '<td>' + (item.specification || '-') + '</td>' +
      '<td>' + (item.unitPrice ? '¥' + item.unitPrice : '-') + '</td>' +
      '<td>' + (item.quantity || '-') + '</td>' +
      '<td>' + formatPurchaseDate(item.purchaseDate) + '</td>' +
      '<td>' + (item.userName || '-') + '</td>' +
      '<td>' + (item.remark || '-') + '</td>' +
      '</tr>'
  }).join('')
  const warehouseHeader = showWarehouse ? '<th>所在库房</th>' : ''
  const htmlContent = '<!DOCTYPE html>' +
    '<html><head><meta charset="UTF-8"><title>物资清单打印</title>' +
    '<style>' +
    '@page { size: A4 landscape; margin: 15mm 12mm; }' +
    '* { box-sizing: border-box; margin: 0; padding: 0; }' +
    'body { font-family: "SimSun", "Microsoft YaHei", sans-serif; font-size: 10pt; color: #222; background: #fff; }' +
    '.a4-page { width: 100%; padding: 0; }' +
    '.a4-header { text-align: center; margin-bottom: 14px; padding-bottom: 10px; border-bottom: 2px solid #333; }' +
    '.a4-title { font-size: 18pt; font-weight: bold; color: #111; margin-bottom: 2px; letter-spacing: 2px; }' +
    '.a4-subtitle { font-size: 12pt; color: #555; letter-spacing: 4px; }' +
    '.a4-meta { display: flex; justify-content: space-between; margin: 8px 0; font-size: 9pt; color: #555; }' +
    '.a4-meta-item { display: flex; }' +
    '.a4-meta-label { color: #888; }' +
    '.a4-meta-value { color: #333; font-weight: 500; }' +
    '.a4-divider { border-top: 1px solid #ccc; margin: 8px 0 12px; }' +
    '.a4-table { width: 100%; border-collapse: collapse; table-layout: fixed; font-size: 9pt; }' +
    '.a4-table th, .a4-table td { border: 1px solid #333; padding: 5px 6px; text-align: center; vertical-align: middle; }' +
    '.a4-table th { background-color: #e8f5e9; font-weight: bold; color: #333; }' +
    '.a4-table tbody tr:nth-child(even) { background-color: #f5f5f5; }' +
    '@media print { body { -webkit-print-color-adjust: exact; print-color-adjust: exact; } }' +
    '</style></head><body>' +
    '<div class="a4-page">' +
    '<div class="a4-header"><h1 class="a4-title">' + title + '</h1><p class="a4-subtitle">物资清单</p></div>' +
    '<div class="a4-meta"><div class="a4-meta-item"><span class="a4-meta-label">打印时间：</span><span class="a4-meta-value">' + printTime + '</span></div><div class="a4-meta-item">共 ' + printAssetList.value.length + ' 项</div></div>' +
    '<div class="a4-divider"></div>' +
    '<table class="a4-table"><thead><tr><th>序号</th>' + warehouseHeader + '<th>资产类别</th><th>资产编号</th><th>资产名称</th><th>规格/型号</th><th>单价</th><th>数量</th><th>购入日期</th><th>使用人</th><th>备注</th></tr></thead><tbody>' + tableRows + '</tbody></table>' +
    '</div>' +
    '<script>window.onload = function() { window.print(); window.close(); }<\/script>' +
    '</body></html>'
  printWindow.document.write(htmlContent)
  printWindow.document.close()
}

// ========== 类别表单 ==========
const categoryFormRef = ref()
const openCategoryForm = (type: string, idOrParentId: number) => {
  if (isAllWarehouse.value) {
    message.warning('请先选择具体库房后再管理类别')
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
  await loadCategoryTree()
  await getAssetList()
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

// 打印预览对话框样式
.print-preview-wrapper {
  display: flex;
  justify-content: center;
  background: #e8e8e8;
  border-radius: 4px;
  padding: 20px 16px;
  max-height: calc(85vh - 120px);
  overflow-y: auto;
}

.a4-page {
  width: 297mm;
  background: #fff;
  padding: 15mm 12mm;
  margin: 0 auto;
  box-shadow: 0 2px 12px rgb(0 0 0 / 15%);
  font-family: "SimSun", "Microsoft YaHei", sans-serif;
  color: #222;
}

.a4-header {
  text-align: center;
  margin-bottom: 14px;
  padding-bottom: 10px;
  border-bottom: 2px solid #333;
}

.a4-title {
  font-size: 18pt;
  font-weight: bold;
  color: #111;
  margin: 0 0 2px;
  letter-spacing: 2px;
}

.a4-subtitle {
  font-size: 12pt;
  color: #555;
  margin: 0;
  letter-spacing: 4px;
}

.a4-meta {
  display: flex;
  justify-content: space-between;
  margin: 8px 0;
  font-size: 9pt;
  color: #555;
}

.a4-meta-item {
  display: flex;
}

.a4-meta-label {
  color: #888;
}

.a4-meta-value {
  color: #333;
  font-weight: 500;
}

.a4-divider {
  border-top: 1px solid #ccc;
  margin: 8px 0 12px;
}

.a4-table {
  width: 100%;
  border-collapse: collapse;
  table-layout: fixed;
  font-size: 9pt;

  th, td {
    border: 1px solid #333;
    padding: 5px 6px;
    text-align: center;
    vertical-align: middle;
  }

  th {
    background-color: #e8f5e9;
    font-weight: bold;
    color: #333;
  }

  tbody tr:nth-child(even) {
    background-color: #f5f5f5;
  }
}
</style>

<style lang="scss">
// 打印预览对话框全局样式
.print-preview-dialog .el-dialog__body {
  padding: 12px !important;
  overflow: hidden;
}

.print-preview-wrapper::-webkit-scrollbar {
  width: 6px;
}

.print-preview-wrapper::-webkit-scrollbar-thumb {
  background: #c0c0c0;
  border-radius: 3px;
}

.print-preview-wrapper::-webkit-scrollbar-track {
  background: transparent;
}
</style>
