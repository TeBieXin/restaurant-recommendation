package com.restaurant.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.restaurant.dto.Result;
import com.restaurant.entity.User;
import com.restaurant.service.AdminUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/user")
@RequiredArgsConstructor
public class AdminUserController {

    private final AdminUserService adminUserService;

    @GetMapping("/page")
    public Result<IPage<User>> getUserPage(@RequestParam(defaultValue = "1") Integer pageNum,
                                           @RequestParam(defaultValue = "10") Integer pageSize,
                                           @RequestParam(required = false) String keyword,
                                           @RequestParam(required = false) Integer status,
                                           @RequestParam(required = false) String role) {
        return Result.success(adminUserService.getUserPage(pageNum, pageSize, keyword, status, role));
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateUserStatus(@PathVariable Long id, @RequestBody Map<String, Integer> payload) {
        adminUserService.updateUserStatus(id, payload.get("status"));
        return Result.success();
    }

    @PutMapping("/{id}/reset-password")
    public Result<Void> resetPassword(@PathVariable Long id, @RequestBody(required = false) Map<String, String> payload) {
        String newPassword = payload == null ? null : payload.get("newPassword");
        adminUserService.resetPassword(id, newPassword);
        return Result.success();
    }
}
