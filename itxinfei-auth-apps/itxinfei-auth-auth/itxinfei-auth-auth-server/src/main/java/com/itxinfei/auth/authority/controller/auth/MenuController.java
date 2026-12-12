package com.itxinfei.auth.authority.controller.auth;
import java.util.ArrayList;
import java.util.List;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.itxinfei.auth.auth.client.properties.AuthClientProperties;
import com.itxinfei.auth.auth.server.utils.JwtTokenServerUtils;
import com.itxinfei.auth.auth.utils.JwtUserInfo;
import com.itxinfei.auth.authority.dto.auth.MenuSaveDTO;
import com.itxinfei.auth.authority.dto.auth.MenuTreeDTO;
import com.itxinfei.auth.authority.dto.auth.MenuUpdateDTO;
import com.itxinfei.auth.authority.dto.auth.RouterMeta;
import com.itxinfei.auth.authority.dto.auth.VueRouter;
import com.itxinfei.auth.authority.entity.auth.Menu;
import com.itxinfei.auth.authority.biz.service.auth.MenuService;
import com.itxinfei.auth.base.BaseController;
import com.itxinfei.auth.base.R;
import com.itxinfei.auth.base.entity.SuperEntity;
import com.itxinfei.auth.database.mybatis.conditions.Wraps;
import com.itxinfei.auth.database.mybatis.conditions.query.LbqWrapper;
import com.itxinfei.auth.dozer.DozerUtils;
import com.itxinfei.auth.log.annotation.SysLog;
import com.itxinfei.auth.utils.TreeUtil;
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
import jakarta.servlet.http.HttpServletRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
/**
 * 前端控制器
 * 菜单
 */
@Slf4j
@Validated
@RestController
@RequestMapping("/menu")
@Tag(name = "菜单")
public class MenuController extends BaseController {
    @Autowired
    private MenuService menuService;
    @Autowired
    private DozerUtils dozer;
    /**
     * 分页查询菜单
     */
    @Operation(summary = "分页查询菜单", description = "分页查询菜单")
    @Parameters({
            @Parameter(name = "current", description = "当前页", in = ParameterIn.QUERY, schema = @Schema(defaultValue = "1")),
            @Parameter(name = "size", description = "每页显示几条", in = ParameterIn.QUERY, schema = @Schema(defaultValue = "10")),
    })
    @GetMapping("/page")
    @SysLog("分页查询菜单")
    public R<IPage<Menu>> page(Menu data) {
        IPage<Menu> page = getPage();
        // 构建值不为null的查询条件
        LbqWrapper<Menu> query = Wraps.lbQ(data).orderByDesc(Menu::getUpdateTime);
        menuService.page(page, query);
        return success(page);
    }

    /**
     * 查询菜单
     */
    @Operation(summary = "查询菜单", description = "查询菜单")
    @GetMapping("/{id}")
    @SysLog("查询菜单")
    public R<Menu> get(@PathVariable Long id) {
        return success(menuService.getById(id));
    }

    /**
     * 新增菜单
     */
    @Operation(summary = "新增菜单", description = "新增菜单不为空的字段")
    @PostMapping
    @SysLog("新增菜单")
    public R<Menu> save(@RequestBody @Validated MenuSaveDTO data) {
        Menu menu = dozer.map(data, Menu.class);
        menuService.save(menu);
        return success(menu);
    }

    /**
     * 修改菜单
     */
    @Operation(summary = "修改菜单", description = "修改菜单不为空的字段")
    @PutMapping
    @SysLog("修改菜单")
    public R<Menu> update(@RequestBody @Validated(SuperEntity.Update.class) MenuUpdateDTO data) {
        Menu menu = dozer.map(data, Menu.class);
        menuService.updateById(menu);
        return success(menu);
    }

    /**
     * 删除菜单
     */
    @Operation(summary = "删除菜单", description = "根据id物理删除菜单")
    @DeleteMapping
    @SysLog("删除菜单")
    public R<Boolean> delete(@RequestParam("ids[]") List<Long> ids) {
        menuService.removeByIds(ids);
        return success(true);
    }

    /**
     * 查询用户可用的所有资源
     * @param group  菜单分组
     * @param userId 指定用户id
     */
    @Parameters({
            @Parameter(name = "group", description = "菜单组", in = ParameterIn.QUERY),
            @Parameter(name = "userId", description = "用户id", in = ParameterIn.QUERY),
    })
    @Operation(summary = "查询用户可用的所有菜单", description = "查询用户可用的所有菜单")
    @GetMapping
    @Deprecated
    public R<List<MenuTreeDTO>> myMenus(@RequestParam(value = "group", required = false) String group,
                                        @RequestParam(value = "userId", required = false) Long userId) {
        if (userId == null || userId <= 0) {
            userId = getUserId();
        }
        List<Menu> list = menuService.findVisibleMenu(group, userId);
        List<MenuTreeDTO> treeList = dozer.mapList(list, MenuTreeDTO.class);

        List<MenuTreeDTO> tree = TreeUtil.build(treeList);
        return success(tree);
    }

    private List<VueRouter> buildSuperAdminRouter() {
        List<VueRouter> tree = new ArrayList<>();
        List<VueRouter> children = new ArrayList<>();

        VueRouter defaults = new VueRouter();
        defaults.setPath("/defaults");
        defaults.setComponent("Layout");
        defaults.setHidden(false);
        defaults.setAlwaysShow(true);
        defaults.setMeta(RouterMeta.builder()
                .title("系统设置").icon("el-icon-coin").breadcrumb(true)
                .build());
        defaults.setId(-1L);
        defaults.setChildren(children);

        tree.add(defaults);
        return tree;
    }

    @Autowired
    private JwtTokenServerUtils jwtTokenServerUtils;

    /**
     * 查询用户可用的所有菜单路由树
     * @param group
     * @param userId
     */
    @Parameters({
            @Parameter(name = "group", description = "菜单组", in = ParameterIn.QUERY),
            @Parameter(name = "userId", description = "用户id", in = ParameterIn.QUERY),
    })
    @Operation(summary = "查询用户可用的所有菜单路由树", description = "查询用户可用的所有菜单路由树")
    @GetMapping("/router")
    public R<List<VueRouter>> myRouter(@RequestParam(value = "group", required = false) String group,
                                       @RequestParam(value = "userId", required = false) Long userId, HttpServletRequest request) {
        if (userId == null || userId <= 0) {
            userId = getUserId();
        }
        if(userId == 0){
            String userToken = request.getHeader("token");
            JwtUserInfo userInfo = jwtTokenServerUtils.getUserInfo(userToken);
            userId = userInfo.getUserId();
        }
        List<Menu> list = menuService.findVisibleMenu(group, userId);
        List<VueRouter> treeList = dozer.mapList(list, VueRouter.class);
        return success(TreeUtil.build(treeList));
    }

    @Operation(summary = "查询超管菜单路由树", description = "查询超管菜单路由树")
    @GetMapping("/admin/router")
    public R<List<VueRouter>> adminRouter() {
        return success(buildSuperAdminRouter());
    }

    /**
     * 查询系统中所有的的菜单树结构， 不用缓存，因为该接口很少会使用，就算使用，也会管理员维护菜单时使用
     */
    @Operation(summary = "查询系统所有的菜单", description = "查询系统所有的菜单")
    @GetMapping("/tree")
    @SysLog("查询系统所有的菜单")
    public R<List<MenuTreeDTO>> allTree() {
        List<Menu> list = menuService.list(Wraps.<Menu>lbQ().orderByAsc(Menu::getSortValue));
        List<MenuTreeDTO> treeList = dozer.mapList(list, MenuTreeDTO.class);
        return success(TreeUtil.build(treeList));
    }
}