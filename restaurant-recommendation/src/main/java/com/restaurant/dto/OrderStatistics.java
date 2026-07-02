package com.restaurant.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class OrderStatistics {
    private Long totalOrders; // 总订单数
    private BigDecimal totalAmount; // 总金额
    private Long todayOrders; // 今日订单数
    private BigDecimal todayAmount; // 今日金额
    private Long pendingOrders; // 待处理订单数
}