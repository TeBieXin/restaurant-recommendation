package com.restaurant.controller;

import com.restaurant.dto.Result;
import com.restaurant.entity.User;
import com.restaurant.service.UserService;
import com.restaurant.utils.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/info")
    public Result<User> getUserInfo() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error("未登录");
        }
        return Result.success(userService.getUserById(userId));
    }

    @GetMapping("/wallet")
    public Result<Map<String, Object>> getWalletInfo() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error("未登录");
        }
        User user = userService.getUserById(userId);
        return Result.success(Map.of(
                "userId", user.getId(),
                "username", user.getUsername(),
                "balance", user.getBalance() == null ? BigDecimal.ZERO : user.getBalance()
        ));
    }

    @PostMapping("/wallet/recharge")
    public Result<Map<String, Object>> recharge(@RequestBody Map<String, Object> payload) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error("未登录");
        }
        try {
            BigDecimal amount = new BigDecimal(String.valueOf(payload.get("amount")));
            BigDecimal balance = userService.recharge(userId, amount);
            return Result.success(Map.of("balance", balance));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}