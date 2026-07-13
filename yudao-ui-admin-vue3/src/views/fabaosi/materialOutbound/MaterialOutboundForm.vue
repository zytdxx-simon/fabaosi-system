<template>
  <Dialog :title="dialogTitle" v-model="dialogVisible" width="1200px">
    <el-form
      ref="formRef"
      :model="formData"
      :rules="formRules"
      label-width="110px"
      v-loading="formLoading"
    >
      <!-- 出库类型（隐藏，默认内部领用） -->
      <input type="hidden" v-model="formData.outboundType" />

      <!-- 物资名称 + 存放库房 -->
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="物资名称" prop="materialName">
            <el-select
              v-model="formData.materialId"
              placeholder="请选择物资名称"
              filterable
              clearable
              class="!w-100%"
              @change="handleMaterialSelect"
            >
              <el-option
                v-for="item in materialOptions"
                :key="item.id"
                :label="item.materialName"
                :value="item.id"
              >
                <span style="float: left">{{ item.materialName }}</span>
                <span style="float: right; color: var(--el-text-color-secondary); font-size: 13px">
                  {{ item.specification }} / {{ item.unit }}
                  <template v-if="item.warehouseNames">（{{ item.warehouseNames }}）</template>
                </span>
              </el-option>
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="存放库房" prop="warehouseId">
            <el-select v-if="warehouseOptions.length > 1" v-model="formData.warehouseId" placeholder="请选择存放库房" clearable class="!w-100%" @change="handleWarehouseChange">
              <el-option
                v-for="item in warehouseOptions"
                :key="item.id"
                :label="item.warehouseName"
                :value="item.id"
              />
            </el-select>
            <el-input v-else-if="warehouseOptions.length === 1" :model-value="warehouseOptions[0]?.warehouseName" disabled />
            <el-input v-else placeholder="暂无可用库房" disabled />
          </el-form-item>
        </el-col>
      </el-row>

      <!-- 规格型号 + 单位 -->
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="规格型号" v-if="formData.specification">
            <el-input v-model="formData.specification" placeholder="规格型号" disabled />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="单位" v-if="formData.unit">
            <el-input v-model="formData.unit" placeholder="单位" disabled />
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="出库数量" prop="quantity">
            <el-input-number v-model="formData.quantity" :min="0.01" :precision="2" :step="0.01" placeholder="请输入出库数量" class="!w-100%" @change="handleQuantityChange" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="库存数量" v-if="formData.materialName">
            <el-input :model-value="`${formData.warehouseId ? getSelectedWarehouseName() : '请选择库房'} 剩余：${stockQuantity} ${formData.unit || ''}`" disabled />
          </el-form-item>
        </el-col>
      </el-row>

      <!-- 领用部门 + 用途 -->
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="领用部门" prop="deptId">
            <el-tree-select
              v-model="formData.deptId"
              :data="deptOptions"
              :props="defaultProps"
              check-strictly
              node-key="id"
              default-expand-all
              placeholder="请选择领用部门"
              clearable
              class="!w-100%"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="用途" prop="purpose">
            <el-input v-model="formData.purpose" placeholder="请输入用途（如：大雄宝殿日常使用）" />
          </el-form-item>
        </el-col>
      </el-row>

      <!-- 领用人 + 出库时间 -->
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="领用人" prop="receiverName">
            <el-input v-model="formData.receiverName" placeholder="请输入领用人" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="出库时间" prop="outboundTime">
            <el-date-picker
              v-model="formData.outboundTime"
              type="datetime"
              placeholder="请选择出库时间"
              value-format="YYYY-MM-DD HH:mm:ss"
              class="!w-100%"
            />
          </el-form-item>
        </el-col>
      </el-row>

      <!-- 备注 -->
      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item label="备注" prop="remark">
            <el-input v-model="formData.remark" type="textarea" :rows="2" placeholder="请输入备注" />
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>
    <template #footer>
      <el-button @click="submitForm" type="primary" :disabled="formLoading">确 定</el-button>
      <el-button @click="dialogVisible = false">取 消</el-button>
    </template>
  </Dialog>
</template>

<script setup lang="ts">
import { MaterialOutboundApi, MaterialOutboundVO } from '@/api/fabaosi/materialOutbound'
import { MaterialInfoApi, MaterialInfoVO } from '@/api/fabaosi/materialInfo'
import { MaterialInboundApi } from '@/api/fabaosi/materialInbound'
import { WarehouseApi } from '@/api/fabaosi/warehouse'
import * as DeptApi from '@/api/system/dept'
import { defaultProps, handleTree } from '@/utils/tree'
import dayjs from 'dayjs'

/** 物资出库表单 */
defineOptions({ name: 'FabaosiMaterialOutboundForm' })

const { t } = useI18n()
const message = useMessage()

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formLoading = ref(false)
const formType = ref('')
const formData = ref<Record<string, any>>({
  id: undefined,
  outboundType: 1,
  materialId: undefined,
  materialName: undefined,
  specification: undefined,
  unit: undefined,
  quantity: undefined,
  receiverName: undefined,
  deptId: undefined,
  purpose: undefined,
  salePrice: undefined,
  purchasePrice: undefined,
  saleAmount: undefined,
  warehouseId: undefined,
  warehouseName: undefined,
  remark: undefined,
  outboundTime: undefined
})
const formRules = reactive({
  materialName: [{ required: true, message: '物资名称不能为空', trigger: 'blur' }],
  unit: [{ required: true, message: '单位不能为空', trigger: 'change' }],
  quantity: [{ required: true, message: '出库数量不能为空', trigger: 'blur' }]
})
const formRef = ref()
const deptOptions = ref<any[]>([])
const warehouseOptions = ref<any[]>([])
const materialOptions = ref<(MaterialInfoVO & { warehouseNames?: string })[]>([])
const allWarehouseList = ref<any[]>([]) // 所有库房列表
const stockQuantity = ref<number>(0) // 当前物资在选中库房的库存数量

/** 物资选择 */
const handleMaterialSelect = async (materialId: number) => {
  if (!materialId) {
    formData.value.specification = undefined
    formData.value.unit = undefined
    formData.value.materialName = undefined
    formData.value.warehouseId = undefined
    formData.value.purchasePrice = undefined
    warehouseOptions.value = []
    stockQuantity.value = 0
    return
  }

  // 查找选中的物资
  const material = materialOptions.value.find(item => item.id === materialId)
  if (material) {
    formData.value.materialName = material.materialName
    formData.value.specification = material.specification
    formData.value.unit = material.unit

    // 查询该物资在哪些库房有库存
    await loadWarehouseOptionsByMaterial(material.materialName)
  }
}

/** 根据物资名称加载有库存的库房选项 */
const loadWarehouseOptionsByMaterial = async (materialName: string) => {
  try {
    const stockList = await MaterialInboundApi.getStockListByMaterialName(materialName)
    if (!stockList || stockList.length === 0) {
      // 没有库存，显示所有启用的库房
      warehouseOptions.value = allWarehouseList.value
      stockQuantity.value = 0
      return
    }

    // 提取有库存的库房名称（去重）
    const warehouseNames = [...new Set(stockList.map(item => item.storageRoom).filter(name => name))]

    // 根据库房名称匹配库房ID
    warehouseOptions.value = allWarehouseList.value.filter(warehouse =>
      warehouseNames.includes(warehouse.warehouseName)
    )

    // 如果只有一个库房，自动选中
    if (warehouseOptions.value.length === 1) {
      formData.value.warehouseId = warehouseOptions.value[0].id
      formData.value.warehouseName = warehouseOptions.value[0].warehouseName
      // 设置采购单价和库存数量
      const stock = stockList.find(item => item.storageRoom === warehouseOptions.value[0].warehouseName)
      if (stock) {
        formData.value.purchasePrice = stock.purchasePrice
        stockQuantity.value = stock.stockQuantity || 0
      }
    } else {
      formData.value.warehouseId = undefined
      formData.value.warehouseName = undefined
      stockQuantity.value = 0
    }
  } catch (error) {
    console.error('查询物资库存失败:', error)
    // 失败时显示所有库房
    warehouseOptions.value = allWarehouseList.value
    stockQuantity.value = 0
  }
}

/** 数量变化时更新库存数量 */
const handleQuantityChange = () => {
  updateStockQuantity()
}

/** 获取选中库房名称 */
const getSelectedWarehouseName = () => {
  if (!formData.value.warehouseId) return '请选择库房'
  const warehouse = warehouseOptions.value.find(w => w.id === formData.value.warehouseId)
  return warehouse ? warehouse.warehouseName : '未知库房'
}

/** 更新库存数量显示 */
const updateStockQuantity = async () => {
  if (!formData.value.materialName || !formData.value.warehouseId) {
    stockQuantity.value = 0
    return
  }
  
  try {
    const stockList = await MaterialInboundApi.getStockListByMaterialName(formData.value.materialName)
    const warehouse = warehouseOptions.value.find(w => w.id === formData.value.warehouseId)
    if (warehouse && stockList) {
      const stock = stockList.find(item => item.storageRoom === warehouse.warehouseName)
      stockQuantity.value = stock ? (stock.stockQuantity || 0) : 0
      // 同时更新采购单价
      if (stock && stock.purchasePrice) {
        formData.value.purchasePrice = stock.purchasePrice
      }
    }
  } catch (error) {
    console.error('查询库存数量失败:', error)
    stockQuantity.value = 0
  }
}

/** 库房选择变化 */
const handleWarehouseChange = async () => {
  // 设置库房名称
  const warehouse = warehouseOptions.value.find(w => w.id === formData.value.warehouseId)
  if (warehouse) {
    formData.value.warehouseName = warehouse.warehouseName
  }
  await updateStockQuantity()
}

/** 加载部门列表 */
const loadDeptList = async () => {
  try {
    const list = await DeptApi.getSimpleDeptList()
    deptOptions.value = handleTree(list)
  } catch (error) {
    console.error('加载部门列表失败:', error)
  }
}

/** 加载库房列表 */
const loadWarehouseList = async () => {
  try {
    const data = await WarehouseApi.getWarehousePage({ pageNo: 1, pageSize: 100, status: 0 })
    allWarehouseList.value = data.list || []
    // 默认显示所有启用的库房
    warehouseOptions.value = allWarehouseList.value
  } catch (error) {
    console.error('加载库房列表失败:', error)
  }
}

/** 加载物资列表 */
const loadMaterialList = async () => {
  try {
    // 加载所有物资信息（最多200条）
    const list = await MaterialInfoApi.getMaterialInfoListByName('')
    // 加载所有入库库存记录，构建物资名称->库房名称映射
    const stockData = await MaterialInboundApi.getMaterialInboundPage({ pageNo: 1, pageSize: 200 })
    const materialWarehouseMap: Record<string, Set<string>> = {}
    if (stockData?.list) {
      for (const record of stockData.list) {
        if (record.materialName && record.storageRoom && record.stockQuantity > 0) {
          if (!materialWarehouseMap[record.materialName]) {
            materialWarehouseMap[record.materialName] = new Set()
          }
          materialWarehouseMap[record.materialName].add(record.storageRoom)
        }
      }
    }
    // 合并库房名称到物资选项
    materialOptions.value = (list || []).map(item => ({
      ...item,
      warehouseNames: materialWarehouseMap[item.materialName]
        ? [...materialWarehouseMap[item.materialName]].join('、')
        : undefined
    }))
  } catch (error) {
    console.error('加载物资列表失败:', error)
  }
}

/** 打开弹窗 */
const open = async (type: string, id?: number) => {
  dialogVisible.value = true
  dialogTitle.value = t('action.' + type)
  formType.value = type
  resetForm()

  // 加载下拉选项
  await Promise.all([loadDeptList(), loadWarehouseList(), loadMaterialList()])

  // 修改时，设置数据
  if (id) {
    formLoading.value = true
    try {
      const data = await MaterialOutboundApi.getMaterialOutbound(id)
      formData.value = {
        id: data.id,
        outboundType: data.outboundType,
        materialId: data.materialId,
        materialName: data.materialName,
        specification: data.specification,
        unit: data.unit,
        quantity: data.quantity,
        receiverName: data.receiverName,
        deptId: data.deptId,
        purpose: data.purpose,
        salePrice: data.salePrice,
        purchasePrice: data.purchasePrice,
        saleAmount: data.saleAmount,
        warehouseId: data.warehouseId,
        remark: data.remark,
        outboundTime: data.outboundTime
      }
    } finally {
      formLoading.value = false
    }
  }
}
defineExpose({ open })

/** 提交表单 */
const emit = defineEmits(['success'])
const submitForm = async () => {
  await formRef.value.validate()
  
  // 校验出库数量不能大于库存数量
  if (formData.value.quantity && stockQuantity.value > 0) {
    const qty = typeof formData.value.quantity === 'number' ? formData.value.quantity : parseFloat(formData.value.quantity)
    if (qty > stockQuantity.value) {
      message.error(`出库数量(${qty})不能大于当前库存数量(${stockQuantity.value})`)
      return
    }
  }
  
  formLoading.value = true
  try {
    const data = formData.value as unknown as MaterialOutboundVO
    if (formType.value === 'create') {
      await MaterialOutboundApi.createMaterialOutbound(data)
      message.success(t('common.createSuccess'))
    } else {
      await MaterialOutboundApi.updateMaterialOutbound(data)
      message.success(t('common.updateSuccess'))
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
    outboundType: 1,
    materialId: undefined,
    materialName: undefined,
    specification: undefined,
    unit: undefined,
    quantity: undefined,
    receiverName: undefined,
    deptId: undefined,
    purpose: undefined,
    salePrice: undefined,
    purchasePrice: undefined,
    saleAmount: undefined,
    warehouseId: undefined,
    remark: undefined,
    outboundTime: dayjs().format('YYYY-MM-DD HH:mm:ss')
  }
  materialOptions.value = []
  allWarehouseList.value = []
  warehouseOptions.value = []
  stockQuantity.value = 0
  formRef.value?.resetFields()
}
</script>
