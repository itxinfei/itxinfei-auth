<p align="center"><img src="docs/brand/banner.png" alt="ITXINFEI AUTHORITY" width="100%"/></p>

<h1 align="center">ITXINFEI Authority</h1>

<p align="center">
  <b>A unified Spring Cloud authority foundation: users / departments / positions / roles / menus with gateway-wide authentication, JWT tokens and XSS protection — usable both as a permission middle platform and a microservice scaffold</b><br/>
  12 tables, 250 Java files, 66 frontend pages, 11 shared components; Spring Boot 4.0.10 + Spring Cloud 2025.1.5 + Spring Cloud Alibaba 2025.1.0.0
</p>

<p align="center">
  <b>GitHub Pages</b>　
  <a href="https://itxinfei.github.io/itxinfei-auth/"><b>🌐 Home</b></a> ·
  <a href="https://itxinfei.github.io/itxinfei-auth/demo/admin/"><b>🖥 Admin Demo</b></a> ·
  <a href="https://itxinfei.github.io/itxinfei-auth/demo/tenant/"><b>🏢 Tenant Console Demo</b></a> ·
  <a href="https://itxinfei.github.io/itxinfei-auth/demo/apps/"><b>🔌 App Integration Demo</b></a>
</p>

<p align="center">
  <b>Cloudflare</b>　
  <a href="https://itxinfei-auth.pages.dev/"><b>🌐 Home</b></a> ·
  <a href="https://itxinfei-auth.pages.dev/demo/admin/"><b>🖥 Admin Demo</b></a> ·
  <a href="https://itxinfei-auth.pages.dev/demo/tenant/"><b>🏢 Tenant Console Demo</b></a> ·
  <a href="https://itxinfei-auth.pages.dev/demo/apps/"><b>🔌 App Integration Demo</b></a>
</p>

<p align="center">
  <a href="https://gitee.com/itxinfei/itxinfei-auth" target="_blank">Gitee</a> ·
  <a href="https://github.com/itxinfei/itxinfei-auth" target="_blank">GitHub</a> ·
  <a href="https://gitee.com/itxinfei/itxinfei-auth/releases">Releases</a>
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

<p align="center"><a href="README.md">简体中文</a> · <b>English</b></p>

<p align="center"><sub>The demos are static mock data and do not call a real backend. Entry code <code>itxinfei</code> (identical on Cloudflare and GitHub Pages); demo account <code>admin / 123456</code> is prefilled — just click login on each portal. A full backend deployment follows the "Quick start" section. GitHub Pages is the backup mirror.</sub></p>

---

> Copyright of this repository belongs to the original author / course institution; see [NOTICE](NOTICE). The project has been renamed to "ITXINFEI Authority" and maintained under the personal unified technical baseline.

> **What it is**: a Spring Cloud permission scaffold that packages user, department, position, role and menu management together with gateway-wide authentication, JWT tokens and XSS protection into a reusable base. The same base can host multiple business systems in parallel.

Related repository: ITXINFEI Logistics TMS <https://gitee.com/itxinfei/itxinfei-logistics>

```bash
git clone https://gitee.com/itxinfei/itxinfei-auth.git
# GitHub mirror: https://github.com/itxinfei/itxinfei-auth
```

<sub>Gitee and GitHub repository names are both <code>itxinfei-auth</code> (historical name pinda-authority); the Cloudflare Pages project is also <code>itxinfei-auth</code>, domain itxinfei-auth.pages.dev.</sub>

## 1. The problem it solves

Every enterprise project rebuilds user permissions, authentication, encryption and XSS protection from scratch — the same thinking every time. This project extracts that layer into reusable capability, usable either as a permission middle platform or as a microservice scaffold.

Two things hold at once:

- **Permission management** — users, departments, positions, roles and menus, all authorised through the gateway
- **Development framework** — database, cache, logging, form validation, object mapping, injection protection and API documentation already packaged

## Key numbers

The figures below come from the repository source and configuration and are verifiable (structural counts, not load-test results):

- Gateway port **8760** (context path `/api`), admin UI port **5202**
- Parent project inherits **Spring Boot 4.0.10**
- **4** applications: gateway, authority service, sample goods service, admin UI

## 2. Business architecture

![](docs/img/1581494294533.png)

## 3. Technical architecture

![](docs/img/1581494316483.png)

## 4. Tech stack

| Layer | Selection |
| --- | --- |
| Framework | Spring Boot 4.0.10 + Spring Cloud 2025.1.5 + Spring Cloud Alibaba 2025.1.0.0 |
| Gateway | Spring Cloud Gateway (WebFlux stack; legacy Zuul removed) |
| Registry & config | Nacos 3.3.1 |
| Persistence | MyBatis-Plus 3.5.18.1 (`mybatis-plus-spring-boot4-starter`) |
| Tokens | JWT with RSA asymmetric signing (jjwt 0.13.0) |
| Cache | Redis 8.10.3 + J2Cache |
| API docs | springdoc 3.2.1 (OpenAPI 3; legacy Swagger2 + Knife4j removed) |
| Frontend | Vue 3.5.46 + Vite 8.4.1 + TypeScript 6.0.3 (`itxinfei-auth-ui`) |
| Runtime | JDK 25 / Node 24.16.0 |

## 5. Environment requirements

- JDK 25 (Maven compiles with `release=25`; 21 and below are unsupported)
- Maven 3.9+
- MySQL 8.4.13
- Redis 8.10.3
- Nacos 3.3.1 (single node is enough)
- Node 24.16.0 (see `.nvmrc`)

## 6. Quick start

### 1. Start Nacos and create config sets

Nacos is the only required middleware; service ports, data sources and the JWT key path all live in the configuration centre.

1. Start Nacos 3.3.1 and open `http://127.0.0.1:8848/nacos`
2. Create a namespace and note its **namespace ID** (not the name)
3. Inside the namespace create config sets: `common.yml`, `redis.yml`, `mysql.yml`, plus each service's own `yml` (data source, Redis address and `server.port` live there)

> Boot 4 compatible config-set source files (zuul routes rewritten to gateway routes) are in `scripts/nacos-config-boot4/`, six files in total (common/redis/mysql + three service configs). Publish them to the Nacos namespace. The gateway port 8760 and the `/api` prefix are written in `itxinfei-auth-apps/itxinfei-auth-gateway/src/main/resources/application.yml` (`spring.webflux.base-path`); the authority and goods service ports are decided by the Nacos config sets. Note that Spring Cloud 2025 removed the bootstrap context; all three services use `spring.config.import` to explicitly pull Nacos config.

4. Change the three properties in `itxinfei-auth-parent/pom.xml` to point at your environment:

```xml
<pom.nacos.ip>127.0.0.1</pom.nacos.ip>
<pom.nacos.port>8848</pom.nacos.port>
<pom.nacos.namespace>your-namespace-id</pom.nacos.namespace>
```

> `mysql.yml` and `redis.yml` are local environment configs (data source, Redis address) — fill them in for your own environment; they contain no cloud credentials.

### 2. Generate an RSA key pair

JWT uses RSA asymmetric signing: the private key signs, the public key verifies; the gateway also uses another key pair to decrypt the frontend-encrypted password. Keys are not committed; generate them once locally after cloning:

```bash
openssl genrsa -out pri.key 2048
openssl rsa -in pri.key -pubout -out pub.key
```

Place the two files as follows:

| Location | Files |
| --- | --- |
| `itxinfei-auth-tools/itxinfei-auth-tools-jwt/src/main/resources/` | `pri.key`, `pub.key` |
| `itxinfei-auth-apps/itxinfei-auth-auth/itxinfei-auth-auth-server/src/main/resources/client/` | `pri.key`, `pub.key` |
| `itxinfei-auth-apps/itxinfei-auth-gateway/src/main/resources/client/` | `pub.key` |

Missing keys cause startup failures reading `pri.key` / `pub.key`, or password decryption errors at login.

### 3. Create the database

The SQL files are Navicat-exported table structures without a CREATE DATABASE statement; create the database first and then import (the database name is arbitrary but must match the `url` in Nacos `mysql.yml`; table names are fixed as `pd_auth_*` / `pd_goods_*`):

```bash
mysql -u root -p -e "CREATE DATABASE \`itxinfei-auth\` DEFAULT CHARSET utf8mb4"
mysql -u root -p itxinfei-auth < itxinfei-auth_auth.sql
mysql -u root -p itxinfei-auth < itxinfei-auth_goods_info.sql
```

Data source and Redis addresses are changed in Nacos `mysql.yml`, `redis.yml` and the service config sets; restart services after editing.

### 4. Build and start

```bash
mvn clean package -DskipTests
```

Start services in order (config is pulled from Nacos, so make sure the config sets exist first):

```bash
java -jar itxinfei-auth-apps/itxinfei-auth-auth/itxinfei-auth-auth-server/target/itxinfei-auth-auth-server.jar
java -jar itxinfei-auth-apps/itxinfei-auth-gateway/target/itxinfei-auth-gateway.jar
```

Frontend:

```bash
cd itxinfei-auth-ui
npm install
npm run dev
```

## 7. Services and ports

| App | Port | Notes |
| --- | --- | --- |
| itxinfei-auth-gateway | 8760 | Gateway, single entry, context path `/api` (`spring.webflux.base-path`) |
| itxinfei-auth-auth-server | See Nacos config set | Authority service; port lives in config centre, no source file in repo |
| itxinfei-auth-goods-server | See Nacos config set | Goods service (sample business) |
| itxinfei-auth-ui | 5202 | Admin UI (`server.port` in `vite.config.ts`) |

## 8. Module structure

```
itxinfei-auth                       # Aggregator (repo itxinfei-auth, historical name pinda-authority)
├── itxinfei-auth-parent              # Parent: inherits spring-boot-starter-parent 4.0.10, manages deps and Nacos params
├── itxinfei-auth-apps                # Applications
│   ├── itxinfei-auth-auth            # Authority service (entity + server)
│   ├── itxinfei-auth-gateway         # Gateway service (Spring Cloud Gateway)
│   └── itxinfei-auth-goods           # Goods service (sample business)
├── itxinfei-auth-tools               # Shared components
│   ├── itxinfei-auth-tools-common    # Base config, unified exceptions, constants
│   ├── itxinfei-auth-tools-core      # Base entities, context, distributed lock, tree
│   ├── itxinfei-auth-tools-databases # Data source, data permissions, query conditions
│   ├── itxinfei-auth-tools-dozer     # Object mapping
│   ├── itxinfei-auth-tools-j2cache   # Cache
│   ├── itxinfei-auth-tools-jwt       # JWT signing and verification
│   ├── itxinfei-auth-tools-log       # Log entities, events, interceptors
│   ├── itxinfei-auth-tools-swagger2  # springdoc (OpenAPI 3) docs
│   ├── itxinfei-auth-tools-user      # Current logged-in user context
│   ├── itxinfei-auth-tools-validator # Form validation
│   └── itxinfei-auth-tools-xss       # XSS injection protection
├── itxinfei-auth-ui                  # Admin frontend (Vue 3 + Vite)
└── itxinfei-auth-demo                # Component samples (j2cache / knife4j / swagger, Boot 2 historical demos, not built)
```

## 9. Demo accounts

Demo accounts available after local initialization (from the `pd_auth_user` table in `itxinfei-auth_auth.sql`), for local integration only — never bring them to any public environment:

- Accounts: `itxinfei-auth` (super admin) · `test` · `manong`
- Initial password: `xfqx123` (stored as a salted hash in the database; login was not live-verified in this review)

## Screenshots

> The following are real screenshots of the repo's bundled online demo (`docs/demo/`, static mock data, no real backend), captured with Chrome on 2026-12-15 without retouching.

<div align="center">
<img src="docs/screenshots/demo-admin-01.png" alt="Admin console · Dashboard" width="100%">
</div>

<p align="center"><sub>Admin console · Dashboard</sub></p>

<div align="center">
<img src="docs/screenshots/demo-admin-02.png" alt="User center · User management" width="100%">
</div>

<p align="center"><sub>User center · User management</sub></p>

<div align="center">
<img src="docs/screenshots/demo-admin-03.png" alt="Permission management · Role management" width="100%">
</div>

<p align="center"><sub>Permission management · Role management</sub></p>

<div align="center">
<img src="docs/screenshots/demo-admin-04.png" alt="Developer tools · Operation logs" width="100%">
</div>

<p align="center"><sub>Developer tools · Operation logs</sub></p>

## 10. License

Copyright of this repository belongs to the original author / course institution. **No license is granted**; do not use it for commercial purposes. See [NOTICE](NOTICE) for the original attribution.

> Note: the repository root also carries a `LICENSE` file containing the full Apache License 2.0 text inherited from the original project, which conflicts with the "no license granted" statement above. The later, explicit [NOTICE](NOTICE) prevails; `LICENSE` is a legacy file pending cleanup.

## Contact

Technical questions, bug reports, cooperation and closed-source commercial licensing — reach me directly:

- Email: [itxinfei@gmail.com](mailto:itxinfei@gmail.com)
- QQ: 747011882 · QQ group: [661543188](https://qm.qq.com/cgi-bin/qm/qr?k=gNgch-wCkfUu-QbI7DZSudrax2BN7vY0)
- WeChat official account: 心飞为你飞 · scan to follow
  <img src="docs/心飞为你飞.jpg" alt="ITXINFEI WeChat official account QR code" width="160">
- Gitee: [gitee.com/itxinfei](https://gitee.com/itxinfei) · GitHub: [github.com/itxinfei](https://github.com/itxinfei)
