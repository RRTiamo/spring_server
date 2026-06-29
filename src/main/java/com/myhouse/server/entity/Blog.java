package com.myhouse.server.entity;
 
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
 
import java.time.LocalDateTime;
 
@Data
@TableName("blog")
public class Blog {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String slug;
    private String title;
    private String summary;
    private String content;
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private String category;
    private Long categoryId;
    private String mood;
    private String tags;
    private String cover;
    private String author;
    private String visibility;
    private Integer views;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
