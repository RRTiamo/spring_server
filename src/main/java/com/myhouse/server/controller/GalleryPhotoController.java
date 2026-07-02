package com.myhouse.server.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.util.SaResult;
import com.myhouse.server.entity.GalleryPhoto;
import com.myhouse.server.service.GalleryPhotoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/gallery")
public class GalleryPhotoController {

    @Autowired
    private GalleryPhotoService galleryPhotoService;

    // Get photo list (anonymous access allowed)
    @GetMapping("/list")
    public SaResult list() {
        return galleryPhotoService.list();
    }

    // Get photo detail by ID or Slug (anonymous access allowed)
    @GetMapping("/detail/{idOrSlug}")
    public SaResult detail(@PathVariable String idOrSlug) {
        return galleryPhotoService.detail(idOrSlug);
    }

    // Create photo (needs authentication)
    @PostMapping("/create")
    @SaCheckLogin
    public SaResult create(@RequestBody GalleryPhoto photo) {
        return galleryPhotoService.create(photo);
    }

    // Update photo (needs authentication)
    @PutMapping("/update")
    @SaCheckLogin
    public SaResult update(@RequestBody GalleryPhoto photo) {
        return galleryPhotoService.update(photo);
    }

    // Delete photo (needs authentication)
    @DeleteMapping("/delete/{id}")
    @SaCheckLogin
    public SaResult delete(@PathVariable Long id) {
        return galleryPhotoService.delete(id);
    }
}
