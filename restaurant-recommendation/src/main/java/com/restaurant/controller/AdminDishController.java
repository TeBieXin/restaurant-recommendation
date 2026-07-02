package com.restaurant.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.restaurant.dto.DishStatistics;
import com.restaurant.dto.PageRequest;
import com.restaurant.dto.Result;
import com.restaurant.entity.Dish;
import com.restaurant.service.DishService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/dish")
@RequiredArgsConstructor
public class AdminDishController {

    private final DishService dishService;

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

    @PostMapping
    public Result<Void> addDish(@RequestBody Dish dish) {
        try {
            dishService.addDish(dish);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public Result<Void> updateDish(@PathVariable Long id, @RequestBody Dish dish) {
        try {
            dish.setId(id);
            dishService.updateDish(dish);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteDish(@PathVariable Long id) {
        try {
            dishService.deleteDish(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestBody Map<String, Integer> params) {
        try {
            dishService.updateStatus(id, params.get("status"));
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/statistics")
    public Result<List<DishStatistics>> getTopDishes() {
        List<DishStatistics> statistics = dishService.getTopDishes();
        return Result.success(statistics);
    }
}