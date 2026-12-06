package com.itxinfei.xfqx.authority.controller.core;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.itxinfei.xfqx.authority.biz.service.core.OrgService;
import com.itxinfei.xfqx.authority.dto.core.OrgSaveDTO;
import com.itxinfei.xfqx.authority.dto.core.OrgTreeDTO;
import com.itxinfei.xfqx.authority.dto.core.OrgUpdateDTO;
import com.itxinfei.xfqx.authority.entity.core.Org;
import com.itxinfei.xfqx.base.BaseController;
import com.itxinfei.xfqx.base.R;
import com.itxinfei.xfqx.base.entity.SuperEntity;
import com.itxinfei.xfqx.database.mybatis.conditions.Wraps;
import com.itxinfei.xfqx.database.mybatis.conditions.query.LbqWrapper;
import com.itxinfei.xfqx.dozer.DozerUtils;
import com.itxinfei.xfqx.log.annotation.SysLog;
import com.itxinfei.xfqx.utils.BizAssert;
import com.itxinfei.xfqx.utils.TreeUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import static com.itxinfei.xfqx.utils.StrPool.DEF_PARENT_ID;
import static com.itxinfei.xfqx.utils.StrPool.DEF_ROOT_PATH;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
/**
 * 前端控制器
 * 组织
 */
@Slf4j
@RestController
@RequestMapping("/org")
@Tag(name = "组织")
public class OrgController extends BaseController {
    @Autowired
    private OrgService orgService;
    @Autowired
    private DozerUtils dozer;
    /**
     * 分页查询组织
     */
    @Operation(summary = "分页查询组织", description = "分页查询组织")
    @Parameters({
            @Parameter(name = "current", description = "当前页", in = ParameterIn.QUERY, schema = @Schema(defaultValue = "1")),
            @Parameter(name = "size", description = "每页显示几条", in = ParameterIn.QUERY, schema = @Schema(defaultValue = "10")),
    })
    @GetMapping("/page")
    @SysLog("分页查询组织")
    public R<IPage<Org>> page(Org data) {
        IPage<Org> page = this.getPage();
        // 构建值不为null的查询条件
        LbqWrapper<Org> query = Wraps.lbQ(data);
        this.orgService.page(page, query);
        return this.success(page);
    }

    /**
     * 查询组织
     */
    @Operation(summary = "查询组织", description = "查询组织")
    @GetMapping("/{id}")
    @SysLog("查询组织")
    public R<Org> get(@PathVariable Long id) {
        return this.success(this.orgService.getById(id));
    }

    /**
     * 新增组织
     */
    @Operation(summary = "新增组织", description = "新增组织不为空的字段")
    @PostMapping
    @SysLog("新增组织")
    public R<Org> save(@RequestBody @Validated OrgSaveDTO data) {
        Org org = this.dozer.map(data, Org.class);
        if (org.getParentId() == null || org.getParentId() <= 0) {
            org.setParentId(DEF_PARENT_ID);
            org.setTreePath(DEF_ROOT_PATH);
        } else {
            Org parent = this.orgService.getById(org.getParentId());
            BizAssert.notNull(parent, "父组织不能为空");

            org.setTreePath(StringUtils.join(parent.getTreePath(), parent.getId(), DEF_ROOT_PATH));
        }
        this.orgService.save(org);
        return this.success(org);
    }

    /**
     * 修改组织
     */
    @Operation(summary = "修改组织", description = "修改组织不为空的字段")
    @PutMapping
    @SysLog("修改组织")
    public R<Org> update(@RequestBody @Validated(SuperEntity.Update.class) OrgUpdateDTO data) {
        Org org = this.dozer.map(data, Org.class);
        this.orgService.updateById(org);
        return this.success(org);
    }

    /**
     * 删除组织
     */
    @Operation(summary = "删除组织", description = "根据id物理删除组织")
    @SysLog("删除组织")
    @DeleteMapping
    public R<Boolean> delete(@RequestParam("ids[]") List<Long> ids) {
        this.orgService.remove(ids);
        return this.success(true);
    }

    /**
     * 查询系统所有的组织树
     */
    @Operation(summary = "查询系统所有的组织树", description = "查询系统所有的组织树")
    @GetMapping("/tree")
    @SysLog("查询系统所有的组织树")
    public R<List<OrgTreeDTO>> tree(@RequestParam(value = "name", required = false) String name,
                                    @RequestParam(value = "status", required = false) Boolean status) {
        List<Org> list = this.orgService.list(Wraps.<Org>lbQ().like(Org::getName, name)
                .eq(Org::getStatus, status).orderByAsc(Org::getSortValue));
        List<OrgTreeDTO> treeList = this.dozer.mapList(list, OrgTreeDTO.class);
        return this.success(TreeUtil.build(treeList));
    }
}