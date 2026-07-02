package com.myhouse.server.service;

import cn.dev33.satoken.util.SaResult;
import com.myhouse.server.entity.PondFeedbackType;

public interface PondFeedbackTypeService {
    SaResult getList();
    SaResult create(PondFeedbackType type);
    SaResult update(PondFeedbackType type);
    SaResult delete(Long id);
}
