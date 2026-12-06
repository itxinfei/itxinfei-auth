package com.itxinfei.xfqx.gateway.filter;

import com.itxinfei.xfqx.auth.client.properties.AuthClientProperties;
import com.itxinfei.xfqx.auth.client.utils.JwtTokenClientUtils;
import com.itxinfei.xfqx.auth.utils.JwtUserInfo;
import com.itxinfei.xfqx.base.R;
import com.itxinfei.xfqx.context.BaseContextConstants;
import com.itxinfei.xfqx.exception.BizException;
import com.itxinfei.xfqx.utils.StrHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * 解析请求头中的 jwt 令牌，并把解析出的用户信息写回下游请求头。
 * <p>Spring Cloud 2025 起网关为 WebFlux 栈，原 ZuulFilter 改写为 GlobalFilter。</p>
 *
 * @author Administrator
 */
@Component
public class TokenContextFilter extends BaseFilter implements GlobalFilter, Ordered {

    @Autowired
    private AuthClientProperties authClientProperties;

    @Autowired
    private JwtTokenClientUtils jwtTokenClientUtils;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        if (isIgnoreToken(exchange)) {
            return chain.filter(exchange);
        }

        String userToken = exchange.getRequest().getHeaders()
                .getFirst(authClientProperties.getUser().getHeaderName());

        JwtUserInfo userInfo;
        try {
            userInfo = jwtTokenClientUtils.getUserInfo(userToken);
        } catch (BizException e) {
            return errorResponse(exchange, e.getMessage(), e.getCode(), 200);
        } catch (Exception e) {
            return errorResponse(exchange, "解析jwt令牌出错", R.FAIL_CODE, 200);
        }

        if (userInfo == null) {
            return chain.filter(exchange);
        }

        ServerHttpRequest.Builder builder = exchange.getRequest().mutate();
        addHeader(builder, BaseContextConstants.JWT_KEY_ACCOUNT, userInfo.getAccount());
        addHeader(builder, BaseContextConstants.JWT_KEY_USER_ID, userInfo.getUserId());
        addHeader(builder, BaseContextConstants.JWT_KEY_NAME, userInfo.getName());
        addHeader(builder, BaseContextConstants.JWT_KEY_ORG_ID, userInfo.getOrgId());
        addHeader(builder, BaseContextConstants.JWT_KEY_STATION_ID, userInfo.getStationId());

        return chain.filter(exchange.mutate().request(builder.build()).build());
    }

    /**
     * 把指定信息写入下游请求头（编码规则与旧 Zuul 实现保持一致）
     */
    private void addHeader(ServerHttpRequest.Builder builder, String name, Object value) {
        if (StringUtils.isEmpty(value)) {
            return;
        }
        builder.header(name, StrHelper.encode(value.toString()));
    }

    @Override
    public int getOrder() {
        // 必须早于 AccessFilter 执行，保证鉴权时能读到用户标识
        return -100;
    }
}