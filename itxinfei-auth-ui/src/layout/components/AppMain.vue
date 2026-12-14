<template>
  <section class="app-main">
    <!-- 页面多为多根节点，transition 包 keep-alive 会在切换时报 insertBefore 错误，这里去掉过渡只留缓存 -->
    <router-view v-slot="{ Component }">
      <keep-alive>
        <component :is="Component" :key="key" />
      </keep-alive>
    </router-view>
  </section>
</template>

<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：主内容区（迁移自 Vue 2 AppMain；keep-alive 按路由 key 缓存）
 */
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const key = computed(() => route.path)
</script>

<style lang="scss" scoped>
.app-main {
  /* 50= navbar  50  */
  min-height: calc(100vh - 50px);
  width: 100%;
  position: relative;
  overflow: hidden;
  background: #f8f8f8;
  font-size: 0.9rem;
}

.fixed-header + .app-main {
  padding-top: 50px;
  height: 100vh;
  overflow: auto;
}

.hasTagsView {
  .app-main {
    /* 84 = navbar + tags-view = 50 + 34 */
    min-height: calc(100vh - 84px);
  }

  .fixed-header + .app-main {
    padding-top: 84px;
    overflow-x: hidden;
  }
}
</style>

<style lang="scss">
// fix css style bug in open el-dialog
.el-popup-parent--hidden {
  .fixed-header {
    padding-right: 15px;
  }
}
</style>
