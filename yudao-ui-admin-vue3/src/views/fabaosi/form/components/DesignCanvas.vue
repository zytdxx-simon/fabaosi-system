<template>
  <div class="canvas">
    <div class="title">选中的字段（拖拽排序，点击修改属性）</div>
    <div v-if="items.length === 0" class="empty">从左侧字段池点击"+ 添加"加入字段</div>
    <draggable v-else
               :list="localItems"
               item-key="uniqueKey"
               class="row-grid"
               @end="onSortEnd">
      <template #item="{ element, index }">
        <div class="cell" :style="{ gridColumn: 'span ' + (element.colSpan ?? 12) }"
             :class="{ active: index === selectedIndex }"
             @click="selectIndex(index)">
          <div class="cell-head">
            <Icon icon="ep:rank" class="drag-handle" />
            <span class="label">
              {{ element.label }}
              <span v-if="element.required" class="req">*</span>
            </span>
            <span class="code">{{ element.fieldCode }}</span>
            <el-button link type="danger" size="small" @click.stop="remove(index)">
              <Icon icon="ep:delete" />
            </el-button>
          </div>
          <div class="cell-body">
            <div class="placeholder">{{ widgetLabel(element.widgetType) }}</div>
          </div>
        </div>
      </template>
    </draggable>
  </div>
</template>

<script lang="ts" setup>
import draggable from 'vuedraggable'
import type { FormDetailFieldVO } from '@/api/fabaosi/form'

const props = defineProps<{
  items: FormDetailFieldVO[]
  selectedIndex: number
}>()

const emit = defineEmits<{
  (e: 'update:items', v: FormDetailFieldVO[]): void
  (e: 'update:selectedIndex', v: number): void
}>()

// 使用本地副本避免直接修改 props
const localItems = computed({
  get: () => props.items,
  set: (val: FormDetailFieldVO[]) => {
    emit('update:items', val)
  }
})

const widgetLabel = (w: string) => {
  switch (w) {
    case 'INPUT': return '〔文本框〕'
    case 'TEXTAREA': return '〔多文本〕'
    case 'NUMBER': return '〔数字框〕'
    case 'DATE': return '〔日期〕'
    case 'DATETIME': return '〔日期时间〕'
    case 'SELECT': return '〔下拉〕'
    case 'RADIO': return '〔单选〕'
    case 'CHECKBOX': return '〔多选〕'
    case 'EDITOR': return '〔富文本〕'
    default: return w
  }
}
const selectIndex = (i: number) => emit('update:selectedIndex', i)
const remove = (i: number) => {
  const next = [...props.items]
  next.splice(i, 1)
  emit('update:items', next)
  emit('update:selectedIndex', -1)
}
const onSortEnd = () => {
  // 拖拽结束后，确保触发更新以同步父组件
  emit('update:items', [...props.items])
}
</script>

<style scoped>
.canvas { background: #fff; border: 1px solid #ebeef5; border-radius: 4px; padding: 8px; }
.title { font-weight: bold; padding: 4px 6px; border-bottom: 1px solid #ebeef5; margin-bottom: 6px; }
.empty { color: #999; padding: 24px; text-align: center; }
.row-grid { display: grid; grid-template-columns: repeat(24, 1fr); gap: 8px; }
.cell {
  border: 1px dashed #d9d9d9; border-radius: 4px; padding: 6px;
  background: #fafafa; min-height: 64px; cursor: grab;
}
.cell:hover {
  border-color: #409eff;
  background: #ecf5ff;
}
.cell.active { border-color: #409eff; background: #ecf5ff; }
.cell-head { display: flex; align-items: center; gap: 6px; font-size: 12px; }
.drag-handle { cursor: grab; }
.label { font-weight: 600; }
.req { color: #f56c6c; margin-left: 2px; }
.code { color: #999; margin-left: auto; margin-right: 6px; }
.cell-body .placeholder { color: #999; padding: 4px 0; font-size: 12px; }
</style>
