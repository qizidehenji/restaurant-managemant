ALTER TABLE order_info
    MODIFY COLUMN order_status VARCHAR(20) NULL DEFAULT '0';

ALTER TABLE order_info
    ADD COLUMN IF NOT EXISTS order_remark VARCHAR(500) NULL AFTER create_time,
    ADD COLUMN IF NOT EXISTS remind_count INT NOT NULL DEFAULT 0 AFTER order_remark,
    ADD COLUMN IF NOT EXISTS last_remind_time DATETIME NULL AFTER remind_count,
    ADD COLUMN IF NOT EXISTS last_remind_by VARCHAR(32) NULL AFTER last_remind_time;

CREATE TABLE IF NOT EXISTS restaurant_business_status (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    manual_mode VARCHAR(32) NOT NULL DEFAULT 'AUTO',
    business_date DATE NULL,
    delay_until DATETIME NULL,
    updated_by BIGINT NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

INSERT INTO restaurant_business_status (manual_mode, business_date, delay_until, updated_by)
SELECT 'AUTO', NULL, NULL, NULL
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM restaurant_business_status
);
