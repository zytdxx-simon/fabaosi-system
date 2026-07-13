<template>
  <div class="inventory-check-container">
    <!-- 搜索栏 -->
    <ContentWrap>
      <el-form ref="queryFormRef" :inline="true" :model="queryParams" label-width="68px">
        <el-form-item label="库房" prop="warehouseId">
          <el-select v-model="queryParams.warehouseId" placeholder="请选择库房" clearable style="width:180px">
            <el-option v-for="w in warehouseList" :key="w.id" :label="w.warehouseName" :value="w.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="盘点单号" prop="checkNo">
          <el-input v-model="queryParams.checkNo" placeholder="请输入单号" clearable style="width:180px" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="queryParams.status" placeholder="请选择" clearable style="width:120px">
            <el-option label="草稿" :value="0" />
            <el-option label="已盘点" :value="1" />
            <el-option label="审核完成" :value="2" />
            <el-option label="作废" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery"><Icon icon="ep:search" class="mr-5px" />搜索</el-button>
          <el-button @click="resetQuery"><Icon icon="ep:refresh" class="mr-5px" />重置</el-button>
        </el-form-item>
      </el-form>
    </ContentWrap>

    <!-- 操作栏 -->
    <ContentWrap>
      <div class="table-toolbar">
        <el-button type="primary" @click="openForm('create')" v-hasPermi="['fabaosi:inventory-check:create']">
          <Icon icon="ep:plus" class="mr-5px" />新增盘点
        </el-button>
      </div>
      <el-table v-loading="loading" :data="list" :stripe="true" :show-overflow-tooltip="true" border>
        <el-table-column label="盘点单号" align="center" prop="checkNo" width="160" />
        <el-table-column label="库房" align="center" prop="warehouseName" width="120" />
        <el-table-column label="盘点类型" align="center" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.checkType === 1 ? 'primary' : 'warning'" size="small">
              {{ scope.row.checkType === 1 ? '全盘' : '抽盘' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" align="center" width="100">
          <template #default="scope">
            <el-tag v-if="scope.row.status === 0" type="info" size="small">草稿</el-tag>
            <el-tag v-else-if="scope.row.status === 1" type="warning" size="small">已盘点</el-tag>
            <el-tag v-else-if="scope.row.status === 2" type="success" size="small">审核完成</el-tag>
            <el-tag v-else-if="scope.row.status === 3" type="danger" size="small">作废</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="盘点人" align="center" prop="checkUser" width="100" />
        <el-table-column label="审核人" align="center" prop="auditUser" width="100" />
        <el-table-column label="创建时间" align="center" prop="createTime" width="160">
          <template #default="scope">
            <span>{{ formatDate(scope.row.createTime) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="备注" align="center" prop="remark" min-width="120" />
        <el-table-column label="操作" align="center" width="350" fixed="right">
          <template #default="scope">
            <el-button link type="primary" @click="openForm('update', scope.row.id)" v-if="scope.row.status === 0" v-hasPermi="['fabaosi:inventory-check:update']">
              编辑
            </el-button>
            <el-button link type="primary" @click="openDetailForm(scope.row.id)" v-if="scope.row.status !== 0">
              详情
            </el-button>
            <el-button link type="success" @click="handleSubmit(scope.row.id)" v-if="scope.row.status === 0" v-hasPermi="['fabaosi:inventory-check:submit']">
              提交盘点
            </el-button>
            <el-button link type="warning" @click="handleAudit(scope.row.id)" v-if="scope.row.status === 1" v-hasPermi="['fabaosi:inventory-check:audit']">
              审核
            </el-button>
            <el-button link type="danger" @click="handleCancel(scope.row.id)" v-if="scope.row.status === 0 || scope.row.status === 1" v-hasPermi="['fabaosi:inventory-check:update']">
              作废
            </el-button>
            <el-button link type="danger" @click="handleDelete(scope.row.id)" v-if="scope.row.status === 0 || scope.row.status === 3" v-hasPermi="['fabaosi:inventory-check:delete']">
              删除
            </el-button>
            <el-dropdown v-hasPermi="['fabaosi:inventory-check:export']" @command="(cmd: string) => handleExport(cmd, scope.row.id)">
              <el-button link type="info">导出<Icon icon="ep:arrow-down" /></el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="detail">导出盘点明细</el-dropdown-item>
                  <el-dropdown-item command="diff">导出差异清单</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
        </el-table-column>
      </el-table>
      <Pagination :total="total" v-model:page="queryParams.pageNo" v-model:limit="queryParams.pageSize" @pagination="getList" />
    </ContentWrap>

    <!-- 表单弹窗（新建/编辑/实盘录入/详情） -->
    <InventoryCheckForm ref="formRef" @success="getList" />
  </div>
</template>

<script setup lang="ts" name="FabaosiInventoryCheck">
import { InventoryCheckApi, InventoryCheckVO } from '@/api/fabaosi/inventoryCheck'
import { WarehouseApi, WarehouseVO } from '@/api/fabaosi/warehouse'
import InventoryCheckForm from './InventoryCheckForm.vue'
import { formatDate } from '@/utils/formatTime'

const message = useMessage()
const loading = ref(false)
const list = ref<InventoryCheckVO[]>([])
const total = ref(0)
const queryFormRef = ref()
const queryParams = ref({
  pageNo: 1,
  pageSize: 10,
  warehouseId: undefined,
  checkNo: undefined,
  status: undefined
})
const warehouseList = ref<WarehouseVO[]>([])

/** 加载库房列表 */
const loadWarehouseList = async () => {
  try {
    const data = await WarehouseApi.getWarehousePage({ pageNo: 1, pageSize: 200, status: 0 })
    warehouseList.value = data.list
  } catch (e) {}
}

/** 查询列表 */
const getList = async () => {
  loading.value = true
  try {
    const data = await InventoryCheckApi.getInventoryCheckPage(queryParams.value)
    list.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  queryParams.value.pageNo = 1
  getList()
}

const resetQuery = () => {
  queryFormRef.value?.resetFields()
  handleQuery()
}

/** 打开表单弹窗 */
const formRef = ref()
const openForm = (type: string, id?: number) => {
  formRef.value.open(type, id)
}

/** 打开详情页面（只读） */
const openDetailForm = (id?: number) => {
  formRef.value.open('detail', id)
}

/** 提交盘点 */
const handleSubmit = async (id: number) => {
  formRef.value.open('submit', id)
}

/** 审核 */
const handleAudit = async (id: number) => {
  try {
    await message.confirm('确认审核该盘点单？审核后不允许修改。')
    await InventoryCheckApi.auditInventoryCheck(id)
    message.success('审核成功')
    await getList()
  } catch {}
}

/** 作废 */
const handleCancel = async (id: number) => {
  try {
    await message.confirm('确认作废该盘点单？')
    await InventoryCheckApi.cancelInventoryCheck(id)
    message.success('作废成功')
    await getList()
  } catch {}
}

/** 删除 */
const handleDelete = async (id: number) => {
  try {
    await message.delConfirm()
    await InventoryCheckApi.deleteInventoryCheck(id)
    message.success('删除成功')
    await getList()
  } catch {}
}

/** 导出 */
const handleExport = async (cmd: string, id: number) => {
  try {
    let res: any
    if (cmd === 'detail') {
      res = await InventoryCheckApi.exportCheckDetail(id)
    } else if (cmd === 'diff') {
      res = await InventoryCheckApi.exportCheckDiff(id)
    }
    // 触发浏览器下载
    if (res) {
      const blob = new Blob([res], { type: 'application/vnd.ms-excel' })
      const url = window.URL.createObjectURL(blob)
      const link = document.createElement('a')
      link.href = url
      const disposition = (res as any).headers?.['content-disposition']
      let filename = 'export.xls'
      if (disposition) {
        const match = disposition.match(/filename="?(.+?)"?$/)
        if (match) filename = decodeURIComponent(match[1])
      }
      link.download = filename
      link.click()
      window.URL.revokeObjectURL(url)
    }
  } catch {
    message.error('导出失败')
  }
}

onMounted(() => {
  loadWarehouseList()
  getList()
})
</script>

<style scoped lang="scss">
.inventory-check-container {
  padding: 16px;
}
.table-toolbar {
  margin-bottom: 16px;
}
</style>
