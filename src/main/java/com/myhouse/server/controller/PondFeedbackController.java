package com.myhouse.server.controller;

import cn.dev33.satoken.util.SaResult;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.myhouse.server.config.MyBatisPlusConfig;
import com.myhouse.server.entity.*;
import com.myhouse.server.mapper.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@RestController
public class PondFeedbackController {

    @Autowired(required = false)
    private PondFeedbackMapper feedbackMapper;

    @Autowired(required = false)
    private PondFeedbackReplyMapper replyMapper;

    @Autowired(required = false)
    private PondFeedbackLikeMapper likeMapper;

    @Autowired(required = false)
    private PondTagMapper tagMapper;

    @Autowired(required = false)
    private PondFeedbackTagMapper feedbackTagMapper;

    // In-memory mock database for fallback
    public static final List<PondFeedback> mockFeedbacks = new CopyOnWriteArrayList<>();
    public static final List<PondFeedbackReply> mockReplies = new CopyOnWriteArrayList<>();
    public static final List<PondFeedbackLike> mockLikes = new CopyOnWriteArrayList<>();
    public static final List<PondTag> mockTags = new CopyOnWriteArrayList<>();
    public static final List<PondFeedbackTag> mockFeedbackTags = new CopyOnWriteArrayList<>();
    private static final AtomicLong idGenerator = new AtomicLong(100);

    static {
        // Initialize default tags
        String[] tagNames = {"UI", "后台", "性能", "恋爱空间", "首页动画"};
        String[] tagColors = {"#ec4899", "#3b82f6", "#10b981", "#f43f5e", "#8b5cf6"};
        for (int i = 0; i < tagNames.length; i++) {
            PondTag tag = new PondTag();
            tag.setId((long) (i + 1));
            tag.setName(tagNames[i]);
            tag.setColor(tagColors[i]);
            tag.setCreatedAt(LocalDateTime.now().minusDays(30));
            mockTags.add(tag);
        }

        // Initialize mock feedback 1 - Praise
        PondFeedback f1 = new PondFeedback();
        f1.setId(1L);
        f1.setNickname("小橘子");
        f1.setAvatar("/assets/fish-1.png");
        f1.setEmail("orange@example.com");
        f1.setWebsite("https://orange.dev");
        f1.setContent("哇，这个私人数字档案馆的页面设计太棒了！特别是背景中那种水彩质感的心情流体渲染，配上 GSAP 的阻尼 3D 偏转效果，简直把细节控的审美拿捏得死死的！加油博主！");
        f1.setSource("website");
        f1.setCategory("praise");
        f1.setStatus("approved");
        f1.setIsPublic(true);
        f1.setIsPinned(true);
        f1.setIsFeatured(true);
        f1.setIsAnonymous(false);
        f1.setLikeCount(15);
        f1.setReplyCount(1);
        f1.setViewCount(120);
        f1.setAdopted(false);
        f1.setDeleted(false);
        f1.setIp("127.0.0.1");
        f1.setUserAgent("Mozilla/5.0");
        f1.setSortOrder(10);
        f1.setCreatedAt(LocalDateTime.now().minusDays(3));
        f1.setUpdatedAt(LocalDateTime.now().minusDays(3));
        mockFeedbacks.add(f1);

        PondFeedbackTag ft1 = new PondFeedbackTag();
        ft1.setId(1L);
        ft1.setFeedbackId(1L);
        ft1.setTagId(1L); // UI Tag
        mockFeedbackTags.add(ft1);

        PondFeedbackReply r1 = new PondFeedbackReply();
        r1.setId(1L);
        r1.setFeedbackId(1L);
        r1.setParentId(null);
        r1.setNickname("RRTiamo (博主)");
        r1.setAvatar("/life-assets/avatar.jpg");
        r1.setContent("谢谢你的喜欢！写前端最开心的就是能用代码把心里的想法‘物理显化’出来。流体背景和 3D 卡片确实调了很久，能被你注意到这些细节真的非常欣慰！");
        r1.setIsAdmin(true);
        r1.setIsPublic(true);
        r1.setIp("127.0.0.1");
        r1.setUserAgent("Chrome");
        r1.setDeleted(false);
        r1.setCreatedAt(LocalDateTime.now().minusDays(2).plusHours(2));
        r1.setUpdatedAt(LocalDateTime.now().minusDays(2).plusHours(2));
        mockReplies.add(r1);

        // Initialize mock feedback 2 - Suggestion (Adopted)
        PondFeedback f2 = new PondFeedback();
        f2.setId(2L);
        f2.setNickname("代码深海");
        f2.setAvatar("/assets/fish-3.png");
        f2.setEmail("deepcode@example.com");
        f2.setWebsite("");
        f2.setContent("强烈建议在管理端增加快速切换主题颜色的控制台，或者是允许一键更换视频和图片背景。每次想更换背景都要改代码有点麻烦，如果能直接在后台上传更换就更酷了！");
        f2.setSource("website");
        f2.setCategory("suggestion");
        f2.setStatus("done");
        f2.setIsPublic(true);
        f2.setIsPinned(false);
        f2.setIsFeatured(false);
        f2.setIsAnonymous(false);
        f2.setLikeCount(8);
        f2.setReplyCount(1);
        f2.setViewCount(80);
        f2.setAdopted(true);
        f2.setAdoptedNote("已在系统配置后台成功接入了‘自定义外观背景’、‘配置背景视频/图片壁纸’的功能。您现在可以直接在‘系统配置’里上传或选择照片墙里的图片作为全站背景啦！");
        f2.setAdoptedAt(LocalDateTime.now().minusDays(1));
        f2.setDeleted(false);
        f2.setIp("127.0.0.1");
        f2.setUserAgent("Mozilla/5.0");
        f2.setSortOrder(5);
        f2.setCreatedAt(LocalDateTime.now().minusDays(5));
        f2.setUpdatedAt(LocalDateTime.now().minusDays(1));
        mockFeedbacks.add(f2);

        PondFeedbackTag ft2 = new PondFeedbackTag();
        ft2.setId(2L);
        ft2.setFeedbackId(2L);
        ft2.setTagId(2L); // Backend Tag
        mockFeedbackTags.add(ft2);

        PondFeedbackReply r2 = new PondFeedbackReply();
        r2.setId(2L);
        r2.setFeedbackId(2L);
        r2.setParentId(null);
        r2.setNickname("RRTiamo (博主)");
        r2.setAvatar("/life-assets/avatar.jpg");
        r2.setContent("这个改进点提得太及时了！最近重构了系统配置页面，已经把外观配置、背景切换和视频链接动态绑定的模块都完成了，目前前台已支持一键实时换肤和背景视频渲染，欢迎测试！");
        r2.setIsAdmin(true);
        r2.setIsPublic(true);
        r2.setIp("127.0.0.1");
        r2.setUserAgent("Chrome");
        r2.setDeleted(false);
        r2.setCreatedAt(LocalDateTime.now().minusDays(4));
        r2.setUpdatedAt(LocalDateTime.now().minusDays(4));
        mockReplies.add(r2);
    }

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
        if (feedback == null || feedback.getContent() == null || feedback.getContent().trim().isEmpty()) {
            return SaResult.error("反馈内容不能为空");
        }
        String content = feedback.getContent().trim();
        if (content.length() < 5 || content.length() > 1000) {
            return SaResult.error("内容字数必须在 5 到 1000 字之间");
        }
        if (feedback.getNickname() == null || feedback.getNickname().trim().isEmpty()) {
            feedback.setNickname("小鱼访客");
        }
        
        feedback.setNickname(feedback.getNickname().trim());
        feedback.setContent(content);
        feedback.setIp(getClientIp(request));
        feedback.setUserAgent(request.getHeader("User-Agent"));
        
        // 初始设置
        feedback.setStatus("pending");
        feedback.setIsPublic(false);
        feedback.setIsPinned(false);
        feedback.setIsFeatured(false);
        feedback.setLikeCount(0);
        feedback.setReplyCount(0);
        feedback.setViewCount(0);
        feedback.setAdopted(false);
        feedback.setSortOrder(0);
        feedback.setDeleted(false);
        feedback.setCreatedAt(LocalDateTime.now());
        feedback.setUpdatedAt(LocalDateTime.now());

        if (feedback.getIsAnonymous() != null && feedback.getIsAnonymous()) {
            feedback.setNickname("匿名小鱼");
            // 随机分配一个小鱼颜色
            String[] fishColors = {"red", "blue", "green", "orange", "purple"};
            int index = (int)(Math.random() * fishColors.length);
            feedback.setAvatar(fishColors[index]);
        } else {
            if (feedback.getAvatar() == null || feedback.getAvatar().trim().isEmpty()) {
                feedback.setAvatar("orange");
            }
        }

        if (MyBatisPlusConfig.isDbAvailable() && feedbackMapper != null) {
            try {
                feedback.setSource("website");
                feedbackMapper.insert(feedback);
                return SaResult.data(feedback).setMsg("您的反馈已提交，博主会在后台审核后为您公开展示！感谢！");
            } catch (Exception e) {
                System.err.println("Save feedback to DB failed: " + e.getMessage());
            }
        }

        // Mock Fallback
        feedback.setId(idGenerator.incrementAndGet());
        mockFeedbacks.add(feedback);
        return SaResult.data(feedback).setMsg("您的反馈已提交（演示模式），博主会在后台审核后为您公开展示！");
    }

    // 1.2 获取公开列表 (GET /pond/feedback)
    @GetMapping("/pond/feedback")
    public SaResult listFeedback(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String category) {
        
        List<PondFeedback> publicList = new ArrayList<>();
        
        if (MyBatisPlusConfig.isDbAvailable() && feedbackMapper != null) {
            try {
                QueryWrapper<PondFeedback> query = new QueryWrapper<>();
                // 只看审核通过/已采纳/已完成，且未删除的
                query.in("status", "approved", "adopted", "done")
                     .eq("deleted", 0);
                if (category != null && !category.trim().isEmpty() && !"all".equalsIgnoreCase(category)) {
                    query.eq("category", category);
                }
                query.orderByDesc("is_pinned")
                     .orderByDesc("sort_order")
                     .orderByDesc("created_at");

                List<PondFeedback> list = feedbackMapper.selectList(query);
                
                // 关联数据查询组装
                for (PondFeedback fb : list) {
                    fb.setTags(getTagsForFeedback(fb.getId()));
                    fb.setReplies(getRepliesForFeedback(fb.getId(), true));
                    publicList.add(fb);
                }
                
                // 进行内存假分页
                int start = (page - 1) * pageSize;
                int end = Math.min(start + pageSize, publicList.size());
                if (start > publicList.size()) {
                    return SaResult.data(new ArrayList<>());
                }
                return SaResult.data(publicList.subList(start, end)).setMsg("数据库数据");
            } catch (Exception e) {
                System.err.println("Load feedback from DB failed: " + e.getMessage());
            }
        }

        // Mock Fallback List
        List<PondFeedback> mockFiltered = mockFeedbacks.stream()
                .filter(f -> ("approved".equals(f.getStatus()) || "adopted".equals(f.getStatus()) || "done".equals(f.getStatus()))
                        && !f.getDeleted())
                .filter(f -> category == null || category.trim().isEmpty() || "all".equalsIgnoreCase(category) || category.equals(f.getCategory()))
                .sorted((a, b) -> {
                    if (b.getIsPinned().compareTo(a.getIsPinned()) != 0) {
                        return b.getIsPinned().compareTo(a.getIsPinned());
                    }
                    if (b.getSortOrder().compareTo(a.getSortOrder()) != 0) {
                        return b.getSortOrder().compareTo(a.getSortOrder());
                    }
                    return b.getCreatedAt().compareTo(a.getCreatedAt());
                })
                .collect(Collectors.toList());

        for (PondFeedback fb : mockFiltered) {
            fb.setTags(getMockTagsForFeedback(fb.getId()));
            fb.setReplies(getMockRepliesForFeedback(fb.getId(), true));
            publicList.add(fb);
        }

        int start = (page - 1) * pageSize;
        int end = Math.min(start + pageSize, publicList.size());
        if (start > publicList.size()) {
            return SaResult.data(new ArrayList<>());
        }
        return SaResult.data(publicList.subList(start, end)).setMsg("Mock演示数据");
    }

    // 1.3 点赞 (POST /pond/feedback/{id}/like)
    @PostMapping("/pond/feedback/{id}/like")
    public SaResult likeFeedback(@PathVariable Long id, HttpServletRequest request) {
        String ip = getClientIp(request);
        String ua = request.getHeader("User-Agent");

        if (MyBatisPlusConfig.isDbAvailable() && likeMapper != null && feedbackMapper != null) {
            try {
                // 检查是否点赞过
                QueryWrapper<PondFeedbackLike> check = new QueryWrapper<>();
                check.eq("feedback_id", id).eq("ip", ip);
                Long count = likeMapper.selectCount(check);
                if (count != null && count > 0) {
                    return SaResult.error("您已经为这条反馈点过赞啦");
                }

                // 插入点赞
                PondFeedbackLike like = new PondFeedbackLike();
                like.setFeedbackId(id);
                like.setIp(ip);
                like.setUserAgent(ua);
                like.setCreatedAt(LocalDateTime.now());
                likeMapper.insert(like);

                // 主表 +1
                PondFeedback fb = feedbackMapper.selectById(id);
                if (fb != null) {
                    fb.setLikeCount(fb.getLikeCount() + 1);
                    feedbackMapper.updateById(fb);
                }
                return SaResult.ok("点赞成功");
            } catch (Exception e) {
                System.err.println("DB like operation failed: " + e.getMessage());
            }
        }

        // Mock Fallback Like
        boolean exists = mockLikes.stream().anyMatch(l -> l.getFeedbackId().equals(id) && ip.equals(l.getIp()));
        if (exists) {
            return SaResult.error("您已经为这条反馈点过赞啦");
        }

        PondFeedbackLike like = new PondFeedbackLike();
        like.setId(idGenerator.incrementAndGet());
        like.setFeedbackId(id);
        like.setIp(ip);
        like.setUserAgent(ua);
        like.setCreatedAt(LocalDateTime.now());
        mockLikes.add(like);

        mockFeedbacks.stream()
                .filter(f -> f.getId().equals(id))
                .findFirst()
                .ifPresent(f -> f.setLikeCount(f.getLikeCount() + 1));

        return SaResult.ok("点赞成功（演示模式）");
    }

    // 1.4 获取详情 (GET /pond/feedback/{id})
    @GetMapping("/pond/feedback/{id}")
    public SaResult getFeedbackDetail(@PathVariable Long id) {
        if (MyBatisPlusConfig.isDbAvailable() && feedbackMapper != null) {
            try {
                PondFeedback fb = feedbackMapper.selectById(id);
                if (fb != null && !fb.getDeleted()) {
                    // 增加浏览量
                    fb.setViewCount(fb.getViewCount() + 1);
                    feedbackMapper.updateById(fb);

                    fb.setTags(getTagsForFeedback(id));
                    fb.setReplies(getRepliesForFeedback(id, true));
                    return SaResult.data(fb);
                }
                return SaResult.error("反馈不存在或已被删除");
            } catch (Exception e) {
                System.err.println("DB load detail failed: " + e.getMessage());
            }
        }

        // Mock Fallback
        Optional<PondFeedback> opt = mockFeedbacks.stream().filter(f -> f.getId().equals(id) && !f.getDeleted()).findFirst();
        if (opt.isPresent()) {
            PondFeedback fb = opt.get();
            fb.setViewCount(fb.getViewCount() + 1);
            fb.setTags(getMockTagsForFeedback(id));
            fb.setReplies(getMockRepliesForFeedback(id, true));
            return SaResult.data(fb);
        }
        return SaResult.error("反馈不存在或已被删除");
    }

    // ==========================================
    //            2. 后台管理 API
    // ==========================================

    // 2.1 获取后台列表 (GET /admin/pond/feedback)
    @GetMapping("/admin/pond/feedback")
    public SaResult adminListFeedback(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String category) {
        
        List<PondFeedback> fullList = new ArrayList<>();

        if (MyBatisPlusConfig.isDbAvailable() && feedbackMapper != null) {
            try {
                QueryWrapper<PondFeedback> query = new QueryWrapper<>();
                query.eq("deleted", 0);
                if (status != null && !status.trim().isEmpty() && !"all".equalsIgnoreCase(status)) {
                    if ("approved".equals(status)) {
                        query.in("status", "approved", "adopted", "done");
                    } else {
                        query.eq("status", status);
                    }
                }
                if (category != null && !category.trim().isEmpty() && !"all".equalsIgnoreCase(category)) {
                    query.eq("category", category);
                }
                query.orderByDesc("is_pinned")
                     .orderByDesc("sort_order")
                     .orderByDesc("created_at");

                List<PondFeedback> list = feedbackMapper.selectList(query);
                for (PondFeedback fb : list) {
                    fb.setTags(getTagsForFeedback(fb.getId()));
                    fb.setReplies(getRepliesForFeedback(fb.getId(), false)); // 后台可以看未公开的回复
                    fullList.add(fb);
                }

                int start = (page - 1) * pageSize;
                int end = Math.min(start + pageSize, fullList.size());
                if (start > fullList.size()) {
                    return SaResult.data(new ArrayList<>());
                }
                return SaResult.data(fullList.subList(start, end));
            } catch (Exception e) {
                System.err.println("DB admin list failed: " + e.getMessage());
            }
        }

        // Mock Fallback
        List<PondFeedback> mockFiltered = mockFeedbacks.stream()
                .filter(f -> !f.getDeleted())
                .filter(f -> {
                    if (status == null || status.trim().isEmpty() || "all".equalsIgnoreCase(status)) return true;
                    if ("approved".equals(status)) {
                        return "approved".equals(f.getStatus()) || "adopted".equals(f.getStatus()) || "done".equals(f.getStatus());
                    }
                    return status.equals(f.getStatus());
                })
                .filter(f -> category == null || category.trim().isEmpty() || "all".equalsIgnoreCase(category) || category.equals(f.getCategory()))
                .sorted((a, b) -> {
                    if (b.getIsPinned().compareTo(a.getIsPinned()) != 0) {
                        return b.getIsPinned().compareTo(a.getIsPinned());
                    }
                    if (b.getSortOrder().compareTo(a.getSortOrder()) != 0) {
                        return b.getSortOrder().compareTo(a.getSortOrder());
                    }
                    return b.getCreatedAt().compareTo(a.getCreatedAt());
                })
                .collect(Collectors.toList());

        for (PondFeedback fb : mockFiltered) {
            fb.setTags(getMockTagsForFeedback(fb.getId()));
            fb.setReplies(getMockRepliesForFeedback(fb.getId(), false));
            fullList.add(fb);
        }

        int start = (page - 1) * pageSize;
        int end = Math.min(start + pageSize, fullList.size());
        if (start > fullList.size()) {
            return SaResult.data(new ArrayList<>());
        }
        return SaResult.data(fullList.subList(start, end));
    }

    // 2.2 审核通过 (PUT /admin/pond/feedback/{id}/approve)
    @PutMapping("/admin/pond/feedback/{id}/approve")
    public SaResult approveFeedback(@PathVariable Long id) {
        if (MyBatisPlusConfig.isDbAvailable() && feedbackMapper != null) {
            try {
                PondFeedback fb = feedbackMapper.selectById(id);
                if (fb != null) {
                    fb.setStatus("approved");
                    fb.setIsPublic(true);
                    fb.setUpdatedAt(LocalDateTime.now());
                    feedbackMapper.updateById(fb);
                    return SaResult.ok("审核已通过且公开");
                }
            } catch (Exception e) {
                System.err.println("DB approve failed: " + e.getMessage());
            }
        }

        // Mock Fallback
        Optional<PondFeedback> opt = mockFeedbacks.stream().filter(f -> f.getId().equals(id)).findFirst();
        if (opt.isPresent()) {
            PondFeedback fb = opt.get();
            fb.setStatus("approved");
            fb.setIsPublic(true);
            fb.setUpdatedAt(LocalDateTime.now());
            return SaResult.ok("审核已通过且公开（演示模式）");
        }
        return SaResult.error("未找到反馈");
    }

    // 2.3 拒绝展示 (PUT /admin/pond/feedback/{id}/reject)
    @PutMapping("/admin/pond/feedback/{id}/reject")
    public SaResult rejectFeedback(@PathVariable Long id) {
        if (MyBatisPlusConfig.isDbAvailable() && feedbackMapper != null) {
            try {
                PondFeedback fb = feedbackMapper.selectById(id);
                if (fb != null) {
                    fb.setStatus("rejected");
                    fb.setIsPublic(false);
                    fb.setUpdatedAt(LocalDateTime.now());
                    feedbackMapper.updateById(fb);
                    return SaResult.ok("审核已拒绝且隐藏");
                }
            } catch (Exception e) {
                System.err.println("DB reject failed: " + e.getMessage());
            }
        }

        // Mock Fallback
        Optional<PondFeedback> opt = mockFeedbacks.stream().filter(f -> f.getId().equals(id)).findFirst();
        if (opt.isPresent()) {
            PondFeedback fb = opt.get();
            fb.setStatus("rejected");
            fb.setIsPublic(false);
            fb.setUpdatedAt(LocalDateTime.now());
            return SaResult.ok("审核已拒绝且隐藏（演示模式）");
        }
        return SaResult.error("未找到反馈");
    }

    // 2.4 采纳建议 (PUT /admin/pond/feedback/{id}/adopt)
    @PutMapping("/admin/pond/feedback/{id}/adopt")
    public SaResult adoptFeedback(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String adoptedNote = body != null ? body.get("adoptedNote") : "";
        if (MyBatisPlusConfig.isDbAvailable() && feedbackMapper != null) {
            try {
                PondFeedback fb = feedbackMapper.selectById(id);
                if (fb != null) {
                    fb.setStatus("adopted");
                    fb.setIsPublic(true);
                    fb.setAdopted(true);
                    fb.setAdoptedNote(adoptedNote);
                    fb.setAdoptedAt(LocalDateTime.now());
                    fb.setUpdatedAt(LocalDateTime.now());
                    feedbackMapper.updateById(fb);
                    return SaResult.ok("建议已成功采纳");
                }
            } catch (Exception e) {
                System.err.println("DB adopt failed: " + e.getMessage());
            }
        }

        // Mock Fallback
        Optional<PondFeedback> opt = mockFeedbacks.stream().filter(f -> f.getId().equals(id)).findFirst();
        if (opt.isPresent()) {
            PondFeedback fb = opt.get();
            fb.setStatus("adopted");
            fb.setIsPublic(true);
            fb.setAdopted(true);
            fb.setAdoptedNote(adoptedNote);
            fb.setAdoptedAt(LocalDateTime.now());
            fb.setUpdatedAt(LocalDateTime.now());
            return SaResult.ok("建议已成功采纳（演示模式）");
        }
        return SaResult.error("未找到反馈");
    }

    // 2.4-a 重置为待审核 (PUT /admin/pond/feedback/{id}/pending)
    @PutMapping("/admin/pond/feedback/{id}/pending")
    public SaResult resetToPending(@PathVariable Long id) {
        if (MyBatisPlusConfig.isDbAvailable() && feedbackMapper != null) {
            try {
                PondFeedback fb = feedbackMapper.selectById(id);
                if (fb != null) {
                    fb.setStatus("pending");
                    fb.setIsPublic(false);
                    fb.setUpdatedAt(LocalDateTime.now());
                    feedbackMapper.updateById(fb);
                    return SaResult.ok("已重置为待审核状态");
                }
            } catch (Exception e) {
                System.err.println("DB reset to pending failed: " + e.getMessage());
            }
        }

        // Mock Fallback
        Optional<PondFeedback> opt = mockFeedbacks.stream().filter(f -> f.getId().equals(id)).findFirst();
        if (opt.isPresent()) {
            PondFeedback fb = opt.get();
            fb.setStatus("pending");
            fb.setIsPublic(false);
            fb.setUpdatedAt(LocalDateTime.now());
            return SaResult.ok("已重置为待审核状态（演示模式）");
        }
        return SaResult.error("未找到反馈");
    }

    // 2.4-b 标记为已完成 (PUT /admin/pond/feedback/{id}/complete)
    @PutMapping("/admin/pond/feedback/{id}/complete")
    public SaResult completeFeedback(@PathVariable Long id) {
        if (MyBatisPlusConfig.isDbAvailable() && feedbackMapper != null) {
            try {
                PondFeedback fb = feedbackMapper.selectById(id);
                if (fb != null) {
                    fb.setStatus("done");
                    fb.setIsPublic(true);
                    fb.setUpdatedAt(LocalDateTime.now());
                    feedbackMapper.updateById(fb);
                    return SaResult.ok("已标记为已完成");
                }
            } catch (Exception e) {
                System.err.println("DB complete failed: " + e.getMessage());
            }
        }

        // Mock Fallback
        Optional<PondFeedback> opt = mockFeedbacks.stream().filter(f -> f.getId().equals(id)).findFirst();
        if (opt.isPresent()) {
            PondFeedback fb = opt.get();
            fb.setStatus("done");
            fb.setIsPublic(true);
            fb.setUpdatedAt(LocalDateTime.now());
            return SaResult.ok("已标记为已完成（演示模式）");
        }
        return SaResult.error("未找到反馈");
    }

    // 2.5 管理员回复 (POST /admin/pond/feedback/{id}/reply)
    @PostMapping("/admin/pond/feedback/{id}/reply")
    public SaResult adminReplyFeedback(
            @PathVariable Long id, 
            @RequestBody Map<String, String> body,
            HttpServletRequest request) {
        
        String content = body != null ? body.get("content") : "";
        if (content == null || content.trim().isEmpty()) {
            return SaResult.error("回复内容不能为空");
        }

        PondFeedbackReply reply = new PondFeedbackReply();
        reply.setFeedbackId(id);
        reply.setParentId(null);
        reply.setNickname("RRTiamo (博主)");
        reply.setAvatar("/life-assets/avatar.jpg");
        reply.setContent(content.trim());
        reply.setIsAdmin(true);
        reply.setIsPublic(true);
        reply.setIp(getClientIp(request));
        reply.setUserAgent(request.getHeader("User-Agent"));
        reply.setDeleted(false);
        reply.setCreatedAt(LocalDateTime.now());
        reply.setUpdatedAt(LocalDateTime.now());

        if (MyBatisPlusConfig.isDbAvailable() && replyMapper != null && feedbackMapper != null) {
            try {
                replyMapper.insert(reply);
                
                // 主表 reply_count + 1
                PondFeedback fb = feedbackMapper.selectById(id);
                if (fb != null) {
                    fb.setReplyCount(fb.getReplyCount() + 1);
                    fb.setUpdatedAt(LocalDateTime.now());
                    feedbackMapper.updateById(fb);
                }
                return SaResult.data(reply).setMsg("回复成功");
            } catch (Exception e) {
                System.err.println("DB admin reply failed: " + e.getMessage());
            }
        }

        // Mock Fallback
        reply.setId(idGenerator.incrementAndGet());
        mockReplies.add(reply);

        mockFeedbacks.stream()
                .filter(f -> f.getId().equals(id))
                .findFirst()
                .ifPresent(f -> {
                    f.setReplyCount(f.getReplyCount() + 1);
                    f.setUpdatedAt(LocalDateTime.now());
                });

        return SaResult.data(reply).setMsg("回复成功（演示模式）");
    }

    // 2.6 置顶切换 (PUT /admin/pond/feedback/{id}/pin)
    @PutMapping("/admin/pond/feedback/{id}/pin")
    public SaResult togglePinFeedback(@PathVariable Long id) {
        if (MyBatisPlusConfig.isDbAvailable() && feedbackMapper != null) {
            try {
                PondFeedback fb = feedbackMapper.selectById(id);
                if (fb != null) {
                    fb.setIsPinned(!fb.getIsPinned());
                    fb.setUpdatedAt(LocalDateTime.now());
                    feedbackMapper.updateById(fb);
                    return SaResult.ok(fb.getIsPinned() ? "已成功置顶" : "已取消置顶").setData(fb);
                }
            } catch (Exception e) {
                System.err.println("DB toggle pin failed: " + e.getMessage());
            }
        }

        // Mock Fallback
        Optional<PondFeedback> opt = mockFeedbacks.stream().filter(f -> f.getId().equals(id)).findFirst();
        if (opt.isPresent()) {
            PondFeedback fb = opt.get();
            fb.setIsPinned(!fb.getIsPinned());
            fb.setUpdatedAt(LocalDateTime.now());
            return SaResult.ok(fb.getIsPinned() ? "已成功置顶（演示）" : "已取消置顶（演示）").setData(fb);
        }
        return SaResult.error("未找到反馈");
    }

    // 2.7 精选切换 (PUT /admin/pond/feedback/{id}/feature)
    @PutMapping("/admin/pond/feedback/{id}/feature")
    public SaResult toggleFeatureFeedback(@PathVariable Long id) {
        if (MyBatisPlusConfig.isDbAvailable() && feedbackMapper != null) {
            try {
                PondFeedback fb = feedbackMapper.selectById(id);
                if (fb != null) {
                    fb.setIsFeatured(!fb.getIsFeatured());
                    fb.setUpdatedAt(LocalDateTime.now());
                    feedbackMapper.updateById(fb);
                    return SaResult.ok(fb.getIsFeatured() ? "已标为精选" : "已取消精选").setData(fb);
                }
            } catch (Exception e) {
                System.err.println("DB toggle feature failed: " + e.getMessage());
            }
        }

        // Mock Fallback
        Optional<PondFeedback> opt = mockFeedbacks.stream().filter(f -> f.getId().equals(id)).findFirst();
        if (opt.isPresent()) {
            PondFeedback fb = opt.get();
            fb.setIsFeatured(!fb.getIsFeatured());
            fb.setUpdatedAt(LocalDateTime.now());
            return SaResult.ok(fb.getIsFeatured() ? "已标为精选（演示）" : "已取消精选（演示）").setData(fb);
        }
        return SaResult.error("未找到反馈");
    }

    // 2.8 逻辑删除 (DELETE /admin/pond/feedback/{id})
    @DeleteMapping("/admin/pond/feedback/{id}")
    public SaResult deleteFeedback(@PathVariable Long id) {
        if (MyBatisPlusConfig.isDbAvailable() && feedbackMapper != null) {
            try {
                PondFeedback fb = feedbackMapper.selectById(id);
                if (fb != null) {
                    fb.setDeleted(true);
                    fb.setUpdatedAt(LocalDateTime.now());
                    feedbackMapper.updateById(fb);
                    return SaResult.ok("删除成功");
                }
            } catch (Exception e) {
                System.err.println("DB delete failed: " + e.getMessage());
            }
        }

        // Mock Fallback
        Optional<PondFeedback> opt = mockFeedbacks.stream().filter(f -> f.getId().equals(id)).findFirst();
        if (opt.isPresent()) {
            opt.get().setDeleted(true);
            opt.get().setUpdatedAt(LocalDateTime.now());
            return SaResult.ok("删除成功（演示模式）");
        }
        return SaResult.error("未找到反馈");
    }

    // 2.9 获取全部可用标签列表 (GET /admin/pond/tags)
    @GetMapping("/admin/pond/tags")
    public SaResult listAllTags() {
        if (MyBatisPlusConfig.isDbAvailable() && tagMapper != null) {
            try {
                return SaResult.data(tagMapper.selectList(null));
            } catch (Exception e) {
                System.err.println("DB get tags failed: " + e.getMessage());
            }
        }
        return SaResult.data(mockTags);
    }

    // 2.10 反馈打标签绑定 (POST /admin/pond/feedback/{id}/tags)
    @PostMapping("/admin/pond/feedback/{id}/tags")
    public SaResult bindFeedbackTags(@PathVariable Long id, @RequestBody List<Long> tagIds) {
        if (tagIds == null) {
            tagIds = new ArrayList<>();
        }

        if (MyBatisPlusConfig.isDbAvailable() && feedbackTagMapper != null) {
            try {
                // 清理旧关联
                QueryWrapper<PondFeedbackTag> clear = new QueryWrapper<>();
                clear.eq("feedback_id", id);
                feedbackTagMapper.delete(clear);

                // 插入新关联
                for (Long tagId : tagIds) {
                    PondFeedbackTag relation = new PondFeedbackTag();
                    relation.setFeedbackId(id);
                    relation.setTagId(tagId);
                    feedbackTagMapper.insert(relation);
                }
                return SaResult.ok("标签绑定已更新");
            } catch (Exception e) {
                System.err.println("DB bind tags failed: " + e.getMessage());
            }
        }

        // Mock Fallback Bind
        mockFeedbackTags.removeIf(ft -> ft.getFeedbackId().equals(id));
        for (Long tagId : tagIds) {
            PondFeedbackTag ft = new PondFeedbackTag();
            ft.setId(idGenerator.incrementAndGet());
            ft.setFeedbackId(id);
            ft.setTagId(tagId);
            mockFeedbackTags.add(ft);
        }
        return SaResult.ok("标签绑定已更新（演示模式）");
    }

    // ==========================================
    //            关联属性关联查方法 (DB & Mock)
    // ==========================================

    private List<PondTag> getTagsForFeedback(Long feedbackId) {
        if (feedbackTagMapper == null || tagMapper == null) {
            return new ArrayList<>();
        }
        QueryWrapper<PondFeedbackTag> relationQuery = new QueryWrapper<>();
        relationQuery.eq("feedback_id", feedbackId);
        List<PondFeedbackTag> relations = feedbackTagMapper.selectList(relationQuery);
        if (relations == null || relations.isEmpty()) {
            return new ArrayList<>();
        }
        
        List<Long> tagIds = relations.stream().map(PondFeedbackTag::getTagId).collect(Collectors.toList());
        QueryWrapper<PondTag> tagQuery = new QueryWrapper<>();
        tagQuery.in("id", tagIds);
        return tagMapper.selectList(tagQuery);
    }

    private List<PondFeedbackReply> getRepliesForFeedback(Long feedbackId, boolean onlyPublic) {
        if (replyMapper == null) {
            return new ArrayList<>();
        }
        QueryWrapper<PondFeedbackReply> query = new QueryWrapper<>();
        query.eq("feedback_id", feedbackId)
             .eq("deleted", 0);
        if (onlyPublic) {
            query.eq("is_public", 1);
        }
        query.orderByAsc("created_at");
        return replyMapper.selectList(query);
    }

    private List<PondTag> getMockTagsForFeedback(Long feedbackId) {
        List<Long> tagIds = mockFeedbackTags.stream()
                .filter(ft -> ft.getFeedbackId().equals(feedbackId))
                .map(PondFeedbackTag::getTagId)
                .collect(Collectors.toList());
        return mockTags.stream()
                .filter(t -> tagIds.contains(t.getId()))
                .collect(Collectors.toList());
    }

    private List<PondFeedbackReply> getMockRepliesForFeedback(Long feedbackId, boolean onlyPublic) {
        return mockReplies.stream()
                .filter(r -> r.getFeedbackId().equals(feedbackId) && !r.getDeleted())
                .filter(r -> !onlyPublic || r.getIsPublic())
                .sorted(Comparator.comparing(PondFeedbackReply::getCreatedAt))
                .collect(Collectors.toList());
    }

    // ==========================================
    //            标签管理 API (CRUD)
    // ==========================================

    // 2.11 新增标签 (POST /admin/pond/tags)
    @PostMapping("/admin/pond/tags")
    public SaResult addPondTag(@RequestBody PondTag tag) {
        if (tag == null || tag.getName() == null || tag.getName().trim().isEmpty()) {
            return SaResult.error("标签名称不能为空");
        }
        String name = tag.getName().trim();
        if (containsEmoji(name)) {
            return SaResult.error("标签名称不能包含 Emoji 表情");
        }
        if (tag.getColor() == null || tag.getColor().trim().isEmpty()) {
            tag.setColor("#909399"); // 默认灰色
        } else {
            tag.setColor(tag.getColor().trim());
        }

        if (MyBatisPlusConfig.isDbAvailable() && tagMapper != null) {
            try {
                // 检查重名
                QueryWrapper<PondTag> check = new QueryWrapper<>();
                check.eq("name", name);
                if (tagMapper.selectCount(check) > 0) {
                    return SaResult.error("已存在相同名称的标签");
                }
                tag.setName(name);
                tagMapper.insert(tag);
                return SaResult.data(tag).setMsg("标签添加成功");
            } catch (Exception e) {
                System.err.println("DB add tag failed: " + e.getMessage());
            }
        }

        // Mock Fallback
        boolean exists = mockTags.stream().anyMatch(t -> name.equalsIgnoreCase(t.getName()));
        if (exists) {
            return SaResult.error("已存在相同名称的标签");
        }
        tag.setId(idGenerator.incrementAndGet());
        tag.setName(name);
        tag.setCreatedAt(LocalDateTime.now());
        mockTags.add(tag);
        return SaResult.data(tag).setMsg("标签添加成功（演示模式）");
    }

    // 2.12 修改标签 (PUT /admin/pond/tags/{id})
    @PutMapping("/admin/pond/tags/{id}")
    public SaResult updatePondTag(@PathVariable Long id, @RequestBody PondTag tag) {
        if (tag == null || tag.getName() == null || tag.getName().trim().isEmpty()) {
            return SaResult.error("标签名称不能为空");
        }
        String name = tag.getName().trim();
        if (containsEmoji(name)) {
            return SaResult.error("标签名称不能包含 Emoji 表情");
        }
        if (tag.getColor() == null || tag.getColor().trim().isEmpty()) {
            tag.setColor("#909399");
        } else {
            tag.setColor(tag.getColor().trim());
        }

        if (MyBatisPlusConfig.isDbAvailable() && tagMapper != null) {
            try {
                PondTag oldTag = tagMapper.selectById(id);
                if (oldTag == null) {
                    return SaResult.error("未找到对应标签");
                }
                // 检查重名（排查自己）
                QueryWrapper<PondTag> check = new QueryWrapper<>();
                check.eq("name", name).ne("id", id);
                if (tagMapper.selectCount(check) > 0) {
                    return SaResult.error("已存在相同名称的标签");
                }
                oldTag.setName(name);
                oldTag.setColor(tag.getColor());
                tagMapper.updateById(oldTag);
                return SaResult.data(oldTag).setMsg("标签修改成功");
            } catch (Exception e) {
                System.err.println("DB update tag failed: " + e.getMessage());
            }
        }

        // Mock Fallback
        Optional<PondTag> opt = mockTags.stream().filter(t -> t.getId().equals(id)).findFirst();
        if (opt.isPresent()) {
            boolean exists = mockTags.stream().anyMatch(t -> name.equalsIgnoreCase(t.getName()) && !t.getId().equals(id));
            if (exists) {
                return SaResult.error("已存在相同名称的标签");
            }
            PondTag oldTag = opt.get();
            oldTag.setName(name);
            oldTag.setColor(tag.getColor());
            return SaResult.data(oldTag).setMsg("标签修改成功（演示模式）");
        }
        return SaResult.error("未找到对应标签");
    }

    // 2.13 删除标签 (DELETE /admin/pond/tags/{id})
    @DeleteMapping("/admin/pond/tags/{id}")
    public SaResult deletePondTag(@PathVariable Long id) {
        if (MyBatisPlusConfig.isDbAvailable() && tagMapper != null && feedbackTagMapper != null) {
            try {
                // 删除关联关系
                QueryWrapper<PondFeedbackTag> relationQuery = new QueryWrapper<>();
                relationQuery.eq("tag_id", id);
                feedbackTagMapper.delete(relationQuery);

                // 删除标签本身
                int rows = tagMapper.deleteById(id);
                if (rows > 0) {
                    return SaResult.ok("标签删除成功");
                }
            } catch (Exception e) {
                System.err.println("DB delete tag failed: " + e.getMessage());
            }
        }

        // Mock Fallback
        boolean removed = mockTags.removeIf(t -> t.getId().equals(id));
        if (removed) {
            mockFeedbackTags.removeIf(ft -> ft.getTagId().equals(id));
            return SaResult.ok("标签删除成功（演示模式）");
        }
        return SaResult.error("未找到对应标签或删除失败");
    }

    // Helper: 校验是否包含 Emoji
    private static boolean containsEmoji(String source) {
        if (source == null || source.trim().isEmpty()) {
            return false;
        }
        int len = source.length();
        for (int i = 0; i < len; i++) {
            char codePoint = source.charAt(i);
            if (isEmojiCharacter(codePoint)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isEmojiCharacter(char codePoint) {
        return (codePoint >= 0x2600 && codePoint <= 0x27BF)
                || (codePoint >= 0x1F300 && codePoint <= 0x1F9FF)
                || (codePoint >= 0x1F600 && codePoint <= 0x1F64F)
                || (codePoint >= 0x1F680 && codePoint <= 0x1F6FF)
                || (codePoint >= 0x1F1E0 && codePoint <= 0x1F1FF)
                || Character.getType(codePoint) == Character.SURROGATE
                || Character.isHighSurrogate(codePoint)
                || Character.isLowSurrogate(codePoint);
    }
}

