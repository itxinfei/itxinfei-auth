package com.itxinfei.auth.authority.enumeration.common;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.itxinfei.auth.base.BaseEnum;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import io.swagger.v3.oas.annotations.media.Schema;
/**
 * <p>
 * 实体注释中生成的类型枚举
 * 系统日志
 * </p>
 *
 */
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Schema(name = "LogType", description = "日志类型-枚举")
@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public enum LogType implements BaseEnum {

    /**
     * OPT="操作类型"
     */
    OPT("正常"),
    /**
     * EX="异常类型"
     */
    EX("异常"),
    ;

    @Schema(description = "描述")
    private String desc;


    public static LogType match(String val, LogType def) {
        for (LogType enm : LogType.values()) {
            if (enm.name().equalsIgnoreCase(val)) {
                return enm;
            }
        }
        return def;
    }

    public static LogType get(String val) {
        return match(val, null);
    }

    public boolean eq(String val) {
        return this.name().equalsIgnoreCase(val);
    }

    public boolean eq(LogType val) {
        if (val == null) {
            return false;
        }
        return eq(val.name());
    }

    @Override
    @Schema(description = "编码", allowableValues = "OPT,EX", example = "OPT")
    public String getCode() {
        return this.name();
    }

}