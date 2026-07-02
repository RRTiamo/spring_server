package com.myhouse.server.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.util.SaResult;
import com.myhouse.server.entity.TimeLetter;
import com.myhouse.server.service.TimeLetterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/time-letter")
@CrossOrigin
public class TimeLetterController {

    @Autowired
    private TimeLetterService timeLetterService;

    // Get time letter list
    @GetMapping("/list")
    public SaResult list() {
        return timeLetterService.list();
    }

    // Create time letter (requires login)
    @PostMapping("/create")
    @SaCheckLogin
    public SaResult create(@RequestBody TimeLetter letter) {
        return timeLetterService.create(letter);
    }

    // Update time letter (requires login)
    @PutMapping("/update")
    @SaCheckLogin
    public SaResult update(@RequestBody TimeLetter letter) {
        return timeLetterService.update(letter);
    }

    // Delete time letter (requires login)
    @DeleteMapping("/delete/{id}")
    @SaCheckLogin
    public SaResult delete(@PathVariable Long id) {
        return timeLetterService.delete(id);
    }
}
