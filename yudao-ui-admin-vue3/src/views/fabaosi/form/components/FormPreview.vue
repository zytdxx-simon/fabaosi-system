<template>
  <el-form :model="model" :rules="rules" label-width="120px" ref="formRef">
    <el-row :gutter="16">
      <el-col v-for="f in fields" :key="f.fieldDefId" :span="f.colSpan ?? 24">
        <el-form-item :label="f.label" :prop="f.fieldCode" :required="f.required">
          <!-- INPUT -->
          <el-input
            v-if="f.widgetType === 'INPUT'"
            v-model="model[f.fieldCode]"
            :placeholder="f.placeholder"
            :maxlength="f.maxLength ?? undefined"
            :disabled="readonly"
          />
          <!-- TEXTAREA 多文本 -->
          <el-input
            v-else-if="f.widgetType === 'TEXTAREA'"
            v-model="model[f.fieldCode]"
            type="textarea"
            :placeholder="f.placeholder"
            :maxlength="f.maxLength ?? undefined"
            :rows="4"
            :disabled="readonly"
          />
          <!-- NUMBER -->
          <el-input-number
            v-else-if="f.widgetType === 'NUMBER'"
            v-model="model[f.fieldCode]"
            :min="f.minValue ?? undefined"
            :max="f.maxValue ?? undefined"
            :disabled="readonly"
            class="!w-100%"
          />
          <!-- DATE / DATETIME -->
          <el-date-picker
            v-else-if="f.widgetType === 'DATE'"
            v-model="model[f.fieldCode]"
            type="date"
            value-format="YYYY-MM-DD"
            :placeholder="f.placeholder || '请选择日期'"
            :disabled="readonly"
            class="!w-100%"
          />
          <el-date-picker
            v-else-if="f.widgetType === 'DATETIME'"
            v-model="model[f.fieldCode]"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            :placeholder="f.placeholder || '请选择时间'"
            :disabled="readonly"
            class="!w-100%"
          />
          <!-- SELECT -->
          <el-select
            v-else-if="f.widgetType === 'SELECT'"
            v-model="model[f.fieldCode]"
            :placeholder="f.placeholder || '请选择'"
            :disabled="readonly"
            class="!w-100%"
          >
            <el-option v-for="o in optionsOf(f)" :key="o.value" :label="o.label" :value="o.value" />
          </el-select>
          <!-- RADIO -->
          <el-radio-group
            v-else-if="f.widgetType === 'RADIO'"
            v-model="model[f.fieldCode]"
            :disabled="readonly"
          >
            <el-radio v-for="o in optionsOf(f)" :key="o.value" :value="o.value">{{ o.label }}</el-radio>
          </el-radio-group>
          <!-- CHECKBOX -->
          <el-checkbox-group
            v-else-if="f.widgetType === 'CHECKBOX'"
            v-model="model[f.fieldCode]"
            :disabled="readonly"
          >
            <el-checkbox v-for="o in optionsOf(f)" :key="o.value" :value="o.value">{{ o.label }}</el-checkbox>
          </el-checkbox-group>
          <!-- EDITOR -->
          <Editor
            v-else-if="f.widgetType === 'EDITOR'"
            v-model="model[f.fieldCode]"
            :editor-id="'fabaosi-form-' + f.fieldCode"
            height="240px"
            directory="fabaosi-form"
            :readonly="readonly"
          />
          <span v-else>{{ model[f.fieldCode] }}</span>
        </el-form-item>
      </el-col>
    </el-row>
  </el-form>
</template>

<script lang="ts" setup>
import { computed, reactive, watch } from 'vue'
import { Editor } from '@/components/Editor'
import { getStrDictOptions } from '@/utils/dict'
import type { FormDetailFieldVO } from '@/api/fabaosi/form'

const props = defineProps<{
  fields: FormDetailFieldVO[]
  modelValue?: Record<string, any>
  readonly?: boolean
}>()

const emit = defineEmits<{ (e: 'update:modelValue', v: Record<string, any>): void }>()

const formRef = ref()
const model = reactive<Record<string, any>>({})

watch(
  () => props.fields,
  (fs) => {
    if (!fs) return
    fs.forEach((f) => {
      if (model[f.fieldCode] === undefined) {
        if (f.widgetType === 'CHECKBOX') {
          model[f.fieldCode] = parseDefaultArray(f.defaultValue)
        } else if (f.defaultValue !== undefined && f.defaultValue !== null && f.defaultValue !== '') {
          model[f.fieldCode] = f.defaultValue
        } else {
          model[f.fieldCode] = undefined
        }
      }
    })
  },
  { immediate: true }
)

watch(
  () => props.modelValue,
  (v) => {
    if (v) Object.assign(model, v)
  },
  { immediate: true, deep: true }
)

watch(model, (v) => emit('update:modelValue', { ...v }), { deep: true })

const rules = computed(() => {
  const r: Record<string, any[]> = {}
  for (const f of props.fields) {
    if (f.required) {
      r[f.fieldCode] = [{ required: true, message: f.label + '不能为空', trigger: f.widgetType === 'EDITOR' ? 'blur' : 'change' }]
    }
  }
  return r
})

const optionsOf = (f: FormDetailFieldVO): { label: string; value: string }[] => {
  if (f.optionSource === 'DICT' && f.optionDictType) {
    return getStrDictOptions(f.optionDictType as any) as any
  }
  if (f.optionSource === 'MANUAL' && f.optionItems) {
    try { return JSON.parse(f.optionItems) } catch { return [] }
  }
  return []
}

const parseDefaultArray = (s?: string): string[] => {
  if (!s) return []
  try { const arr = JSON.parse(s); return Array.isArray(arr) ? arr : [] } catch { return [] }
}

const validate = async (): Promise<boolean> => {
  if (!formRef.value) return true
  return await formRef.value.validate().then(() => true).catch(() => false)
}

defineExpose({ validate, model })
</script>
