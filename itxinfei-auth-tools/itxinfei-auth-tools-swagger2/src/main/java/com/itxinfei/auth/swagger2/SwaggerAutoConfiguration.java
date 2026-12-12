/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/auth
 * 描述：OpenAPI 基础信息与分组装配
 */
package com.itxinfei.auth.swagger2;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * API 文档装配。
 * <p>原实现基于 springfox 的 Docket，springfox 2.9.2 已停更且不兼容 Spring Boot 4，
 * 这里改用 springdoc 的 OpenAPI + GroupedOpenApi 等价实现，配置项前缀不变（itxinfei-auth.swagger）。</p>
 */
@Configuration
@Import(Swagger2Configuration.class)
@EnableConfigurationProperties(SwaggerProperties.class)
@ConditionalOnProperty(name = "itxinfei-auth.swagger.enabled", havingValue = "true", matchIfMissing = true)
public class SwaggerAutoConfiguration {

    /** 全局鉴权参数名，保持与原实现一致，前端在 header 里传 token */
    private static final String AUTH_KEY = "token";

    @Bean
    @ConditionalOnMissingBean
    public OpenAPI xfqxOpenAPI(SwaggerProperties properties) {
        SwaggerProperties.Contact c = properties.getContact();
        return new OpenAPI()
                .info(new Info()
                        .title(properties.getTitle())
                        .description(properties.getDescription())
                        .version(properties.getVersion())
                        .termsOfService(properties.getTermsOfServiceUrl())
                        .license(new License().name(properties.getLicense()).url(properties.getLicenseUrl()))
                        .contact(new Contact().name(c.getName()).url(c.getUrl()).email(c.getEmail())))
                .components(new Components().addSecuritySchemes(AUTH_KEY,
                        new SecurityScheme()
                                .type(SecurityScheme.Type.APIKEY)
                                .in(SecurityScheme.In.HEADER)
                                .name(AUTH_KEY)))
                .addSecurityItem(new SecurityRequirement().addList(AUTH_KEY));
    }

    /**
     * 未配置分组时按 basePackage 生成默认分组；配置了 docket 则逐组生成。
     */
    @Bean
    @ConditionalOnMissingBean(name = "xfqxGroupedOpenApis")
    public List<GroupedOpenApi> xfqxGroupedOpenApis(SwaggerProperties properties) {
        List<GroupedOpenApi> groups = new ArrayList<>();
        Map<String, SwaggerProperties.DocketInfo> dockets = properties.getDocket();
        if (dockets == null || dockets.isEmpty()) {
            groups.add(build(properties.getGroup(), properties.getBasePackage(),
                    properties.getBasePath(), properties.getExcludePath()));
            return groups;
        }
        dockets.forEach((name, info) -> {
            String pkg = StringUtils.hasText(info.getBasePackage()) ? info.getBasePackage() : properties.getBasePackage();
            String group = StringUtils.hasText(info.getGroup()) ? info.getGroup() : name;
            groups.add(build(group, pkg, info.getBasePath(), info.getExcludePath()));
        });
        return groups;
    }

    private GroupedOpenApi build(String group, String basePackage, List<String> paths, List<String> excludePaths) {
        GroupedOpenApi.Builder builder = GroupedOpenApi.builder()
                .group(StringUtils.hasText(group) ? group : "default")
                .packagesToScan(basePackage);
        if (paths != null && !paths.isEmpty()) {
            builder.pathsToMatch(paths.toArray(new String[0]));
        }
        if (excludePaths != null && !excludePaths.isEmpty()) {
            builder.pathsToExclude(excludePaths.toArray(new String[0]));
        }
        return builder.build();
    }
}
