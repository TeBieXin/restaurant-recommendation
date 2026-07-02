package com.restaurant.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.restaurant.dto.Result;
import com.restaurant.entity.Feedback;
import com.restaurant.service.FeedbackService;
import com.restaurant.utils.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/user/feedback")
@RequiredArgsConstructor
public class UserFeedbackController {

    private final FeedbackService feedbackService;

    @PostMapping
    public Result<Void> submit(@RequestBody Map<String, Object> payload) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error("未登录");
        }
        String content = payload.get("content") == null ? null : String.valueOf(payload.get("content"));
        Integer rating = null;
        if (payload.get("rating") != null) {
            try {
                rating = Integer.parseInt(String.valueOf(payload.get("rating")));
            } catch (NumberFormatException ignored) {
                rating = null;
            }
        }
        Long orderId = null;
        if (payload.get("orderId") != null) {
            Object oid = payload.get("orderId");
            if (oid instanceof Number n) {
                orderId = n.longValue();
            } else {
                try {
                    orderId = Long.parseLong(String.valueOf(oid));
                } catch (NumberFormatException ignored) {
                    orderId = null;
                }
            }
        }
        if (content == null || content.isBlank()) {
            return Result.error("反馈内容不能为空");
        }
        try {
            feedbackService.submitFeedback(userId, orderId, content, rating);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/page")
    public Result<IPage<Feedback>> page(@RequestParam(defaultValue = "1") Integer pageNum,
                                        @RequestParam(defaultValue = "10") Integer pageSize) {
        Long userId = UserContext.getUserId();
        return Result.success(feedbackService.getUserFeedbackPage(userId, pageNum, pageSize));
    }
}
