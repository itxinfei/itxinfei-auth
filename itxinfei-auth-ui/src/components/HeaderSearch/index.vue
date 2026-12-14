<template>
  <div :class="{ show }" class="header-search">
    <svg-icon class-name="search-icon" icon-class="magnifying-glass" @click.stop="click" />
    <el-select
      ref="headerSearchSelect"
      v-model="search"
      :remote-method="querySearch"
      filterable
      default-first-option
      remote
      :placeholder="$t('table.search')"
      class="header-search-select"
      @change="change"
    >
      <el-option v-for="item in options" :key="item.path" :value="item" :label="item.title.join(' > ')" />
    </el-select>
  </div>
</template>

<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：顶部菜单模糊搜索（迁移自 Vue 2 HeaderSearch；node path 换字符串拼接）
 */
import { ref, watch, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import Fuse from 'fuse.js'
import { i18n } from '@/lang/index'
import { useUserStore } from '@/store/modules/account'
import { useSettingStore } from '@/store/modules/setting'
import SvgIcon from '@/components/SvgIcon/index.vue'

const router = useRouter()
const userStore = useUserStore()
const settingStore = useSettingStore()

const search = ref('')
const options = ref<any[]>([])
const searchPool = ref<any[]>([])
const show = ref(false)
const fuse = ref<any>(undefined)
const headerSearchSelect = ref<any>(null)

const routes = computed(() => userStore.routes)
const lang = computed(() => settingStore.language)

function resolve(basePath: string, routePath: string): string {
  if (!routePath) return basePath
  if (routePath.startsWith('/')) return routePath
  const base = basePath.endsWith('/') ? basePath.slice(0, -1) : basePath
  return `${base}/${routePath}`.replace(/\/+/g, '/')
}

// Filter out the routes that can be displayed in the sidebar
// And generate the internationalized title
function generateRoutes(routes: any[], basePath = '/', prefixTitle: string[] = []) {
  let res: any[] = []

  for (const r of routes) {
    // hidden 可能落在顶层（store 原始结构）或 meta（filterAsyncRouter 下沉后），双兼容
    if (r.hidden || r.meta?.hidden) continue

    const data = {
      path: resolve(basePath, r.path),
      title: [...prefixTitle]
    }

    if (r.meta && r.meta.title) {
      const i18ntitle = (i18n.global as any).t(r.meta.title)
      data.title = [...data.title, i18ntitle]
      if (r.redirect !== 'noRedirect') {
        res.push(data)
      }
    }

    if (r.children) {
      const tempRoutes = generateRoutes(r.children, data.path, data.title)
      if (tempRoutes.length >= 1) {
        res = [...res, ...tempRoutes]
      }
    }
  }
  return res
}

function initFuse(list: any[]) {
  fuse.value = new Fuse(list, {
    shouldSort: true,
    threshold: 0.4,
    location: 0,
    distance: 100,
    minMatchCharLength: 1,
    keys: [
      { name: 'title', weight: 0.7 },
      { name: 'path', weight: 0.3 }
    ]
  })
}

function click() {
  show.value = !show.value
  if (show.value) {
    headerSearchSelect.value && headerSearchSelect.value.focus()
  }
}

function close() {
  headerSearchSelect.value && headerSearchSelect.value.blur()
  options.value = []
  show.value = false
}

function change(val: any) {
  router.push(val.path)
  search.value = ''
  options.value = []
  setTimeout(() => {
    show.value = false
  }, 100)
}

function querySearch(query: string) {
  if (query !== '') {
    options.value = fuse.value.search(query)
  } else {
    options.value = []
  }
}

watch(lang, () => {
  searchPool.value = generateRoutes(routes.value)
})
watch(routes, () => {
  searchPool.value = generateRoutes(routes.value)
})
watch(searchPool, (list) => {
  initFuse(list)
})
watch(show, (value) => {
  if (value) {
    document.body.addEventListener('click', close)
  } else {
    document.body.removeEventListener('click', close)
  }
})

onMounted(() => {
  searchPool.value = generateRoutes(routes.value)
})
</script>

<style lang="scss" scoped>
.header-search {
  font-size: 0 !important;

  .search-icon {
    cursor: pointer;
    font-size: 18px;
    vertical-align: middle;
  }

  .header-search-select {
    font-size: 18px;
    transition: width 0.2s;
    width: 0;
    overflow: hidden;
    background: transparent;
    border-radius: 0;
    display: inline-block;
    vertical-align: middle;

    :deep(.el-input__inner) {
      border-radius: 0;
      border: 0;
      padding-left: 0;
      padding-right: 0;
      box-shadow: none !important;
      border-bottom: 1px solid #d9d9d9;
      vertical-align: middle;
    }
  }

  &.show {
    .header-search-select {
      width: 210px;
      margin-left: 10px;
    }
  }
}
</style>
