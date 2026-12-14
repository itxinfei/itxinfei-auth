<template>
  <el-tabs v-model="activeName" @tab-click="handleClick">
    <el-tab-pane label="权限服务" name="first">
      <i-frame ref="authorityDruidRef" :src="authorityDruid" @refresh="authorityRefresh" />
    </el-tab-pane>
    <el-tab-pane label="文件服务" name="second">
      <i-frame ref="fileDruidRef" :src="fileDruid" @refresh="fileRefresh" />
    </el-tab-pane>
    <el-tab-pane label="消息服务" name="third">
      <i-frame ref="msgsDruidRef" :src="msgsDruid" @refresh="msgsRefresh" />
    </el-tab-pane>
  </el-tabs>
</template>
<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：Druid 监控页签（迁移自 Vue 2 Options API；NODE_ENV 改 import.meta.env.MODE）
 */
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElNotification } from 'element-plus'
import iFrame from '@/components/iFrame/index.vue'
import { druid } from '@/settings'

const { t } = useI18n()

const authorityDruidRef = ref<any>(null)
const fileDruidRef = ref<any>(null)
const msgsDruidRef = ref<any>(null)
const authorityDruid = ref('')
const fileDruid = ref('')
const msgsDruid = ref('')
const activeName = ref('first')

function authorityRefresh(u: string) {
  authorityDruid.value = u
}

function fileRefresh(u: string) {
  fileDruid.value = u
}

function msgsRefresh(u: string) {
  msgsDruid.value = u
}

function handleClick(tab: any, event: any) {
  console.log(tab, event)
}

function druidUrl(service: string) {
  if (druid[service]) {
    return druid[service][import.meta.env.MODE]
  } else {
    return service
  }
}

onMounted(() => {
  setTimeout(() => {
    ElNotification.info({
      title: t('common.tips'),
      message: t('tips.iframeGrant'),
      duration: 5000
    })
  }, 1000)

  authorityDruid.value = druidUrl('authority')
  authorityDruidRef.value.url = authorityDruid.value

  fileDruid.value = druidUrl('file')
  fileDruidRef.value.url = fileDruid.value

  msgsDruid.value = druidUrl('msgs')
  msgsDruidRef.value.url = msgsDruid.value
})
</script>
