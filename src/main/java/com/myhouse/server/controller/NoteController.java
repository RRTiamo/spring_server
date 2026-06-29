package com.myhouse.server.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.util.SaResult;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.myhouse.server.config.MyBatisPlusConfig;
import com.myhouse.server.entity.Note;
import com.myhouse.server.mapper.NoteMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/notes")
public class NoteController {

    @Autowired(required = false)
    private NoteMapper noteMapper;

    // In-memory mock database for fallback
    public static final List<Note> mockNotes = new CopyOnWriteArrayList<>();
    private static final AtomicLong idGenerator = new AtomicLong(100);

    static {
        Note note1 = new Note();
        note1.setId(1L);
        note1.setContent("代码和胶片是一样的。胶片是通过化学反应固定光线，代码是通过编译运行固化逻辑。它们都是把当下的心境与思考变成物理实体的尝试。");
        note1.setMood("calm");
        note1.setCreateTime(LocalDateTime.now().minusDays(4));
        note1.setUpdateTime(LocalDateTime.now().minusDays(4));
        mockNotes.add(note1);

        Note note2 = new Note();
        note2.setId(2L);
        note2.setContent("今早的咖啡偏酸。读书读到这一句：‘人们说时间流逝，但时间什么也没做，流逝的是我们自己。’ 突然很有共鸣。");
        note2.setMood("blue");
        note2.setCreateTime(LocalDateTime.now().minusDays(3));
        note2.setUpdateTime(LocalDateTime.now().minusDays(3));
        mockNotes.add(note2);

        Note note3 = new Note();
        note3.setId(3L);
        note3.setContent("写了一个平滑滚动的动效，调试了很久阻尼系数。看着网页顺滑地跟随滚轮移动，那种舒适感很难向不写前端的人解释。");
        note3.setMood("happy");
        note3.setCreateTime(LocalDateTime.now().minusDays(2));
        note3.setUpdateTime(LocalDateTime.now().minusDays(2));
        mockNotes.add(note3);

        Note note4 = new Note();
        note4.setId(4L);
        note4.setContent("在老式相机里塞进了一卷过期十年的 Kodak Gold 200。很期待冲洗出来的颗粒感。时间在感光乳剂上的老化，本身就是一种天然的滤镜。");
        note4.setMood("tired");
        note4.setCreateTime(LocalDateTime.now().minusDays(1));
        note4.setUpdateTime(LocalDateTime.now().minusDays(1));
        mockNotes.add(note4);
    }

    // 1. Get note list (anonymous access allowed, sorted by createTime desc)
    @GetMapping("/list")
    public SaResult list() {
        if (MyBatisPlusConfig.isDbAvailable() && noteMapper != null) {
            try {
                QueryWrapper<Note> wrapper = new QueryWrapper<>();
                wrapper.orderByDesc("create_time");
                List<Note> list = noteMapper.selectList(wrapper);
                return SaResult.data(list);
            } catch (Exception e) {
                System.err.println("Load notes from database failed: " + e.getMessage());
            }
        }
        // Fallback to mock data in reverse order (newest first)
        List<Note> reversedMock = new java.util.ArrayList<>(mockNotes);
        reversedMock.sort((a, b) -> b.getCreateTime().compareTo(a.getCreateTime()));
        return SaResult.data(reversedMock);
    }

    // 2. Create note (anonymous access allowed so guest can write guestbook notes)
    @PostMapping("/create")
    public SaResult create(@RequestBody Note note) {
        if (note == null || note.getContent() == null || note.getContent().trim().isEmpty()) {
            return SaResult.error("便签随笔内容不能为空");
        }
        note.setCreateTime(LocalDateTime.now());
        note.setUpdateTime(LocalDateTime.now());

        if (MyBatisPlusConfig.isDbAvailable() && noteMapper != null) {
            try {
                noteMapper.insert(note);
                return SaResult.ok("随笔发布成功").setData(note);
            } catch (Exception e) {
                System.err.println("Insert note into database failed: " + e.getMessage());
            }
        }

        // Fallback mock insert
        note.setId(idGenerator.incrementAndGet());
        mockNotes.add(note); // Add in memory list
        return SaResult.ok("随笔发布成功(演示模式)").setData(note);
    }

    // 3. Delete note (restricted to admin with @SaCheckLogin)
    @DeleteMapping("/delete/{id}")
    @SaCheckLogin
    public SaResult delete(@PathVariable Long id) {
        if (MyBatisPlusConfig.isDbAvailable() && noteMapper != null) {
            try {
                int rows = noteMapper.deleteById(id);
                if (rows > 0) {
                    return SaResult.ok("便签随笔删除成功");
                }
                return SaResult.error("便签未找到或已删除");
            } catch (Exception e) {
                System.err.println("Delete note from database failed: " + e.getMessage());
            }
        }

        // Fallback mock delete
        boolean removed = mockNotes.removeIf(n -> n.getId().equals(id));
        if (removed) {
            return SaResult.ok("便签随笔删除成功(演示模式)");
        }
        return SaResult.error("便签未找到或已删除");
    }
}
