<template>
  <div v-if="!isHidden(item)" class="menu-wrapper">
    <template
      v-if="hasOneShowingChild(item.children, item) && (!onlyOneChild.children || onlyOneChild.noShowingChildren) && !item.alwaysShow"
    >
      <app-link v-if="onlyOneChild.meta" :to="resolvePath(onlyOneChild.path)">
        <el-menu-item
          :index="resolvePath(onlyOneChild.path)"
          :class="{ 'submenu-title-noDropdown': !isNest }"
        >
          <item
            :icon="onlyOneChild.meta.icon || (item.meta && item.meta.icon)"
            :title="generateTitle(onlyOneChild.meta.title)"
          />
        </el-menu-item>
      </app-link>
    </template>
    <el-submenu v-else :ref="setSubMenu" :index="resolvePath(item.path)" popper-append-to-body>
      <template #title>
        <item
          v-if="item.meta"
          :icon="item.meta && item.meta.icon"
          :title="generateTitle(item.meta.title)"
        />
      </template>
      <sidebar-item
        v-for="child in item.children"
        :key="child.path"
        :is-nest="true"
        :item="child"
        :base-path="resolvePath(child.path)"
        class="nest-menu"
      />
    </el-submenu>
  </div>
</template>

<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/xfqx
 * 描述：侧栏菜单递归项（vuex → Pinia 调用；path.resolve 换字符串拼接，浏览器无 node path）
 */
import { ref, watch } from 'vue'
import { generateTitle } from '@/utils/i18n'
import Item from './Item.vue'
import AppLink from './Link.vue'
import { useSettingStore } from '@/store/modules/setting'

const props = defineProps({
  item: {
    type: Object,
    required: true
  },
  isNest: {
    type: Boolean,
    default: false
  },
  basePath: {
    type: String,
    default: ''
  }
})

const settingStore = useSettingStore()
const onlyOneChild = ref<any>(null)
const subMenuRef = ref<any>(null)

function setSubMenu(el: any) {
  subMenuRef.value = el
}

// FixiOSBug：移动端拦截 submenu mouseleave（原 mixin 逻辑）
watch(() => settingStore.device, () => {
  const subMenu = subMenuRef.value
  if (subMenu) {
    const handleMouseleave = subMenu.handleMouseleave
    subMenu.handleMouseleave = (e: any) => {
      if (settingStore.device === 'mobile') {
        return
      }
      handleMouseleave(e)
    }
  }
}, { immediate: true })

// hidden 可能落在顶层（store 原始结构）或 meta（filterAsyncRouter 下沉后），双兼容
function isHidden(route: any): boolean {
  return Boolean(route.hidden || route.meta?.hidden)
}

function hasOneShowingChild(children: any[] = [], parent: any) {
  const showingChildren = children.filter((item) => {
    if (isHidden(item)) {
      return false
    } else {
      onlyOneChild.value = item
      return true
    }
  })

  if (showingChildren.length === 1) {
    return true
  }

  if (showingChildren.length === 0) {
    onlyOneChild.value = { ...parent, path: '', noShowingChildren: true }
    return true
  }

  return false
}

function resolvePath(routePath: string): string {
  if (!routePath) return props.basePath
  if (routePath.startsWith('/')) return routePath
  const base = props.basePath.endsWith('/') ? props.basePath.slice(0, -1) : props.basePath
  return `${base}/${routePath}`.replace(/\/+/g, '/')
}
</script>
