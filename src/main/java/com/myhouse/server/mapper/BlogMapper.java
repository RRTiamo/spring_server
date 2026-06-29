package com.myhouse.server.mapper;
 
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.myhouse.server.entity.Blog;
import org.apache.ibatis.annotations.Mapper;
 
@Mapper
public interface BlogMapper extends BaseMapper<Blog> {
}
