package com.restaurant.dto;

import com.restaurant.entity.Dish;
import lombok.Data;

@Data
public class DishRecommendation {
    private Dish dish;
    private Double score; // 推荐分数
    private String reason; // 推荐原因
}