/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：路由标题国际化（迁移自 Vue 2 utils/i18n.js，generateTitle 供侧栏菜单用）
 */
import i18n from '@/lang/index'

export const generateTitle = (title: string) => {
  // vue-i18n Composer 类型递归过深会触发 TS2589，运行时接口稳定，按 any 收窄
  const g: any = i18n.global
  const hasKey = g.te(`route.${title}`)
  if (hasKey) {
    const pageName = g.t(`route.${title}`)
    return pageName
  }
  return title
}
