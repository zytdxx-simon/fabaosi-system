<template>
  <ContentWrap>
    <el-form ref="queryFormRef" :inline="true" :model="queryParams" class="-mb-15px" label-width="68px">
      <el-form-item label="标题" prop="title">
        <el-input v-model="queryParams.title" class="!w-240px" clearable placeholder="请输入标题" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="课程类型" prop="courseType">
        <el-select v-model="queryParams.courseType" class="!w-200px" clearable placeholder="请选择">
          <el-option
            v-for="dict in courseTypeDicts"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" class="!w-200px" clearable placeholder="请选择">
          <el-option label="启用" value="ENABLE" />
          <el-option label="停用" value="DISABLE" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery"><Icon class="mr-5px" icon="ep:search" />搜索</el-button>
        <el-button @click="resetQuery"><Icon class="mr-5px" icon="ep:refresh" />重置</el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <ContentWrap>
    <div class="action-bar">
      <!-- 学修班筛选标签 -->
      <div class="training-tabs">
        <span
          v-for="tab in trainingList"
          :key="tab.id"
          class="training-tab"
          :class="{ active: selectedTrainingId === tab.id }"
          @click="tab.id && selectTraining(tab.id)"
        >
          {{ tab.title }}
        </span>
      </div>
      <!-- 新增课程按钮 -->
      <el-button v-hasPermi="['fabaosi:course:create']" type="primary" plain @click="openForm('create')" style="margin-left: 120px;">
        新增课程
      </el-button>
    </div>

    <!-- 课程标签筛选 -->
    <div v-if="courseTagList.length > 0" class="tag-filter-bar">
      <span
        class="tag-item"
        :class="{ active: selectedTagId === undefined }"
        @click="selectTag(undefined)"
      >
        所有
      </span>
      <span
        v-for="tag in courseTagList"
        :key="tag.id"
        class="tag-item"
        :class="{ active: selectedTagId === tag.id }"
        @click="selectTag(tag.id)"
      >
        {{ tag.name }}
      </span>
    </div>

    <el-table v-loading="loading" :data="list" :show-overflow-tooltip="true" :stripe="true" border>
      <el-table-column align="center" label="标题" prop="title" min-width="280" />
      <el-table-column align="center" label="封面" width="100">
        <template #default="scope">
          <el-image
            v-if="scope.row.coverImage"
            :src="scope.row.coverImage"
            style="width: 50px; height: 50px"
            :preview-src-list="[scope.row.coverImage]"
            fit="cover"
          />
          <span v-else class="text-gray-400">-</span>
        </template>
      </el-table-column>
      <!-- <el-table-column align="center" label="作者" prop="author" width="120" /> -->
      <el-table-column align="center" label="所属学修" prop="trainingName" min-width="120">
        <template #default="scope">
          <span v-if="scope.row.trainingName">{{ scope.row.trainingName }}</span>
          <span v-else class="text-gray-400">-</span>
        </template>
      </el-table-column>
      <el-table-column align="center" label="课程标签" prop="courseTagName" width="100">
        <template #default="scope">
          <el-tag v-if="scope.row.courseTagName" size="small" type="warning">{{ scope.row.courseTagName }}</el-tag>
          <span v-else class="text-gray-400">-</span>
        </template>
      </el-table-column>
      <el-table-column align="center" label="课程类型" prop="courseType" width="100">
        <template #default="scope">
          <DictTag :type="DICT_TYPE.FABAOSI_COURSE_TYPE" :value="scope.row.courseType" />
        </template>
      </el-table-column>
      <el-table-column align="center" label="课程时长" prop="courseDuration" width="160">
        <template #default="scope">
          <span v-if="scope.row.courseDuration">{{ formatDuration(scope.row.courseDuration) }}</span>
          <span v-else class="text-gray-400">-</span>
        </template>
      </el-table-column>
      <el-table-column align="center" label="排序" prop="sortOrder" width="80" />
      <el-table-column align="center" label="发布时间" prop="publishTime" width="160" :formatter="dateFormatter" />
      <el-table-column align="center" label="点击数" prop="clickCount" width="90" />
      <el-table-column align="center" label="状态" width="90">
        <template #default="scope">
          <el-tag v-if="scope.row.status === 'ENABLE'" type="success">启用</el-tag>
          <el-tag v-else-if="scope.row.status === 'DISABLE'" type="danger">停用</el-tag>
        </template>
      </el-table-column>
      <el-table-column align="center" label="创建时间" prop="createTime" width="160" :formatter="dateFormatter" />
      <el-table-column align="center" fixed="right" label="操作" width="270">
        <template #default="scope">
          <el-button v-hasPermi="['fabaosi:course:query']" link type="success" @click="openViewRecords(scope.row.id, scope.row.title)">
            浏览记录
          </el-button>
          <el-button v-hasPermi="['fabaosi:course:query']" link type="success" @click="openStudyRecords(scope.row.id, scope.row.title)">
            学习心得
          </el-button>
          <el-button v-hasPermi="['fabaosi:course:update']" link type="primary" @click="openForm('update', scope.row.id)">编辑</el-button>
          <el-button v-hasPermi="['fabaosi:course:delete']" link type="danger" @click="handleDelete(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <Pagination v-model:limit="queryParams.pageSize" v-model:page="queryParams.pageNo" :total="total" @pagination="getList" />
  </ContentWrap>

  <CourseForm ref="formRef" @success="getList" />
  <StudyRecordsDialog ref="studyRecordsDialogRef" />
  <ViewRecordsDialog ref="viewRecordsDialogRef" />
</template>

<script lang="ts" setup>
import { dateFormatter } from '@/utils/formatTime'
import { CourseApi, CourseVO } from '@/api/fabaosi/course'
import { CourseTagApi, CourseTagVO } from '@/api/fabaosi/course-tag'
import { TrainingApi, TrainingVO } from '@/api/fabaosi/training'
import CourseForm from './CourseForm.vue'
import StudyRecordsDialog from './StudyRecordsDialog.vue'
import ViewRecordsDialog from './ViewRecordsDialog.vue'
import { DICT_TYPE, getStrDictOptions } from '@/utils/dict'
import { ElMessageBox } from 'element-plus'

defineOptions({ name: 'FabaosiCourse' })

const message = useMessage()
const { t } = useI18n()
const loading = ref(true)
const list = ref<CourseVO[]>([])
const total = ref(0)
const queryFormRef = ref()
const trainingList = ref<TrainingVO[]>([])
const selectedTrainingId = ref<number | undefined>(undefined)
const courseTagList = ref<CourseTagVO[]>([])
const selectedTagId = ref<number | undefined>(undefined)

const courseTypeDicts = getStrDictOptions(DICT_TYPE.FABAOSI_COURSE_TYPE)

const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  title: undefined as string | undefined,
  trainingId: undefined as number | undefined,
  courseType: undefined as string | undefined,
  status: undefined as string | undefined,
  courseTagId: undefined as number | undefined
})

// 加载当前学修班的课程标签列表
const loadCourseTags = async (trainingId: number | undefined) => {
  if (!trainingId) {
    courseTagList.value = []
    return
  }
  try {
    courseTagList.value = await CourseTagApi.getCourseTagList(trainingId)
  } catch (e) {
    courseTagList.value = []
  }
}

// 加载学修班列表
const loadTrainingList = async () => {
  try {
    const data = await TrainingApi.getTrainingPage({ pageNo: 1, pageSize: 100, status: 'ENABLE' })
    trainingList.value = data.list || []
    // 默认选择第一个学修班
    if (trainingList.value.length > 0) {
      selectedTrainingId.value = trainingList.value[0].id
      queryParams.trainingId = trainingList.value[0].id
      await loadCourseTags(trainingList.value[0].id)
    }
  } catch (e) {
    console.error('加载学修班列表失败:', e)
  }
}

// 选择学修班
const selectTraining = async (id: number) => {
  selectedTrainingId.value = id
  queryParams.trainingId = id
  // 切换学修班时重置标签筛选
  selectedTagId.value = undefined
  queryParams.courseTagId = undefined
  await loadCourseTags(id)
  queryParams.pageNo = 1
  getList()
}

// 选择课程标签筛选
const selectTag = (tagId: number | undefined) => {
  selectedTagId.value = tagId
  queryParams.courseTagId = tagId
  queryParams.pageNo = 1
  getList()
}

const getList = async () => {
  loading.value = true
  try {
    const data = await CourseApi.getCoursePage(queryParams)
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
  queryFormRef.value.resetFields()
  handleQuery()
}

const formRef = ref()
const openForm = (type: string, id?: number) => formRef.value.open(type, id, selectedTrainingId.value)

const handleUpdateStatus = async (id: number, status: string) => {
  const statusText = status === 'ENABLE' ? '启用' : '停用'
  try {
    await ElMessageBox.confirm(`确认${statusText}该课程？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await CourseApi.updateStatus(id, status)
    message.success(`${statusText}成功`)
    await getList()
  } catch {}
}

const handleDelete = async (id: number) => {
  try {
    await message.delConfirm()
    await CourseApi.deleteCourse(id)
    message.success(t('common.delSuccess'))
    await getList()
  } catch {}
}

// 学习心得弹窗
const studyRecordsDialogRef = ref()
const openStudyRecords = (courseId: number, courseTitle: string) => {
  studyRecordsDialogRef.value?.open(courseId, courseTitle)
}

// 浏览记录弹窗
const viewRecordsDialogRef = ref()
const openViewRecords = (courseId: number, courseTitle: string) => {
  viewRecordsDialogRef.value?.open(courseId, courseTitle)
}

// 格式化时长显示：智能换算，不显示0单位
const formatDuration = (seconds: number): string => {
  if (!seconds || seconds <= 0) return ''
  
  const hours = Math.floor(seconds / 3600)
  const minutes = Math.floor((seconds % 3600) / 60)
  const secs = seconds % 60
  
  const parts: string[] = []
  if (hours > 0) parts.push(`${hours}小时`)
  if (minutes > 0) parts.push(`${minutes}分`)
  if (secs > 0) parts.push(`${secs}秒`)
  
  return parts.join('')
}

onMounted(async () => {
  await loadTrainingList()
  await getList()
})
</script>

<style scoped lang="scss">
.action-bar {
  display: flex;
  align-items: center;
  margin-bottom: 15px;
}

.training-tabs {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.training-tab {
  padding: 6px 14px;
  border-radius: 16px;
  font-size: 13px;
  cursor: pointer;
  background: #f5f7fa;
  color: #606266;
  border: 1px solid transparent;
  transition: all 0.2s;

  &:hover {
    opacity: 0.8;
  }

  &.active {
    background: #e1f3d8;
    color: #67c23a;
    border-color: #67c23a;
  }
}

.tag-filter-bar {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 12px;
  padding: 8px 0;
}

.tag-item {
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  cursor: pointer;
  background: #f0f2f5;
  color: #606266;
  border: 1px solid transparent;
  transition: all 0.2s;

  &:hover {
    opacity: 0.8;
  }

  &.active {
    background: #ecf5ff;
    color: #409eff;
    border-color: #409eff;
  }
}
</style>
