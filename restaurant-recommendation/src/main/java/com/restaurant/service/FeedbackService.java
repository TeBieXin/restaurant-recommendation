package com.restaurant.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.restaurant.entity.Feedback;
import com.restaurant.entity.Orders;
import com.restaurant.entity.User;
import com.restaurant.mapper.FeedbackMapper;
import com.restaurant.mapper.OrdersMapper;
import com.restaurant.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FeedbackService {

    private final FeedbackMapper feedbackMapper;
    private final UserMapper userMapper;
    private final OrdersMapper ordersMapper;

    @Transactional
    public void submitFeedback(Long userId, Long orderId, String content, Integer rating) {
        if (orderId == null) {
            throw new RuntimeException("请选择要评价的订单");
        }
        Orders order = ordersMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new RuntimeException("无权评价该订单");
        }
        String st = order.getStatus();
        if ("PENDING".equals(st) || "CANCELLED".equals(st)) {
            throw new RuntimeException("当前订单状态不可评价");
        }

        LambdaQueryWrapper<Feedback> dup = new LambdaQueryWrapper<>();
        dup.eq(Feedback::getUserId, userId).eq(Feedback::getOrderId, orderId);
        if (feedbackMapper.selectCount(dup) > 0) {
            throw new RuntimeException("该订单已提交过评价");
        }

        Feedback feedback = new Feedback();
        feedback.setUserId(userId);
        feedback.setOrderId(orderId);
        feedback.setContent(content);
        feedback.setRating(rating == null ? 5 : rating);
        feedback.setStatus("PENDING");
        feedbackMapper.insert(feedback);
    }

    public IPage<Feedback> getUserFeedbackPage(Long userId, Integer pageNum, Integer pageSize) {
        Page<Feedback> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Feedback> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Feedback::getUserId, userId).orderByDesc(Feedback::getCreateTime);
        IPage<Feedback> result = feedbackMapper.selectPage(page, wrapper);
        fillUsernames(result.getRecords());
        fillOrderNos(result.getRecords());
        return result;
    }

    public IPage<Feedback> getAdminFeedbackPage(Integer pageNum, Integer pageSize, String keyword, String status) {
        Page<Feedback> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Feedback> wrapper = new LambdaQueryWrapper<>();
        if (status != null && !status.isBlank()) {
            wrapper.eq(Feedback::getStatus, status);
        }
        if (keyword != null && !keyword.isBlank()) {
            wrapper.like(Feedback::getContent, keyword);
        }
        wrapper.orderByDesc(Feedback::getCreateTime);
        IPage<Feedback> result = feedbackMapper.selectPage(page, wrapper);
        fillUsernames(result.getRecords());
        fillOrderNos(result.getRecords());
        if (keyword != null && !keyword.isBlank()) {
            List<Feedback> filtered = result.getRecords().stream().filter(item ->
                    (item.getUsername() != null && item.getUsername().contains(keyword))
                            || (item.getContent() != null && item.getContent().contains(keyword))
                            || (item.getOrderNo() != null && item.getOrderNo().contains(keyword))
            ).toList();
            result.setRecords(filtered);
        }
        return result;
    }

    @Transactional
    public void handleFeedback(Long id, String status, String adminReply) {
        Feedback feedback = feedbackMapper.selectById(id);
        if (feedback == null) {
            throw new RuntimeException("反馈不存在");
        }
        feedback.setStatus((status == null || status.isBlank()) ? "PROCESSED" : status);
        feedback.setAdminReply(adminReply);
        feedbackMapper.updateById(feedback);
    }

    private void fillUsernames(List<Feedback> feedbacks) {
        if (feedbacks == null || feedbacks.isEmpty()) {
            return;
        }
        Set<Long> userIds = feedbacks.stream().map(Feedback::getUserId).collect(Collectors.toSet());
        if (userIds.isEmpty()) {
            return;
        }
        LambdaQueryWrapper<User> userWrapper = new LambdaQueryWrapper<>();
        userWrapper.in(User::getId, userIds);
        Map<Long, String> usernameMap = new HashMap<>();
        userMapper.selectList(userWrapper).forEach(u -> usernameMap.put(u.getId(), u.getUsername()));
        feedbacks.forEach(item -> item.setUsername(usernameMap.getOrDefault(item.getUserId(), "未知用户")));
    }

    private void fillOrderNos(List<Feedback> feedbacks) {
        if (feedbacks == null || feedbacks.isEmpty()) {
            return;
        }
        Set<Long> orderIds = feedbacks.stream()
                .map(Feedback::getOrderId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        if (orderIds.isEmpty()) {
            return;
        }
        List<Orders> orders = ordersMapper.selectBatchIds(orderIds);
        Map<Long, String> orderNoMap = orders.stream()
                .collect(Collectors.toMap(Orders::getId, o -> o.getOrderNo() != null ? o.getOrderNo() : ""));
        feedbacks.forEach(f -> {
            if (f.getOrderId() != null) {
                f.setOrderNo(orderNoMap.getOrDefault(f.getOrderId(), ""));
            }
        });
    }
}
