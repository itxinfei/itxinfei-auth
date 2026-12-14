<template>
  <div class="icons-container">
    <aside>
      <a href="https://panjiachen.github.io/vue-element-admin-site/guide/advanced/icon.html" target="_blank">Add and use
      </a>
    </aside>
    <el-tabs type="border-card">
      <el-tab-pane label="Icons">
        <div v-for="item of svgIcons" :key="item" @click="handleClipboard(generateIconCode(item), $event)">
          <el-tooltip placement="top">
            <template #content>
              {{ generateIconCode(item) }}
            </template>
            <div class="icon-item">
              <svg-icon :icon-class="item" class-name="disabled" />
              <span>{{ item }}</span>
            </div>
          </el-tooltip>
        </div>
      </el-tab-pane>
      <el-tab-pane label="Element-UI Icons">
        <div v-for="item of elementIcons" :key="item" @click="handleClipboard(generateElementIconCode(item), $event)">
          <el-tooltip placement="top">
            <template #content>
              {{ generateElementIconCode(item) }}
            </template>
            <div class="icon-item">
              <el-icon :size="30">
                <component :is="toPascalCase(item)" />
              </el-icon>
              <span>{{ item }}</span>
            </div>
          </el-tooltip>
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：图标展示页（迁移自 Vue 2 Icons；require.context → import.meta.glob，Element UI 图标迁 EP 组件）
 */
import { markRaw } from 'vue'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import handleClipboard from '@/utils/clipboard'
import svgIcons from './svg-icons'
import elementIcons from './element-icons'

// EP 图标组件按 kebab 名查找（PascalCase 组件名）
const iconComponents: Record<string, any> = {}
Object.keys(ElementPlusIconsVue).forEach((name) => {
  iconComponents[name.toLowerCase().replace(/_/g, '-')] = markRaw(ElementPlusIconsVue[name])
})
// EP 2.x 没有 d-arrow / circle-plus-outline 等旧名，按近似映射保留展示
const aliasMap: Record<string, string> = {
  'circle-plus': 'CirclePlus',
  'circle-plus-outline': 'CirclePlusFilled',
  'circle-close': 'CircleClose',
  'circle-close-outline': 'CircleCloseFilled',
  'circle-check': 'CircleCheck',
  'circle-check-outline': 'CircleCheckFilled',
  'remove': 'Delete',
  'remove-outline': 'DeleteFilled',
  'sort': 'Sort',
  'sort-down': 'SortDown',
  'sort-up': 'SortUp',
  'd-caret': 'DCaret',
  'tickets': 'Ticket',
  'sold-out': 'SoldOut',
  'message': 'ChatDotRound',
  'mobile-phone': 'Iphone',
  'service': 'Service',
  'more': 'More',
  'more-outline': 'MoreFilled',
  'star-on': 'StarFilled',
  'star-off': 'Star',
  'location': 'Location',
  'location-outline': 'LocationInformation',
  'phone': 'Phone',
  'phone-outline': 'PhoneFilled',
  'picture': 'Picture',
  'picture-outline': 'PictureFilled',
  'rank': 'Rank',
  'share': 'Share',
  'setting': 'Setting',
  'upload': 'Upload',
  'upload2': 'UploadFilled',
  'download': 'Download',
  'loading': 'Loading'
}
function toPascalCase(name: string) {
  const alias = aliasMap[name]
  const component = alias || iconComponents[name]
  return component || 'QuestionFilled'
}

function generateIconCode(symbol: string) {
  return `<svg-icon icon-class="${symbol}" />`
}
function generateElementIconCode(symbol: string) {
  return `<el-icon><component :is="${symbol}" /></el-icon>`
}
</script>

<style lang="scss" scoped>
.icons-container {
  margin: 10px 20px 0;
  overflow: hidden;

  .icon-item {
    margin: 20px;
    height: 85px;
    text-align: center;
    width: 100px;
    float: left;
    color: #24292e;
    cursor: pointer;
  }

  span {
    display: block;
    font-size: 16px;
    margin-top: 10px;
  }

  .disabled {
    pointer-events: none;
  }
}
</style>
