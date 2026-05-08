<template>
  <Dialog :title="dialogTitle" v-model="dialogVisible">
    <el-form
      ref="formRef"
      :model="formData"
      :rules="formRules"
      label-width="100px"
      v-loading="formLoading"
    >
      <el-form-item label="链接名称" prop="name">
        <el-input v-model="formData.name" placeholder="请输入链接名称，如：活动列表" />
      </el-form-item>
      <el-form-item label="链接URL" prop="url">
        <el-input v-model="formData.url" placeholder="请输入链接URL，如：/mobile/activity/list">
          <template #append>
            <el-button @click="handleSelectUrl">选择</el-button>
          </template>
        </el-input>
        <div class="form-tip">提示：以 / 开头的相对路径，系统会自动拼接域名</div>
      </el-form-item>
      <el-form-item label="链接参数" prop="params">
        <el-input
          v-model="formData.params"
          type="textarea"
          :rows="4"
          placeholder='请输入JSON格式的参数，如：{"id":"1","type":"list"}'
        />
        <div class="form-tip">提示：参数将自动追加到URL后面，必须是合法的JSON格式</div>
      </el-form-item>
      <el-form-item label="备注" prop="remark">
        <el-input v-model="formData.remark" type="textarea" :rows="3" placeholder="请输入备注" />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-radio-group v-model="formData.status">
          <el-radio :value="0">启用</el-radio>
          <el-radio :value="1">停用</el-radio>
        </el-radio-group>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="submitForm" type="primary" :disabled="formLoading">确 定</el-button>
      <el-button @click="dialogVisible = false">取 消</el-button>
    </template>
  </Dialog>
</template>

<script lang="ts" setup>
import { WechatLinkApi, WechatLinkVO } from '@/api/fabaosi/wechatlink'

defineOptions({ name: 'WechatLinkForm' })

const { t } = useI18n()
const message = useMessage()

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formLoading = ref(false)
const formType = ref('')
const formData = ref<WechatLinkVO>({
  name: '',
  url: '',
  params: '',
  remark: '',
  status: 0
})
const formRules = reactive({
  name: [{ required: true, message: '链接名称不能为空', trigger: 'blur' }],
  url: [{ required: true, message: '链接URL不能为空', trigger: 'blur' }],
  status: [{ required: true, message: '状态不能为空', trigger: 'change' }]
})
const formRef = ref()

/** 打开弹窗 */
const open = async (type: string, id?: number) => {
  dialogVisible.value = true
  dialogTitle.value = type === 'create' ? '新增公众号链接' : '修改公众号链接'
  formType.value = type
  resetForm()
  
  // 修改时，设置数据
  if (id) {
    formLoading.value = true
    try {
      formData.value = await WechatLinkApi.get(id)
    } finally {
      formLoading.value = false
    }
  }
}
defineExpose({ open })

/** 提交表单 */
const emit = defineEmits(['success'])
const submitForm = async () => {
  // 校验参数格式
  if (formData.value.params) {
    try {
      JSON.parse(formData.value.params)
    } catch (e) {
      ElMessage.error('链接参数必须是合法的JSON格式')
      return
    }
  }
  
  // 校验URL格式
  if (!formData.value.url.startsWith('/')) {
    ElMessage.warning('链接URL建议以 / 开头')
  }
  
  const valid = await formRef.value.validate()
  if (!valid) return
  
  formLoading.value = true
  try {
    const data = formData.value as unknown as WechatLinkVO
    if (formType.value === 'create') {
      await WechatLinkApi.create(data)
      message.success(t('common.createSuccess'))
    } else {
      await WechatLinkApi.update(data)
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
    name: '',
    url: '',
    params: '',
    remark: '',
    status: 0
  }
  formRef.value?.resetFields()
}

/** 选择常用URL */
const handleSelectUrl = () => {
  const commonUrls = [
    { name: '活动列表', url: '/mobile/activity/list' },
    { name: '活动详情', url: '/mobile/activity/detail/1' },
    { name: '活动报名', url: '/mobile/activity/registration/1' }
  ]
  
  ElMessageBox.confirm(
    commonUrls.map((u, i) => `${i + 1}. ${u.name}: ${u.url}`).join('\n') + '\n\n请输入序号选择，或手动输入URL',
    '常用链接',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputPattern: /^[1-3]$/,
      inputPlaceholder: '请输入序号 (1-3)',
      inputErrorMessage: '请输入1-3之间的数字'
    }
  ).then(({ value }) => {
    const index = parseInt(value) - 1
    if (commonUrls[index]) {
      formData.value.url = commonUrls[index].url
      ElMessage.success('已选择：' + commonUrls[index].name)
    }
  }).catch(() => {})
}
</script>

<style scoped>
.form-tip {
  font-size: 12px;
  color: #999;
  margin-top: 4px;
  line-height: 1.5;
}
</style>
