package com.itxinfei.auth.authority.dto.auth;

import java.io.Serializable;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.itxinfei.auth.model.ITreeNode;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;
/**
 * 构建 Vue路由
 *
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class VueRouter implements ITreeNode<VueRouter, Long>, Serializable {

    private static final long serialVersionUID = -3327478146308500708L;

    @JsonIgnore
    private Long id;
    @JsonIgnore
    private Long parentId;

    @Schema(description = "路径")
    private String path;
    @Schema(description = "菜单名称")
    private String name;
    //    @Schema(description = "功能描述")
//    private String describe;
    @Schema(description = "组件")
    private String component;
    @Schema(description = "重定向")
    private String redirect;

    @Schema(description = "元数据")
    private RouterMeta meta;
    @Schema(description = "是否隐藏")
    private Boolean hidden = false;
    @Schema(description = "总是显示")
    private Boolean alwaysShow = false;
    @Schema(description = "子路由")
    private List<VueRouter> children;

//    @JsonIgnore
//    private Boolean hasParent = false;
//
//    @JsonIgnore
//    private Boolean hasChildren = false;


    @Override
    public List<VueRouter> getChildren() {
        return this.children;
    }

    public Boolean getAlwaysShow() {
        return getChildren() != null && !getChildren().isEmpty();
    }

    public String getComponent() {
        if (getChildren() != null && !getChildren().isEmpty()) {
            return "Layout";
        }
        return this.component;
    }
}