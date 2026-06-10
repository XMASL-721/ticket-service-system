-- ============================================================
-- 票务平台 - 用户认证库 (ticket_auth)
-- ============================================================

CREATE DATABASE IF NOT EXISTS `ticket_auth` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `ticket_auth`;

-- 用户表
CREATE TABLE `ticket_user` (
    `id`          BIGINT       NOT NULL COMMENT '主键ID（雪花算法）',
    `username`    VARCHAR(50)  NOT NULL COMMENT '用户名',
    `password`    VARCHAR(200) NOT NULL COMMENT '密码（BCrypt加密）',
    `phone`       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    `email`       VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `avatar`      VARCHAR(500) DEFAULT NULL COMMENT '头像URL',
    `real_name`   VARCHAR(50)  DEFAULT NULL COMMENT '真实姓名',
    `id_card`     VARCHAR(100) DEFAULT NULL COMMENT '身份证号（加密存储）',
    `role`        VARCHAR(20)  NOT NULL DEFAULT 'USER' COMMENT '角色（USER/ADMIN）',
    `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态（0=禁用 1=正常）',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`   BIGINT       DEFAULT NULL COMMENT '创建人ID',
    `update_by`   BIGINT       DEFAULT NULL COMMENT '更新人ID',
    `deleted`     TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除（0=未删除 1=已删除）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`, `deleted`),
    UNIQUE KEY `uk_phone` (`phone`, `deleted`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 插入测试用户（密码: 123456）
INSERT INTO `ticket_user` (`id`, `username`, `password`, `phone`, `role`, `status`) VALUES
(1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '13800000001', 'ADMIN', 1),
(2, 'testuser', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '13800000002', 'USER', 1);
