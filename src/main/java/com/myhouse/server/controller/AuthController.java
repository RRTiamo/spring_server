package com.myhouse.server.controller;

import cn.dev33.satoken.stp.StpUtil;
import cn.dev33.satoken.util.SaResult;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    // Default mock admin credentials
    private static final String ADMIN_USER = "admin";
    private static final String ADMIN_PASS = "123456";

    @PostMapping("/login")
    public SaResult login(@RequestParam String username, @RequestParam String password) {
        if (ADMIN_USER.equals(username) && ADMIN_PASS.equals(password)) {
            StpUtil.login("admin");
            Map<String, Object> data = new HashMap<>();
            data.put("token", StpUtil.getTokenValue());
            data.put("username", username);
            return SaResult.data(data).setMsg("登录成功");
        }
        return SaResult.error("用户名或密码错误");
    }

    @PostMapping("/logout")
    public SaResult logout() {
        StpUtil.logout();
        return SaResult.ok("已安全登出");
    }

    @GetMapping("/status")
    public SaResult status() {
        boolean loggedIn = StpUtil.isLogin();
        Map<String, Object> data = new HashMap<>();
        data.put("isLogin", loggedIn);
        if (loggedIn) {
            data.put("username", StpUtil.getLoginId());
            data.put("token", StpUtil.getTokenValue());
        }
        return SaResult.data(data);
    }
}
