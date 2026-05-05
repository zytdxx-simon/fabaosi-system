<template>
  <div class="settings">
    <div class="title">字段属性</div>
    <div v-if="!item" class="empty">请在画布选择一个字段</div>
    <el-form v-else label-width="84px" size="small">
      <el-form-item label="标签">
        <el-input v-model="local.label" @blur="updateField('label', local.label)" />
      </el-form-item>
      <el-form-item label="占位提示">
        <el-input v-model="local.placeholder" @blur="updateField('placeholder', local.placeholder)" />
      </el-form-item>
      <el-form-item label="默认值">
        <el-input v-model="local.defaultValue" @blur="updateField('defaultValue', local.defaultValue)" />
      </el-form-item>
      <el-form-item label="必填">
        <el-switch v-model="local.required" @change="updateField('required', local.required)" />
      </el-form-item>
      <el-form-item label="列宽">
        <el-radio-group v-model="local.colSpan" @change="updateField('colSpan', local.colSpan)">
          <el-radio :value="12">半行 (一行两个)</el-radio>
          <el-radio :value="24">整行</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-divider />
      <el-form-item label="字段编码">
        <el-tag>{{ local.fieldCode }}</el-tag>
      </el-form-item>
      <el-form-item label="控件">
        <el-tag type="info">{{ local.widgetType }}</el-tag>
      </el-form-item>
    </el-form>
  </div>
</template>

<script lang="ts" setup>
import { watch, reactive } from 'vue'
import type { FormDetailFieldVO } from '@/api/fabaosi/form'

const props = defineProps<{ item: FormDetailFieldVO | null }>()
const emit = defineEmits<{ (e: 'update:item', v: FormDetailFieldVO | null): void }>()

const local = reactive<any>({})

watch(
  () => props.item,
  (v) => {
    Object.keys(local).forEach((k) => delete local[k])
    if (v) Object.assign(local, v)
  },
  { immediate: true, deep: false }
)

// 使用 blur 事件或其他用户交互事件来触发更新，而不是深度 watch
const updateField = (field: string, value: any) => {
  if (props.item) {
    emit('update:item', {
      ...props.item,
      [field]: value
    })
  }
}
</script>

<style scoped>
.settings { background: #fafafa; border: 1px solid #ebeef5; border-radius: 4px; padding: 8px; }
.title { font-weight: bold; padding: 4px 6px; border-bottom: 1px solid #ebeef5; margin-bottom: 8px; }
.empty { color: #999; padding: 24px; text-align: center; }
</style>
