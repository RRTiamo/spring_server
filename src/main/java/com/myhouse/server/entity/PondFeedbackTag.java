package com.myhouse.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("pond_feedback_tag")
public class PondFeedbackTag {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long feedbackId;
    private Long tagId;
}
