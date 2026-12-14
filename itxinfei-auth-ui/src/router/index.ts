/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：路由表（vue-router 3 迁 5；静态路由 + 后端动态路由 getRouter + filterAsyncRouter）
 */
import { createRouter, createWebHashHistory } from 'vue-router'
import Layout from '@/layout/index.vue'
import db from '@/utils/localstorage'
import { useUserStore } from '@/store/modules/account'
import loginApi from '@/api/Login'
import NProgress from 'nprogress'
import 'nprogress/nprogress.css'
import { generateTitle } from '@/utils/i18n'
import { title as appTitle } from '@/settings'

NProgress.configure({ showSpinner: false })

const router = createRouter({
  history: createWebHashHistory(),
  scrollBehavior: () => ({ left: 0, top: 0 }),
  routes: [
    {
      path: '/redirect',
      component: Layout,
      redirect: '/redirect',
      meta: { hidden: true },
      children: [
        {
          path: '/redirect/:path*',
          component: () => import('@/views/redirect/index.vue')
        }
      ]
    },
    {
      path: '/404',
      component: () => import('@/views/error-page/404.vue'),
      meta: { hidden: true }
    },
    {
      path: '/login',
      name: '登录页',
      component: () => import('@/views/login/index.vue')
    },
    {
      path: '/',
      component: Layout,
      redirect: '/dashboard',
      children: [
        {
          path: 'dashboard',
          component: () => import('@/views/dashboard/index.vue'),
          name: 'Dashboard',
          meta: { title: '工作台', icon: '', affix: true }
        }
      ]
    },
    {
      path: '/profile',
      component: Layout,
      redirect: '/profile/index',
      meta: { hidden: true },
      children: [
        {
          path: 'index',
          component: () => import('@/views/profile/index.vue'),
          name: 'Profile',
          meta: { title: 'profile', icon: 'user', noCache: true }
        },
        {
          path: '/sms/manage/edit',
          component: () => import('@/views/itxinfei-auth/sms/manage/Edit.vue'),
          name: 'smsEdit',
          meta: {
            title: '发送短信',
            icon: '',
            noCache: true,
            hidden: true
          }
        }
      ]
    },
    {
      path: '/error',
      component: Layout,
      redirect: 'noRedirect',
      name: 'ErrorPages',
      meta: {
        title: 'errorPages',
        icon: '404'
      },
      children: [
        {
          path: '404',
          component: () => import('@/views/error-page/404.vue'),
          name: 'Page404',
          meta: { title: 'page404', noCache: true }
        }
      ]
    },
    {
      path: '/myiframe',
      component: Layout,
      redirect: '/myiframe',
      children: [
        {
          path: ':routerPath',
          name: 'iframe',
          component: () => import('@/views/iframe/index.vue'),
          props: true
        }
      ]
    }
  ]
})

const whiteList = ['/login']
let asyncRouter: any = null

// 视图名 → 懒加载组件（后端返回的 component 字符串映射到 @/views 下实际文件）
const modules = import.meta.glob('@/views/**/*.vue')

function view(path: string) {
  // import.meta.glob('@/views/**/*.vue') 的 key 是 /src/views/... 绝对形式，缺前导斜杠会全部落到 404
  const file = `/src/views/${path}.vue`
  return modules[file] || (() => import('@/views/error-page/404.vue'))
}

function filterAsyncRouter(routes: any[]): any[] {
  return routes.filter((route) => {
    // 后端动态路由仍用顶层 hidden，统一下沉 meta.hidden（vue-router 5 严格类型）
    if (route.hidden) {
      route.meta = Object.assign({ hidden: true }, route.meta)
      delete route.hidden
    }
    const component = route.component
    if (component) {
      if (route.component === 'Layout') {
        route.component = Layout
      } else {
        route.component = view(component)
      }
      if (route.children && route.children.length) {
        route.children = filterAsyncRouter(route.children)
      }
      return true
    }
    return false
  })
}

async function generateRoutes(to: any, next: any) {
  const userStore = useUserStore()
  if (!userStore.routes.length) {
    const res: any = await loginApi.getRouter({})
    const data = res.data
    userStore.setRoutes(data)
    asyncRouter = filterAsyncRouter(data)
  } else {
    asyncRouter = filterAsyncRouter(userStore.routes)
  }
  asyncRouter.forEach((route) => {
    // Vue Router 5 用 addRoute 替代 addRoutes，动态路由挂到根
    router.addRoute(route)
  })
  next({ ...to, replace: true })
}

router.beforeEach((to: any, _from: any, next: any) => {
  NProgress.start()
  if (whiteList.indexOf(to.path) !== -1) {
    next()
  } else {
    const token = db.get('TOKEN')
    const user = db.get('USER')
    if (token && user) {
      if (!asyncRouter) {
        generateRoutes(to, next)
      } else {
        next()
      }
    } else {
      if (to.path === '/login') {
        next()
      } else {
        next('/login')
      }
    }
  }
})

router.afterEach((to: any) => {
  NProgress.done()
  // 页面标题：route.xxx 国际化，未命中则用原始 title
  const hasKey = i18nTitle(to.meta && to.meta.title)
  document.title = hasKey || `${appTitle}`
})

function i18nTitle(key: string) {
  if (!key) return ''
  return generateTitle(key) !== key ? generateTitle(key) : ''
}

export default router

export { generateRoutes }
