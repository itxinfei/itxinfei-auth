package com.itxinfei.xfqx.authority.controller.auth;

import com.itxinfei.xfqx.authority.biz.service.auth.ValidateCodeService;
import com.itxinfei.xfqx.authority.biz.service.auth.impl.AuthManager;
import com.itxinfei.xfqx.authority.dto.auth.LoginDTO;
import com.itxinfei.xfqx.authority.dto.auth.LoginParamDTO;
import com.itxinfei.xfqx.base.BaseController;
import com.itxinfei.xfqx.base.R;
import com.itxinfei.xfqx.log.annotation.SysLog;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
/**
 * 登录（认证）控制器
 */
@RestController
@RequestMapping("/anno")
@Tag(name = "登录控制器")
public class LoginController extends BaseController {

    @Autowired
    private ValidateCodeService validateCodeService;

    @Autowired
    private AuthManager authManager;

    //为前端系统生成验证码
    @GetMapping(value = "/captcha", produces = "image/png")
    @Operation(description = "验证码", summary = "验证码")
    @SysLog("生成验证码")
    public void captcha(@RequestParam(value = "key") String key, HttpServletResponse response) throws IOException {
        validateCodeService.create(key, response);
    }

    //登录认证
    @PostMapping("/login")
    @Operation(description = "登录", summary = "登录")
    @SysLog("登录")
    public R<LoginDTO> login(@Validated @RequestBody LoginParamDTO loginParamDTO) {
        //校验验证码：错误/过期时校验服务会抛出 BizException，由全局异常处理器统一返回失败响应
        validateCodeService.check(loginParamDTO.getKey(), loginParamDTO.getCode());
        //验证码校验通过，执行具体的登录认证逻辑
        return authManager.login(loginParamDTO.getAccount(), loginParamDTO.getPassword());
    }

    //校验验证码
    @PostMapping("/check")
    @Operation(description = "校验验证码", summary = "校验验证码")
    public boolean check(@RequestBody LoginParamDTO loginParamDTO) {
        //校验验证码是否正确
        return validateCodeService.check(loginParamDTO.getKey(), loginParamDTO.getCode());
    }
}