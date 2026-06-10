-- ============================================================
-- 票务平台 - 购票库 (ticket_purchase)
-- ============================================================

CREATE DATABASE IF NOT EXISTS `ticket_purchase` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `ticket_purchase`;

-- 库存表（核心高并发表）
-- 注意：扣减走 Redis Lua 脚本，DB仅做最终一致性兜底
CREATE TABLE `ticket_stock` (
    `id`               BIGINT   NOT NULL COMMENT '主键ID',
    `show_id`          BIGINT   NOT NULL COMMENT '节目ID',
    `session_id`       BIGINT   NOT NULL COMMENT '场次ID',
    `ticket_level_id`  BIGINT   NOT NULL COMMENT '票等级ID',
    `total_stock`      INT      NOT NULL COMMENT '总库存',
    `remaining_stock`  INT      NOT NULL COMMENT '剩余库存',
    `locked_stock`     INT      NOT NULL DEFAULT 0 COMMENT '锁定库存（已下单未支付）',
    `version`          INT      NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
    `create_time`      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `create_by`        BIGINT   DEFAULT NULL,
    `update_by`        BIGINT   DEFAULT NULL,
    `deleted`          TINYINT  NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_show_session_level` (`show_id`, `session_id`, `ticket_level_id`, `deleted`),
    KEY `idx_show_id` (`show_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='库存表';

-- 本地消息表（数据一致性保障 - 四层补偿机制核心）
-- 购票时先写此表，再异步发Kafka，保证消息不丢失
CREATE TABLE `purchase_message` (
    `id`               BIGINT       NOT NULL COMMENT '主键ID',
    `order_no`         VARCHAR(32)  NOT NULL COMMENT '关联订单号',
    `show_id`          BIGINT       NOT NULL COMMENT '节目ID',
    `session_id`       BIGINT       NOT NULL COMMENT '场次ID',
    `ticket_level_id`  BIGINT       NOT NULL COMMENT '票等级ID',
    `user_id`          BIGINT       NOT NULL COMMENT '用户ID',
    `quantity`         INT          NOT NULL COMMENT '购买数量',
    `msg_status`       VARCHAR(20)  NOT NULL DEFAULT 'PENDING' COMMENT '消息状态（PENDING/SUCCESS/FAILED）',
    `retry_count`      INT          NOT NULL DEFAULT 0 COMMENT '已重试次数',
    `max_retry`        INT          NOT NULL DEFAULT 5 COMMENT '最大重试次数',
    `next_retry_time`  DATETIME     NOT NULL COMMENT '下次重试时间（指数退避）',
    `create_time`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `create_by`        BIGINT       DEFAULT NULL,
    `update_by`        BIGINT       DEFAULT NULL,
    `deleted`          TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_status_retry` (`msg_status`, `next_retry_time`, `retry_count`),
    KEY `idx_order_no` (`order_no`),
    KEY `idx_show_level` (`show_id`, `ticket_level_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='购票本地消息表（数据一致性兜底）';

-- 测试库存数据
INSERT INTO `ticket_stock` (`id`, `show_id`, `session_id`, `ticket_level_id`, `total_stock`, `remaining_stock`, `locked_stock`, `version`) VALUES
(1,  1, 1, 1,  200,  200, 0, 0),   -- VIP内场 200张
(2,  1, 1, 2,  500,  500, 0, 0),   -- A区 500张
(3,  1, 1, 3,  1000, 1000, 0, 0),  -- B区 1000张
(4,  1, 1, 4,  2000, 2000, 0, 0),  -- C区 2000张
(5,  2, 3, 5,  100,  100, 0, 0),   -- 话剧甲等
(6,  2, 3, 6,  200,  200, 0, 0),   -- 话剧乙等
(7,  2, 3, 7,  300,  300, 0, 0),   -- 话剧丙等
(8,  3, 4, 8,  150,  150, 0, 0),   -- 音乐会VIP
(9,  3, 4, 9,  500,  500, 0, 0);   -- 音乐会普通
