<template>
  <div ref="rightPanel" :class="{ show: settingBarOpened }" class="rightPanel-container">
    <div class="rightPanel-background" />
    <div class="rightPanel">
      <div class="rightPanel-items">
        <slot />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：右侧设置抽屉容器（迁移自 Vue 2 RightPanel；挂 body 的做法保留）
 */
import { computed, onMounted, onBeforeUnmount, ref } from 'vue'
import { useSettingStore } from '@/store/modules/setting'

const rightPanel = ref<HTMLElement>()
const settingStore = useSettingStore()

const settingBarOpened = computed(() => settingStore.settingBarOpened)

function closeSidebar(evt: MouseEvent) {
  const parent = (evt.target as HTMLElement).closest('.rightPanel')
  if (!parent) {
    settingStore.openSettingBar(false)
    window.removeEventListener('click', closeSidebar)
  }
}

function insertToBody() {
  const elx = rightPanel.value
  const body = document.querySelector('body')
  if (elx && body) {
    body.insertBefore(elx, body.firstChild)
  }
}

onMounted(() => {
  insertToBody()
  window.addEventListener('click', closeSidebar)
})

onBeforeUnmount(() => {
  window.removeEventListener('click', closeSidebar)
  const elx = rightPanel.value
  if (elx && elx.parentNode) {
    elx.parentNode.removeChild(elx)
  }
})
</script>
