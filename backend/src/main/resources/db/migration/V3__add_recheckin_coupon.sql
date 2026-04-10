-- 添加补卡券字段到用户表
ALTER TABLE sys_user ADD COLUMN IF NOT EXISTS recheckin_coupons INT DEFAULT 0 COMMENT '补卡券数量';
