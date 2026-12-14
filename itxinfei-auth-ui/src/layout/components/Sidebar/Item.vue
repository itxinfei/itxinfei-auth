<template>
  <span>
    <i v-if="icon" :class="icon" />
    <span v-if="title">{{ title }}</span>
  </span>
</template>

<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：菜单项渲染（vue2 functional JSX 迁 template；slot=title 语义在 Vue 3 由父级 class 接管）
 */
defineProps({
  icon: {
    type: String,
    default: ''
  },
  title: {
    type: String,
    default: ''
  }
})
</script>
