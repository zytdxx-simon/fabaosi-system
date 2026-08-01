<template>
  <Dialog :title="dialogTitle" v-model="dialogVisible" width="1200px">
    <el-form
      ref="formRef"
      :model="formData"
      :rules="formRules"
      label-width="100px"
      v-loading="formLoading"
    >
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="物资名称" prop="materialName">
            <el-autocomplete
              v-model="formData.materialName"
              :fetch-suggestions="handleMaterialNameSearch"
              placeholder="请输入或选择物资名称"
              clearable
              class="!w-100%"
              @select="handleMaterialNameSelect"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="物资编码" prop="materialCode">
            <el-input v-model="formData.materialCode" placeholder="请输入物资编码，选择已有物资后自动填充" />
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="规格型号" prop="specification">
            <el-input v-model="formData.specification" placeholder="例如20件/箱" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="单位" prop="unit">
            <el-select v-model="formData.unit" placeholder="请选择单位" class="!w-100%">
              <el-option
                v-for="dict in getStrDictOptions(DICT_TYPE.FABAOSI_MATERIAL_UNIT)"
                :key="dict.value"
                :label="dict.label"
                :value="dict.value"
              />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="数量" prop="quantity">
            <el-input-number v-model="formData.quantity" :min="0" :step="1" placeholder="请输入数量" class="!w-100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="所属分类" prop="categoryId">
            <el-tree-select
              v-model="formData.categoryId"
              :data="categoryTreeOptions"
              :props="defaultProps"
              check-strictly
              default-expand-all
              placeholder="请选择所属分类"
              clearable
              class="!w-100%"
            />
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="采购单价" prop="purchasePrice">
            <el-input-number v-model="formData.purchasePrice" :min="0" :precision="2" :step="0.01" placeholder="请输入采购单价" class="!w-100%" />
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="存放库房" prop="storageRoom">
            <el-select v-model="formData.storageRoom" placeholder="请选择存放库房" clearable class="!w-100%">
              <el-option
                v-for="warehouse in warehouseList"
                :key="warehouse.id"
                :label="warehouse.warehouseName"
                :value="warehouse.warehouseName"
              />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="保质期(天)" prop="shelfLife">
            <el-input-number v-model="formData.shelfLife" :min="0" :max="99999" placeholder="请输入保质期" class="!w-100%" />
          </el-form-item>
        </el-col>
      </el-row>

      <el-form-item label="备注" prop="remark">
        <el-input v-model="formData.remark" type="textarea" :rows="3" placeholder="请输入备注" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="submitForm" type="primary" :disabled="formLoading">确 定</el-button>
      <el-button @click="dialogVisible = false">取 消</el-button>
    </template>
  </Dialog>
</template>

<script setup lang="ts">
import { MaterialInboundApi, MaterialInboundVO } from '@/api/fabaosi/materialInbound'
import { MaterialInfoApi, MaterialInfoVO } from '@/api/fabaosi/materialInfo'
import { MaterialCategoryApi } from '@/api/fabaosi/materialCategory'
import { WarehouseApi, WarehouseVO } from '@/api/fabaosi/warehouse'
import { defaultProps } from '@/utils/tree'
import { DICT_TYPE, getStrDictOptions } from '@/utils/dict'
import { ElMessageBox } from 'element-plus'

/** 物资入库表单 */
defineOptions({ name: 'FabaosiMaterialInboundForm' })

const { t } = useI18n() // 国际化
const message = useMessage() // 消息弹窗

const dialogVisible = ref(false) // 弹窗的是否展示
const dialogTitle = ref('') // 弹窗的标题
const formLoading = ref(false) // 表单的加载中
const formType = ref('') // 表单的类型：create - 新增；update - 修改
const formData = ref({
  id: undefined,
  materialName: undefined,
  materialCode: undefined,
  specification: undefined,
  unit: undefined,
  quantity: 0,
  purchasePrice: undefined,
  suggestedPrice: undefined,
  warningStock: 0,
  categoryId: undefined,
  isForSale: 0,
  storageRoom: undefined,
  shelfLife: undefined,
  remark: undefined
})
const formRules = reactive({
  materialName: [{ required: true, message: '物资名称不能为空', trigger: 'blur' }],
  unit: [{ required: true, message: '单位不能为空', trigger: 'change' }],
  warningStock: [{ required: true, message: '警戒库存不能为空', trigger: 'blur' }]
})
const formRef = ref() // 表单 Ref
const categoryTreeOptions = ref<any[]>([]) // 分类树选项
const warehouseList = ref<WarehouseVO[]>([]) // 库房列表
const materialNameOptions = ref<MaterialInfoVO[]>([]) // 物资名称选项（保留用于数据查找）

/** 加载分类树选项 */
const loadCategoryTree = async () => {
  try {
    const tree = await MaterialCategoryApi.getMaterialCategoryTree()
    categoryTreeOptions.value = tree
  } catch (error) {
    console.error('加载分类树失败:', error)
  }
}

/** 加载库房列表 */
const loadWarehouseList = async () => {
  try {
    const data = await WarehouseApi.getWarehousePage({ pageNo: 1, pageSize: 200, status: 0 })
    warehouseList.value = data.list
  } catch (error) {
    console.error('加载库房列表失败:', error)
  }
}

/** 物资名称搜索（远程搜索，el-autocomplete 的 fetch-suggestions） */
const handleMaterialNameSearch = async (query: string, callback: Function) => {
  if (!query) {
    callback([])
    return
  }
  try {
    const list = await MaterialInfoApi.getMaterialInfoListByName(query)
    materialNameOptions.value = list
    // 格式化为 autocomplete 需要的数据结构
    const suggestions = list.map(item => ({
      value: item.materialName,
      materialCode: item.materialCode,
      specification: item.specification,
      unit: item.unit,
      categoryId: item.categoryId
    }))
    callback(suggestions)
  } catch (error) {
    console.error('搜索物资名称失败:', error)
    callback([])
  }
}

/** 物资名称选择（从建议列表选择已有物资，自动填充其他字段） */
const handleMaterialNameSelect = (item: any) => {
  if (item) {
    formData.value.materialCode = item.materialCode || undefined
    formData.value.specification = item.specification || undefined
    formData.value.unit = item.unit || undefined
    formData.value.categoryId = item.categoryId || undefined
  }
}

/** 打开弹窗 */
const open = async (type: string, id?: number) => {
  dialogVisible.value = true
  dialogTitle.value = t('action.' + type)
  formType.value = type
  resetForm()
  
  // 加载分类树和库房列表
  await Promise.all([loadCategoryTree(), loadWarehouseList()])

  // 修改时，设置数据
  if (id) {
    formLoading.value = true
    try {
      const data = await MaterialInboundApi.getMaterialInbound(id)
      formData.value = {
        id: data.id,
        materialName: data.materialName,
        materialCode: data.materialCode,
        specification: data.specification,
        unit: data.unit,
        quantity: data.quantity,
        purchasePrice: data.purchasePrice,
        suggestedPrice: data.suggestedPrice,
        warningStock: data.warningStock,
        categoryId: data.categoryId,
        isForSale: data.isForSale,
        storageRoom: data.storageRoom,
        shelfLife: data.shelfLife,
        remark: data.remark
      }
    } finally {
      formLoading.value = false
    }
  }
}
defineExpose({ open }) // 提供 open 方法，用于打开弹窗

/** 提交表单 */
const emit = defineEmits(['success']) // 定义 success 事件
const submitForm = async () => {
  // 校验表单
  await formRef.value.validate()
  
  // 入库确定前确认提示
  if (formType.value === 'create') {
    try {
      await ElMessageBox.confirm(
        '确定入库吗？数据不能更改。',
        '确认入库',
        { confirmButtonText: '确定入库', cancelButtonText: '取消', type: 'warning' }
      )
    } catch {
      return
    }
  }
  
  // 提交请求
  formLoading.value = true
  try {
    const data = formData.value as unknown as MaterialInboundVO
    if (formType.value === 'create') {
      await MaterialInboundApi.createMaterialInbound(data)
      message.success(t('common.createSuccess'))
    } else {
      await MaterialInboundApi.updateMaterialInbound(data)
      message.success(t('common.updateSuccess'))
    }
    dialogVisible.value = false
    // 发送操作成功的事件
    emit('success')
  } finally {
    formLoading.value = false
  }
}

/** 重置表单 */
const resetForm = () => {
  formData.value = {
    id: undefined,
    materialName: undefined,
    materialCode: undefined,
    specification: undefined,
    unit: undefined,
    quantity: 0,
    purchasePrice: undefined,
    suggestedPrice: undefined,
    warningStock: 0,
    categoryId: undefined,
    isForSale: 0,
    storageRoom: undefined,
    shelfLife: undefined,
    remark: undefined
  }
  materialNameOptions.value = []
  formRef.value?.resetFields()
}
</script>
