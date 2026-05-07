<template>
  <ContentWrap>
    <!-- 顶部：表单元数据 + 操作按钮 -->
    <el-form ref="metaFormRef" :model="meta" :rules="metaRules" label-width="100px" inline>
      <el-form-item label="表单名称" prop="name">
        <el-input v-model="meta.name" placeholder="如 法会活动报名" class="!w-260px" />
      </el-form-item>
      <!-- 表单类型暂时隐藏 -->
      <!-- <el-form-item label="表单类型" prop="formType">
        <el-select v-model="meta.formType" placeholder="选择类型" clearable class="!w-180px">
          <el-option v-for="d in formTypeOptions" :key="d.value" :label="d.label" :value="d.value" />
        </el-select>
      </el-form-item> -->
      <el-form-item label="状态" prop="status">
        <el-radio-group v-model="meta.status">
          <el-radio :value="0">启用</el-radio>
          <el-radio :value="1">停用</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="备注" prop="remark">
        <el-input v-model="meta.remark" class="!w-300px" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :loading="saving" @click="onSave">
          <Icon icon="ep:check" /> 保存
        </el-button>
        <el-button @click="previewVisible = true">
          <Icon icon="ep:view" /> 预览
        </el-button>
        <el-button @click="goBack">
          <Icon icon="ep:close" /> 关闭
        </el-button>
      </el-form-item>
    </el-form>

    <div class="designer-body">
      <FieldPalette :fields="palette" :loading="paletteLoading" @add="addField" @refresh="loadPalette" />
      <DesignCanvas v-model:items="canvasItems" v-model:selectedIndex="selectedIndex" />
      <FieldSettings v-model:item="currentItem" />
    </div>
  </ContentWrap>

  <Dialog v-model="previewVisible" title="表单预览" width="800px">
    <FormPreview :fields="canvasItems" :readonly="false" />
  </Dialog>
</template>

<script lang="ts" setup>
import { useRoute, useRouter } from 'vue-router'
import { FormApi, FormSaveVO, FormDetailFieldVO } from '@/api/fabaosi/form'
import { FormFieldDefApi, FormFieldDefVO } from '@/api/fabaosi/form-field'
import { DICT_TYPE, getStrDictOptions } from '@/utils/dict'
import FieldPalette from './components/FieldPalette.vue'
import DesignCanvas from './components/DesignCanvas.vue'
import FieldSettings from './components/FieldSettings.vue'
import FormPreview from './components/FormPreview.vue'

defineOptions({ name: 'FabaosiFormDesigner' })

const route = useRoute()
const router = useRouter()
const message = useMessage()

const formTypeOptions = getStrDictOptions(DICT_TYPE.FABAOSI_FORM_TYPE)

const meta = reactive({
  id: undefined as number | undefined,
  name: '',
  formType: '',
  remark: '',
  status: 0
})
const metaRules = {
  name: [{ required: true, message: '表单名称不能为空', trigger: 'blur' }]
}
const metaFormRef = ref()

const palette = ref<FormFieldDefVO[]>([])
const paletteLoading = ref(false)

// 画布上的字段（合并字段定义+表单局部配置）
type CanvasItem = FormDetailFieldVO
const canvasItems = ref<CanvasItem[]>([])
const selectedIndex = ref<number>(-1)
const currentItem = computed<CanvasItem | null>({
  get: () => (selectedIndex.value >= 0 ? canvasItems.value[selectedIndex.value] : null),
  set: (v) => {
    if (selectedIndex.value >= 0 && v) {
      canvasItems.value[selectedIndex.value] = v as CanvasItem
    }
  }
})

const saving = ref(false)
const previewVisible = ref(false)

const loadPalette = async () => {
  paletteLoading.value = true
  try {
    palette.value = await FormFieldDefApi.listEnabled()
  } finally {
    paletteLoading.value = false
  }
}

const addField = (def: FormFieldDefVO) => {
  // 不阻止重复加入：同字段在不同位置可能有不同 override
  canvasItems.value.push({
    id: 0,
    fieldDefId: def.id!,
    fieldCode: def.fieldCode,
    label: def.label,
    widgetType: def.widgetType,
    dataType: def.dataType ?? 'STRING',
    optionSource: def.optionSource,
    optionDictType: def.optionDictType,
    optionItems: def.optionItems,
    placeholder: def.placeholder,
    defaultValue: def.defaultValue,
    maxLength: def.maxLength,
    minValue: def.minValue,
    maxValue: def.maxValue,
    required: false,
    colSpan: 12,
    sort: canvasItems.value.length,
    uniqueKey: `field_${Date.now()}_${Math.random().toString(36).slice(2, 9)}`
  })
  selectedIndex.value = canvasItems.value.length - 1
}

const loadDetail = async () => {
  const id = Number(route.params.id ?? 0)
  if (!id) return
  const detail = await FormApi.detail(id)
  meta.id = detail.id
  meta.name = detail.name
  meta.formType = detail.formType ?? ''
  meta.remark = detail.remark ?? ''
  meta.status = detail.status
  canvasItems.value = (detail.fields ?? []).map((f, idx) => ({
    ...f,
    uniqueKey: f.uniqueKey || `field_loaded_${idx}_${Date.now()}_${Math.random().toString(36).slice(2, 9)}`
  }))
}

const onSave = async () => {
  await metaFormRef.value.validate()
  if (canvasItems.value.length === 0) {
    message.warning('请至少添加一个字段')
    return
  }
  saving.value = true
  try {
    const data: FormSaveVO = {
      id: meta.id,
      name: meta.name,
      // formType: meta.formType,  // 不提交表单类型
      remark: meta.remark,
      status: meta.status,
      fields: canvasItems.value.map((it, idx) => ({
        fieldDefId: it.fieldDefId,
        labelOverride: it.label,
        required: !!it.required,
        colSpan: it.colSpan ?? 24,
        sort: idx,
        defaultValueOverride: it.defaultValue
      }))
    }
    if (meta.id) {
      await FormApi.update(data)
      message.success('已保存')
    } else {
      const newId = await FormApi.create(data)
      meta.id = newId as unknown as number
      message.success('已创建')
    }
    goBack()
  } finally {
    saving.value = false
  }
}

const goBack = () => router.push({ name: 'FabaosiForm' })

onMounted(async () => {
  await loadPalette()
  await loadDetail()
})
</script>

<style scoped>
.designer-body {
  display: grid;
  grid-template-columns: 240px 1fr 320px;
  gap: 12px;
  margin-top: 12px;
  min-height: 520px;
}
</style>
