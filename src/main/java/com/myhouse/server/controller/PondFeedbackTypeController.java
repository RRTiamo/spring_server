package com.myhouse.server.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.util.SaResult;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.myhouse.server.config.MyBatisPlusConfig;
import com.myhouse.server.entity.PondFeedbackType;
import com.myhouse.server.mapper.PondFeedbackTypeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/pond/feedback-type")
public class PondFeedbackTypeController {

    @Autowired(required = false)
    private PondFeedbackTypeMapper feedbackTypeMapper;

    // 内存降级兜底数据库
    public static final List<PondFeedbackType> mockFeedbackTypes = new CopyOnWriteArrayList<>();
    private static final AtomicLong idGenerator = new AtomicLong(100);

    static {
        String[] values = {"comment", "suggestion", "bug", "praise", "idea", "complaint"};
        String[] labels = {"普通讨论", "改进建议", "Bug反馈", "夸夸作者", "灵感火花", "吐槽倾听"};
        String[] icons = {"i-mdi-comment-text-outline", "i-mdi-lightbulb-outline", "i-mdi-bug-outline", "i-mdi-heart-outline", "i-mdi-flash-outline", "i-mdi-chat-processing-outline"};
        String[] colors = {"sky", "emerald", "rose", "pink", "amber", "stone"};
        for (int i = 0; i < values.length; i++) {
            PondFeedbackType type = new PondFeedbackType();
            type.setId((long) (i + 1));
            type.setValue(values[i]);
            type.setLabel(labels[i]);
            type.setIcon(icons[i]);
            type.setColor(colors[i]);
            type.setSortOrder(i + 1);
            type.setCreatedAt(LocalDateTime.now().minusDays(30));
            type.setUpdatedAt(LocalDateTime.now().minusDays(30));
            mockFeedbackTypes.add(type);
        }
    }

    private boolean isDbActive() {
        return MyBatisPlusConfig.isDbAvailable() && feedbackTypeMapper != null;
    }

    // 1. 获取反馈类型列表
    @GetMapping("/list")
    public SaResult getList() {
        if (isDbActive()) {
            try {
                QueryWrapper<PondFeedbackType> wrapper = new QueryWrapper<>();
                wrapper.orderByAsc("sort_order").orderByAsc("id");
                List<PondFeedbackType> list = feedbackTypeMapper.selectList(wrapper);
                return SaResult.data(list);
            } catch (Exception e) {
                System.err.println("Failed to read feedback types from DB, falling back to mock: " + e.getMessage());
            }
        }
        
        List<PondFeedbackType> sortedMocks = mockFeedbackTypes.stream()
                .sorted(Comparator.comparingInt(PondFeedbackType::getSortOrder)
                        .thenComparing(PondFeedbackType::getId))
                .collect(Collectors.toList());
        return SaResult.data(sortedMocks);
    }

    // 2. 新增反馈类型
    @PostMapping("/create")
    @SaCheckLogin
    public SaResult create(@RequestBody PondFeedbackType type) {
        if (type.getValue() == null || type.getValue().trim().isEmpty()) {
            return SaResult.error("反馈类型标识值不能为空");
        }
        if (type.getLabel() == null || type.getLabel().trim().isEmpty()) {
            return SaResult.error("反馈类型名称不能为空");
        }
        
        type.setValue(type.getValue().trim());
        type.setLabel(type.getLabel().trim());
        if (type.getSortOrder() == null) {
            type.setSortOrder(0);
        }
        
        if (isDbActive()) {
            try {
                // 校验重复 value
                QueryWrapper<PondFeedbackType> check = new QueryWrapper<>();
                check.eq("value", type.getValue());
                if (feedbackTypeMapper.selectCount(check) > 0) {
                    return SaResult.error("该反馈类型标识值已存在");
                }
                
                type.setCreatedAt(LocalDateTime.now());
                type.setUpdatedAt(LocalDateTime.now());
                feedbackTypeMapper.insert(type);
                return SaResult.ok("保存反馈类型成功").setData(type);
            } catch (Exception e) {
                return SaResult.error("数据库写入失败: " + e.getMessage());
            }
        }

        // 校验 mock 中的重复 value
        boolean exists = mockFeedbackTypes.stream().anyMatch(t -> t.getValue().equalsIgnoreCase(type.getValue()));
        if (exists) {
            return SaResult.error("该反馈类型标识值已存在");
        }

        type.setId(idGenerator.incrementAndGet());
        type.setCreatedAt(LocalDateTime.now());
        type.setUpdatedAt(LocalDateTime.now());
        mockFeedbackTypes.add(type);
        return SaResult.ok("保存反馈类型成功 (内存模式)").setData(type);
    }

    // 3. 编辑修改反馈类型
    @PutMapping("/update")
    @SaCheckLogin
    public SaResult update(@RequestBody PondFeedbackType type) {
        if (type.getId() == null) {
            return SaResult.error("主键ID不能为空");
        }
        if (type.getValue() == null || type.getValue().trim().isEmpty()) {
            return SaResult.error("反馈类型标识值不能为空");
        }
        if (type.getLabel() == null || type.getLabel().trim().isEmpty()) {
            return SaResult.error("反馈类型名称不能为空");
        }

        type.setValue(type.getValue().trim());
        type.setLabel(type.getLabel().trim());
        if (type.getSortOrder() == null) {
            type.setSortOrder(0);
        }

        if (isDbActive()) {
            try {
                // 校验非自身重复 value
                QueryWrapper<PondFeedbackType> check = new QueryWrapper<>();
                check.eq("value", type.getValue()).ne("id", type.getId());
                if (feedbackTypeMapper.selectCount(check) > 0) {
                    return SaResult.error("该反馈类型标识值被其它分类占用");
                }

                type.setUpdatedAt(LocalDateTime.now());
                feedbackTypeMapper.updateById(type);
                return SaResult.ok("更新反馈类型成功");
            } catch (Exception e) {
                return SaResult.error("数据库修改失败: " + e.getMessage());
            }
        }

        // 校验 mock 非自身重复 value
        boolean exists = mockFeedbackTypes.stream()
                .anyMatch(t -> t.getValue().equalsIgnoreCase(type.getValue()) && !t.getId().equals(type.getId()));
        if (exists) {
            return SaResult.error("该反馈类型标识值被其它分类占用");
        }

        for (int i = 0; i < mockFeedbackTypes.size(); i++) {
            PondFeedbackType item = mockFeedbackTypes.get(i);
            if (item.getId().equals(type.getId())) {
                type.setCreatedAt(item.getCreatedAt());
                type.setUpdatedAt(LocalDateTime.now());
                mockFeedbackTypes.set(i, type);
                return SaResult.ok("更新反馈类型成功 (内存模式)");
            }
        }
        return SaResult.error("未找到对应ID分类");
    }

    // 4. 删除反馈类型
    @DeleteMapping("/delete/{id}")
    @SaCheckLogin
    public SaResult delete(@PathVariable Long id) {
        if (isDbActive()) {
            try {
                feedbackTypeMapper.deleteById(id);
                return SaResult.ok("删除反馈类型成功");
            } catch (Exception e) {
                return SaResult.error("数据库删除失败: " + e.getMessage());
            }
        }

        boolean removed = mockFeedbackTypes.removeIf(t -> t.getId().equals(id));
        if (removed) {
            return SaResult.ok("删除反馈类型成功 (内存模式)");
        }
        return SaResult.error("未找到对应ID分类");
    }
}
