<template>
  <ContentWrap>
    <div v-loading="loading">
      <h2 class="form-title">{{ detail?.name ?? '加载中…' }}</h2>
      <p v-if="detail?.remark" class="form-remark">{{ detail.remark }}</p>
      <FormPreview v-if="detail" ref="previewRef" :fields="detail.fields" v-model="model" />
      <div class="actions">
        <el-button type="primary" :loading="submitting" @click="onSubmit">提交</el-button>
        <el-button @click="goBack">返回</el-button>
      </div>
    </div>
  </ContentWrap>
</template>

<script lang="ts" setup>
import { useRoute, useRouter } from 'vue-router'
import { FormApi, FormDetailVO } from '@/api/fabaosi/form'
import { FormSubmissionApi } from '@/api/fabaosi/form-submission'
import FormPreview from './components/FormPreview.vue'

defineOptions({ name: 'FabaosiFormFill' })

const route = useRoute()
const router = useRouter()
const message = useMessage()

const loading = ref(true)
const submitting = ref(false)
const detail = ref<FormDetailVO | null>(null)
const model = ref<Record<string, any>>({})
const previewRef = ref()

const formatValue = (raw: any, widget: string): string | undefined => {
  if (raw === undefined || raw === null || raw === '') return undefined
  if (widget === 'CHECKBOX') {
    return JSON.stringify(Array.isArray(raw) ? raw : [raw])
  }
  if (raw instanceof Date) return raw.toISOString()
  return String(raw)
}

const onSubmit = async () => {
  if (!detail.value) return
  const ok = await previewRef.value.validate()
  if (!ok) return
  submitting.value = true
  try {
    const values = detail.value.fields.map((f) => ({
      fieldCode: f.fieldCode,
      value: formatValue(model.value[f.fieldCode], f.widgetType)
    })).filter((v) => v.value !== undefined)
    await FormSubmissionApi.submit({
      formId: detail.value.id!,
      values
    })
    message.success('提交成功')
    goBack()
  } finally {
    submitting.value = false
  }
}

const goBack = () => router.push({ name: 'FabaosiForm' })

onMounted(async () => {
  const id = Number(route.params.id ?? 0)
  if (!id) { goBack(); return }
  loading.value = true
  try {
    detail.value = await FormApi.detail(id)
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.form-title { font-size: 22px; margin-bottom: 4px; }
.form-remark { color: #666; margin-bottom: 16px; }
.actions { margin-top: 16px; display: flex; gap: 8px; justify-content: center; }
</style>
