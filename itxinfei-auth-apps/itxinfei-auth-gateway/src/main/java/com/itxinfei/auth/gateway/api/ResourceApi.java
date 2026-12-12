package com.itxinfei.auth.gateway.api;

import com.itxinfei.auth.authority.dto.auth.ResourceQueryDTO;
import com.itxinfei.auth.authority.entity.auth.Resource;
import com.itxinfei.auth.base.R;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.util.List;

/**
 * 资源 API（调用权限服务获取鉴权资源）。
 * <p>
 * 原实现为 OpenFeign 接口。网关是 WebFlux（Spring Cloud Gateway）栈，
 * OpenFeign 依赖 Servlet 阻塞栈，在网关内同步调用会阻塞 Reactor 事件循环，
 * 故改为 WebClient 同步发起（与原 Feign 调用点的同步语义一致，
 * 调用链结构不变：AccessFilter 仍在过滤器内同步等待结果）。</p>
 *
 * <p>服务地址经服务发现（DiscoveryClient）从 Nacos 解析，每次调用前重新解析，
 * 避免长时缓存的实例地址在服务重启后失效。</p>
 *
 * @author Administrator
 */
@Component
public class ResourceApi {

    private static final Logger log = LoggerFactory.getLogger(ResourceApi.class);

    private final WebClient webClient;

    private final DiscoveryClient discoveryClient;

    private final String serviceName;

    public ResourceApi(DiscoveryClient discoveryClient,
                       @Value("${itxinfei-auth.feign.authority-server:itxinfei-auth-auth-server}") String serviceName) {
        // Boot 4 下 WebClient.Builder 不再自动装配为 bean，直接构建（与 Feign 时代同为模板复用）
        this.webClient = WebClient.builder().build();
        this.discoveryClient = discoveryClient;
        this.serviceName = serviceName;
    }

    /**
     * 获取所有需要鉴权的资源
     *
     * @return 资源 url 列表（方法+uri 标识符）
     */
    public R<List> list() {
        String address = resolveServiceAddress();
        if (address == null) {
            return R.fail("权限服务不可用，无法获取资源列表");
        }
        try {
            return webClient.mutate().baseUrl(address).build()
                    .get()
                    .uri("/resource/list")
                    .retrieve()
                    .bodyToMono(R.class)
                    .block(Duration.ofSeconds(3));
        } catch (Exception e) {
            log.error("调用权限服务获取资源列表失败，service={}", serviceName, e);
            return R.fail("权限服务不可用，无法获取资源列表");
        }
    }

    /**
     * 查询当前登录用户拥有的资源权限
     *
     * @param resource userId 必填
     * @return 该用户可见的资源标识符列表
     */
    public R<List<Resource>> visible(ResourceQueryDTO resource) {
        String address = resolveServiceAddress();
        if (address == null) {
            return R.fail("权限服务不可用，无法获取用户权限");
        }
        try {
            MultiValueMap queryParams = new LinkedMultiValueMap<>();
            if (resource != null && resource.getUserId() != null) {
                queryParams.add("userId", String.valueOf(resource.getUserId()));
            }
            return webClient.mutate().baseUrl(address).build()
                    .get()
                    .uri(uriBuilder -> uriBuilder.path("/resource")
                            .queryParams(queryParams)
                            .build())
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<R<List<Resource>>>() {})
                    .block(Duration.ofSeconds(3));
        } catch (Exception e) {
            log.error("调用权限服务获取用户权限失败，service={}", serviceName, e);
            return R.fail("权限服务不可用，无法获取用户权限");
        }
    }

    /**
     * 从服务发现中解析权限服务的首个可用实例地址
     *
     * @return {@code http://host:port}；无可用实例返回 null
     */
    private String resolveServiceAddress() {
        try {
            List<ServiceInstance> instances = discoveryClient.getInstances(serviceName);
            for (ServiceInstance instance : instances) {
                if (instance.isSecure()) {
                    return "https://" + instance.getHost() + ":" + instance.getPort();
                }
                return "http://" + instance.getHost() + ":" + instance.getPort();
            }
        } catch (Exception e) {
            log.error("解析权限服务实例失败，service={}", serviceName, e);
        }
        return null;
    }
}
