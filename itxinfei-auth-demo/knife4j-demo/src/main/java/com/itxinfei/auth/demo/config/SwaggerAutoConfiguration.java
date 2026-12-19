package com.itxinfei.auth.demo.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

/**
 * Knife4j 文档配置（基于 springdoc 3.x + knife4j 4.5.0，直接依赖 starter 自动装配，
 * 本配置只负责文档信息与 itxinfei-auth.swagger.enabled 开关下的分组声明）。
 *
 * @author itxinfei
 */
@Configuration
@ConditionalOnProperty(name = "itxinfei-auth.swagger.enabled", havingValue = "true",
        matchIfMissing = true)
@EnableConfigurationProperties(SwaggerProperties.class)
public class SwaggerAutoConfiguration {

    @Bean
    public OpenAPI openApi(SwaggerProperties props) {
        return new OpenAPI().info(new Info()
                .title(props.getTitle())
                .description(props.getDescription())
                .version(props.getVersion())
                .contact(new Contact()
                        .name(props.getContact().getName())
                        .url(props.getContact().getUrl())
                        .email(props.getContact().getEmail())));
    }

    @Bean
    public List<GroupedOpenApi> groupedApis(SwaggerProperties props) {
        List<GroupedOpenApi> groups = new ArrayList<>();
        props.getDocket().forEach((groupName, docketInfo) -> groups.add(
                GroupedOpenApi.builder()
                        .group(docketInfo.getGroup())
                        .packagesToScan(docketInfo.getBasePackage())
                        .build()));
        return groups;
    }
}
