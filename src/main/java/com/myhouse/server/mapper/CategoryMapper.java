package com.myhouse.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.myhouse.server.entity.Category;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CategoryMapper extends BaseMapper<Category> {
}
