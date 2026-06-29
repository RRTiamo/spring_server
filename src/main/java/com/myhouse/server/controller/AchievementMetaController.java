package com.myhouse.server.controller;

import cn.dev33.satoken.util.SaResult;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.myhouse.server.config.MyBatisPlusConfig;
import com.myhouse.server.entity.AchievementMeta;
import com.myhouse.server.mapper.AchievementMetaMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/achievement-metas")
public class AchievementMetaController {

    @Autowired(required = false)
    private AchievementMetaMapper achievementMetaMapper;

    // In-memory mock database for fallback
    public static final List<AchievementMeta> mockMetas = new CopyOnWriteArrayList<>();
    private static final AtomicLong idGenerator = new AtomicLong(100);

    static {
        AchievementMeta m1 = new AchievementMeta();
        m1.setId(1L);
        m1.setType("category");
        m1.setName("重大里程碑");
        m1.setCode("milestone");
        m1.setIcon("i-mdi-trophy-outline");
        m1.setCreateTime(LocalDateTime.now());
        m1.setUpdateTime(LocalDateTime.now());
        mockMetas.add(m1);

        AchievementMeta m2 = new AchievementMeta();
        m2.setId(2L);
        m2.setType("category");
        m2.setName("生活纪实");
        m2.setCode("life");
        m2.setIcon("i-mdi-notebook-outline");
        m2.setCreateTime(LocalDateTime.now());
        m2.setUpdateTime(LocalDateTime.now());
        mockMetas.add(m2);

        AchievementMeta m3 = new AchievementMeta();
        m3.setId(3L);
        m3.setType("category");
        m3.setName("日常善举");
        m3.setCode("daily");
        m3.setIcon("i-mdi-heart-outline");
        m3.setCreateTime(LocalDateTime.now());
        m3.setUpdateTime(LocalDateTime.now());
        mockMetas.add(m3);

        AchievementMeta m4 = new AchievementMeta();
        m4.setId(4L);
        m4.setType("level");
        m4.setName("史诗 (Gold)");
        m4.setCode("gold");
        m4.setIcon("i-mdi-medal-outline");
        m4.setCreateTime(LocalDateTime.now());
        m4.setUpdateTime(LocalDateTime.now());
        mockMetas.add(m4);

        AchievementMeta m5 = new AchievementMeta();
        m5.setId(5L);
        m5.setType("level");
        m5.setName("稀有 (Silver)");
        m5.setCode("silver");
        m5.setIcon("i-mdi-medal-outline");
        m5.setCreateTime(LocalDateTime.now());
        m5.setUpdateTime(LocalDateTime.now());
        mockMetas.add(m5);

        AchievementMeta m6 = new AchievementMeta();
        m6.setId(6L);
        m6.setType("level");
        m6.setName("日常 (Bronze)");
        m6.setCode("bronze");
        m6.setIcon("i-mdi-medal-outline");
        m6.setCreateTime(LocalDateTime.now());
        m6.setUpdateTime(LocalDateTime.now());
        mockMetas.add(m6);
    }

    // 1. Get all achievement metadata items
    @GetMapping("/list")
    public SaResult list() {
        if (MyBatisPlusConfig.isDbAvailable() && achievementMetaMapper != null) {
            try {
                QueryWrapper<AchievementMeta> wrapper = new QueryWrapper<>();
                wrapper.orderByAsc("id");
                List<AchievementMeta> list = achievementMetaMapper.selectList(wrapper);
                return SaResult.data(list);
            } catch (Exception e) {
                System.err.println("Load achievement metas from database failed: " + e.getMessage());
            }
        }
        // Fallback to mock data
        return SaResult.data(mockMetas);
    }

    // 2. Create meta item
    @PostMapping("/create")
    public SaResult create(@RequestBody AchievementMeta meta) {
        if (meta == null || meta.getName() == null || meta.getName().trim().isEmpty()) {
            return SaResult.error("名称不能为空");
        }
        if (meta.getCode() == null || meta.getCode().trim().isEmpty()) {
            return SaResult.error("标识代码不能为空");
        }
        if (meta.getType() == null || (!meta.getType().equals("category") && !meta.getType().equals("level"))) {
            return SaResult.error("非法元数据类型");
        }
        meta.setCreateTime(LocalDateTime.now());
        meta.setUpdateTime(LocalDateTime.now());

        if (MyBatisPlusConfig.isDbAvailable() && achievementMetaMapper != null) {
            try {
                // Check if code exists to prevent duplicate key exception
                QueryWrapper<AchievementMeta> checkWrapper = new QueryWrapper<>();
                checkWrapper.eq("code", meta.getCode());
                if (achievementMetaMapper.selectCount(checkWrapper) > 0) {
                    return SaResult.error("标识代码 " + meta.getCode() + " 已存在");
                }
                achievementMetaMapper.insert(meta);
                return SaResult.ok("配置保存成功").setData(meta);
            } catch (Exception e) {
                System.err.println("Insert achievement meta into database failed: " + e.getMessage());
            }
        }

        // Fallback mock insert
        for (AchievementMeta m : mockMetas) {
            if (m.getCode().equalsIgnoreCase(meta.getCode())) {
                return SaResult.error("标识代码 " + meta.getCode() + " 已存在");
            }
        }
        meta.setId(idGenerator.incrementAndGet());
        mockMetas.add(meta);
        return SaResult.ok("配置保存成功(演示模式)").setData(meta);
    }

    // 3. Update meta item
    @PutMapping("/update")
    public SaResult update(@RequestBody AchievementMeta meta) {
        if (meta == null || meta.getId() == null) {
            return SaResult.error("配置ID不能为空");
        }
        if (meta.getName() == null || meta.getName().trim().isEmpty()) {
            return SaResult.error("名称不能为空");
        }
        if (meta.getCode() == null || meta.getCode().trim().isEmpty()) {
            return SaResult.error("标识代码不能为空");
        }
        meta.setUpdateTime(LocalDateTime.now());

        if (MyBatisPlusConfig.isDbAvailable() && achievementMetaMapper != null) {
            try {
                // Check if code is duplicated for other records
                QueryWrapper<AchievementMeta> checkWrapper = new QueryWrapper<>();
                checkWrapper.eq("code", meta.getCode()).ne("id", meta.getId());
                if (achievementMetaMapper.selectCount(checkWrapper) > 0) {
                    return SaResult.error("标识代码 " + meta.getCode() + " 已存在");
                }

                int rows = achievementMetaMapper.updateById(meta);
                if (rows > 0) {
                    return SaResult.ok("配置修改成功").setData(meta);
                }
                return SaResult.error("配置未找到或已删除");
            } catch (Exception e) {
                System.err.println("Update achievement meta in database failed: " + e.getMessage());
            }
        }

        // Fallback mock update
        for (AchievementMeta m : mockMetas) {
            if (m.getCode().equalsIgnoreCase(meta.getCode()) && !m.getId().equals(meta.getId())) {
                return SaResult.error("标识代码 " + meta.getCode() + " 已存在");
            }
        }

        for (int i = 0; i < mockMetas.size(); i++) {
            AchievementMeta existing = mockMetas.get(i);
            if (existing.getId().equals(meta.getId())) {
                meta.setCreateTime(existing.getCreateTime());
                meta.setType(existing.getType()); // Preserve immutable type
                mockMetas.set(i, meta);
                return SaResult.ok("配置修改成功(演示模式)").setData(meta);
            }
        }
        return SaResult.error("配置未找到或已删除");
    }

    // 4. Delete meta item
    @DeleteMapping("/delete/{id}")
    public SaResult delete(@PathVariable Long id) {
        if (MyBatisPlusConfig.isDbAvailable() && achievementMetaMapper != null) {
            try {
                int rows = achievementMetaMapper.deleteById(id);
                if (rows > 0) {
                    return SaResult.ok("配置删除成功");
                }
                return SaResult.error("配置未找到或已删除");
            } catch (Exception e) {
                System.err.println("Delete achievement meta from database failed: " + e.getMessage());
            }
        }

        // Fallback mock delete
        boolean removed = mockMetas.removeIf(m -> m.getId().equals(id));
        if (removed) {
            return SaResult.ok("配置删除成功(演示模式)");
        }
        return SaResult.error("配置未找到或已删除");
    }
}
