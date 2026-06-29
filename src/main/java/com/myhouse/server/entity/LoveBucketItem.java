package com.myhouse.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("love_bucket_item")
public class LoveBucketItem {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private Boolean completed;
    private String completedDate;
    private String cover;
    private String thoughts;
    private String category;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
