package com.myhouse.server.service;

import cn.dev33.satoken.util.SaResult;
import com.myhouse.server.entity.FriendLink;

public interface FriendLinkService {
    SaResult list();
    SaResult create(FriendLink link);
    SaResult update(FriendLink link);
    SaResult delete(Long id);
}
