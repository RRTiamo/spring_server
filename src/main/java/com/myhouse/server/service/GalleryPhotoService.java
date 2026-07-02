package com.myhouse.server.service;

import cn.dev33.satoken.util.SaResult;
import com.myhouse.server.entity.GalleryPhoto;

public interface GalleryPhotoService {
    SaResult list();
    SaResult detail(String idOrSlug);
    SaResult create(GalleryPhoto photo);
    SaResult update(GalleryPhoto photo);
    SaResult delete(Long id);
}
