package com.itxinfei.auth.authority.enumeration.auth;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.itxinfei.auth.base.BaseEnum;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import io.swagger.v3.oas.annotations.media.Schema;
/**
 * <p>
 * 实体注释中生成的类型枚举
 * 用户
 * </p>
 *
 */
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Schema(name = "Sex", description = "性别-枚举")
@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public enum Sex implements BaseEnum {

    /**
     * W="女"
     */
    W("女"),
    /**
     * M="男"
     */
    M("男"),
    /**
     * N="未知"
     */
    N("未知"),
    ;

    @Schema(description = "描述")
    private String desc;


    public static Sex match(String val, Sex def) {
        for (Sex enm : Sex.values()) {
            if (enm.name().equalsIgnoreCase(val)) {
                return enm;
            }
        }
        return def;
    }

    public static Sex get(String val) {
        return match(val, null);
    }

    public boolean eq(String val) {
        return this.name().equalsIgnoreCase(val);
    }

    public boolean eq(Sex val) {
        if (val == null) {
            return false;
        }
        return eq(val.name());
    }

    @Override
    @Schema(description = "编码", allowableValues = "W,M,N", example = "W")
    public String getCode() {
        return this.name();
    }

}