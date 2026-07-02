package com.myhouse.server.service;

import cn.dev33.satoken.util.SaResult;
import com.myhouse.server.entity.LoveBucketItem;

public interface LoveBucketItemService {
    SaResult list();
    SaResult create(LoveBucketItem item);
    SaResult update(LoveBucketItem item);
    SaResult delete(Long id);
}
