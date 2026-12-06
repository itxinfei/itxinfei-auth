/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/xfqx
 * 描述：xfqx-ui Vite 8 构建配置（Vue 2 vue-cli 3 迁移至 Vue 3 + Vite）
 */
import { fileURLToPath, URL } from 'node:url'
import { defineConfig, loadEnv } from 'vite'
import vue from '@vitejs/plugin-vue'

// https://vite.dev/config/
export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), '')
  return {
    plugins: [vue()],
    resolve: {
      alias: {
        '@': fileURLToPath(new URL('./src', import.meta.url))
      }
    },
    css: {
      preprocessorOptions: {
        scss: {
          // 旧 vue-cli 的 style-resources-loader 曾自动注入全部 scss 的变量与 mixin，
          // Vite 下用 additionalData 等价补齐；_variables/_mixins 自身跳过防自引用循环
          additionalData: (source: string, filename: string) => {
            if (/[\\/]_variables\.module\.scss$|[\\/]_mixins\.scss$/.test(filename)) {
              return source
            }
            return `@use "@/styles/_variables.module.scss" as *;\n@use "@/styles/_mixins.scss" as *;\n${source}`
          }
        }
      }
    },
    server: {
      port: 5202,
      open: true,
      proxy: {
        // 开发环境代理：VUE_APP_BASE_API=/api 转发到后端网关
        [env.VITE_APP_BASE_API || '/api']: {
          target: env.VITE_APP_DEV_REQUEST_DOMAIN_PREFIX,
          changeOrigin: true,
          rewrite: (path) =>
            path.replace(new RegExp('^' + (env.VITE_APP_BASE_API || '/api')), '$1') ||
            path
        }
      }
    }
  }
})
