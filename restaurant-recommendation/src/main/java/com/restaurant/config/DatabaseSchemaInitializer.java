package com.restaurant.config;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

@Component
@RequiredArgsConstructor
public class DatabaseSchemaInitializer {

    private final JdbcTemplate jdbcTemplate;

    @PostConstruct
    public void init() {
        jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS feedback (
                    id BIGINT PRIMARY KEY AUTO_INCREMENT,
                    user_id BIGINT NOT NULL,
                    content VARCHAR(500) NOT NULL,
                    rating INT DEFAULT 5,
                    status VARCHAR(32) DEFAULT 'PENDING',
                    admin_reply VARCHAR(500),
                    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
                    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
                )
                """);

        Integer feedbackOrderIdCol = jdbcTemplate.queryForObject("""
                SELECT COUNT(1)
                FROM information_schema.COLUMNS
                WHERE TABLE_SCHEMA = DATABASE()
                  AND TABLE_NAME = 'feedback'
                  AND COLUMN_NAME = 'order_id'
                """, Integer.class);
        if (feedbackOrderIdCol == null || feedbackOrderIdCol == 0) {
            jdbcTemplate.execute("ALTER TABLE feedback ADD COLUMN order_id BIGINT NULL");
        }

        jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS system_setting (
                    id BIGINT PRIMARY KEY AUTO_INCREMENT,
                    setting_key VARCHAR(100) NOT NULL UNIQUE,
                    setting_value VARCHAR(500),
                    description VARCHAR(255),
                    status TINYINT DEFAULT 1,
                    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
                    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
                )
                """);

        jdbcTemplate.execute("""
                INSERT INTO system_setting (setting_key, setting_value, description, status)
                VALUES
                ('site_name', '网上订餐系统', '系统名称', 1),
                ('support_phone', '400-800-1234', '客服热线', 1),
                ('feedback_enabled', 'true', '是否启用用户反馈', 1)
                ON DUPLICATE KEY UPDATE setting_key = VALUES(setting_key)
                """);

        Integer ohCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(1) FROM system_setting WHERE setting_key = 'operating_hours'",
                Integer.class);
        if (ohCount == null || ohCount == 0) {
            jdbcTemplate.execute("""
                    INSERT INTO system_setting (setting_key, setting_value, description, status)
                    VALUES ('operating_hours',
                    '{"timeName":"默认运营时间","timeDesc":"初始默认的运营时间","orderStartTime":"07:00","orderEndDay":"SAME_DAY","orderEndTime":"20:00","deliveringDay":"NEXT_DAY","deliveringTime":"06:00","receiptDay":"NEXT_DAY","receiptTime":"08:00","deliveryIntervalHours":6,"partialNoDeliveryEnabled":false}',
                    '运营时间', 1)
                    """);
        }

        Integer balanceColumnCount = jdbcTemplate.queryForObject("""
                SELECT COUNT(1)
                FROM information_schema.COLUMNS
                WHERE TABLE_SCHEMA = DATABASE()
                  AND TABLE_NAME = 'user'
                  AND COLUMN_NAME = 'balance'
                """, Integer.class);
        if (balanceColumnCount == null || balanceColumnCount == 0) {
            jdbcTemplate.execute("""
                    ALTER TABLE user
                    ADD COLUMN balance DECIMAL(10,2) DEFAULT 0.00
                    """);
        }

        jdbcTemplate.execute("""
                UPDATE user SET balance = 0.00 WHERE balance IS NULL
                """);
    }
}
