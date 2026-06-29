package com.myhouse.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName("pond_feedback")
public class PondFeedback {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String nickname;
    private String avatar;
    private String email;
    private String website;
    private String content;
    private String source;
    private String category;
    private String status;
    
    private Boolean isPublic;
    private Boolean isPinned;
    private Boolean isFeatured;
    private Boolean isAnonymous;
    
    private Integer likeCount;
    private Integer replyCount;
    private Integer viewCount;
    
    private Boolean adopted;
    private String adoptedNote;
    private LocalDateTime adoptedAt;
    
    private String ip;
    private String userAgent;
    private Integer sortOrder;
    private Boolean deleted;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // 非数据库映射字段，用于关联返回标签与回复列表
    @TableField(exist = false)
    private List<PondTag> tags;

    @TableField(exist = false)
    private List<PondFeedbackReply> replies;
}
