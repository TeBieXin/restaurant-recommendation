package com.restaurant.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.restaurant.dto.PageRequest;
import com.restaurant.dto.Result;
import com.restaurant.entity.Orders;
import com.restaurant.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/user/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @GetMapping("/page")
    public Result<IPage<Orders>> getOrderPage(PageRequest request, String status) {
        IPage<Orders> page = orderService.getOrderPage(
                request.getPageNum(),
                request.getPageSize(),
                status
        );
        return Result.success(page);
    }

    @GetMapping("/{id}")
    public Result<Orders> getOrderById(@PathVariable Long id) {
        Orders order = orderService.getOrderById(id);
        return Result.success(order);
    }

    @PostMapping
    public Result<Orders> createOrder(@RequestBody Map<String, String> params) {
        try {
            String address = params.get("address");
            String phone = params.get("phone");
            String remark = params.get("remark");

            Orders order = orderService.createOrder(address, phone, remark);
            return Result.success(order);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/cancel")
    public Result<Void> cancelOrder(@PathVariable Long id) {
        try {
            orderService.cancelOrder(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    @PutMapping("/{id}/pay")
    public Result<Void> payOrder(@PathVariable Long id) {
        try {
            orderService.payOrder(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/confirm")
    public Result<Void> confirmOrder(@PathVariable Long id) {
        try {
            orderService.confirmOrder(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}