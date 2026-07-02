package com.myhouse.server.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.util.SaResult;
import com.myhouse.server.entity.Achievement;
import com.myhouse.server.service.AchievementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/achievements")
public class AchievementController {

    @Autowired
    private AchievementService achievementService;

    // 1. Get achievement list (anonymous access allowed, sorted by achieveDate desc)
    @GetMapping("/list")
    public SaResult list() {
        return achievementService.list();
    }

    // 2. Create achievement
    @PostMapping("/create")
    @SaCheckLogin
    public SaResult create(@RequestBody Achievement achievement) {
        return achievementService.create(achievement);
    }

    // 3. Update achievement
    @PutMapping("/update")
    @SaCheckLogin
    public SaResult update(@RequestBody Achievement achievement) {
        return achievementService.update(achievement);
    }

    // 4. Delete achievement
    @DeleteMapping("/delete/{id}")
    @SaCheckLogin
    public SaResult delete(@PathVariable Long id) {
        return achievementService.delete(id);
    }
}
