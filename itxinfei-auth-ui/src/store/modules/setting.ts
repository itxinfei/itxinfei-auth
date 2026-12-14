/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：界面设置 store（vuex setting 模块迁 Pinia：侧栏/菜单/主题色/语言）
 */
import { defineStore } from 'pinia'
import { ref } from 'vue'
import db from '@/utils/localstorage'
import { getLanguage } from '@/lang/index'

export const useSettingStore = defineStore('setting', () => {
  const settingBarOpened = ref<boolean>(false)
  const sidebar = ref<{ opened: boolean; withoutAnimation: boolean }>({
    opened: db.get('SIDEBAR_STATUS', true),
    withoutAnimation: false
  })
  const device = ref<'desktop' | 'mobile'>('desktop')
  const language = ref<string>(getLanguage())
  const sidebarLogo = ref<boolean>(db.get('SIDEBAR_LOGO', true))
  const multipage = ref<boolean>(db.get('MULTIPAGE', true))
  const fixSiderbar = ref<boolean>(db.get('FIX_SIDERBAR', true))
  const fixHeader = ref<boolean>(db.get('FIX_HEADER', true))
  const color = ref<string>(db.get('COLOR', 'rgb(24, 144, 255)'))
  const theme = ref<string>('#1890FF')
  // 原 SizeSelect 用 vuex getters.size / dispatch('app/setSize')，原仓库无 app 模块；
  // 尺寸状态在此落地（Element Plus 无 $ELEMENT 全局尺寸，仅持久化状态）
  const size = ref<string>(db.get('SIZE', 'default'))

  function setSize(val: string) {
    db.save('SIZE', val)
    size.value = val
  }

  function toggleSidebar() {
    sidebar.value.opened = !sidebar.value.opened
    sidebar.value.withoutAnimation = false
    db.save('SIDEBAR_STATUS', sidebar.value.opened ? 1 : 0)
  }
  function closeSidebar(withoutAnimation: boolean) {
    db.save('SIDEBAR_STATUS', 0)
    sidebar.value.opened = false
    sidebar.value.withoutAnimation = withoutAnimation
  }
  function toggleDevice(val: 'desktop' | 'mobile') {
    device.value = val
  }
  function openSettingBar(val: boolean) {
    settingBarOpened.value = val
  }
  function setMultipage(val: boolean) {
    db.save('MULTIPAGE', val)
    multipage.value = val
  }
  function fixSiderbarAction(val: boolean) {
    db.save('FIX_SIDERBAR', val)
    fixSiderbar.value = val
  }
  function fixHeaderAction(val: boolean) {
    db.save('FIX_HEADER', val)
    fixHeader.value = val
  }
  function setColor(val: string) {
    db.save('COLOR', val)
    color.value = val
  }
  function setLanguage(val: string) {
    db.save('LANGUAGE', val)
    language.value = val
  }
  function setSidebarLogo(val: boolean) {
    db.save('SIDEBAR_LOGO', val)
    sidebarLogo.value = val
  }
  function setTheme(val: string) {
    theme.value = val
  }

  return {
    settingBarOpened,
    sidebar,
    device,
    language,
    sidebarLogo,
    multipage,
    fixSiderbar,
    fixHeader,
    color,
    theme,
    size,
    setSize,
    toggleSidebar,
    closeSidebar,
    toggleDevice,
    openSettingBar,
    setMultipage,
    fixSiderbarAction,
    fixHeaderAction,
    setColor,
    setLanguage,
    setSidebarLogo,
    setTheme
  }
})
