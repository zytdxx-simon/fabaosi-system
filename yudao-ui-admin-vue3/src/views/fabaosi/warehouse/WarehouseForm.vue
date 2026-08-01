<template>
  <Dialog :title="dialogTitle" v-model="dialogVisible" width="1200px">
    <el-form
      ref="formRef"
      :model="formData"
      :rules="formRules"
      label-width="120px"
      v-loading="formLoading"
    >
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="库房编码" prop="warehouseCode">
            <el-input v-model="formData.warehouseCode" placeholder="请输入库房编码" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="库房名称" prop="warehouseName">
            <el-input v-model="formData.warehouseName" placeholder="请输入库房名称" />
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="库房类型" prop="warehouseType">
            <el-select v-model="formData.warehouseType" placeholder="请选择库房类型" class="!w-100%">
              <el-option
                v-for="dict in getStrDictOptions(DICT_TYPE.FABAOSI_WAREHOUSE_TYPE)"
                :key="dict.value"
                :label="dict.label"
                :value="dict.value"
              />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="位置" prop="location">
            <el-input v-model="formData.location" placeholder="请输入位置" />
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="所属部门" prop="deptId">
            <el-tree-select
              v-model="formData.deptId"
              :data="deptOptions"
              :props="defaultProps"
              check-strictly
              node-key="id"
              placeholder="请选择所属部门"
              clearable
              class="!w-100%"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="负责人" prop="manager">
            <el-input v-model="formData.manager" placeholder="请输入负责人" />
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="联系电话" prop="contactPhone">
            <el-input v-model="formData.contactPhone" placeholder="请输入联系电话" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="库房状态" prop="status">
            <el-radio-group v-model="formData.status">
              <el-radio :value="0">启用</el-radio>
              <el-radio :value="1">停用</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="温湿度要求" prop="temperatureHumidity">
            <el-input v-model="formData.temperatureHumidity" placeholder="例如：温度20-25℃，湿度40-60%" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="盘点周期(天)" prop="checkCycle">
            <el-input-number v-model="formData.checkCycle" :min="0" :max="99999" placeholder="请输入盘点周期" class="!w-100%" />
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="最大容量" prop="maxCapacity">
            <el-input-number v-model="formData.maxCapacity" :min="0" :precision="2" :step="0.01" placeholder="请输入最大容量" class="!w-100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="备注" prop="remark">
            <el-input v-model="formData.remark" placeholder="请输入备注" />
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
import { WarehouseApi, WarehouseVO } from '@/api/fabaosi/warehouse'
import * as DeptApi from '@/api/system/dept'
import { defaultProps, handleTree } from '@/utils/tree'
import { DICT_TYPE, getStrDictOptions } from '@/utils/dict'

/** 库房管理表单 */
defineOptions({ name: 'FabaosiWarehouseForm' })

const { t } = useI18n()
const message = useMessage()

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formLoading = ref(false)
const formType = ref('')
const formData = ref({
  id: undefined,
  warehouseCode: undefined,
  warehouseName: undefined,
  warehouseType: undefined,
  location: undefined,
  deptId: undefined,
  manager: undefined,
  contactPhone: undefined,
  status: 0,
  temperatureHumidity: undefined,
  checkCycle: undefined,
  maxCapacity: undefined,
  remark: undefined
})
const formRules = reactive({
  warehouseCode: [{ required: true, message: '库房编码不能为空', trigger: 'blur' }],
  warehouseName: [{ required: true, message: '库房名称不能为空', trigger: 'blur' }],
  warehouseType: [{ required: true, message: '库房类型不能为空', trigger: 'change' }],
  status: [{ required: true, message: '库房状态不能为空', trigger: 'change' }]
})
const formRef = ref()
const deptOptions = ref<any[]>([])

/** 加载部门列表 */
const loadDeptList = async () => {
  try {
    const list = await DeptApi.getSimpleDeptList()
    deptOptions.value = handleTree(list)
  } catch (error) {
    console.error('加载部门列表失败:', error)
  }
}

/** 打开弹窗 */
const open = async (type: string, id?: number) => {
  dialogVisible.value = true
  dialogTitle.value = t('action.' + type)
  formType.value = type
  resetForm()
  
  await loadDeptList()

  if (id) {
    formLoading.value = true
    try {
      const data = await WarehouseApi.getWarehouse(id)
      formData.value = {
        id: data.id,
        warehouseCode: data.warehouseCode,
        warehouseName: data.warehouseName,
        warehouseType: data.warehouseType,
        location: data.location,
        deptId: data.deptId,
        manager: data.manager,
        contactPhone: data.contactPhone,
        status: data.status,
        temperatureHumidity: data.temperatureHumidity,
        checkCycle: data.checkCycle,
        maxCapacity: data.maxCapacity,
        remark: data.remark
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
  formLoading.value = true
  try {
    const data = formData.value as unknown as WarehouseVO
    if (formType.value === 'create') {
      await WarehouseApi.createWarehouse(data)
      message.success(t('common.createSuccess'))
    } else {
      await WarehouseApi.updateWarehouse(data)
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
    warehouseCode: undefined,
    warehouseName: undefined,
    warehouseType: undefined,
    location: undefined,
    deptId: undefined,
    manager: undefined,
    contactPhone: undefined,
    status: 0,
    temperatureHumidity: undefined,
    checkCycle: undefined,
    maxCapacity: undefined,
    remark: undefined
  }
  formRef.value?.resetFields()
}
</script>
