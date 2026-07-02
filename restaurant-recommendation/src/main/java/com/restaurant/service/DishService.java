package com.restaurant.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.restaurant.dto.DishStatistics;
import com.restaurant.entity.Dish;
import com.restaurant.mapper.DishMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DishService {

    private final DishMapper dishMapper;

    public IPage<Dish> getDishPage(Integer pageNum, Integer pageSize,
                                   String keyword, Long categoryId) {
        Page<Dish> page = new Page<>(pageNum, pageSize);
        return dishMapper.selectDishPage(page, keyword, categoryId);
    }

    public List<Dish> getAvailableDishes(Long categoryId) {
        LambdaQueryWrapper<Dish> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Dish::getStatus, 1);

        if (categoryId != null) {
            wrapper.eq(Dish::getCategoryId, categoryId);
        }

        wrapper.orderByDesc(Dish::getSales);

        return dishMapper.selectList(wrapper);
    }

    public Dish getDishById(Long id) {
        return dishMapper.selectById(id);
    }

    @Transactional
    public void addDish(Dish dish) {
        dishMapper.insert(dish);
    }

    @Transactional
    public void updateDish(Dish dish) {
        dishMapper.updateById(dish);
    }

    @Transactional
    public void deleteDish(Long id) {
        dishMapper.deleteById(id);
    }

    @Transactional
    public void updateStatus(Long id, Integer status) {
        Dish dish = new Dish();
        dish.setId(id);
        dish.setStatus(status);
        dishMapper.updateById(dish);
    }

    public List<DishStatistics> getTopDishes() {
        return dishMapper.selectTopDishes();
    }
}