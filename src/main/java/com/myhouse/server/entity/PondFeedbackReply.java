package com.myhouse.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("pond_feedback_reply")
public class PondFeedbackReply {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long feedbackId;
    private Long parentId;
    private String nickname;
    private String avatar;
    private String content;
    private Boolean isAdmin;
    private Boolean isPublic;
    private String ip;
    private String userAgent;
    private Boolean deleted;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
