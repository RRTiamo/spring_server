package com.myhouse.server.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.myhouse.server.config.MyBatisPlusConfig;
import com.myhouse.server.entity.LoveBucketItem;
import com.myhouse.server.mapper.LoveBucketItemMapper;
import cn.dev33.satoken.util.SaResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/love/bucket")
@CrossOrigin
public class LoveBucketItemController {

    @Autowired(required = false)
    private LoveBucketItemMapper loveBucketItemMapper;

    private static final List<LoveBucketItem> mockBucketItems = new CopyOnWriteArrayList<>();
    private static final AtomicLong idGenerator = new AtomicLong(100);

    static {
        // Initialize basic mock items for fallback
        LoveBucketItem item1 = new LoveBucketItem();
        item1.setId(1L);
        item1.setTitle("一起去阿那亚看一次日出");
        item1.setCompleted(true);
        item1.setCompletedDate("2026-05-21");
        item1.setCover("/assets/love-anniversary.png");
        item1.setThoughts("虽然海风很大，冻得清鼻涕直流，但是当第一缕阳光穿破云雾照在孤独图书馆上时，感觉一切等待都是值得的。");
        item1.setCategory("travel");
        item1.setCreateTime(LocalDateTime.now());
        item1.setUpdateTime(LocalDateTime.now());
        mockBucketItems.add(item1);

        LoveBucketItem item2 = new LoveBucketItem();
        item2.setId(2L);
        item2.setTitle("共同拼完一幅1000片拼图");
        item2.setCompleted(false);
        item2.setCategory("daily");
        item2.setCreateTime(LocalDateTime.now());
        item2.setUpdateTime(LocalDateTime.now());
        mockBucketItems.add(item2);

        LoveBucketItem item3 = new LoveBucketItem();
        item3.setId(3L);
        item3.setTitle("学会做一次完美的红酒炖牛肉");
        item3.setCompleted(false);
        item3.setCategory("food");
        item3.setCreateTime(LocalDateTime.now());
        item3.setUpdateTime(LocalDateTime.now());
        mockBucketItems.add(item3);
    }

    // Get bucket list items
    @GetMapping("/list")
    public SaResult list() {
        if (MyBatisPlusConfig.isDbAvailable() && loveBucketItemMapper != null) {
            try {
                List<LoveBucketItem> list = loveBucketItemMapper.selectList(
                        new QueryWrapper<LoveBucketItem>().orderByDesc("completed", "id")
                );
                return SaResult.data(list);
            } catch (Exception e) {
                System.err.println("Database bucket list query failed, falling back to mock memory. " + e.getMessage());
            }
        }
        return SaResult.data(mockBucketItems);
    }

    // Create bucket item
    @PostMapping("/create")
    public SaResult create(@RequestBody LoveBucketItem item) {
        item.setCreateTime(LocalDateTime.now());
        item.setUpdateTime(LocalDateTime.now());
        if (item.getCompleted() == null) {
            item.setCompleted(false);
        }

        if (MyBatisPlusConfig.isDbAvailable() && loveBucketItemMapper != null) {
            try {
                loveBucketItemMapper.insert(item);
                return SaResult.data(item).setMsg("清单项创建成功（数据库）");
            } catch (Exception e) {
                System.err.println("Database save bucket item failed. " + e.getMessage());
            }
        }

        item.setId(idGenerator.incrementAndGet());
        mockBucketItems.add(item);
        return SaResult.data(item).setMsg("清单项创建成功（内存临时）");
    }

    // Update bucket item
    @PutMapping("/update")
    public SaResult update(@RequestBody LoveBucketItem item) {
        item.setUpdateTime(LocalDateTime.now());

        if (MyBatisPlusConfig.isDbAvailable() && loveBucketItemMapper != null && item.getId() != null && item.getId() > 0) {
            try {
                int rows = loveBucketItemMapper.updateById(item);
                if (rows > 0) {
                    return SaResult.data(item).setMsg("清单项更新成功（数据库）");
                }
            } catch (Exception e) {
                System.err.println("Database update bucket item failed. " + e.getMessage());
            }
        }

        Optional<LoveBucketItem> opt = mockBucketItems.stream()
                .filter(i -> i.getId().equals(item.getId()))
                .findFirst();
        if (opt.isPresent()) {
            LoveBucketItem target = opt.get();
            target.setTitle(item.getTitle());
            target.setCompleted(item.getCompleted());
            target.setCompletedDate(item.getCompletedDate());
            target.setCover(item.getCover());
            target.setThoughts(item.getThoughts());
            target.setCategory(item.getCategory());
            target.setUpdateTime(LocalDateTime.now());
            return SaResult.data(target).setMsg("清单项更新成功（内存临时）");
        }
        return SaResult.error("未找到指定的清单项");
    }

    // Delete bucket item
    @DeleteMapping("/delete/{id}")
    public SaResult delete(@PathVariable Long id) {
        if (MyBatisPlusConfig.isDbAvailable() && loveBucketItemMapper != null) {
            try {
                int rows = loveBucketItemMapper.deleteById(id);
                if (rows > 0) {
                    return SaResult.ok("清单项删除成功（数据库）");
                }
            } catch (Exception e) {
                System.err.println("Database delete bucket item failed. " + e.getMessage());
            }
        }

        boolean removed = mockBucketItems.removeIf(i -> i.getId().equals(id));
        if (removed) {
            return SaResult.ok("清单项删除成功（内存临时）");
        }
        return SaResult.error("删除失败，清单项未找到");
    }
}
