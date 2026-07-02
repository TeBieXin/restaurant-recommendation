package com.restaurant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.restaurant.dto.DailyOrderPoint;
import com.restaurant.dto.OrderStatusStat;
import com.restaurant.entity.Orders;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface OrdersMapper extends BaseMapper<Orders> {

    IPage<Orders> selectOrderPage(Page<Orders> page,
                                  @Param("userId") Long userId,
                                  @Param("status") String status,
                                  @Param("orderNo") String orderNo);

    List<OrderStatusStat> selectOrderCountGroupByStatus();

    List<DailyOrderPoint> selectDailyOrderCountsLast7Days();
}