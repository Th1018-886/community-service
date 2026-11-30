package com.community.controller;

import com.community.entity.User;
import com.community.mapper.UserMapper;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/user")
public class UserController {
    @Resource
    private UserMapper userMapper;

    @GetMapping("/list")
    public List<User> list(){
        return userMapper.selectList(null);
    }

    @PostMapping("/add")
    public String add(@RequestBody User user){
        userMapper.insert(user);
        return "添加成功";
    }

    @PutMapping("/update")
    public String update(@RequestBody User user){
        userMapper.updateById(user);
        return "修改成功";
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable Integer id){
        userMapper.deleteById(id);
        return "删除成功";
    }
}
