package com.myhouse.server.service;

import cn.dev33.satoken.util.SaResult;
import com.myhouse.server.entity.AchievementMeta;

public interface AchievementMetaService {
    SaResult list();
    SaResult create(AchievementMeta meta);
    SaResult update(AchievementMeta meta);
    SaResult delete(Long id);
}
