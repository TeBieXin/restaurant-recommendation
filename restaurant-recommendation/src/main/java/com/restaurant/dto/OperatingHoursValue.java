package com.restaurant.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

/**
 * 运营时间配置，存于 system_setting.setting_key = operating_hours 的 JSON。
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class OperatingHoursValue {

    private String timeName = "默认运营时间";

    private String timeDesc = "初始默认的运营时间";

    /** 可下单开始 HH:mm */
    private String orderStartTime = "07:00";

    /** SAME_DAY | NEXT_DAY — 与结束时间组合，用于跨日说明（展示与扩展用） */
    private String orderEndDay = "SAME_DAY";

    private String orderEndTime = "20:00";

    private String deliveringDay = "NEXT_DAY";

    private String deliveringTime = "06:00";

    private String receiptDay = "NEXT_DAY";

    private String receiptTime = "08:00";

    private Integer deliveryIntervalHours = 6;

    private Boolean partialNoDeliveryEnabled = false;
}
