package com.myhouse.server.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.util.SaResult;
import com.myhouse.server.entity.LoveTimeCapsule;
import com.myhouse.server.service.LoveTimeCapsuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/love/capsule")
@CrossOrigin
public class LoveTimeCapsuleController {

    @Autowired
    private LoveTimeCapsuleService loveTimeCapsuleService;

    // Get capsule list
    @GetMapping("/list")
    public SaResult list() {
        return loveTimeCapsuleService.list();
    }

    // Create capsule
    @PostMapping("/create")
    @SaCheckLogin
    public SaResult create(@RequestBody LoveTimeCapsule capsule) {
        return loveTimeCapsuleService.create(capsule);
    }

    // Update capsule
    @PutMapping("/update")
    @SaCheckLogin
    public SaResult update(@RequestBody LoveTimeCapsule capsule) {
        return loveTimeCapsuleService.update(capsule);
    }

    // Delete capsule
    @DeleteMapping("/delete/{id}")
    @SaCheckLogin
    public SaResult delete(@PathVariable Long id) {
        return loveTimeCapsuleService.delete(id);
    }
}
