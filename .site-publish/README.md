# 心飞权限系统（itxinfei-auth）文档站

> 仓库 README 讲「怎么跑」，这里给出线上入口与能力地图。本仓库代码著作权归原作者／原课程机构，不授予任何许可，请勿用于商业用途。

## 线上入口

| 内容 | 地址 |
|---|---|
| 源码（Gitee） | <https://gitee.com/itxinfei/itxinfei-auth> |
| 源码镜像（GitHub） | <https://github.com/itxinfei/itxinfei-auth> |
| 项目官网 | <https://itxinfei.github.io/itxinfei-auth/> · <https://itxinfei-xfqx.pages.dev/itxinfei-auth/> |
| API 文档 | <https://itxinfei.github.io/itxinfei-auth/api.html> |
| 文档站 | <https://itxinfei.github.io/itxinfei-auth/doc.html> |

命名约定：GitHub Pages 仓与 Cloudflare Pages 项目都用仓库缩写 `itxinfei-auth`（历史名称 pinda-authority，仓库内模块、包名与应用名已统一改为 itxinfei-auth）。

## 这套东西解决什么问题

企业项目几乎都要做一遍用户权限、认证鉴权、加解密、XSS 防跨站。这个项目把它抽成通用能力，两件事同时成立：

- **权限管理**：用户、部门、岗位、角色、菜单，全部经网关统一鉴权。
- **开发框架**：数据库、缓存、日志、表单验证、对象转换、防注入、接口文档等公共组件已封装。

## 能力地图

| 层 | 内容 |
|---|---|
| 权限对象 | 用户、部门、岗位、角色、菜单（5 类） |
| 公共组件 | `itxinfei-auth-tools-*` 11 个：基础配置、实体上下文、数据源与数据权限、对象转换、缓存、JWT、日志、springdoc 文档、用户上下文、表单校验、XSS 防护 |
| 服务 | `itxinfei-auth-gateway`（8760，网关统一入口，`spring.webflux.base-path=/api`）、`itxinfei-auth-auth-server`（端口在 Nacos 配置集，仓库内无源文件） |
| 前端 | `itxinfei-auth-ui`（Vue 3.5.46 + Vite 8.4.1 + TS，dev 端口 5202） |

## 技术栈

Spring Boot 4.0.10 + Spring Cloud 2025.1.5 + Spring Cloud Alibaba 2025.1.0.0、Spring Cloud Gateway（WebFlux）、Nacos 3.3.1、MyBatis-Plus 3.5.18.1、JWT（RSA，jjwt 0.13.0）、Redis 8.10.3 + J2Cache、springdoc 3.2.1、Vue 3 + Vite。

环境要求：JDK 25、Maven 3.9+、MySQL 8.4.13、Redis 8.10.3、Nacos 3.3.1、Node 24.16.0。

## 本地起起来的四步

1. **起 Nacos 并建配置集**：启动 Nacos 3.3.1，新建命名空间记下 ID，在命名空间内建 `common.yml`、`redis.yml`、`mysql.yml` 及各服务配置集（仓库内不再保存配置包），改 `itxinfei-auth-parent/pom.xml` 里三个 Nacos 属性。
2. **生成 RSA 密钥对**：`openssl genrsa -out pri.key 2048` / `openssl rsa -in pri.key -pubout -out pub.key`，按 README 表格放到三个指定目录。
3. **建库导数据**：库名可自定，须与 Nacos 的 `mysql.yml` 一致；表名固定 `pd_auth_*` / `pd_goods_*`，导入 `itxinfei-auth_auth.sql` 与 `itxinfei-auth_goods_info.sql`。
4. **编译、启动、开前端**：`mvn clean package -DskipTests`；先起 `itxinfei-auth-auth-server.jar` 再起 `itxinfei-auth-gateway.jar`；前端进 `itxinfei-auth-ui` 执行 `npm install` 与 `npm run dev`。

演示账号 `itxinfei-auth` / `xfqx123`（另有 `test`、`manong`）仅用于本地联调，不要带到任何公网环境。

## 许可

本仓库代码著作权归原作者／原课程机构，**不授予任何许可**，请勿用于商业用途。归属声明见仓库 NOTICE。关联仓库：[心飞物流](https://gitee.com/itxinfei/itxinfei-logistics)。

## 内部资料边界

完整课程讲义《心飞权限系统讲义.md》、配图 `img/` 与两个依赖 jar（`bce-java-sdk`、`fastdfs-client`）仅保留在本地工作区，不随站点公开；线上访问这些路径会被 302 回首页。
