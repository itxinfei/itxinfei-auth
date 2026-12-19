package com.itxinfei.auth.demo.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * springdoc OpenAPI 分组配置（替代 springfox Docket）。
 * springdoc 3.x 自动扫描 @RestController，此配置仅负责文档信息与分组。
 *
 * @author itxinfei
 */
@Configuration
public class SwaggerAutoConfiguration {

    private static final Contact CONTACT =
            new Contact().name("心飞为你飞");

    private static final Info INFO = new Info()
            .title("API接口文档")
            .description("API 描述")
            .version("1.0")
            .contact(CONTACT);

    @Bean
    public OpenAPI openApi() {
        return new OpenAPI().info(INFO);
    }

    @Bean
    public List<GroupedOpenApi> groupedApis() {
        return List.of(
                GroupedOpenApi.builder()
                        .group("用户接口组")
                        .packagesToScan("com.itxinfei.auth.demo.controller.user")
                        .build(),
                GroupedOpenApi.builder()
                        .group("菜单接口组")
                        .packagesToScan("com.itxinfei.auth.demo.controller.menu")
                        .build()
        );
    }
}
