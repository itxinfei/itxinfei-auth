package com.itxinfei.auth.authority.controller.auth;
import java.util.List;
import java.util.stream.Collectors;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.itxinfei.auth.authority.biz.service.auth.RoleAuthorityService;
import com.itxinfei.auth.authority.biz.service.auth.RoleOrgService;
import com.itxinfei.auth.authority.biz.service.auth.RoleService;
import com.itxinfei.auth.authority.biz.service.auth.UserRoleService;
import com.itxinfei.auth.authority.dto.auth.RoleAuthoritySaveDTO;
import com.itxinfei.auth.authority.dto.auth.RolePageDTO;
import com.itxinfei.auth.authority.dto.auth.RoleQueryDTO;
import com.itxinfei.auth.authority.dto.auth.RoleSaveDTO;
import com.itxinfei.auth.authority.dto.auth.RoleUpdateDTO;
import com.itxinfei.auth.authority.dto.auth.UserRoleSaveDTO;
import com.itxinfei.auth.authority.entity.auth.Role;
import com.itxinfei.auth.authority.entity.auth.RoleAuthority;
import com.itxinfei.auth.authority.entity.auth.UserRole;
import com.itxinfei.auth.authority.enumeration.auth.AuthorizeType;
import com.itxinfei.auth.base.BaseController;
import com.itxinfei.auth.base.R;
import com.itxinfei.auth.base.entity.SuperEntity;
import com.itxinfei.auth.database.mybatis.conditions.Wraps;
import com.itxinfei.auth.database.mybatis.conditions.query.LbqWrapper;
import com.itxinfei.auth.dozer.DozerUtils;
import com.itxinfei.auth.log.annotation.SysLog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
/**
 * 前端控制器
 * 角色
 */
@Slf4j
@Validated
@RestController
@RequestMapping("/role")
@Tag(name = "角色")
public class RoleController extends BaseController {
    @Autowired
    private RoleService roleService;
    @Autowired
    private RoleAuthorityService roleAuthorityService;
    @Autowired
    private RoleOrgService roleOrgService;
    @Autowired
    private UserRoleService userRoleService;
    @Autowired
    private DozerUtils dozer;
    /**
     * 分页查询角色
     */
    @Operation(summary = "分页查询角色", description = "分页查询角色")
    @Parameters({
            @Parameter(name = "current", description = "当前页", in = ParameterIn.QUERY, schema = @Schema(defaultValue = "1")),
            @Parameter(name = "size", description = "每页显示几条", in = ParameterIn.QUERY, schema = @Schema(defaultValue = "10")),
    })
    @GetMapping("/page")
    @SysLog("分页查询角色")
    public R<IPage<Role>> page(RolePageDTO param) {
        IPage<Role> page = getPage();
        Role role = dozer.map(param, Role.class);
        // 构建值不为null的查询条件
        LbqWrapper<Role> query = Wraps.lbQ(role)
                .geHeader(Role::getCreateTime, param.getStartCreateTime())
                .leFooter(Role::getCreateTime, param.getEndCreateTime())
                .orderByDesc(Role::getId);
        roleService.page(page, query);
        return success(page);
    }

    /**
     * 查询角色
     */
    @Operation(summary = "查询角色", description = "查询角色")
    @GetMapping("/{id}")
    @SysLog("查询角色")
    public R<RoleQueryDTO> get(@PathVariable Long id) {
        Role role = roleService.getById(id);

        RoleQueryDTO roleQueryDTO = dozer.map(role, RoleQueryDTO.class);
        List<Long> orgList = roleOrgService.listOrgByRoleId(role.getId());
        roleQueryDTO.setOrgList(orgList);

        return success(roleQueryDTO);
    }

    @Operation(summary = "检测角色编码", description = "检测角色编码")
    @GetMapping("/check/{code}")
    @SysLog("新增角色")
    public R<Boolean> check(@PathVariable String code) {
        return success(roleService.check(code));
    }

    /**
     * 新增角色
     */
    @Operation(summary = "新增角色", description = "新增角色不为空的字段")
    @PostMapping
    @SysLog("新增角色")
    public R<RoleSaveDTO> save(@RequestBody @Validated RoleSaveDTO data) {
        roleService.saveRole(data, getUserId());
        return success(data);
    }

    /**
     * 修改角色
     */
    @Operation(summary = "修改角色", description = "修改角色不为空的字段")
    @PutMapping
    @SysLog("修改角色")
    public R<RoleUpdateDTO> update(@RequestBody @Validated(SuperEntity.Update.class) RoleUpdateDTO data) {
        roleService.updateRole(data, getUserId());
        return success(data);
    }

    /**
     * 删除角色
     */
    @Operation(summary = "删除角色", description = "根据id物理删除角色")
    @DeleteMapping
    @SysLog("删除角色")
    public R<Boolean> delete(@RequestParam("ids[]") List<Long> ids) {
        roleService.removeById(ids);
        return success(true);
    }

    /**
     * 给用户分配角色
     */
    @Operation(summary = "给用户分配角色", description = "给用户分配角色")
    @PostMapping("/user")
    @SysLog("给角色分配用户")
    public R<Boolean> saveUserRole(@RequestBody UserRoleSaveDTO userRole) {
        return success(roleAuthorityService.saveUserRole(userRole));
    }

    /**
     * 查询角色的用户
     */
    @Operation(summary = "查询角色的用户", description = "查询角色的用户")
    @GetMapping("/user/{roleId}")
    @SysLog("查询角色的用户")
    public R<List<Long>> findUserIdByRoleId(@PathVariable Long roleId) {
        List<UserRole> list = userRoleService.list(Wraps.<UserRole>lbQ().eq(UserRole::getRoleId, roleId));
        return success(list.stream().mapToLong(UserRole::getUserId).boxed().collect(Collectors.toList()));
    }

    /**
     * 查询角色拥有的资源id
     */
    @Operation(summary = "查询角色拥有的资源id集合", description = "查询角色拥有的资源id集合")
    @GetMapping("/authority/{roleId}")
    @SysLog("查询角色拥有的资源")
    public R<RoleAuthoritySaveDTO> findAuthorityIdByRoleId(@PathVariable Long roleId) {
        List<RoleAuthority> list = roleAuthorityService.list(Wraps.<RoleAuthority>lbQ().eq(RoleAuthority::getRoleId, roleId));
        List<Long> menuIdList = list.stream().filter(item -> AuthorizeType.MENU.eq(item.getAuthorityType())).mapToLong(RoleAuthority::getAuthorityId).boxed().collect(Collectors.toList());
        List<Long> resourceIdList = list.stream().filter(item -> AuthorizeType.RESOURCE.eq(item.getAuthorityType())).mapToLong(RoleAuthority::getAuthorityId).boxed().collect(Collectors.toList());
        RoleAuthoritySaveDTO roleAuthority = RoleAuthoritySaveDTO.builder()
                .menuIdList(menuIdList).resourceIdList(resourceIdList)
                .build();
        return success(roleAuthority);
    }


    /**
     * 给角色配置权限
     */
    @Operation(summary = "给角色配置权限", description = "给角色配置权限")
    @PostMapping("/authority")
    @SysLog("给角色配置权限")
    public R<Boolean> saveRoleAuthority(@RequestBody RoleAuthoritySaveDTO roleAuthoritySaveDTO) {
        return success(roleAuthorityService.saveRoleAuthority(roleAuthoritySaveDTO));
    }


    /**
     * 根据角色编码查询用户ID
     */
    @Operation(summary = "根据角色编码查询用户ID", description = "根据角色编码查询用户ID")
    @GetMapping("/codes")
    @SysLog("根据角色编码查询用户ID")
    public R<List<Long>> findUserIdByCode(@RequestParam(value = "codes") String[] codes) {
        return success(roleService.findUserIdByCode(codes));
    }
}