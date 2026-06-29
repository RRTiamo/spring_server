package com.myhouse.server.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.myhouse.server.config.MyBatisPlusConfig;
import com.myhouse.server.entity.TimeLetter;
import com.myhouse.server.mapper.TimeLetterMapper;
import cn.dev33.satoken.stp.StpUtil;
import cn.dev33.satoken.util.SaResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/time-letter")
@CrossOrigin
public class TimeLetterController {

    @Autowired(required = false)
    private TimeLetterMapper timeLetterMapper;

    private static final List<TimeLetter> mockLetters = new CopyOnWriteArrayList<>();
    private static final AtomicLong idGenerator = new AtomicLong(100);

    static {
        TimeLetter c1 = new TimeLetter();
        c1.setId(1L);
        c1.setTitle("写给一年后的时光胶囊");
        c1.setTargetDate("2027-06-23T19:40:00");
        c1.setBypassCode("future2027");
        c1.setPrompt("封存于「春风不解别离」建成时刻，关于明年今日的期许与秘密计划。");
        c1.setContent("写这封信的时候是 2026 年的夏日傍晚。我们刚刚构建好了「春风不解别离」这款诗意盎然的生活档案馆。这一年里，你有没有按照约定，带着那一卷 Hasselblad 彩色胶卷去冰岛的海边吹风？恋爱日记里的我们，是否依然在黄昏下大笑？希望你已经实现了年初写在小本子上的目标，不被繁杂的生活磨灭好奇心。祝好。");
        c1.setCreateTime(LocalDateTime.now());
        c1.setUpdateTime(LocalDateTime.now());
        mockLetters.add(c1);

        TimeLetter c2 = new TimeLetter();
        c2.setId(2L);
        c2.setTitle("寄往 2030 年的未来信札");
        c2.setTargetDate("2030-01-01T00:00:00");
        c2.setBypassCode("future2030");
        c2.setPrompt("致四年后的自己：关于海边木屋、物理胶片与逻辑代码的最终抉择。");
        c2.setContent("2030 年的 Rrtiamo，你好。不知道收到这封信时，前端的技术又更迭到了第几代，你是否还在写着那些追求微动效的优美页面。你是否已经在大理或者某个南方的黄金海岸线，拥有了那一间面朝落日的海边小屋？希望无论时间如何流逝，你依然随身携带相机，依然对Bill Evans的黑胶着迷，依然爱着身边那个陪你走过漫长雨夜的人。请替我继续热爱生活。");
        c2.setCreateTime(LocalDateTime.now());
        c2.setUpdateTime(LocalDateTime.now());
        mockLetters.add(c2);
    }

    // Get time letter list
    @GetMapping("/list")
    public SaResult list() {
        if (MyBatisPlusConfig.isDbAvailable() && timeLetterMapper != null) {
            try {
                List<TimeLetter> list = timeLetterMapper.selectList(
                        new QueryWrapper<TimeLetter>().orderByDesc("target_date")
                );
                return SaResult.data(list);
            } catch (Exception e) {
                System.err.println("Database time letter query failed, falling back to mock memory. " + e.getMessage());
            }
        }
        return SaResult.data(mockLetters);
    }

    // Create time letter (requires login)
    @PostMapping("/create")
    public SaResult create(@RequestBody TimeLetter letter) {
        StpUtil.checkLogin();
        letter.setCreateTime(LocalDateTime.now());
        letter.setUpdateTime(LocalDateTime.now());

        if (MyBatisPlusConfig.isDbAvailable() && timeLetterMapper != null) {
            try {
                timeLetterMapper.insert(letter);
                return SaResult.data(letter).setMsg("岁月信箱创建成功（数据库）");
            } catch (Exception e) {
                System.err.println("Database save time letter failed. " + e.getMessage());
            }
        }

        letter.setId(idGenerator.incrementAndGet());
        mockLetters.add(letter);
        return SaResult.data(letter).setMsg("岁月信箱创建成功（内存临时）");
    }

    // Update time letter (requires login)
    @PutMapping("/update")
    public SaResult update(@RequestBody TimeLetter letter) {
        StpUtil.checkLogin();
        letter.setUpdateTime(LocalDateTime.now());

        if (MyBatisPlusConfig.isDbAvailable() && timeLetterMapper != null && letter.getId() != null && letter.getId() > 0) {
            try {
                int rows = timeLetterMapper.updateById(letter);
                if (rows > 0) {
                    return SaResult.data(letter).setMsg("岁月信箱更新成功（数据库）");
                }
            } catch (Exception e) {
                System.err.println("Database update time letter failed. " + e.getMessage());
            }
        }

        Optional<TimeLetter> opt = mockLetters.stream()
                .filter(l -> l.getId().equals(letter.getId()))
                .findFirst();
        if (opt.isPresent()) {
            TimeLetter target = opt.get();
            target.setTitle(letter.getTitle());
            target.setTargetDate(letter.getTargetDate());
            target.setBypassCode(letter.getBypassCode());
            target.setPrompt(letter.getPrompt());
            target.setContent(letter.getContent());
            target.setUpdateTime(LocalDateTime.now());
            return SaResult.data(target).setMsg("岁月信箱更新成功（内存临时）");
        }
        return SaResult.error("未找到指定的岁月信件");
    }

    // Delete time letter (requires login)
    @DeleteMapping("/delete/{id}")
    public SaResult delete(@PathVariable Long id) {
        StpUtil.checkLogin();
        if (MyBatisPlusConfig.isDbAvailable() && timeLetterMapper != null) {
            try {
                int rows = timeLetterMapper.deleteById(id);
                if (rows > 0) {
                    return SaResult.ok("岁月信箱删除成功（数据库）");
                }
            } catch (Exception e) {
                System.err.println("Database delete time letter failed. " + e.getMessage());
            }
        }

        boolean removed = mockLetters.removeIf(l -> l.getId().equals(id));
        if (removed) {
            return SaResult.ok("岁月信箱删除成功（内存临时）");
        }
        return SaResult.error("删除失败，岁月信件未找到");
    }
}
