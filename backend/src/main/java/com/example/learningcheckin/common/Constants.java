package com.example.learningcheckin.common;

/**
 * 系统常量定义
 */
public class Constants {

    // ==================== 用户角色 ====================
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_TEACHER = "TEACHER";
    public static final String ROLE_USER = "USER";

    // ==================== 积分类型 ====================
    public static final int POINTS_TYPE_GAIN = 1;      // 获得积分
    public static final int POINTS_TYPE_CONSUME = 2;   // 消耗积分

    // ==================== 积分数值 ====================
    public static final int POINTS_DAILY_CHECKIN = 10;     // 每日打卡积分
    public static final int POINTS_RECHECKIN_COST = 20;    // 补卡消耗积分
    public static final int POINTS_TASK_SUBMIT = 5;        // 任务提交积分
    public static final int POINTS_TASK_EXCELLENT = 20;    // 优秀任务额外积分

    // ==================== 任务状态 ====================
    public static final int TASK_STATUS_DRAFT = 0;         // 草稿
    public static final int TASK_STATUS_PUBLISHED = 1;     // 已发布
    public static final int TASK_STATUS_CLOSED = 2;        // 已关闭

    // ==================== 任务提交状态 ====================
    public static final int SUBMISSION_STATUS_PENDING = 0;     // 待批改
    public static final int SUBMISSION_STATUS_GRADED = 1;      // 已批改
    public static final int SUBMISSION_STATUS_EXCELLENT = 2;   // 优秀

    // ==================== 订单状态 ====================
    public static final int ORDER_STATUS_PENDING = 0;      // 待处理
    public static final int ORDER_STATUS_COMPLETED = 1;    // 已完成
    public static final int ORDER_STATUS_CANCELLED = 2;    // 已取消

    // ==================== 商品类型 ====================
    public static final int PRODUCT_TYPE_VIRTUAL = 1;      // 虚拟商品
    public static final int PRODUCT_TYPE_PHYSICAL = 2;     // 实物商品
    public static final int PRODUCT_TYPE_COUPON = 3;       // 优惠券
    public static final int PRODUCT_TYPE_DECORATION = 4;   // 装饰品

    // ==================== 好友请求状态 ====================
    public static final int FRIEND_REQUEST_PENDING = 0;    // 待处理
    public static final int FRIEND_REQUEST_ACCEPTED = 1;   // 已接受
    public static final int FRIEND_REQUEST_REJECTED = 2;   // 已拒绝

    // ==================== 学习计划状态 ====================
    public static final int PLAN_STATUS_ACTIVE = 1;        // 进行中
    public static final int PLAN_STATUS_COMPLETED = 2;     // 已完成
    public static final int PLAN_STATUS_ABANDONED = 3;     // 已放弃

    // ==================== 通知类型 ====================
    public static final String NOTICE_TYPE_SYSTEM = "SYSTEM";      // 系统通知
    public static final String NOTICE_TYPE_TASK = "TASK";          // 任务通知
    public static final String NOTICE_TYPE_FRIEND = "FRIEND";      // 好友通知
    public static final String NOTICE_TYPE_POINTS = "POINTS";      // 积分通知

    // ==================== 缓存Key前缀 ====================
    public static final String CACHE_USER_PREFIX = "user:";
    public static final String CACHE_RANKING_PREFIX = "ranking:";
    public static final String CACHE_CONFIG_PREFIX = "config:";

    // ==================== 限流Key前缀 ====================
    public static final String RATE_LIMIT_LOGIN = "rate_limit:login";
    public static final String RATE_LIMIT_CHECKIN = "rate_limit:checkin";
    public static final String RATE_LIMIT_UPLOAD = "rate_limit:upload";

    // ==================== 时间相关 ====================
    public static final int TOKEN_EXPIRATION_HOURS = 24;   // Token过期时间（小时）
    public static final int CACHE_EXPIRATION_MINUTES = 30; // 缓存过期时间（分钟）

    // ==================== 文件上传 ====================
    public static final long MAX_FILE_SIZE = 10 * 1024 * 1024;  // 10MB
    public static final String UPLOAD_DIR = "uploads";

    // ==================== 分页 ====================
    public static final int DEFAULT_PAGE_SIZE = 10;
    public static final int MAX_PAGE_SIZE = 100;

    private Constants() {
        // 私有构造函数，防止实例化
    }
}
