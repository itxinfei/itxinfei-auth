package com.itxinfei.auth.gateway.filter;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSON;
import com.itxinfei.auth.base.R;
import com.itxinfei.auth.common.adapter.IgnoreTokenConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;

/**
 * 基础 网关过滤器（Spring Cloud Gateway / WebFlux）。
 * <p>Spring Cloud 2025 已移除 Netflix Zuul，原 ZuulFilter + RequestContext 的写法在
 * WebFlux 栈上不可用，这里改为基于 {@link ServerWebExchange} 的公共能力基类，
 * 由各 GlobalFilter 复用。</p>
 *
 * @author Administrator
 */
public abstract class BaseFilter {

    /**
     * 网关 context-path。WebFlux 推荐使用 spring.webflux.base-path，
     * 这里兼容历史配置 server.servlet.context-path。
     */
    @Value("${spring.webflux.base-path:${server.servlet.context-path:}}")
    protected String contextPath;

    /**
     * 将请求 uri 归一化为「服务路径 + 资源路径」形式（去掉 context-path 与服务前缀）。
     * <p>
     * 例如 {@code /api/itxinfei-auth-auth/user/page} → {@code /user/page}。
     * 网关的「忽略令牌判定」与「权限标识符计算」必须共用同一归一化结果，
     * 故抽取到此共享方法，避免两处逻辑分叉导致判定错位。
     *
     * @param exchange 当前请求上下文
     * @return 归一化后的 uri
     */
    protected String normalizeUri(ServerWebExchange exchange) {
        String uri = exchange.getRequest().getPath().value();
        if (StrUtil.isNotBlank(contextPath) && uri.startsWith(contextPath)) {
            uri = StrUtil.subSuf(uri, contextPath.length());
        }
        int idx = uri.indexOf("/", 1);
        return idx > 0 ? uri.substring(idx) : uri;
    }

    /**
     * 判断当前请求uri是否需要忽略（直接放行）
     *
     * @param exchange 当前请求上下文
     * @return 是否忽略
     */
    protected boolean isIgnoreToken(ServerWebExchange exchange) {
        return IgnoreTokenConfig.isIgnoreToken(normalizeUri(exchange));
    }

    /**
     * 网关直接返回错误响应，不再进行路由
     *
     * @param exchange       当前请求上下文
     * @param errMsg         错误信息
     * @param errCode        业务错误码
     * @param httpStatusCode HTTP 状态码
     * @return 响应完成信号
     */
    protected Mono<Void> errorResponse(ServerWebExchange exchange, String errMsg, int errCode, int httpStatusCode) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.valueOf(httpStatusCode));
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        byte[] bytes = JSON.toJSONString(R.fail(errCode, errMsg)).getBytes(StandardCharsets.UTF_8);
        DataBuffer buffer = response.bufferFactory().wrap(bytes);
        return response.writeWith(Mono.just(buffer));
    }
}