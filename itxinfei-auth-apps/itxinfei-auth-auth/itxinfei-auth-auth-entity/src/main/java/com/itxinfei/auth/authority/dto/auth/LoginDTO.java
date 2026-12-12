package com.itxinfei.auth.authority.dto.auth;

import com.itxinfei.auth.auth.utils.Token;
import lombok.*;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;
import io.swagger.v3.oas.annotations.media.Schema;
/**
 * 登录返回信息
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = false)
@Builder
@Schema(name = "LoginDTO", description = "登录信息")
public class LoginDTO implements Serializable {
    private static final long serialVersionUID = -3124612657759050173L;
    @Schema(description = "用户信息")
    private UserDTO user;
    @Schema(description = "token")
    private Token token;
    @Schema(description = "权限列表")
    private List<String> permissionsList;
}