package com.itxinfei.xfqx.authority.controller.common;
import java.util.HashMap;
import java.util.Map;
import com.itxinfei.xfqx.authority.biz.service.common.LoginLogService;
import com.itxinfei.xfqx.base.BaseController;
import com.itxinfei.xfqx.base.R;
import com.itxinfei.xfqx.base.id.IdGenerate;
import com.itxinfei.xfqx.user.annotation.LoginUser;
import com.itxinfei.xfqx.user.model.SysUser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
/**
 * 前端控制器
 * 首页
 */
@Slf4j
@Validated
@RestController
@Tag(name = "首页")
public class DashboardController extends BaseController {
    @Autowired
    private LoginLogService loginLogService;
    @Autowired
    private IdGenerate<Long> idGenerate;
    /**
     * 最近10天访问记录
     */
    @GetMapping("/dashboard/visit")
    public R<Map<String, Object>> index(@Parameter(hidden = true) @LoginUser SysUser user) {
        Map<String, Object> data = new HashMap<>();
        // 获取系统访问记录
        data.put("totalVisitCount", loginLogService.findTotalVisitCount());
        data.put("todayVisitCount", loginLogService.findTodayVisitCount());
        data.put("todayIp", loginLogService.findTodayIp());
        data.put("lastTenVisitCount", loginLogService.findLastTenDaysVisitCount(null));
        data.put("lastTenUserVisitCount", loginLogService.findLastTenDaysVisitCount(user.getAccount()));
        data.put("browserCount", loginLogService.findByBrowser());
        data.put("operatingSystemCount", loginLogService.findByOperatingSystem());
        return success(data);
    }

    /**
     * 生成id
     */
    @GetMapping("/common/generateId")
    public R<Long> generate() {
        return success(idGenerate.generate());
    }
}