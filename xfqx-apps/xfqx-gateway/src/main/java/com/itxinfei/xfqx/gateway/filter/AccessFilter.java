package com.itxinfei.xfqx.gateway.filter;

import cn.hutool.core.util.StrUtil;
import com.itxinfei.xfqx.authority.dto.auth.ResourceQueryDTO;
import com.itxinfei.xfqx.authority.entity.auth.Resource;
import com.itxinfei.xfqx.base.R;
import com.itxinfei.xfqx.common.constant.CacheKey;
import com.itxinfei.xfqx.context.BaseContextConstants;
import com.itxinfei.xfqx.exception.code.ExceptionCode;
import com.itxinfei.xfqx.gateway.api.ResourceApi;
import net.oschina.j2cache.CacheChannel;
import net.oschina.j2cache.CacheObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 鉴权处理过滤器（Spring Cloud Gateway / WebFlux）。
 *
 * @author Administrator
 */
@Component
public class AccessFilter extends BaseFilter implements GlobalFilter, Ordered {

    @Autowired
    private ResourceApi resourceApi;

    @Autowired
    private CacheChannel cacheChannel;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        // 过滤器内含阻塞调用（ResourceApi 的 WebClient.block、j2cache CacheChannel），
        // WebFlux 禁止在 reactor-http-epoll 事件循环线程 block（抛 IllegalStateException），
        // 整体挪到 boundedElastic 调度器执行，保持判定逻辑不变
        return Mono.fromCallable(() -> doFilter(exchange, chain))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(Function.identity());
    }

    private Mono<Void> doFilter(ServerWebExchange exchange, GatewayFilterChain chain) {
        // 第1步：判断当前请求 uri 是否需要忽略
        if (isIgnoreToken(exchange)) {
            return chain.filter(exchange);
        }

        // 第2步：拼接权限标识符，形如 GET/user/page
        String method = exchange.getRequest().getMethod().name();
        String permission = method + normalizeUri(exchange);

        // 第3步：从缓存中获取所有需要进行鉴权的资源
        CacheObject cacheObject = cacheChannel.get(CacheKey.RESOURCE, CacheKey.RESOURCE_NEED_TO_CHECK);
        @SuppressWarnings("unchecked")
        List<String> list = (List<String>) cacheObject.getValue();
        if (list == null) {
            R<List> apiResult = resourceApi.list();
            if (apiResult == null || apiResult.getIsError() || apiResult.getData() == null) {
                return errorResponse(exchange, "获取资源列表失败", ExceptionCode.UNAUTHORIZED.getCode(), 200);
            }
            list = apiResult.getData();
            if (!list.isEmpty()) {
                cacheChannel.set(CacheKey.RESOURCE, CacheKey.RESOURCE_NEED_TO_CHECK, list);
            }
        }

        // 第4步：判断这些资源是否包含当前请求的权限标识符
        long count = list.stream().filter(resource -> match(permission, resource)).count();
        if (count == 0) {
            return errorResponse(exchange, ExceptionCode.UNAUTHORIZED.getMsg(), ExceptionCode.UNAUTHORIZED.getCode(), 200);
        }

        // 第5步：取出用户标识，按用户维度取出已缓存权限
        String userId = exchange.getRequest().getHeaders().getFirst(BaseContextConstants.JWT_KEY_USER_ID);
        if (StrUtil.isBlank(userId)) {
            return errorResponse(exchange, ExceptionCode.UNAUTHORIZED.getMsg(), ExceptionCode.UNAUTHORIZED.getCode(), 200);
        }
        @SuppressWarnings("unchecked")
        List<String> visibleResource = (List<String>) cacheChannel.get(CacheKey.USER_RESOURCE, userId).getValue();
        if (visibleResource == null) {
            ResourceQueryDTO resourceQueryDTO = ResourceQueryDTO.builder().userId(Long.valueOf(userId)).build();
            R<List<Resource>> apiResult = resourceApi.visible(resourceQueryDTO);
            if (apiResult != null && !apiResult.getIsError() && apiResult.getData() != null) {
                visibleResource = apiResult.getData().stream()
                        .map(resource -> resource.getMethod() + resource.getUrl())
                        .collect(Collectors.toList());
                cacheChannel.set(CacheKey.USER_RESOURCE, userId, visibleResource);
            }
        }

        if (visibleResource == null || visibleResource.isEmpty()) {
            return errorResponse(exchange, ExceptionCode.UNAUTHORIZED.getMsg(), ExceptionCode.UNAUTHORIZED.getCode(), 200);
        }

        // 第6步：用户拥有的权限包含当前请求标识符则放行，否则拒绝
        count = visibleResource.stream().filter(resource -> match(permission, resource)).count();
        if (count > 0) {
            return chain.filter(exchange);
        }
        return errorResponse(exchange, ExceptionCode.UNAUTHORIZED.getMsg(), ExceptionCode.UNAUTHORIZED.getCode(), 200);
    }

    /**
     * 权限标识符匹配（基于路径段边界的精确匹配）
     * <p>
     * 标识符格式为 方法+uri，如 {@code GET/user/5}、{@code POST/role/authority/*}。
     * 匹配规则：
     * 1. 方法与每一个路径段必须完全一致，杜绝 {@code GET/role} 误匹配 {@code GET/roleAuthority} 这类字符串前缀越权；
     * 2. 资源段为 {@code *} 时匹配任意单一路径段（兼容资源表中 {@code /role/authority/*} 写法）；
     * 3. 资源路径允许作为请求路径的段边界前缀（如 {@code /user} 授权其下 {@code /user/5}、{@code /user/page} 等子接口），
     *    从而在不破坏现有资源注册模型的前提下修复越权绕过。
     *
     * @param permission 当前请求的权限标识符（方法+归一化uri）
     * @param resource   已注册的资源标识符（方法+url，url 可含 * 通配段）
     * @return 是否匹配
     */
    private boolean match(String permission, String resource) {
        String[] pSeg = permission.split("/");
        String[] rSeg = resource.split("/");
        if (rSeg.length > pSeg.length) {
            return false;
        }
        for (int i = 0; i < rSeg.length; i++) {
            if ("*".equals(rSeg[i])) {
                continue;
            }
            if (!rSeg[i].equals(pSeg[i])) {
                return false;
            }
        }
        return true;
    }

    @Override
    public int getOrder() {
        // 晚于 TokenContextFilter（-100），保证请求头里已带用户标识
        return -90;
    }
}