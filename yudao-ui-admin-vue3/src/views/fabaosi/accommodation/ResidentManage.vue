<template>
  <ContentWrap>
    <el-form ref="queryFormRef" :inline="true" :model="queryParams" class="-mb-15px" label-width="68px">
      <el-form-item label="姓名" prop="name">
        <el-input v-model="queryParams.name" class="!w-240px" clearable placeholder="请输入姓名" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="身份证号" prop="idCard">
        <el-input v-model="queryParams.idCard" class="!w-240px" clearable placeholder="请输入身份证号" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="分类" prop="category">
        <el-select v-model="queryParams.category" class="!w-240px" clearable placeholder="请选择分类">
          <el-option label="居士" :value="1" />
          <el-option label="僧众" :value="2" />
          <el-option label="其他" :value="3" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery"><Icon class="mr-5px" icon="ep:search" /> 搜索</el-button>
        <el-button @click="resetQuery"><Icon class="mr-5px" icon="ep:refresh" /> 重置</el-button>
        <el-button v-hasPermi="['fabaosi:resident:create']" plain type="primary" @click="openForm('create')">
          <Icon class="mr-5px" icon="ep:plus" /> 新增
        </el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <ContentWrap>
    <el-table v-loading="loading" :data="list" :stripe="true" :show-overflow-tooltip="true">
      <el-table-column label="编号" align="center" prop="id" width="80" />
      <el-table-column label="姓名" align="center" prop="name" min-width="120" />
      <el-table-column label="性别" align="center" prop="gender" width="80">
        <template #default="scope">
          {{ scope.row.gender === 1 ? '女' : scope.row.gender === 2 ? '男' : '-' }}
        </template>
      </el-table-column>
      <el-table-column label="年龄" align="center" prop="age" width="80" />
      <el-table-column label="身份证号" align="center" prop="idCard" min-width="180" />
      <el-table-column label="分类" align="center" prop="category" width="100">
        <template #default="scope">
          {{ scope.row.category === 1 ? '居士' : scope.row.category === 2 ? '僧众' : scope.row.category === 3 ? '其他' : '-' }}
        </template>
      </el-table-column>
      <el-table-column label="当前床位" align="center" prop="currentBedDesc" min-width="150" />
      <el-table-column label="来源" align="center" prop="sourceType" width="100">
        <template #default="scope">
          {{ scope.row.sourceType === 1 ? '活动报名' : '手工录入' }}
        </template>
      </el-table-column>
      <el-table-column label="备注" align="center" prop="remark" min-width="150" />
      <el-table-column label="操作" align="center" width="180">
        <template #default="scope">
          <el-button v-hasPermi="['fabaosi:resident:update']" link type="primary" @click="openForm('update', scope.row.id)">
            <Icon icon="ep:edit" /> 编辑
          </el-button>
          <el-button v-hasPermi="['fabaosi:resident:delete']" link type="danger" @click="handleDelete(scope.row.id)">
            <Icon icon="ep:delete" /> 删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <Pagination v-model:limit="queryParams.pageSize" v-model:page="queryParams.pageNo" :total="total" @pagination="getList" />
  </ContentWrap>

  <!-- 表单弹窗 -->
  <el-dialog v-model="formVisible" :title="formTitle" width="600px" :close-on-click-modal="false">
    <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
      <el-form-item label="姓名" prop="name">
        <el-input v-model="formData.name" placeholder="请输入姓名" />
      </el-form-item>
      <el-form-item label="性别" prop="gender">
        <el-radio-group v-model="formData.gender">
          <el-radio :label="1">女</el-radio>
          <el-radio :label="2">男</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="年龄" prop="age">
        <el-input-number v-model="formData.age" :min="0" :max="150" class="w-100%" />
      </el-form-item>
      <el-form-item label="身份证号" prop="idCard">
        <el-input v-model="formData.idCard" placeholder="请输入身份证号" />
      </el-form-item>
      <el-form-item label="分类" prop="category">
        <el-select v-model="formData.category" placeholder="请选择分类" class="w-100%">
          <el-option label="居士" :value="1" />
          <el-option label="僧众" :value="2" />
          <el-option label="其他" :value="3" />
        </el-select>
      </el-form-item>
      <el-form-item label="手机号" prop="phone">
        <el-input v-model="formData.phone" placeholder="请输入手机号" />
      </el-form-item>
      <el-form-item label="备注" prop="remark">
        <el-input v-model="formData.remark" type="textarea" :rows="3" placeholder="请输入备注" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="formVisible = false">取消</el-button>
      <el-button type="primary" @click="handleSubmit">确定</el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { ResidentApi, ResidentVO } from '@/api/fabaosi/accommodation/resident'
import { ElMessage } from 'element-plus'

defineOptions({ name: 'FabaosiResidentManage' })

const message = useMessage()
const loading = ref(true)
const list = ref<ResidentVO[]>([])
const total = ref(0)
const queryFormRef = ref()
const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  name: '',
  idCard: '',
  category: undefined as number | undefined
})

const getList = async () => {
  loading.value = true
  try {
    const data = await ResidentApi.getPage(queryParams)
    list.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  queryParams.pageNo = 1
  getList()
}

const resetQuery = () => {
  queryFormRef.value.resetFields()
  handleQuery()
}

const formVisible = ref(false)
const formTitle = ref('')
const formRef = ref()
const formData = ref<ResidentVO>({
  name: '',
  gender: 1,
  age: 0,
  idCard: '',
  category: 1,
  phone: '',
  remark: ''
})
const formRules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }]
}

const openForm = (type: string, id?: number) => {
  formVisible.value = true
  if (type === 'create') {
    formTitle.value = '新增住宿人员'
    formData.value = { name: '', gender: 1, age: 0, idCard: '', category: 1, phone: '', remark: '' }
  } else {
    formTitle.value = '编辑住宿人员'
    loadData(id!)
  }
}

const loadData = async (id: number) => {
  formData.value = await ResidentApi.get(id)
}

const handleSubmit = async () => {
  await formRef.value.validate()
  if (formData.value.id) {
    await ResidentApi.update(formData.value)
    ElMessage.success('更新成功')
  } else {
    await ResidentApi.create(formData.value)
    ElMessage.success('创建成功')
  }
  formVisible.value = false
  getList()
}

const handleDelete = async (id: number) => {
  try {
    await message.delConfirm()
    await ResidentApi.delete(id)
    ElMessage.success('删除成功')
    getList()
  } catch {}
}

onMounted(() => {
  getList()
})
</script>
