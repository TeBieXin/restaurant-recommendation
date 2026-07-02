package com.restaurant.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.restaurant.entity.Cart;
import com.restaurant.entity.Dish;
import com.restaurant.mapper.CartMapper;
import com.restaurant.mapper.DishMapper;
import com.restaurant.utils.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartMapper cartMapper;
    private final DishMapper dishMapper;

    public List<Cart> getCartList() {
        Long userId = UserContext.getUserId();
        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, userId)
                .orderByDesc(Cart::getCreateTime);

        List<Cart> carts = cartMapper.selectList(wrapper);

        // 填充菜品信息
        for (Cart cart : carts) {
            Dish dish = dishMapper.selectById(cart.getDishId());
            cart.setDish(dish);
        }

        return carts;
    }

    @Transactional
    public void addToCart(Long dishId, Integer quantity) {
        Long userId = UserContext.getUserId();

        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, userId)
                .eq(Cart::getDishId, dishId);

        Cart cart = cartMapper.selectOne(wrapper);

        if (cart != null) {
            cart.setQuantity(cart.getQuantity() + quantity);
            cartMapper.updateById(cart);
        } else {
            cart = new Cart();
            cart.setUserId(userId);
            cart.setDishId(dishId);
            cart.setQuantity(quantity);
            cartMapper.insert(cart);
        }
    }

    @Transactional
    public void updateCartQuantity(Long cartId, Integer quantity) {
        Cart cart = cartMapper.selectById(cartId);
        if (cart == null || !cart.getUserId().equals(UserContext.getUserId())) {
            throw new RuntimeException("购物车项不存在");
        }

        if (quantity <= 0) {
            cartMapper.deleteById(cartId);
        } else {
            cart.setQuantity(quantity);
            cartMapper.updateById(cart);
        }
    }

    @Transactional
    public void removeFromCart(Long cartId) {
        Cart cart = cartMapper.selectById(cartId);
        if (cart == null || !cart.getUserId().equals(UserContext.getUserId())) {
            throw new RuntimeException("购物车项不存在");
        }

        cartMapper.deleteById(cartId);
    }

    @Transactional
    public void clearCart() {
        Long userId = UserContext.getUserId();
        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, userId);
        cartMapper.delete(wrapper);
    }
}