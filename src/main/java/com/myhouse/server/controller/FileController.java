package com.myhouse.server.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.util.SaResult;
import com.myhouse.server.service.FileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/files")
@SaCheckLogin
public class FileController {

    @Autowired
    private FileService fileService;

    /**
     * 获取当前的存储介质配置及空间基本信息
     */
    @GetMapping("/storage-type")
    public SaResult getStorageType() {
        return fileService.getStorageType();
    }

    /**
     * 列出所有的文件列表
     */
    @GetMapping("/list")
    public SaResult getFileList() {
        return fileService.getFileList();
    }

    /**
     * 删除指定的文件
     */
    @DeleteMapping("/delete")
    public SaResult deleteFile(@RequestParam String fileName) {
        return fileService.deleteFile(fileName);
    }
}
