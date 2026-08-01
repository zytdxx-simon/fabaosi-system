<template>
  <Dialog :title="dialogTitle" v-model="dialogVisible" width="800px">
    <el-form
      ref="formRef"
      :model="formData"
      :rules="formRules"
      label-width="120px"
      v-loading="formLoading"
    >
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="物资名称">
            <el-input v-model="materialInfo.materialName" disabled />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="规格型号" prop="specification">
            <el-input v-model="formData.specification" placeholder="请输入规格型号" />
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="修改前库存">
            <el-input-number v-model="formData.beforeStock" disabled class="!w-100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="修改后库存" prop="afterStock">
            <el-input-number v-model="formData.afterStock" :min="0" placeholder="请输入修改后的库存" class="!w-100%" />
          </el-form-item>
        </el-col>
      </el-row>

      <el-form-item label="变更原因" prop="remark">
        <el-input v-model="formData.remark" type="textarea" :rows="3" placeholder="请输入变更原因" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialogVisible = false">取 消</el-button>
      <el-button @click="submitForm" type="primary" :disabled="formLoading">确 定</el-button>
    </template>
  </Dialog>
</template>

<script setup lang="ts">
import { MaterialInboundApi, MaterialInboundVO, MaterialInboundChangeVO } from '@/api/fabaosi/materialInbound'

/** 物资入库变更表单 */
defineOptions({ name: 'FabaosiMaterialInboundChange' })

const { t } = useI18n()
const message = useMessage()

const dialogVisible = ref(false)
const dialogTitle = ref('库存变更')
const formLoading = ref(false)
const materialInfo = ref<any>({})
const formData = ref({
  id: undefined as number | undefined,
  beforeStock: 0,
  afterStock: undefined as number | undefined,
  specification: '',
  remark: ''
})
const formRules = reactive({
  afterStock: [{ required: true, message: '修改后库存不能为空', trigger: 'blur' }],
  remark: [{ required: true, message: '变更原因不能为空', trigger: 'blur' }]
})
const formRef = ref()

/** 打开弹窗 */
const open = async (row: MaterialInboundVO) => {
  dialogVisible.value = true
  resetForm()
  
  // 设置物资信息
  materialInfo.value = {
    materialName: row.materialName
  }
  
  // 设置表单数据
  formData.value.id = row.id
  formData.value.beforeStock = row.stockQuantity || 0
  formData.value.afterStock = row.stockQuantity || 0
  formData.value.specification = row.specification || ''
}

/** 提交表单 */
const emit = defineEmits(['success'])
const submitForm = async () => {
  await formRef.value.validate()
  
  formLoading.value = true
  try {
    const data: MaterialInboundChangeVO = {
      id: formData.value.id!,
      afterStock: formData.value.afterStock!,
      specification: formData.value.specification,
      remark: formData.value.remark
    }
    await MaterialInboundApi.changeMaterialInbound(data)
    message.success('变更成功')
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
    beforeStock: 0,
    afterStock: undefined,
    specification: '',
    remark: ''
  }
  formRef.value?.resetFields()
}

defineExpose({ open })
</script>
