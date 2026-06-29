package com.myhouse.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("pond_tag")
public class PondTag {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String color;
    private LocalDateTime createdAt;
}
