<template>
  <svg v-if="inner" class="svg-icon" aria-hidden="true" v-html="inner" />
</template>

<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：SVG 图标组件（vue-element-admin svg-sprite-loader 迁 import.meta.glob 内联方案；模板用法 <svg-icon :icon-class="x" /> 不变）
 */
import { computed } from 'vue'

const props = defineProps({
  iconClass: {
    type: String,
    required: true
  },
  className: {
    type: String,
    default: ''
  }
})

// 构建期内联全部 svg 源文件内容（替代 vue-cli svg-sprite-loader，Vite 直接支持）
const iconModules = import.meta.glob('/src/icons/svg/*.svg', {
  query: '?raw',
  import: 'default'
}) as unknown as Record<string, string>

const inner = computed(() => {
  const file = Object.keys(iconModules).find((f) => f.endsWith(`/${props.iconClass}.svg`))
  return file ? iconModules[file] : ''
})
</script>

<style scoped>
.svg-icon {
  width: 1em;
  height: 1em;
  vertical-align: -0.15em;
  fill: currentColor;
  overflow: hidden;
}
.svg-icon-class {
  width: 1em;
  height: 1em;
}
</style>
