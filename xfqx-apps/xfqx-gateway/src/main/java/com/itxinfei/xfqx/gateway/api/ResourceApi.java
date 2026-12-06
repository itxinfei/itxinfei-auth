package com.itxinfei.xfqx.gateway.api;

import com.itxinfei.xfqx.authority.dto.auth.ResourceQueryDTO;
import com.itxinfei.xfqx.authority.entity.auth.Resource;
import com.itxinfei.xfqx.base.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

/**
 * API接口
 *
 * @author Administrator
 */
@FeignClient(name = "${xfqx.feign.authority-server:xfqx-auth-server}",
        fallback = ResourceApiFallback.class)
public interface ResourceApi {
    /**
     * 获取所有需要鉴权的资源
     *
     * @return
     */
    @GetMapping("/resource/list")
    public R<List> list();

    /**
     * 查询当前登录用户拥有的资源权限
     *
     * @param resource
     * @return
     */
    @GetMapping("/resource")
    public R<List<Resource>> visible(ResourceQueryDTO resource);
}
