<template>
  <div class="palette">
    <div class="title">
      <span>字段池</span>
      <el-tooltip content="添加新字段" placement="top">
        <el-button 
          type="primary" 
          link 
          size="small" 
          @click="handleAddField"
          class="add-field-btn"
        >
          <Icon icon="ep:plus" class="mr-4px" />
        </el-button>
      </el-tooltip>
    </div>
    <div v-loading="loading" class="palette-list">
      <div v-for="f in fields" :key="f.id" class="palette-item" :title="f.fieldCode + ' (' + f.widgetType + ')'">
        <Icon :icon="iconOf(f.widgetType)" class="mr-6px" />
        <span class="flex-1 truncate">{{ f.label }}</span>
        <el-button link type="primary" size="small" @click="emit('add', f)">+ 添加</el-button>
      </div>
      <div v-if="!loading && fields.length === 0" class="empty">
        暂无可用字段，请点击上方 + 号创建。
      </div>
    </div>
  </div>

  <!-- 基础字段编辑弹窗 -->
  <FormFieldDefForm ref="fieldFormRef" @success="onFieldFormSuccess" />
</template>

<script lang="ts" setup>
import { FormFieldDefVO } from '@/api/fabaosi/form-field'
import FormFieldDefForm from '@/views/fabaosi/form-field/FormFieldDefForm.vue'

defineProps<{
  fields: FormFieldDefVO[]
  loading?: boolean
}>()

const emit = defineEmits<{ (e: 'add', def: FormFieldDefVO): void; (e: 'refresh'): void }>()

const fieldFormRef = ref<InstanceType<typeof FormFieldDefForm>>()

// 打开添加字段弹窗
const handleAddField = () => {
  fieldFormRef.value?.open('create')
}

// 字段保存成功后的回调
const onFieldFormSuccess = () => {
  // 通知父组件刷新字段池
  emit('refresh')
}

const iconOf = (w: string) => {
  switch (w) {
    case 'INPUT': return 'ep:edit'
    case 'TEXTAREA': return 'ep:document'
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
.title { 
  font-weight: bold; 
  padding: 4px 6px; 
  border-bottom: 1px solid #ebeef5; 
  margin-bottom: 6px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.add-field-btn {
  padding: 4px;
}
.add-field-btn:hover {
  transform: scale(1.1);
}
.palette-list { display: flex; flex-direction: column; gap: 6px; }
.palette-item {
  display: flex; align-items: center; padding: 6px 8px; background: #fff;
  border: 1px solid #ebeef5; border-radius: 4px; cursor: grab;
}
.palette-item:hover { border-color: #409eff; }
.empty { color: #999; padding: 12px; text-align: center; font-size: 12px; }
</style>
