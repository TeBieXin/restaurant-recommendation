package com.restaurant.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.restaurant.dto.OperatingHoursValue;
import com.restaurant.entity.SystemSetting;
import com.restaurant.mapper.SystemSettingMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SystemSettingService {

    public static final String KEY_OPERATING_HOURS = "operating_hours";

    private static final String DEFAULT_OPERATING_HOURS_JSON =
            "{\"timeName\":\"默认运营时间\",\"timeDesc\":\"初始默认的运营时间\",\"orderStartTime\":\"07:00\",\"orderEndDay\":\"SAME_DAY\",\"orderEndTime\":\"20:00\",\"deliveringDay\":\"NEXT_DAY\",\"deliveringTime\":\"06:00\",\"receiptDay\":\"NEXT_DAY\",\"receiptTime\":\"08:00\",\"deliveryIntervalHours\":6,\"partialNoDeliveryEnabled\":false}";

    private final SystemSettingMapper systemSettingMapper;
    private final ObjectMapper objectMapper;

    public List<SystemSetting> listSettings() {
        LambdaQueryWrapper<SystemSetting> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(SystemSetting::getSettingKey);
        return systemSettingMapper.selectList(wrapper);
    }

    @Transactional
    public void saveSetting(SystemSetting payload) {
        if (payload.getSettingKey() == null || payload.getSettingKey().isBlank()) {
            throw new RuntimeException("配置键不能为空");
        }
        LambdaQueryWrapper<SystemSetting> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SystemSetting::getSettingKey, payload.getSettingKey());
        SystemSetting exists = systemSettingMapper.selectOne(wrapper);
        if (exists == null) {
            if (payload.getStatus() == null) {
                payload.setStatus(1);
            }
            systemSettingMapper.insert(payload);
            return;
        }
        exists.setSettingValue(payload.getSettingValue());
        exists.setDescription(payload.getDescription());
        if (payload.getStatus() != null) {
            exists.setStatus(payload.getStatus());
        }
        systemSettingMapper.updateById(exists);
    }

    public OperatingHoursValue parseOperatingHoursJson(String json) {
        if (json == null || json.isBlank()) {
            return defaultOperatingHoursValue();
        }
        try {
            return objectMapper.readValue(json.trim(), OperatingHoursValue.class);
        } catch (JsonProcessingException e) {
            return defaultOperatingHoursValue();
        }
    }

    public OperatingHoursValue defaultOperatingHoursValue() {
        return parseOperatingHoursJson(DEFAULT_OPERATING_HOURS_JSON);
    }

    /**
     * 运营时间规则启用且当前不在可下单时段时抛出异常（仅校验「用户下单时间限制」）。
     */
    public void assertOrderWithinOperatingHours() {
        LambdaQueryWrapper<SystemSetting> w = new LambdaQueryWrapper<>();
        w.eq(SystemSetting::getSettingKey, KEY_OPERATING_HOURS);
        SystemSetting row = systemSettingMapper.selectOne(w);
        if (row == null || row.getStatus() == null || row.getStatus() == 0) {
            return;
        }
        OperatingHoursValue v = parseOperatingHoursJson(row.getSettingValue());
        LocalTime start = LocalTime.parse(v.getOrderStartTime());
        LocalTime end = LocalTime.parse(v.getOrderEndTime());
        LocalTime now = LocalTime.now();
        // 按分钟比较，结束时间分钟内可下单
        LocalTime nowMin = LocalTime.of(now.getHour(), now.getMinute());
        LocalTime startMin = LocalTime.of(start.getHour(), start.getMinute());
        LocalTime endMin = LocalTime.of(end.getHour(), end.getMinute());

        boolean ok;
        if (startMin.compareTo(endMin) <= 0) {
            ok = !nowMin.isBefore(startMin) && !nowMin.isAfter(endMin);
        } else {
            // 跨日：如 22:00 - 次日 06:00
            ok = !nowMin.isBefore(startMin) || !nowMin.isAfter(endMin);
        }
        if (!ok) {
            throw new RuntimeException(String.format(
                    "当前不在可下单时间（每日 %s - %s），请稍后再试",
                    v.getOrderStartTime(), v.getOrderEndTime()));
        }
    }
}
