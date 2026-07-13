<template>
  <Dialog :title="dialogTitle" v-model="dialogVisible" :width="dialogWidth">
    <el-form ref="formRef" :model="formData" :rules="formRules" label-width="90px" v-loading="formLoading">
      <!-- 盘点单头信息 -->
      <el-row :gutter="20">
        <el-col :span="8">
          <el-form-item label="盘点单号" prop="checkNo" v-if="isView">
            <el-input v-model="formData.checkNo" disabled />
          </el-form-item>
          <el-form-item label="库房" prop="warehouseId" v-else>
            <el-select v-model="formData.warehouseId" placeholder="请选择库房" class="!w-100%" :disabled="!isEdit" @change="handleWarehouseChange">
              <el-option v-for="w in warehouseList" :key="w.id" :label="w.warehouseName" :value="w.id" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="盘点类型" prop="checkType">
            <el-select v-model="formData.checkType" placeholder="请选择盘点类型" class="!w-100%" :disabled="!isEdit" @change="handleCheckTypeChange">
              <el-option label="全盘" :value="1" />
              <el-option label="抽盘" :value="2" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="盘点人" prop="checkUser">
            <el-input v-model="formData.checkUser" placeholder="请输入盘点人" :disabled="!isEdit" />
          </el-form-item>
        </el-col>
      </el-row>
      <el-form-item label="备注" prop="remark" v-if="isEdit">
        <el-input v-model="formData.remark" placeholder="请输入备注" :disabled="!isEdit" />
      </el-form-item>

      <!-- 操作工具栏 -->
      <div class="table-toolbar" v-if="isEdit">
        <el-button type="primary" size="small" @click="handleAddRow">
          <Icon icon="ep:plus" class="mr-5px" />手动补充
        </el-button>
        <el-button type="success" size="small" @click="handleLoadAllMaterials" v-if="formData.checkType === 1 && formData.warehouseId">
          <Icon icon="ep:refresh" class="mr-5px" />重新拉取库存
        </el-button>
        <el-upload
          ref="uploadRef"
          :show-file-list="false"
          :before-upload="handleExcelImport"
          accept=".xlsx,.xls"
          style="display:inline-block;margin-left:8px"
        >
          <el-button type="warning" size="small">
            <Icon icon="ep:upload" class="mr-5px" />Excel导入实盘数量
          </el-button>
        </el-upload>
      </div>

      <!-- 盘点明细表 -->
      <el-table :data="formData.items" border stripe max-height="450" style="width:100%">
        <el-table-column label="序号" type="index" width="55" align="center" />
        <el-table-column label="物资编码" prop="materialCode" width="120">
          <template #default="scope">
            <el-input v-model="scope.row.materialCode" placeholder="编码" size="small" :disabled="!isEdit || isSubmit || !scope.row.isManual" />
          </template>
        </el-table-column>
        <el-table-column label="物资名称" prop="materialName" min-width="130">
          <template #default="scope">
            <el-input v-model="scope.row.materialName" placeholder="物资名称" size="small" :disabled="!isEdit || isSubmit || !scope.row.isManual" />
          </template>
        </el-table-column>
        <el-table-column label="规格型号" prop="specification" width="120">
          <template #default="scope">
            <el-input v-model="scope.row.specification" placeholder="规格" size="small" :disabled="!isEdit || isSubmit || !scope.row.isManual" />
          </template>
        </el-table-column>
        <el-table-column label="单位" prop="unit" width="70">
          <template #default="scope">
            <el-input v-model="scope.row.unit" placeholder="单位" size="small" :disabled="!isEdit || isSubmit || !scope.row.isManual" />
          </template>
        </el-table-column>
        <el-table-column label="账面库存" prop="sysQty" width="100" align="center">
          <template #default="scope">
            <span>{{ scope.row.sysQty || 0 }}</span>
          </template>
        </el-table-column>
        <el-table-column label="实盘数量" prop="realQty" width="120" align="center">
          <template #default="scope">
            <el-input-number
              v-if="isEdit || isSubmit"
              v-model="scope.row.realQty"
              :min="0"
              size="small"
              controls-position="right"
              @change="calcDiff(scope.row)"
            />
            <span v-else>{{ scope.row.realQty != null ? scope.row.realQty : '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="差异" prop="diffQty" width="90" align="center">
          <template #default="scope">
            <span :class="getDiffClass(scope.row.diffQty)">{{ scope.row.diffQty != null ? scope.row.diffQty : '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="差异原因" prop="diffReason" min-width="150">
          <template #default="scope">
            <el-select v-if="isEdit || isSubmit" v-model="scope.row.diffReason" placeholder="请选择原因" size="small" clearable class="!w-100%">
              <el-option label="盘盈" value="盘盈" />
              <el-option label="漏登" value="漏登" />
              <el-option label="损耗" value="损耗" />
              <el-option label="丢失" value="丢失" />
              <el-option label="其他" value="其他" />
            </el-select>
            <span v-else>{{ scope.row.diffReason || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="备注" prop="remark" width="120">
          <template #default="scope">
            <el-input v-model="scope.row.remark" placeholder="备注" size="small" :disabled="isView" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="70" align="center" fixed="right" v-if="isEdit && !isSubmit">
          <template #default="scope">
            <el-button link type="danger" size="small" @click="handleRemoveRow(scope.$index)">
              <Icon icon="ep:delete" />
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-form>

    <template #footer>
      <el-button @click="submitForm" type="primary" :disabled="formLoading" v-if="!isView">{{ submitBtnText }}</el-button>
      <el-button @click="dialogVisible = false">{{ isView ? '关 闭' : '取 消' }}</el-button>
    </template>
  </Dialog>
</template>

<script setup lang="ts">
import { InventoryCheckApi, InventoryCheckVO, InventoryCheckItemVO } from '@/api/fabaosi/inventoryCheck'
import { WarehouseApi, WarehouseVO } from '@/api/fabaosi/warehouse'
import * as XLSX from 'xlsx'

defineOptions({ name: 'FabaosiInventoryCheckForm' })

const message = useMessage()
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formLoading = ref(false)
const formType = ref('') // create | update | submit | detail
const warehouseList = ref<WarehouseVO[]>([])

const formData = ref({
  id: undefined as number | undefined,
  checkNo: '',
  warehouseId: undefined as number | undefined,
  warehouseName: '',
  checkType: 1, // 默认全盘
  checkUser: '',
  remark: '',
  items: [] as InventoryCheckItemVO[]
} as any)

const formRules = reactive({
  warehouseId: [{ required: true, message: '请选择库房', trigger: 'change' }],
  checkType: [{ required: true, message: '请选择盘点类型', trigger: 'change' }]
})

const formRef = ref()
const uploadRef = ref()

/** 计算属性 */
const isEdit = computed(() => formType.value === 'create' || formType.value === 'update')
const isSubmit = computed(() => formType.value === 'submit')
const isView = computed(() => formType.value === 'detail')
const dialogWidth = computed(() => isSubmit.value ? '1400px' : '1200px')
const submitBtnText = computed(() => {
  if (formType.value === 'submit') return '提交盘点'
  if (formType.value === 'create') return '保存草稿'
  if (formType.value === 'update') return '更新草稿'
  return '确定'
})

/** 加载库房列表 */
const loadWarehouseList = async () => {
  try {
    const data = await WarehouseApi.getWarehousePage({ pageNo: 1, pageSize: 200, status: 0 })
    warehouseList.value = data.list
  } catch (e) {
    console.error('加载库房列表失败:', e)
  }
}

/** 库房变更处理 */
const handleWarehouseChange = (warehouseId: number) => {
  const warehouse = warehouseList.value.find(w => w.id === warehouseId)
  if (warehouse) {
    formData.value.warehouseName = warehouse.warehouseName
    // 如果是全盘，自动拉取库存快照
    if (formData.value.checkType === 1) {
      loadMaterialsFromWarehouse(warehouse.warehouseName)
    }
  }
}

/** 盘点类型变更处理 */
const handleCheckTypeChange = (checkType: number) => {
  if (checkType === 1 && formData.value.warehouseId) {
    // 切换到全盘，自动拉取
    const warehouse = warehouseList.value.find(w => w.id === formData.value.warehouseId)
    if (warehouse) {
      loadMaterialsFromWarehouse(warehouse.warehouseName)
    }
  }
}

/** 全盘拉取：从库房获取所有物资当前库存 */
const loadMaterialsFromWarehouse = async (warehouseName: string) => {
  if (!warehouseName) return
  formLoading.value = true
  try {
    const list = await InventoryCheckApi.getMaterialsByWarehouse(warehouseName)
    formData.value.items = list.map((item: any) => ({
      materialId: item.materialId,
      materialCode: item.materialCode || '',
      materialName: item.materialName || '',
      specification: item.specification || '',
      unit: item.unit || '',
      categoryId: item.categoryId,
      categoryName: item.categoryName || '',
      sysQty: item.sysQty || 0,  // 系统账面库存
      realQty: null,
      diffQty: null,
      diffReason: '',
      remark: '',
      isManual: false  // 从库存加载的，非手动补充
    }))
  } catch (e) {
    console.error('拉取库房物资失败:', e)
    message.warning('拉取库存失败，请检查库房信息')
  } finally {
    formLoading.value = false
  }
}

/** 重新拉取库存 */
const handleLoadAllMaterials = async () => {
  if (!formData.value.warehouseName) return
  try {
    await message.confirm('重新拉取将覆盖当前明细数据，是否继续？')
  } catch {
    return
  }
  await loadMaterialsFromWarehouse(formData.value.warehouseName)
}

/** 手动补充行（所有字段可编辑） */
const handleAddRow = () => {
  formData.value.items.push({
    materialId: undefined,
    materialCode: '',
    materialName: '',
    specification: '',
    unit: '',
    categoryId: undefined,
    categoryName: '',
    sysQty: 0,
    realQty: null,
    diffQty: null,
    diffReason: '',
    remark: '',
    isManual: true  // 手动补充的，所有字段可编辑
  })
}

/** 删除行 */
const handleRemoveRow = (index: number) => {
  formData.value.items.splice(index, 1)
}

/** 自动计算差异 */
const calcDiff = (row: InventoryCheckItemVO) => {
  const sysQty = row.sysQty || 0
  const realQty = row.realQty != null ? row.realQty : 0
  row.diffQty = realQty - sysQty
}

/** 差异样式：盘亏红色，盘盈绿色 */
const getDiffClass = (diffQty: number | null | undefined) => {
  if (diffQty == null) return ''
  if (diffQty < 0) return 'diff-negative'
  if (diffQty > 0) return 'diff-positive'
  return ''
}

/** Excel导入实盘数量 */
const handleExcelImport = async (file: File) => {
  try {
    const data = await readExcelFile(file)
    if (!data || data.length === 0) {
      message.warning('文件内容为空')
      return false
    }

    // 按物资名称或编码匹配更新实盘数量
    let matchCount = 0
    const items = formData.value.items
    for (const row of data) {
      const code = row['物资编码'] || row['编码'] || row['materialCode'] || ''
      const name = row['物资名称'] || row['名称'] || row['materialName'] || ''
      const qty = row['实盘数量'] || row['数量'] || row['realQty'] || row['quantity']

      if (!qty && qty !== 0) continue

      const targetItem = items.find((item: any) => {
        if (code && item.materialCode === code) return true
        if (name && item.materialName === name) return true
        return false
      })

      if (targetItem) {
        targetItem.realQty = Number(qty)
        calcDiff(targetItem)
        matchCount++
      }
    }
    message.success(`成功匹配并更新 ${matchCount} 条实盘数量`)
  } catch (e) {
    console.error('Excel导入失败:', e)
    message.error('Excel解析失败，请检查文件格式')
  }
  return false
}

/** 读取Excel文件 */
const readExcelFile = (file: File): Promise<any[]> => {
  return new Promise((resolve, reject) => {
    const reader = new FileReader()
    reader.onload = (e) => {
      try {
        const wb = XLSX.read(e.target?.result, { type: 'array' })
        const ws = wb.Sheets[wb.SheetNames[0]]
        const data = XLSX.utils.sheet_to_json(ws, { defval: '' })
        resolve(data)
      } catch (err) {
        reject(err)
      }
    }
    reader.onerror = reject
    reader.readAsArrayBuffer(file)
  })
}

/** 打开弹窗 */
const open = async (type: string, id?: number) => {
  dialogVisible.value = true
  formType.value = type
  resetForm()

  await loadWarehouseList()

  if (type === 'create') {
    dialogTitle.value = '新增盘点单'
    formData.value.checkType = 1
  } else if (type === 'update') {
    dialogTitle.value = '编辑盘点单'
    await loadDetail(id!)
  } else if (type === 'submit') {
    dialogTitle.value = '录入实盘数量'
    await loadDetail(id!)
  } else if (type === 'detail') {
    dialogTitle.value = '盘点单详情'
    await loadDetail(id!)
  }
}

/** 加载盘点单详情 */
const loadDetail = async (id: number) => {
  formLoading.value = true
  try {
    const data = await InventoryCheckApi.getInventoryCheck(id)
    formData.value = {
      id: data.id,
      checkNo: data.checkNo,
      warehouseId: data.warehouseId,
      warehouseName: data.warehouseName,
      checkType: data.checkType,
      checkUser: data.checkUser,
      remark: data.remark,
      items: (data.items || []).map((item: InventoryCheckItemVO) => ({
        ...item,
        sysQty: item.sysQty || 0,
        realQty: item.realQty != null ? item.realQty : null,
        diffQty: item.diffQty != null ? item.diffQty : null,
        diffReason: item.diffReason || '',
        remark: item.remark || '',
        isManual: !(item as any).materialId  // 有materialId表示从库存加载，否则是手动补充
      }))
    }
  } finally {
    formLoading.value = false
  }
}

defineExpose({ open })

/** 提交表单 */
const emit = defineEmits(['success'])
const submitForm = async () => {
  // 校验
  await formRef.value?.validate()

  // 校验明细
  if (!formData.value.items || formData.value.items.length === 0) {
    message.warning('请至少添加一条物资明细')
    return
  }

  formLoading.value = true
  try {
    if (formType.value === 'create') {
      // 新建保存为草稿
      await InventoryCheckApi.createInventoryCheck({
        warehouseId: formData.value.warehouseId,
        warehouseName: formData.value.warehouseName,
        checkType: formData.value.checkType,
        checkUser: formData.value.checkUser,
        remark: formData.value.remark,
        items: formData.value.items
      })
      message.success('盘点单创建成功')
    } else if (formType.value === 'update') {
      // 更新草稿
      await InventoryCheckApi.updateInventoryCheck({
        id: formData.value.id,
        warehouseId: formData.value.warehouseId,
        warehouseName: formData.value.warehouseName,
        checkType: formData.value.checkType,
        checkUser: formData.value.checkUser,
        remark: formData.value.remark,
        items: formData.value.items
      })
      message.success('盘点单更新成功')
    } else if (formType.value === 'submit') {
      // 提交盘点：校验实盘数量
      const hasRealQty = formData.value.items.some((item: any) => item.realQty != null)
      if (!hasRealQty) {
        message.warning('请至少录入一条实盘数量')
        return
      }

      // 提交前先计算差异
      formData.value.items.forEach((item: any) => calcDiff(item))

      await InventoryCheckApi.submitInventoryCheck(formData.value.id, formData.value.items)
      message.success('盘点提交成功')
    }
    dialogVisible.value = false
    emit('success')
  } finally {
    formLoading.value = false
  }
}

/** 重置表单 */
const resetForm = () => {
  formData.value = {
    id: undefined,
    checkNo: '',
    warehouseId: undefined,
    warehouseName: '',
    checkType: 1,
    checkUser: '',
    remark: '',
    items: []
  }
  formRef.value?.resetFields()
}
</script>

<style scoped lang="scss">
.table-toolbar {
  margin-bottom: 12px;
}
.diff-negative {
  color: #f56c6c;
  font-weight: bold;
}
.diff-positive {
  color: #67c23a;
  font-weight: bold;
}
</style>
