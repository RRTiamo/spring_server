package com.myhouse.server.service;

import cn.dev33.satoken.util.SaResult;
import com.myhouse.server.entity.LoveTimeCapsule;

public interface LoveTimeCapsuleService {
    SaResult list();
    SaResult create(LoveTimeCapsule capsule);
    SaResult update(LoveTimeCapsule capsule);
    SaResult delete(Long id);
}
