/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：站点配置（迁移自 Vue 2 settings.js，键名与原文件一致）
 */
export const title = '微服务权限管理平台'
export const onlinePreview = 'http://127.0.0.1:8012/onlinePreview?url='
// 原 settings.js 无 swagger/kibana/zipkin 键（vue-cli CJS 下页面拿到 undefined），显式补空串保持页面可编译
export const swaggerUrl = ''
export const kibanaUrl = ''
export const zipkinUrl = ''
export const springBootAdminUrl = ''
export const druid = {
  authority: {
    development: 'http://127.0.0.1:8764/druid',
    production: 'http://39.100.244.120:8764/druid'
  },
  file: {
    development: 'http://127.0.0.1:8765/druid',
    production: 'http://39.100.244.120:8765/druid'
  }
}

export default {
  title,
  onlinePreview,
  swaggerUrl,
  kibanaUrl,
  zipkinUrl,
  springBootAdminUrl,
  druid
}
