package com.restaurant.controller;

import com.restaurant.dto.Result;
import com.restaurant.entity.Cart;
import com.restaurant.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping("/list")
    public Result<List<Cart>> getCartList() {
        List<Cart> list = cartService.getCartList();
        return Result.success(list);
    }

    @PostMapping("/add")
    public Result<Void> addToCart(@RequestBody Map<String, Object> params) {
        try {
            Long dishId = Long.valueOf(params.get("dishId").toString());
            Integer quantity = Integer.valueOf(params.get("quantity").toString());
            cartService.addToCart(dishId, quantity);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public Result<Void> updateQuantity(@PathVariable Long id, @RequestBody Map<String, Integer> params) {
        try {
            cartService.updateCartQuantity(id, params.get("quantity"));
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<Void> removeFromCart(@PathVariable Long id) {
        try {
            cartService.removeFromCart(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/clear")
    public Result<Void> clearCart() {
        try {
            cartService.clearCart();
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}