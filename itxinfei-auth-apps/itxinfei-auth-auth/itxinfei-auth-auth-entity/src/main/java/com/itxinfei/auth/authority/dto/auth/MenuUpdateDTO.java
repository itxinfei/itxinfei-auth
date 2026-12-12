package com.itxinfei.auth.authority.dto.auth;

import java.io.Serializable;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import com.itxinfei.auth.base.entity.SuperEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;
import org.hibernate.validator.constraints.Length;
import io.swagger.v3.oas.annotations.media.Schema;
/**
 * <p>
 * 实体类
 * 菜单
 * </p>
 *
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = false)
@Builder
@Schema(name = "MenuUpdateDTO", description = "菜单")
public class MenuUpdateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键")
    @NotNull(message = "id不能为空", groups = SuperEntity.Update.class)
    private Long id;

    /**
     * 菜单名称
     */
    @Schema(description = "菜单名称")
    @NotEmpty(message = "菜单名称不能为空")
    @Length(max = 20, message = "菜单名称长度不能超过20")
    private String name;
    /**
     * 功能描述
     */
    @Schema(description = "功能描述")
    @Length(max = 200, message = "功能描述长度不能超过200")
    private String describe;
    /**
     * 是否公开菜单
     * 就是无需分配就可以访问的。所有人可见
     */
    @Schema(description = "是否公开菜单")
    private Boolean isPublic;
    /**
     * 对应路由path
     */
    @Schema(description = "对应路由path")
    @Length(max = 255, message = "对应路由path长度不能超过255")
    private String path;
    /**
     * 对应路由组件component
     */
    @Schema(description = "对应路由组件component")
    @Length(max = 255, message = "对应路由组件component长度不能超过255")
    private String component;
    /**
     * 是否启用
     */
    @Schema(description = "是否启用")
    private Boolean isEnable;
    /**
     * 排序
     */
    @Schema(description = "排序")
    private Integer sortValue;
    /**
     * 菜单图标
     */
    @Schema(description = "菜单图标")
    @Length(max = 255, message = "菜单图标长度不能超过255")
    private String icon;
    /**
     * 菜单分组
     */
    @Schema(description = "菜单分组")
    @Length(max = 20, message = "菜单分组长度不能超过20")
    private String group;
    /**
     * 父级菜单id
     */
    @Schema(description = "父级菜单id")
    private Long parentId;

}