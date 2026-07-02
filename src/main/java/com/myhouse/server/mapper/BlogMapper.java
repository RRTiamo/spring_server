package com.myhouse.server.mapper;
 
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.myhouse.server.entity.Blog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
 
@Mapper
public interface BlogMapper extends BaseMapper<Blog> {
    Blog selectBySlugCustom(@Param("slug") String slug);
}
