<template>
  <div class="drawer-container">
    <div>
      <h3 class="drawer-title">{{ $t('settings.title') }}</h3>
      <div class="drawer-item">
        <span>{{ $t('settings.theme') }}</span>
        <el-color-picker
          class="theme-picker"
          :model-value="color"
          @change="themeChange"
        />
      </div>

      <div class="drawer-item">
        <span>{{ $t('settings.tagsView') }}</span>
        <el-switch v-model="tagsView" class="drawer-switch" />
      </div>

      <div class="drawer-item">
        <span>{{ $t('settings.fixedHeader') }}</span>
        <el-switch v-model="fixedHeader" class="drawer-switch" />
      </div>

      <div class="drawer-item">
        <span>{{ $t('settings.sidebarLogo') }}</span>
        <el-switch v-model="sidebarLogo" class="drawer-switch" />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：设置面板（原 ThemePicker 47.8K Vue2 渲染函数组件弃用，换 el-color-picker 直连 setting store）
 */
import { computed } from 'vue'
import { useSettingStore } from '@/store/modules/setting'

const settingStore = useSettingStore()

const tagsView = computed({
  get: () => settingStore.multipage,
  set: (val: boolean) => settingStore.setMultipage(val)
})
const fixedHeader = computed({
  get: () => settingStore.fixHeader,
  set: (val: boolean) => settingStore.fixHeaderAction(val)
})
const sidebarLogo = computed({
  get: () => settingStore.sidebarLogo,
  set: (val: boolean) => settingStore.setSidebarLogo(val)
})
const color = computed(() => settingStore.color)

function themeChange(val: string | null) {
  if (val) {
    settingStore.setColor(val)
    // Element Plus 主色通过 CSS 变量注入
    document.documentElement.style.setProperty('--el-color-primary', val)
    settingStore.setTheme(val)
  }
}
</script>

<style lang="scss" scoped>
.drawer-container {
  padding: 24px;
  font-size: 14px;
  line-height: 1.5;
  word-wrap: break-word;

  .drawer-title {
    margin-bottom: 12px;
    color: rgba(0, 0, 0, 0.85);
    font-size: 14px;
    line-height: 22px;
  }

  .drawer-item {
    color: rgba(0, 0, 0, 0.65);
    font-size: 14px;
    padding: 12px 0;
  }

  .drawer-switch {
    float: right;
  }

  .theme-picker {
    float: right;
    height: 26px;
    margin: -3px 8px 0 0;
  }
}
</style>
