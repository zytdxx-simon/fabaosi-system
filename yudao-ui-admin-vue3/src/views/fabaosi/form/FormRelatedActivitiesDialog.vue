<template>
  <Dialog v-model="visible" title="关联活动列表" width="1000px">
    <ContentWrap>
      <el-alert
        v-if="formId"
        :title="`表单：${formName}`"
        type="info"
        :closable="false"
        class="mb-15px"
      />

      <el-table v-loading="loading" :data="list" :stripe="true" :show-overflow-tooltip="true">
        <el-table-column label="编号" align="center" prop="id" width="80" />
        <el-table-column label="活动标题" align="center" prop="title" min-width="200" />
        <el-table-column label="作者" align="center" prop="author" width="120" />
        <el-table-column label="参与人数" align="center" prop="participantCount" width="100" />
        <el-table-column label="允许住宿" align="center" prop="needAccommodation" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.needAccommodation ? 'success' : 'info'">
              {{ scope.row.needAccommodation ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" align="center" prop="createTime" width="180" :formatter="dateFormatter" />
        <el-table-column label="操作" align="center" fixed="right" width="150">
          <template #default="scope">
            <el-button link type="primary" @click="handleView(scope.row)">查看详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <Pagination
        :total="total"
        v-model:page="queryParams.pageNo"
        v-model:limit="queryParams.pageSize"
        @pagination="getList"
      />

      <el-empty v-if="!loading && list.length === 0" description="暂无关联活动" />
    </ContentWrap>
  </Dialog>
</template>

<script lang="ts" setup>
import { dateFormatter } from '@/utils/formatTime'
import { ActivityApi, ActivityVO } from '@/api/fabaosi/activity'

defineOptions({ name: 'FormRelatedActivitiesDialog' })

const visible = ref(false)
const loading = ref(false)
const list = ref<ActivityVO[]>([])
const total = ref(0)
const formId = ref<number>()
const formName = ref<string>('')
const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  registrationFormId: undefined as number | undefined
})

/** 打开弹窗 */
const open = async (form: { id: number; name: string }) => {
  formId.value = form.id
  formName.value = form.name
  queryParams.registrationFormId = form.id
  queryParams.pageNo = 1
  queryParams.pageSize = 10
  visible.value = true
  await getList()
}

/** 获取关联活动列表 */
const getList = async () => {
  if (!formId.value) return
  
  loading.value = true
  try {
    const data = await ActivityApi.getActivityPage({ 
      pageNo: queryParams.pageNo, 
      pageSize: queryParams.pageSize,
      registrationFormId: queryParams.registrationFormId
    })
    list.value = data.list || []
    total.value = data.total || 0
  } catch (error) {
    console.error('加载关联活动失败:', error)
  } finally {
    loading.value = false
  }
}

/** 查看详情 */
const handleView = (row: ActivityVO) => {
  // 可以通过路由跳转到活动详情页面
  // 或者调用父组件的方法
  console.log('查看活动详情:', row)
}

defineExpose({ open })
</script>
