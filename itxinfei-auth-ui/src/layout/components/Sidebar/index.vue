<template>
  <div :class="{ 'has-logo': showLogo }">
    <logo v-if="showLogo" :collapse="isCollapse" />
    <el-scrollbar wrap-class="scrollbar-wrapper">
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :background-color="variables.menuBg"
        :text-color="variables.menuText"
        :unique-opened="true"
        :active-text-color="variables.menuActiveText"
        :collapse-transition="true"
        mode="vertical"
      >
        <sidebar-item
          v-for="route in userRoutes"
          :key="route.path"
          :item="route"
          :base-path="route.path"
        />
      </el-menu>
    </el-scrollbar>
  </div>
</template>

<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：侧栏（路由来自账号 store 的动态路由）
 */
import { computed } from 'vue'
import Logo from './Logo.vue'
import SidebarItem from './SidebarItem.vue'
import variables from '@/styles/_variables.module.scss'
import { useSettingStore } from '@/store/modules/setting'
import { useUserStore } from '@/store/modules/account'
import { useRoute } from 'vue-router'

const route = useRoute()
const settingStore = useSettingStore()
const userStore = useUserStore()

const activeMenu = computed(() => {
  const { meta, path } = route
  if (meta && (meta as any).activeMenu) {
    return (meta as any).activeMenu
  }
  return path
})
const showLogo = computed(() => settingStore.sidebarLogo)
const isCollapse = computed(() => !settingStore.sidebar.opened)
const userRoutes = computed(() => userStore.routes)
</script>
