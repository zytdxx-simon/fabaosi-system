<template>
  <Dialog :title="dialogTitle" v-model="dialogVisible">
    <el-form
      ref="formRef"
      :model="formData"
      :rules="formRules"
      label-width="100px"
      v-loading="formLoading"
    >
      <el-form-item label="上级分类" prop="parentId">
        <el-tree-select
          v-model="formData.parentId"
          :data="categoryTreeOptions"
          :props="defaultProps"
          :key="treeKey"
          check-strictly
          default-expand-all
          placeholder="请选择上级分类（不选则为根分类）"
          clearable
        />
      </el-form-item>
      <el-form-item label="分类名称" prop="name">
        <el-input v-model="formData.name" placeholder="请输入分类名称" />
      </el-form-item>
      <el-form-item label="分类描述" prop="description">
        <el-input
          v-model="formData.description"
          type="textarea"
          :rows="3"
          placeholder="请输入分类描述"
        />
      </el-form-item>
      <el-form-item label="排序" prop="sort">
        <el-input-number v-model="formData.sort" :min="0" :max="9999" placeholder="请输入排序" />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-radio-group v-model="formData.status">
          <el-radio
            v-for="dict in getIntDictOptions(DICT_TYPE.COMMON_STATUS)"
            :key="dict.value"
            :value="dict.value"
          >
            {{ dict.label }}
          </el-radio>
        </el-radio-group>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="submitForm" type="primary" :disabled="formLoading">确 定</el-button>
      <el-button @click="dialogVisible = false">取 消</el-button>
    </template>
  </Dialog>
</template>

<script setup lang="ts">
import { getIntDictOptions, DICT_TYPE } from '@/utils/dict'
import { MaterialCategoryApi, MaterialCategoryVO } from '@/api/fabaosi/materialCategory'
import { CommonStatusEnum } from '@/utils/constants'
import { defaultProps } from '@/utils/tree'

/** 物资分类表单 */
defineOptions({ name: 'FabaosiMaterialCategoryForm' })

const { t } = useI18n() // 国际化
const message = useMessage() // 消息弹窗

const dialogVisible = ref(false) // 弹窗的是否展示
const dialogTitle = ref('') // 弹窗的标题
const formLoading = ref(false) // 表单的加载中：1）修改时的数据加载；2）提交的按钮禁用
const formType = ref('') // 表单的类型：create - 新增；update - 修改
const formParentId = ref<number>(0) // 新增时的父分类ID
const formData = ref({
  id: undefined,
  parentId: 0,
  name: undefined,
  description: undefined,
  sort: 0,
  status: CommonStatusEnum.ENABLE
})
const formRules = reactive({
  name: [{ required: true, message: '分类名称不能为空', trigger: 'blur' }],
  sort: [{ required: true, message: '排序不能为空', trigger: 'blur' }],
  status: [{ required: true, message: '状态不能为空', trigger: 'blur' }]
})
const formRef = ref() // 表单 Ref
const categoryTreeOptions = ref<MaterialCategoryVO[]>([]) // 上级分类树选项
const treeKey = ref(0) // 强制 el-tree-select 重新渲染

/** 加载分类树选项 */
const loadCategoryTree = async (excludeId?: number) => {
  try {
    // API 返回的已经是树形结构，直接使用即可
    const tree = await MaterialCategoryApi.getMaterialCategoryTree()
    // 添加顶级根节点
    const root: any = { id: 0, name: '顶级分类', children: tree }
    // 编辑时，排除当前节点及其子节点，防止选择自己作为父分类
    if (excludeId) {
      const filterTree = (nodes: any[], excludeId: number): any[] => {
        return nodes
          .filter((node) => node.id !== excludeId)
          .map((node) => ({
            ...node,
            children: node.children ? filterTree(node.children, excludeId) : []
          }))
      }
      root.children = filterTree(tree, excludeId)
    }
    categoryTreeOptions.value = [root]
  } catch (error) {
    console.error('加载分类树失败:', error)
  }
}

/** 打开弹窗 */
const open = async (type: string, id?: number, parentId?: number) => {
  dialogVisible.value = true
  dialogTitle.value = t('action.' + type)
  formType.value = type
  formParentId.value = parentId || 0
  resetForm()
  
  // 每次打开都重新加载分类树，确保数据最新
  if (type === 'update' && id) {
    formLoading.value = true
    try {
      const data = await MaterialCategoryApi.getMaterialCategory(id)
      formData.value = {
        id: data.id,
        parentId: data.parentId || 0,
        name: data.name,
        description: data.description,
        sort: data.sort,
        status: data.status
      }
      // 编辑时，加载分类树并排除当前节点
      await loadCategoryTree(id)
    } finally {
      formLoading.value = false
    }
  } else {
    // 新增时，加载完整的分类树
    await loadCategoryTree()
  }
  treeKey.value++ // 强制 el-tree-select 重新渲染
}
defineExpose({ open }) // 提供 open 方法，用于打开弹窗

/** 提交表单 */
const emit = defineEmits(['success']) // 定义 success 事件，用于操作成功后的回调
const submitForm = async () => {
  // 校验表单
  await formRef.value.validate()
  // 提交请求
  formLoading.value = true
  try {
    const data = formData.value as unknown as MaterialCategoryVO
    if (formType.value === 'create') {
      await MaterialCategoryApi.createMaterialCategory(data)
      message.success(t('common.createSuccess'))
    } else {
      await MaterialCategoryApi.updateMaterialCategory(data)
      message.success(t('common.updateSuccess'))
    }
    dialogVisible.value = false
    // 发送操作成功的事件
    // console.log('发送success事件')
    emit('success')
  } finally {
    formLoading.value = false
  }
}

/** 重置表单 */
const resetForm = () => {
  formData.value = {
    id: undefined,
    parentId: formParentId.value,
    name: undefined,
    description: undefined,
    sort: 0,
    status: CommonStatusEnum.ENABLE
  }
  formRef.value?.resetFields()
}
</script>
