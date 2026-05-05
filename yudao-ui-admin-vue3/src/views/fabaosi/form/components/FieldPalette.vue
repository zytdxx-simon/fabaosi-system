<template>
  <div class="palette">
    <div class="title">字段池</div>
    <div v-loading="loading" class="palette-list">
      <div v-for="f in fields" :key="f.id" class="palette-item" :title="f.fieldCode + ' (' + f.widgetType + ')'">
        <Icon :icon="iconOf(f.widgetType)" class="mr-6px" />
        <span class="flex-1 truncate">{{ f.label }}</span>
        <el-button link type="primary" size="small" @click="emit('add', f)">+ 添加</el-button>
      </div>
      <div v-if="!loading && fields.length === 0" class="empty">
        暂无可用字段，请先到“基础字段管理”创建。
      </div>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { FormFieldDefVO } from '@/api/fabaosi/form-field'

defineProps<{
  fields: FormFieldDefVO[]
  loading?: boolean
}>()

const emit = defineEmits<{ (e: 'add', def: FormFieldDefVO): void }>()

const iconOf = (w: string) => {
  switch (w) {
    case 'NUMBER': return 'ep:scale-to-original'
    case 'DATE':
    case 'DATETIME': return 'ep:calendar'
    case 'SELECT': return 'ep:caret-bottom'
    case 'RADIO': return 'ep:circle-check'
    case 'CHECKBOX': return 'ep:check'
    case 'EDITOR': return 'ep:edit-pen'
    default: return 'ep:edit'
  }
}
</script>

<style scoped>
.palette { background: #fafafa; border: 1px solid #ebeef5; border-radius: 4px; padding: 8px; }
.title { font-weight: bold; padding: 4px 6px; border-bottom: 1px solid #ebeef5; margin-bottom: 6px; }
.palette-list { display: flex; flex-direction: column; gap: 6px; }
.palette-item {
  display: flex; align-items: center; padding: 6px 8px; background: #fff;
  border: 1px solid #ebeef5; border-radius: 4px; cursor: grab;
}
.palette-item:hover { border-color: #409eff; }
.empty { color: #999; padding: 12px; text-align: center; font-size: 12px; }
</style>
