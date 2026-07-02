package com.myhouse.server.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.util.SaResult;
import com.myhouse.server.entity.Note;
import com.myhouse.server.service.NoteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/notes")
public class NoteController {

    @Autowired
    private NoteService noteService;

    // 1. Get note list (anonymous access allowed, sorted by createTime desc)
    @GetMapping("/list")
    public SaResult list() {
        return noteService.list();
    }

    // 2. Create note
    @PostMapping("/create")
    public SaResult create(@RequestBody Note note) {
        return noteService.create(note);
    }

    // 3. Delete note (restricted to admin with @SaCheckLogin)
    @DeleteMapping("/delete/{id}")
    @SaCheckLogin
    public SaResult delete(@PathVariable Long id) {
        return noteService.delete(id);
    }
}
