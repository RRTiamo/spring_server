package com.myhouse.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("love_time_capsule")
public class LoveTimeCapsule {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String sender;
    private String receiver;
    private String writeDate;
    private String openDate;
    private String content;
    private String bypassCode;
    private String prompt;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
