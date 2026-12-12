package com.itxinfei.auth.user.feign;
import com.itxinfei.auth.base.R;
import com.itxinfei.auth.user.feign.fallback.UserResolveApiFallback;
import com.itxinfei.auth.user.model.SysUser;

import com.itxinfei.auth.base.R;
import com.itxinfei.auth.user.feign.fallback.UserResolveApiFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
/**
 * 用户操作API
 */
@FeignClient(name = "${itxinfei-auth.feign.authority-server:itxinfei-auth-auth-server}", fallbackFactory = UserResolveApiFallback.class)
public interface UserResolveApi {
    /**
     * 根据id 查询用户详情
     */
    @PostMapping(value = "/inner/id/{id}")
    R<SysUser> getById(@PathVariable("id") Long id, @RequestBody UserQuery userQuery);
}