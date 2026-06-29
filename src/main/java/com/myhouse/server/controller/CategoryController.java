package com.myhouse.server.controller;

import cn.dev33.satoken.util.SaResult;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.myhouse.server.config.MyBatisPlusConfig;
import com.myhouse.server.entity.Blog;
import com.myhouse.server.entity.Category;
import com.myhouse.server.mapper.BlogMapper;
import com.myhouse.server.mapper.CategoryMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/categories")
public class CategoryController {

    @Autowired(required = false)
    private CategoryMapper categoryMapper;

    @Autowired(required = false)
    private BlogMapper blogMapper;

    // In-memory mock database for fallback
    public static final List<Category> mockCategories = new CopyOnWriteArrayList<>();
    private static final AtomicLong idGenerator = new AtomicLong(100);

    static {
        // Initial fallback seed data
        Category c1 = new Category();
        c1.setId(1L);
        c1.setName("恋爱");
        c1.setSlug("love");
        c1.setParentId(0L);
        c1.setIcon("i-mdi-heart-outline");
        c1.setCreateTime(LocalDateTime.now().minusDays(30));
        c1.setUpdateTime(LocalDateTime.now().minusDays(30));
        mockCategories.add(c1);

        Category c2 = new Category();
        c2.setId(2L);
        c2.setName("代码");
        c2.setSlug("code");
        c2.setParentId(0L);
        c2.setIcon("i-mdi-code-tags");
        c2.setCreateTime(LocalDateTime.now().minusDays(30));
        c2.setUpdateTime(LocalDateTime.now().minusDays(30));
        mockCategories.add(c2);

        Category c3 = new Category();
        c3.setId(3L);
        c3.setName("旅行");
        c3.setSlug("travel");
        c3.setParentId(1L);
        c3.setIcon("i-mdi-wallet-travel");
        c3.setCreateTime(LocalDateTime.now().minusDays(29));
        c3.setUpdateTime(LocalDateTime.now().minusDays(29));
        mockCategories.add(c3);

        Category c4 = new Category();
        c4.setId(4L);
        c4.setName("日常");
        c4.setSlug("daily-love");
        c4.setParentId(1L);
        c4.setIcon("i-mdi-notebook-outline");
        c4.setCreateTime(LocalDateTime.now().minusDays(29));
        c4.setUpdateTime(LocalDateTime.now().minusDays(29));
        mockCategories.add(c4);

        Category c5 = new Category();
        c5.setId(5L);
        c5.setName("Vue");
        c5.setSlug("vue");
        c5.setParentId(2L);
        c5.setIcon("i-mdi-code-tags");
        c5.setCreateTime(LocalDateTime.now().minusDays(28));
        c5.setUpdateTime(LocalDateTime.now().minusDays(28));
        mockCategories.add(c5);

        Category c6 = new Category();
        c6.setId(6L);
        c6.setName("Spring Boot");
        c6.setSlug("spring-boot");
        c6.setParentId(2L);
        c6.setIcon("i-mdi-code-tags");
        c6.setCreateTime(LocalDateTime.now().minusDays(28));
        c6.setUpdateTime(LocalDateTime.now().minusDays(28));
        mockCategories.add(c6);

        Category c7 = new Category();
        c7.setId(7L);
        c7.setName("思考");
        c7.setSlug("thoughts");
        c7.setParentId(0L);
        c7.setIcon("i-mdi-lightbulb-on-outline");
        c7.setCreateTime(LocalDateTime.now().minusDays(20));
        c7.setUpdateTime(LocalDateTime.now().minusDays(20));
        mockCategories.add(c7);

        Category c8 = new Category();
        c8.setId(8L);
        c8.setName("碎碎念");
        c8.setSlug("fragments");
        c8.setParentId(0L);
        c8.setIcon("i-mdi-tag-outline");
        c8.setCreateTime(LocalDateTime.now().minusDays(20));
        c8.setUpdateTime(LocalDateTime.now().minusDays(20));
        mockCategories.add(c8);
    }

    // Get flat category list (anonymous access allowed)
    @GetMapping("/list")
    public SaResult list() {
        if (MyBatisPlusConfig.isDbAvailable() && categoryMapper != null) {
            try {
                List<Category> list = categoryMapper.selectList(new QueryWrapper<Category>().orderByAsc("id"));
                return SaResult.data(list);
            } catch (Exception e) {
                System.err.println("Database categories query failed, falling back to mock list. " + e.getMessage());
            }
        }
        return SaResult.data(mockCategories);
    }

    // Create category (needs authentication)
    @PostMapping("/create")
    public SaResult create(@RequestBody Category category) {
        category.setCreateTime(LocalDateTime.now());
        category.setUpdateTime(LocalDateTime.now());
        if (category.getParentId() == null) {
            category.setParentId(0L);
        }
        if (category.getSlug() == null || category.getSlug().trim().isEmpty()) {
            category.setSlug("cat-" + System.currentTimeMillis());
        }

        if (MyBatisPlusConfig.isDbAvailable() && categoryMapper != null) {
            try {
                // Ensure unique slug in Database
                Long existingCount = categoryMapper.selectCount(new QueryWrapper<Category>().eq("slug", category.getSlug()));
                if (existingCount > 0) {
                    category.setSlug(category.getSlug() + "-" + (int)(Math.random() * 1000));
                }
                categoryMapper.insert(category);
                return SaResult.data(category).setMsg("分类创建成功（已存入数据库）");
            } catch (Exception e) {
                System.err.println("Database save category failed, falling back to mock memory write. " + e.getMessage());
            }
        }

        category.setId(idGenerator.incrementAndGet());
        mockCategories.add(category);
        return SaResult.data(category).setMsg("分类创建成功（已临时保存至内存）");
    }

    // Update category (needs authentication)
    @PutMapping("/update")
    public SaResult update(@RequestBody Category category) {
        category.setUpdateTime(LocalDateTime.now());
        if (category.getParentId() == null) {
            category.setParentId(0L);
        }

        if (MyBatisPlusConfig.isDbAvailable() && categoryMapper != null && category.getId() != null && category.getId() > 0) {
            try {
                int rows = categoryMapper.updateById(category);
                if (rows > 0) {
                    return SaResult.data(category).setMsg("分类更新成功（数据库已更新）");
                }
            } catch (Exception e) {
                System.err.println("Database update category failed, falling back to mock. " + e.getMessage());
            }
        }

        Optional<Category> opt = mockCategories.stream().filter(c -> c.getId().equals(category.getId())).findFirst();
        if (opt.isPresent()) {
            Category target = opt.get();
            target.setName(category.getName());
            target.setSlug(category.getSlug());
            target.setParentId(category.getParentId());
            target.setIcon(category.getIcon());
            target.setUpdateTime(LocalDateTime.now());
            return SaResult.data(target).setMsg("分类更新成功（内存已更新）");
        }
        return SaResult.error("未找到指定的分类");
    }

    // Delete category (needs authentication)
    @DeleteMapping("/delete/{id}")
    public SaResult delete(@PathVariable Long id) {
        if (MyBatisPlusConfig.isDbAvailable() && categoryMapper != null) {
            try {
                // 1. Get child categories to delete them recursively
                List<Category> children = categoryMapper.selectList(new QueryWrapper<Category>().eq("parent_id", id));
                for (Category child : children) {
                    deleteCategoryAndDisassociateBlogs(child.getId());
                }

                // 2. Delete current category and disassociate blogs
                deleteCategoryAndDisassociateBlogs(id);
                return SaResult.ok("分类及子分类已成功删除（数据库）");
            } catch (Exception e) {
                System.err.println("Database delete category failed, falling back to mock delete. " + e.getMessage());
            }
        }

        // Memory fallback deletion
        boolean deleted = deleteMockCategoryRecursively(id);
        if (deleted) {
            return SaResult.ok("分类及子分类已成功删除（内存）");
        }
        return SaResult.error("未找到要删除的分类");
    }

    private void deleteCategoryAndDisassociateBlogs(Long categoryId) {
        // Disassociate blogs pointing to this category in database
        if (blogMapper != null) {
            QueryWrapper<Blog> query = new QueryWrapper<Blog>().eq("category_id", categoryId);
            List<Blog> blogs = blogMapper.selectList(query);
            for (Blog blog : blogs) {
                blog.setCategoryId(null);
                blogMapper.updateById(blog);
            }
        }
        // Delete category
        categoryMapper.deleteById(categoryId);
    }

    private boolean deleteMockCategoryRecursively(Long id) {
        // 1. Find children in memory and delete recursively
        List<Category> children = mockCategories.stream()
                .filter(c -> id.equals(c.getParentId()))
                .collect(Collectors.toList());
        for (Category child : children) {
            deleteMockCategoryRecursively(child.getId());
        }

        // 2. Disassociate mock blogs in memory
        for (Blog b : BlogController.mockBlogs) {
            if (b.getCategoryId() != null && b.getCategoryId().equals(id)) {
                b.setCategoryId(null);
            }
        }

        // 3. Remove current category from memory list
        return mockCategories.removeIf(c -> c.getId().equals(id));
    }
}
