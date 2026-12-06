# Xinfei Authority (xfqx)

[中文](README.md) · English

Almost every enterprise project rebuilds user permissions, authentication, encryption and XSS protection from scratch — the same thinking every time. This project extracts that layer into reusable capability, usable either as a permission middle platform or as a microservice scaffold.

Two things hold at once:

- **Permission management** — users, departments, positions, roles and menus, all authorised through the gateway
- **Development framework** — database, cache, logging, form validation, object mapping, injection protection and API documentation already packaged

## Tech stack

Spring Boot 2.2.2, Spring Cloud Hoxton.SR1, Zuul gateway, Nacos 1.1.4, MyBatis-Plus, JWT with RSA asymmetric signing, Redis + J2Cache, Swagger2 + Knife4j, Vue 2 + vue-cli (`pd-authority-ui`)

## Getting started

Nacos is the only required middleware; service ports, data sources and the JWT key path live in the configuration centre. Import `nacos_config.zip`, then point the three properties in `pd-parent/pom.xml` at your own environment. Full steps, service ports and demo accounts are in the [Chinese README](README.md).

## License

Apache License 2.0 — see [LICENSE](LICENSE).
## Contact

Questions, bug reports, cooperation and commercial licensing — reach me directly:

- Email: [747011882@qq.com](mailto:747011882@qq.com)
- QQ: 747011882 · QQ group: [661543188](https://qm.qq.com/cgi-bin/qm/qr?k=gNgch-wCkfUu-QbI7DZSudrax2BN7vY0)
- WeChat official account: 心飞为你飞 · scan to follow
  <img src="docs/心飞为你飞.jpg" alt="Xinfei WeChat official account QR code" width="160">
- Gitee: [gitee.com/itxinfei](https://gitee.com/itxinfei) · GitHub: [github.com/itxinfei](https://github.com/itxinfei)