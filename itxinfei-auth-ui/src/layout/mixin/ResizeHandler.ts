/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：窄屏自适应（迁移自 Vue 2 ResizeHandler mixin；992 断点逻辑原样保留）
 */
import { onMounted, onBeforeUnmount, watch } from 'vue'
import { useRoute } from 'vue-router'
import { useSettingStore } from '@/store/modules/setting'

const WIDTH = 992 // refer to Bootstrap's responsive design

export function useResizeHandler() {
  const route = useRoute()
  const settingStore = useSettingStore()

  function isMobile() {
    const rect = document.body.getBoundingClientRect()
    return rect.width - 1 < WIDTH
  }

  function resizeHandler() {
    if (!document.hidden) {
      const mobile = isMobile()
      settingStore.toggleDevice(mobile ? 'mobile' : 'desktop')
      if (mobile) {
        settingStore.closeSidebar(true)
      }
    }
  }

  onMounted(() => {
    window.addEventListener('resize', resizeHandler)
    if (isMobile()) {
      settingStore.toggleDevice('mobile')
      settingStore.closeSidebar(true)
    }
  })

  onBeforeUnmount(() => {
    window.removeEventListener('resize', resizeHandler)
  })

  // 原 mixin watch $route：移动端展开侧栏时自动收起
  const stopWatch = watch(
    () => route.path,
    () => {
      if (settingStore.device === 'mobile' && settingStore.sidebar.opened) {
        settingStore.closeSidebar(false)
      }
    }
  )
  onBeforeUnmount(() => stopWatch())
}
