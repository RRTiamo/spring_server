package com.myhouse.server.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.util.SaResult;
import com.myhouse.server.entity.PondFeedback;
import com.myhouse.server.entity.PondTag;
import com.myhouse.server.service.PondFeedbackService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
public class PondFeedbackController {

    @Autowired
    private PondFeedbackService pondFeedbackService;

    // Helper: Get Client IP address
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    // ==========================================
    //            1. 前台公开 API
    // ==========================================

    // 1.1 提交建议或吐槽 (POST /pond/feedback)
    @PostMapping("/pond/feedback")
    public SaResult submitFeedback(@RequestBody PondFeedback feedback, HttpServletRequest request) {
        String ip = getClientIp(request);
        String ua = request.getHeader("User-Agent");
        return pondFeedbackService.submitFeedback(feedback, ip, ua);
    }

    // 1.2 获取公开列表 (GET /pond/feedback)
    @GetMapping("/pond/feedback")
    public SaResult listFeedback(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String category) {
        return pondFeedbackService.listFeedback(page, pageSize, category);
    }

    // 1.3 点赞 (POST /pond/feedback/{id}/like)
    @PostMapping("/pond/feedback/{id}/like")
    public SaResult likeFeedback(@PathVariable Long id, HttpServletRequest request) {
        String ip = getClientIp(request);
        String ua = request.getHeader("User-Agent");
        return pondFeedbackService.likeFeedback(id, ip, ua);
    }

    // 1.4 获取详情 (GET /pond/feedback/{id})
    @GetMapping("/pond/feedback/{id}")
    public SaResult getFeedbackDetail(@PathVariable Long id) {
        return pondFeedbackService.getFeedbackDetail(id);
    }

    // ==========================================
    //            2. 后台管理 API
    // ==========================================

    // 2.1 获取后台列表 (GET /admin/pond/feedback)
    @GetMapping("/admin/pond/feedback")
    @SaCheckLogin
    public SaResult adminListFeedback(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String category) {
        return pondFeedbackService.adminListFeedback(page, pageSize, status, category);
    }

    // 2.2 审核通过 (PUT /admin/pond/feedback/{id}/approve)
    @PutMapping("/admin/pond/feedback/{id}/approve")
    @SaCheckLogin
    public SaResult approveFeedback(@PathVariable Long id) {
        return pondFeedbackService.approveFeedback(id);
    }

    // 2.3 拒绝展示 (PUT /admin/pond/feedback/{id}/reject)
    @PutMapping("/admin/pond/feedback/{id}/reject")
    @SaCheckLogin
    public SaResult rejectFeedback(@PathVariable Long id) {
        return pondFeedbackService.rejectFeedback(id);
    }

    // 2.4 采纳建议 (PUT /admin/pond/feedback/{id}/adopt)
    @PutMapping("/admin/pond/feedback/{id}/adopt")
    @SaCheckLogin
    public SaResult adoptFeedback(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String adoptedNote = body != null ? body.get("adoptedNote") : "";
        return pondFeedbackService.adoptFeedback(id, adoptedNote);
    }

    // 2.4-a 重置为待审核 (PUT /admin/pond/feedback/{id}/pending)
    @PutMapping("/admin/pond/feedback/{id}/pending")
    @SaCheckLogin
    public SaResult resetToPending(@PathVariable Long id) {
        return pondFeedbackService.resetToPending(id);
    }

    // 2.4-b 标记为已完成 (PUT /admin/pond/feedback/{id}/complete)
    @PutMapping("/admin/pond/feedback/{id}/complete")
    @SaCheckLogin
    public SaResult completeFeedback(@PathVariable Long id) {
        return pondFeedbackService.completeFeedback(id);
    }

    // 2.5 管理员回复 (POST /admin/pond/feedback/{id}/reply)
    @PostMapping("/admin/pond/feedback/{id}/reply")
    @SaCheckLogin
    public SaResult adminReplyFeedback(
            @PathVariable Long id,
            @RequestBody Map<String, String> body,
            HttpServletRequest request) {
        String content = body != null ? body.get("content") : "";
        String ip = getClientIp(request);
        String ua = request.getHeader("User-Agent");
        return pondFeedbackService.adminReplyFeedback(id, content, ip, ua);
    }

    // 2.6 置顶切换 (PUT /admin/pond/feedback/{id}/pin)
    @PutMapping("/admin/pond/feedback/{id}/pin")
    @SaCheckLogin
    public SaResult togglePinFeedback(@PathVariable Long id) {
        return pondFeedbackService.togglePinFeedback(id);
    }

    // 2.7 精选切换 (PUT /admin/pond/feedback/{id}/feature)
    @PutMapping("/admin/pond/feedback/{id}/feature")
    @SaCheckLogin
    public SaResult toggleFeatureFeedback(@PathVariable Long id) {
        return pondFeedbackService.toggleFeatureFeedback(id);
    }

    // 2.8 逻辑删除 (DELETE /admin/pond/feedback/{id})
    @DeleteMapping("/admin/pond/feedback/{id}")
    @SaCheckLogin
    public SaResult deleteFeedback(@PathVariable Long id) {
        return pondFeedbackService.deleteFeedback(id);
    }

    // 2.9 获取全部可用标签列表 (GET /admin/pond/tags)
    @GetMapping("/admin/pond/tags")
    @SaCheckLogin
    public SaResult listAllTags() {
        return pondFeedbackService.listAllTags();
    }

    // 2.10 反馈打标签绑定 (POST /admin/pond/feedback/{id}/tags)
    @PostMapping("/admin/pond/feedback/{id}/tags")
    @SaCheckLogin
    public SaResult bindFeedbackTags(@PathVariable Long id, @RequestBody List<Long> tagIds) {
        return pondFeedbackService.bindFeedbackTags(id, tagIds);
    }

    // 2.11 新增标签 (POST /admin/pond/tags)
    @PostMapping("/admin/pond/tags")
    @SaCheckLogin
    public SaResult addPondTag(@RequestBody PondTag tag) {
        return pondFeedbackService.addPondTag(tag);
    }

    // 2.12 修改标签 (PUT /admin/pond/tags/{id})
    @PutMapping("/admin/pond/tags/{id}")
    @SaCheckLogin
    public SaResult updatePondTag(@PathVariable Long id, @RequestBody PondTag tag) {
        return pondFeedbackService.updatePondTag(id, tag);
    }

    // 2.13 删除标签 (DELETE /admin/pond/tags/{id})
    @DeleteMapping("/admin/pond/tags/{id}")
    @SaCheckLogin
    public SaResult deletePondTag(@PathVariable Long id) {
        return pondFeedbackService.deletePondTag(id);
    }
}
