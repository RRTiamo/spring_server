package com.myhouse.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("time_letter")
public class TimeLetter {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String targetDate;
    private String bypassCode;
    private String prompt;
    private String content;
    private String images;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
