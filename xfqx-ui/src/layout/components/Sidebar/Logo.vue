<template>
  <div class="sidebar-logo-container" :class="{ collapse }">
    <transition name="sidebarLogoFade">
      <router-link v-if="collapse" key="collapse" class="sidebar-logo-link" to="/">
        <img v-if="logo" :src="logo" class="sidebar-logo" />
        <h1 v-else class="sidebar-title">{{ title }}</h1>
      </router-link>
      <router-link v-else key="expand" class="sidebar-logo-link" to="/">
        <img v-if="logo" class="sidebar-logo" :src="logo" />
        <h1 class="sidebar-title">{{ systemTitle }}</h1>
      </router-link>
    </transition>
  </div>
</template>

<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/xfqx
 * 描述：侧栏 Logo
 */
import { computed } from 'vue'

const props = defineProps({
  collapse: {
    type: Boolean,
    required: true
  }
})

// 原 image require 在 Vite 下改用 import.meta.glob 静态导入
const logoModules = import.meta.glob('@/assets/brand/*.png')
const logo = computed(() => {
  const file = Object.keys(logoModules).find((f) => f.endsWith('/full-white-transparent.png'))
  return file ? (logoModules[file] as any) : ''
})

const title = ''
const systemTitle = '微服务权限管理平台'
</script>

<style lang="scss" scoped>
.sidebarLogoFade-enter-active {
  transition: opacity 1.5s;
}

.sidebarLogoFade-enter,
.sidebarLogoFade-leave-to {
  opacity: 0;
}

.sidebar-logo-container {
  position: relative;
  width: 100%;
  height: 54px;
  line-height: 54px;
  background-image: linear-gradient(to right, #d72228, #ed9247);
  text-align: center;
  overflow: hidden;

  .sidebar-logo-link {
    height: 100%;
    width: 100%;

    .sidebar-logo {
      height: 26px;
      width: auto;
      object-fit: contain;
      margin-right: 12px;
      display: inline-block;
      vertical-align: middle;
      margin-bottom: -2px;
    }

    .sidebar-title {
      display: inline-block;
      margin: 0;
      color: #fff;
      font-weight: 500;
      line-height: 50px;
      font-size: 19px;
      vertical-align: middle;

      span {
        font-size: 12px;
        letter-spacing: 1px;
      }
    }
  }

  &.collapse {
    .sidebar-logo {
      margin-right: 0;
    }
  }
}
</style>
