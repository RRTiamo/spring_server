package com.myhouse.server.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.util.SaResult;
import com.myhouse.server.entity.LoveBucketItem;
import com.myhouse.server.service.LoveBucketItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/love/bucket")
@CrossOrigin
public class LoveBucketItemController {

    @Autowired
    private LoveBucketItemService loveBucketItemService;

    // Get bucket list items
    @GetMapping("/list")
    public SaResult list() {
        return loveBucketItemService.list();
    }

    // Create bucket item
    @PostMapping("/create")
    @SaCheckLogin
    public SaResult create(@RequestBody LoveBucketItem item) {
        return loveBucketItemService.create(item);
    }

    // Update bucket item
    @PutMapping("/update")
    @SaCheckLogin
    public SaResult update(@RequestBody LoveBucketItem item) {
        return loveBucketItemService.update(item);
    }

    // Delete bucket item
    @DeleteMapping("/delete/{id}")
    @SaCheckLogin
    public SaResult delete(@PathVariable Long id) {
        return loveBucketItemService.delete(id);
    }
}
