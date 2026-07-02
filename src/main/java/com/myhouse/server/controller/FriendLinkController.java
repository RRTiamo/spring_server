package com.myhouse.server.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.util.SaResult;
import com.myhouse.server.entity.FriendLink;
import com.myhouse.server.service.FriendLinkService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/links")
public class FriendLinkController {

    @Autowired
    private FriendLinkService friendLinkService;

    // 1. Get link list (anonymous access allowed)
    @GetMapping("/list")
    public SaResult list() {
        return friendLinkService.list();
    }

    // 2. Create link (restricted to admin with @SaCheckLogin)
    @PostMapping("/create")
    @SaCheckLogin
    public SaResult create(@RequestBody FriendLink link) {
        return friendLinkService.create(link);
    }

    // 3. Update link (restricted to admin with @SaCheckLogin)
    @PostMapping("/update")
    @SaCheckLogin
    public SaResult update(@RequestBody FriendLink link) {
        return friendLinkService.update(link);
    }

    // 4. Delete link (restricted to admin with @SaCheckLogin)
    @DeleteMapping("/delete/{id}")
    @SaCheckLogin
    public SaResult delete(@PathVariable Long id) {
        return friendLinkService.delete(id);
    }
}
