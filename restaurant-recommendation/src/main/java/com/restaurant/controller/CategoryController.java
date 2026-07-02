package com.restaurant.controller;

import com.restaurant.dto.Result;
import com.restaurant.entity.Category;
import com.restaurant.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/category")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping("/list")
    public Result<List<Category>> getCategoryList() {
        List<Category> list = categoryService.getAllCategories();
        return Result.success(list);
    }
}