package com.itxinfei.xfqx.authority.dto.auth;

import java.util.List;

import com.itxinfei.xfqx.authority.entity.auth.Menu;
import com.itxinfei.xfqx.model.ITreeNode;
import lombok.ToString;
import io.swagger.v3.oas.annotations.media.Schema;
/**
 * 树形菜单 DTO
 *
 */
@ToString(callSuper = true)
@Schema(name = "ResourceTreeDTO", description = "资源树")
public class MenuTreeDTO extends Menu implements ITreeNode<MenuTreeDTO, Long> {
    private List<MenuTreeDTO> children;

    private String label;

    @Override
    public Long getId() {
        return super.getId();
    }

    @Override
    public Long getCreateUser() {
        return super.getCreateUser();
    }

    @Override
    public Long getUpdateUser() {
        return super.getUpdateUser();
    }

    @Override
    public List<MenuTreeDTO> getChildren() {
        return this.children;
    }

    @Override
    public void setChildren(List<MenuTreeDTO> children) {
        this.children = children;
    }

    public String getLabel() {
        return this.getName();
    }

    //    @Override
//    public boolean equals(Object o) {
//        return super.equals(o);
//    }
//
//    @Override
//    public int hashCode() {
//        return super.hashCode();
//    }

}