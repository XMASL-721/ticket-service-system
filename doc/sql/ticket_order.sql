-- ============================================================
-- 票务平台 - 订单库 (ticket_order)
-- ============================================================

CREATE DATABASE IF NOT EXISTS `ticket_order` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `ticket_order`;

-- 订单主表（后续可用 ShardingSphere 按 user_id 分库、按月分表）
CREATE TABLE `ticket_order` (
    `id`              BIGINT         NOT NULL COMMENT '主键ID（雪花算法）',
    `order_no`        VARCHAR(32)    NOT NULL COMMENT '订单编号（全局唯一）',
    `user_id`         BIGINT         NOT NULL COMMENT '用户ID',
    `show_id`         BIGINT         NOT NULL COMMENT '节目ID',
    `session_id`      BIGINT         NOT NULL COMMENT '场次ID',
    `ticket_level_id` BIGINT         NOT NULL COMMENT '票等级ID',
    `quantity`        INT            NOT NULL COMMENT '购买数量',
    `unit_price`      DECIMAL(10,2)  NOT NULL COMMENT '单价',
    `total_amount`    DECIMAL(10,2)  NOT NULL COMMENT '总金额',
    `status`          TINYINT        NOT NULL DEFAULT 0 COMMENT '订单状态（0待支付 1已支付 2已出票 3已取消 4已退款 5超时关闭）',
    `pay_time`        DATETIME       DEFAULT NULL COMMENT '支付时间',
    `expire_time`     DATETIME       NOT NULL COMMENT '订单过期时间（创建后15分钟）',
    `create_time`     DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`     DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`       BIGINT         DEFAULT NULL COMMENT '创建人ID',
    `update_by`       BIGINT         DEFAULT NULL COMMENT '更新人ID',
    `deleted`         TINYINT        NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_user_status` (`user_id`, `status`),
    KEY `idx_expire_time` (`expire_time`),
    KEY `idx_show_id` (`show_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单主表';

-- 订单详情表（绑定表，跟随订单主表分片）
CREATE TABLE `ticket_order_detail` (
    `id`           BIGINT       NOT NULL COMMENT '主键ID',
    `order_id`     BIGINT       NOT NULL COMMENT '订单ID',
    `order_no`     VARCHAR(32)  NOT NULL COMMENT '订单编号',
    `seat_info`    VARCHAR(200) DEFAULT NULL COMMENT '座位信息（如A区3排12号）',
    `ticket_code`  VARCHAR(64)  DEFAULT NULL COMMENT '票码（电子票二维码内容）',
    `status`       TINYINT      NOT NULL DEFAULT 0 COMMENT '状态（0待出票 1已出票 2已检票 3已退票）',
    `create_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `create_by`    BIGINT       DEFAULT NULL,
    `update_by`    BIGINT       DEFAULT NULL,
    `deleted`      TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_order_no` (`order_no`),
    KEY `idx_ticket_code` (`ticket_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单详情表';

-- 支付单表
CREATE TABLE `ticket_pay_order` (
    `id`             BIGINT         NOT NULL COMMENT '主键ID',
    `pay_order_no`   VARCHAR(32)    NOT NULL COMMENT '支付单号',
    `order_no`       VARCHAR(32)    NOT NULL COMMENT '关联订单号',
    `user_id`        BIGINT         NOT NULL COMMENT '用户ID',
    `pay_amount`     DECIMAL(10,2)  NOT NULL COMMENT '支付金额',
    `pay_channel`    VARCHAR(20)    DEFAULT 'MOCK' COMMENT '支付渠道（MOCK/ALIPAY/WECHAT）',
    `pay_status`     TINYINT        NOT NULL DEFAULT 0 COMMENT '支付状态（0待支付 1成功 2失败 3已退款）',
    `pay_time`       DATETIME       DEFAULT NULL COMMENT '支付完成时间',
    `callback_time`  DATETIME       DEFAULT NULL COMMENT '回调接收时间',
    `create_time`    DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`    DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `create_by`      BIGINT         DEFAULT NULL,
    `update_by`      BIGINT         DEFAULT NULL,
    `deleted`        TINYINT        NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_pay_order_no` (`pay_order_no`),
    KEY `idx_order_no` (`order_no`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='支付单表';
