-- 创建徽章定义表
CREATE TABLE IF NOT EXISTS `sys_badge` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '徽章ID',
    `name` VARCHAR(50) NOT NULL COMMENT '徽章名称',
    `description` VARCHAR(255) DEFAULT NULL COMMENT '徽章描述',
    `icon_url` VARCHAR(255) DEFAULT NULL COMMENT '徽章图标URL',
    `condition_type` VARCHAR(50) NOT NULL COMMENT '条件类型: CHECKIN_CONTINUOUS-连续打卡, CHECKIN_TOTAL-累计打卡, POINTS-积分, MAX_STREAK-最高连续',
    `condition_value` INT NOT NULL COMMENT '条件值',
    `reward_points` INT DEFAULT 0 COMMENT '奖励积分',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='徽章定义表';

-- 插入默认徽章数据
INSERT INTO `sys_badge` (`id`, `name`, `description`, `icon_url`, `condition_type`, `condition_value`, `reward_points`) VALUES
(1, '初次打卡', '完成第一次打卡', '/badges/first_checkin.png', 'CHECKIN_TOTAL', 1, 10),
(2, '连续打卡3天', '连续打卡满3天', '/badges/streak_3.png', 'CHECKIN_CONTINUOUS', 3, 20),
(3, '连续打卡7天', '连续打卡满7天', '/badges/streak_7.png', 'CHECKIN_CONTINUOUS', 7, 50),
(4, '连续打卡30天', '连续打卡满30天', '/badges/streak_30.png', 'CHECKIN_CONTINUOUS', 30, 200),
(5, '累计打卡10天', '累计打卡满10天', '/badges/total_10.png', 'CHECKIN_TOTAL', 10, 30),
(6, '累计打卡50天', '累计打卡满50天', '/badges/total_50.png', 'CHECKIN_TOTAL', 50, 100),
(7, '累计打卡100天', '累计打卡满100天', '/badges/total_100.png', 'CHECKIN_TOTAL', 100, 300),
(8, '积分新手', '累计获得100积分', '/badges/points_100.png', 'POINTS', 100, 0),
(9, '积分达人', '累计获得500积分', '/badges/points_500.png', 'POINTS', 500, 0),
(10, '积分大师', '累计获得1000积分', '/badges/points_1000.png', 'POINTS', 1000, 50),
(11, '最高连续14天', '最高连续打卡记录达到14天', '/badges/max_streak_14.png', 'MAX_STREAK', 14, 30),
(12, '最高连续30天', '最高连续打卡记录达到30天', '/badges/max_streak_30.png', 'MAX_STREAK', 30, 100)
ON DUPLICATE KEY UPDATE
`name` = VALUES(`name`),
`description` = VALUES(`description`),
`condition_type` = VALUES(`condition_type`),
`condition_value` = VALUES(`condition_value`),
`reward_points` = VALUES(`reward_points`);

-- 确保用户徽章关联表存在
CREATE TABLE IF NOT EXISTS `sys_user_badge` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `badge_id` BIGINT NOT NULL COMMENT '徽章ID',
    `reason` VARCHAR(255) DEFAULT NULL COMMENT '获得原因',
    `obtain_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '获得时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_badge` (`user_id`, `badge_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_badge_id` (`badge_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户徽章关联表';
