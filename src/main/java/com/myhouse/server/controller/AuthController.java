package com.myhouse.server.controller;

import cn.dev33.satoken.util.SaResult;
import com.myhouse.server.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    public SaResult login(@RequestParam String username, @RequestParam String password) {
        return authService.login(username, password);
    }

    @PostMapping("/logout")
    public SaResult logout() {
        return authService.logout();
    }

    @GetMapping("/status")
    public SaResult status() {
        return authService.status();
    }
}
