package com.shop.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shop.common.Result;
import com.shop.entity.User;
import com.shop.service.UserService;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;

/**
 * 用户控制器
 * 处理用户登录、注册、商家管理等接口
 */
@RestController
@RequestMapping("/api/user")
public class UserController {
    private final UserService userService;
    
    public UserController(UserService userService) {
        this.userService = userService;
    }
    
    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<User> login(@RequestBody User user) {
        User result = userService.login(user.getUsername(), user.getPassword());
        if (result != null) {
            return Result.success(result);
        }
        return Result.error("用户名或密码错误");
    }
    
    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody User user) {
        user.setRole(0);
        if (userService.register(user)) {
            return Result.success();
        }
        return Result.error("注册失败，用户名已存在");
    }
    
    /**
     * 获取商家列表（管理员）
     */
    @GetMapping("/merchants")
    public Result<Page<User>> getMerchants(@RequestParam(defaultValue = "1") int page,
                                           @RequestParam(defaultValue = "10") int size) {
        return Result.success(userService.getMerchants(page, size));
    }
    
    /**
     * 添加商家（管理员）
     */
    @PostMapping("/merchant")
    public Result<Void> addMerchant(@Valid @RequestBody User user) {
        if (userService.addMerchant(user)) {
            return Result.success();
        }
        return Result.error("添加商家失败");
    }
    
    /**
     * 删除商家（管理员）
     */
    @DeleteMapping("/merchant/{id}")
    public Result<Void> deleteMerchant(@PathVariable Long id) {
        if (userService.deleteMerchant(id)) {
            return Result.success();
        }
        return Result.error("删除商家失败");
    }
    
    /**
     * 更新商家信息（管理员）
     */
    @PutMapping("/merchant/{id}")
    public Result<Void> updateMerchant(@PathVariable Long id, @RequestBody User user) {
        user.setId(id);
        if (userService.updateMerchant(user)) {
            return Result.success();
        }
        return Result.error("更新商家失败");
    }
    
    /**
     * 获取用户信息
     */
    @GetMapping("/{id}")
    public Result<User> getById(@PathVariable Long id) {
        User user = userService.getById(id);
        if (user != null) {
            user.setPassword(null);
            return Result.success(user);
        }
        return Result.error("用户不存在");
    }
}
