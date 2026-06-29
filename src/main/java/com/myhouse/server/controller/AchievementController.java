package com.myhouse.server.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.util.SaResult;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.myhouse.server.config.MyBatisPlusConfig;
import com.myhouse.server.entity.Achievement;
import com.myhouse.server.mapper.AchievementMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/achievements")
public class AchievementController {

    @Autowired(required = false)
    private AchievementMapper achievementMapper;

    // In-memory mock database for fallback
    public static final List<Achievement> mockAchievements = new CopyOnWriteArrayList<>();
    private static final AtomicLong idGenerator = new AtomicLong(100);

    static {
        Achievement a1 = new Achievement();
        a1.setId(1L);
        a1.setTitle("顺利发表第一篇 SCI 论文");
        a1.setDescription("历时一年半的实验、修改与反复投稿，最终我们的成果成功刊登在 IEEE 顶尖期刊上。当收到 Accepted 邮件的那一刻，所有的深夜加班、无数杯咖啡以及改到崩溃的 LaTeX 代码，都化作了此刻的坦然与喜悦。感谢导师的指导，以及那个在无数个深夜依然坚持的自己。顺理成章，毕业无忧！");
        a1.setCategory("milestone");
        a1.setLevel("gold");
        a1.setAchieveDate(LocalDateTime.of(2026, 5, 18, 10, 0));
        a1.setCover("/life-assets/achievement-sci.jpg");
        a1.setIcon("graduation");
        a1.setCreateTime(LocalDateTime.now());
        a1.setUpdateTime(LocalDateTime.now());
        mockAchievements.add(a1);

        Achievement a2 = new Achievement();
        a2.setId(2L);
        a2.setTitle("拿到心仪大厂的架构师 Offer");
        a2.setDescription("经历了四轮深度技术面试的硬核挑战，从底层源码分析到超大流量高并发架构设计。当 HR 电话拨通并报出 Offer 的那一刻，心里一块石头终于落了地。这是对我三年技术沉淀的最好肯定。新的航程即将开启，愿自己依然保持对技术的好奇心，写出更优雅、能抗住风浪的代码。");
        a2.setCategory("milestone");
        a2.setLevel("gold");
        a2.setAchieveDate(LocalDateTime.of(2026, 6, 15, 15, 30));
        a2.setCover("/life-assets/achievement-offer.jpg");
        a2.setIcon("briefcase");
        a2.setCreateTime(LocalDateTime.now());
        a2.setUpdateTime(LocalDateTime.now());
        mockAchievements.add(a2);

        Achievement a3 = new Achievement();
        a3.setId(3L);
        a3.setTitle("雨天里帮路人撑起一把伞");
        a3.setDescription("下班时突然遭遇倾盆大雨，路旁站着一位没带伞、焦急等待的孩子。顺路带他到了地铁站口。看着他笑着对我鞠躬说谢谢，突然觉得这个阴冷的雨夜也变得无比温暖。善意是不需要成本的，它会在人与人之间默默流淌。");
        a3.setCategory("daily");
        a3.setLevel("bronze");
        a3.setAchieveDate(LocalDateTime.of(2026, 6, 20, 18, 45));
        a3.setCover("");
        a3.setIcon("heart");
        a3.setCreateTime(LocalDateTime.now());
        a3.setUpdateTime(LocalDateTime.now());
        mockAchievements.add(a3);

        Achievement a4 = new Achievement();
        a4.setId(4L);
        a4.setTitle("首次成功复刻外婆的“红酒炖牛肉”");
        a4.setDescription("用两小时的小火慢炖，让红酒的醇香融入牛肉的每一丝纹理。尝到汤汁的一瞬间，眼泪差点掉下来——就是这个味道，童年时外婆做过的、能瞬间治愈一切疲惫的温暖滋味。我终于把这份记忆里的味道完整保存下来了。");
        a4.setCategory("life");
        a4.setLevel("silver");
        a4.setAchieveDate(LocalDateTime.of(2026, 6, 22, 12, 0));
        a4.setCover("/life-assets/achievement-cooking.jpg");
        a4.setIcon("bowl");
        a4.setCreateTime(LocalDateTime.now());
        a4.setUpdateTime(LocalDateTime.now());
        mockAchievements.add(a4);
    }

    // 1. Get achievement list (anonymous access allowed, sorted by achieveDate desc)
    @GetMapping("/list")
    public SaResult list() {
        if (MyBatisPlusConfig.isDbAvailable() && achievementMapper != null) {
            try {
                QueryWrapper<Achievement> wrapper = new QueryWrapper<>();
                wrapper.orderByDesc("achieve_date");
                List<Achievement> list = achievementMapper.selectList(wrapper);
                return SaResult.data(list);
            } catch (Exception e) {
                System.err.println("Load achievements from database failed: " + e.getMessage());
            }
        }
        // Fallback to mock data in reverse order (newest first)
        List<Achievement> reversedMock = new java.util.ArrayList<>(mockAchievements);
        reversedMock.sort((a, b) -> b.getAchieveDate().compareTo(a.getAchieveDate()));
        return SaResult.data(reversedMock);
    }

    // 2. Create achievement
    @PostMapping("/create")
    public SaResult create(@RequestBody Achievement achievement) {
        if (achievement == null || achievement.getTitle() == null || achievement.getTitle().trim().isEmpty()) {
            return SaResult.error("成就标题不能为空");
        }
        if (achievement.getCategory() == null || achievement.getCategory().trim().isEmpty()) {
            return SaResult.error("成就分类不能为空");
        }
        if (achievement.getAchieveDate() == null) {
            achievement.setAchieveDate(LocalDateTime.now());
        }
        achievement.setCreateTime(LocalDateTime.now());
        achievement.setUpdateTime(LocalDateTime.now());

        if (MyBatisPlusConfig.isDbAvailable() && achievementMapper != null) {
            try {
                achievementMapper.insert(achievement);
                return SaResult.ok("成就发布成功").setData(achievement);
            } catch (Exception e) {
                System.err.println("Insert achievement into database failed: " + e.getMessage());
            }
        }

        // Fallback mock insert
        achievement.setId(idGenerator.incrementAndGet());
        mockAchievements.add(achievement);
        return SaResult.ok("成就发布成功(演示模式)").setData(achievement);
    }

    // 3. Update achievement
    @PutMapping("/update")
    public SaResult update(@RequestBody Achievement achievement) {
        if (achievement == null || achievement.getId() == null) {
            return SaResult.error("成就ID不能为空");
        }
        if (achievement.getTitle() == null || achievement.getTitle().trim().isEmpty()) {
            return SaResult.error("成就标题不能为空");
        }
        achievement.setUpdateTime(LocalDateTime.now());

        if (MyBatisPlusConfig.isDbAvailable() && achievementMapper != null) {
            try {
                int rows = achievementMapper.updateById(achievement);
                if (rows > 0) {
                    return SaResult.ok("成就修改成功").setData(achievement);
                }
                return SaResult.error("成就未找到或已删除");
            } catch (Exception e) {
                System.err.println("Update achievement in database failed: " + e.getMessage());
            }
        }

        // Fallback mock update
        for (int i = 0; i < mockAchievements.size(); i++) {
            Achievement existing = mockAchievements.get(i);
            if (existing.getId().equals(achievement.getId())) {
                achievement.setCreateTime(existing.getCreateTime());
                mockAchievements.set(i, achievement);
                return SaResult.ok("成就修改成功(演示模式)").setData(achievement);
            }
        }
        return SaResult.error("成就未找到或已删除");
    }

    // 4. Delete achievement
    @DeleteMapping("/delete/{id}")
    public SaResult delete(@PathVariable Long id) {
        if (MyBatisPlusConfig.isDbAvailable() && achievementMapper != null) {
            try {
                int rows = achievementMapper.deleteById(id);
                if (rows > 0) {
                    return SaResult.ok("成就删除成功");
                }
                return SaResult.error("成就未找到或已删除");
            } catch (Exception e) {
                System.err.println("Delete achievement from database failed: " + e.getMessage());
            }
        }

        // Fallback mock delete
        boolean removed = mockAchievements.removeIf(a -> a.getId().equals(id));
        if (removed) {
            return SaResult.ok("成就删除成功(演示模式)");
        }
        return SaResult.error("成就未找到或已删除");
    }
}
