package com.itxinfei.auth.authority.dto.auth;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import io.swagger.v3.oas.annotations.media.Schema;
/**
 * 资源 查询DTO
 *
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(name = "ResourceQueryDTO", description = "资源查询")
public class ResourceQueryDTO {

    /**
     * 父资源id， 用于查询按钮
     */
    @Schema(description = "菜单id")
    private Long menuId;
    /**
     * 登录人用户id
     */
    @Schema(description = "指定用户id")
    private Long userId;

}