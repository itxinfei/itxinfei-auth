<template>
  <el-select ref="dragSelect" v-model="selectVal" v-bind="$attrs" class="drag-select" multiple>
    <slot />
  </el-select>
</template>

<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：可拖拽排序的多选下拉（迁移自 Vue 2 DragSelect；Vue 3 合并 $listeners 进 $attrs，input 事件改 modelValue）
 */
import { computed, onMounted, ref } from 'vue'
import Sortable from 'sortablejs'

const props = defineProps<{ modelValue: string[] }>()
const emit = defineEmits<{ (e: 'update:modelValue', val: string[]): void }>()

const dragSelect = ref<any>(null)

const selectVal = computed<string[]>({
  get: () => [...props.modelValue],
  set: (val) => emit('update:modelValue', [...val])
})

let sortable: any = null

onMounted(() => {
  setSort()
})

function setSort() {
  const el = dragSelect.value?.$el.querySelectorAll('.el-select__tags > span')[0]
  if (!el) return
  sortable = Sortable.create(el, {
    ghostClass: 'sortable-ghost', // Class name for the drop placeholder,
    setData: function(dataTransfer) {
      dataTransfer.setData('Text', '')
      // to avoid Firefox bug
      // Detail see : https://github.com/RubaXa/Sortable/issues/1012
    },
    onEnd: (evt: any) => {
      const next = [...props.modelValue]
      const targetRow = next.splice(evt.oldIndex, 1)[0]
      next.splice(evt.newIndex, 0, targetRow)
      emit('update:modelValue', next)
    }
  })
}
</script>

<style scoped>
.drag-select :deep(.sortable-ghost) {
  opacity: 0.8;
  color: var(--text-inverse);
  background: var(--brand);
}

.drag-select :deep(.el-tag) {
  cursor: pointer;
}
</style>
