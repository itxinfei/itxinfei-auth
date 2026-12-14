<template>
  <div :class="classObj" class="app-wrapper">
    <div v-if="device === 'mobile' && sidebarState.opened" class="drawer-bg" @click="handleClickOutside" />
    <sidebar class="sidebar-container" />
    <div :class="{ hasTagsView: multipage }" class="main-container">
      <div :class="{ 'fixed-header': fixHeader }">
        <navbar />
      </div>
      <app-main />
      <right-panel v-if="settingBarOpened">
        <settings />
      </right-panel>
    </div>
  </div>
</template>

<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：主布局（vuex setting 迁 Pinia useSettingStore）
 */
import { computed } from 'vue'
import RightPanel from '@/components/RightPanel/index.vue'
import { AppMain, Navbar, Settings, Sidebar } from './components/index'
import { useSettingStore } from '@/store/modules/setting'
import { useResizeHandler } from './mixin/ResizeHandler'

useResizeHandler()

const settingStore = useSettingStore()

// 注意：不能叫 sidebar —— 模板里的 <sidebar> 会被解析成这个同名绑定，组件就渲染不出来
const sidebarState = computed(() => settingStore.sidebar)
const device = computed(() => settingStore.device)
const settingBarOpened = computed(() => settingStore.settingBarOpened)
const multipage = computed(() => settingStore.multipage)
const fixHeader = computed(() => settingStore.fixHeader)

const classObj = computed(() => ({
  hideSidebar: !sidebarState.value.opened,
  openSidebar: sidebarState.value.opened,
  withoutAnimation: sidebarState.value.withoutAnimation,
  mobile: device.value === 'mobile'
}))

function handleClickOutside() {
  settingStore.closeSidebar(false)
}
</script>

<style lang="scss" scoped>
@use '@/styles/_mixins.scss' as *;
@use '@/styles/_variables.module.scss' as *;

.app-wrapper {
  @include clearfix;
  position: relative;
  height: 100%;
  width: 100%;

  &.mobile.openSidebar {
    position: fixed;
    top: 0;
  }
}

.drawer-bg {
  background: #000;
  opacity: 0.3;
  width: 100%;
  top: 0;
  height: 100%;
  position: absolute;
  z-index: 999;
}

.fixed-header {
  position: fixed;
  top: 0;
  right: 0;
  z-index: 9;
  width: calc(100% - #{$sideBarWidth});
  transition: width 0.28s;
}

.hideSidebar .fixed-header {
  width: calc(100% - 54px);
}

.mobile .fixed-header {
  width: 100%;
}
</style>
