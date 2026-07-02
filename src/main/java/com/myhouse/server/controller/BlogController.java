package com.myhouse.server.controller;

import cn.dev33.satoken.util.SaResult;
import com.myhouse.server.entity.Blog;
import com.myhouse.server.service.BlogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/blogs")
public class BlogController {

    @Autowired
    private BlogService blogService;

    // Get article list (anonymous access allowed)
    @GetMapping("/list")
    public SaResult list() {
        return SaResult.data(blogService.getBlogsList());
    }

    // Get article detail by ID (anonymous access allowed)
    @GetMapping("/detail/{id}")
    public SaResult detailById(@PathVariable Long id) {
        return blogService.detailById(id);
    }

    // Get article detail by Slug (anonymous access allowed)
    @GetMapping("/detail/by-slug/{slug}")
    public SaResult detailBySlug(@PathVariable String slug) {
        return blogService.detailBySlug(slug);
    }

    // Create article (Intercepted by SaTokenConfigure route guard, needs authentication)
    @PostMapping("/create")
    public SaResult create(@RequestBody Blog blog) {
        return blogService.createBlog(blog);
    }

    // Update article (Intercepted by SaTokenConfigure route guard, needs authentication)
    @PutMapping("/update")
    public SaResult update(@RequestBody Blog blog) {
        return blogService.updateBlog(blog);
    }

    // Delete article (Intercepted by SaTokenConfigure route guard, needs authentication)
    @DeleteMapping("/delete/{id}")
    public SaResult delete(@PathVariable Long id) {
        return blogService.deleteBlog(id);
    }

    // Upload file for article cover (Intercepted by SaTokenConfigure route guard, needs authentication)
    @PostMapping("/upload")
    public SaResult upload(@RequestParam("file") MultipartFile file,
                           @RequestParam(value = "type", required = false, defaultValue = "blog") String type) {
        return blogService.uploadFile(file, type);
    }

    // Upload multiple files (Intercepted by SaTokenConfigure route guard, needs authentication)
    @PostMapping("/upload-batch")
    public SaResult uploadBatch(@RequestParam("files") MultipartFile[] files,
                                 @RequestParam(value = "type", required = false, defaultValue = "blog") String type) {
        return blogService.uploadBatch(files, type);
    }

    // AI Generate Summary (Intercepted by SaTokenConfigure route guard, needs authentication)
    @PostMapping("/generate-summary")
    public SaResult generateSummary(@RequestBody Map<String, String> payload) {
        String content = payload.get("content");
        return blogService.generateSummary(content);
    }
}
