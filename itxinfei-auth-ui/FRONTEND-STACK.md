# 前端技术栈定版与升级台账

> 全局定版真源：`D:\MyCode\部署手册-中间件与数据.md` §2.2（2026-12-02 冻结，npm registry 逐项实测）
> 本文件记录：本项目当前版本 -> 基线差距 -> 升级进度。做一半失忆时先读这份。

## 一、定版基线（全系列 Vue 3 前端唯一口径）

| 组件 | 定版 | 组件 | 定版 |
| --- | --- | --- | --- |
| vue | **3.5.46** | vue-router | **5.6.0** |
| vite | **8.4.1** | @vitejs/plugin-vue | **6.1.1** |
| pinia | **4.1.0** | typescript | **6.0.3** |
| vue-tsc | **3.3.14** | @types/node | **26.6.11** |
| element-plus | **2.14.9**（基线） | eslint | **10.16.0** |
| typescript-eslint | **8.74.0** | stylelint | **18.2.0** |
| sass | **1.108.2** | prettier | **3.10.1** |


## 二、本项目现状（itxinfei-auth-ui，2026-12-06 实测 package.json）

- **已达基线**：vue 3.5.46 / vue-router 5.6.0 / pinia 4.1.0 / element-plus 2.14.9 / vite 8.4.1 / @vitejs/plugin-vue 6.1.1 / typescript 6.0.3 / vue-tsc 3.3.14 / @types/node 26.6.11 / sass 1.108.2 / axios 1.22.0
- **未达基线**：`stylelint` 为 `^16.26.1`（基线 18.2.0，且带 `^` 区间）；`eslint` / `typescript-eslint` / `prettier` 未写入 devDependencies，`package.json` 里的 `lint` / `lint:fix` 脚本调 `eslint` 但本地未装该依赖
- 113 个 .vue；views：dashboard / error-page / febs / icons / iframe / login / profile / redirect / itxinfei-auth（itxinfei-auth/ 是业务页）
- api 21 模块（febs 命名：User/Role/Menu/Org/Station/Tenant/LoginLog/OptLog/...）；状态管理已为 Pinia 4.1.0
- **Avue 已去除**：`src/router/avue-router.js` 不存在，无需再评估 Avue 3 迁移
- 构建脚本：`dev`（vite，端口 5202）/ `build`（`vue-tsc --noEmit && vite build`）/ `build:docker` / `build:stage`；样式门禁 `ui:check` → `scripts/ui-style.mjs`

## 三、重写进度（2026-12-06 收口）

- [x] 摸底与排期（本文件第二节，实测数据已落档）
- [x] 立项：确认重写范围（itxinfei-auth/ 业务页清单）
- [x] vue-cli/webpack -> Vite 8 构建迁移
- [x] Vue 2 -> 3 页面改写（Options API -> `<script setup>`）
- [x] Element UI -> Element Plus（组件名/API 全过）
- [x] Vuex -> Pinia
- [x] Avue 去除（avue-router 已不存在）
- [x] build + 页面抽样验收（2026-12-06 提交 `feat(itxinfei-auth-ui): Vue 2 全量迁移 Vue 3 + Vite + TS`）
- [ ] 补齐基线欠账：stylelint 16.x→18.2.0 并锁精确版本、补装 eslint 10.16.0 + typescript-eslint 8.74.0 + prettier 3.10.1

## 四、升级铁律

1. 一次一队，改完 build 验证再进下一队（跨大版本中途停 = 制造新不统一）
2. 全部精确版本号，不用 `^`/`~`
3. 升完在本文档第三节勾进度，commit message 注明批次
4. 组件库：基线统一 Element Plus，既有例外（itxinfei-housekeeping TDesign / itxinfei-callcenter antd）记档不换