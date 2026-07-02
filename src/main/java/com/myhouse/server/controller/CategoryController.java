package com.myhouse.server.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.util.SaResult;
import com.myhouse.server.entity.Category;
import com.myhouse.server.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/categories")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    // Get flat category list (anonymous access allowed)
    @GetMapping("/list")
    public SaResult list() {
        return categoryService.list();
    }

    // Create category (needs authentication)
    @PostMapping("/create")
    @SaCheckLogin
    public SaResult create(@RequestBody Category category) {
        return categoryService.create(category);
    }

    // Update category (needs authentication)
    @PutMapping("/update")
    @SaCheckLogin
    public SaResult update(@RequestBody Category category) {
        return categoryService.update(category);
    }

    // Delete category (needs authentication)
    @DeleteMapping("/delete/{id}")
    @SaCheckLogin
    public SaResult delete(@PathVariable Long id) {
        return categoryService.delete(id);
    }
}
