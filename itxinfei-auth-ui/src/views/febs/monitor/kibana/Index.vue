<template>
  <i-frame :src="kibana" @refresh="refresh" />
</template>

<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：Kibana 监控页（迁移自 Vue 2 iFrame 包装页）
 */
import { ref } from 'vue'
import iFrame from '@/components/iFrame/index.vue'
import { kibanaUrl } from '@/settings'

const kibana = ref(kibanaUrl)

function refresh(u: string) {
  kibana.value = u
}
</script>
