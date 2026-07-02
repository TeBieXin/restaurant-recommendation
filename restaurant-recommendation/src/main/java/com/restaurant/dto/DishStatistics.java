package com.restaurant.dto;

import lombok.Data;

@Data
public class DishStatistics {
    private Long dishId;
    private String dishName;
    private Integer orderCount; // 被订购次数
    private Integer totalQuantity; // 总销量
}