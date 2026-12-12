package com.itxinfei.auth.authority.dto.auth;

/**
 * 用户角色DTO
 *
 */

import java.io.Serializable;
import java.util.List;

import com.itxinfei.auth.authority.entity.auth.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;
import io.swagger.v3.oas.annotations.media.Schema;
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = false)
@Builder
@Schema(name = "UserRoleDTO", description = "用户角色DTO")
public class UserRoleDTO implements Serializable {
    @Schema(description = "用户id")
    private List<Long> idList;
    @Schema(description = "用户信息")
    private List<User> userList;
}