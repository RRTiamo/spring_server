package com.myhouse.server.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.util.SaResult;
import com.myhouse.server.entity.PondFeedbackType;
import com.myhouse.server.service.PondFeedbackTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/pond/feedback-type")
public class PondFeedbackTypeController {

    @Autowired
    private PondFeedbackTypeService pondFeedbackTypeService;

    // 1. 获取反馈类型列表
    @GetMapping("/list")
    public SaResult getList() {
        return pondFeedbackTypeService.getList();
    }

    // 2. 新增反馈类型
    @PostMapping("/create")
    @SaCheckLogin
    public SaResult create(@RequestBody PondFeedbackType type) {
        return pondFeedbackTypeService.create(type);
    }

    // 3. 编辑修改反馈类型
    @PutMapping("/update")
    @SaCheckLogin
    public SaResult update(@RequestBody PondFeedbackType type) {
        return pondFeedbackTypeService.update(type);
    }

    // 4. 删除反馈类型
    @DeleteMapping("/delete/{id}")
    @SaCheckLogin
    public SaResult delete(@PathVariable Long id) {
        return pondFeedbackTypeService.delete(id);
    }
}
