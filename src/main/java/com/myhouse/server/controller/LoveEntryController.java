package com.myhouse.server.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.util.SaResult;
import com.myhouse.server.entity.LoveEntry;
import com.myhouse.server.service.LoveEntryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/love")
public class LoveEntryController {

    @Autowired
    private LoveEntryService loveEntryService;

    // Get love entries list (anonymous access allowed)
    @GetMapping("/list")
    public SaResult list() {
        return loveEntryService.list();
    }

    // Get love entry detail by ID or Slug (anonymous access allowed)
    @GetMapping("/detail/{idOrSlug}")
    public SaResult detail(@PathVariable String idOrSlug) {
        return loveEntryService.detail(idOrSlug);
    }

    // Create love entry (needs authentication)
    @PostMapping("/create")
    @SaCheckLogin
    public SaResult create(@RequestBody LoveEntry entry) {
        return loveEntryService.create(entry);
    }

    // Update love entry (needs authentication)
    @PutMapping("/update")
    @SaCheckLogin
    public SaResult update(@RequestBody LoveEntry entry) {
        return loveEntryService.update(entry);
    }

    // Delete love entry (needs authentication)
    @DeleteMapping("/delete/{id}")
    @SaCheckLogin
    public SaResult delete(@PathVariable Long id) {
        return loveEntryService.delete(id);
    }
}
