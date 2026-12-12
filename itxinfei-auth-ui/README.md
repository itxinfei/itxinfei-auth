# itxinfei-auth-ui（心飞权限系统 · 管理端前端）

Vue 3 + Vite + TypeScript 管理端，对接 `itxinfei-auth-gateway`（8760，`base-path=/api`）统一入口。

## 技术栈（2026-12-06 实测 `package.json`）

| 组件 | 版本 |
| --- | --- |
| vue | 3.5.46 |
| vue-router | 5.6.0 |
| pinia | 4.1.0 |
| element-plus | 2.14.9 |
| @element-plus/icons-vue | 2.3.2 |
| axios | 1.22.0 |
| vite | 8.4.1 |
| @vitejs/plugin-vue | 6.1.1 |
| typescript | 6.0.3 |
| vue-tsc | 3.3.14 |
| @types/node | 26.6.11 |
| sass | 1.108.2 |

运行时：Node 24.16.0（见仓库根 `.nvmrc`）。

## 本地开发

```bash
npm install
npm run dev      # http://localhost:5202
```

开发代理：`.env.development` 的 `VITE_APP_DEV_REQUEST_DOMAIN_PREFIX=http://127.0.0.1:8760`，`VITE_APP_BASE_API=/api` —— 请求经 Vite 代理打到本地网关。后端没起时页面能开、接口全 502。

## 构建

```bash
npm run build        # vue-tsc 类型检查 + vite build
npm run build:stage  # 对应 .env.staging
npm run build:docker # 对应 .env.docker
npm run preview      # 预览构建产物
```

## 代码检查

```bash
npm run stylelint    # stylelint "src/**/*.{vue,scss}"
npm run ui:check     # 样式门禁（scripts/ui-style.mjs），对照 ui-style-baseline.json 只降不升
npm run lint         # eslint（注意：当前 devDependencies 未包含 eslint，需先补装才能跑）
```

## 目录

```
src/
├── api/          # 接口层，按模块（User/Role/Menu/Org/Station/LoginLog/OptLog…）
├── components/   # 通用组件
├── layout/       # 布局骨架
├── router/       # 路由与守卫
├── store/        # Pinia
├── styles/       # 样式与 token
├── theme/        # 主题覆盖（Element Plus 变量）
├── utils/        # 工具
└── views/        # 页面：dashboard / login / profile / febs / itxinfei-auth（业务页）/ icons / iframe / error-page / redirect
```

## 环境变量

| 文件 | 用途 |
| --- | --- |
| `.env.development` | 本地开发，代理到 `127.0.0.1:8760` |
| `.env.staging` | 预发，`VITE_APP_BASE_API=/stage-api` |
| `.env.docker` | 容器部署 |
| `.env.production` | 生产，当前 `VITE_APP_PROD_REQUEST_DOMAIN_PREFIX` 指向一个固定 IP:8760 |

> `.env.production` 里的后端地址是硬编码 IP，与「同源反向代理」的常规做法不同；改成相对路径或走 nginx 反代需要一并调整部署，未在本次变更中修改。

## 前端技术栈台账

版本差距、升级进度与铁律见同目录 [FRONTEND-STACK.md](FRONTEND-STACK.md)。