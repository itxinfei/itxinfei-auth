package com.itxinfei.auth.authority.biz.service.auth.impl;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.itxinfei.auth.authority.biz.dao.auth.UserRoleMapper;
import com.itxinfei.auth.authority.entity.auth.UserRole;
import com.itxinfei.auth.authority.biz.service.auth.UserRoleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
/**
 * 业务实现类
 * 角色分配
 * 账号角色绑定
 */
@Slf4j
@Service
public class UserRoleServiceImpl extends ServiceImpl<UserRoleMapper, UserRole> implements UserRoleService {
}