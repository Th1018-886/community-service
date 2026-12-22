package com.community.controller;

import com.community.entity.User;
import com.community.service.UserService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 用户接口：登录、列表、新增、修改、删除
 * 对应数据表：user
 */
@RestController
@RequestMapping("/user")
public class UserController {

    @Resource
    private UserService userService;

    /**
     * 登录：根据用户名和密码查询用户。
     * 返回 null 表示账号或密码错误，前端据此提示。
     */
    @PostMapping("/login")
    public User login(@RequestBody User loginUser) {
        if (loginUser.getUsername() == null || loginUser.getPassword() == null) {
            return null;
        }
        return userService.lambdaQuery()
                .eq(User::getUsername, loginUser.getUsername())
                .eq(User::getPassword, loginUser.getPassword())
                .one();
    }

    /**
     * 用户列表，管理员端和居民端注册时的重名校验都会用到。
     */
    @GetMapping("/list")
    public List<User> list() {
        return userService.lambdaQuery().orderByAsc(User::getId).list();
    }

    /**
     * 新增用户。兼容 /user/add 和原来的 /user 两个地址。
     * 未填写角色时默认为普通居民 USER，未填写密码时使用演示密码 123456。
     */
    @PostMapping({"", "/add"})
    public boolean add(@RequestBody User user) {
        if (user.getId() != null) {
            user.setId(null);
        }
        if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
            return false;
        }
        if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
            user.setPassword("123456");
        }
        if (user.getRole() == null || user.getRole().trim().isEmpty()) {
            user.setRole("USER");
        }
        // 用户名唯一，重复时直接返回失败
        long count = userService.lambdaQuery()
                .eq(User::getUsername, user.getUsername())
                .count();
        if (count > 0) {
            return false;
        }
        return userService.save(user);
    }

    /**
     * 修改用户信息（按 id 更新）。
     */
    @PutMapping("/update")
    public boolean update(@RequestBody User user) {
        if (user.getId() == null) {
            return false;
        }
        return userService.updateById(user);
    }

    /**
     * 按 id 删除用户，兼容 /user/delete/{id} 和 /user/delete?id=xxx。
     */
    @DeleteMapping("/delete/{id}")
    public boolean deleteById(@PathVariable Integer id) {
        return userService.removeById(id);
    }

    @DeleteMapping({"/delete", ""})
    public boolean delete(@RequestParam Integer id) {
        return userService.removeById(id);
    }
}
