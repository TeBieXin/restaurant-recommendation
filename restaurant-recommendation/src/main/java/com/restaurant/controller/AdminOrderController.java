package com.restaurant.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.restaurant.dto.PageRequest;
import com.restaurant.dto.Result;
import com.restaurant.entity.Orders;
import com.restaurant.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import com.restaurant.dto.AdminOrderChartData;
import com.restaurant.dto.OrderStatistics;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/order")
@RequiredArgsConstructor
public class AdminOrderController {

    private final OrderService orderService;

    @GetMapping("/page")
    public Result<IPage<Orders>> getOrderPage(PageRequest request, String status) {
        IPage<Orders> page = orderService.getAdminOrderPage(
                request.getPageNum(),
                request.getPageSize(),
                status,
                request.getKeyword()
        );
        return Result.success(page);
    }

    @GetMapping("/{id}")
    public Result<Orders> getOrderById(@PathVariable Long id) {
        Orders order = orderService.getOrderById(id);
        return Result.success(order);
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateOrderStatus(@PathVariable Long id,
                                          @RequestBody Map<String, String> params) {
        try {
            orderService.updateOrderStatus(id, params.get("status"));
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    @GetMapping("/statistics")
    public Result<OrderStatistics> getStatistics() {
        OrderStatistics statistics = orderService.getOrderStatistics();
        return Result.success(statistics);
    }

    @GetMapping("/chart-data")
    public Result<AdminOrderChartData> getChartData() {
        return Result.success(orderService.getAdminOrderChartData());
    }
}