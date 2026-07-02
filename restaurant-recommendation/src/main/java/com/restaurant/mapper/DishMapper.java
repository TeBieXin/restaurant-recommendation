package com.restaurant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.restaurant.dto.DishStatistics;
import com.restaurant.entity.Dish;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface DishMapper extends BaseMapper<Dish> {

    IPage<Dish> selectDishPage(Page<Dish> page,
                               @Param("keyword") String keyword,
                               @Param("categoryId") Long categoryId);

    @Select("SELECT d.id as dishId, d.name as dishName, " +
            "COUNT(od.id) as orderCount, SUM(od.quantity) as totalQuantity " +
            "FROM dish d " +
            "LEFT JOIN order_detail od ON d.id = od.dish_id " +
            "GROUP BY d.id, d.name " +
            "ORDER BY orderCount DESC " +
            "LIMIT 10")
    List<DishStatistics> selectTopDishes();
}