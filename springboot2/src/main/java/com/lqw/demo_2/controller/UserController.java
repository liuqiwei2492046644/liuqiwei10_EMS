package com.lqw.demo_2.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lqw.demo_2.common.Result;
import com.lqw.demo_2.entity.User;
import com.lqw.demo_2.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.Map;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Result<?> login(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");

        if (username == null || username.trim().isEmpty() ||
                password == null || password.trim().isEmpty()) {
            return Result.error("用户名或密码不能为空");
        }

        String token = userService.login(username, password);

        if (token != null) {
            return Result.success("登录成功", Collections.singletonMap("token", token));
        } else {
            return Result.error("用户名或密码错误");
        }
    }

    @PostMapping("/logout")
    public Result<String> logout(@RequestHeader("Authorization") String token) {
        // JWT是无状态的，服务端不需要特殊处理
        // 如果需要实现token黑名单，可以在这里添加逻辑
        return Result.success("退出成功");
    }

    @GetMapping("/check-login")
    public Result<User> checkLogin(@RequestHeader("Authorization") String token) {
        User user = userService.checkToken(token);
        if (user != null) {
            return Result.success("已登录", user);
        } else {
            return Result.error("未登录或登录已过期");
        }
    }

    @PostMapping("/register")
    public Result<String> register(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");
        String confirmPassword = request.get("confirmPassword");
        String email = request.get("email");

        if (username == null || username.trim().isEmpty()) {
            return Result.error("用户名不能为空");
        }

        if (password == null || password.trim().isEmpty()) {
            return Result.error("密码不能为空");
        }

        if (!password.equals(confirmPassword)) {
            return Result.error("两次密码输入不一致");
        }

        if (email == null || email.trim().isEmpty()) {
            return Result.error("邮箱不能为空");
        }

        if (!userService.isEmailValid(email)) {
            return Result.error("邮箱格式不正确");
        }

        boolean success = userService.register(username, password, email);

        if (success) {
            return Result.success("注册成功");
        } else {
            return Result.error("用户名已存在");
        }
    }

    @GetMapping("/list")
    public Result<Page<User>> getUserList(@RequestParam(defaultValue = "1") int page,
                                          @RequestParam(defaultValue = "10") int size,
                                          @RequestParam(required = false) String username) {
        Page<User> userPage = userService.getUserList(page, size, username);

        // 隐藏密码信息
        userPage.getRecords().forEach(user -> user.setPassword(null));

        return Result.success("查询成功", userPage);
    }

    @DeleteMapping("/delete/{id}")
    public Result<String> deleteUser(@PathVariable Long id) {
        boolean success = userService.deleteUser(id);

        if (success) {
            return Result.success("删除用户成功");
        } else {
            return Result.error("删除用户失败");
        }
    }
}