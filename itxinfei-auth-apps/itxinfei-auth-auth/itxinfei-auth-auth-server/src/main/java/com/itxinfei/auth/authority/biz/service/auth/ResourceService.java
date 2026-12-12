package com.itxinfei.auth.authority.biz.service.auth;
import java.util.List;
import com.baomidou.mybatisplus.spring.service.IService;
import com.itxinfei.auth.authority.dto.auth.ResourceQueryDTO;
import com.itxinfei.auth.authority.entity.auth.Resource;
/**
 * 业务接口
 * 资源
 */
public interface ResourceService extends IService<Resource> {
    /**
     * 查询 拥有的资源
     */
    List<Resource> findVisibleResource(ResourceQueryDTO resource);

    /**
     * 根据菜单id删除资源
     */
    void removeByMenuId(List<Long> menuIds);

    /**
     * 根据资源id 查询菜单id
     */
    List<Long> findMenuIdByResourceId(List<Long> resourceIdList);
}