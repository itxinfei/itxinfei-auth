<template>
  <i-frame :src="swagger_ui" @refresh="refresh" />
</template>

<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：Swagger 接口文档页（迁移自 Vue 2 iFrame 包装页）
 */
import { ref } from 'vue'
import iFrame from '@/components/iFrame/index.vue'
import { swaggerUrl } from '@/settings'

const swagger_ui = ref(swaggerUrl)

function refresh(u: string) {
  swagger_ui.value = u
}
</script>
