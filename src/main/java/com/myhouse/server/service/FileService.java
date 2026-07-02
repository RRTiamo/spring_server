package com.myhouse.server.service;

import cn.dev33.satoken.util.SaResult;

public interface FileService {
    SaResult getStorageType();
    SaResult getFileList();
    SaResult deleteFile(String fileName);
}
