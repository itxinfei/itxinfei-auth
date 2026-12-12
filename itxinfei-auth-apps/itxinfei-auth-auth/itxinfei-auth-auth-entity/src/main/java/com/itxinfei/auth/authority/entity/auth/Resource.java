package com.itxinfei.auth.authority.entity.auth;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotEmpty;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.itxinfei.auth.base.entity.Entity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;
import org.hibernate.validator.constraints.Length;
import static com.baomidou.mybatisplus.annotation.SqlCondition.LIKE;
import io.swagger.v3.oas.annotations.media.Schema;
/**
 * <p>
 * 实体类
 * 资源
 * </p>
 *
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("pd_auth_resource")
@Schema(name = "Resource", description = "资源")
public class Resource extends Entity<Long> {

    private static final long serialVersionUID = 1L;

    /**
     * 资源编码
     * 规则：
     * 链接：
     * 数据列：
     * 按钮：
     */
    @Schema(description = "资源编码")
    @Length(max = 255, message = "资源编码长度不能超过255")
    @TableField(value = "code", condition = LIKE)
    private String code;

    /**
     * 接口名称
     */
    @Schema(description = "接口名称")
    @NotEmpty(message = "接口名称不能为空")
    @Length(max = 255, message = "接口名称长度不能超过255")
    @TableField(value = "name", condition = LIKE)
    private String name;

    /**
     * 菜单ID
     * #pd_auth_menu
     */
    @Schema(description = "菜单ID")
    @TableField("menu_id")
    private Long menuId;

    /**
     * 接口描述
     */
    @Schema(description = "接口描述")
    @Length(max = 255, message = "接口描述长度不能超过255")
    @TableField(value = "describe_", condition = LIKE)
    private String describe;

    @Schema(description = "请求方式")
    //@Length(max = 255, message = "接口描述长度不能超过255")
    @TableField(value = "method")
    private String method;

    @Schema(description = "请求url地址")
    //@Length(max = 255, message = "接口描述长度不能超过255")
    @TableField(value = "url")
    private String url;

    @Builder
    public Resource(Long id, Long createUser, LocalDateTime createTime, Long updateUser, LocalDateTime updateTime,
                    String code, String name, Long menuId, String describe,String method,String url) {
        this.id = id;
        this.createUser = createUser;
        this.createTime = createTime;
        this.updateUser = updateUser;
        this.updateTime = updateTime;
        this.code = code;
        this.name = name;
        this.menuId = menuId;
        this.describe = describe;
        this.method = method;
        this.url = url;
    }

}