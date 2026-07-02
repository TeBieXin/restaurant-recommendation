package com.restaurant.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DailyOrderPoint {
    /** 横轴标签，如 04-11 */
    private String dateLabel;
    private Long orderCount;
}
