# 心飞通用权限系统（xfqx）文档站

> 仓库 README 讲「怎么跑」，这里给出线上入口与能力地图。本项目为个人学习归档，不授予任何许可，请勿用于商业用途。

## 线上入口

| 内容 | 地址 |
|---|---|
| 源码（Gitee） | <https://gitee.com/itxinfei/xfqx> |
| 源码镜像（GitHub） | <https://github.com/itxinfei/xfqx> |
| 项目官网 | <https://itxinfei.github.io/xfqx/>（GitHub Pages · 海外稳）<br>Cloudflare Pages · 项目名 `xfqx`（域名部署后回填） |
| API 文档 | <https://itxinfei.github.io/xfqx/api.html> |
| 文档站 | <https://itxinfei.github.io/xfqx/doc.html> |

命名约定：GitHub Pages 仓与 Cloudflare Pages 项目都用仓库缩写 `xfqx`（历史名称 pinda-authority，仓库内模块、包名与应用名已统一改为 xfqx）。两站内容一致，按网络选一个打得开的。

## 这套东西解决什么问题

企业项目几乎都要做一遍用户权限、认证鉴权、加解密、XSS 防跨站。这个项目把它抽成通用能力，两件事同时成立：

- **权限管理**：用户、部门、岗位、角色、菜单，全部经网关统一鉴权。
- **开发框架**：数据库、缓存、日志、表单验证、对象转换、防注入、接口文档等公共组件已封装。

## 能力地图

| 层 | 内容 |
|---|---|
| 权限对象 | 用户、部门、岗位、角色、菜单（5 类） |
| 公共组件 | `xfqx-tools-*` 11 个：基础配置、实体上下文、数据源与数据权限、对象转换、缓存、JWT、日志、Knife4j、用户上下文、表单校验、XSS 防护 |
| 服务 | `xfqx-gateway`（8760，网关统一入口，上下文 `/api`）、`xfqx-auth-server`（8764，权限服务） |
| 前端 | `xfqx-ui`（Vue 2 + vue-cli，默认 8080） |

## 技术栈

Spring Boot 2.2.2 + Spring Cloud Hoxton.SR1、Zuul、Nacos 1.1.4、MyBatis-Plus、JWT（RSA）、Redis + J2Cache、Swagger2 + Knife4j、Vue 2。

环境要求：JDK 1.8+、Maven 3.3+、MySQL 5.6+、Redis 4.0+、Node 11.3+。

## 本地起起来的四步

1. **起 Nacos 并导入配置**：启动 Nacos 1.1.4，新建命名空间记下 ID，导入仓库根目录 `nacos_config.zip`，改 `xfqx-parent/pom.xml` 里三个 Nacos 属性。
2. **生成 RSA 密钥对**：`openssl genrsa -out pri.key 2048` / `openssl rsa -in pri.key -pubout -out pub.key`，按 README 表格放到三个指定目录。
3. **建库导数据**：库名 `xfqx-auth`（带连字符，建库语句加反引号），导入 `xfqx_auth.sql` 与 `xfqx_goods_info.sql`。
4. **编译、启动、开前端**：`mvn clean package -DskipTests`；先起 `xfqx-auth-server.jar` 再起 `xfqx-gateway.jar`；前端进 `xfqx-ui` 执行 `npm install` 与 `npm run dev`。

演示账号 `xfqx / xfqx123` 仅用于本地联调，不要带到任何公网环境。

## 许可

本仓库为个人学习归档，**不授予任何许可**，请勿用于商业用途。原始代码著作权归原作者／原课程机构，归属声明见仓库 NOTICE。关联仓库：[心飞物流 pinda-tms](https://gitee.com/itxinfei/pinda-tms)。

## 内部资料边界

完整课程讲义《品达通用权限系统讲义.md》、配图 `img/` 与两个依赖 jar（`bce-java-sdk`、`fastdfs-client`）仅保留在本地工作区，不随站点公开；线上访问这些路径会被 302 回首页。
