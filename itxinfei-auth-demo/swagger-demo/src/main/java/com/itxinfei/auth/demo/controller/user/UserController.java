package com.itxinfei.auth.demo.controller.user;

import com.itxinfei.auth.demo.entity.User;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/user")
@Tag(name = "用户控制器")
public class UserController {
    @GetMapping("/getUsers")
    @Operation(summary = "查询所有用户")
    public List<User> getAllUsers(){
        User user = new User();
        user.setId(100);
        user.setName("itxinfei-auth");
        user.setAge(20);
        user.setAddress("bj");
        List<User> list = new ArrayList<>();
        list.add(user);
        return list;
    }

    @PostMapping("/save")
    @Operation(summary = "新增用户")
    public String save(@RequestBody User user){
        return "OK";
    }

    @PutMapping("/update")
    @Operation(summary = "修改用户")
    public String update(@RequestBody User user){
        return "OK";
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除用户")
    public String delete(int id){
        return "OK";
    }

    @Parameters({
            @Parameter(name = "pageNum", description = "页码", required = true),
            @Parameter(name = "pageSize", description = "每页条数", required = true),
    })
    @Operation(summary = "分页查询用户信息")
    @GetMapping(value = "page/{pageNum}/{pageSize}")
    public String findByPage(@PathVariable Integer pageNum,
                             @PathVariable Integer pageSize) {
        return "OK";
    }
}
