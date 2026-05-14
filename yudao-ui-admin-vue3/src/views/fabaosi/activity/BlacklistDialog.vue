<template>
  <el-dialog
    v-model="dialogVisible"
    title="黑名单管理"
    width="90%"
    top="5vh"
    class="blacklist-dialog"
    :close-on-click-modal="false"
    @close="handleClose"
  >
    <div v-loading="loading" class="blacklist-dialog-body">
      <!-- 操作按钮 -->
      <div class="blacklist-toolbar">
        <el-button type="primary" @click="handleCreate">
          <Icon icon="ep:plus" class="mr-5px" /> 新增黑名单
        </el-button>
      </div>

      <!-- 搜索表单 -->
      <el-form
        ref="queryFormRef"
        :model="queryParams"
        :inline="true"
        class="mb-15px"
      >
        <el-form-item label="姓名" prop="name">
          <el-input
            v-model="queryParams.name"
            placeholder="请输入姓名"
            clearable
            class="!w-200px"
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input
            v-model="queryParams.phone"
            placeholder="请输入手机号"
            clearable
            class="!w-200px"
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="黑名单类型" prop="blacklistType">
          <el-select
            v-model="queryParams.blacklistType"
            placeholder="请选择"
            clearable
            class="!w-200px"
          >
            <el-option label="当前活动黑名单" value="this_activity" />
            <el-option label="所有活动黑名单" value="all_activity" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button @click="handleQuery">
            <Icon icon="ep:search" class="mr-5px" /> 搜索
          </el-button>
          <el-button @click="resetQuery">
            <Icon icon="ep:refresh" class="mr-5px" /> 重置
          </el-button>
        </el-form-item>
      </el-form>

      <!-- 黑名单列表 -->
      <el-table
        :data="blacklistList"
        :stripe="true"
        :show-overflow-tooltip="true"
        height="100%"
        class="blacklist-table"
      >
        <el-table-column label="序号" type="index" width="60" align="center" />
        <el-table-column label="姓名" align="center" prop="name" width="120" />
        <el-table-column label="手机号" align="center" prop="phone" width="130" />
        <el-table-column label="黑名单类型" align="center" prop="blacklistTypeText" width="150">
          <template #default="scope">
            <el-tag :type="scope.row.blacklistType === 'all_activity' ? 'danger' : 'warning'">
              {{ scope.row.blacklistTypeText }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="活动名称" align="center" prop="activityName" min-width="200" />
        <el-table-column label="拒绝原因" align="center" prop="reason" min-width="250" show-overflow-tooltip />
        <el-table-column label="操作人" align="center" prop="creatorName" width="120" />
        <el-table-column label="操作时间" align="center" prop="createTime" width="180">
          <template #default="scope">
            {{ formatDate(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" width="150" fixed="right">
          <template #default="scope">
            <el-button
              link
              type="primary"
              @click="handleEdit(scope.row)"
            >
              编辑
            </el-button>
            <el-button
              link
              type="danger"
              @click="handleDelete(scope.row.id)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <Pagination
        class="blacklist-pagination"
        :total="total"
        v-model:page="queryParams.pageNo"
        v-model:limit="queryParams.pageSize"
        @pagination="getList"
      />
    </div>
  </el-dialog>

  <!-- 编辑黑名单对话框 -->
  <el-dialog
    v-model="editDialogVisible"
    title="编辑黑名单"
    width="500px"
    :close-on-click-modal="false"
  >
    <el-form
      ref="editFormRef"
      :model="editForm"
      :rules="editRules"
      label-width="100px"
    >
      <el-form-item label="姓名" prop="name">
        <el-input v-model="editForm.name" placeholder="请输入姓名" />
      </el-form-item>
      <el-form-item label="手机号" prop="phone">
        <el-input v-model="editForm.phone" placeholder="请输入手机号" />
      </el-form-item>
      <el-form-item label="拒绝原因" prop="reason">
        <el-input
          v-model="editForm.reason"
          type="textarea"
          :rows="3"
          placeholder="请输入拒绝原因"
        />
      </el-form-item>
      <el-form-item label="黑名单类型" prop="blacklistType">
        <el-radio-group v-model="editForm.blacklistType">
          <el-radio label="this_activity">当前活动黑名单</el-radio>
          <el-radio label="all_activity">所有活动黑名单</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item v-if="editForm.blacklistType === 'this_activity'" label="活动" prop="activityId">
        <el-select 
          v-model="editForm.activityId" 
          placeholder="请选择活动" 
          filterable
          clearable
          :loading="activityLoading"
          style="width: 100%"
        >
          <el-option 
            v-for="activity in activityList" 
            :key="activity.id" 
            :label="activity.title" 
            :value="String(activity.id)" 
          />
        </el-select>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="editDialogVisible = false">取消</el-button>
      <el-button type="primary" @click="submitEdit">确定</el-button>
    </template>
  </el-dialog>

  <!-- 新增黑名单对话框 -->
  <el-dialog
    v-model="createDialogVisible"
    title="新增黑名单"
    width="500px"
    :close-on-click-modal="false"
  >
    <el-form
      ref="createFormRef"
      :model="createForm"
      :rules="createRules"
      label-width="100px"
    >
      <el-form-item label="姓名" prop="name">
        <el-input v-model="createForm.name" placeholder="请输入姓名" />
      </el-form-item>
      <el-form-item label="手机号" prop="phone">
        <el-input v-model="createForm.phone" placeholder="请输入手机号" />
      </el-form-item>
      <el-form-item label="拒绝原因" prop="reason">
        <el-input
          v-model="createForm.reason"
          type="textarea"
          :rows="3"
          placeholder="请输入拒绝原因"
        />
      </el-form-item>
      <el-form-item label="黑名单类型" prop="blacklistType">
        <el-radio-group v-model="createForm.blacklistType">
          <el-radio label="this_activity">当前活动黑名单</el-radio>
          <el-radio label="all_activity">所有活动黑名单</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item v-if="createForm.blacklistType === 'this_activity'" label="活动" prop="activityId">
        <el-select 
          v-model="createForm.activityId" 
          placeholder="请选择活动" 
          filterable
          clearable
          :loading="activityLoading"
          style="width: 100%"
        >
          <el-option 
            v-for="activity in activityList" 
            :key="activity.id" 
            :label="activity.title" 
            :value="String(activity.id)" 
          />
        </el-select>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="createDialogVisible = false">取消</el-button>
      <el-button type="primary" @click="submitCreate">确定</el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { ref, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { BlacklistApi, BlacklistVO, BlacklistCreateReqVO, BlacklistUpdateReqVO } from '@/api/fabaosi/blacklist'
import { ActivityApi } from '@/api/fabaosi/activity'

defineOptions({ name: 'BlacklistDialog' })

const dialogVisible = ref(false)
const loading = ref(false)
const blacklistList = ref<BlacklistVO[]>([])
const total = ref(0)
const queryFormRef = ref()

const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  name: undefined as string | undefined,
  phone: undefined as string | undefined,
  blacklistType: undefined as string | undefined
})

// 新增表单
const createDialogVisible = ref(false)
const createFormRef = ref()
const createForm = reactive<BlacklistCreateReqVO>({
  name: '',
  phone: '',
  reason: '',
  activityId: 'ALL',
  blacklistType: 'all_activity'
})

// 编辑表单
const editDialogVisible = ref(false)
const editFormRef = ref()
const editForm = reactive<BlacklistUpdateReqVO>({
  id: 0,
  name: '',
  phone: '',
  reason: '',
  activityId: 'ALL',
  blacklistType: 'all_activity'
})

// 活动列表
const activityList = ref<any[]>([])
const activityLoading = ref(false)

const createRules = {
  name: [{ required: true, message: '姓名不能为空', trigger: 'blur' }],
  blacklistType: [{ required: true, message: '黑名单类型不能为空', trigger: 'change' }]
}

const editRules = {
  name: [{ required: true, message: '姓名不能为空', trigger: 'blur' }],
  blacklistType: [{ required: true, message: '黑名单类型不能为空', trigger: 'change' }]
}

/** 打开对话框 */
const open = async () => {
  dialogVisible.value = true
  await getList()
}

/** 获取黑名单列表 */
const getList = async () => {
  loading.value = true
  try {
    const data = await BlacklistApi.getBlacklistPage(queryParams)
    blacklistList.value = data.list || []
    total.value = data.total || 0
  } catch (error) {
    console.error('加载黑名单列表失败:', error)
    ElMessage.error('加载黑名单列表失败')
  } finally {
    loading.value = false
  }
}

/** 搜索 */
const handleQuery = () => {
  queryParams.pageNo = 1
  getList()
}

/** 重置 */
const resetQuery = () => {
  queryFormRef.value?.resetFields()
  handleQuery()
}

/** 新增 */
const handleCreate = async () => {
  createForm.name = ''
  createForm.phone = ''
  createForm.reason = ''
  createForm.activityId = ''
  createForm.blacklistType = 'all_activity'
  
  // 加载活动列表
  await loadActivityList()
  
  createDialogVisible.value = true
}

/** 加载活动列表 */
const loadActivityList = async () => {
  activityLoading.value = true
  try {
    // 使用最大允许的页大小200，并获取所有数据
    const allActivities: any[] = []
    let pageNo = 1
    let hasMore = true
    
    while (hasMore) {
      const data = await ActivityApi.getActivityPage({ pageNo, pageSize: 200 })
      const list = data.list || []
      allActivities.push(...list)
      
      // 判断是否还有更多数据
      if (list.length < 200 || allActivities.length >= data.total) {
        hasMore = false
      } else {
        pageNo++
      }
    }
    
    activityList.value = allActivities
  } catch (error) {
    console.error('加载活动列表失败:', error)
    ElMessage.error('加载活动列表失败')
  } finally {
    activityLoading.value = false
  }
}

/** 提交新增 */
const submitCreate = async () => {
  try {
    await createFormRef.value?.validate()
    
    // 如果是当前活动黑名单，但没有填活动ID，则默认使用ALL
    if (createForm.blacklistType === 'this_activity' && !createForm.activityId) {
      createForm.activityId = 'ALL'
    }
    // 如果是所有活动黑名单，强制设置为ALL
    if (createForm.blacklistType === 'all_activity') {
      createForm.activityId = 'ALL'
    }
    
    await BlacklistApi.createBlacklist(createForm)
    ElMessage.success('新增成功')
    createDialogVisible.value = false
    await getList()
  } catch (error) {
    console.error('新增失败:', error)
  }
}

/** 删除 */
const handleDelete = async (id: number) => {
  try {
    await ElMessageBox.confirm('确定要删除此黑名单记录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await BlacklistApi.deleteBlacklist(id)
    ElMessage.success('删除成功')
    await getList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

/** 编辑 */
const handleEdit = async (row: BlacklistVO) => {
  editForm.id = row.id
  editForm.name = row.name
  editForm.phone = row.phone || ''
  editForm.reason = row.reason || ''
  editForm.activityId = row.activityId
  editForm.blacklistType = row.blacklistType
  
  // 加载活动列表
  await loadActivityList()
  
  editDialogVisible.value = true
}

/** 提交编辑 */
const submitEdit = async () => {
  try {
    await editFormRef.value?.validate()
    
    // 如果是当前活动黑名单，但没有填活动ID，则默认使用ALL
    if (editForm.blacklistType === 'this_activity' && !editForm.activityId) {
      editForm.activityId = 'ALL'
    }
    // 如果是所有活动黑名单，强制设置为ALL
    if (editForm.blacklistType === 'all_activity') {
      editForm.activityId = 'ALL'
    }
    
    await BlacklistApi.updateBlacklist(editForm)
    ElMessage.success('编辑成功')
    editDialogVisible.value = false
    await getList()
  } catch (error) {
    console.error('编辑失败:', error)
  }
}

/** 格式化日期 */
const formatDate = (date: any) => {
  if (!date) return '-'
  const d = new Date(date)
  return d.toLocaleString('zh-CN', { 
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

/** 关闭对话框 */
const handleClose = () => {
  dialogVisible.value = false
  blacklistList.value = []
}

defineExpose({ open })
</script>

<style scoped lang="scss">
.blacklist-dialog-body {
  display: flex;
  flex-direction: column;
  height: calc(90vh - 116px);
  min-height: 420px;
  overflow: hidden;
}

.blacklist-toolbar {
  flex: 0 0 auto;
  margin-bottom: 15px;
}

.blacklist-table {
  flex: 1 1 auto;
  min-height: 0;
}

.blacklist-pagination {
  flex: 0 0 auto;
  margin-top: 12px;
  padding: 12px 0 0;
  border-top: 1px solid var(--el-border-color-lighter);
}
</style>

<style lang="scss">
.blacklist-dialog {
  display: flex;
  flex-direction: column;
  max-height: 90vh;
  margin-bottom: 0;
}

.blacklist-dialog .el-dialog__header {
  flex: 0 0 auto;
}

.blacklist-dialog .el-dialog__body {
  flex: 1;
  overflow: hidden;
  padding-top: 12px;
}

.blacklist-dialog .el-pagination {
  justify-content: flex-end;
}
</style>
