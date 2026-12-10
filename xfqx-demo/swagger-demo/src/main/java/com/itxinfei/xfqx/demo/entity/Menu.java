package com.itxinfei.xfqx.demo.entity;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 菜单实体
 */
@Schema(description = "菜单实体")
public class Menu {
    @Schema(description = "主键")
    private int id;
    @Schema(description = "菜单名称")
    private String name;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}