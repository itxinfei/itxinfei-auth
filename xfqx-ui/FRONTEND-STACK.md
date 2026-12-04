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


## 二、本项目现状（xfqx-ui，2026-12-04 实测）

- vue 2.6.10 / vue-router 3.0.2 / vuex 3.1.0 / element-ui 2.12 / @vue/cli-service 3.5.3
- 116 个 .vue；views：dashboard / error-page / febs / icons / iframe / login / profile / redirect / xfqx（xfqx/ 是业务页）
- api 21 模块（febs 命名：User/Role/Menu/Org/Station/Tenant/LoginLog/OptLog/...）；store 4 模块（account/common/setting/tagsView）
- **Avue 特征**：src/router/avue-router.js 存在 —— 虽标 RuoYi 血统，实际带 Avue 框架特征，`avue-router` 需迁 Avue 3.x（Vue 3 版），不能照搬 RuoYi-Vue3 官方模板

**重写方案（定版）**：
- 参照物：RuoYi-Vue3 官方结构 + **Avue 3.x 官方文档**（avue-router 迁移是本项目独有重点）
- 目标栈：Vite 8.4.1 / Vue 3.5.46 / TS 6.0.3 / Pinia 4.1.0 / vue-router 5.6.0 / Element Plus 2.14.9
- Vuex 4 模块迁 Pinia setup 风格；febs api 层按模块逐页改写；组件名/API 全过 Element UI -> Plus 差异表

## 三、重写进度（2026-12-04 排期）

- [x] 摸底与排期（本文件第二节，实测数据已落档）
- [ ] 立项：确认重写范围（xfqx/ 业务页清单）与 Avue 3 迁移对照
- [ ] vue-cli/webpack -> Vite 8 构建迁移
- [ ] Vue 2 -> 3 页面改写（Options API -> `<script setup>`）——按业务页分批，每批 build 验证
- [ ] Element UI -> Element Plus（组件名/API 全过）
- [ ] Vuex -> Pinia
- [ ] Avue -> Avue 3（avue-router 迁移，本项目独有的非标准点）
- [ ] build + 页面抽样验收
- 排期定位：xfqx 页面量最大（116），xfcy 先做（模板同构一份改双应用），xfqx 随后

## 四、升级铁律

1. 一次一队，改完 build 验证再进下一队（跨大版本中途停 = 制造新不统一）
2. 全部精确版本号，不用 `^`/`~`
3. 升完在本文档第三节勾进度，commit message 注明批次
4. 组件库：基线统一 Element Plus，既有例外（xfjz TDesign / xfhj antd）记档不换
