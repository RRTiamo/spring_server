package com.myhouse.server.service;

import cn.dev33.satoken.util.SaResult;
import com.myhouse.server.entity.Note;

public interface NoteService {
    SaResult list();
    SaResult create(Note note);
    SaResult delete(Long id);
}
