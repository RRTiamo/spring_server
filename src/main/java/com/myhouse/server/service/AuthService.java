package com.myhouse.server.service;

import cn.dev33.satoken.util.SaResult;

public interface AuthService {
    SaResult login(String username, String password);
    SaResult logout();
    SaResult status();
}
