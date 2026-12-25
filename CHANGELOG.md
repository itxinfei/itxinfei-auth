# 变更记录

格式：日期 | 模块 | 更新内容 | 开发者

2026-07-24 | 权限服务(pd-auth-server) | 修复登录认证未校验用户启用状态(status)，禁用账户现被正确拒绝(JWT_USER_ENABLED) | 心飞为你飞
2026-07-24 | 权限服务(pd-auth-server) | 接线密码错误次数与账户锁定：登录失败累加 password_error_num，达到阈值(5)锁定账户，成功登录重置计数 | 心飞为你飞
2026-07-24 | 权限服务(pd-auth-server) | 资源新增/修改/删除/级联删除时主动失效网关全局资源缓存(CacheKey.RESOURCE_NEED_TO_CHECK)，解决新增接口最长1小时不生效问题 | 心飞为你飞
2026-07-24 | 权限服务(pd-auth-server) | 修复登录验证码校验失败分支返回 success(null) 的死代码，改由全局异常处理器统一返回失败；登录失败透传具体原因(禁用/锁定/凭证错误) | 心飞为你飞
2026-07-24 | 网关(pd-gateway) | 修复 AccessFilter 在 userId 为 null 时 new Long(userId) 的 NPE，无 token 时统一返回 401 | 心飞为你飞
2026-07-24 | 网关(pd-gateway) | 抽取 URL 归一化逻辑到 BaseFilter.normalizeUri，避免忽略令牌判定与权限标识符计算两处逻辑分叉 | 心飞为你飞
2026-07-24 | 权限服务(pd-auth-server) | 密码锁定阈值由硬编码常量改为可配置项：新增 AuthorityProperties(pinda.authority.max-password-error-num，默认5)，通过 Nacos 可动态调整，无需改代码 | 心飞为你飞
2026-07-24 | 权限服务(pd-auth-server) | 修正 login() 错误透传的泛型类型不匹配(R<User> 误作 R<LoginDTO> 返回)，改为 R.fail(code,msg) 透传禁用/锁定/凭证错误的具体原因 | 心飞为你飞
2026-07-24 | 权限服务(pd-auth-server) | 修复菜单删除不级联子菜单导致孤儿数据：removeByIds 递归收集自身及全部子孙菜单 id 一并删除，并级联清理其关联资源(同步失效网关资源缓存) | 心飞为你飞
2026-12-01 | 全仓 | 项目整体更名为心飞权限（itxinfei-auth）：Java 包由原课程包名迁移为 com.itxinfei.auth、模块目录与 artifactId pd-*→itxinfei-auth-*、groupId 统一为 com.itxinfei.auth、前端工程 pd-authority-ui→itxinfei-auth-ui（含 views/components 下 pinda 目录）、库名与演示账号 itxinfei-auth/xfqx123、SQL 文件名 itxinfei-auth_auth.sql/itxinfei-auth_goods_info.sql；NOTICE、本变更记录与原历史讲义保留原作者溯源 | 心飞为你飞

## v1.0.1（2026-12-25）

### 修复

- fix: commons-lang3对齐3.21.0
- fix: 修正组件引用断链并清理旧代号 xfqx 产物
- fix: 站点演示账号与关联链接、logback 配置名去旧代号 xfqx
- fix: 默认密码常量去旧代号 xfqx
- fix: 清理旧代号，登录页与官网文案统一 itxinfei-auth

### 文档与维护

- docs: 官网与演示链接切换到 Cloudflare Pages
- chore: 补齐开源协作基建（CODEOWNERS / dependabot / 行为准则）
- docs(readme): 开头点明克隆后跑不起来是正常的，避免重复提问
- chore: 移除 goods 聚合 pom 的 maven.compiler 8 声明，随父 POM 按 JDK25 编译
- style: 字体栈统一 Noto Sans SC 优先，清理商业字体声明
- style: 全站字体改用免费可商用的思源黑体（Noto Sans SC），清除商业字体声明
- chore(auth): 迁入文档站数据生成脚本，路径改为相对脚本推导
- docs(auth): 重新生成文档站数据包，接口清单与根 README 同步
- chore: 删除前端源码内误留的旧 vue-cli 构建产物目录
- refactor: commons-lang 2.6 依赖切换为 commons-lang3
- chore: 忽略 publish-site.ps1 生成的 .site-publish 产物
- docs: 同步官网最新构建产物
- docs: 清理旧代号，栈说明与 LICENSE 版权行统一现名
- chore: 前端依赖去 ^/~，钉精确版本
- chore: 去除整仓 -SNAPSHOT，版本转正式（规范禁止 SNAPSHOT）

