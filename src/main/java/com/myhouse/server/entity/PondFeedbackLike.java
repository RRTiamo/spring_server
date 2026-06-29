package com.myhouse.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("pond_feedback_like")
public class PondFeedbackLike {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long feedbackId;
    private String ip;
    private String userAgent;
    private LocalDateTime createdAt;
}
