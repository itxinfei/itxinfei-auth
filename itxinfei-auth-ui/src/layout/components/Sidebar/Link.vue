<template>
  <component :is="linkProps(to).is" v-bind="linkProps(to)">
    <slot />
  </component>
</template>

<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：菜单链接（外链转 myiframe，外链保持 router-link）
 */
import { isExternal } from '@/utils/my-validate'

const props = defineProps({
  to: {
    type: String,
    required: true
  }
})

function linkProps(url: string) {
  if (isExternal(url)) {
    return {
      is: 'router-link' as const,
      to: `/myiframe/iframe?urlPath&src=${url}`
    }
  }
  return { is: 'router-link' as const, to: url }
}
</script>
