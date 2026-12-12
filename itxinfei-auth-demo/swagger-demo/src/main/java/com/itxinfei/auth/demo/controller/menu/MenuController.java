package com.itxinfei.auth.demo.controller.menu;

import com.itxinfei.auth.demo.entity.Menu;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * 菜单控制器
 */
@RestController
@RequestMapping("/menu")
@Tag(name = "菜单控制器")
public class MenuController {
    @GetMapping("/getMenus")
    @Operation(summary = "查询所有菜单")
    public List<Menu> getMenus(){
        Menu menu = new Menu();
        menu.setId(100);
        menu.setName("itxinfei-auth");
        List<Menu> list = new ArrayList<>();
        list.add(menu);
        return list;
    }

    @PostMapping("/save")
    @Operation(summary = "新增菜单")
    public String save(@RequestBody Menu menu){
        return "OK";
    }

    @PutMapping("/update")
    @Operation(summary = "修改菜单")
    public String update(@RequestBody Menu menu){
        return "OK";
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除菜单")
    public String delete(int id){
        return "OK";
    }

    @Parameters({
            @Parameter(name = "pageNum", description = "页码", required = true),
            @Parameter(name = "pageSize", description = "每页条数", required = true),
    })
    @Operation(summary = "分页查询菜单信息")
    @GetMapping(value = "page/{pageNum}/{pageSize}")
    public String findByPage(@PathVariable Integer pageNum,
                             @PathVariable Integer pageSize) {
        return "OK";
    }
}
