<template>
  <Dialog v-model="dialogVisible" :title="dialogTitle" width="800px">
    <el-form
      ref="formRef"
      v-loading="formLoading"
      :model="formData"
      :rules="formRules"
      label-width="100px"
    >
      <el-form-item label="合集名称" prop="name">
        <el-input v-model="formData.name" placeholder="请输入合集名称" />
      </el-form-item>
      <el-form-item label="合集标签">
        <div style="display: flex; align-items: center; gap: 8px; width: 100%;">
          <el-select
            v-model="formData.courseTagId"
            placeholder="请选择合集标签"
            clearable
            filterable
            style="flex: 1;"
          >
            <el-option
              v-for="tag in courseTagList"
              :key="tag.id"
              :label="tag.name"
              :value="Number(tag.id)"
            />
          </el-select>
          <el-button type="primary" link @click="openTagManageDialog" :disabled="!formData.trainingId">
            <el-icon style="margin-right: 2px;"><Edit /></el-icon>编辑
          </el-button>
        </div>
      </el-form-item>
      <el-form-item label="封面图片" prop="coverImage">
        <UploadImgCrop v-model="formData.coverImage" :aspect-ratio="16 / 9" height="200px" width="356px" />
      </el-form-item>
      <el-form-item label="介绍" prop="description">
        <el-input v-model="formData.description" type="textarea" :rows="3" placeholder="请输入合集介绍" />
      </el-form-item>
      <el-form-item label="包含课程">
        <div class="course-list-section">
          <el-button type="primary" plain size="small" @click="openCourseSelectDialog">
            <Icon icon="ep:plus" class="mr-5px" />添加课程
          </el-button>
          <div v-if="selectedCourses.length > 0" class="selected-course-list">
            <draggable
              v-model="selectedCourses"
              item-key="id"
              handle=".drag-handle"
              animation="200"
              @end="onDragEnd"
            >
              <template #item="{ element: course, index }">
                <div class="selected-course-item">
                  <span class="drag-handle" title="拖动排序">
                    <Icon icon="ep:rank" />
                  </span>
                  <span class="course-index">{{ index + 1 }}.</span>
                  <el-image
                    v-if="course.coverImage"
                    :src="course.coverImage"
                    style="width: 36px; height: 36px; border-radius: 4px; flex-shrink: 0;"
                    fit="cover"
                  />
                  <span class="course-title">{{ course.title }}</span>
                  <el-tag v-if="course.trainingName" size="small" type="info" class="ml-8px">{{ course.trainingName }}</el-tag>
                  <div class="course-actions">
                    <el-button link type="danger" size="small" @click="removeCourse(index)">移除</el-button>
                  </div>
                </div>
              </template>
            </draggable>
          </div>
          <div v-else class="empty-tip">暂未添加课程，点击上方按钮添加</div>
        </div>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialogVisible = false">取 消</el-button>
      <el-button type="primary" :loading="submitLoading" @click="submitForm">确 定</el-button>
    </template>
  </Dialog>

  <CourseSelectDialog
    ref="courseSelectDialogRef"
    @confirm="handleCourseSelectConfirm"
  />

  <!-- 标签管理弹层 -->
  <el-dialog v-model="tagManageDialogVisible" title="管理合集标签" width="500px" align-center>
    <div style="margin-bottom: 12px; display: flex; gap: 8px; align-items: center;">
      <el-input v-model="tagFormData.name" placeholder="标签名称" style="flex: 1;" maxlength="50" />
      <el-input-number v-model="tagFormData.sort" :min="0" :max="9999" placeholder="排序" style="width: 120px;" controls-position="right" />
      <el-button type="primary" :loading="tagFormLoading" @click="handleSaveTag">
        {{ tagFormData.id ? '更新' : '新增' }}
      </el-button>
      <el-button v-if="tagFormData.id" @click="handleAddTag">取消编辑</el-button>
    </div>
    <el-table :data="tagManageList" size="small" max-height="300">
      <el-table-column prop="name" label="标签名称" />
      <el-table-column prop="sort" label="排序" width="80" align="center" />
      <el-table-column label="操作" width="140" align="center">
        <template #default="{ row }">
          <el-button type="primary" link size="small" @click="handleEditTag(row)">编辑</el-button>
          <el-button type="danger" link size="small" @click="handleDeleteTag(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div v-if="tagManageList.length === 0" style="text-align: center; color: #909399; padding: 20px 0;">
      暂无标签，请新增
    </div>
  </el-dialog>
</template>

<script lang="ts" setup>
import { CourseCollectionApi, CourseCollectionVO } from '@/api/fabaosi/course-collection'
import { CourseApi, CourseVO } from '@/api/fabaosi/course'
import { CourseTagApi, CourseTagVO } from '@/api/fabaosi/course-tag'
import { UploadImgCrop } from '@/components/UploadFile'
import CourseSelectDialog from './CourseSelectDialog.vue'
import draggable from 'vuedraggable'
import { Edit } from '@element-plus/icons-vue'

defineOptions({ name: 'CourseCollectionForm' })

const emit = defineEmits(['success'])
const message = useMessage()

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formLoading = ref(false)
const submitLoading = ref(false)
const formRef = ref()
const formType = ref('create')

const formData = ref<CourseCollectionVO>({
  name: '',
  coverImage: '',
  description: '',
  trainingId: undefined,
  courseIds: []
})

const formRules = {
  name: [{ required: true, message: '请输入合集名称', trigger: 'blur' }]
}

// 外部传入的固定学修班ID（从课程列表页传入时锁定）
const fixedTrainingId = ref<number | undefined>(undefined)

// 已选课程完整信息列表
const selectedCourses = ref<(CourseVO & { id: number })[]>([])

// ========== 标签相关 ==========
const courseTagList = ref<CourseTagVO[]>([])
const tagManageDialogVisible = ref(false)
const tagManageList = ref<CourseTagVO[]>([])
const tagFormData = ref<{ id?: number; name: string; sort: number }>({ name: '', sort: 0 })
const tagFormLoading = ref(false)

const open = async (type: string, id?: number, trainingId?: number) => {
  dialogVisible.value = true
  formType.value = type
  dialogTitle.value = type === 'create' ? '新增课程合集' : '编辑课程合集'
  // 先记录外部传入的固定学修班ID（必须在resetForm之前，否则resetForm用到旧值）
  fixedTrainingId.value = trainingId
  resetForm()

  if (id) {
    formLoading.value = true
    try {
      const data = await CourseCollectionApi.getCourseCollection(id)
      formData.value = {
        id: data.id,
        name: data.name,
        coverImage: data.coverImage || '',
        description: data.description || '',
        trainingId: data.trainingId,
        courseTagId: data.courseTagId,
        courseIds: data.courseIds || []
      }
      // 加载已选课程的完整信息
      if (formData.value.courseIds && formData.value.courseIds.length > 0) {
        await loadSelectedCourses(formData.value.courseIds)
      }
      // 加载标签列表并恢复选中的标签
      if (data.trainingId) {
        const expectedTagId = data.courseTagId
        await loadCourseTags(data.trainingId)
        if (expectedTagId) {
          formData.value.courseTagId = expectedTagId
        }
      }
    } finally {
      formLoading.value = false
    }
  } else {
    // 新增时加载标签
    if (formData.value.trainingId) {
      await loadCourseTags(formData.value.trainingId)
    }
  }
}

// 根据课程ID列表加载课程信息
const loadSelectedCourses = async (courseIds: number[]) => {
  try {
    const courses: (CourseVO & { id: number })[] = []
    for (const id of courseIds) {
      const course = await CourseApi.getCourse(id)
      if (course && course.id) courses.push(course as CourseVO & { id: number })
    }
    selectedCourses.value = courses
  } catch (e) {
    console.error('加载已选课程失败:', e)
  }
}

const resetForm = () => {
  formData.value = {
    name: '',
    coverImage: '',
    description: '',
    trainingId: fixedTrainingId.value,
    courseTagId: undefined,
    courseIds: []
  }
  selectedCourses.value = []
  courseTagList.value = []
  formRef.value?.resetFields()
}

// 打开课程选择弹窗
const courseSelectDialogRef = ref()
const openCourseSelectDialog = () => {
  courseSelectDialogRef.value?.open(selectedCourses.value.map(c => c.id), fixedTrainingId.value)
}

// 课程选择确认回调
const handleCourseSelectConfirm = async (courseIds: number[]) => {
  // 合并已选课程（去重）
  const existingIds = new Set(selectedCourses.value.map(c => c.id))
  const newIds = courseIds.filter(id => !existingIds.has(id))
  
  if (newIds.length > 0) {
    // 加载新选课程信息
    for (const id of newIds) {
      try {
        const course = await CourseApi.getCourse(id)
        if (course && course.id) selectedCourses.value.push(course as any)
      } catch (e) {
        console.error('加载课程信息失败:', e)
      }
    }
  }
  // 同步courseIds
  formData.value.courseIds = selectedCourses.value.map(c => c.id)
}

// 移除课程
const removeCourse = (index: number) => {
  selectedCourses.value.splice(index, 1)
  formData.value.courseIds = selectedCourses.value.map(c => c.id)
}

// 拖拽结束回调 - 同步courseIds
const onDragEnd = () => {
  formData.value.courseIds = selectedCourses.value.map(c => c.id)
}

const submitForm = async () => {
  const valid = await formRef.value?.validate()
  if (!valid) return
  
  submitLoading.value = true
  try {
    const data = { ...formData.value }
    if (formType.value === 'create') {
      await CourseCollectionApi.createCourseCollection(data)
      message.success('创建成功')
    } else {
      await CourseCollectionApi.updateCourseCollection(data)
      message.success('更新成功')
    }
    dialogVisible.value = false
    emit('success')
  } finally {
    submitLoading.value = false
  }
}

defineExpose({ open })

// ========== 标签管理 ==========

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

const openTagManageDialog = async () => {
  if (!formData.value.trainingId) {
    message.warning('请先选择学修班')
    return
  }
  tagManageDialogVisible.value = true
  await loadTagManageList()
}

const loadTagManageList = async () => {
  try {
    tagManageList.value = await CourseTagApi.getCourseTagList(formData.value.trainingId!)
  } catch (e) {
    tagManageList.value = []
  }
}

const handleAddTag = () => {
  tagFormData.value = { name: '', sort: 0 }
}

const handleEditTag = (tag: CourseTagVO) => {
  tagFormData.value = { id: tag.id, name: tag.name, sort: tag.sort || 0 }
}

const handleSaveTag = async () => {
  if (!tagFormData.value.name || !tagFormData.value.name.trim()) {
    message.warning('请输入标签名称')
    return
  }
  tagFormLoading.value = true
  try {
    const data: CourseTagVO = {
      trainingId: formData.value.trainingId!,
      name: tagFormData.value.name.trim(),
      sort: tagFormData.value.sort || 0
    }
    if (tagFormData.value.id) {
      data.id = tagFormData.value.id
      await CourseTagApi.updateCourseTag(data)
      message.success('标签更新成功')
    } else {
      await CourseTagApi.createCourseTag(data)
      message.success('标签创建成功')
    }
    tagFormData.value = { name: '', sort: 0 }
    await loadTagManageList()
    await loadCourseTags(formData.value.trainingId!)
  } catch (e) {
    // 错误已由全局拦截器处理
  } finally {
    tagFormLoading.value = false
  }
}

const handleDeleteTag = async (id: number) => {
  try {
    await message.confirm('确定删除该标签？')
    await CourseTagApi.deleteCourseTag(id)
    message.success('标签删除成功')
    if (formData.value.courseTagId === id) {
      formData.value.courseTagId = undefined
    }
    await loadTagManageList()
    await loadCourseTags(formData.value.trainingId!)
  } catch (e) {
    // 用户取消或错误已由全局拦截器处理
  }
}
</script>

<style scoped lang="scss">
.course-list-section {
  width: 100%;
}

.selected-course-list {
  margin-top: 10px;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  max-height: 300px;
  overflow-y: auto;
}

.selected-course-item {
  display: flex;
  align-items: center;
  padding: 8px 12px;
  border-bottom: 1px solid #f0f0f0;
  gap: 8px;

  &:last-child {
    border-bottom: none;
  }

  &:hover {
    background: #f5f7fa;
  }
}

.drag-handle {
  cursor: grab;
  color: #909399;
  font-size: 16px;
  display: flex;
  align-items: center;
  flex-shrink: 0;

  &:active {
    cursor: grabbing;
  }

  &:hover {
    color: #409eff;
  }
}

.course-index {
  color: #909399;
  font-size: 13px;
  min-width: 24px;
}

.course-title {
  flex: 1;
  font-size: 14px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.course-actions {
  display: flex;
  align-items: center;
  gap: 4px;
  flex-shrink: 0;
}

.empty-tip {
  margin-top: 10px;
  padding: 20px;
  text-align: center;
  color: #909399;
  font-size: 14px;
  border: 1px dashed #dcdfe6;
  border-radius: 4px;
}
</style>
