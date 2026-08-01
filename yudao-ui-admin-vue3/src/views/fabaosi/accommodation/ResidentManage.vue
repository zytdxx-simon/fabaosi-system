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
          <el-option label="法师" value="fashi" />
          <el-option label="居士" value="jushi" />
          <el-option label="义工" value="yigong" />
          <el-option label="访客" value="fangke" />
          <el-option label="其他" value="qita" />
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
          <span v-if="scope.row.gender === 'MAN'">男</span>
          <span v-else-if="scope.row.gender === 'WOMAN'">女</span>
          <span v-else-if="scope.row.gender === 'NOLIMIT'">不限</span>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center" prop="status" width="100">
        <template #default="scope">
          <el-tag v-if="scope.row.status === 'PENDING'" type="warning">待审核</el-tag>
          <el-tag v-else-if="scope.row.status === 'APPROVED'" type="success">已通过</el-tag>
          <el-tag v-else-if="scope.row.status === 'REJECTED'" type="danger">已拒绝</el-tag>
          <el-tag v-else-if="scope.row.status === 'CHECKED_IN'" type="primary">已入住</el-tag>
          <el-tag v-else-if="scope.row.status === 'CHECKED_OUT'" type="info">已离开</el-tag>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="年龄" align="center" prop="age" width="80" />
      <el-table-column label="身份证号" align="center" prop="idCard" min-width="180" />
      <el-table-column label="民族" align="center" prop="nation" width="100" />
      <el-table-column label="联系电话" align="center" prop="phone" width="120" />
      <el-table-column label="登记日期" align="center" prop="registerDate" width="110" />
      <el-table-column label="当前床位" align="center" prop="currentBedDesc" min-width="150" />
      <el-table-column label="来源" align="center" prop="sourceType" width="100">
        <template #default="scope">
          {{ scope.row.sourceType === 'ACTIVITY' ? '活动报名' : scope.row.sourceType === 'MANUAL' ? '手动建档' : '手工录入' }}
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
    <el-form ref="formRef" :model="formData" :rules="formRules" label-width="120px">
      <el-form-item label="姓名" prop="name">
        <el-input v-model="formData.name" placeholder="请输入姓名" />
      </el-form-item>
      <el-form-item label="性别" prop="gender">
        <el-radio-group v-model="formData.gender">
          <el-radio label="WOMAN">女</el-radio>
          <el-radio label="MAN">男</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="formData.status" placeholder="请选择状态" class="w-100%">
          <el-option label="待审核" value="PENDING" />
          <el-option label="已通过" value="APPROVED" />
          <el-option label="已拒绝" value="REJECTED" />
          <el-option label="已入住" value="CHECKED_IN" />
          <el-option label="已离开" value="CHECKED_OUT" />
        </el-select>
      </el-form-item>
      <el-form-item label="年龄" prop="age">
        <el-input-number v-model="formData.age" :min="0" :max="150" class="w-100%" />
      </el-form-item>
      <el-form-item label="身份证号" prop="idCard">
        <el-input v-model="formData.idCard" placeholder="请输入身份证号" />
      </el-form-item>
      <el-form-item label="身份证有效期限" prop="idCardValidity">
        <el-input v-model="formData.idCardValidity" placeholder="如：2020.01.01-2030.01.01" />
      </el-form-item>
      <el-form-item label="民族" prop="nation">
        <el-select v-model="formData.nation" filterable placeholder="请选择民族" class="w-100%">
          <el-option label="汉族" value="汉族" />
          <el-option label="蒙古族" value="蒙古族" />
          <el-option label="回族" value="回族" />
          <el-option label="藏族" value="藏族" />
          <el-option label="维吾尔族" value="维吾尔族" />
          <el-option label="苗族" value="苗族" />
          <el-option label="彝族" value="彝族" />
          <el-option label="壮族" value="壮族" />
          <el-option label="布依族" value="布依族" />
          <el-option label="朝鲜族" value="朝鲜族" />
          <el-option label="满族" value="满族" />
          <el-option label="侗族" value="侗族" />
          <el-option label="瑶族" value="瑶族" />
          <el-option label="白族" value="白族" />
          <el-option label="土家族" value="土家族" />
          <el-option label="哈尼族" value="哈尼族" />
          <el-option label="哈萨克族" value="哈萨克族" />
          <el-option label="傣族" value="傣族" />
          <el-option label="黎族" value="黎族" />
          <el-option label="傈僳族" value="傈僳族" />
          <el-option label="佤族" value="佤族" />
          <el-option label="畲族" value="畲族" />
          <el-option label="高山族" value="高山族" />
          <el-option label="拉祜族" value="拉祜族" />
          <el-option label="水族" value="水族" />
          <el-option label="东乡族" value="东乡族" />
          <el-option label="纳西族" value="纳西族" />
          <el-option label="景颇族" value="景颇族" />
          <el-option label="柯尔克孜族" value="柯尔克孜族" />
          <el-option label="土族" value="土族" />
          <el-option label="达斡尔族" value="达斡尔族" />
          <el-option label="仫佬族" value="仫佬族" />
          <el-option label="羌族" value="羌族" />
          <el-option label="布朗族" value="布朗族" />
          <el-option label="撒拉族" value="撒拉族" />
          <el-option label="毛南族" value="毛南族" />
          <el-option label="仡佬族" value="仡佬族" />
          <el-option label="锡伯族" value="锡伯族" />
          <el-option label="阿昌族" value="阿昌族" />
          <el-option label="普米族" value="普米族" />
          <el-option label="塔吉克族" value="塔吉克族" />
          <el-option label="怒族" value="怒族" />
          <el-option label="乌孜别克族" value="乌孜别克族" />
          <el-option label="俄罗斯族" value="俄罗斯族" />
          <el-option label="鄂温克族" value="鄂温克族" />
          <el-option label="德昂族" value="德昂族" />
          <el-option label="保安族" value="保安族" />
          <el-option label="裕固族" value="裕固族" />
          <el-option label="京族" value="京族" />
          <el-option label="塔塔尔族" value="塔塔尔族" />
          <el-option label="独龙族" value="独龙族" />
          <el-option label="鄂伦春族" value="鄂伦春族" />
          <el-option label="赫哲族" value="赫哲族" />
          <el-option label="门巴族" value="门巴族" />
          <el-option label="珞巴族" value="珞巴族" />
          <el-option label="基诺族" value="基诺族" />
        </el-select>
      </el-form-item>
      <el-form-item label="出生日期" prop="birthDate">
        <el-date-picker v-model="formData.birthDate" type="date" placeholder="请选择出生日期" class="w-100%" />
      </el-form-item>
      <el-form-item label="籍贯" prop="nativePlace">
        <el-input v-model="formData.nativePlace" placeholder="请输入籍贯" />
      </el-form-item>
      <el-form-item label="登记日期" prop="registerDate">
        <el-date-picker v-model="formData.registerDate" type="date" placeholder="请选择登记日期" class="w-100%" />
      </el-form-item>
      <el-form-item label="手机号" prop="phone">
        <el-input v-model="formData.phone" placeholder="请输入手机号" />
      </el-form-item>
      <el-form-item label="地址" prop="address">
        <el-input v-model="formData.address" type="textarea" :rows="2" placeholder="请输入地址" />
      </el-form-item>
      <el-form-item label="收缴火种" prop="fireSeedCollection">
        <el-radio-group v-model="formData.fireSeedCollection">
          <el-radio label="有">有</el-radio>
          <el-radio label="无">无</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="入住开始时间" prop="liveBeginDate">
        <el-date-picker v-model="formData.liveBeginDate" type="date" placeholder="请选择入住开始时间" class="w-100%" />
      </el-form-item>
      <el-form-item label="入住离开时间" prop="liveEndDate">
        <el-date-picker v-model="formData.liveEndDate" type="date" placeholder="请选择入住离开时间" class="w-100%" />
      </el-form-item>
      <el-form-item label="入住房间ID" prop="liveRoomId">
        <el-input-number v-model="formData.liveRoomId" :min="0" placeholder="系统自动分配" disabled class="w-100%" />
      </el-form-item>
      <el-form-item label="入住房间" prop="liveRoomDesc">
        <el-input v-model="formData.liveRoomDesc" placeholder="系统自动生成" disabled />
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
  gender: 'NOLIMIT',
  age: 0,
  idCard: '',
  category: '',
  phone: '',
  remark: '',
  registerDate: undefined,
  nation: '',
  nativePlace: '',
  birthDate: undefined,
  address: '',
  idCardValidity: '',
  fireSeedCollection: '无',
  liveBeginDate: undefined,
  liveEndDate: undefined,
  liveRoomId: undefined,
  liveRoomDesc: '',
  status: 'PENDING'
})
const formRules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }]
}

const openForm = (type: string, id?: number) => {
  formVisible.value = true
  if (type === 'create') {
    formTitle.value = '新增住宿人员'
    formData.value = { 
      name: '', 
      gender: 'NOLIMIT', 
      age: 0, 
      idCard: '', 
      category: '', 
      phone: '', 
      remark: '',
      registerDate: undefined,
      nation: '',
      nativePlace: '',
      birthDate: undefined,
      address: '',
      idCardValidity: '',
      fireSeedCollection: '无',
      liveBeginDate: undefined,
      liveEndDate: undefined,
      liveRoomId: undefined,
      liveRoomDesc: '',
      status: 'PENDING'
    }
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
