package com.myhouse.server.service;

import cn.dev33.satoken.util.SaResult;
import com.myhouse.server.entity.LoveEntry;

public interface LoveEntryService {
    SaResult list();
    SaResult detail(String idOrSlug);
    SaResult create(LoveEntry entry);
    SaResult update(LoveEntry entry);
    SaResult delete(Long id);
}
