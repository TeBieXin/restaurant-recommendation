package com.restaurant.dto;

import lombok.Data;
import java.util.List;

@Data
public class AdminOrderChartData {
    private List<OrderStatusStat> statusDistribution;
    private List<DailyOrderPoint> last7DaysOrders;
}
