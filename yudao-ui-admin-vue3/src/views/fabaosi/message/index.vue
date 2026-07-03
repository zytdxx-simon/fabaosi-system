<template>
  <ContentWrap title="消息管理">
    <!-- 搜索栏 -->
    <el-form ref="queryFormRef" :inline="true" :model="queryParams" label-width="80px">
      <el-form-item label="消息标题" prop="title">
        <el-input v-model="queryParams.title" placeholder="请输入标题" clearable class="!w-200px" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="消息类型" prop="messageType">
        <el-select v-model="queryParams.messageType" placeholder="全部" clearable class="!w-150px">
          <el-option v-for="d in messageTypeOptions" :key="d.value" :label="d.label" :value="d.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="发送目标" prop="sendTarget">
        <el-select v-model="queryParams.sendTarget" placeholder="全部" clearable class="!w-150px">
          <el-option label="全部人员" value="ALL" />
          <el-option label="活动人员" value="ACTIVITY" />
          <el-option label="住宿人员" value="RESIDENT" />
          <el-option label="指定用户" value="SELECTED" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery"><Icon icon="ep:search" class="mr-5px" /> 搜索</el-button>
        <el-button @click="resetQuery"><Icon icon="ep:refresh" class="mr-5px" /> 重置</el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <ContentWrap>
    <div class="mb-15px">
      <el-button type="primary" plain @click="openCreateDialog" v-hasPermi="['fabaosi:message:create']">
        <Icon icon="ep:plus" class="mr-5px" /> 发布消息
      </el-button>
    </div>

    <!-- 消息列表 -->
    <el-table v-loading="loading" :data="list" :stripe="true" :show-overflow-tooltip="true">
      <el-table-column label="编号" align="center" prop="id" width="80" />
      <el-table-column label="消息标题" align="center" prop="title" min-width="180" />
      <el-table-column label="类型" align="center" prop="messageType" width="100">
        <template #default="scope">
          <DictTag :type="DICT_TYPE.FABAOSI_MESSAGE_TYPE" :value="scope.row.messageType" />
        </template>
      </el-table-column>
      <el-table-column label="发送目标" align="center" width="150">
        <template #default="scope">
          <el-tag v-if="scope.row.sendTarget === 'ALL'" type="info">全部人员</el-tag>
          <el-tag v-else-if="scope.row.sendTarget === 'ACTIVITY'" type="warning">活动人员</el-tag>
          <el-tag v-else-if="scope.row.sendTarget === 'RESIDENT'" type="danger">住宿人员</el-tag>
          <el-tag v-else type="success">指定用户</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="接收人" align="center" prop="recipientDesc" min-width="180" />
      <el-table-column label="接收人数" align="center" prop="recipientCount" width="100" />
      <el-table-column label="发布时间" align="center" prop="createTime" width="180" />
      <el-table-column label="操作" align="center" fixed="right" width="200">
        <template #default="scope">
          <el-button link type="primary" @click="openEditDialog(scope.row)" v-hasPermi="['fabaosi:message:update']">
            编辑
          </el-button>
          <el-button link type="primary" @click="openViewDialog(scope.row)">
            查看
          </el-button>
          <el-button link type="danger" @click="handleDelete(scope.row.id)" v-hasPermi="['fabaosi:message:delete']">
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <Pagination :total="total" v-model:page="queryParams.pageNo" v-model:limit="queryParams.pageSize" @pagination="getList" />
  </ContentWrap>

  <!-- 发布/编辑消息弹窗 -->
  <el-dialog
    v-model="dialogVisible"
    :title="isEdit ? '编辑消息' : '发布消息'"
    width="80%"
    top="3vh"
    :close-on-click-modal="false"
  >
    <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
      <el-form-item label="消息标题" prop="title">
        <el-input v-model="formData.title" placeholder="请输入消息标题" />
      </el-form-item>
      <el-form-item label="消息类型" prop="messageType">
        <el-select v-model="formData.messageType" placeholder="请选择消息类型" class="w-100%">
          <el-option v-for="d in messageTypeOptions" :key="d.value" :label="d.label" :value="d.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="发送目标" prop="sendTarget" v-if="!isEdit">
        <el-radio-group v-model="formData.sendTarget" @change="handleSendTargetChange">
          <el-radio label="ALL">全部人员</el-radio>
          <el-radio label="ACTIVITY">活动报名人员</el-radio>
          <el-radio label="RESIDENT">住宿人员</el-radio>
          <el-radio label="SELECTED">指定用户</el-radio>
        </el-radio-group>
      </el-form-item>
      
      <!-- 选择活动 -->
      <el-form-item v-if="formData.sendTarget === 'ACTIVITY' && !isEdit" label="选择活动" prop="activityId">
        <el-select v-model="formData.activityId" placeholder="请选择活动" class="w-100%" filterable @change="handleActivityChange">
          <el-option v-for="act in activityList" :key="act.id" :label="act.title" :value="act.id" />
        </el-select>
      </el-form-item>

      <!-- 选择用户 - 活动报名人员、住宿人员和指定用户都需要 -->
      <el-form-item v-if="(formData.sendTarget === 'ACTIVITY' || formData.sendTarget === 'RESIDENT' || formData.sendTarget === 'SELECTED') && !isEdit" label="选择用户" prop="selectedUserIds">
        <div style="display: flex; align-items: flex-start; gap: 10px; width: 100%;">
          <div style="flex: 1;">
            <el-tag
              v-for="uid in formData.selectedUserIds"
              :key="uid"
              closable
              @close="removeSelectedUser(uid)"
              style="margin: 2px 4px 2px 0;"
            >
              {{ getUserLabel(uid) }}
            </el-tag>
            <span v-if="formData.selectedUserIds.length === 0" style="color: #909399; font-size: 13px;">未选择用户</span>
          </div>
          <el-button type="primary" plain size="small" @click="openUserSelectDialog">
            <Icon icon="ep:plus" class="mr-5px" />选择用户
          </el-button>
        </div>
        <div v-if="formData.sendTarget === 'ACTIVITY'" style="color: #909399; font-size: 12px; margin-top: 5px;">
          已默认选择该活动的所有报名人员，您可以取消或添加其他用户
        </div>
        <div v-if="formData.sendTarget === 'RESIDENT'" style="color: #909399; font-size: 12px; margin-top: 5px;">
          已默认选择所有在住状态的住宿人员，您可以取消或添加其他用户
        </div>
      </el-form-item>

      <el-form-item label="消息内容" prop="content">
        <Editor v-model="formData.content" :min-height="300" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialogVisible = false">取消</el-button>
      <el-button type="primary" @click="handleSubmit" :loading="submitLoading">
        {{ isEdit ? '保存' : '发送' }}
      </el-button>
    </template>
  </el-dialog>

  <!-- 查看消息弹窗 -->
  <el-dialog v-model="viewDialogVisible" title="消息详情" width="700px" top="5vh">
    <div class="message-detail">
      <div class="detail-header">
        <h2>{{ viewData.title }}</h2>
        <div class="detail-meta">
          <DictTag :type="DICT_TYPE.FABAOSI_MESSAGE_TYPE" :value="viewData.messageType" />
          <span class="detail-time">{{ viewData.createTime }}</span>
          <span class="detail-count">接收：{{ viewData.recipientDesc }} ({{ viewData.recipientCount }}人)</span>
        </div>
      </div>
      <div class="detail-content" v-html="viewData.content"></div>
    </div>
  </el-dialog>

  <!-- 用户选择弹窗 -->
  <el-dialog v-model="userSelectDialogVisible" :title="getUserSelectDialogTitle()" width="1000px" :close-on-click-modal="false">
    <div style="margin-bottom: 12px; display: flex; align-items: center; gap: 12px;">
      <el-input v-model="userSearchKeyword" placeholder="请输入姓名、手机号、法名等搜索" clearable @input="debounceSearchUsers" style="flex: 1;">
        <template #prefix><Icon icon="ep:search" /></template>
      </el-input>
      <el-checkbox v-model="isSelectAll" :indeterminate="isSelectAllIndeterminate" @change="handleSelectAllChange">
        全选
      </el-checkbox>
    </div>
    <el-table
      ref="userSelectTableRef"
      :data="filteredUserList"
      @selection-change="handleUserSelectionChange"
      max-height="400px"
      highlight-current-row
    >
      <el-table-column type="selection" width="50" />
      <el-table-column label="姓名" prop="name" width="90" />
      <el-table-column label="手机号" prop="mobile" width="130" />
      <el-table-column label="法名" prop="nickname" width="90" />
      <el-table-column label="性别" width="60">
        <template #default="scope">
          <span>{{ formatGender(scope.row.gender) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="生日" width="110">
        <template #default="scope">
          <span>{{ formatBirthday(scope.row.birthday) }}</span>
        </template>
      </el-table-column>
      <el-table-column v-if="formData.sendTarget === 'RESIDENT'" label="床位" prop="liveRoomDesc" min-width="180" show-overflow-tooltip />
      <el-table-column v-else label="学历" width="90">
        <template #default="scope">
          <span>{{ getEducationLabel(scope.row.education) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="地址" prop="address" min-width="150" show-overflow-tooltip />
    </el-table>
    <div style="margin-top: 10px; color: #909399; font-size: 12px;">
      已选 {{ userSelectTempIds.length }} 人
    </div>
    <template #footer>
      <el-button @click="userSelectDialogVisible = false">取消</el-button>
      <el-button type="primary" @click="confirmUserSelect">确定</el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { MessageApi, MessageVO, MessageCreateReqVO, MessageUpdateReqVO } from '@/api/fabaosi/message'
import { ActivityApi } from '@/api/fabaosi/activity'
import { getAppUserPage } from '@/api/fabaosi/appuser'
import { FormSubmissionApi } from '@/api/fabaosi/formsubmission'
import { ResidentApi } from '@/api/fabaosi/accommodation/resident'
import { DICT_TYPE, getStrDictOptions, getDictLabel } from '@/utils/dict'
import { Editor } from '@/components/Editor'

defineOptions({ name: 'FabaosiMessage' })

const message = useMessage()
const messageTypeOptions = getStrDictOptions(DICT_TYPE.FABAOSI_MESSAGE_TYPE)

const loading = ref(false)
const total = ref(0)
const list = ref<MessageVO[]>([])
const queryFormRef = ref()
const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  title: undefined as string | undefined,
  messageType: undefined as string | undefined,
  sendTarget: undefined as string | undefined,
  createTime: [] as string[]
})

const getList = async () => {
  loading.value = true
  try {
    const data = await MessageApi.getPage(queryParams)
    list.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

const handleQuery = () => { queryParams.pageNo = 1; getList() }
const resetQuery = () => { queryFormRef.value.resetFields(); handleQuery() }

// 新增/编辑弹窗
const dialogVisible = ref(false)
const isEdit = ref(false)
const submitLoading = ref(false)
const formRef = ref()

const formData = reactive<MessageCreateReqVO & { id?: number }>({
  title: '',
  messageType: '',
  content: '',
  sendTarget: 'ALL',
  activityId: undefined,
  selectedUserIds: []
})

const formRules = {
  title: [{ required: true, message: '请输入消息标题', trigger: 'blur' }],
  messageType: [{ required: true, message: '请选择消息类型', trigger: 'change' }],
  content: [{ required: true, message: '请输入消息内容', trigger: 'blur' }],
  sendTarget: [{ required: true, message: '请选择发送目标', trigger: 'change' }],
  activityId: [{ 
    required: true, 
    message: '请选择活动', 
    trigger: 'change',
    validator: (rule: any, value: any, callback: any) => {
      if (formData.sendTarget === 'ACTIVITY' && !value) {
        callback(new Error('请选择活动'))
      } else {
        callback()
      }
    }
  }],
  selectedUserIds: [{ 
    required: true, 
    message: '请至少选择一个用户', 
    trigger: 'change', 
    type: 'array',
    validator: (rule: any, value: any, callback: any) => {
      if ((formData.sendTarget === 'ACTIVITY' || formData.sendTarget === 'SELECTED') && (!value || value.length === 0)) {
        callback(new Error('请至少选择一个用户'))
      } else {
        callback()
      }
    }
  }]
}

// 活动列表
const activityList = ref<any[]>([])

// 用户列表
const userList = ref<any[]>([])

// 用户选择弹窗
const userSelectDialogVisible = ref(false)
const userSearchKeyword = ref('')
const filteredUserList = ref<any[]>([])
const userSelectTempIds = ref<number[]>([])
const userSelectTableRef = ref()
const isSelectAll = ref(true)
const isSelectAllIndeterminate = ref(false)
let isSettingSelection = false // 防止setTableSelection时selection-change事件覆盖tempIds
let userSearchTimer: ReturnType<typeof setTimeout> | null = null

// 用户信息缓存 id -> {name, mobile, nickname, gender, birthday, education, address}
const userInfoMap = ref<Record<number, { name: string; mobile: string; nickname: string; gender: string; birthday: string; education: string; address: string }>>({})

const getUserLabel = (uid: number) => {
  const info = userInfoMap.value[uid]
  if (info) return `${info.name} (${info.mobile})`
  return `用户${uid}`
}

const removeSelectedUser = (uid: number) => {
  formData.selectedUserIds = formData.selectedUserIds.filter((id: number) => id !== uid)
}

const openUserSelectDialog = async () => {
  userSelectTempIds.value = [...(formData.selectedUserIds || [])]
  userSearchKeyword.value = ''
  // 根据发送目标加载不同的用户列表
  if (formData.sendTarget === 'ACTIVITY' && formData.activityId) {
    await loadActivityUsers(formData.activityId)
  } else if (formData.sendTarget === 'RESIDENT') {
    await loadResidentUsers()
  } else {
    await loadAllUsers()
  }
  // 设置默认全选
  if (formData.sendTarget === 'ACTIVITY' || formData.sendTarget === 'RESIDENT') {
    // 活动/住宿人员模式：默认全选所有人员
    userSelectTempIds.value = [...formData.selectedUserIds]
    isSelectAll.value = userSelectTempIds.value.length === filteredUserList.value.length && filteredUserList.value.length > 0
    isSelectAllIndeterminate.value = userSelectTempIds.value.length > 0 && userSelectTempIds.value.length < filteredUserList.value.length
  }
  userSelectDialogVisible.value = true
  await nextTick()
  setTableSelection()
}

const loadAllUsers = async () => {
  try {
    const data = await getAppUserPage({ pageNo: 1, pageSize: 200 })
    userList.value = data.list || []
    // 构建用户信息缓存
    userList.value.forEach((u: any) => {
      userInfoMap.value[u.id] = { name: u.name || '', mobile: u.mobile || '', nickname: u.nickname || '', gender: u.gender || '', birthday: u.birthday || '', education: u.education || '', address: u.address || '' }
    })
    filteredUserList.value = [...userList.value]
  } catch (e) {
    console.error('加载用户列表失败', e)
  }
}

// 加载活动报名人员的完整用户信息
const loadActivityUsers = async (activityId: number) => {
  try {
    // 1. 获取活动报名记录
    const submissionData = await FormSubmissionApi.getPage({
      pageNo: 1,
      pageSize: 200,
      bizType: 'activity',
      bizId: activityId
    })
    
    // 提取报名用户ID
    const userIds = submissionData.list
      .map((sub: any) => sub.submitterUserId)
      .filter((id: any) => id != null)
    const uniqueUserIds: number[] = Array.from(new Set(userIds))
    
    if (uniqueUserIds.length === 0) {
      userList.value = []
      filteredUserList.value = []
      formData.selectedUserIds = []
      return
    }
    
    // 2. 分页加载所有用户，直到找到所有活动参与者
    const foundUsers: Map<number, any> = new Map()
    const remainingIds = new Set(uniqueUserIds)
    let pageNo = 1
    const maxPages = 10 // 最多查10页(2000用户)，足够覆盖
    
    while (remainingIds.size > 0 && pageNo <= maxPages) {
      const data = await getAppUserPage({ pageNo, pageSize: 200 })
      const users = data.list || []
      
      for (const u of users) {
        if (remainingIds.has(u.id)) {
          foundUsers.set(u.id, u)
          remainingIds.delete(u.id)
        }
      }
      
      // 如果返回数不足200，说明已经到底了
      if (users.length < 200) break
      pageNo++
    }
    
    if (remainingIds.size > 0) {
      console.warn(`[消息] 仍有 ${remainingIds.size} 个活动参与者未在用户列表中找到:`, [...remainingIds])
    }
    
    // 3. 按用户ID顺序排列
    userList.value = uniqueUserIds
      .map((id: number) => foundUsers.get(id))
      .filter(Boolean) as any[]
    
    // 构建用户信息缓存
    userList.value.forEach((u: any) => {
      userInfoMap.value[u.id] = { name: u.name || '', mobile: u.mobile || '', nickname: u.nickname || '', gender: u.gender || '', birthday: u.birthday || '', education: u.education || '', address: u.address || '' }
    })
    filteredUserList.value = [...userList.value]
    
    // 4. 默认全选（只选已加载到的用户）
    const loadedIds = userList.value.map((u: any) => u.id)
    formData.selectedUserIds = [...loadedIds]
    userSelectTempIds.value = [...loadedIds]
    isSelectAll.value = loadedIds.length > 0
    isSelectAllIndeterminate.value = false
  } catch (e) {
    console.error('加载活动报名人员失败', e)
  }
}

// 加载在住住宿人员
const loadResidentUsers = async () => {
  try {
    // 获取所有状态为CHECKED_IN的住宿人员
    const data = await ResidentApi.getPage({ pageNo: 1, pageSize: 200, status: 'CHECKED_IN' })
    const residents = data.list || []
    
    // 将住宿人员转换为用户列表格式（使用负数ID表示住宿人员，以区分app_user）
    // 但实际发送时需要通过后端转换为app_user ID
    userList.value = residents.map((r: any) => ({
      id: r.id, // 使用resident ID
      name: r.name || '',
      mobile: r.phone || '',
      nickname: '',
      gender: r.gender || '',
      birthday: r.birthDate || '',
      education: '',
      address: r.address || '',
      liveRoomDesc: r.liveRoomDesc || '' // 床位描述
    }))
    
    // 构建用户信息缓存
    userList.value.forEach((u: any) => {
      userInfoMap.value[u.id] = { 
        name: u.name, 
        mobile: u.mobile, 
        nickname: u.nickname, 
        gender: u.gender, 
        birthday: u.birthday, 
        education: u.education, 
        address: u.address 
      }
    })
    filteredUserList.value = [...userList.value]
    
    // 默认全选
    const loadedIds = userList.value.map((u: any) => u.id)
    formData.selectedUserIds = [...loadedIds]
    userSelectTempIds.value = [...loadedIds]
    isSelectAll.value = loadedIds.length > 0
    isSelectAllIndeterminate.value = false
  } catch (e) {
    console.error('加载在住住宿人员失败', e)
  }
}

const debounceSearchUsers = () => {
  if (userSearchTimer) clearTimeout(userSearchTimer)
  userSearchTimer = setTimeout(() => {
    doSearchUsers()
  }, 300)
}

const doSearchUsers = () => {
  const kw = userSearchKeyword.value.trim().toLowerCase()
  if (!kw) {
    filteredUserList.value = [...userList.value]
  } else {
    // 搜索所有注册字段（除学佛经历）
    filteredUserList.value = userList.value.filter((u: any) =>
      (u.name && u.name.toLowerCase().includes(kw)) ||
      (u.mobile && u.mobile.includes(kw)) ||
      (u.nickname && u.nickname.toLowerCase().includes(kw)) ||
      (u.gender && u.gender.toLowerCase().includes(kw)) ||
      (u.birthday && String(u.birthday).includes(kw)) ||
      (getEducationLabel(u.education).includes(kw)) ||
      (u.address && u.address.toLowerCase().includes(kw))
    )
  }
  // 更新全选状态
  updateSelectAllState()
  // 搜索后重新勾选
  nextTick(() => setTableSelection())
}

// 更新全选复选框状态
const updateSelectAllState = () => {
  const totalInFilter = filteredUserList.value.length
  const selectedCount = userSelectTempIds.value.filter((id: number) => 
    filteredUserList.value.some((u: any) => u.id === id)
  ).length
  isSelectAll.value = totalInFilter > 0 && selectedCount === totalInFilter
  isSelectAllIndeterminate.value = selectedCount > 0 && selectedCount < totalInFilter
}

// 全选/取消全选操作
const handleSelectAllChange = (checked: boolean) => {
  if (checked) {
    // 全选：将过滤列表中所有用户加入已选
    const filterIds = new Set(filteredUserList.value.map((u: any) => u.id))
    const currentIds = new Set(userSelectTempIds.value)
    // 添加过滤列表中的用户（保留不在过滤列表但已选的用户，如活动模式下一般不存在此情况）
    filterIds.forEach((id: number) => currentIds.add(id))
    userSelectTempIds.value = Array.from(currentIds)
  } else {
    // 取消全选：移除过滤列表中的所有用户
    const filterIds = new Set(filteredUserList.value.map((u: any) => u.id))
    userSelectTempIds.value = userSelectTempIds.value.filter((id: number) => !filterIds.has(id))
  }
  isSelectAll.value = checked
  isSelectAllIndeterminate.value = false
  nextTick(() => setTableSelection())
}

const setTableSelection = () => {
  if (!userSelectTableRef.value) return
  const table = userSelectTableRef.value
  isSettingSelection = true
  table.clearSelection()
  filteredUserList.value.forEach((row: any) => {
    if (userSelectTempIds.value.includes(row.id)) {
      table.toggleRowSelection(row, true)
    }
  })
  isSettingSelection = false
}

const handleUserSelectionChange = (rows: any[]) => {
  // 程序设置勾选期间，忽略事件，防止覆盖userSelectTempIds
  if (isSettingSelection) return
  // 保留不在当前过滤列表中的已选用户
  const filterIds = new Set(filteredUserList.value.map((u: any) => u.id))
  const otherSelectedIds = userSelectTempIds.value.filter((id: number) => !filterIds.has(id))
  userSelectTempIds.value = [...otherSelectedIds, ...rows.map((r: any) => r.id)]
  // 更新全选状态
  updateSelectAllState()
}

const confirmUserSelect = () => {
  if (userSelectTempIds.value.length === 0) {
    message.warning('请至少选择一个用户')
    return
  }
  formData.selectedUserIds = [...userSelectTempIds.value]
  userSelectDialogVisible.value = false
}

const resetForm = () => {
  formData.title = ''
  formData.messageType = ''
  formData.content = ''
  formData.sendTarget = 'ALL'
  formData.activityId = undefined
  formData.selectedUserIds = []
  formData.id = undefined
}

const openCreateDialog = () => {
  isEdit.value = false
  resetForm()
  dialogVisible.value = true
}

const openEditDialog = async (row: MessageVO) => {
  isEdit.value = true
  resetForm()
  formData.id = row.id
  formData.title = row.title
  formData.messageType = row.messageType || ''
  formData.content = row.content || ''
  formData.sendTarget = row.sendTarget || 'ALL'
  dialogVisible.value = true
}

const handleSendTargetChange = async (val: string) => {
  if (val === 'ACTIVITY') {
    loadActivityList()
    formData.selectedUserIds = []
    formData.activityId = undefined
  } else if (val === 'RESIDENT') {
    formData.activityId = undefined
    // 自动加载在住住宿人员
    await loadResidentUsers()
  } else if (val === 'SELECTED') {
    formData.activityId = undefined
    formData.selectedUserIds = []
  } else {
    formData.activityId = undefined
    formData.selectedUserIds = []
  }
}

const loadActivityList = async () => {
  try {
    const data = await ActivityApi.getActivityPage({ pageNo: 1, pageSize: 200 })
    activityList.value = data.list || []
  } catch (e) {
    console.error('加载活动列表失败', e)
  }
}

const searchUsers = async (keyword: string) => {
  try {
    const data = await getAppUserPage({ pageNo: 1, pageSize: 200, name: keyword || undefined })
    userList.value = data.list || []
    userList.value.forEach((u: any) => {
      userInfoMap.value[u.id] = { name: u.name || '', mobile: u.mobile || '', nickname: u.nickname || '', gender: u.gender || '', birthday: u.birthday || '', education: u.education || '', address: u.address || '' }
    })
  } catch (e) {
    console.error('搜索用户失败', e)
  }
}

// 处理活动变更 - 自动加载该活动的报名人员
const handleActivityChange = async (activityId: number) => {
  if (!activityId) {
    formData.selectedUserIds = []
    return
  }
  
  // 使用 loadActivityUsers 加载活动人员（默认全选）
  await loadActivityUsers(activityId)
}



const handleSubmit = async () => {
  await formRef.value.validate()
  submitLoading.value = true
  try {
    if (isEdit.value && formData.id) {
      const updateData: MessageUpdateReqVO = {
        id: formData.id,
        title: formData.title,
        messageType: formData.messageType,
        content: formData.content
      }
      await MessageApi.update(updateData)
      message.success('更新成功')
    } else {
      await MessageApi.create({
        title: formData.title,
        messageType: formData.messageType,
        content: formData.content,
        sendTarget: formData.sendTarget,
        activityId: formData.activityId,
        selectedUserIds: formData.selectedUserIds
      })
      message.success('发送成功')
    }
    dialogVisible.value = false
    await getList()
  } catch (e) {
    console.error('操作失败', e)
  } finally {
    submitLoading.value = false
  }
}

const handleDelete = async (id: number) => {
  try {
    await message.delConfirm()
    await MessageApi.delete(id)
    message.success('删除成功')
    await getList()
  } catch {}
}

// 查看弹窗
const viewDialogVisible = ref(false)
const viewData = reactive<MessageVO>({
  title: '',
  content: ''
})

const openViewDialog = async (row: MessageVO) => {
  try {
    const data = await MessageApi.get(row.id!)
    Object.assign(viewData, data)
    viewDialogVisible.value = true
  } catch (e) {
    console.error('获取消息详情失败', e)
  }
}

// 格式化生日显示
const formatBirthday = (birthday: any): string => {
  if (!birthday) return '-'
  const str = String(birthday)
  // 处理 YYYY-MM-DD 或 YYYY年MM月DD日 等格式
  if (str.includes('-') || str.includes('年')) return str
  // 处理时间戳
  const num = Number(birthday)
  if (!isNaN(num)) {
    const date = new Date(num)
    return date.toISOString().slice(0, 10)
  }
  return str
}

// 获取学历标签
const getEducationLabel = (education: string | undefined | null): string => {
  if (!education) return '-'
  return getDictLabel('fabaosi_education', education) || education
}

// 格式化性别显示
const formatGender = (gender: string | undefined | null): string => {
  if (!gender) return '-'
  if (gender === 'male' || gender === 'MAN') return '男'
  if (gender === 'female' || gender === 'WOMAN') return '女'
  return gender
}

// 获取用户选择弹窗标题
const getUserSelectDialogTitle = (): string => {
  if (formData.sendTarget === 'ACTIVITY') return '选择用户 - 活动报名人员'
  if (formData.sendTarget === 'RESIDENT') return '选择用户 - 在住住宿人员'
  return '选择用户'
}

onMounted(() => { getList() })
</script>

<style scoped lang="scss">
.message-detail {
  .detail-header {
    margin-bottom: 20px;
    padding-bottom: 15px;
    border-bottom: 1px solid #ebeef5;

    h2 {
      margin: 0 0 10px;
      font-size: 20px;
      color: #303133;
    }

    .detail-meta {
      display: flex;
      align-items: center;
      gap: 15px;
      font-size: 13px;
      color: #909399;
    }
  }

  .detail-content {
    line-height: 1.8;
    min-height: 200px;
  }
}
</style>
