package com.itheima.backend.controller;

import com.itheima.backend.common.Result;
import com.itheima.backend.entity.UserReadSetting;
import com.itheima.backend.service.UserReadSettingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/settings")
@CrossOrigin
public class SettingController {

    @Autowired
    private UserReadSettingService service;

    @GetMapping
    public Result<UserReadSetting> get(@RequestAttribute("userId") Long userId) {
        return Result.success(service.get(userId));
    }

    @PostMapping
    public Result<Void> update(@RequestBody UserReadSetting setting,
                               @RequestAttribute("userId") Long userId) {
        service.update(userId, setting);
        return Result.success();
    }
}