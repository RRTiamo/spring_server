package com.myhouse.server.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.util.SaResult;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.myhouse.server.config.MyBatisPlusConfig;
import com.myhouse.server.entity.FriendLink;
import com.myhouse.server.mapper.FriendLinkMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/links")
public class FriendLinkController {

    @Autowired(required = false)
    private FriendLinkMapper friendLinkMapper;

    // In-memory mock database for fallback
    public static final List<FriendLink> mockLinks = new CopyOnWriteArrayList<>();
    private static final AtomicLong idGenerator = new AtomicLong(100);

    static {
        FriendLink link1 = new FriendLink();
        link1.setId(1L);
        link1.setTitle("RRTiamo");
        link1.setUrl("https://github.com/RRTiamo");
        link1.setLogo("https://avatars.githubusercontent.com/u/123456?v=4");
        link1.setDescription("本站博主，喜欢代码与胶片。");
        link1.setCategory("博主");
        link1.setSortOrder(1);
        link1.setVisibility("public");
        link1.setCreateTime(LocalDateTime.now().minusDays(1));
        link1.setUpdateTime(LocalDateTime.now().minusDays(1));
        mockLinks.add(link1);

        FriendLink link2 = new FriendLink();
        link2.setId(2L);
        link2.setTitle("Google");
        link2.setUrl("https://google.com");
        link2.setLogo("https://www.google.com/favicon.ico");
        link2.setDescription("谷歌搜索。");
        link2.setCategory("推荐工具");
        link2.setSortOrder(2);
        link2.setVisibility("public");
        link2.setCreateTime(LocalDateTime.now());
        link2.setUpdateTime(LocalDateTime.now());
        mockLinks.add(link2);
    }

    // 1. Get link list (anonymous access allowed, sorted by sortOrder asc, createTime desc)
    @GetMapping("/list")
    public SaResult list() {
        if (MyBatisPlusConfig.isDbAvailable() && friendLinkMapper != null) {
            try {
                QueryWrapper<FriendLink> wrapper = new QueryWrapper<>();
                wrapper.orderByAsc("sort_order").orderByDesc("create_time");
                List<FriendLink> list = friendLinkMapper.selectList(wrapper);
                return SaResult.data(list);
            } catch (Exception e) {
                System.err.println("Load friend links from database failed: " + e.getMessage());
            }
        }
        // Fallback mock data sorted by sortOrder asc, createTime desc
        List<FriendLink> sortedMock = new java.util.ArrayList<>(mockLinks);
        sortedMock.sort((a, b) -> {
            int comp = Integer.compare(a.getSortOrder() != null ? a.getSortOrder() : 0, b.getSortOrder() != null ? b.getSortOrder() : 0);
            if (comp != 0) return comp;
            return b.getCreateTime().compareTo(a.getCreateTime());
        });
        return SaResult.data(sortedMock);
    }

    // 2. Create link (restricted to admin with @SaCheckLogin)
    @PostMapping("/create")
    @SaCheckLogin
    public SaResult create(@RequestBody FriendLink link) {
        if (link == null || link.getTitle() == null || link.getTitle().trim().isEmpty()) {
            return SaResult.error("友情链接标题不能为空");
        }
        if (link.getUrl() == null || link.getUrl().trim().isEmpty()) {
            return SaResult.error("友情链接 URL 不能为空");
        }
        if (link.getSortOrder() == null) {
            link.setSortOrder(0);
        }
        if (link.getVisibility() == null) {
            link.setVisibility("public");
        }
        if (link.getCategory() == null || link.getCategory().trim().isEmpty()) {
            link.setCategory("小伙伴");
        }
        link.setCreateTime(LocalDateTime.now());
        link.setUpdateTime(LocalDateTime.now());

        if (MyBatisPlusConfig.isDbAvailable() && friendLinkMapper != null) {
            try {
                friendLinkMapper.insert(link);
                return SaResult.ok("友情链接创建成功").setData(link);
            } catch (Exception e) {
                System.err.println("Insert friend link into database failed: " + e.getMessage());
            }
        }

        // Fallback mock insert
        link.setId(idGenerator.incrementAndGet());
        mockLinks.add(link);
        return SaResult.ok("友情链接创建成功(演示模式)").setData(link);
    }

    // 3. Update link (restricted to admin with @SaCheckLogin)
    @PostMapping("/update")
    @SaCheckLogin
    public SaResult update(@RequestBody FriendLink link) {
        if (link == null || link.getId() == null) {
            return SaResult.error("链接 ID 不能为空");
        }
        if (link.getTitle() == null || link.getTitle().trim().isEmpty()) {
            return SaResult.error("友情链接标题不能为空");
        }
        if (link.getUrl() == null || link.getUrl().trim().isEmpty()) {
            return SaResult.error("友情链接 URL 不能为空");
        }
        link.setUpdateTime(LocalDateTime.now());

        if (MyBatisPlusConfig.isDbAvailable() && friendLinkMapper != null) {
            try {
                int rows = friendLinkMapper.updateById(link);
                if (rows > 0) {
                    return SaResult.ok("友情链接更新成功").setData(link);
                }
                return SaResult.error("未找到对应友情链接");
            } catch (Exception e) {
                System.err.println("Update friend link database failed: " + e.getMessage());
            }
        }

        // Fallback mock update
        for (int i = 0; i < mockLinks.size(); i++) {
            FriendLink existing = mockLinks.get(i);
            if (existing.getId().equals(link.getId())) {
                link.setCreateTime(existing.getCreateTime()); // keep original createTime
                mockLinks.set(i, link);
                return SaResult.ok("友情链接更新成功(演示模式)").setData(link);
            }
        }
        return SaResult.error("未找到对应友情链接");
    }

    // 4. Delete link (restricted to admin with @SaCheckLogin)
    @DeleteMapping("/delete/{id}")
    @SaCheckLogin
    public SaResult delete(@PathVariable Long id) {
        if (MyBatisPlusConfig.isDbAvailable() && friendLinkMapper != null) {
            try {
                int rows = friendLinkMapper.deleteById(id);
                if (rows > 0) {
                    return SaResult.ok("友情链接删除成功");
                }
                return SaResult.error("未找到对应友情链接");
            } catch (Exception e) {
                System.err.println("Delete friend link from database failed: " + e.getMessage());
            }
        }

        // Fallback mock delete
        boolean removed = mockLinks.removeIf(l -> l.getId().equals(id));
        if (removed) {
            return SaResult.ok("友情链接删除成功(演示模式)");
        }
        return SaResult.error("未找到对应友情链接");
    }
}
