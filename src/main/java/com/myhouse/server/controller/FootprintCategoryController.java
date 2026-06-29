package com.myhouse.server.controller;

import cn.dev33.satoken.util.SaResult;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.myhouse.server.config.MyBatisPlusConfig;
import com.myhouse.server.entity.FootprintCategory;
import com.myhouse.server.mapper.FootprintCategoryMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/footprint-category")
public class FootprintCategoryController {

    @Autowired(required = false)
    private FootprintCategoryMapper footprintCategoryMapper;

    public static final List<FootprintCategory> mockCategories = new CopyOnWriteArrayList<>();
    private static final AtomicLong idGenerator = new AtomicLong(100);

    static {
        // 初始化默认足迹类别（种子数据）
        addMockCategory(1L, "光影影像", "photo", "Camera");
        addMockCategory(2L, "甜蜜瞬间", "love", "BookOpen");
    }

    private static void addMockCategory(Long id, String name, String code, String icon) {
        FootprintCategory cat = new FootprintCategory();
        cat.setId(id);
        cat.setName(name);
        cat.setCode(code);
        cat.setIcon(icon);
        cat.setCreateTime(LocalDateTime.now());
        cat.setUpdateTime(LocalDateTime.now());
        mockCategories.add(cat);
    }

    // 查询足迹类别列表 (前台/后台均可匿名或登录访问)
    @GetMapping("/list")
    public SaResult list() {
        if (MyBatisPlusConfig.isDbAvailable() && footprintCategoryMapper != null) {
            try {
                List<FootprintCategory> list = footprintCategoryMapper.selectList(
                        new QueryWrapper<FootprintCategory>().orderByAsc("id")
                );
                return SaResult.data(list);
            } catch (Exception e) {
                System.err.println("Database footprint category query failed, fallback to mock memory. " + e.getMessage());
            }
        }
        return SaResult.data(mockCategories);
    }

    // 新增足迹类别 (需鉴权，由系统拦截器拦截)
    @PostMapping("/create")
    public SaResult create(@RequestBody FootprintCategory category) {
        category.setCreateTime(LocalDateTime.now());
        category.setUpdateTime(LocalDateTime.now());
        if (category.getCode() == null || category.getCode().trim().isEmpty()) {
            category.setCode("cat-" + System.currentTimeMillis());
        }

        if (MyBatisPlusConfig.isDbAvailable() && footprintCategoryMapper != null) {
            try {
                Long existingCount = footprintCategoryMapper.selectCount(
                        new QueryWrapper<FootprintCategory>().eq("code", category.getCode())
                );
                if (existingCount > 0) {
                    category.setCode(category.getCode() + "-" + (int)(Math.random() * 100));
                }
                footprintCategoryMapper.insert(category);
                return SaResult.data(category).setMsg("类别已创建（数据库）");
            } catch (Exception e) {
                System.err.println("Database save footprint category failed, fallback to mock memory. " + e.getMessage());
            }
        }

        category.setId(idGenerator.incrementAndGet());
        mockCategories.add(category);
        return SaResult.data(category).setMsg("类别已创建（内存临时）");
    }

    // 修改足迹类别 (需鉴权)
    @PutMapping("/update")
    public SaResult update(@RequestBody FootprintCategory category) {
        category.setUpdateTime(LocalDateTime.now());

        if (MyBatisPlusConfig.isDbAvailable() && footprintCategoryMapper != null && category.getId() != null && category.getId() > 0) {
            try {
                int rows = footprintCategoryMapper.updateById(category);
                if (rows > 0) {
                    return SaResult.data(category).setMsg("类别已更新（数据库）");
                }
            } catch (Exception e) {
                System.err.println("Database update footprint category failed, fallback to mock memory. " + e.getMessage());
            }
        }

        Optional<FootprintCategory> opt = mockCategories.stream()
                .filter(c -> c.getId().equals(category.getId()))
                .findFirst();
        if (opt.isPresent()) {
            FootprintCategory target = opt.get();
            target.setName(category.getName());
            target.setCode(category.getCode());
            target.setIcon(category.getIcon());
            target.setUpdateTime(LocalDateTime.now());
            return SaResult.data(target).setMsg("类别已更新（内存）");
        }
        return SaResult.error("未找到指定的足迹类别");
    }

    // 删除足迹类别 (需鉴权)
    @DeleteMapping("/delete/{id}")
    public SaResult delete(@PathVariable Long id) {
        if (MyBatisPlusConfig.isDbAvailable() && footprintCategoryMapper != null) {
            try {
                int rows = footprintCategoryMapper.deleteById(id);
                if (rows > 0) {
                    return SaResult.ok("类别已删除（数据库）");
                }
            } catch (Exception e) {
                System.err.println("Database delete footprint category failed, fallback to mock memory. " + e.getMessage());
            }
        }

        boolean removed = mockCategories.removeIf(c -> c.getId().equals(id));
        if (removed) {
            return SaResult.ok("类别已删除（内存）");
        }
        return SaResult.error("未找到指定的足迹类别");
    }
}
