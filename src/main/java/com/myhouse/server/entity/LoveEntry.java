package com.myhouse.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("love_entry")
public class LoveEntry {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String slug;
    private String title;
    private LocalDateTime date;
    private String location;
    private String mood;
    private String visibility;
    private String cover;
    private String content;
    private Double longitude;
    private Double latitude;
    private String footprintType = "love";
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
