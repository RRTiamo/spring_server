package com.myhouse.server.service;

import cn.dev33.satoken.util.SaResult;
import com.myhouse.server.entity.Achievement;

public interface AchievementService {
    SaResult list();
    SaResult create(Achievement achievement);
    SaResult update(Achievement achievement);
    SaResult delete(Long id);
}
