package com.restaurant.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.restaurant.dto.DishRecommendation;
import com.restaurant.entity.*;
import com.restaurant.mapper.*;
import com.restaurant.utils.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RecommendationService {

    /** 协同结果之外，最多用语义热销补几条（避免把整本菜单都塞进推荐） */
    private static final int MAX_HOT_SUPPLEMENT = 4;
    /** 无订单历史时只返回这么多道热门菜 */
    private static final int COLD_START_HOT_CAP = 8;

    private final OrdersMapper ordersMapper;
    private final OrderDetailMapper orderDetailMapper;
    private final DishMapper dishMapper;
    private final UserBrowseMapper userBrowseMapper;

    /**
     * 基于协同过滤的菜品推荐
     */
    public List<DishRecommendation> getRecommendations(Long userId, Integer limit) {
        // 1. 获取用户的历史订单偏好
        Map<Long, Integer> userPreferences = getUserPreferences(userId);

        if (userPreferences.isEmpty()) {
            // 如果用户没有订单历史，只返回少量热门菜（不铺满全菜单）
            return getHotDishes(Math.min(limit, COLD_START_HOT_CAP));
        }

        // 2. 获取相似用户
        List<Long> similarUsers = findSimilarUsers(userId, userPreferences);

        // 3. 获取相似用户喜欢但当前用户未购买的菜品
        Map<Long, Double> recommendations = new HashMap<>();

        for (Long similarUserId : similarUsers) {
            Map<Long, Integer> similarUserPrefs = getUserPreferences(similarUserId);

            for (Map.Entry<Long, Integer> entry : similarUserPrefs.entrySet()) {
                Long dishId = entry.getKey();
                Integer count = entry.getValue();

                // 如果用户没有购买过这道菜
                if (!userPreferences.containsKey(dishId)) {
                    recommendations.put(dishId,
                            recommendations.getOrDefault(dishId, 0.0) + count);
                }
            }
        }

        // 4. 基于用户口味偏好调整推荐分数
        adjustScoreByTastePreference(userId, recommendations, userPreferences);

        // 5. 协同过滤结果：多取一些再过滤下架菜，避免 limit 后有效条数不足
        List<DishRecommendation> cfList = recommendations.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(Math.max(limit * 3, limit))
                .map(entry -> toRecommendation(entry.getKey(), entry.getValue(), userPreferences))
                .filter(Objects::nonNull)
                .limit(limit)
                .collect(Collectors.toList());

        // 6. 仅在协同结果较少时，少量用语义热销补足（有上限，且不推整本菜单）
        return supplementWithHotDishes(cfList, userPreferences, limit);
    }

    private DishRecommendation toRecommendation(Long dishId, double score, Map<Long, Integer> userPreferences) {
        Dish dish = dishMapper.selectById(dishId);
        if (dish == null || dish.getStatus() != 1) {
            return null;
        }
        DishRecommendation rec = new DishRecommendation();
        rec.setDish(dish);
        rec.setScore(score);
        rec.setReason(generateReason(dish, userPreferences));
        return rec;
    }

    /**
     * 在协同结果基础上，最多再补 {@link #MAX_HOT_SUPPLEMENT} 道「用户未点过」的热销，总条数不超过 limit。
     */
    private List<DishRecommendation> supplementWithHotDishes(List<DishRecommendation> current,
                                                             Map<Long, Integer> userPreferences,
                                                             int limit) {
        int targetSize = Math.min(limit, current.size() + MAX_HOT_SUPPLEMENT);
        List<DishRecommendation> out = new ArrayList<>(current);
        if (out.size() >= targetSize) {
            return truncateRecommendations(out, limit);
        }

        Set<Long> used = out.stream()
                .map(r -> r.getDish().getId())
                .collect(Collectors.toSet());

        List<Dish> hotPool = dishMapper.selectList(
                new LambdaQueryWrapper<Dish>()
                        .eq(Dish::getStatus, 1)
                        .orderByDesc(Dish::getSales)
                        .last("LIMIT 40"));

        for (Dish dish : hotPool) {
            if (out.size() >= targetSize) {
                break;
            }
            if (used.contains(dish.getId()) || userPreferences.containsKey(dish.getId())) {
                continue;
            }
            DishRecommendation rec = new DishRecommendation();
            rec.setDish(dish);
            rec.setScore((double) dish.getSales() * 0.01);
            rec.setReason("热销 · 您还没尝过");
            out.add(rec);
            used.add(dish.getId());
        }

        return truncateRecommendations(out, limit);
    }

    private List<DishRecommendation> truncateRecommendations(List<DishRecommendation> list, int limit) {
        if (list.size() <= limit) {
            return list;
        }
        return new ArrayList<>(list.subList(0, limit));
    }

    /**
     * 获取用户的菜品偏好（购买次数）
     */
    private Map<Long, Integer> getUserPreferences(Long userId) {
        LambdaQueryWrapper<Orders> orderWrapper = new LambdaQueryWrapper<>();
        // PENDING 一并计入：许多环境下用户下单后未点「支付」也会长期停留在待处理，否则偏好向量为空、协同过滤失效
        orderWrapper.eq(Orders::getUserId, userId)
                .in(Orders::getStatus, Arrays.asList("PENDING", "PAID", "DELIVERING", "COMPLETED"));
        List<Orders> orders = ordersMapper.selectList(orderWrapper);

        Map<Long, Integer> preferences = new HashMap<>();

        for (Orders order : orders) {
            LambdaQueryWrapper<OrderDetail> detailWrapper = new LambdaQueryWrapper<>();
            detailWrapper.eq(OrderDetail::getOrderId, order.getId());
            List<OrderDetail> details = orderDetailMapper.selectList(detailWrapper);

            for (OrderDetail detail : details) {
                preferences.put(detail.getDishId(),
                        preferences.getOrDefault(detail.getDishId(), 0) + detail.getQuantity());
            }
        }

        return preferences;
    }

    /**
     * 查找相似用户
     */
    private List<Long> findSimilarUsers(Long userId, Map<Long, Integer> userPreferences) {
        // 获取所有已下单的用户
        LambdaQueryWrapper<Orders> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(Orders::getUserId)
                .ne(Orders::getUserId, userId)
                .in(Orders::getStatus, Arrays.asList("PENDING", "PAID", "DELIVERING", "COMPLETED"))
                .groupBy(Orders::getUserId);

        List<Orders> userOrders = ordersMapper.selectList(wrapper);
        Map<Long, Double> similarities = new HashMap<>();

        for (Orders order : userOrders) {
            Long otherUserId = order.getUserId();
            if (otherUserId.equals(userId)) {
                continue;
            }

            Map<Long, Integer> otherPreferences = getUserPreferences(otherUserId);

            // 计算余弦相似度
            double similarity = calculateCosineSimilarity(userPreferences, otherPreferences);
            if (similarity > 0) {
                similarities.put(otherUserId, similarity);
            }
        }

        // 返回前5个最相似的用户
        return similarities.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(5)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    /**
     * 计算余弦相似度
     */
    private double calculateCosineSimilarity(Map<Long, Integer> prefs1,
                                             Map<Long, Integer> prefs2) {
        Set<Long> commonDishes = new HashSet<>(prefs1.keySet());
        commonDishes.retainAll(prefs2.keySet());

        if (commonDishes.isEmpty()) {
            return 0.0;
        }

        double dotProduct = 0.0;
        double norm1 = 0.0;
        double norm2 = 0.0;

        for (Long dishId : commonDishes) {
            dotProduct += prefs1.get(dishId) * prefs2.get(dishId);
        }

        for (Integer count : prefs1.values()) {
            norm1 += count * count;
        }

        for (Integer count : prefs2.values()) {
            norm2 += count * count;
        }

        if (norm1 == 0 || norm2 == 0) {
            return 0.0;
        }

        return dotProduct / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }

    /**
     * 基于用户口味偏好调整推荐分数
     */
    private void adjustScoreByTastePreference(Long userId,
                                              Map<Long, Double> recommendations,
                                              Map<Long, Integer> userPreferences) {
        // 分析用户喜欢的口味标签
        Map<String, Integer> tastePreferences = new HashMap<>();

        for (Long dishId : userPreferences.keySet()) {
            Dish dish = dishMapper.selectById(dishId);
            if (dish != null && dish.getTasteTags() != null) {
                String[] tags = dish.getTasteTags().split(",");
                for (String tag : tags) {
                    tag = tag.trim();
                    tastePreferences.put(tag,
                            tastePreferences.getOrDefault(tag, 0) + userPreferences.get(dishId));
                }
            }
        }

        // 根据口味偏好调整推荐分数
        for (Long dishId : recommendations.keySet()) {
            Dish dish = dishMapper.selectById(dishId);
            if (dish != null && dish.getTasteTags() != null) {
                String[] tags = dish.getTasteTags().split(",");
                double bonus = 0.0;

                for (String tag : tags) {
                    tag = tag.trim();
                    bonus += tastePreferences.getOrDefault(tag, 0) * 0.15;
                }

                recommendations.put(dishId, recommendations.get(dishId) + bonus);
            }
        }
    }

    /**
     * 生成推荐原因
     */
    private String generateReason(Dish dish, Map<Long, Integer> userPreferences) {
        List<String> reasons = new ArrayList<>();

        // 基于销量
        if (dish.getSales() > 200) {
            reasons.add("超人气菜品");
        } else if (dish.getSales() > 100) {
            reasons.add("热门推荐");
        }

        // 基于口味
        if (dish.getTasteTags() != null && !dish.getTasteTags().isEmpty()) {
            String[] tags = dish.getTasteTags().split(",");
            if (tags.length > 0) {
                reasons.add("您可能喜欢" + tags[0].trim() + "口味");
            }
        }

        // 基于同类菜品
        if (!userPreferences.isEmpty()) {
            reasons.add("猜您喜欢");
        }

        if (reasons.isEmpty()) {
            return "为您推荐";
        }

        return String.join(" · ", reasons);
    }

    /**
     * 获取热门菜品（新用户推荐）
     */
    private List<DishRecommendation> getHotDishes(Integer limit) {
        LambdaQueryWrapper<Dish> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Dish::getStatus, 1)
                .orderByDesc(Dish::getSales)
                .last("LIMIT " + limit);

        List<Dish> dishes = dishMapper.selectList(wrapper);

        return dishes.stream().map(dish -> {
            DishRecommendation rec = new DishRecommendation();
            rec.setDish(dish);
            rec.setScore((double) dish.getSales());
            rec.setReason("热门推荐");
            return rec;
        }).collect(Collectors.toList());
    }

    /**
     * 记录用户浏览
     */
    @Transactional
    public void recordBrowse(Long dishId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return;
        }

        UserBrowse browse = new UserBrowse();
        browse.setUserId(userId);
        browse.setDishId(dishId);
        userBrowseMapper.insert(browse);
    }
}