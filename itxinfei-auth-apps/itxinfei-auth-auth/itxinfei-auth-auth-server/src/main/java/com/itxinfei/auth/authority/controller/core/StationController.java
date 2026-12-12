package com.itxinfei.auth.authority.controller.core;
import java.util.List;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itxinfei.auth.authority.biz.service.core.StationService;
import com.itxinfei.auth.authority.dto.core.StationPageDTO;
import com.itxinfei.auth.authority.dto.core.StationSaveDTO;
import com.itxinfei.auth.authority.dto.core.StationUpdateDTO;
import com.itxinfei.auth.authority.entity.core.Station;
import com.itxinfei.auth.base.BaseController;
import com.itxinfei.auth.base.R;
import com.itxinfei.auth.base.entity.SuperEntity;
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
 * 岗位
 */
@Slf4j
@RestController
@RequestMapping("/station")
@Tag(name = "岗位")
public class StationController extends BaseController {
    @Autowired
    private StationService stationService;
    @Autowired
    private DozerUtils dozer;
    /**
     * 分页查询岗位
     */
    @Operation(summary = "分页查询岗位", description = "分页查询岗位")
    @Parameters({
            @Parameter(name = "current", description = "当前页", in = ParameterIn.QUERY, schema = @Schema(defaultValue = "1")),
            @Parameter(name = "size", description = "每页显示几条", in = ParameterIn.QUERY, schema = @Schema(defaultValue = "10")),
    })
    @GetMapping("/page")
    @SysLog("分页查询岗位")
    public R<IPage<Station>> page(StationPageDTO data) {
        Page<Station> page = getPage();
        stationService.findStationPage(page, data);
        return success(page);
    }

    /**
     * 根据id查询岗位
     */
    @Operation(summary = "查询岗位", description = "查询岗位")
    @GetMapping("/{id}")
    @SysLog("查询岗位")
    public R<Station> get(@PathVariable Long id) {
        return success(stationService.getById(id));
    }

    /**
     * 新增岗位
     */
    @Operation(summary = "新增岗位", description = "新增岗位不为空的字段")
    @PostMapping
    @SysLog("新增岗位")
    public R<Station> save(@RequestBody @Validated StationSaveDTO data) {
        Station station = dozer.map(data, Station.class);
        stationService.save(station);
        return success(station);
    }

    /**
     * 修改岗位
     */
    @Operation(summary = "修改岗位", description = "修改岗位不为空的字段")
    @PutMapping
    @SysLog("修改岗位")
    public R<Station> update(@RequestBody @Validated(SuperEntity.Update.class) StationUpdateDTO data) {
        Station station = dozer.map(data, Station.class);
        stationService.updateById(station);
        return success(station);
    }

    /**
     * 删除岗位
     */
    @Operation(summary = "删除岗位", description = "根据id物理删除岗位")
    @SysLog("删除岗位")
    @DeleteMapping
    public R<Boolean> delete(@RequestParam("ids[]") List<Long> ids) {
        stationService.removeByIds(ids);
        return success();
    }
}