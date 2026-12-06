package com.itxinfei.xfqx.authority.controller.common;
import java.util.List;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.itxinfei.xfqx.authority.biz.service.common.OptLogService;
import com.itxinfei.xfqx.authority.entity.common.OptLog;
import com.itxinfei.xfqx.base.BaseController;
import com.itxinfei.xfqx.base.R;
import com.itxinfei.xfqx.database.mybatis.conditions.Wraps;
import com.itxinfei.xfqx.database.mybatis.conditions.query.LbqWrapper;
import com.itxinfei.xfqx.log.annotation.SysLog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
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
 * 系统操作日志
 */
@Slf4j
@Validated
@RestController
@RequestMapping("/optLog")
@Tag(name = "系统操作日志")
public class OptLogController extends BaseController {
    @Autowired
    private OptLogService optLogService;
    /**
     * 分页查询系统操作日志
     */
    @Parameters({
            @Parameter(name = "current", description = "当前页", in = ParameterIn.QUERY, schema = @Schema(defaultValue = "1")),
            @Parameter(name = "size", description = "每页显示几条", in = ParameterIn.QUERY, schema = @Schema(defaultValue = "10")),
    })
    @Operation(summary = "分页查询系统操作日志", description = "分页查询系统操作日志")
    @GetMapping("/page")
    public R<IPage<OptLog>> page(OptLog data) {
        IPage<OptLog> page = getPage();
        // 构建值不为null的查询条件
        LbqWrapper<OptLog> query = Wraps.lbQ(data)
                .leFooter(OptLog::getCreateTime, getEndCreateTime())
                .geHeader(OptLog::getCreateTime, getStartCreateTime())
                .orderByDesc(OptLog::getId);
        optLogService.page(page, query);
        return success(page);
    }

    /**
     * 查询系统操作日志
     */
    @Operation(summary = "查询系统操作日志", description = "查询系统操作日志")
    @GetMapping("/{id}")
    public R<OptLog> get(@PathVariable Long id) {
        return success(optLogService.getById(id));
    }

    /**
     * 删除系统操作日志
     */
    @Operation(summary = "删除系统操作日志", description = "根据id物理删除系统操作日志")
    @DeleteMapping
    @SysLog("删除系统操作日志")
    public R<Boolean> delete(@RequestParam("ids[]") List<Long> ids) {
        optLogService.removeByIds(ids);
        return success(true);
    }
}