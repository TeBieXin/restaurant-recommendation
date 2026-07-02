package com.restaurant.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.restaurant.entity.*;
import com.restaurant.mapper.*;
import com.restaurant.utils.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.restaurant.dto.OrderStatistics;  // 添加这行

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.restaurant.dto.AdminOrderChartData;
import com.restaurant.dto.DailyOrderPoint;
import com.restaurant.dto.OrderStatusStat;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrdersMapper ordersMapper;
    private final OrderDetailMapper orderDetailMapper;
    private final CartMapper cartMapper;
    private final DishMapper dishMapper;
    private final UserMapper userMapper;
    private final SystemSettingService systemSettingService;

    public IPage<Orders> getOrderPage(Integer pageNum, Integer pageSize, String status) {
        Long userId = UserContext.getUserId();
        Page<Orders> page = new Page<>(pageNum, pageSize);
        IPage<Orders> orderPage = ordersMapper.selectOrderPage(page, userId, status, null);

        // 填充订单详情
        for (Orders order : orderPage.getRecords()) {
            loadOrderDetails(order);
        }

        return orderPage;
    }

    public Orders getOrderById(Long id) {
        Orders order = ordersMapper.selectById(id);
        if (order != null) {
            loadOrderDetails(order);
        }
        return order;
    }

    private void loadOrderDetails(Orders order) {
        LambdaQueryWrapper<OrderDetail> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderDetail::getOrderId, order.getId());
        List<OrderDetail> details = orderDetailMapper.selectList(wrapper);
        order.setOrderDetails(details);
    }

    @Transactional
    public Orders createOrder(String address, String phone, String remark) {
        Long userId = UserContext.getUserId();

        // 获取购物车
        LambdaQueryWrapper<Cart> cartWrapper = new LambdaQueryWrapper<>();
        cartWrapper.eq(Cart::getUserId, userId);
        List<Cart> carts = cartMapper.selectList(cartWrapper);

        if (carts.isEmpty()) {
            throw new RuntimeException("购物车为空");
        }

        systemSettingService.assertOrderWithinOperatingHours();

        // 创建订单
        Orders order = new Orders();
        order.setOrderNo(IdUtil.getSnowflakeNextIdStr());
        order.setUserId(userId);
        order.setAddress(address);
        order.setPhone(phone);
        order.setRemark(remark);
        order.setStatus("PENDING");

        BigDecimal totalAmount = BigDecimal.ZERO;

        // 验证库存并计算总价
        for (Cart cart : carts) {
            Dish dish = dishMapper.selectById(cart.getDishId());
            if (dish == null || dish.getStatus() == 0) {
                throw new RuntimeException("菜品不存在或已下架：" + cart.getDishId());
            }

            if (dish.getStock() < cart.getQuantity()) {
                throw new RuntimeException("菜品库存不足：" + dish.getName());
            }

            BigDecimal amount = dish.getPrice().multiply(new BigDecimal(cart.getQuantity()));
            totalAmount = totalAmount.add(amount);
        }

        order.setTotalAmount(totalAmount);
        LocalDateTime now = LocalDateTime.now();
        order.setCreateTime(now);
        order.setUpdateTime(now);
        ordersMapper.insert(order);

        // 插入订单详情并更新库存和销量
        for (Cart cart : carts) {
            Dish dish = dishMapper.selectById(cart.getDishId());

            OrderDetail detail = new OrderDetail();
            detail.setOrderId(order.getId());
            detail.setDishId(dish.getId());
            detail.setDishName(dish.getName());
            detail.setPrice(dish.getPrice());
            detail.setQuantity(cart.getQuantity());
            detail.setAmount(dish.getPrice().multiply(new BigDecimal(cart.getQuantity())));

            orderDetailMapper.insert(detail);

            // 更新库存和销量
            dish.setStock(dish.getStock() - cart.getQuantity());
            dish.setSales(dish.getSales() + cart.getQuantity());
            dishMapper.updateById(dish);
        }

        // 清空购物车
        cartMapper.delete(cartWrapper);

        return order;
    }

    @Transactional
    public void cancelOrder(Long orderId) {
        Orders order = ordersMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        if (!order.getUserId().equals(UserContext.getUserId())) {
            throw new RuntimeException("无权操作此订单");
        }

        if (!"PENDING".equals(order.getStatus())) {
            throw new RuntimeException("订单状态不允许取消");
        }

        // 恢复库存和销量
        LambdaQueryWrapper<OrderDetail> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderDetail::getOrderId, orderId);
        List<OrderDetail> details = orderDetailMapper.selectList(wrapper);

        for (OrderDetail detail : details) {
            Dish dish = dishMapper.selectById(detail.getDishId());
            if (dish != null) {
                dish.setStock(dish.getStock() + detail.getQuantity());
                dish.setSales(dish.getSales() - detail.getQuantity());
                dishMapper.updateById(dish);
            }
        }

        order.setStatus("CANCELLED");
        ordersMapper.updateById(order);
    }

    public IPage<Orders> getAdminOrderPage(Integer pageNum, Integer pageSize,
                                           String status, String orderNo) {
        Page<Orders> page = new Page<>(pageNum, pageSize);
        IPage<Orders> orderPage = ordersMapper.selectOrderPage(page, null, status, orderNo);

        // 填充订单详情
        for (Orders order : orderPage.getRecords()) {
            loadOrderDetails(order);
        }

        return orderPage;
    }

    @Transactional
    public void updateOrderStatus(Long orderId, String status) {
        Orders order = ordersMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        order.setStatus(status);
        ordersMapper.updateById(order);
    }

    public OrderStatistics getOrderStatistics() {
        OrderStatistics statistics = new OrderStatistics();

        // 总订单数和总金额
        LambdaQueryWrapper<Orders> wrapper = new LambdaQueryWrapper<>();
        wrapper.ne(Orders::getStatus, "CANCELLED");
        List<Orders> allOrders = ordersMapper.selectList(wrapper);

        statistics.setTotalOrders((long) allOrders.size());
        BigDecimal totalAmount = allOrders.stream()
                .map(Orders::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        statistics.setTotalAmount(totalAmount);

        // 今日订单数和今日金额（兼容历史数据 create_time 为空时用 update_time）
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LambdaQueryWrapper<Orders> todayWrapper = new LambdaQueryWrapper<>();
        todayWrapper.ne(Orders::getStatus, "CANCELLED")
                .and(w -> w.apply("(COALESCE(create_time, update_time) >= {0})", todayStart));
        List<Orders> todayOrders = ordersMapper.selectList(todayWrapper);

        statistics.setTodayOrders((long) todayOrders.size());
        BigDecimal todayAmount = todayOrders.stream()
                .map(Orders::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        statistics.setTodayAmount(todayAmount);

        // 待处理订单数
        LambdaQueryWrapper<Orders> pendingWrapper = new LambdaQueryWrapper<>();
        pendingWrapper.eq(Orders::getStatus, "PENDING");
        Long pendingCount = ordersMapper.selectCount(pendingWrapper);
        statistics.setPendingOrders(pendingCount);

        return statistics;
    }

    /**
     * 管理端仪表盘：订单状态分布 + 近 7 日有效订单趋势（排除已取消）
     */
    public AdminOrderChartData getAdminOrderChartData() {
        AdminOrderChartData data = new AdminOrderChartData();
        List<OrderStatusStat> statusList = ordersMapper.selectOrderCountGroupByStatus();
        data.setStatusDistribution(statusList != null ? statusList : List.of());

        List<DailyOrderPoint> raw = ordersMapper.selectDailyOrderCountsLast7Days();
        Map<String, Long> byLabel = (raw == null ? List.<DailyOrderPoint>of() : raw).stream()
                .collect(Collectors.toMap(DailyOrderPoint::getDateLabel, DailyOrderPoint::getOrderCount, Long::sum));

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MM-dd");
        List<DailyOrderPoint> trend = new ArrayList<>(7);
        for (int i = 6; i >= 0; i--) {
            LocalDate d = LocalDate.now().minusDays(i);
            String label = d.format(fmt);
            trend.add(new DailyOrderPoint(label, byLabel.getOrDefault(label, 0L)));
        }
        data.setLast7DaysOrders(trend);
        return data;
    }

    /**
     * 支付订单
     */
    @Transactional
    public void payOrder(Long orderId) {
        Orders order = ordersMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        if (!order.getUserId().equals(UserContext.getUserId())) {
            throw new RuntimeException("无权操作此订单");
        }

        if (!"PENDING".equals(order.getStatus())) {
            throw new RuntimeException("订单状态不允许支付");
        }

        User user = userMapper.selectById(order.getUserId());
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        BigDecimal balance = user.getBalance() == null ? BigDecimal.ZERO : user.getBalance();
        BigDecimal totalAmount = order.getTotalAmount() == null ? BigDecimal.ZERO : order.getTotalAmount();
        if (balance.compareTo(totalAmount) < 0) {
            throw new RuntimeException("余额不足，请先充值");
        }

        user.setBalance(balance.subtract(totalAmount));
        userMapper.updateById(user);

        order.setStatus("PAID");
        ordersMapper.updateById(order);
    }

    /**
     * 确认收货
     */
    @Transactional
    public void confirmOrder(Long orderId) {
        Orders order = ordersMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        if (!order.getUserId().equals(UserContext.getUserId())) {
            throw new RuntimeException("无权操作此订单");
        }

        if (!"DELIVERING".equals(order.getStatus())) {
            throw new RuntimeException("订单状态不允许确认收货");
        }

        order.setStatus("COMPLETED");
        ordersMapper.updateById(order);
    }
}