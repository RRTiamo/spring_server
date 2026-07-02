package com.myhouse.server.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.util.SaResult;
import com.myhouse.server.entity.AchievementMeta;
import com.myhouse.server.service.AchievementMetaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/achievement-metas")
public class AchievementMetaController {

    @Autowired
    private AchievementMetaService achievementMetaService;

    // 1. Get all achievement metadata items
    @GetMapping("/list")
    public SaResult list() {
        return achievementMetaService.list();
    }

    // 2. Create meta item
    @PostMapping("/create")
    @SaCheckLogin
    public SaResult create(@RequestBody AchievementMeta meta) {
        return achievementMetaService.create(meta);
    }

    // 3. Update meta item
    @PutMapping("/update")
    @SaCheckLogin
    public SaResult update(@RequestBody AchievementMeta meta) {
        return achievementMetaService.update(meta);
    }

    // 4. Delete meta item
    @DeleteMapping("/delete/{id}")
    @SaCheckLogin
    public SaResult delete(@PathVariable Long id) {
        return achievementMetaService.delete(id);
    }
}
