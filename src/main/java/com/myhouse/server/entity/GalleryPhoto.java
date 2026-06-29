package com.myhouse.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("gallery_photo")
public class GalleryPhoto {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String slug;
    private String title;
    private LocalDateTime date;
    private String camera;
    private String lens;
    private String filmStock;
    private String settings;
    private String location;
    private String src;
    private String description;
    private String type;
    private Double longitude;
    private Double latitude;
    private String footprintType = "photo";
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
