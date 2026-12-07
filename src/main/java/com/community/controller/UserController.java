package com.community.controller;

import com.community.entity.User;
import com.community.service.UserService;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/user")
public class UserController {

    @Resource
    private UserService userService;

    // 查询列表
    @GetMapping("/list")
    public List<User> list() {
        return userService.list();
    }

    // 新增用户 POST /user
    @PostMapping
    public void add(@RequestBody User user) {
        userService.save(user);
    }

    // 修改用户 PUT /user/{id}
    @PutMapping("/{id}")
    public void update(@PathVariable Integer id, @RequestBody User user) {
        user.setId(id);
        userService.updateById(user);
    }

    // 删除用户 DELETE /user/{id}
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) {
        userService.removeById(id);
    }
}
