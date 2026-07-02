package com.myhouse.server.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.util.SaResult;
import com.myhouse.server.entity.FootprintCategory;
import com.myhouse.server.service.FootprintCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/footprint-category")
public class FootprintCategoryController {

    @Autowired
    private FootprintCategoryService footprintCategoryService;

    // 查询足迹类别列表 (前台/后台均可匿名或登录访问)
    @GetMapping("/list")
    public SaResult list() {
        return footprintCategoryService.list();
    }

    // 新增足迹类别 (需鉴权)
    @PostMapping("/create")
    @SaCheckLogin
    public SaResult create(@RequestBody FootprintCategory category) {
        return footprintCategoryService.create(category);
    }

    // 修改足迹类别 (需鉴权)
    @PutMapping("/update")
    @SaCheckLogin
    public SaResult update(@RequestBody FootprintCategory category) {
        return footprintCategoryService.update(category);
    }

    // 删除足迹类别 (需鉴权)
    @DeleteMapping("/delete/{id}")
    @SaCheckLogin
    public SaResult delete(@PathVariable Long id) {
        return footprintCategoryService.delete(id);
    }
}
