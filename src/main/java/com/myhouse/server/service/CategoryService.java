package com.myhouse.server.service;

import cn.dev33.satoken.util.SaResult;
import com.myhouse.server.entity.Category;

public interface CategoryService {
    SaResult list();
    SaResult create(Category category);
    SaResult update(Category category);
    SaResult delete(Long id);
}
