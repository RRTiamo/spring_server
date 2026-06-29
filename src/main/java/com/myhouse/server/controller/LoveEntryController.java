package com.myhouse.server.controller;

import cn.dev33.satoken.util.SaResult;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.myhouse.server.config.MyBatisPlusConfig;
import com.myhouse.server.entity.LoveEntry;
import com.myhouse.server.mapper.LoveEntryMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/love")
public class LoveEntryController {

    @Autowired(required = false)
    private LoveEntryMapper loveEntryMapper;

    public static final List<LoveEntry> mockLoveEntries = new CopyOnWriteArrayList<>();
    private static final AtomicLong idGenerator = new AtomicLong(100);

    static {
        // Initial fallback seed data (3 entries)
        LoveEntry le1 = new LoveEntry();
        le1.setId(1L);
        le1.setSlug("anniversary-3years");
        le1.setTitle("三周年：从日落到星空");
        le1.setDate(LocalDateTime.of(2026, 5, 20, 18, 0));
        le1.setLocation("阿那亚 · 黄金海岸");
        le1.setMood("romantic");
        le1.setVisibility("public");
        le1.setCover("/assets/love-anniversary.png");
        le1.setContent("海浪冲刷着沙滩，我们在阿那亚的孤独图书馆旁坐了很久。从天色微红一直坐到繁星点点，风很大，但因为你靠在身旁，一切都显得无比安详。谢谢你陪我走过的第三个四季。");
        le1.setLongitude(119.866068);
        le1.setLatitude(39.734289);
        le1.setCreateTime(LocalDateTime.now().minusDays(10));
        le1.setUpdateTime(LocalDateTime.now().minusDays(10));
        mockLoveEntries.add(le1);

        LoveEntry le2 = new LoveEntry();
        le2.setId(2L);
        le2.setSlug("first-cooking-disaster");
        le2.setTitle("厨房里的“灾难”与大笑");
        le2.setDate(LocalDateTime.of(2026, 2, 14, 19, 30));
        le2.setLocation("我们的出租屋");
        le2.setMood("playful");
        le2.setVisibility("private");
        le2.setCover("/assets/love-cooking.png");
        le2.setContent("本来计划做一顿法式红酒炖牛肉，结果因为聊天太投入，红酒收汁过头，牛肉有些焦糊，烟雾报警器还响了起来。我们手忙脚乱地挥动抹布散热，最后只能叫了外卖披萨。但那晚我们开了一瓶好酒，坐在地板上笑了整整一个通宵。");
        le2.setLongitude(121.4737);
        le2.setLatitude(31.2304);
        le2.setCreateTime(LocalDateTime.now().minusDays(20));
        le2.setUpdateTime(LocalDateTime.now().minusDays(20));
        mockLoveEntries.add(le2);

        LoveEntry le3 = new LoveEntry();
        le3.setId(3L);
        le3.setSlug("rainy-day-museum");
        le3.setTitle("美术馆的无声漫步");
        le3.setDate(LocalDateTime.of(2025, 11, 18, 14, 0));
        le3.setLocation("西岸美术馆");
        le3.setMood("peaceful");
        le3.setVisibility("hidden");
        le3.setCover("/assets/love-museum.png");
        le3.setContent("窗外是阴冷潮湿的上海秋雨，展厅内是巨大而沉静的抽象画作。我们没有太多言语，只是安静地并肩走过一个又一个展厅。有时候，爱情不需要轰轰烈烈的对白，只要在沉默的艺术品前，余光里全是你，就足够温暖。");
        le3.setLongitude(121.45524);
        le3.setLatitude(31.18123);
        le3.setCreateTime(LocalDateTime.now().minusDays(30));
        le3.setUpdateTime(LocalDateTime.now().minusDays(30));
        mockLoveEntries.add(le3);
    }

    // Get love entries list (anonymous access allowed)
    @GetMapping("/list")
    public SaResult list() {
        if (MyBatisPlusConfig.isDbAvailable() && loveEntryMapper != null) {
            try {
                List<LoveEntry> list = loveEntryMapper.selectList(new QueryWrapper<LoveEntry>().orderByDesc("date"));
                return SaResult.data(list);
            } catch (Exception e) {
                System.err.println("Database love entries list query failed, falling back to mock list. " + e.getMessage());
            }
        }
        return SaResult.data(mockLoveEntries);
    }

    // Get love entry detail by ID or Slug (anonymous access allowed)
    @GetMapping("/detail/{idOrSlug}")
    public SaResult detail(@PathVariable String idOrSlug) {
        if (MyBatisPlusConfig.isDbAvailable() && loveEntryMapper != null) {
            try {
                LoveEntry entry = null;
                try {
                    Long id = Long.parseLong(idOrSlug);
                    entry = loveEntryMapper.selectById(id);
                } catch (NumberFormatException e) {
                    // ignore, try query by slug
                }
                if (entry == null) {
                    entry = loveEntryMapper.selectOne(new QueryWrapper<LoveEntry>().eq("slug", idOrSlug));
                }
                if (entry != null) {
                    return SaResult.data(entry);
                }
            } catch (Exception e) {
                System.err.println("Database love entry detail query failed, checking mock list. " + e.getMessage());
            }
        }
        Optional<LoveEntry> opt = mockLoveEntries.stream()
                .filter(b -> idOrSlug.equals(b.getSlug()) || idOrSlug.equals(String.valueOf(b.getId())))
                .findFirst();
        if (opt.isPresent()) {
            return SaResult.data(opt.get());
        }
        return SaResult.error("未找到指定的记录");
    }

    // Create love entry (needs authentication)
    @PostMapping("/create")
    public SaResult create(@RequestBody LoveEntry entry) {
        entry.setCreateTime(LocalDateTime.now());
        entry.setUpdateTime(LocalDateTime.now());
        if (entry.getDate() == null) {
            entry.setDate(LocalDateTime.now());
        }
        if (entry.getSlug() == null || entry.getSlug().trim().isEmpty()) {
            entry.setSlug("love-" + System.currentTimeMillis());
        }
        if (entry.getFootprintType() == null || entry.getFootprintType().trim().isEmpty()) {
            entry.setFootprintType("love");
        }

        if (MyBatisPlusConfig.isDbAvailable() && loveEntryMapper != null) {
            try {
                // Ensure unique slug
                Long existingCount = loveEntryMapper.selectCount(new QueryWrapper<LoveEntry>().eq("slug", entry.getSlug()));
                if (existingCount > 0) {
                    entry.setSlug(entry.getSlug() + "-" + (int)(Math.random() * 1000));
                }
                loveEntryMapper.insert(entry);
                return SaResult.data(entry).setMsg("记录创建成功（数据库）");
            } catch (Exception e) {
                System.err.println("Database save love entry failed, falling back to mock memory. " + e.getMessage());
            }
        }

        entry.setId(idGenerator.incrementAndGet());
        mockLoveEntries.add(entry);
        return SaResult.data(entry).setMsg("记录创建成功（内存临时）");
    }

    // Update love entry (needs authentication)
    @PutMapping("/update")
    public SaResult update(@RequestBody LoveEntry entry) {
        entry.setUpdateTime(LocalDateTime.now());
        if (entry.getDate() == null) {
            entry.setDate(LocalDateTime.now());
        }

        if (MyBatisPlusConfig.isDbAvailable() && loveEntryMapper != null && entry.getId() != null && entry.getId() > 0) {
            try {
                int rows = loveEntryMapper.updateById(entry);
                if (rows > 0) {
                    return SaResult.data(entry).setMsg("记录更新成功（数据库）");
                }
            } catch (Exception e) {
                System.err.println("Database update love entry failed, falling back to mock. " + e.getMessage());
            }
        }

        Optional<LoveEntry> opt = mockLoveEntries.stream().filter(e -> e.getId().equals(entry.getId())).findFirst();
        if (opt.isPresent()) {
            LoveEntry target = opt.get();
            target.setTitle(entry.getTitle());
            target.setSlug(entry.getSlug());
            target.setDate(entry.getDate());
            target.setLocation(entry.getLocation());
            target.setMood(entry.getMood());
            target.setVisibility(entry.getVisibility());
            target.setCover(entry.getCover());
            target.setContent(entry.getContent());
            target.setLongitude(entry.getLongitude());
            target.setLatitude(entry.getLatitude());
            target.setFootprintType(entry.getFootprintType());
            target.setUpdateTime(LocalDateTime.now());
            return SaResult.data(target).setMsg("记录更新成功（内存）");
        }
        return SaResult.error("未找到指定的记录");
    }

    // Delete love entry (needs authentication)
    @DeleteMapping("/delete/{id}")
    public SaResult delete(@PathVariable Long id) {
        if (MyBatisPlusConfig.isDbAvailable() && loveEntryMapper != null) {
            try {
                int rows = loveEntryMapper.deleteById(id);
                if (rows > 0) {
                    return SaResult.ok("记录已删除（数据库）");
                }
            } catch (Exception e) {
                System.err.println("Database delete love entry failed, falling back to mock. " + e.getMessage());
            }
        }

        boolean removed = mockLoveEntries.removeIf(e -> e.getId().equals(id));
        if (removed) {
            return SaResult.ok("记录已删除（内存）");
        }
        return SaResult.error("未找到指定的记录");
    }
}
