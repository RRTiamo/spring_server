package com.myhouse.server.service;

import cn.dev33.satoken.util.SaResult;
import com.myhouse.server.entity.TimeLetter;

public interface TimeLetterService {
    SaResult list();
    SaResult create(TimeLetter letter);
    SaResult update(TimeLetter letter);
    SaResult delete(Long id);
}
