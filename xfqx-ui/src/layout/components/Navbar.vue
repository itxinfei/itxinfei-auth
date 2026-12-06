<template>
  <div class="navbar">
    <hamburger
      id="hamburger-container"
      :is-active="sidebar.opened"
      class="hamburger-container"
      @toggle-click="toggleSideBar"
    />

    <breadcrumb id="breadcrumb-container" class="breadcrumb-container" />

    <div class="right-menu">
      <template v-if="device !== 'mobile'">
        <search id="header-search" class="right-menu-item" />
      </template>

      <el-dropdown class="avatar-container right-menu-item hover-effect" trigger="click">
        <div class="avatar-wrapper">
          <el-avatar fit="fill" :src="avatar">
            <el-avatar>{{ name.charAt(0) }}</el-avatar>
          </el-avatar>
          <span class="user-name">{{ name }}</span>
        </div>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item>
              <router-link to="/profile/index">{{ $t('navbar.profile') }}</router-link>
            </el-dropdown-item>
            <el-dropdown-item>
              <span @click="setting">{{ $t('navbar.setting') }}</span>
            </el-dropdown-item>
            <el-dropdown-item divided>
              <span @click="deleteCache">{{ $t('navbar.deleteCache') }}</span>
            </el-dropdown-item>
            <el-dropdown-item divided>
              <span @click="logout">{{ $t('navbar.logOut') }}</span>
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </div>
</template>

<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/xfqx
 * 描述：顶部导航（迁移自 Vue 2 Navbar；头像 require 改 import.meta.glob）
 */
import { computed } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessageBox } from 'element-plus'
import Breadcrumb from '@/components/Breadcrumb/index.vue'
import Hamburger from '@/components/Hamburger/index.vue'
import Search from '@/components/HeaderSearch/index.vue'
import db from '@/utils/localstorage'
import { useUserStore } from '@/store/modules/account'
import { useSettingStore } from '@/store/modules/setting'

const userStore = useUserStore()
const settingStore = useSettingStore()

const avatarModules = import.meta.glob('@/assets/avatar/*')

const sidebar = computed(() => settingStore.sidebar)
const device = computed(() => settingStore.device)

const user = computed(() => userStore.user || {})
const name = computed(() => user.value.name || '')
const avatar = computed(() => {
  const avatarVal = user.value.avatar
  if (!avatarVal) {
    const file = Object.keys(avatarModules).find((f) => f.endsWith('/default.jpg'))
    return file ? (avatarModules[file] as any) : ''
  }
  if (avatarVal.startsWith('http://') || avatarVal.startsWith('https://')) {
    return avatarVal
  }
  const file = Object.keys(avatarModules).find((f) => f.endsWith(`/${avatarVal}`))
  return file ? (avatarModules[file] as any) : ''
})

function toggleSideBar() {
  settingStore.toggleSidebar()
}

function setting() {
  settingStore.openSettingBar(true)
}

function logout() {
  clean()
}

function clean() {
  db.clear()
  location.reload()
}

function deleteCache() {
  ElMessageBox.confirm(
    t('tips.confirmDeleteCache'),
    t('common.tips'),
    {
      confirmButtonText: t('common.confirm'),
      cancelButtonText: t('common.cancel'),
      type: 'warning'
    }
  ).then(() => {
    db.remove('USER_ROUTER')
    db.remove('PERMISSIONS')
    location.reload()
  }).catch(() => {
    // do nothing
  })
}

const { t } = useI18n()
</script>
