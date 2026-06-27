<template>
  <ContentWrap>
    <el-form
      ref="queryFormRef"
      :inline="true"
      :model="queryParams"
      class="-mb-15px"
      label-width="68px"
    >
      <el-form-item label="姓名" prop="name">
        <el-input
          v-model="queryParams.name"
          class="!w-240px"
          clearable
          placeholder="请输入姓名"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="手机号" prop="mobile">
        <el-input
          v-model="queryParams.mobile"
          class="!w-240px"
          clearable
          placeholder="请输入手机号"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="审核状态" prop="auditStatus">
        <el-select
          v-model="queryParams.auditStatus"
          class="!w-240px"
          clearable
          placeholder="请选择审核状态"
        >
          <el-option label="待审核" value="PENDING" />
          <el-option label="已通过" value="APPROVED" />
          <el-option label="已拒绝" value="REJECTED" />
        </el-select>
      </el-form-item>
      <el-form-item label="用户状态" prop="status">
        <el-select
          v-model="queryParams.status"
          class="!w-240px"
          clearable
          placeholder="请选择用户状态"
        >
          <el-option label="正常" :value="0" />
          <el-option label="禁用" :value="1" />
        </el-select>
      </el-form-item>
      <el-form-item label="注册时间" prop="registerTime">
        <el-date-picker
          v-model="queryParams.registerTime"
          :default-time="[new Date('1 00:00:00'), new Date('1 23:59:59')]"
          class="!w-240px"
          end-placeholder="结束日期"
          start-placeholder="开始日期"
          type="daterange"
          value-format="YYYY-MM-DD HH:mm:ss"
        />
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery">
          <Icon class="mr-5px" icon="ep:search" />
          搜索
        </el-button>
        <el-button @click="resetQuery">
          <Icon class="mr-5px" icon="ep:refresh" />
          重置
        </el-button>
        <el-button v-hasPermi="['fabaosi:app-user:export']" type="success" @click="handleExport">
          <Icon class="mr-5px" icon="ep:download" />
          导出
        </el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <ContentWrap>
    <el-table v-loading="loading" :data="list" :stripe="true" :show-overflow-tooltip="true">
      <el-table-column align="center" label="用户ID" prop="id" width="70" />
      <el-table-column align="center" label="姓名" prop="name" width="90" />
      <el-table-column align="center" label="手机号" prop="mobile" width="120" />
      <el-table-column align="center" label="性别" width="60">
        <template #default="scope">
          <span>{{ scope.row.gender === 'male' ? '男' : scope.row.gender === 'female' ? '女' : '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column align="center" label="文化程度" prop="education" width="80">
        <template #default="scope">
          <span>{{ getEducationText(scope.row.education) }}</span>
        </template>
      </el-table-column>
      <el-table-column align="center" label="审核状态" width="80">
        <template #default="scope">
          <el-tag v-if="scope.row.auditStatus === 'PENDING'" type="warning" size="small">待审核</el-tag>
          <el-tag v-else-if="scope.row.auditStatus === 'APPROVED'" type="success" size="small">已通过</el-tag>
          <el-tag v-else-if="scope.row.auditStatus === 'REJECTED'" type="danger" size="small">已拒绝</el-tag>
        </template>
      </el-table-column>
      <el-table-column align="center" label="用户状态" width="70">
        <template #default="scope">
          <el-tag v-if="scope.row.status === 0" type="success" size="small">正常</el-tag>
          <el-tag v-else type="danger" size="small">禁用</el-tag>
        </template>
      </el-table-column>
      <el-table-column align="center" label="注册时间" prop="registerTime" width="165">
        <template #default="scope">
          <span>{{ formatDateTime(scope.row.registerTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column align="center" label="最后登录" prop="lastLoginTime" width="165">
        <template #default="scope">
          <span>{{ formatDateTime(scope.row.lastLoginTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column align="center" fixed="right" label="操作" width="320">
        <template #default="scope">
          <el-button
            v-hasPermi="['fabaosi:app-user:query']"
            link
            type="info"
            @click="handleViewDetail(scope.row)"
          >
            查看
          </el-button>
          <el-button
            v-if="scope.row.auditStatus === 'PENDING'"
            v-hasPermi="['fabaosi:app-user:audit']"
            link
            type="primary"
            @click="handleAudit(scope.row, 'APPROVED')"
          >
            通过
          </el-button>
          <el-button
            v-if="scope.row.auditStatus === 'PENDING'"
            v-hasPermi="['fabaosi:app-user:audit']"
            link
            type="danger"
            @click="handleAudit(scope.row, 'REJECTED')"
          >
            拒绝
          </el-button>
          <el-button
            v-if="scope.row.status === 0"
            v-hasPermi="['fabaosi:app-user:update']"
            link
            type="warning"
            @click="handleDisable(scope.row.id)"
          >
            禁用
          </el-button>
          <el-button
            v-else
            v-hasPermi="['fabaosi:app-user:update']"
            link
            type="success"
            @click="handleEnable(scope.row.id)"
          >
            恢复
          </el-button>
          <el-button
            v-hasPermi="['fabaosi:app-user:update']"
            link
            type="primary"
            @click="handleResetPassword(scope.row)"
          >
            重置密码
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <Pagination
      v-model:limit="queryParams.pageSize"
      v-model:page="queryParams.pageNo"
      :total="total"
      @pagination="getList"
    />
  </ContentWrap>

  <!-- 重置密码对话框 -->
  <el-dialog v-model="resetPasswordVisible" title="重置用户密码" width="500px">
    <el-form ref="resetPasswordFormRef" :model="resetPasswordForm" :rules="resetPasswordRules" label-width="100px">
      <el-form-item label="用户姓名">
        <el-input v-model="resetPasswordForm.userName" disabled />
      </el-form-item>
      <el-form-item label="新密码" prop="newPassword">
        <el-input
          v-model="resetPasswordForm.newPassword"
          placeholder="请输入新密码（至少6位）"
          show-password
          type="password"
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="resetPasswordVisible = false">取 消</el-button>
      <el-button :loading="resetPasswordLoading" type="primary" @click="submitResetPassword">
        确 定
      </el-button>
    </template>
  </el-dialog>

  <!-- 用户详情对话框 -->
  <el-dialog v-model="detailVisible" title="用户注册信息" width="700px">
    <el-descriptions :column="2" border>
      <el-descriptions-item label="用户ID">{{ detailData.id }}</el-descriptions-item>
      <el-descriptions-item label="姓名">{{ detailData.name || '-' }}</el-descriptions-item>
      <el-descriptions-item label="手机号">{{ detailData.mobile || '-' }}</el-descriptions-item>
      <el-descriptions-item label="昵称">{{ detailData.nickname || '-' }}</el-descriptions-item>
      <el-descriptions-item label="性别">
        {{ detailData.gender === 'male' ? '男' : detailData.gender === 'female' ? '女' : '-' }}
      </el-descriptions-item>
      <el-descriptions-item label="出生年月日">
        {{ detailData.birthday || '-' }}
      </el-descriptions-item>
      <el-descriptions-item label="文化程度">
        {{ getEducationText(detailData.education) }}
      </el-descriptions-item>
      <el-descriptions-item label="地址" :span="2">{{ detailData.address || '-' }}</el-descriptions-item>
      <el-descriptions-item label="学佛经历" :span="2">{{ detailData.buddhistExperience || '-' }}</el-descriptions-item>
      <el-descriptions-item label="审核状态">
        <el-tag v-if="detailData.auditStatus === 'PENDING'" type="warning" size="small">待审核</el-tag>
        <el-tag v-else-if="detailData.auditStatus === 'APPROVED'" type="success" size="small">已通过</el-tag>
        <el-tag v-else-if="detailData.auditStatus === 'REJECTED'" type="danger" size="small">已拒绝</el-tag>
      </el-descriptions-item>
      <el-descriptions-item label="用户状态">
        <el-tag v-if="detailData.status === 0" type="success" size="small">正常</el-tag>
        <el-tag v-else type="danger" size="small">禁用</el-tag>
      </el-descriptions-item>
      <el-descriptions-item label="注册IP">{{ detailData.registerIp || '-' }}</el-descriptions-item>
      <el-descriptions-item label="注册来源">{{ detailData.registerSource || '-' }}</el-descriptions-item>
      <el-descriptions-item label="注册时间">{{ formatDateTime(detailData.registerTime) }}</el-descriptions-item>
      <el-descriptions-item label="最后登录时间">{{ formatDateTime(detailData.lastLoginTime) }}</el-descriptions-item>
      <el-descriptions-item label="创建时间" :span="2">{{ formatDateTime(detailData.createTime) }}</el-descriptions-item>
    </el-descriptions>
    <template #footer>
      <el-button @click="detailVisible = false">关 闭</el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { getAppUserPage, auditUser, disableUser, enableUser, resetUserPassword, exportUsers } from '@/api/fabaosi/appuser'
import type { AppUserVO } from '@/api/fabaosi/appuser'
import { getDictLabel } from '@/utils/dict'

defineOptions({ name: 'FabaosiAppUserAudit' })

const message = useMessage()
const { t } = useI18n()

const loading = ref(true)
const list = ref<AppUserVO[]>([])
const total = ref(0)
const queryFormRef = ref()

/** 格式化日期时间 */
const formatDateTime = (dateTime: any) => {
  if (!dateTime) return '-'
  // 如果是时间戳（数字），直接作为毫秒处理
  if (typeof dateTime === 'number') {
    const date = new Date(dateTime)
    const year = date.getFullYear()
    const month = String(date.getMonth() + 1).padStart(2, '0')
    const day = String(date.getDate()).padStart(2, '0')
    const hours = String(date.getHours()).padStart(2, '0')
    const minutes = String(date.getMinutes()).padStart(2, '0')
    const seconds = String(date.getSeconds()).padStart(2, '0')
    return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
  }
  // 如果是字符串格式的时间
  if (typeof dateTime === 'string') {
    // 如果已经是格式化好的时间字符串，直接返回
    if (dateTime.match(/^\d{4}-\d{2}-\d{2} \d{2}:\d{2}:\d{2}$/)) {
      return dateTime
    }
    // 如果是 ISO 格式（包含 T），转换为本地时间格式
    if (dateTime.includes('T')) {
      const date = new Date(dateTime)
      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      const hours = String(date.getHours()).padStart(2, '0')
      const minutes = String(date.getMinutes()).padStart(2, '0')
      const seconds = String(date.getSeconds()).padStart(2, '0')
      return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
    }
    return dateTime
  }
  return '-'
}

/** 获取文化程度文本 */
const getEducationText = (education: string | undefined | null) => {
  if (!education) return '-'
  return getDictLabel('fabaosi_education', education) || education
}

const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  name: '',
  mobile: '',
  auditStatus: '',
  status: undefined as number | undefined,
  registerTime: [] as string[]
})

/** 查询列表 */
const getList = async () => {
  loading.value = true
  try {
    const data = await getAppUserPage(queryParams)
    list.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

/** 搜索按钮操作 */
const handleQuery = () => {
  queryParams.pageNo = 1
  getList()
}

/** 重置按钮操作 */
const resetQuery = () => {
  queryFormRef.value?.resetFields()
  handleQuery()
}

/** 导出按钮操作 */
const handleExport = async () => {
  try {
    await message.exportConfirm()
    await exportUsers(queryParams)
  } catch {}
}

/** 审核用户 */
const handleAudit = async (row: AppUserVO, auditStatus: string) => {
  const action = auditStatus === 'APPROVED' ? '通过' : '拒绝'
  try {
    await message.confirm(`确认${action}用户「${row.name}」吗？`)
    await auditUser({ userId: row.id, auditStatus })
    message.success(`${action}成功`)
    await getList()
  } catch {}
}

/** 禁用用户 */
const handleDisable = async (userId: number) => {
  try {
    await message.confirm('确认禁用该用户吗？')
    await disableUser(userId)
    message.success('禁用成功')
    await getList()
  } catch {}
}

/** 恢复用户 */
const handleEnable = async (userId: number) => {
  try {
    await message.confirm('确认恢复该用户吗？')
    await enableUser(userId)
    message.success('恢复成功')
    await getList()
  } catch {}
}

/** 重置密码 */
const resetPasswordVisible = ref(false)
const resetPasswordLoading = ref(false)
const resetPasswordFormRef = ref()
const resetPasswordForm = reactive({
  userId: 0,
  userName: '',
  newPassword: ''
})
const resetPasswordRules = reactive({
  newPassword: [{ required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码至少6位', trigger: 'blur' }]
})

const handleResetPassword = (row: AppUserVO) => {
  resetPasswordForm.userId = row.id
  resetPasswordForm.userName = row.name
  resetPasswordForm.newPassword = ''
  resetPasswordVisible.value = true
}

const submitResetPassword = async () => {
  await resetPasswordFormRef.value?.validate()
  resetPasswordLoading.value = true
  try {
    await resetUserPassword({
      userId: resetPasswordForm.userId,
      newPassword: resetPasswordForm.newPassword
    })
    message.success('密码重置成功')
    resetPasswordVisible.value = false
  } finally {
    resetPasswordLoading.value = false
  }
}

/** 查看用户详情 */
const detailVisible = ref(false)
const detailData = reactive<AppUserVO>({
  id: 0,
  name: '',
  mobile: '',
  nickname: '',
  avatar: '',
  gender: '',
  birthday: '',
  education: '',
  address: '',
  buddhistExperience: '',
  auditStatus: '',
  auditStatusText: '',
  status: 0,
  statusText: '',
  registerIp: '',
  registerSource: '',
  registerTime: '',
  lastLoginTime: '',
  createTime: ''
})

const handleViewDetail = (row: AppUserVO) => {
  // 直接将列表数据复制到详情对象
  Object.assign(detailData, row)
  detailVisible.value = true
}

onMounted(() => {
  getList()
})
</script>
