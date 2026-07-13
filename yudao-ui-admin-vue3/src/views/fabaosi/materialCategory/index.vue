<template>
  <div class="material-category-container">
    <!-- 左侧树形 -->
    <div class="material-category-left">
      <div class="left-header">
        <span>物资分类</span>
        <el-button
          type="primary"
          size="small"
          @click="openForm('create', 0)"
          v-hasPermi="['fabaosi:material-category:create']"
        >
          <Icon icon="ep:plus" class="mr-5px" /> 添加根分类
        </el-button>
      </div>
      <div class="tree-wrap">
        <el-tree
          ref="treeRef"
          :data="treeData"
          :props="{ children: 'children', label: 'name' }"
          node-key="id"
          :expand-on-click-node="false"
          highlight-current
          @node-click="handleNodeClick"
        >
          <template #default="{ node, data }">
            <span class="tree-node">
              <span class="tree-node-label">{{ data.name }}</span>
              <span class="tree-node-actions" v-if="data.id">
                <el-button
                  link
                  type="primary"
                  size="small"
                  @click.stop="openForm('create', data.id)"
                  v-hasPermi="['fabaosi:material-category:create']"
                >
                  <Icon icon="ep:plus" />
                </el-button>
                <el-button
                  link
                  type="warning"
                  size="small"
                  @click.stop="openForm('update', data.id)"
                  v-hasPermi="['fabaosi:material-category:update']"
                >
                  <Icon icon="ep:edit" />
                </el-button>
                <el-button
                  link
                  type="danger"
                  size="small"
                  @click.stop="handleDelete(data.id)"
                  v-hasPermi="['fabaosi:material-category:delete']"
                >
                  <Icon icon="ep:delete" />
                </el-button>
              </span>
            </span>
          </template>
        </el-tree>
      </div>
    </div>

    <!-- 右侧内容 -->
    <div class="material-category-right">
      <div class="right-header">
        <span>{{ currentParentName }}</span>
        <el-button
          type="primary"
          @click="openForm('create', currentParentId)"
          v-hasPermi="['fabaosi:material-category:create']"
        >
          <Icon icon="ep:plus" class="mr-5px" /> 添加子分类
        </el-button>
      </div>
      <div class="right-table">
        <el-table
          v-loading="loading"
          :data="childList"
          :stripe="true"
          :show-overflow-tooltip="true"
          empty-text="暂无子分类数据"
        >
          <el-table-column label="排序" align="center" prop="sort" width="60" />
          <el-table-column label="分类名称" align="center" prop="name" min-width="150" />
          <el-table-column label="描述" align="center" prop="description" :show-overflow-tooltip="true" min-width="200" />
          <el-table-column label="状态" align="center" prop="status" width="80">
            <template #default="scope">
              <dict-tag :type="DICT_TYPE.COMMON_STATUS" :value="scope.row.status" />
            </template>
          </el-table-column>
          <el-table-column label="创建时间" align="center" prop="createTime" :formatter="dateFormatter" width="160" />
          <el-table-column label="操作" align="center" width="150" fixed="right">
            <template #default="scope">
              <el-button
                link
                type="primary"
                size="small"
                @click="openForm('update', scope.row.id)"
                v-hasPermi="['fabaosi:material-category:update']"
              >
                编辑
              </el-button>
              <el-button
                link
                type="danger"
                size="small"
                @click="handleDelete(scope.row.id)"
                v-hasPermi="['fabaosi:material-category:delete']"
              >
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>
  </div>

  <!-- 表单弹窗 -->
  <MaterialCategoryForm ref="formRef" @success="handleFormSuccess" />
</template>

<script setup lang="ts" name="FabaosiMaterialCategory">
import { DICT_TYPE } from '@/utils/dict'
import { dateFormatter } from '@/utils/formatTime'
import { MaterialCategoryApi, MaterialCategoryVO } from '@/api/fabaosi/materialCategory'
import MaterialCategoryForm from './MaterialCategoryForm.vue'

defineOptions({ name: 'FabaosiMaterialCategory' })

const message = useMessage()
const { t } = useI18n()

// ========== 左侧树形 ==========
const treeRef = ref()
const treeData = ref<MaterialCategoryVO[]>([])
const currentParentId = ref<number>(0)
const currentParentName = ref('根分类')

/** 加载树形数据 */
const loadTree = async () => {
  try {
    const data = await MaterialCategoryApi.getMaterialCategoryTree()
    treeData.value = data
    // console.log('树形数据加载成功:', data)
  } catch (error) {
    console.error('加载树形数据失败:', error)
  }
}

/** 点击树节点 */
const handleNodeClick = (data: MaterialCategoryVO) => {
  currentParentId.value = data.id || 0
  currentParentName.value = currentParentId.value === 0 ? '根分类' : `「${data.name}」的子分类`
  loadChildList()
}

// ========== 右侧子分类列表 ==========
const loading = ref(false)
const childList = ref<MaterialCategoryVO[]>([])

/** 加载当前父分类下的子分类 */
const loadChildList = async () => {
  loading.value = true
  try {
    const data = await MaterialCategoryApi.getMaterialCategoryListByParent(
      currentParentId.value === 0 ? undefined : currentParentId.value
    )
    childList.value = data
    // console.log('子分类数据加载成功:', data)
  } catch (error) {
    console.error('加载子分类数据失败:', error)
  } finally {
    loading.value = false
  }
}

// ========== 表单弹窗 ==========
const formRef = ref()

/** 打开表单弹窗 */
const openForm = (type: string, idOrParentId: number) => {
  // type = 'create'：idOrParentId 是父分类ID
  // type = 'update'：idOrParentId 是要编辑的分类ID
  if (type === 'create') {
    // 新增时，idOrParentId 就是父分类ID
    formRef.value.open(type, undefined, idOrParentId)
  } else {
    // 编辑时，idOrParentId 是要编辑的分类ID
    formRef.value.open(type, idOrParentId, undefined)
  }
}

/** 表单提交成功后刷新 */
const handleFormSuccess = () => {
  // console.log('表单提交成功，刷新数据...')
  loadTree()
  loadChildList()
}

// ========== 删除 ==========
const handleDelete = async (id: number) => {
  try {
    await message.delConfirm()
    await MaterialCategoryApi.deleteMaterialCategory(id)
    message.success(t('common.delSuccess'))
    loadTree()
    loadChildList()
  } catch {}
}

// ========== 初始化 ==========
onMounted(() => {
  loadTree()
  loadChildList()
})

// 页面激活时刷新树形数据（从其他菜单切换回来时）
onActivated(() => {
  loadTree()
  loadChildList()
})
</script>

<style scoped lang="scss">
.material-category-container {
  display: flex;
  height: calc(100vh - 150px);
  gap: 1px;
  background-color: var(--el-border-color-lighter);
}

.material-category-left {
  width: 280px;
  min-width: 280px;
  background: #fff;
  display: flex;
  flex-direction: column;

  .left-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 12px 16px;
    border-bottom: 1px solid var(--el-border-color-lighter);
    font-weight: 600;
    font-size: 14px;
  }

  .tree-wrap {
    flex: 1;
    overflow: auto;
    padding: 8px;
  }
}

.material-category-right {
  flex: 1;
  background: #fff;
  display: flex;
  flex-direction: column;

  .right-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 12px 16px;
    border-bottom: 1px solid var(--el-border-color-lighter);
    font-weight: 600;
    font-size: 14px;
  }

  .right-table {
    flex: 1;
    overflow: auto;
    padding: 16px;
  }
}

.tree-node {
  display: flex;
  align-items: center;
  flex: 1;
  min-width: 0;

  .tree-node-label {
    flex: 1;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
    margin-right: 4px;
  }

  .tree-node-actions {
    display: none;
    white-space: nowrap;
  }

  &:hover .tree-node-actions {
    display: inline-flex;
  }
}

// el-tree 节点hover时显示操作按钮
:deep(.el-tree-node__content:hover) {
  .tree-node-actions {
    display: inline-flex;
  }
}
</style>
