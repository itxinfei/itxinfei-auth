<p align="center"><img src="docs/brand/banner.png" alt="心飞权限 · ITXINFEI AUTHORITY" width="100%"/></p>

<h1 align="center">心飞权限</h1>

<p align="center">
  <b>Spring Cloud 统一权限底座：用户 / 部门 / 岗位 / 角色 / 菜单 + 网关统一鉴权、JWT 令牌、XSS 防护，权限中台与微服务脚手架两用</b><br/>
  12 张数据表、250 个 Java 文件、66 个前端页面、11 个公共组件，Spring Boot 4.0.10 + Spring Cloud 2025.1.5 + Spring Cloud Alibaba 2025.1.0.0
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

<p align="center"><sub>演示站为静态 mock 数据，不对接真实后端；入口访问码 <code>itxinfei</code>（Cloudflare 与 GitHub Pages 一致），演示账号 <code>admin / 123456</code> 已预填，各端登录页直接点「登录」即可。完整后端需按「六、快速开始」本地部署。GitHub Pages 为备用镜像。</sub></p>

---

> 本仓库代码著作权归原作者／原课程机构所有，归属说明见 [NOTICE](NOTICE)。项目已更名为「心飞权限系统」，纳入个人统一技术基线维护。

> **定位（是什么）**：一套 Spring Cloud 权限脚手架，把用户、部门、岗位、角色、菜单管理与网关统一鉴权、JWT 令牌、XSS 防护封装成通用底座，同一套底座可以挂多个业务系统并行开发。

关联仓库：心飞物流 TMS <https://gitee.com/itxinfei/itxinfei-logistics>

```bash
git clone https://gitee.com/itxinfei/itxinfei-auth.git
# GitHub 镜像：https://github.com/itxinfei/itxinfei-auth
```

<sub>Gitee 与 GitHub 仓名统一为 <code>itxinfei-auth</code>（历史名称 pinda-authority）；Cloudflare Pages 项目名同为 <code>itxinfei-auth</code>，域名 itxinfei-auth.pages.dev。</sub>

## 一、它解决什么问题

企业项目几乎都要做一遍用户权限、认证鉴权、加解密、XSS 防跨站，思路差不多但每个项目都重写一遍，纯属浪费。这个项目把这部分抽成通用能力：既可以当权限中台，也可以当微服务开发脚手架。

两件事同时成立：

- **权限管理**：用户、部门、岗位、角色、菜单，全部经网关统一鉴权
- **开发框架**：数据库、缓存、日志、表单验证、对象转换、防注入、接口文档等公共组件已封装

## 关键数字

以下数字来自仓库源码与配置，可核对（结构统计，非压测数据）：

- 网关端口 **8760**（上下文路径 `/api`），管理端端口 **5202**
- 父工程继承 **Spring Boot 4.0.10**
- **4** 个应用：网关、权限服务、示例商品服务、管理端

## 二、业务架构

![](docs/img/1581494294533.png)

## 三、技术架构

![](docs/img/1581494316483.png)

## 四、技术栈

| 层 | 选型 |
| --- | --- |
| 框架 | Spring Boot 4.0.10 + Spring Cloud 2025.1.5 + Spring Cloud Alibaba 2025.1.0.0 |
| 网关 | Spring Cloud Gateway（WebFlux 栈，原 Zuul 已移除） |
| 注册与配置 | Nacos 3.3.1 |
| 持久层 | MyBatis-Plus 3.5.18.1（`mybatis-plus-spring-boot4-starter`） |
| 令牌 | JWT（RSA 非对称签名，jjwt 0.13.0） |
| 缓存 | Redis 8.10.3 + J2Cache |
| 接口文档 | springdoc 3.2.1（OpenAPI 3，原 Swagger2 + Knife4j 已移除） |
| 前端 | Vue 3.5.46 + Vite 8.4.1 + TypeScript 6.0.3（`itxinfei-auth-ui`） |
| 运行时 | JDK 25 / Node 24.16.0 |

## 五、环境要求

- JDK 25（Maven 以 `release=25` 编译，21 及以下不支持）
- Maven 3.9+
- MySQL 8.4.13
- Redis 8.10.3
- Nacos 3.3.1（单机即可）
- Node 24.16.0（见 `.nvmrc`）

## 六、快速开始

### 1. 起 Nacos 并建配置集

Nacos 是唯一必需的中间件，服务端口、数据源、JWT 密钥路径都在配置中心里。

1. 启动 Nacos 3.3.1，访问 `http://127.0.0.1:8848/nacos`
2. 新建命名空间，记下**命名空间 ID**（不是名称）
3. 在命名空间内创建配置集：`common.yml`、`redis.yml`、`mysql.yml`，以及各服务自身的 `yml`（数据源、Redis 地址、`server.port` 都在这里）

> Boot 4 兼容的配置集源文件（Boot 4 兼容版，zuul 路由已改写为 gateway 路由）放在 `scripts/nacos-config-boot4/`，共 6 份（common/redis/mysql + 三服务各自配置），发布到 Nacos 命名空间即可。网关端口默认 8760、`/api` 前缀写在 `itxinfei-auth-apps/itxinfei-auth-gateway/src/main/resources/application.yml` 里（`spring.webflux.base-path`）；权限服务与商品服务的端口由 Nacos 配置集决定。注意 Spring Cloud 2025 已移除 bootstrap 上下文，三服务均用 `spring.config.import` 显式声明 Nacos 配置拉取。

4. 改 `itxinfei-auth-parent/pom.xml` 里三个属性，指向你自己的环境：

```xml
<pom.nacos.ip>127.0.0.1</pom.nacos.ip>
<pom.nacos.port>8848</pom.nacos.port>
<pom.nacos.namespace>你的命名空间ID</pom.nacos.namespace>
```

> `mysql.yml`、`redis.yml` 是本地环境配置（数据源、Redis 地址），按自己环境填；不含任何云厂商凭据。

### 2. 生成 RSA 密钥对

JWT 用 RSA 非对称签名，私钥签发、公钥验签；网关还要用另一对密钥解密前端的加密密码。密钥不入库，首次拉代码后本地生成一次：

```bash
openssl genrsa -out pri.key 2048
openssl rsa -in pri.key -pubout -out pub.key
```

生成的两个文件分别放到：

| 位置 | 文件 |
| --- | --- |
| `itxinfei-auth-tools/itxinfei-auth-tools-jwt/src/main/resources/` | `pri.key`、`pub.key` |
| `itxinfei-auth-apps/itxinfei-auth-auth/itxinfei-auth-auth-server/src/main/resources/client/` | `pri.key`、`pub.key` |
| `itxinfei-auth-apps/itxinfei-auth-gateway/src/main/resources/client/` | `pub.key` |

漏放会启动报 `pri.key` / `pub.key` 读取失败，或登录时密码解密异常。

### 3. 建库

SQL 是 Navicat 导出的纯表结构，不含建库语句，先建库再导入（库名可自定，须与 Nacos 里 `mysql.yml` 的 `url` 一致；表名固定为 `pd_auth_*` / `pd_goods_*`）：

```bash
mysql -u root -p -e "CREATE DATABASE \`itxinfei-auth\` DEFAULT CHARSET utf8mb4"
mysql -u root -p itxinfei-auth < itxinfei-auth_auth.sql
mysql -u root -p itxinfei-auth < itxinfei-auth_goods_info.sql
```

数据源、Redis 地址在 Nacos 的 `mysql.yml`、`redis.yml` 和各服务配置集里改，改完重启服务生效。

### 4. 编译与启动

```bash
mvn clean package -DskipTests
```

按顺序起服务（配置从 Nacos 拉，先担保配置已建好）：

```bash
java -jar itxinfei-auth-apps/itxinfei-auth-auth/itxinfei-auth-auth-server/target/itxinfei-auth-auth-server.jar
java -jar itxinfei-auth-apps/itxinfei-auth-gateway/target/itxinfei-auth-gateway.jar
```

前端：

```bash
cd itxinfei-auth-ui
npm install
npm run dev
```

## 七、服务与端口

| 应用 | 端口 | 说明 |
| --- | --- | --- |
| itxinfei-auth-gateway | 8760 | 网关，统一入口，上下文路径 `/api`（`spring.webflux.base-path`） |
| itxinfei-auth-auth-server | 见 Nacos 配置集 | 权限服务，端口写在配置中心，仓库内无源文件 |
| itxinfei-auth-goods-server | 见 Nacos 配置集 | 商品服务（示例业务） |
| itxinfei-auth-ui | 5202 | 管理端（`vite.config.ts` 的 `server.port`） |

## 八、模块结构

```
itxinfei-auth                       # 聚合工程（仓库 itxinfei-auth，历史名称 pinda-authority）
├── itxinfei-auth-parent              # 父工程：继承 spring-boot-starter-parent 4.0.10，管依赖与 Nacos 参数
├── itxinfei-auth-apps                # 应用
│   ├── itxinfei-auth-auth            # 权限服务（entity + server）
│   ├── itxinfei-auth-gateway         # 网关服务（Spring Cloud Gateway）
│   └── itxinfei-auth-goods           # 商品服务（示例业务）
├── itxinfei-auth-tools               # 公共组件
│   ├── itxinfei-auth-tools-common    # 基础配置、统一异常、常量
│   ├── itxinfei-auth-tools-core      # 基础实体、上下文、分布式锁、树
│   ├── itxinfei-auth-tools-databases # 数据源、数据权限、查询条件
│   ├── itxinfei-auth-tools-dozer     # 对象转换
│   ├── itxinfei-auth-tools-j2cache   # 缓存
│   ├── itxinfei-auth-tools-jwt       # JWT 签发与验签
│   ├── itxinfei-auth-tools-log       # 日志实体、事件、拦截器
│   ├── itxinfei-auth-tools-swagger2  # springdoc（OpenAPI 3）文档
│   ├── itxinfei-auth-tools-user      # 当前登录用户上下文
│   ├── itxinfei-auth-tools-validator # 表单校验
│   └── itxinfei-auth-tools-xss       # XSS 防注入
├── itxinfei-auth-ui                  # 管理端前端（Vue 3 + Vite）
└── itxinfei-auth-demo                # 组件示例（j2cache / knife4j / swagger，Boot 2 历史示例，不参与构建）
```

## 九、演示账号

本地环境初始化后可用的演示账号（来自 `itxinfei-auth_auth.sql` 的 `pd_auth_user` 表），仅用于本地联调，不要带到任何公网环境：

- 账号：`itxinfei-auth`（超级管理员）· `test` · `manong`
- 初始密码：`xfqx123`（库中为加盐哈希，未在本次核实中实测登录）

## 界面截图

> 以下为仓库自带在线演示站（`docs/demo/`，静态演示数据，不对接真实后端）的真实运行截图，2026-12-15 用 Chrome 实拍，未做修饰。

<div align="center">
<img src="docs/screenshots/demo-admin-01.png" alt="管理后台 · 工作台" width="100%">
</div>

<p align="center"><sub>管理后台 · 工作台</sub></p>

<div align="center">
<img src="docs/screenshots/demo-admin-02.png" alt="用户中心 · 用户管理" width="100%">
</div>

<p align="center"><sub>用户中心 · 用户管理</sub></p>

<div align="center">
<img src="docs/screenshots/demo-admin-03.png" alt="权限管理 · 角色管理" width="100%">
</div>

<p align="center"><sub>权限管理 · 角色管理</sub></p>

<div align="center">
<img src="docs/screenshots/demo-admin-04.png" alt="开发者工具 · 操作日志" width="100%">
</div>

<p align="center"><sub>开发者工具 · 操作日志</sub></p>

## 十、许可

本仓库代码著作权归原作者／原课程机构，**不授予任何许可**，请勿用于商业用途。原始代码归属声明见 [NOTICE](NOTICE)。

> 注意：仓库根目录另有原始项目带入的 `LICENSE`（Apache License 2.0 全文），与本节的「不授予许可」声明相互冲突。以时间更晚、表述明确的 [NOTICE](NOTICE) 为准；`LICENSE` 属于历史遗留文件，待清理。

## 联系

技术问题、bug 反馈、合作与闭源商用授权，都可以直接找我：

- 邮箱：[itxinfei@gmail.com](mailto:itxinfei@gmail.com)
- QQ：747011882 · QQ 群：[661543188](https://qm.qq.com/cgi-bin/qm/qr?k=gNgch-wCkfUu-QbI7DZSudrax2BN7vY0)
- 微信公众号：心飞为你飞 · 扫码关注
  <img src="docs/心飞为你飞.jpg" alt="心飞为你飞 公众号二维码" width="160">
- Gitee：[gitee.com/itxinfei](https://gitee.com/itxinfei) · GitHub：[github.com/itxinfei](https://github.com/itxinfei)

## 商业交付方案

本仓源码以 Apache-2.0 协议开源，可自由修改与商用，不收授权费。若需要在此基础上部署上线、按你的业务改造，或由我方承担交付，请先看方案：

- [在线查看方案](docs/paid/商业交付方案-auth.md)　|　[下载 Word 版](docs/paid/商业交付方案-auth.docx)
- 咨询与报价：itxinfei@gmail.com
