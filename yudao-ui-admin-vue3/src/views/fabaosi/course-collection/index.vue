<template>
  <ContentWrap>
    <el-form ref="queryFormRef" :inline="true" :model="queryParams" class="-mb-15px" label-width="68px">
      <el-form-item label="合集名称" prop="name">
        <el-input v-model="queryParams.name" class="!w-240px" clearable placeholder="请输入合集名称" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery"><Icon class="mr-5px" icon="ep:search" />搜索</el-button>
        <el-button @click="resetQuery"><Icon class="mr-5px" icon="ep:refresh" />重置</el-button>
        <el-button v-hasPermi="['fabaosi:course-collection:create']" type="primary" plain @click="openForm('create')">
          新增合集
        </el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <ContentWrap>
    <el-table v-loading="loading" :data="list" :show-overflow-tooltip="true" :stripe="true" border>
      <el-table-column align="center" label="封面" width="100">
        <template #default="scope">
          <el-image
            v-if="scope.row.coverImage"
            :src="scope.row.coverImage"
            style="width: 60px; height: 60px"
            :preview-src-list="[scope.row.coverImage]"
            fit="cover"
          />
          <span v-else class="text-gray-400">-</span>
        </template>
      </el-table-column>
      <el-table-column align="center" label="合集名称" prop="name" min-width="200" />
      <el-table-column align="center" label="所属学修" prop="trainingName" min-width="120">
        <template #default="scope">
          <span v-if="scope.row.trainingName">{{ scope.row.trainingName }}</span>
          <span v-else class="text-gray-400">-</span>
        </template>
      </el-table-column>
      <el-table-column align="center" label="介绍" prop="description" min-width="250" />
      <el-table-column align="center" label="课程数量" prop="courseCount" width="100">
        <template #default="scope">
          <el-tag type="info">{{ scope.row.courseCount || 0 }} 门</el-tag>
        </template>
      </el-table-column>
      <el-table-column align="center" label="创建人" prop="creator" width="120" />
      <el-table-column align="center" label="创建时间" prop="createTime" width="170" :formatter="dateFormatter" />
      <el-table-column align="center" fixed="right" label="操作" width="180">
        <template #default="scope">
          <el-button v-hasPermi="['fabaosi:course-collection:update']" link type="primary" @click="openForm('update', scope.row.id)">编辑</el-button>
          <el-button v-hasPermi="['fabaosi:course-collection:delete']" link type="danger" @click="handleDelete(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <Pagination v-model:limit="queryParams.pageSize" v-model:page="queryParams.pageNo" :total="total" @pagination="getList" />
  </ContentWrap>

  <CourseCollectionForm ref="formRef" @success="getList" />
</template>

<script lang="ts" setup>
import { dateFormatter } from '@/utils/formatTime'
import { CourseCollectionApi, CourseCollectionVO } from '@/api/fabaosi/course-collection'
import CourseCollectionForm from './CourseCollectionForm.vue'

defineOptions({ name: 'FabaosiCourseCollection' })

const message = useMessage()
const { t } = useI18n()
const loading = ref(true)
const list = ref<CourseCollectionVO[]>([])
const total = ref(0)
const queryFormRef = ref()

const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  name: undefined as string | undefined
})

const getList = async () => {
  loading.value = true
  try {
    const data = await CourseCollectionApi.getCourseCollectionPage(queryParams)
    list.value = data.list || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  queryParams.pageNo = 1
  getList()
}

const resetQuery = () => {
  queryFormRef.value?.resetFields()
  handleQuery()
}

const formRef = ref()
const openForm = (type: string, id?: number) => formRef.value.open(type, id)

const handleDelete = async (id: number) => {
  try {
    await message.delConfirm()
    await CourseCollectionApi.deleteCourseCollection(id)
    message.success(t('common.delSuccess'))
    await getList()
  } catch {}
}

onMounted(async () => {
  await getList()
})
</script>
