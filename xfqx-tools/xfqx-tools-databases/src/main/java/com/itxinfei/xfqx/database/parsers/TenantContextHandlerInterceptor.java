package com.itxinfei.xfqx.database.parsers;

import com.itxinfei.xfqx.context.BaseContextHandler;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 租户上下文拦截器：请求进入时把数据库标识写入线程上下文，请求结束时清理。
 * <p>Spring 6 已删除 HandlerInterceptorAdapter，改为直接实现 HandlerInterceptor。</p>
 */
@Slf4j
@AllArgsConstructor
public class TenantContextHandlerInterceptor implements HandlerInterceptor {

    private String databaseName;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod)) {
            log.info("not exec!!! url={}", request.getRequestURL());
            return true;
        }
        BaseContextHandler.setDatabase(this.databaseName);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        BaseContextHandler.remove();
    }

}
