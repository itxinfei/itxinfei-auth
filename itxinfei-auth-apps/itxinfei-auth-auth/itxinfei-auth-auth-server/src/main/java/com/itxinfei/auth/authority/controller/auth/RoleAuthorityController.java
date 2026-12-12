package com.itxinfei.auth.authority.controller.auth;
import java.util.List;
import com.itxinfei.auth.authority.biz.service.auth.RoleAuthorityService;
import com.itxinfei.auth.authority.entity.auth.RoleAuthority;
import com.itxinfei.auth.base.BaseController;
import com.itxinfei.auth.base.R;
import com.itxinfei.auth.database.mybatis.conditions.Wraps;
import com.itxinfei.auth.dozer.DozerUtils;
import com.itxinfei.auth.log.annotation.SysLog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
/**
 * 前端控制器
 * 角色的资源
 */
@Slf4j
@Validated
@RestController
@RequestMapping("/roleAuthority")
@Tag(name = "角色的资源")
public class RoleAuthorityController extends BaseController {
    @Autowired
    private RoleAuthorityService roleAuthorityService;
    /**
     * 查询指定角色关联的菜单和资源
     */
    @Operation(summary = "查询指定角色关联的菜单和资源", description = "查询指定角色关联的菜单和资源")
    @Parameters({
            @Parameter(name = "current", description = "当前页", in = ParameterIn.QUERY, schema = @Schema(defaultValue = "1")),
            @Parameter(name = "size", description = "每页显示几条", in = ParameterIn.QUERY, schema = @Schema(defaultValue = "10")),
    })
    @GetMapping("/{roleId}")
    @SysLog("查询指定角色关联的菜单和资源")
    public R<List<RoleAuthority>> page(@PathVariable Long roleId) {
        return success(roleAuthorityService.list(Wraps.<RoleAuthority>lbQ().eq(RoleAuthority::getRoleId, roleId)));
    }
}