package com.itxinfei.xfqx.authority.dto.auth;

import lombok.*;
import lombok.experimental.Accessors;

import jakarta.validation.constraints.NotEmpty;
import io.swagger.v3.oas.annotations.media.Schema;
/**
 * 登录参数
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = false)
@Builder
@Schema(name = "LoginParamDTO", description = "登录参数")
public class LoginParamDTO {
    @Schema(description = "验证码KEY")
    @NotEmpty(message = "验证码KEY不能为空")
    private String key;
    @Schema(description = "验证码")
    @NotEmpty(message = "验证码不能为空")
    private String code;
    @Schema(description = "账号")
    @NotEmpty(message = "账号不能为空")
    private String account;
    @Schema(description = "密码")
    @NotEmpty(message = "密码不能为空")
    private String password;
}