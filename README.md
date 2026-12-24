<p align="center"><img src="docs/brand/banner.png" alt="心飞权限 · ITXINFEI AUTHORITY" width="100%"/></p>

<h1 align="center">心飞权限</h1>

<p align="center">
  <b>Spring Cloud 统一权限底座：用户 / 部门 / 岗位 / 角色 / 菜单 + 网关统一鉴权、JWT 令牌、XSS 防护，权限中台与微服务脚手架两用</b><br/>
  网关 + 权限服务 + 示例商品服务 + Vue3 管理端，Spring Boot 4.0.10 + Spring Cloud 2025.1.5 + Spring Cloud Alibaba 2025.1.0.0
</p>

<p align="center">
  <b>GitHub Pages</b>　
  <a href="https://itxinfei.github.io/itxinfei-auth/"><b>🌐 官网</b></a> ·
  <a href="https://itxinfei.github.io/itxinfei-auth/demo/admin/"><b>🖥 运营后台演示</b></a> ·
  <a href="https://itxinfei.github.io/itxinfei-auth/demo/tenant/"><b>🏢 租户控制台演示</b></a> ·
  <a href="https://itxinfei.github.io/itxinfei-auth/demo/apps/"><b>🔌 应用接入演示</b></a>
</p>

<p align="center">
  <b>Cloudflare</b>　
  <a href="https://itxinfei-auth.pages.dev/"><b>🌐 官网</b></a> ·
  <a href="https://itxinfei-auth.pages.dev/demo/admin/"><b>🖥 运营后台演示</b></a> ·
  <a href="https://itxinfei-auth.pages.dev/demo/tenant/"><b>🏢 租户控制台演示</b></a> ·
  <a href="https://itxinfei-auth.pages.dev/demo/apps/"><b>🔌 应用接入演示</b></a>
</p>

<p align="center">
  <a href="https://gitee.com/itxinfei/itxinfei-auth" target="_blank">Gitee</a> ·
  <a href="https://github.com/itxinfei/itxinfei-auth" target="_blank">GitHub</a> ·
  <a href="https://gitee.com/itxinfei/itxinfei-auth/releases">版本发布</a>
</p>

<p align="center">
  <a href="https://gitee.com/itxinfei/itxinfei-auth/stargazers"><img src="https://gitee.com/itxinfei/itxinfei-auth/badge/star.svg?theme=gvp" alt="star"></a>
  <a href="https://gitee.com/itxinfei/itxinfei-auth/members"><img src="https://gitee.com/itxinfei/itxinfei-auth/badge/fork.svg?theme=gvp" alt="fork"></a>
</p>

<p align="center">
  <img src="docs/badges/jdk.svg" alt="Java 25"/>
  <img src="docs/badges/spring-boot.svg" alt="Spring Boot 4.0.10"/>
  <img src="docs/badges/spring-cloud.svg" alt="Spring Cloud 2025.1.5"/>
  <img src="docs/badges/spring-cloud-alibaba.svg" alt="Spring Cloud Alibaba 2025.1.0.0"/>
</p>

<p align="center"><b>简体中文</b> · <a href="README.en.md">English</a></p>

<p align="center"><sub>演示站为静态 mock 数据，不对接真实后端；入口访问码 <code>itxinfei</code>（Cloudflare 与 GitHub Pages 一致），运营后台 / 租户控制台 / 应用接入均为 <code>admin / 123456</code> 已预填，点登录即可进入。完整后端需按「启动」本地部署。GitHub Pages 为备用镜像。</sub></p>

> ⚠️ **许可与归属（务必先读）**：本仓是**个人学习归档**，原始代码（结构、业务代码、SQL、文档与图片）著作权归原作者／原课程机构所有。[`NOTICE`](NOTICE) 明确声明**不授予任何许可（No license granted）**，请勿用于商业用途、二次发行、对外付费服务或作为自有项目交付；根目录 [`LICENSE`](LICENSE) 是原始项目带入的 Apache-2.0 全文，与 NOTICE 冲突，**以表述更明确、时间更晚的 NOTICE 为准**。本仓作者仅对自行改写、新增的内容保留权利。详见[授权与联系](#授权与联系)。

---

> **⚠️ 先说清楚：克隆下来跑不起来是正常的**
>
> 本仓库只开放源码，不含建库脚本。数据库表结构与初始化数据随商业授权 / 私有化部署交付，克隆后启动连不上数据源属于预期现象，不是文件漏传。
>
> - **只想知道长什么样** → 点上面的演示地址，静态 mock 数据，不用装任何东西。
> - **要能真跑起来** → 拿预置虚拟机镜像（数据库、缓存、注册中心、消息队列全部配好，导入即用），或走私有化交付同时获取建库脚本。
> - **只想读代码、看架构** → 完全不受影响。
>
> 联系方式见文末。

## 60 秒看懂

企业项目几乎都要重做一遍用户权限、认证鉴权、加解密与 XSS 防护，思路相近却每个项目重写。心飞权限把这部分抽成通用底座，**同一套底座可以挂多个业务系统并行开发**，同时承担两种角色：

- **权限中台**：用户、部门、岗位、角色、菜单、资源统一管理，请求经网关统一鉴权，JWT（RSA 非对称签名）签发与验签。
- **微服务开发脚手架**：数据库、缓存、日志、表单校验、对象转换、分布式锁、数据权限、防注入、接口文档等公共组件已封装在 `itxinfei-auth-tools` 的 11 个模块里。

技术上是 Spring Cloud 2025.1.5 + Spring Cloud Alibaba 2025.1.0.0 的真实微服务形态：Spring Cloud Gateway（WebFlux）网关、Nacos 注册与配置、OpenFeign 调用、Redis + J2Cache 缓存、MyBatis-Plus 持久层、springdoc OpenAPI 3 文档；前端是 Vue 3.5 + Vite 8 + TypeScript 6 + Element Plus + Pinia 的管理端。

| 你关心的事 | 心飞权限怎么处理 |
| --- | --- |
| 每个业务系统都要重做登录鉴权 | 网关统一鉴权 + JWT（RSA），权限服务签发，业务服务只认令牌 |
| 用户 / 角色 / 菜单 / 部门 / 岗位分散 | 权限服务统一建模，管理端可视化配置，网关按资源拦截 |
| 公共能力重复造轮子 | tools 下 11 个组件模块：common / core / databases / dozer / j2cache / jwt / log / swagger2 / user / validator / xss |
| 想先看界面又不想起 Nacos / MySQL | `docs/demo/` 三端静态 mock（运营后台 / 租户控制台 / 应用接入），访问码 `itxinfei` |
| 想跑真实微服务 | 按「启动」建 Nacos 配置集、生成 RSA 密钥、导入 SQL、分步构建 |

> 这是一套**学习归档 + 脚手架参考工程**，不是可直接商用交付的产品；在线演示为静态 mock，真实鉴权、密钥与中间件需本地部署，且**商用前必须先解决原代码授权问题**（见[边界](#边界)）。

---

## 三条主线

```text
鉴权主线  管理端(5202) → 网关 gateway(8760, /api, JWT 校验/路由/限流) → 权限服务 auth-server（登录签发 RSA JWT、用户/角色/菜单）
                                                                      → Redis（缓存/验证码）· MySQL（pd_auth_* 表）· Nacos（注册/配置）
权限主线  admin 后台 → 用户 / 部门 / 岗位 / 角色 / 菜单 / 资源 → 网关统一鉴权 + tools-databases 数据权限 + tools-xss 防注入
工程主线  parent(纯父 POM) + apps(auth-auth / gateway / auth-goods) + tools(11 组件) + ui(Vue3 管理端) + demo(3 个历史示例，不参与主构建)
```

以上是模块职责与调用关系的梳理；网关过滤器、JWT 验签、数据权限与 XSS 过滤的运行时行为未在完整 Nacos / MySQL / Redis 环境做端到端验证，见[边界](#边界)。

---

## 关键数字

| 指标 | 结果 | 口径 |
| --- | --- | --- |
| 启动类 | **5 个** | 3 个主服务（auth-server、gateway、goods-server）+ 2 个 demo 示例（knife4j-demo、swagger-demo 的 `SwaggerApplication`），2026-12-19 实测 |
| Java 源文件 | **250 个** | 不含 `target/`，2026-12-19 实测 |
| Controller / Mapper | **19 个 / 12 个** | `*Controller.java`、`*Mapper.java` 实测 |
| 公共组件模块 | **11 个** | `itxinfei-auth-tools` 下 common / core / databases / dozer / j2cache / jwt / log / swagger2 / user / validator / xss |
| 数据库脚本 | **11 + 1 张表 / 248 + 2 条 INSERT** | `itxinfei_auth.sql`（权限库，52KB，11 表 248 条）+ `itxinfei_goods_info.sql`（示例商品库，1 表 2 条），2026-12-19 实测 |
| 前端工程 | **1 个（113 个 `.vue`）** | `itxinfei-auth-ui`（包名 `itxinfei-auth-admin`）：views 66 个页面 + components 35 + layout 11 + 根组件 |
| 在线演示端 | **3 个** | 运营后台 admin / 租户控制台 tenant / 应用接入 apps，均为静态 mock |
| 端口 | 网关 **8760**（`/api`）· 管理端 **5202** | auth-server、goods-server 端口由 Nacos 配置集下发，仓库内无 `server.port` |
| 技术基线 | **Boot 4.0.10 / SC 2025.1.5 / SCA 2025.1.0.0** | JDK 25 · Node 24.16.0 · MyBatis-Plus 3.5.18.1 |
| 构建记录 | 历史编译 **BUILD SUCCESS** | 2026-12-06 留存 `compile-tools.log` / `compile-auth.log` / `compile-gw.log` 均成功（`*.log` 已 gitignore）；本轮未在完整中间件环境启动服务 |

<sub>数字来自仓库源码、SQL、`package.json` 与历史编译日志，是工程结构统计，不是性能压测数据；在线演示只证明界面，不证明后端。旧版 README 头部曾写「12 张数据表」，本次实测 `itxinfei_auth.sql` 为 11 个 `CREATE TABLE`，以脚本为准。</sub>

---

## 为什么选它

| 差异点 | 做到什么 |
| --- | --- |
| **权限模型完整** | 用户、部门、岗位、角色、菜单、资源六类核心对象，网关统一鉴权 + 数据权限 |
| **真实微服务栈** | Spring Cloud Gateway（WebFlux，原 Zuul 已移除）+ Nacos 注册配置 + OpenFeign + Redis/J2Cache + MyBatis-Plus |
| **安全能力成体系** | JWT RSA 非对称签名（私钥签发、公钥验签）、前端加密密码解密、XSS 防注入、表单校验、统一异常 |
| **公共组件齐全** | 11 个 tools 模块覆盖缓存、日志、对象转换、分布式锁、当前用户上下文、数据权限、接口文档等 |
| **管理端工程化** | Vue 3.5 + Vite 8 + TypeScript 6 + Element Plus + Pinia + vue-i18n，含 35 个公共组件与 11 个布局组件 |
| **三端可点演示** | `docs/demo/` 覆盖运营后台、租户控制台、应用接入，不起后端即可看原型 |
| **教学资料完整** | [`docs/心飞权限系统讲义.md`](docs/心飞权限系统讲义.md)、[`docs/模块与接口.md`](docs/模块与接口.md)、`docs/img/` 课程架构图与自研文档站 [`docs/api.html`](docs/api.html) / [`docs/doc.html`](docs/doc.html) |

<details>
<summary>展开：模块结构与前端明细</summary>

### 后端模块（根目录无聚合 `pom.xml`，`itxinfei-auth-parent` 为纯父 POM）

| 目录 | 职责 |
| --- | --- |
| `itxinfei-auth-parent` | 父工程，继承 `spring-boot-starter-parent:4.0.10`，管理依赖版本与 Nacos 参数（`packaging=pom`，无聚合 module） |
| `itxinfei-auth-apps/itxinfei-auth-auth` | 权限服务（entity + server，`AuthorityApplication`） |
| `itxinfei-auth-apps/itxinfei-auth-gateway` | 网关服务（`GatewayServerApplication`，端口 8760，`/api`） |
| `itxinfei-auth-apps/itxinfei-auth-goods` | 示例商品服务（`GoodsServerApplication`，演示业务接入） |
| `itxinfei-auth-tools` | 11 个公共组件模块（见上） |
| `itxinfei-auth-demo` | j2cache / knife4j / swagger 三个历史示例，**不参与主工程构建** |

### 前端

| 目录 | 包名 | 技术栈 | 说明 |
| --- | --- | --- | --- |
| `itxinfei-auth-ui` | `itxinfei-auth-admin` | Vue 3.5.46 · Vite 8.4.1 · TypeScript 6.0.3 · Element Plus 2.14.9 · Pinia 4.1.0 · vue-router 5.6.0 · vue-i18n 11.4.16 · Axios · ECharts | 管理端，`npm run dev`（端口 5202） |

</details>

---

## 界面

> ⚠️ 以下为仓库自带静态演示站 `docs/demo/` 的 **mock 截图**（2026-12-15 用 Chrome 实拍），数据全为前端假数据，**不对接真实后端、非 192.168.20.88 运行环境**；真实用户、角色与菜单需后端部署后替换。租户控制台与应用接入端暂无截图。

<table>
<tr>
<td align="center" width="50%">
  <img src="docs/screenshots/demo-admin-01.png" alt="管理后台工作台" width="100%" style="border:1px solid #e5e7eb;border-radius:6px;"/>
  <br/><sub><b>运营后台 · 工作台</b> · 静态 mock</sub>
</td>
<td align="center" width="50%">
  <img src="docs/screenshots/demo-admin-02.png" alt="用户管理" width="100%" style="border:1px solid #e5e7eb;border-radius:6px;"/>
  <br/><sub><b>用户中心 · 用户管理</b></sub>
</td>
</tr>
<tr>
<td align="center" width="50%">
  <img src="docs/screenshots/demo-admin-03.png" alt="角色管理" width="100%" style="border:1px solid #e5e7eb;border-radius:6px;"/>
  <br/><sub><b>权限管理 · 角色管理</b></sub>
</td>
<td align="center" width="50%">
  <img src="docs/screenshots/demo-admin-04.png" alt="操作日志" width="100%" style="border:1px solid #e5e7eb;border-radius:6px;"/>
  <br/><sub><b>开发者工具 · 操作日志</b></sub>
</td>
</tr>
</table>

完整可点界面见[在线演示](https://itxinfei-auth.pages.dev/demo/)。

---

## 架构

```text
接入层   管理端 itxinfei-auth-ui（Vue3，dev 5202）· 在线 demo 三端（静态 mock）
网关层   itxinfei-auth-gateway（Spring Cloud Gateway / WebFlux，8760，base-path=/api）
         └─ JWT 校验 · 路由转发 · 限流/跨域 · 前端加密密码解密
认证层   itxinfei-auth-auth-server（登录签发 RSA JWT · 用户/部门/岗位/角色/菜单/资源）
业务层   itxinfei-auth-goods-server（示例商品服务，演示 Feign 接入）
支撑层   itxinfei-auth-tools（common/core/databases/dozer/j2cache/jwt/log/swagger2/user/validator/xss）
数据层   MySQL（pd_auth_* / pd_goods_* 表）· Redis + J2Cache · Nacos（注册 + 配置）
```

<p align="center">
  <img src="docs/img/1581494294533.png" alt="业务架构（课程原始图）" width="88%"/>
  <br/><sub>业务架构 · 课程原始图（历史资料，可能与当前 Boot 4 实现存在差异）</sub>
</p>

<p align="center">
  <img src="docs/img/1581494316483.png" alt="技术架构（课程原始图）" width="88%"/>
  <br/><sub>技术架构 · 课程原始图（历史资料，可能与当前 Boot 4 实现存在差异）</sub>
</p>

<details>
<summary>展开：配置与口径说明</summary>

- **Nacos 是唯一必需的中间件**：服务端口、数据源、Redis、JWT 密钥路径都在 Nacos 配置集里；`itxinfei-auth-auth-server` 与 `itxinfei-auth-goods-server` 的 `application.yml` 不写 `server.port`，端口由配置中心下发。
- Spring Cloud 2025 已移除 bootstrap 上下文，三个服务均通过 `spring.config.import` 显式拉取 Nacos 配置；网关端口 8760 与 `/api` 前缀写在网关 `application.yml`（`spring.webflux.base-path`）。
- 网关 `application.yml` 含 Nacos 地址 / 命名空间的环境变量占位（`${itxinfei-auth.nacos.ip}` 等）与开发默认命名空间，部署时必须替换为自己的 Nacos。
- `docs/itxinfei-architecture.svg` 内容与本仓实际模块不符（文本串为 callcenter 仓的 `3.0.7-itxinfei-callcenter-boot4`、`itxinfei-upms` 等），**本 README 不引用该图**，待清理或按当前模块重绘；架构以上面的文字分层与 `docs/img/` 课程图为准。

</details>

---

## 技术栈

| 层 | 选型（版本以 `pom.xml` / `package.json` 实测为准） |
| --- | --- |
| 后端 | JDK 25（`release=25` 编译）· Spring Boot **4.0.10** · Spring Cloud **2025.1.5** · Spring Cloud Alibaba **2025.1.0.0** |
| 网关 | Spring Cloud Gateway（WebFlux 栈，原 Zuul 已移除） |
| 注册 / 配置 | Nacos 3.3.1（注册中心 + 配置中心，`spring.config.import`） |
| 服务调用 | Spring Cloud OpenFeign |
| 持久层 | MyBatis-Plus 3.5.18.1（`mybatis-plus-spring-boot4-starter`）· MySQL 驱动 |
| 缓存 | Redis + J2Cache（`itxinfei-auth-tools-j2cache`） |
| 令牌 | JWT（RSA 非对称签名，jjwt；私钥签发、公钥验签） |
| 接口文档 | springdoc OpenAPI 3（`itxinfei-auth-tools-swagger2`）；**Knife4j 仅存在于不参与主构建的 `itxinfei-auth-demo/knife4j-demo`（4.5.0）** |
| 安全 / 公共 | XSS 防护（tools-xss）· 表单校验（tools-validator）· 数据权限（tools-databases）· 分布式锁 / 树（tools-core）· 对象转换（tools-dozer）· 日志（tools-log） |
| 前端 | Vue 3.5.46 · Vite 8.4.1 · TypeScript 6.0.3 · Element Plus 2.14.9 · Pinia 4.1.0 · vue-router 5.6.0 · vue-i18n 11.4.16 · Axios · ECharts |
| 构建 / 部署 | Maven 多模块（父 POM + apps + tools）· 两个服务 Dockerfile（auth-server、gateway）· GitHub Actions 仅 `deploy-cf-pages.yml`（官网部署，无后端编译 CI） |

<sub>版本取自根 / 各模块 `pom.xml` 与 `itxinfei-auth-ui/package.json`（2026-12-19 实测）；MySQL、Redis、Nacos 运行版本以部署手册与现场环境为准。</sub>

---

## 启动

**前置环境**：JDK 25（21 及以下不支持 `release=25`）、Maven 3.9+、MySQL 8.4+、Redis 8.x、Nacos 3.3.1（单机即可）、Node 24.16.0（根 `.nvmrc` 已固化）。

**第 1 步：起 Nacos 并建配置集。**

1. 启动 Nacos 3.3.1，访问 `http://127.0.0.1:8848/nacos`（默认账号 `nacos/nacos`，生产必须改）。
2. 新建命名空间，记下**命名空间 ID**（不是名称）。
3. 在命名空间内创建配置集：`common.yml`、`redis.yml`、`mysql.yml`，以及网关、权限服务、商品服务各自的配置（数据源、Redis 地址、`server.port` 都在配置中心）。Boot 4 兼容版配置集源文件（zuul 路由已改写为 gateway 路由）放在 `scripts/nacos-config-boot4/`，共 6 份（common / redis / mysql + 三服务配置），发布到 Nacos 即可。
4. 修改 `itxinfei-auth-parent/pom.xml` 三个属性指向自己的环境：`pom.nacos.ip`、`pom.nacos.port`、`pom.nacos.namespace`。

> `mysql.yml`、`redis.yml` 是本地环境配置，按自己环境填写；仓库不含任何云厂商凭据。

**第 2 步：生成 RSA 密钥对。** JWT 用 RSA 非对称签名，网关还用另一对密钥解密前端加密密码；密钥不入库，首次拉代码后本地生成：

```bash
openssl genrsa -out pri.key 2048
openssl rsa -in pri.key -pubout -out pub.key
```

按旧文档放置（漏放会启动报 `pri.key` / `pub.key` 读取失败或登录密码解密异常）：

| 位置 | 文件 |
| --- | --- |
| `itxinfei-auth-tools/itxinfei-auth-tools-jwt/src/main/resources/` | `pri.key`、`pub.key` |
| `itxinfei-auth-apps/itxinfei-auth-auth/itxinfei-auth-auth-server/src/main/resources/client/` | `pri.key`、`pub.key` |
| `itxinfei-auth-apps/itxinfei-auth-gateway/src/main/resources/client/` | `pub.key` |

**第 3 步：建库并导入 SQL。** SQL 为 Navicat 导出的表结构 + 种子数据，**不含 `CREATE DATABASE`**，先建库再导入（库名自定，须与 Nacos `mysql.yml` 的 `url` 一致；表名保留历史前缀 `pd_auth_*` / `pd_goods_*`）：

```bash
mysql -u root -p -e "CREATE DATABASE \`itxinfei-auth\` DEFAULT CHARACTER SET utf8mb4;"
mysql -u root -p itxinfei-auth < itxinfei_auth.sql
mysql -u root -p itxinfei-auth < itxinfei_goods_info.sql
```

**第 4 步：构建后端。** 注意**仓库根目录没有聚合 `pom.xml`**，`itxinfei-auth-parent` 是 `packaging=pom`、无 module 的纯父 POM，不能在根目录直接 `mvn package`。按依赖顺序构建：

```bash
# 1) 先把父 POM 安装到本地仓库
mvn -f itxinfei-auth-parent/pom.xml -DskipTests install
# 2) 再构建公共组件 tools（在 itxinfei-auth-tools 各模块 / IDE Maven 面板按依赖顺序 install）
# 3) 最后构建 apps 下的 auth-server、gateway、goods-server
mvn -f itxinfei-auth-apps/itxinfei-auth-gateway/pom.xml -DskipTests package
```

2026-12-06 留存的 `compile-tools.log`、`compile-auth.log`、`compile-gw.log` 均为 **BUILD SUCCESS**（`*.log` 已被 `.gitignore` 忽略，非交付物）；2026-12-19 本轮对 `itxinfei-auth-gateway` 执行 `mvn -DskipTests compile` 亦 **EXIT=0**（依赖本地仓库已安装的 parent / tools）。服务运行仍需 Nacos / MySQL / Redis，首次启动以各服务日志为准。

**第 5 步：按顺序启动服务**（配置从 Nacos 拉，先确保配置集已建好）：

```bash
# 权限服务（端口见 Nacos 配置集）
java -jar itxinfei-auth-apps/itxinfei-auth-auth/itxinfei-auth-auth-server/target/itxinfei-auth-auth-server.jar
# 网关（8760，/api）
java -jar itxinfei-auth-apps/itxinfei-auth-gateway/target/itxinfei-auth-gateway.jar
# 商品示例服务（可选，端口见 Nacos）
java -jar itxinfei-auth-apps/itxinfei-auth-goods/itxinfei-auth-goods-server/target/itxinfei-auth-goods-server.jar
```

也可在 IDE 分别运行 `AuthorityApplication`、`GatewayServerApplication`、`GoodsServerApplication`。

**第 6 步：启动管理端前端。**

```bash
cd itxinfei-auth-ui
npm install
npm run dev      # 默认 5202，代理目标取自环境变量 VITE_APP_DEV_REQUEST_DOMAIN_PREFIX
```

生产构建使用 `npm run build`（另有 `build:docker` / `build:stage` 脚本）。

**配置替换提醒：** Nacos 地址 / 命名空间 / 账号、MySQL 与 Redis 地址口令、RSA 密钥、网关跨域与密钥路径均为开发默认值，部署必须替换；不要把真实密钥与口令提交进仓库，开发默认口令不得直接用于生产。

**只想看界面、不起后端：** 直接访问[在线演示](https://itxinfei-auth.pages.dev/demo/)，入口访问码 `itxinfei`（Cloudflare 与 GitHub Pages 一致）；运营后台 / 租户控制台 / 应用接入均为 `admin / 123456` 已预填，直接点「登录」即可（静态演示不校验密码），所有写操作只在前端模拟。

> 以上步骤依据 `pom.xml`、各服务 `application.yml`、`scripts/nacos-config-boot4/`、SQL 与 `package.json` 整理；Nacos 配置集内容、RSA 密钥与服务端口需在本地实际生成 / 确认，首次启动请以各服务日志为准。

---

## 文档与资源

| 内容 | 位置 |
| --- | --- |
| 在线演示（运营后台 / 租户控制台 / 应用接入） | [`docs/demo/`](docs/demo/)（部署产物见官网 `/demo/`） |
| 运营后台截图（4 张） | [`docs/screenshots/`](docs/screenshots/) |
| 课程原始架构图（历史资料） | [`docs/img/1581494294533.png`](docs/img/1581494294533.png) · [`docs/img/1581494316483.png`](docs/img/1581494316483.png) |
| 权限系统讲义 | [`docs/心飞权限系统讲义.md`](docs/心飞权限系统讲义.md) |
| 模块与接口说明 | [`docs/模块与接口.md`](docs/模块与接口.md) |
| 自研文档站（GFM 查看器） | [`docs/api.html`](docs/api.html) · [`docs/doc.html`](docs/doc.html) |
| 官网静态产物（Astro 构建） | [`docs/index.html`](docs/index.html)（源码在 Astro 母版工程，勿手改构建产物） |
| 权限库 / 商品示例库脚本 | [`itxinfei_auth.sql`](itxinfei_auth.sql) · [`itxinfei_goods_info.sql`](itxinfei_goods_info.sql) |
| Nacos 配置集源（Boot 4 兼容） | `scripts/nacos-config-boot4/`（6 份，发布到 Nacos） |
| 归属与许可声明 | [`NOTICE`](NOTICE)（**以本文件为准**）· [`LICENSE`](LICENSE)（历史遗留 Apache-2.0 全文，与 NOTICE 冲突） |
| 商业交付方案 | [`docs/paid/商业交付方案-auth.md`](docs/paid/商业交付方案-auth.md)　|　[Word 版](docs/paid/商业交付方案-auth.docx) |
| 贡献 / 行为 / 安全 / 变更 | [`CONTRIBUTING.md`](CONTRIBUTING.md) · [`CODE_OF_CONDUCT.md`](CODE_OF_CONDUCT.md) · [`SECURITY.md`](SECURITY.md) · [`CHANGELOG.md`](CHANGELOG.md) |
| 公众号二维码 | [`docs/心飞为你飞.jpg`](docs/心飞为你飞.jpg) |
| 关联仓库 | 心飞物流 TMS [`itxinfei-logistics`](https://gitee.com/itxinfei/itxinfei-logistics) |

---

## 边界

诚实说清楚，免得你踩坑：

- **许可与版权是首要边界**：本仓为个人学习归档，原始代码著作权归原作者／原课程机构，[`NOTICE`](NOTICE) 明确**不授予任何许可**，禁止商用、二次发行、对外付费服务或作为自有项目交付；根 [`LICENSE`](LICENSE) 的 Apache-2.0 全文是原始项目带入的历史遗留文件，与 NOTICE 冲突，**以 NOTICE 为准**。本仓作者仅对自行改写、新增内容保留权利。任何商业闭源使用、二次分发或交付前，必须先联系作者确认权利归属与授权范围，不能默认按 Apache-2.0 商用。
- **教学 / 脚手架参考，非生产就绪产品**：`docs/demo/` 三端为静态 mock，不连网关与权限服务，不能验证真实登录、JWT 签发、鉴权拦截与数据权限；未做生产级压测与安全审计。
- **部署依赖较重**：Nacos 是必需中间件，auth-server / goods-server 端口与数据源在配置中心下发，RSA 密钥需本地生成并放到指定目录，Nacos 配置集需按 `scripts/nacos-config-boot4/` 自建；仓库未提供 docker-compose 编排（仅 auth-server、gateway 两个 Dockerfile），GitHub Actions 仅部署官网、无后端编译 CI。
- **架构图资产有误**：[`docs/itxinfei-architecture.svg`](docs/itxinfei-architecture.svg) 文本串为 callcenter 仓内容（`3.0.7-itxinfei-callcenter-boot4`、`itxinfei-upms` 等），与本仓实际模块不符，本 README 不引用；`docs/img/` 下两张架构图为课程历史资料，可能与当前 Boot 4 / Spring Cloud 2025 实现存在差异，架构以本文字分层与 `pom.xml` 为准。
- **历史命名与账号**：仓库历史名为 `pinda-authority`（现统一 `itxinfei-auth`，Cloudflare 项目同名）；数据库表保留 `pd_auth_*` / `pd_goods_*` 历史前缀。本地后端初始化账号 `itxinfei-auth`（超管）/ `test` / `manong`，初始密码 `xfqx123` 为库中加盐哈希、**本次未实测登录**，切勿带到公网；在线演示的 `admin / 123456` 仅为静态 mock。
- **组件口径**：主工程接口文档为 springdoc OpenAPI 3；`knife4j` 仅出现在不参与主构建的 `itxinfei-auth-demo/knife4j-demo`（4.5.0）。`itxinfei-auth-demo` 下 j2cache / knife4j / swagger 三个示例为历史演示，不参与主工程构建。
- **运行时未端到端验证**：JWT RSA 签发验签、网关过滤器、XSS 过滤、数据权限、Redis/J2Cache 缓存与 OpenFeign 调用均以代码与配置为准，未在完整环境做并发、安全与可靠性验证；接真实业务前请自行补齐。

---

## 开源版与商业交付

> 商业交付说明（模块划分、价格、工期与验收口径）：[在线查看方案](docs/paid/商业交付方案-auth.md)　|　[下载 Word 版](docs/paid/商业交付方案-auth.docx)

**先说清权利状态**：本仓是学习归档，原始代码**未授予开源 / 商用许可**（见 [`NOTICE`](NOTICE)）；根目录 Apache-2.0 格式的 [`LICENSE`](LICENSE) 为历史遗留冲突文件，以 NOTICE 为准。你可以在本地学习、研究与参考实现，但**不得直接商用、二次发行或作为自有项目交付**。若需要在本仓基础上做商业授权、闭源定制或由我方承担部署交付，请先邮件联系确认原代码权利与授权范围；下面的商业方案是交付说明模板，**不代表已自动获得原作者的商用授权**。

| 项目 | 学习归档版（本仓库） | 商业交付（需先确认授权） |
| --- | --- | --- |
| 权限底座 | 用户 / 角色 / 菜单 / 部门 / 岗位骨架与 tools 组件 | 按业务梳理权限模型、数据权限与多租户 |
| 网关与鉴权 | Gateway + JWT(RSA) + Nacos 示例 | 网关路由、统一登录、单点登录与密钥体系落地 |
| 前端 | Vue3 + Element Plus 管理端源码 | 品牌化、租户控制台 / 应用接入端定制 |
| 部署 | 本地分步启动说明 | Nacos / MySQL / Redis 编排、Docker 与 Nginx 部署 |
| 安全 | XSS / 校验 / 加密示例 | 安全加固、密钥管理、审计日志与合规评估 |
| 维护 | 自行维护 | 按年维护、升级与技术支持 |

常见合作方式：授权确认后的私有化部署、权限体系定制、微服务脚手架落地与按年维护。报价按模块与授权范围算，不按仓库算；咨询写明「auth 商业咨询」，说清使用场景、是否对外提供服务与是否需要原代码商用授权，我按此出方案与报价。

## 授权与联系

- **许可**：以 [`NOTICE`](NOTICE) 为准（个人学习归档，**不授予许可、禁止商用与二次发行**）；[`LICENSE`](LICENSE)（Apache-2.0 全文）为历史遗留冲突文件，待清理。
- 邮箱：[itxinfei@gmail.com](mailto:itxinfei@gmail.com)
- QQ：747011882 · QQ 群：[661543188](https://qm.qq.com/cgi-bin/qm/qr?k=gNgch-wCkfUu-QbI7DZSudrax2BN7vY0)
- 微信公众号：心飞为你飞（扫码关注）

<p align="center"><img src="docs/心飞为你飞.jpg" alt="心飞为你飞 公众号二维码" width="150"/></p>

- Gitee：[gitee.com/itxinfei/itxinfei-auth](https://gitee.com/itxinfei/itxinfei-auth)
- GitHub：[github.com/itxinfei/itxinfei-auth](https://github.com/itxinfei/itxinfei-auth)

---

## FAQ

**这个仓库到底是什么许可？能直接商用吗？**
以 [`NOTICE`](NOTICE) 为准：个人学习归档，原始代码著作权归原作者／课程机构，**不授予任何许可**，禁止商用、二次发行、对外付费服务或作为自有项目交付。根目录 [`LICENSE`](LICENSE) 虽是 Apache-2.0 全文，但属于原始项目带入的历史遗留文件，与 NOTICE 冲突；商业使用前必须联系作者确认授权。

**根目录为什么没有 `pom.xml`？怎么构建？**
`itxinfei-auth-parent` 是 `packaging=pom`、无聚合 module 的纯父 POM，根目录不能直接 `mvn package`。先 `mvn -f itxinfei-auth-parent/pom.xml -DskipTests install` 安装父 POM，再按依赖顺序构建 `itxinfei-auth-tools` 各组件与 `itxinfei-auth-apps` 下的 auth-server / gateway / goods-server（或在 IDE Maven 面板按模块构建）。

**auth-server / goods-server 的端口是多少？**
网关固定 **8760**（`/api`，`spring.webflux.base-path`），管理端 dev 端口 **5202**；权限服务与商品服务的 `server.port` 写在 Nacos 配置集里，仓库内没有本地端口，启动后以日志与 Nacos 配置为准。

**在线演示账号和本地后端账号是一回事吗？**
不是。在线 `docs/demo/` 是静态 mock，三端均为 `admin / 123456`（不校验密码）；本地后端初始化账号来自 `itxinfei_auth.sql` 的 `pd_auth_user` 表：`itxinfei-auth`（超管）/ `test` / `manong`，初始密码 `xfqx123`（加盐哈希，本次未实测登录），切勿用于公网。

**为什么 `docs/itxinfei-architecture.svg` 画的是 callcenter？**
该 SVG 内容串仓了（文本含 `3.0.7-itxinfei-callcenter-boot4`、`itxinfei-upms` 等不属于本仓的模块名），本 README 不引用它；当前架构以文字分层和 `docs/img/` 课程原始图为准，该 SVG 待清理或重绘。

**Knife4j 不是已经移除了吗？**
主工程接口文档是 springdoc OpenAPI 3（`itxinfei-auth-tools-swagger2`）；`knife4j` 依赖只出现在不参与主构建的 `itxinfei-auth-demo/knife4j-demo`（4.5.0）示例中，二者不冲突。

**历史仓名 `pinda-authority` 是什么？**
是本仓改名前的旧名，现统一为 `itxinfei-auth`（Gitee / GitHub / Cloudflare Pages 项目名一致）；数据库表仍保留 `pd_auth_*` / `pd_goods_*` 历史前缀，属于正常遗留。

**这套工程适合拿来做什么？**
适合学习 Spring Cloud 权限底座与微服务脚手架的组织方式（网关鉴权、JWT、Nacos、tools 组件、Vue3 管理端），可作为自研权限系统的参考；但因原始代码未授予商用许可，直接商用或二次分发前请先解决授权问题。

---

## 参与贡献

Issue 与 PR 都欢迎，方向先在 Issue 里聊清楚再动手。主分支统一为 `master`（不使用 `main`）；提交信息遵循 Conventional Commits（`type(scope): 中文简述`）。后端改动后按「启动」的分步方式构建相关模块，前端改动在 `itxinfei-auth-ui` 执行 `npm run build`。由于本仓原始代码的许可状态特殊（见 [`NOTICE`](NOTICE)），提交 PR 前请确认你有权贡献相关内容，并同意贡献内容以仓库现行许可声明为准；详见 [`CONTRIBUTING.md`](CONTRIBUTING.md)。

---

<p align="center"><sub>心飞权限 · JDK 25 · Spring Boot 4.0.10 · Spring Cloud 2025.1.5 · Spring Cloud Alibaba 2025.1.0.0 · 学习归档（许可以 NOTICE 为准）</sub></p>