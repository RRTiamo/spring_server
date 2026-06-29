package com.myhouse.server.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.myhouse.server.config.MyBatisPlusConfig;
import com.myhouse.server.entity.LoveTimeCapsule;
import com.myhouse.server.mapper.LoveTimeCapsuleMapper;
import cn.dev33.satoken.stp.StpUtil;
import cn.dev33.satoken.util.SaResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/love/capsule")
@CrossOrigin
public class LoveTimeCapsuleController {

    @Autowired(required = false)
    private LoveTimeCapsuleMapper loveTimeCapsuleMapper;

    private static final List<LoveTimeCapsule> mockCapsules = new CopyOnWriteArrayList<>();
    private static final AtomicLong idGenerator = new AtomicLong(100);

    static {
        LoveTimeCapsule c1 = new LoveTimeCapsule();
        c1.setId(1L);
        c1.setTitle("三周年写给未来的彼此");
        c1.setSender("共同");
        c1.setReceiver("共同");
        c1.setWriteDate("2026-05-20");
        c1.setOpenDate("2026-06-01");
        c1.setContent("亲爱的：不知道当你打开这封信时，我们是不是已经养了那只金毛？或者是已经搬进了有大阳台的房子？三年的时光飞快掠过，谢谢你给我的每一个拥抱和无条件的支持。未来的日子里，我们还要继续相爱，去往更远的地方！");
        c1.setCreateTime(LocalDateTime.now());
        c1.setUpdateTime(LocalDateTime.now());
        mockCapsules.add(c1);

        LoveTimeCapsule c2 = new LoveTimeCapsule();
        c2.setId(2L);
        c2.setTitle("写给2028年的你");
        c2.setSender("他");
        c2.setReceiver("她");
        c2.setWriteDate("2026-06-25");
        c2.setOpenDate("2028-06-25");
        c2.setContent("宝贝，这是一封来自两年前的时光信件。此时的我在默默敲下这些字。希望到了 2028 年，你依然拥有如今天这般清澈温暖的笑容，而我，也依然紧紧牵着你的手。那时候，我们应该已经实现了一起去看冰岛极光的约定了吧？");
        c2.setCreateTime(LocalDateTime.now());
        c2.setUpdateTime(LocalDateTime.now());
        mockCapsules.add(c2);
    }

    // Helper: strips content if locked
    private LoveTimeCapsule maskIfLocked(LoveTimeCapsule capsule) {
        if (capsule == null) return null;
        try {
            String openDateStr = capsule.getOpenDate();
            // Parse open date, support both yyyy-MM-dd and yyyy-MM-dd HH:mm:ss
            LocalDate openDate;
            if (openDateStr.contains(" ")) {
                openDate = LocalDate.parse(openDateStr.split(" ")[0], DateTimeFormatter.ISO_LOCAL_DATE);
            } else if (openDateStr.contains("T")) {
                openDate = LocalDate.parse(openDateStr.split("T")[0], DateTimeFormatter.ISO_LOCAL_DATE);
            } else {
                openDate = LocalDate.parse(openDateStr, DateTimeFormatter.ISO_LOCAL_DATE);
            }

            if (LocalDate.now().isBefore(openDate)) {
                // Not opened yet, mask content
                LoveTimeCapsule masked = new LoveTimeCapsule();
                masked.setId(capsule.getId());
                masked.setTitle(capsule.getTitle());
                masked.setSender(capsule.getSender());
                masked.setReceiver(capsule.getReceiver());
                masked.setWriteDate(capsule.getWriteDate());
                masked.setOpenDate(capsule.getOpenDate());
                masked.setContent("时间未到，不可偷看哦🔒");
                masked.setCreateTime(capsule.getCreateTime());
                masked.setUpdateTime(capsule.getUpdateTime());
                return masked;
            }
        } catch (Exception e) {
            // If date parsing fails, keep content for safety
            System.err.println("Capsule openDate parse error: " + e.getMessage());
        }
        return capsule;
    }

    private boolean canReadRawContent() {
        try {
            return StpUtil.isLogin();
        } catch (Exception e) {
            return false;
        }
    }

    // Get capsule list
    @GetMapping("/list")
    public SaResult list() {
        boolean canReadRaw = canReadRawContent();
        if (MyBatisPlusConfig.isDbAvailable() && loveTimeCapsuleMapper != null) {
            try {
                List<LoveTimeCapsule> list = loveTimeCapsuleMapper.selectList(
                        new QueryWrapper<LoveTimeCapsule>().orderByDesc("open_date")
                );
                if (canReadRaw) {
                    return SaResult.data(list);
                }
                List<LoveTimeCapsule> maskedList = list.stream().map(this::maskIfLocked).collect(Collectors.toList());
                return SaResult.data(maskedList);
            } catch (Exception e) {
                System.err.println("Database capsule list query failed, falling back to mock memory. " + e.getMessage());
            }
        }

        if (canReadRaw) {
            return SaResult.data(mockCapsules);
        }
        List<LoveTimeCapsule> maskedMockList = mockCapsules.stream().map(this::maskIfLocked).collect(Collectors.toList());
        return SaResult.data(maskedMockList);
    }

    // Create capsule
    @PostMapping("/create")
    public SaResult create(@RequestBody LoveTimeCapsule capsule) {
        capsule.setCreateTime(LocalDateTime.now());
        capsule.setUpdateTime(LocalDateTime.now());

        if (MyBatisPlusConfig.isDbAvailable() && loveTimeCapsuleMapper != null) {
            try {
                loveTimeCapsuleMapper.insert(capsule);
                return SaResult.data(capsule).setMsg("时光胶囊创建成功（数据库）");
            } catch (Exception e) {
                System.err.println("Database save capsule failed. " + e.getMessage());
            }
        }

        capsule.setId(idGenerator.incrementAndGet());
        mockCapsules.add(capsule);
        return SaResult.data(capsule).setMsg("时光胶囊创建成功（内存临时）");
    }

    // Update capsule
    @PutMapping("/update")
    public SaResult update(@RequestBody LoveTimeCapsule capsule) {
        capsule.setUpdateTime(LocalDateTime.now());

        if (MyBatisPlusConfig.isDbAvailable() && loveTimeCapsuleMapper != null && capsule.getId() != null && capsule.getId() > 0) {
            try {
                int rows = loveTimeCapsuleMapper.updateById(capsule);
                if (rows > 0) {
                    return SaResult.data(capsule).setMsg("时光胶囊更新成功（数据库）");
                }
            } catch (Exception e) {
                System.err.println("Database update capsule failed. " + e.getMessage());
            }
        }

        Optional<LoveTimeCapsule> opt = mockCapsules.stream()
                .filter(c -> c.getId().equals(capsule.getId()))
                .findFirst();
        if (opt.isPresent()) {
            LoveTimeCapsule target = opt.get();
            target.setTitle(capsule.getTitle());
            target.setSender(capsule.getSender());
            target.setReceiver(capsule.getReceiver());
            target.setWriteDate(capsule.getWriteDate());
            target.setOpenDate(capsule.getOpenDate());
            target.setContent(capsule.getContent());
            target.setUpdateTime(LocalDateTime.now());
            return SaResult.data(target).setMsg("时光胶囊更新成功（内存临时）");
        }
        return SaResult.error("未找到指定的时光胶囊");
    }

    // Delete capsule
    @DeleteMapping("/delete/{id}")
    public SaResult delete(@PathVariable Long id) {
        if (MyBatisPlusConfig.isDbAvailable() && loveTimeCapsuleMapper != null) {
            try {
                int rows = loveTimeCapsuleMapper.deleteById(id);
                if (rows > 0) {
                    return SaResult.ok("时光胶囊删除成功（数据库）");
                }
            } catch (Exception e) {
                System.err.println("Database delete capsule failed. " + e.getMessage());
            }
        }

        boolean removed = mockCapsules.removeIf(c -> c.getId().equals(id));
        if (removed) {
            return SaResult.ok("时光胶囊删除成功（内存临时）");
        }
        return SaResult.error("删除失败，时光胶囊未找到");
    }
}
