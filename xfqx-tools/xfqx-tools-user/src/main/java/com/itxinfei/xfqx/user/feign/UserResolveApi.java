package com.itxinfei.xfqx.user.feign;
import com.itxinfei.xfqx.base.R;
import com.itxinfei.xfqx.user.feign.fallback.UserResolveApiFallback;
import com.itxinfei.xfqx.user.model.SysUser;

import com.itxinfei.xfqx.base.R;
import com.itxinfei.xfqx.user.feign.fallback.UserResolveApiFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
/**
 * 用户操作API
 */
@FeignClient(name = "${xfqx.feign.authority-server:xfqx-auth-server}", fallbackFactory = UserResolveApiFallback.class)
public interface UserResolveApi {
    /**
     * 根据id 查询用户详情
     */
    @PostMapping(value = "/inner/id/{id}")
    R<SysUser> getById(@PathVariable("id") Long id, @RequestBody UserQuery userQuery);
}