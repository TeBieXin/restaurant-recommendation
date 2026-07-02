package com.restaurant.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.restaurant.dto.Result;
import com.restaurant.entity.Feedback;
import com.restaurant.service.FeedbackService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/feedback")
@RequiredArgsConstructor
public class AdminFeedbackController {

    private final FeedbackService feedbackService;

    @GetMapping("/page")
    public Result<IPage<Feedback>> page(@RequestParam(defaultValue = "1") Integer pageNum,
                                        @RequestParam(defaultValue = "10") Integer pageSize,
                                        @RequestParam(required = false) String keyword,
                                        @RequestParam(required = false) String status) {
        return Result.success(feedbackService.getAdminFeedbackPage(pageNum, pageSize, keyword, status));
    }

    @PutMapping("/{id}/handle")
    public Result<Void> handle(@PathVariable Long id, @RequestBody Map<String, String> payload) {
        feedbackService.handleFeedback(id, payload.get("status"), payload.get("adminReply"));
        return Result.success();
    }
}
