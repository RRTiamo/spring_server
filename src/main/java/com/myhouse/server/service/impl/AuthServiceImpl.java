package com.myhouse.server.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.dev33.satoken.util.SaResult;
import com.myhouse.server.service.AuthService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class AuthServiceImpl implements AuthService {

    private final String adminUsername;
    private final String adminPassword;

    public AuthServiceImpl(
            @Value("${app.admin.username:admin}") String adminUsername,
            @Value("${app.admin.password:}") String adminPassword) {
        this.adminUsername = adminUsername;
        this.adminPassword = adminPassword;
    }

    @Override
    public SaResult login(String username, String password) {
        if (adminPassword.isBlank()) {
            return SaResult.error("管理员密码未配置");
        }
        if (adminUsername.equals(username) && adminPassword.equals(password)) {
            StpUtil.login(adminUsername);
            Map<String, Object> data = new HashMap<>();
            data.put("token", StpUtil.getTokenValue());
            data.put("username", username);
            return SaResult.data(data).setMsg("登录成功");
        }
        return SaResult.error("用户名或密码错误");
    }

    @Override
    public SaResult logout() {
        StpUtil.logout();
        return SaResult.ok("已安全登出");
    }

    @Override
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
