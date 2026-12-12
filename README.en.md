# Xinfei Authority (itxinfei-auth)

[中文](README.md) · English

Almost every enterprise project rebuilds user permissions, authentication, encryption and XSS protection from scratch — the same thinking every time. This project extracts that layer into reusable capability, usable either as a permission middle platform or as a microservice scaffold.

Two things hold at once:

- **Permission management** — users, departments, positions, roles and menus, all authorised through the gateway
- **Development framework** — database, cache, logging, form validation, object mapping, injection protection and API documentation already packaged

## Tech stack

Spring Boot 4.0.10, Spring Cloud 2025.1.5, Spring Cloud Alibaba 2025.1.0.0, Spring Cloud Gateway (WebFlux), Nacos 3.3.1, MyBatis-Plus 3.5.18.1, JWT with RSA asymmetric signing (jjwt 0.13.0), Redis 8.10.3 + J2Cache, springdoc 3.2.1, Vue 3.5.46 + Vite 8.4.1 + TypeScript (`itxinfei-auth-ui`)

Runtime: JDK 25, Maven 3.9+, Node 24.16.0.

## Getting started

Nacos is the only required middleware; service ports, data sources and the JWT key path live in the configuration centre. Create the config sets (`common.yml`, `redis.yml`, `mysql.yml` plus each service's own yml) in your namespace, then point the three properties in `itxinfei-auth-parent/pom.xml` at your own environment. Full steps, service ports and demo accounts are in the [Chinese README](README.md).

## License

No license is granted — see [NOTICE](NOTICE). The repository also carries an `LICENSE` file with the Apache License 2.0 text inherited from the original project; it contradicts the NOTICE and is treated as a legacy file to be removed.
## Contact

Questions, bug reports, cooperation and commercial licensing — reach me directly:

- Email: [itxinfei@gmail.com](mailto:itxinfei@gmail.com)
- QQ: 747011882 · QQ group: [661543188](https://qm.qq.com/cgi-bin/qm/qr?k=gNgch-wCkfUu-QbI7DZSudrax2BN7vY0)
- WeChat official account: 心飞为你飞 · scan to follow
  <img src="docs/心飞为你飞.jpg" alt="Xinfei WeChat official account QR code" width="160">
- Gitee: [gitee.com/itxinfei](https://gitee.com/itxinfei) · GitHub: [github.com/itxinfei](https://github.com/itxinfei)