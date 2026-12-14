/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：应用入口（Vue 3 迁移版：createApp + Pinia + vue-router 5 + Element Plus + vue-i18n 11）
 */
import { createApp } from 'vue'
import { createPinia } from 'pinia'
import { createPersistedState } from 'pinia-plugin-persistedstate'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import 'normalize.css'
import '@/styles/index.scss'
import App from '@/App.vue'
import router from '@/router/index'
import SvgIcon from '@/components/SvgIcon/index.vue'
import request from '@/utils/request'
import { i18n } from '@/lang/index'
import { installPermissionDirectives } from '@/utils/permissionDirect'
import elDragDialog from '@/directive/el-drag-dialog'

const app = createApp(App)

// 演示构建：先接管请求与清会话，再挂应用，保证访客落在登录页
if (import.meta.env.VITE_DEMO === 'true') {
  const { installDemo } = await import('@/demo')
  await installDemo()
}

const pinia = createPinia()
pinia.use(createPersistedState())
app.use(pinia)
app.use(i18n)
app.use(router)
app.use(ElementPlus)
app.component('svg-icon', SvgIcon)
installPermissionDirectives(app)
app.directive('el-drag-dialog', elDragDialog)

// 存量 Vue 2 页面大量使用 this.$post/$get 等方法，逐页迁移前保留兼容层
app.config.globalProperties.$post = request.post
app.config.globalProperties.$get = request.get
app.config.globalProperties.$put = request.put
app.config.globalProperties.$delete = request.delete
app.config.globalProperties.$download = request.download
app.config.globalProperties.$upload = request.upload

app.mount('#app')
