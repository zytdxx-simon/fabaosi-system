<template>
  <Dialog v-model="dialogVisible" :title="dialogTitle" width="760px">
    <el-form ref="formRef" v-loading="formLoading" :model="formData" :rules="formRules" label-width="120px">
      <el-row :gutter="16">
        <el-col :span="12">
          <el-form-item label="财务联系人" prop="contactName">
            <el-input v-model="formData.contactName" placeholder="请输入联系人" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="联系电话" prop="contactPhone">
            <el-input v-model="formData.contactPhone" placeholder="请输入联系电话" />
          </el-form-item>
        </el-col>
      </el-row>
      <el-form-item label="微信二维码" prop="contactWechatQr">
        <UploadImg v-model="formData.contactWechatQr" :limit="1" />
      </el-form-item>
      <el-row :gutter="16">
        <el-col :span="12">
          <el-form-item label="户名" prop="accountName">
            <el-input v-model="formData.accountName" placeholder="请输入户名" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="卡号" prop="bankCardNo">
            <el-input v-model="formData.bankCardNo" placeholder="请输入卡号" />
          </el-form-item>
        </el-col>
      </el-row>
      <el-form-item label="开户行" prop="bankName">
        <el-input v-model="formData.bankName" placeholder="请输入开户行" />
      </el-form-item>
      <el-form-item label="账号" prop="bankAccountNo">
        <el-input v-model="formData.bankAccountNo" placeholder="请输入账号" />
      </el-form-item>
      <el-form-item label="对公收款码" prop="corporateQr">
        <UploadImg v-model="formData.corporateQr" :limit="1" />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-radio-group v-model="formData.status">
          <el-radio :label="0">启用</el-radio>
          <el-radio :label="1">停用</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="备注" prop="remark">
        <el-input v-model="formData.remark" type="textarea" :rows="3" placeholder="请输入备注" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button :loading="formLoading" type="primary" @click="submitForm">确定</el-button>
      <el-button @click="dialogVisible = false">取消</el-button>
    </template>
  </Dialog>
</template>

<script lang="ts" setup>
import { UploadImg } from '@/components/UploadFile'
import { FinanceInfoApi, FinanceInfoVO } from '@/api/fabaosi/finance-info'

defineOptions({ name: 'FabaosiFinanceInfoForm' })

const { t } = useI18n()
const message = useMessage()
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formLoading = ref(false)
const formType = ref('')
const formRef = ref()
const formData = ref<FinanceInfoVO>({
  contactName: '',
  contactWechatQr: '',
  contactPhone: '',
  accountName: '',
  bankCardNo: '',
  bankName: '',
  bankAccountNo: '',
  corporateQr: '',
  status: 0,
  remark: ''
})

const formRules = reactive({
  status: [{ required: true, message: '状态不能为空', trigger: 'change' }]
})

const open = async (type: string, id?: number) => {
  dialogVisible.value = true
  dialogTitle.value = t('action.' + type)
  formType.value = type
  resetForm()
  if (id) {
    formLoading.value = true
    try {
      formData.value = await FinanceInfoApi.get(id)
    } finally {
      formLoading.value = false
    }
  }
}
defineExpose({ open })

const emit = defineEmits(['success'])
const submitForm = async () => {
  const valid = await formRef.value.validate()
  if (!valid) return
  formLoading.value = true
  try {
    if (formType.value === 'create') {
      await FinanceInfoApi.create(formData.value)
      message.success(t('common.createSuccess'))
    } else {
      await FinanceInfoApi.update(formData.value)
      message.success(t('common.updateSuccess'))
    }
    dialogVisible.value = false
    emit('success')
  } finally {
    formLoading.value = false
  }
}

const resetForm = () => {
  formData.value = {
    contactName: '',
    contactWechatQr: '',
    contactPhone: '',
    accountName: '',
    bankCardNo: '',
    bankName: '',
    bankAccountNo: '',
    corporateQr: '',
    status: 0,
    remark: ''
  }
  formRef.value?.resetFields()
}
</script>
