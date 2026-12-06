package com.itxinfei.xfqx.authority.enumeration.auth;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.itxinfei.xfqx.base.BaseEnum;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import io.swagger.v3.oas.annotations.media.Schema;
/**
 * <p>
 * 实体注释中生成的类型枚举
 * 角色的资源
 * </p>
 *
 */
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Schema(name = "AuthorizeType", description = "权限类型-枚举")
@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public enum AuthorizeType implements BaseEnum {

    /**
     * MENU="菜单"
     */
    MENU("菜单"),
    /**
     * RESOURCE="资源"
     */
    RESOURCE("资源"),
    ;

    @Schema(description = "描述")
    private String desc;


    public static AuthorizeType match(String val, AuthorizeType def) {
        for (AuthorizeType enm : AuthorizeType.values()) {
            if (enm.name().equalsIgnoreCase(val)) {
                return enm;
            }
        }
        return def;
    }

    public static AuthorizeType get(String val) {
        return match(val, null);
    }

    public boolean eq(String val) {
        return this.name().equalsIgnoreCase(val);
    }

    public boolean eq(AuthorizeType val) {
        if (val == null) {
            return false;
        }
        return eq(val.name());
    }

    @Override
    @Schema(description = "编码", allowableValues = "MENU,RESOURCE", example = "MENU")
    public String getCode() {
        return this.name();
    }

}