<template>
  <i-frame :src="springBootAdmin" @refresh="refresh" />
</template>

<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：Spring Boot Admin 监控页（迁移自 Vue 2 iFrame 包装页）
 */
import { onMounted, ref } from 'vue'
import { ElNotification } from 'element-plus'
import iFrame from '@/components/iFrame/index.vue'
import { springBootAdminUrl } from '@/settings'
import { useI18n } from 'vue-i18n'

const { t } = useI18n()

const springBootAdmin = ref(springBootAdminUrl)

onMounted(() => {
  setTimeout(() => {
    ElNotification.info({
      title: t('common.tips'),
      message: t('tips.iframeGrant'),
      duration: 5000
    })
  }, 1000)
})

function refresh(u: string) {
  springBootAdmin.value = u
}
</script>
