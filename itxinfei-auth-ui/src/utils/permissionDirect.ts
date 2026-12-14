/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：权限指令（迁移自 Vue 2 permissionDirect.js；bind → beforeMount，vnode.context 改 useUserStore）
 */
import { Directive } from 'vue'
import { useUserStore } from '@/store/modules/account'

function removeEl(el: HTMLElement) {
  if (!el.parentNode) {
    el.style.display = 'none'
  } else {
    el.parentNode.removeChild(el)
  }
}

// 必须包含列出的所有权限，元素才显示
export const hasPermission: Directive = {
  mounted(el: HTMLElement, binding) {
    const userStore = useUserStore()
    const permissions: string[] = userStore.permissions || []
    // 超级管理员用 *:*:* 通配，逐条精确比对会把所有操作按钮都删掉
    if (permissions.includes('*:*:*')) return
    const value = binding.value
    let flag = true
    for (const v of value) {
      if (!permissions.includes(v)) {
        flag = false
      }
    }
    if (!flag) {
      removeEl(el)
    }
  }
}

// 当不包含列出的权限时，渲染该元素
export const hasNoPermission: Directive = {
  mounted(el: HTMLElement, binding) {
    const userStore = useUserStore()
    const permissions: string[] = userStore.permissions || []
    // 超管拥有全部权限，hasNoPermission 语义下应隐藏元素
    if (permissions.includes('*:*:*')) {
      removeEl(el)
      return
    }
    const value = binding.value
    let flag = true
    for (const v of value) {
      if (permissions.includes(v)) {
        flag = false
      }
    }
    if (!flag) {
      removeEl(el)
    }
  }
}

// 只要包含列出的任意一个权限，元素就会显示
export const hasAnyPermission: Directive = {
  mounted(el: HTMLElement, binding) {
    const userStore = useUserStore()
    const permissions: string[] = userStore.permissions || []
    // 超级管理员用 *:*:* 通配，逐条精确比对会把所有操作按钮都删掉
    if (permissions.includes('*:*:*')) return
    const value = binding.value
    let flag = false
    for (const v of value) {
      if (permissions.includes(v)) {
        flag = true
      }
    }
    if (!flag) {
      removeEl(el)
    }
  }
}

export function installPermissionDirectives(app: any) {
  app.directive('hasPermission', hasPermission)
  app.directive('hasNoPermission', hasNoPermission)
  app.directive('hasAnyPermission', hasAnyPermission)
}
