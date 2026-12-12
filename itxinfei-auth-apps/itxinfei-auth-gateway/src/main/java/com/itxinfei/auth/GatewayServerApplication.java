package com.itxinfei.auth;

import com.itxinfei.auth.auth.client.EnableAuthClient;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * 网关服务启动类（Spring Cloud Gateway / WebFlux）。
 * <p>Spring Cloud 2025 已彻底移除 Netflix Zuul，原 {@code @EnableZuulProxy} 由
 * {@code spring-cloud-starter-gateway-server-webflux} 的路由能力取代。</p>
 *
 * @author Administrator
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableAuthClient
public class GatewayServerApplication {
    public static void main(String[] args) {
        SpringApplication.run(GatewayServerApplication.class, args);
    }
}