package com.itxinfei.auth.gateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

/**
 * 解决跨域问题的配置类（WebFlux 栈）。
 * <p>网关改为 Spring Cloud Gateway 后不能再用 Servlet 的 CorsFilter，
 * 这里改用 {@link CorsWebFilter}；同时不再继承 Servlet 栈的 BaseConfig。</p>
 */
@Configuration
public class GatewayCorsConfiguration {

    /**
     * 允许跨域访问的前端来源列表，逗号分隔。
     * 生产环境请替换为实际前端域名，例如：https://auth.example.com,https://app.example.com
     */
    @Value("${cors.allowed-origins:http://localhost:8080}")
    private String allowedOrigins;

    @Bean
    public CorsWebFilter corsWebFilter() {
        CorsConfiguration config = new CorsConfiguration();
        // 允许 cookies 跨域
        config.setAllowCredentials(true);
        // 允许向该服务器提交请求的 URI
        for (String origin : allowedOrigins.split(",")) {
            config.addAllowedOrigin(origin.trim());
        }
        config.addAllowedHeader("*");
        config.setMaxAge(18000L);
        config.addAllowedMethod("OPTIONS");
        config.addAllowedMethod("HEAD");
        config.addAllowedMethod("GET");
        config.addAllowedMethod("PUT");
        config.addAllowedMethod("POST");
        config.addAllowedMethod("DELETE");
        config.addAllowedMethod("PATCH");

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return new CorsWebFilter(source);
    }
}