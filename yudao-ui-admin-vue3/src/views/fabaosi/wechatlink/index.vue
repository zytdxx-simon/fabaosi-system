<template>
  <ContentWrap>
    <!-- 搜索工作栏 -->
    <el-form
      ref="queryFormRef"
      :inline="true"
      :model="queryParams"
      class="-mb-15px"
      label-width="68px"
    >
      <el-form-item label="链接名称" prop="name">
        <el-input
          v-model="queryParams.name"
          class="!w-240px"
          clearable
          placeholder="请输入链接名称"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="链接URL" prop="url">
        <el-input
          v-model="queryParams.url"
          class="!w-240px"
          clearable
          placeholder="请输入链接URL"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" class="!w-240px" clearable placeholder="请选择状态">
          <el-option label="启用" :value="0" />
          <el-option label="停用" :value="1" />
        </el-select>
      </el-form-item>
      <el-form-item label="创建时间" prop="createTime">
        <el-date-picker
          v-model="queryParams.createTime"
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
        <el-button v-hasPermi="['fabaosi:wechat-link:create']" plain type="primary" @click="openForm('create')">
          <Icon class="mr-5px" icon="ep:plus" />
          新增
        </el-button>
        <el-button
          v-hasPermi="['fabaosi:wechat-link:delete']"
          :disabled="checkedIds.length === 0"
          plain
          type="danger"
          @click="handleDeleteBatch"
        >
          <Icon class="mr-5px" icon="ep:delete" />
          批量删除
        </el-button>
        <el-button v-hasPermi="['fabaosi:wechat-link:export']" plain type="success" @click="handleExport">
          <Icon class="mr-5px" icon="ep:download" />
          导出
        </el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <!-- 列表 -->
  <ContentWrap>
    <el-table
      v-loading="loading"
      :data="list"
      :stripe="true"
      :show-overflow-tooltip="true"
      @selection-change="handleRowCheckboxChange"
    >
      <el-table-column type="selection" width="55" />
      <el-table-column label="编号" align="center" prop="id" width="80" />
      <el-table-column label="链接名称" align="center" prop="name" min-width="150" />
      <el-table-column label="链接URL" align="center" prop="url" min-width="250" />
      <el-table-column label="状态" align="center" prop="status" width="100">
        <template #default="scope">
          <el-tag :type="scope.row.status === 0 ? 'success' : 'info'">
            {{ scope.row.status === 0 ? '启用' : '停用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="备注" align="center" prop="remark" min-width="200" />
      <el-table-column label="创建时间" align="center" prop="createTime" width="180" />
      <el-table-column label="操作" align="center" width="260">
        <template #default="scope">
          <el-button
            v-hasPermi="['fabaosi:wechat-link:query']"
            link
            type="primary"
            @click="handlePreview(scope.row)"
          >
            <Icon icon="ep:view" /> 预览
          </el-button>
          <el-button
            v-hasPermi="['fabaosi:wechat-link:update']"
            link
            type="primary"
            @click="openForm('update', scope.row.id)"
          >
            <Icon icon="ep:edit" /> 编辑
          </el-button>
          <el-button
            v-hasPermi="['fabaosi:wechat-link:delete']"
            link
            type="danger"
            @click="handleDelete(scope.row.id)"
          >
            <Icon icon="ep:delete" /> 删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <!-- 分页 -->
    <Pagination
      v-model:limit="queryParams.pageSize"
      v-model:page="queryParams.pageNo"
      :total="total"
      @pagination="getList"
    />
  </ContentWrap>

  <!-- 表单弹窗 -->
  <WechatLinkForm ref="formRef" @success="getList" />

  <!-- 预览弹窗 -->
  <el-dialog v-model="previewVisible" title="链接预览（手机端）" width="420px" :close-on-click-modal="false">
    <div class="mobile-preview-container">
      <div class="mobile-header">
        <div class="mobile-status-bar"></div>
        <div class="mobile-nav-bar">
          <span class="nav-title">{{ previewData.name }}</span>
        </div>
      </div>
      <div class="mobile-content">
        <div class="info-item">
          <span class="info-label">链接名称：</span>
          <span class="info-value">{{ previewData.name }}</span>
        </div>
        <div class="info-item">
          <span class="info-label">链接URL：</span>
          <span class="info-value url-text">{{ buildFullUrl(previewData) }}</span>
        </div>
        <div v-if="previewData.params" class="info-item">
          <span class="info-label">链接参数：</span>
          <pre class="params-json">{{ formatJson(previewData.params) }}</pre>
        </div>
        <div v-if="previewData.remark" class="info-item">
          <span class="info-label">备注：</span>
          <span class="info-value">{{ previewData.remark }}</span>
        </div>
        <div class="preview-actions">
          <el-button type="primary" @click="copyUrl">
            <Icon icon="ep:document-copy" /> 复制完整URL
          </el-button>
          <el-button @click="openInNewTab">
            <Icon icon="ep:refresh" /> 在新窗口打开
          </el-button>
        </div>
      </div>
    </div>
  </el-dialog>
</template>

<script lang="ts" setup>
import { DICT_TYPE } from '@/utils/dict'
import download from '@/utils/download'
import { WechatLinkApi, WechatLinkVO } from '@/api/fabaosi/wechatlink'
import WechatLinkForm from './WechatLinkForm.vue'
import { ElMessage, ElMessageBox } from 'element-plus'

defineOptions({ name: 'FabaosiWechatLink' })

const message = useMessage()
const { t } = useI18n()

const loading = ref(true)
const list = ref<WechatLinkVO[]>([])
const total = ref(0)
const queryFormRef = ref()
const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  name: '',
  url: '',
  status: undefined as number | undefined,
  createTime: [] as any[]
})

/** 查询列表 */
const getList = async () => {
  loading.value = true
  try {
    const data = await WechatLinkApi.getPage(queryParams)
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
  queryFormRef.value.resetFields()
  handleQuery()
}

/** 添加/修改操作 */
const formRef = ref()
const openForm = (type: string, id?: number) => {
  formRef.value.open(type, id)
}

/** 删除按钮操作 */
const handleDelete = async (id: number) => {
  try {
    await message.delConfirm()
    await WechatLinkApi.delete(id)
    message.success(t('common.delSuccess'))
    await getList()
  } catch {}
}

/** 批量删除 */
const checkedIds = ref<number[]>([])
const handleRowCheckboxChange = (rows: WechatLinkVO[]) => {
  checkedIds.value = rows.map((r) => r.id!).filter(Boolean)
}

const handleDeleteBatch = async () => {
  try {
    await message.delConfirm()
    await WechatLinkApi.deleteList(checkedIds.value)
    checkedIds.value = []
    message.success(t('common.delSuccess'))
    await getList()
  } catch {}
}

/** 导出按钮操作 */
const handleExport = async () => {
  try {
    await message.exportConfirm()
    const data = await WechatLinkApi.export(queryParams)
    download.excel(data, '公众号链接.xls')
  } catch {}
}

/** 预览链接 */
const previewVisible = ref(false)
const previewData = ref<WechatLinkVO>({} as WechatLinkVO)

const handlePreview = (row: WechatLinkVO) => {
  previewData.value = row
  previewVisible.value = true
}

/** 构建完整URL */
const buildFullUrl = (data: WechatLinkVO) => {
  const baseUrl = window.location.origin
  let fullUrl = baseUrl + data.url
  
  // 如果有参数，添加到URL后面
  if (data.params) {
    try {
      const params = JSON.parse(data.params)
      const queryString = Object.keys(params)
        .map(key => `${key}=${encodeURIComponent(params[key])}`)
        .join('&')
      if (queryString) {
        fullUrl += (data.url.includes('?') ? '&' : '?') + queryString
      }
    } catch (e) {
      console.error('参数解析失败', e)
    }
  }
  
  return fullUrl
}

/** 格式化JSON */
const formatJson = (jsonStr: string) => {
  try {
    return JSON.stringify(JSON.parse(jsonStr), null, 2)
  } catch {
    return jsonStr
  }
}

/** 复制URL */
const copyUrl = async () => {
  const fullUrl = buildFullUrl(previewData.value)
  try {
    await navigator.clipboard.writeText(fullUrl)
    ElMessage.success('复制成功')
  } catch {
    ElMessage.error('复制失败')
  }
}

/** 在新窗口打开 */
const openInNewTab = () => {
  const fullUrl = buildFullUrl(previewData.value)
  window.open(fullUrl, '_blank')
}

onMounted(() => {
  getList()
})
</script>

<style scoped lang="scss">
.mobile-preview-container {
  border: 2px solid #e4e7ed;
  border-radius: 12px;
  overflow: hidden;
  background: #f5f5f5;
  
  .mobile-header {
    background: #fff;
    border-bottom: 1px solid #e4e7ed;
    
    .mobile-status-bar {
      height: 20px;
      background: #f5f5f5;
    }
    
    .mobile-nav-bar {
      height: 44px;
      display: flex;
      align-items: center;
      justify-content: center;
      background: #fff;
      border-bottom: 1px solid #e4e7ed;
      
      .nav-title {
        font-size: 16px;
        font-weight: bold;
        color: #333;
      }
    }
  }
  
  .mobile-content {
    padding: 16px;
    background: #f5f5f5;
    min-height: 400px;
    
    .info-item {
      background: #fff;
      padding: 12px;
      margin-bottom: 12px;
      border-radius: 8px;
      
      .info-label {
        font-size: 14px;
        color: #666;
        font-weight: 500;
      }
      
      .info-value {
        font-size: 14px;
        color: #333;
        word-break: break-all;
        
        &.url-text {
          color: #409eff;
        }
      }
      
      .params-json {
        margin-top: 8px;
        padding: 8px;
        background: #f5f5f5;
        border-radius: 4px;
        font-size: 12px;
        color: #666;
        white-space: pre-wrap;
        word-break: break-all;
      }
    }
    
    .preview-actions {
      margin-top: 20px;
      display: flex;
      gap: 12px;
      
      .el-button {
        flex: 1;
      }
    }
  }
}
</style>
