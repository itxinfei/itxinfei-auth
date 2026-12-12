package com.itxinfei.auth.authority.dto.auth;

import java.time.LocalDateTime;

import com.itxinfei.auth.authority.enumeration.auth.Sex;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;
import io.swagger.v3.oas.annotations.media.Schema;
/**
 * 用户分页DTO
 *
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = false)
@Schema(name = "UserPageDTO", description = "用户分页对象")
public class UserPageDTO {
    /**
     * 账号
     */
    @Schema(description = "账号")
    private String account;
    /**
     * 姓名
     */
    @Schema(description = "姓名")
    private String name;
    /**
     * 组织ID
     * #pd_core_org
     */
    @Schema(description = "组织ID")
    private Long orgId;
    /**
     * 岗位ID
     * #pd_core_station
     */
    @Schema(description = "岗位ID")
    private Long stationId;
    /**
     * 手机
     */
    @Schema(description = "手机")
    private String mobile;
    @Schema(description = "邮箱")
    private String email;
    /**
     * 性别
     * #Sex{W:女;M:男}
     */
    @Schema(description = "性别")
    private Sex sex;
    @Schema(description = "启用状态 1启用 0禁用")
    private Boolean status;
    /**
     * 是否可登陆
     */
    @Schema(description = "是否可登陆")
    private Boolean isCanLogin;
    /**
     * 照片
     */
    @Schema(description = "照片")
    private String photo;
    /**
     * 工作描述
     * 比如：  市长、管理员、局长等等   用于登陆展示
     */
    @Schema(description = "工作描述")
    private String workDescribe;
    /**
     * 登录次数
     * 一直累计，记录了此账号总共登录次数
     */
    @Schema(description = "登录次数")
    private Integer loginCount;

    @Schema(description = "开始创建时间")
    private LocalDateTime startCreateTime;
    @Schema(description = "截止创建时间")
    private LocalDateTime endCreateTime;
}