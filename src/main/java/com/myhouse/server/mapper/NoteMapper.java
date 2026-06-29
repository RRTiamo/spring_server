package com.myhouse.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.myhouse.server.entity.Note;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface NoteMapper extends BaseMapper<Note> {
}
