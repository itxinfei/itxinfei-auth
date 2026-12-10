package com.itxinfei.xfqx.demo.entity;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 用户实体
 */
@Schema(description = "用户实体")
public class User {
    @Schema(description = "主键")
    private int id;
    @Schema(description = "姓名")
    private String name;
    @Schema(description = "年龄")
    private int age;
    @Schema(description = "地址")
    private String address;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
}
