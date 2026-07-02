package com.restaurant.controller;

import com.restaurant.dto.Result;
import com.restaurant.entity.SystemSetting;
import com.restaurant.service.SystemSettingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/system-setting")
@RequiredArgsConstructor
public class AdminSystemSettingController {

    private final SystemSettingService systemSettingService;

    @GetMapping("/list")
    public Result<List<SystemSetting>> list() {
        return Result.success(systemSettingService.listSettings());
    }

    @PutMapping("/save")
    public Result<Void> save(@RequestBody SystemSetting payload) {
        systemSettingService.saveSetting(payload);
        return Result.success();
    }
}
