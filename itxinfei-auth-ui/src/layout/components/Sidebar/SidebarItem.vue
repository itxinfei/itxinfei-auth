/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：侧栏菜单项：分组标题 + 常显子项（不用 el-sub-menu，规避折叠交互兼容问题）
 */
<template>
  <div v-if="!isHidden(item)" class="menu-wrapper">
    <template v-if="children.length">
      <template v-if="showGroupTitle">
        <p class="menu-group-title">{{ title(item) }}</p>
        <app-link v-for="child in children" :key="child.path" :to="fullPath(child.path)">
          <el-menu-item :index="fullPath(child.path)">{{ title(child) }}</el-menu-item>
        </app-link>
      </template>
      <app-link v-else :to="fullPath('')">
        <el-menu-item :index="fullPath('')">{{ title(children[0]) }}</el-menu-item>
      </app-link>
    </template>
    <app-link v-else :to="fullPath('')">
      <el-menu-item :index="fullPath('')">{{ title(item) }}</el-menu-item>
    </app-link>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { generateTitle } from '@/utils/i18n'
import AppLink from './Link.vue'

const props = defineProps({
  item: {
    type: Object,
    required: true
  },
  basePath: {
    type: String,
    default: ''
  }
})

const children = computed<any[]>(() =>
  (props.item.children || []).filter((c: any) => !isHidden(c))
)

// 单子项且与分组同名（如“工作台/工作台”）时不重复显示分组标题
const showGroupTitle = computed(() => {
  if (children.value.length !== 1) return true
  return title(children.value[0]) !== title(props.item)
})

function isHidden(route: any): boolean {
  return Boolean(route.hidden || route.meta?.hidden)
}

function title(route: any): string {
  return generateTitle(route?.meta?.title || route?.name || '')
}

function fullPath(childPath: string): string {
  const base = props.basePath || props.item.path || ''
  if (!childPath) return base
  if (childPath.startsWith('/')) return childPath
  return `${base}/${childPath}`.replace(/\/+/g, '/')
}
</script>

<style lang="scss" scoped>
.menu-wrapper {
  .menu-group-title {
    margin: 14px 0 6px;
    padding: 0 20px;
    color: #7d8797;
    font-size: 12px;
    letter-spacing: 0.06em;
  }

  :deep(.el-menu-item) {
    height: 42px;
    line-height: 42px;
    font-size: 14px;
  }
}
</style>