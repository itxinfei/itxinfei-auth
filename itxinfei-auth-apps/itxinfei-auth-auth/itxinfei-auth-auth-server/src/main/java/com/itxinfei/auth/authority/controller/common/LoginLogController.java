package com.itxinfei.auth.authority.controller.common;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.itxinfei.auth.authority.entity.common.LoginLog;
import com.itxinfei.auth.authority.biz.service.common.LoginLogService;
import com.itxinfei.auth.base.BaseController;
import com.itxinfei.auth.base.R;
import com.itxinfei.auth.database.mybatis.conditions.Wraps;
import com.itxinfei.auth.database.mybatis.conditions.query.LbqWrapper;
import com.itxinfei.auth.log.annotation.SysLog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
/**
 * 前端控制器
 * 登录日志
 */
@Slf4j
@Validated
@RestController
@RequestMapping("/loginLog")
@Tag(name = "登录日志")
public class LoginLogController extends BaseController {
    @Autowired
    private LoginLogService loginLogService;
    /**
     * 分页查询登录日志
     */
    @Operation(summary = "分页查询登录日志", description = "分页查询登录日志")
    @Parameters({
            @Parameter(name = "current", description = "当前页", in = ParameterIn.QUERY, schema = @Schema(defaultValue = "1")),
            @Parameter(name = "size", description = "每页显示几条", in = ParameterIn.QUERY, schema = @Schema(defaultValue = "10")),
    })
    @GetMapping("/page")
    public R<IPage<LoginLog>> page(LoginLog data) {
        IPage<LoginLog> page = this.getPage();
        // 构建值不为null的查询条件
        LbqWrapper<LoginLog> query = Wraps.<LoginLog>lbQ()
                .eq(LoginLog::getUserId, data.getUserId())
                .likeRight(LoginLog::getAccount, data.getAccount())
                .likeRight(LoginLog::getRequestIp, data.getRequestIp())
                .like(LoginLog::getLocation, data.getLocation())
                .leFooter(LoginLog::getCreateTime, this.getEndCreateTime())
                .geHeader(LoginLog::getCreateTime, this.getStartCreateTime())
                .orderByDesc(LoginLog::getId);
        this.loginLogService.page(page, query);
        return this.success(page);
    }

    /**
     * 查询登录日志
     */
    @Operation(summary = "查询登录日志", description = "查询登录日志")
    @GetMapping("/{id}")
    public R<LoginLog> get(@PathVariable Long id) {
        return this.success(this.loginLogService.getById(id));
    }

    /**
     * 删除登录日志
     */
    @Operation(summary = "删除日志", description = "根据id物理删除登录日志")
    @DeleteMapping
    @SysLog("删除登录日志")
    public R<Boolean> delete(@RequestParam("ids[]") List<Long> ids) {
        this.loginLogService.removeByIds(ids);
        return this.success(true);
    }
}