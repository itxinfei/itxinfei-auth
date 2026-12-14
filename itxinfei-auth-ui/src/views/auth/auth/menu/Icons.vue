<template>
  <el-dialog
    :close-on-click-modal="false"
    :title="$t('table.menu.icon')"
    v-model="isVisible"
    :width="width"
    top="50px"
  >
    <el-input
      v-model="name"
      class="filter-item search-item"
      clearable
      placeholder="icon"
      @keyup.enter="searchIcon"
    />
    <el-tabs v-model="activeName" style="margin-top: -1rem;">
      <el-tab-pane :label="$t('common.tab.common')" name="first">
        <ul>
          <li v-for="icon in icons.commonIcons" :key="icon" class="icons-item">
            <span :class="{'active':activeIndex === icon}">
              <el-icon
                :class="icon"
                :title="icon"
                @click="chooseIcon(icon)"
                @dblclick="confirm"
              />
            </span>
            <p>{{ icon }}</p>
          </li>
        </ul>
      </el-tab-pane>
      <el-tab-pane :label="$t('common.tab.directivity')" name="second">
        <ul>
          <li v-for="icon in icons.directivityIcons" :key="icon">
            <span :class="{'active':activeIndex === icon}">
              <el-icon
                :class="icon"
                :title="icon"
                @click="chooseIcon(icon)"
                @dblclick="confirm"
              />
            </span>
            <p>{{ icon }}</p>
          </li>
        </ul>
      </el-tab-pane>
      <el-tab-pane :label="$t('common.tab.solid')" name="third">
        <ul>
          <li v-for="icon in icons.solidIcons" :key="icon">
            <span :class="{'active':activeIndex === icon}">
              <el-icon
                :class="icon"
                :title="icon"
                @click="chooseIcon(icon)"
                @dblclick="confirm"
              />
            </span>
            <p>{{ icon }}</p>
          </li>
        </ul>
      </el-tab-pane>
      <el-tab-pane :label="$t('common.tab.food')" name="fourth">
        <ul>
          <li v-for="icon in icons.foodIcons" :key="icon">
            <span :class="{'active':activeIndex === icon}">
              <el-icon
                :class="icon"
                :title="icon"
                @click="chooseIcon(icon)"
                @dblclick="confirm"
              />
            </span>
            <p>{{ icon }}</p>
          </li>
        </ul>
      </el-tab-pane>
    </el-tabs>
    <template #footer>
      <div class="dialog-footer">
        <el-button plain type="warning" @click="isVisible = false">{{ $t('common.cancel') }}</el-button>
        <el-button plain type="primary" @click="confirm">{{ $t('common.confirm') }}</el-button>
      </div>
    </template>
  </el-dialog>
</template>
<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：菜单图标选择弹窗（迁移自 Vue 2 Icons；四组图标常量原样保留）
 */
import { ref, reactive, computed, onMounted, onBeforeUnmount } from 'vue'
import { ElMessage } from 'element-plus'
import { useI18n } from 'vue-i18n'

const { t } = useI18n()

const props = withDefaults(defineProps<{
  dialogVisible?: boolean
}>(), {
  dialogVisible: false
})

const emit = defineEmits<{
  (e: 'close'): void
  (e: 'choose', icon: string): void
}>()

const commonIcons = [
  'el-icon-eleme',
  'el-icon-delete',
  'el-icon-setting',
  'el-icon-user',
  'el-icon-phone-outline',
  'el-icon-more-outline',
  'el-icon-star-off',
  'el-icon-goods',
  'el-icon-warning-outline',
  'el-icon-zoom-in',
  'el-icon-zoom-out',
  'el-icon-remove-outline',
  'el-icon-circle-plus-outline',
  'el-icon-circle-check',
  'el-icon-circle-close',
  'el-icon-help',
  'el-icon-minus',
  'el-icon-plus',
  'el-icon-check',
  'el-icon-close',
  'el-icon-picture-outline',
  'el-icon-picture-outline-round',
  'el-icon-upload2',
  'el-icon-download',
  'el-icon-camera',
  'el-icon-video-camera',
  'el-icon-bell',
  'el-icon-video-pause',
  'el-icon-video-play',
  'el-icon-refresh',
  'el-icon-refresh-right',
  'el-icon-refresh-left',
  'el-icon-finished',
  'el-icon-loading',
  'el-icon-view',
  'el-icon-c-scale-to-original',
  'el-icon-date',
  'el-icon-edit',
  'el-icon-edit-outline',
  'el-icon-folder',
  'el-icon-folder-opened',
  'el-icon-folder-add',
  'el-icon-folder-remove',
  'el-icon-folder-delete',
  'el-icon-folder-checked',
  'el-icon-tickets',
  'el-icon-document-remove',
  'el-icon-document-delete',
  'el-icon-document-copy',
  'el-icon-document-checked',
  'el-icon-document',
  'el-icon-document-add',
  'el-icon-printer',
  'el-icon-paperclip',
  'el-icon-takeaway-box',
  'el-icon-search',
  'el-icon-monitor',
  'el-icon-attract',
  'el-icon-mobile',
  'el-icon-scissors',
  'el-icon-umbrella',
  'el-icon-headset',
  'el-icon-brush',
  'el-icon-mouse',
  'el-icon-coordinate',
  'el-icon-magic-stick',
  'el-icon-reading',
  'el-icon-data-line',
  'el-icon-data-board',
  'el-icon-pie-chart',
  'el-icon-data-analysis',
  'el-icon-collection-tag',
  'el-icon-film',
  'el-icon-suitcase',
  'el-icon-suitcase-1',
  'el-icon-receiving',
  'el-icon-collection',
  'el-icon-files',
  'el-icon-notebook-1',
  'el-icon-notebook-2',
  'el-icon-toilet-paper',
  'el-icon-office-building',
  'el-icon-school',
  'el-icon-table-lamp',
  'el-icon-house',
  'el-icon-no-smoking',
  'el-icon-smoking',
  'el-icon-shopping-cart-full',
  'el-icon-shopping-cart-1',
  'el-icon-shopping-cart-2',
  'el-icon-shopping-bag-1',
  'el-icon-shopping-bag-2',
  'el-icon-sold-out',
  'el-icon-sell',
  'el-icon-present',
  'el-icon-box',
  'el-icon-bank-card',
  'el-icon-money',
  'el-icon-coin',
  'el-icon-wallet',
  'el-icon-discount',
  'el-icon-price-tag',
  'el-icon-news',
  'el-icon-guide',
  'el-icon-male',
  'el-icon-female',
  'el-icon-thumb',
  'el-icon-cpu',
  'el-icon-link',
  'el-icon-connection',
  'el-icon-open',
  'el-icon-turn-off',
  'el-icon-set-up',
  'el-icon-chat-round',
  'el-icon-chat-line-round',
  'el-icon-chat-square',
  'el-icon-chat-dot-round',
  'el-icon-chat-dot-square',
  'el-icon-chat-line-square',
  'el-icon-message',
  'el-icon-postcard',
  'el-icon-position',
  'el-icon-turn-off-microphone',
  'el-icon-microphone',
  'el-icon-close-notification',
  'el-icon-bangzhu',
  'el-icon-time',
  'el-icon-odometer',
  'el-icon-crop',
  'el-icon-aim',
  'el-icon-switch-button',
  'el-icon-full-screen',
  'el-icon-copy-document',
  'el-icon-mic',
  'el-icon-stopwatch',
  'el-icon-medal-1',
  'el-icon-medal',
  'el-icon-trophy',
  'el-icon-trophy-1',
  'el-icon-first-aid-kit',
  'el-icon-discover',
  'el-icon-place',
  'el-icon-location-outline',
  'el-icon-location-information',
  'el-icon-add-location',
  'el-icon-delete-location',
  'el-icon-map-location',
  'el-icon-alarm-clock',
  'el-icon-timer',
  'el-icon-watch-1',
  'el-icon-watch',
  'el-icon-lock',
  'el-icon-unlock',
  'el-icon-key',
  'el-icon-service',
  'el-icon-mobile-phone',
  'el-icon-bicycle',
  'el-icon-truck',
  'el-icon-ship',
  'el-icon-basketball',
  'el-icon-football',
  'el-icon-soccer',
  'el-icon-baseball'
]
const directivityIcons = [
  'el-icon-d-caret',
  'el-icon-caret-left',
  'el-icon-caret-right',
  'el-icon-caret-bottom',
  'el-icon-caret-top',
  'el-icon-bottom-left',
  'el-icon-bottom-right',
  'el-icon-back',
  'el-icon-right',
  'el-icon-bottom',
  'el-icon-top',
  'el-icon-top-left',
  'el-icon-top-right',
  'el-icon-arrow-left',
  'el-icon-arrow-right',
  'el-icon-arrow-down',
  'el-icon-arrow-up',
  'el-icon-d-arrow-left',
  'el-icon-d-arrow-right',
  'el-icon-sort',
  'el-icon-sort-up',
  'el-icon-sort-down',
  'el-icon-rank'
]
const solidIcons = [
  'el-icon-question',
  'el-icon-info',
  'el-icon-remove',
  'el-icon-circle-plus',
  'el-icon-success',
  'el-icon-error',
  'el-icon-platform-eleme',
  'el-icon-delete-solid',
  'el-icon-s-tools',
  'el-icon-user-solid',
  'el-icon-phone',
  'el-icon-star-on',
  'el-icon-s-goods',
  'el-icon-warning',
  'el-icon-s-help',
  'el-icon-picture',
  'el-icon-upload',
  'el-icon-camera-solid',
  'el-icon-video-camera-solid',
  'el-icon-message-solid',
  'el-icon-s-cooperation',
  'el-icon-s-order',
  'el-icon-s-platform',
  'el-icon-s-fold',
  'el-icon-s-unfold',
  'el-icon-s-operation',
  'el-icon-s-promotion',
  'el-icon-s-home',
  'el-icon-s-release',
  'el-icon-s-ticket',
  'el-icon-s-management',
  'el-icon-s-open',
  'el-icon-s-shop',
  'el-icon-s-marketing',
  'el-icon-s-flag',
  'el-icon-s-comment',
  'el-icon-s-finance',
  'el-icon-s-claim',
  'el-icon-s-custom',
  'el-icon-s-opportunity',
  'el-icon-s-data',
  'el-icon-s-check',
  'el-icon-s-grid',
  'el-icon-menu',
  'el-icon-share',
  'el-icon-d-caret',
  'el-icon-caret-left',
  'el-icon-caret-right',
  'el-icon-caret-bottom',
  'el-icon-caret-top',
  'el-icon-location'
]
const foodIcons = [
  'el-icon-dish',
  'el-icon-dish-1',
  'el-icon-food',
  'el-icon-chicken',
  'el-icon-fork-spoon',
  'el-icon-knife-fork',
  'el-icon-burger',
  'el-icon-tableware',
  'el-icon-sugar',
  'el-icon-dessert',
  'el-icon-ice-cream',
  'el-icon-hot-water',
  'el-icon-water-cup',
  'el-icon-coffee-cup',
  'el-icon-cold-drink',
  'el-icon-goblet',
  'el-icon-goblet-full',
  'el-icon-goblet-square',
  'el-icon-goblet-square-full',
  'el-icon-refrigerator',
  'el-icon-grape',
  'el-icon-watermelon',
  'el-icon-cherry',
  'el-icon-apple',
  'el-icon-pear',
  'el-icon-orange',
  'el-icon-coffee',
  'el-icon-ice-tea',
  'el-icon-ice-drink',
  'el-icon-milk-tea',
  'el-icon-potato-strips',
  'el-icon-lollipop',
  'el-icon-ice-cream-square',
  'el-icon-ice-cream-round'
]

const name = ref('')
const icons = reactive({
  commonIcons,
  directivityIcons,
  solidIcons,
  foodIcons
})
const activeIndex = ref('')
const choosedIcon = ref('')
const activeName = ref('first')
const screenWidth = ref(0)
const width = ref(initWidth())

const isVisible = computed<boolean>({
  get: () => props.dialogVisible,
  set: () => {
    close()
  }
})

function initWidth() {
  screenWidth.value = document.body.clientWidth
  if (screenWidth.value < 991) {
    return '90%'
  } else if (screenWidth.value < 1400) {
    return '60%'
  } else {
    return '800px'
  }
}

function onResize() {
  width.value = initWidth()
}

function close() {
  emit('close')
  activeName.value = 'first'
  choosedIcon.value = activeIndex.value = ''
}

function chooseIcon(icon: string) {
  activeIndex.value = icon
  choosedIcon.value = icon
}

function confirm() {
  if (!choosedIcon.value) {
    ElMessage({
      message: t('tips.chooseNothing'),
      type: 'warning'
    })
    return
  }
  emit('choose', choosedIcon.value)
  activeName.value = 'first'
  choosedIcon.value = activeIndex.value = ''
}

function searchIcon() {
  if (name.value.trim() === '') {
    icons.commonIcons = commonIcons
    icons.directivityIcons = directivityIcons
    icons.solidIcons = solidIcons
    icons.foodIcons = foodIcons
    activeName.value = 'first'
  }
  const commonList = commonIcons.filter(
    item => item.indexOf(name.value) !== -1
  )
  const directivityList = directivityIcons.filter(
    item => item.indexOf(name.value) !== -1
  )
  const solidList = solidIcons.filter(
    item => item.indexOf(name.value) !== -1
  )
  const foodIconsList = foodIcons.filter(
    item => item.indexOf(name.value) !== -1
  )

  icons.commonIcons = commonList
  icons.directivityIcons = directivityList
  icons.solidIcons = solidList
  icons.foodIcons = foodIconsList

  if (commonList.length > 0) {
    activeName.value = 'first'
    return
  }

  if (directivityList.length > 0) {
    activeName.value = 'second'
    return
  }

  if (solidList.length > 0) {
    activeName.value = 'third'
    return
  }

  if (foodIconsList.length > 0) {
    activeName.value = 'fourth'
    return
  }

  activeName.value = 'first'
}

onMounted(() => {
  window.addEventListener('resize', onResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize)
})
</script>
<style lang="scss" scoped>
.search-item {
  margin: 0px 0 10px;
}
ul {
  // overflow-y: auto;
  // padding-left: 0rem;
  // margin-top: 0rem;
  padding: 0;
  margin: 0;
  overflow: auto;
  zoom: 1;
  height: 500px;
  li {
    // list-style: none;
    // float: left;
    // width: 60px;
    // text-align: center;
    // cursor: pointer;
    // color: #555;
    // transition: color 0.3s ease-in-out, background-color 0.3s ease-in-out;
    // position: relative;
    // // margin: 3px 0;
    // border-radius: 4px;
    // background-color: #fff;
    // overflow: hidden;
    padding: 0;
    float: left;
    margin: 2px;
    width: 100px;
    text-align: center;
    list-style: none;
    cursor: pointer;
    color: #5c6b77;
    transition: all 0.2s ease;
    position: relative;
  }
  span.active {
    i {
      border-radius: 2px;
      border-color: #4a4a48;
      background-color: #4a4a48;
      color: #fff;
      transition: all 0.3s;
    }
  }
  i {
    font-size: 1.7rem;
    border: 1px solid #f1f1f1;
    padding: 0.2rem;
    margin: 0.3rem;
    cursor: pointer;
    &:hover {
      border-radius: 2px;
      border-color: #4a4a48;
      background-color: #4a4a48;
      color: #fff;
      transition: all 0.3s;
    }
  }
  li p {
    word-break: break-all;
    overflow: hidden;
    margin: 2px 0;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
}
</style>
