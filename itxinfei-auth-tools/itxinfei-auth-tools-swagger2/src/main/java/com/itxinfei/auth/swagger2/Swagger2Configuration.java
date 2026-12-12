/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/auth
 * 描述：文档模块总开关
 */
package com.itxinfei.auth.swagger2;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;

/**
 * 文档模块总开关。
 * <p>springdoc 会自动注册 /v3/api-docs 与 /swagger-ui.html，本类不再手工映射静态资源。</p>
 */
@Configuration
@ConditionalOnProperty(name = "itxinfei-auth.swagger.enabled", havingValue = "true", matchIfMissing = true)
public class Swagger2Configuration {
}
