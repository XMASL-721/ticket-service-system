-- ============================================================
-- 票务平台 - 内容库 (ticket_content)
-- ============================================================

CREATE DATABASE IF NOT EXISTS `ticket_content` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `ticket_content`;

-- 分类表
CREATE TABLE `ticket_category` (
    `id`          BIGINT       NOT NULL COMMENT '主键ID',
    `name`        VARCHAR(50)  NOT NULL COMMENT '分类名称',
    `icon`        VARCHAR(500) DEFAULT NULL COMMENT '图标URL',
    `sort_order`  INT          NOT NULL DEFAULT 0 COMMENT '排序值（越小越靠前）',
    `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态（0=禁用 1=启用）',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `create_by`   BIGINT       DEFAULT NULL,
    `update_by`   BIGINT       DEFAULT NULL,
    `deleted`     TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_sort` (`sort_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='分类表';

-- 节目/演出表
CREATE TABLE `ticket_show` (
    `id`           BIGINT        NOT NULL COMMENT '主键ID',
    `title`        VARCHAR(200)  NOT NULL COMMENT '节目标题',
    `category_id`  BIGINT        NOT NULL COMMENT '分类ID',
    `cover_image`  VARCHAR(500)  DEFAULT NULL COMMENT '封面图URL',
    `description`  TEXT          DEFAULT NULL COMMENT '节目描述',
    `venue_name`   VARCHAR(200)  DEFAULT NULL COMMENT '场馆名称',
    `address`      VARCHAR(500)  DEFAULT NULL COMMENT '详细地址',
    `city`         VARCHAR(50)   DEFAULT NULL COMMENT '城市',
    `start_time`   DATETIME      DEFAULT NULL COMMENT '演出开始时间',
    `end_time`     DATETIME      DEFAULT NULL COMMENT '演出结束时间',
    `status`       TINYINT       NOT NULL DEFAULT 1 COMMENT '状态（0=下架 1=上架 2=售罄）',
    `create_time`  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `create_by`    BIGINT        DEFAULT NULL,
    `update_by`    BIGINT        DEFAULT NULL,
    `deleted`      TINYINT       NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_category` (`category_id`),
    KEY `idx_city` (`city`),
    KEY `idx_status` (`status`),
    KEY `idx_start_time` (`start_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='节目/演出表';

-- 场次表
CREATE TABLE `ticket_show_session` (
    `id`           BIGINT       NOT NULL COMMENT '主键ID',
    `show_id`      BIGINT       NOT NULL COMMENT '节目ID',
    `session_name` VARCHAR(100) NOT NULL COMMENT '场次名称（如：2026-06-15 19:30场）',
    `start_time`   DATETIME     NOT NULL COMMENT '场次开始时间',
    `end_time`     DATETIME     DEFAULT NULL COMMENT '场次结束时间',
    `status`       TINYINT      NOT NULL DEFAULT 1 COMMENT '状态（0=取消 1=正常 2=已结束）',
    `create_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `create_by`    BIGINT       DEFAULT NULL,
    `update_by`    BIGINT       DEFAULT NULL,
    `deleted`      TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_show_id` (`show_id`),
    KEY `idx_start_time` (`start_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='场次表';

-- 票等级表
CREATE TABLE `ticket_level` (
    `id`            BIGINT         NOT NULL COMMENT '主键ID',
    `show_id`       BIGINT         NOT NULL COMMENT '节目ID',
    `session_id`    BIGINT         NOT NULL COMMENT '场次ID',
    `level_name`    VARCHAR(50)    NOT NULL COMMENT '票等级名称（如：VIP、A区、B区）',
    `price`         DECIMAL(10,2)  NOT NULL COMMENT '票价',
    `color`         VARCHAR(20)    DEFAULT '#409eff' COMMENT '展示颜色',
    `description`   VARCHAR(500)   DEFAULT NULL COMMENT '等级说明',
    `status`        TINYINT        NOT NULL DEFAULT 1 COMMENT '状态（0=禁用 1=启用）',
    `create_time`   DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`   DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `create_by`     BIGINT         DEFAULT NULL,
    `update_by`     BIGINT         DEFAULT NULL,
    `deleted`       TINYINT        NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_show_session` (`show_id`, `session_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='票等级表';

-- 测试数据
INSERT INTO `ticket_category` (`id`, `name`, `sort_order`, `status`) VALUES
(1, '演唱会', 1, 1), (2, '话剧歌剧', 2, 1), (3, '音乐会', 3, 1),
(4, '体育赛事', 4, 1), (5, '儿童亲子', 5, 1), (6, '展览', 6, 1);

INSERT INTO `ticket_show` (`id`, `title`, `category_id`, `cover_image`, `description`, `venue_name`, `address`, `city`, `start_time`, `end_time`, `status`) VALUES
(1, '2026周杰伦嘉年华世界巡回演唱会-北京站', 1, NULL, '周杰伦2026嘉年华世界巡回演唱会北京站震撼来袭！', '国家体育场（鸟巢）', '北京市朝阳区国家体育场南路1号', '北京', '2026-07-15 19:30:00', '2026-07-15 22:00:00', 1),
(2, '话剧《雷雨》经典复排', 2, NULL, '曹禺经典话剧《雷雨》全新演绎', '北京人民艺术剧院', '北京市东城区王府井大街22号', '北京', '2026-06-20 19:30:00', '2026-06-20 21:30:00', 1),
(3, '郎朗钢琴独奏音乐会', 3, NULL, '国际钢琴大师郎朗独奏音乐会', '国家大剧院', '北京市西城区西长安街2号', '北京', '2026-08-01 19:30:00', '2026-08-01 21:00:00', 1);

INSERT INTO `ticket_show_session` (`id`, `show_id`, `session_name`, `start_time`, `end_time`, `status`) VALUES
(1, 1, '2026-07-15 19:30场', '2026-07-15 19:30:00', '2026-07-15 22:00:00', 1),
(2, 1, '2026-07-16 19:30场', '2026-07-16 19:30:00', '2026-07-16 22:00:00', 1),
(3, 2, '2026-06-20 19:30场', '2026-06-20 19:30:00', '2026-06-20 21:30:00', 1),
(4, 3, '2026-08-01 19:30场', '2026-08-01 19:30:00', '2026-08-01 21:00:00', 1);

INSERT INTO `ticket_level` (`id`, `show_id`, `session_id`, `level_name`, `price`, `color`, `description`, `status`) VALUES
(1, 1, 1, 'VIP内场', 2880.00, '#ff4d4f', 'VIP内场前排座位', 1),
(2, 1, 1, 'A区', 1680.00, '#fa8c16', '一层看台A区', 1),
(3, 1, 1, 'B区', 980.00, '#409eff', '一层看台B区', 1),
(4, 1, 1, 'C区', 580.00, '#52c41a', '二层看台', 1),
(5, 2, 3, '甲等', 680.00, '#ff4d4f', '一楼前排', 1),
(6, 2, 3, '乙等', 480.00, '#409eff', '一楼后排', 1),
(7, 2, 3, '丙等', 280.00, '#52c41a', '二楼', 1),
(8, 3, 4, 'VIP', 1280.00, '#ff4d4f', 'VIP座位区', 1),
(9, 3, 4, '普通', 680.00, '#409eff', '普通座位区', 1);
