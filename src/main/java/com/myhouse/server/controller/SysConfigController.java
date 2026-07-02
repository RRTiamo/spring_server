package com.myhouse.server.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.util.SaResult;
import com.myhouse.server.entity.SysConfig;
import com.myhouse.server.service.SysConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/config")
public class SysConfigController {

    @Autowired
    private SysConfigService sysConfigService;

    // 向后兼容，代理调用 Service 的配置获取逻辑
    public String getConfigValue(String key, String defaultValue) {
        return sysConfigService.getConfigValue(key, defaultValue);
    }

    // Get public configs (no authentication needed)
    @GetMapping("/public")
    public SaResult getPublicConfigs() {
        return sysConfigService.getPublicConfigs();
    }

    // Get all system configs (needs authentication)
    @GetMapping("/list")
    @SaCheckLogin
    public SaResult list() {
        return sysConfigService.list();
    }

    // Batch update configs (needs authentication)
    @PostMapping("/update-batch")
    @SaCheckLogin
    public SaResult updateBatch(@RequestBody List<SysConfig> configList) {
        return sysConfigService.batchSaveConfigs(configList);
    }

    @GetMapping("/database")
    @SaCheckLogin
    public SaResult getDatabaseConfig() {
        return sysConfigService.getDatabaseConfig();
    }

    @PostMapping("/database")
    @SaCheckLogin
    public SaResult updateDatabaseConfig(@RequestBody SysConfigService.DatabaseConfig config) {
        return sysConfigService.updateDatabaseConfig(config);
    }
}
