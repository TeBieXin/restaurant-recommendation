package com.restaurant.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.restaurant.dto.DishRecommendation;
import com.restaurant.dto.PageRequest;
import com.restaurant.dto.Result;
import com.restaurant.entity.Dish;
import com.restaurant.service.DishService;
import com.restaurant.service.RecommendationService;
import com.restaurant.utils.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dish")
@RequiredArgsConstructor
public class DishController {

    private final DishService dishService;
    private final RecommendationService recommendationService;

    @GetMapping("/page")
    public Result<IPage<Dish>> getDishPage(PageRequest request, Long categoryId) {
        IPage<Dish> page = dishService.getDishPage(
                request.getPageNum(),
                request.getPageSize(),
                request.getKeyword(),
                categoryId
        );
        return Result.success(page);
    }

    @GetMapping("/{id}")
    public Result<Dish> getDishById(@PathVariable Long id) {
        Dish dish = dishService.getDishById(id);
        // 记录浏览
        recommendationService.recordBrowse(id);
        return Result.success(dish);
    }

    @GetMapping("/recommend")
    public Result<List<DishRecommendation>> getRecommendations() {
        Long userId = UserContext.getUserId();
        List<DishRecommendation> recommendations =
                recommendationService.getRecommendations(userId, 12);
        return Result.success(recommendations);
    }
}