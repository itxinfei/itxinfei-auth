# 心飞权限（itxinfei-auth）设计语言基线

> 真源：本文件是 `itxinfei-auth-ui` 的唯一设计口径。颜色、字号、间距、圆角、阴影、组件接线在此定死；页面只准引用令牌，不准自造值。
>
> 修订顺序：先改本文件 → 再改 `src/tokens.css` → 再改页面。

## 1. 现状与目标（必须先看这段）

`itxinfei-auth-ui` 的令牌文件**已经建好但没接线**，这是当前最需要收口的技术债：

| 文件 | 状态 | 说明 |
|---|---|---|
| `src/tokens.css` | 存在，但**全项目无任何 import** | 品牌色 `#F74346` 定义在此，实际不生效 |
| `src/theme/lib-bridge.css` | 存在，但**全项目无任何 import** | 内含 `--el-color-primary: var(--brand)`，因 `--brand` 未定义而失效 |
| `src/main.ts` | 只 import `element-plus/dist/index.css` 与 `@/styles/index.scss` | 当前主色实际是 Element Plus 默认蓝 |

结论：**现在写新页面，主色会落在组件库默认蓝上，与品牌红不一致。** 接线前排期须先完成 §6 的三步。

## 2. 令牌

### 2.1 品牌色

| 令牌 | 值 | 用途 | 备注 |
|---|---|---|---|
| `--brand` | `#F74346` | 主按钮、选中态、主链接 | 白字 3.9:1，仅 ≥16px/600 文字或纯图形 |
| `--brand-strong` | `#D62F32` | 正文级品牌文字、小字号按钮底 | 白字 4.6:1，达 AA（派生值，按对比度计算得出） |
| `--brand-hover` | `#FF6F72` | 悬停 | |
| `--brand-active` | `#DB3235` | 按压 | |
| `--brand-tint` | `#FFEFEC` | 选中底、标签底 | 不承载大段文字 |
| `--brand-ring` | `rgba(247,67,70,.18)` | 聚焦环 | 2px，不加粗描边 |

### 2.2 中性色

| 令牌 | 值 | 用途 |
|---|---|---|
| `--text-title` | `#191919` | 标题 |
| `--text-body` | `#595959` | 正文 |
| `--text-caption` | `#999999` | 仅辅助信息，不承载正文（白底 2.8:1，不达 AA） |
| `--surface-page` | `#FAFAFA` | 页面背景 |
| `--surface-card` | `#FFFFFF` | 卡片 |
| `--line` | `#E8E8E8` | 描边、分割线 |
| `--fill-hover` | `#F5F5F5` | 悬停底 |

侧栏深色底 `#262729`（现有布局实测值），归属 `--surface-sunken`，只用于侧栏与顶栏，不用于内容区。

### 2.3 语义色

| 令牌 | 值 |
|---|---|
| `--state-success` | `#27BA9B` |
| `--state-warning` | `#FFAB2E` |
| `--state-danger` | `#E34D59` |
| `--state-info` | `#0398FF` |

状态含义全站唯一：待处理 = warning / 进行中 = brand / 已完成 = success / 异常 = danger。

### 2.4 字号、间距、圆角、阴影

- 字号：`24 / 20 / 16 / 14 / 13 / 12`（px），正文不小于 12px。
- 字族：`"PingFang SC","Microsoft YaHei",system-ui,-apple-system,sans-serif`；数字用等宽数字。
- 间距只有 6 档：`4 / 8 / 12 / 16 / 24 / 32`。
- 圆角：标签 4、输入与按钮 6、卡片 12、胶囊 999。
- 阴影：卡片 `0 1px 2px rgba(16,24,40,.06)`；浮层 `0 8px 24px -12px rgba(16,24,40,.18)`。二选一，不叠加。

## 3. 组件库接线

- Element Plus 2.14.9：只改它自己的 `--el-*` 变量，通过 `lib-bridge.css` 指向 `var(--brand)`；**不在页面覆盖 `.el-xxx` 内部类**。
- 禁止新增 `:deep()` 穿透，禁止 `!important`；组件不满足需求就包一层项目组件。
- 布局壳（`src/layout/**`）已稳定，改壳需单独一轮回归，不随业务页面一起改。

## 4. 技术栈（实测）

Vue 3.5.46 / Element Plus 2.14.9 / Pinia 4.1.0 / Vite 8.4.1 / TypeScript 6.0.3。
入口 `src/main.ts`；全局样式入口 `src/styles/index.scss`（`@use` 侧栏与按钮两个局部，变量由 vite `additionalData` 注入）。

## 5. 禁止清单

渐变文字、紫蓝渐变按钮、毛玻璃滥用、emoji 当图标、假状态徽章与闪烁小圆点、卡片套卡片超两层、左侧彩色竖条强调、所有元素同一圆角、编造数据冒充真实、模板内联 `style="..."`、`:deep()` 穿透、`!important`、页面裸 hex、标尺外散值。

## 6. 接线待办（按顺序做）

1. `src/main.ts` 在 `element-plus/dist/index.css` 之后 `import '@/tokens.css'`。
2. 紧随其后 `import '@/theme/lib-bridge.css'`，让 `--el-color-primary` 接到 `var(--brand)`。
3. 跑一遍主要页面截图，确认主按钮由默认蓝变为品牌红；未变说明 import 顺序被样式覆盖，先查顺序不加 `!important`。

## 7. 验收门禁

- 样式守卫：本次新增裸色、裸 px、`!important` 为 0。
- 布局门禁：1280 / 1366 / 1440 / 1920 四档 `document.body.scrollWidth <= window.innerWidth`；表格 `scrollWidth === clientWidth`，操作列不被遮挡。
- 五态齐全：空态、加载态、错误态、超长文本、超多数据。
- 侧栏断点：≥1280 常显，<1280 才允许折叠成图标栏。