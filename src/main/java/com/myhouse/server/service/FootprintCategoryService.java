package com.myhouse.server.service;

import cn.dev33.satoken.util.SaResult;
import com.myhouse.server.entity.FootprintCategory;

public interface FootprintCategoryService {
    SaResult list();
    SaResult create(FootprintCategory category);
    SaResult update(FootprintCategory category);
    SaResult delete(Long id);
}
