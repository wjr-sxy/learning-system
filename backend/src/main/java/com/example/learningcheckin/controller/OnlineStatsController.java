package com.example.learningcheckin.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.learningcheckin.annotation.RateLimit;
import com.example.learningcheckin.common.Result;
import com.example.learningcheckin.entity.DailyOnlineStats;
import com.example.learningcheckin.entity.User;
import com.example.learningcheckin.mapper.DailyOnlineStatsMapper;
import com.example.learningcheckin.mapper.UserMapper;
import com.example.learningcheckin.utils.SecurityUtils;
import com.example.learningcheckin.websocket.NotificationWebSocket;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * 在线统计控制器 - 处理用户在线状态、心跳、在线列表等
 */
@RestController
@RequestMapping("/api/stats/online")
@CrossOrigin
public class OnlineStatsController {

    private static final Logger logger = LoggerFactory.getLogger(OnlineStatsController.class);
    private static final ZoneId ZONE_ID = ZoneId.of("Asia/Shanghai");
    private static final String ONLINE_USERS_KEY = "online:users";
    private static final String PEAK_ONLINE_KEY = "online:peak";
    private static final int ONLINE_TIMEOUT_MINUTES = 5; // 5分钟无心跳视为离线

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private DailyOnlineStatsMapper dailyOnlineStatsMapper;
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    // 内存中的峰值记录（作为Redis的备份）
    private static AtomicInteger peakOnline = new AtomicInteger(0);

    /**
     * 心跳接口 - 客户端定期发送心跳保持在线状态
     * 限流：10秒内最多10次
     */
    @PostMapping("/heartbeat")
    @RateLimit(key = "online:heartbeat", time = 10, count = 10, limitType = RateLimit.LimitType.USER)
    public Result<Map<String, Object>> heartbeat(@RequestBody Map<String, Object> body) {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            Long duration = body.get("duration") != null ? 
                Long.valueOf(body.get("duration").toString()) : 30L; // 默认30秒

            // 更新用户总在线时长和最后活跃时间
            User user = userMapper.selectById(userId);
            if (user != null) {
                Long currentTotal = user.getTotalOnlineSeconds() != null ? 
                    user.getTotalOnlineSeconds() : 0L;
                user.setTotalOnlineSeconds(currentTotal + duration);
                user.setLastActiveTime(LocalDateTime.now(ZONE_ID));
                userMapper.updateById(user);
            } else {
                logger.warn("Heartbeat failed: User not found for ID {}", userId);
                return Result.error(404, "用户不存在");
            }

            // 更新每日统计
            try {
                dailyOnlineStatsMapper.incrementDuration(
                    userId, 
                    LocalDate.now(ZONE_ID), 
                    duration, 
                    LocalDateTime.now(ZONE_ID)
                );
            } catch (Exception e) {
                logger.error("Failed to update daily stats for user {}", userId, e);
                // Continue execution, don't fail the whole heartbeat
            }

            // 更新Redis在线状态（设置5分钟过期）
            String userKey = ONLINE_USERS_KEY + ":" + userId;
            Map<String, Object> onlineInfo = new HashMap<>();
            onlineInfo.put("userId", userId);
            onlineInfo.put("username", user.getUsername());
            onlineInfo.put("fullName", user.getFullName());
            onlineInfo.put("avatar", user.getAvatar());
            onlineInfo.put("role", user.getRole());
            onlineInfo.put("lastHeartbeat", System.currentTimeMillis());
            
            redisTemplate.opsForValue().set(userKey, onlineInfo, ONLINE_TIMEOUT_MINUTES, TimeUnit.MINUTES);
            
            // 更新在线用户集合
            redisTemplate.opsForSet().add(ONLINE_USERS_KEY, userId);
            redisTemplate.expire(ONLINE_USERS_KEY, ONLINE_TIMEOUT_MINUTES, TimeUnit.MINUTES);

            // 获取当前在线人数
            Long onlineCount = getOnlineCount();
            
            // 更新峰值
            updatePeakOnline(onlineCount.intValue());

            Map<String, Object> result = new HashMap<>();
            result.put("onlineCount", onlineCount);
            result.put("todaySeconds", getTodaySecondsInternal(userId));
            
            logger.debug("用户心跳 - 用户ID: {}, 在线人数: {}", userId, onlineCount);
            
            return Result.success(result);
        } catch (Exception e) {
            logger.error("心跳处理失败", e);
            return Result.error(500, "心跳处理失败: " + e.getMessage());
        }
    }

    /**
     * 用户上线通知
     */
    @PostMapping("/online")
    @RateLimit(key = "online:notify", time = 60, count = 10, limitType = RateLimit.LimitType.USER)
    public Result<Void> userOnline() {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            User user = userMapper.selectById(userId);
            
            if (user != null) {
                user.setLastActiveTime(LocalDateTime.now(ZONE_ID));
                userMapper.updateById(user);
                
                logger.info("用户上线 - 用户ID: {}, 用户名: {}", userId, user.getUsername());
            }
            
            return Result.success();
        } catch (Exception e) {
            logger.error("用户上线通知失败", e);
            return Result.error(500, "上线通知失败");
        }
    }

    /**
     * 用户下线通知
     */
    @PostMapping("/offline")
    public Result<Void> userOffline() {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            
            // 从Redis移除
            String userKey = ONLINE_USERS_KEY + ":" + userId;
            redisTemplate.delete(userKey);
            redisTemplate.opsForSet().remove(ONLINE_USERS_KEY, userId);
            
            logger.info("用户下线 - 用户ID: {}", userId);
            
            return Result.success();
        } catch (Exception e) {
            logger.error("用户下线通知失败", e);
            return Result.error(500, "下线通知失败");
        }
    }

    /**
     * 获取今日在线时长
     */
    @GetMapping("/today")
    @RateLimit(key = "online:today", time = 10, count = 20, limitType = RateLimit.LimitType.USER)
    public Result<Long> getTodaySeconds() {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            Long seconds = getTodaySecondsInternal(userId);
            return Result.success(seconds);
        } catch (Exception e) {
            logger.error("获取今日在线时长失败", e);
            return Result.error(500, "获取失败");
        }
    }

    /**
     * 获取用户统计信息
     */
    @GetMapping("/user")
    @RateLimit(key = "online:user", time = 10, count = 20, limitType = RateLimit.LimitType.USER)
    public Result<Map<String, Object>> getUserStats() {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            Map<String, Object> data = new HashMap<>();
            
            User user = userMapper.selectById(userId);
            if (user != null) {
                data.put("totalSeconds", user.getTotalOnlineSeconds() != null ? 
                    user.getTotalOnlineSeconds() : 0);
            } else {
                data.put("totalSeconds", 0);
            }

            data.put("todaySeconds", getTodaySecondsInternal(userId));
            data.put("isOnline", isUserOnline(userId));

            return Result.success(data);
        } catch (Exception e) {
            logger.error("获取用户统计失败", e);
            return Result.error(500, "获取失败");
        }
    }

    /**
     * 获取在线用户列表
     */
    @GetMapping("/list")
    @RateLimit(key = "online:list", time = 5, count = 20, limitType = RateLimit.LimitType.USER)
    public Result<List<Map<String, Object>>> getOnlineUsersList(
            @RequestParam(required = false) String role) {
        try {
            // 从Redis获取在线用户ID
            Set<Object> onlineUserIds = redisTemplate.opsForSet().members(ONLINE_USERS_KEY);
            
            if (onlineUserIds == null || onlineUserIds.isEmpty()) {
                // 如果Redis为空，尝试从WebSocket获取
                Set<Long> wsOnlineIds = NotificationWebSocket.getOnlineUserIds();
                if (wsOnlineIds == null || wsOnlineIds.isEmpty()) {
                    return Result.success(Collections.emptyList());
                }
                onlineUserIds = new HashSet<>(wsOnlineIds);
            }

            // 转换为Long类型
            List<Long> userIds = onlineUserIds.stream()
                .map(id -> Long.valueOf(id.toString()))
                .collect(Collectors.toList());

            if (userIds.isEmpty()) {
                return Result.success(Collections.emptyList());
            }

            // 查询用户信息
            QueryWrapper<User> qw = new QueryWrapper<>();
            qw.in("id", userIds);
            if (role != null && !role.isEmpty()) {
                qw.eq("role", role);
            }
            qw.select("id", "username", "full_name", "avatar", "role", "last_active_time", "college");
            
            List<Map<String, Object>> list = userMapper.selectMaps(qw);
            
            // 添加在线时长信息
            for (Map<String, Object> userInfo : list) {
                Long userId = Long.valueOf(userInfo.get("id").toString());
                userInfo.put("todaySeconds", getTodaySecondsInternal(userId));
            }
            
            logger.debug("获取在线用户列表 - 总数: {}, 角色过滤: {}", list.size(), role);
            
            return Result.success(list);
        } catch (Exception e) {
            logger.error("获取在线用户列表失败", e);
            return Result.error(500, "获取在线用户列表失败");
        }
    }

    /**
     * 获取在线统计信息
     */
    @GetMapping("/stats")
    @RateLimit(key = "online:stats", time = 5, count = 20, limitType = RateLimit.LimitType.USER)
    public Result<Map<String, Object>> getOnlineStats() {
        try {
            Map<String, Object> data = new HashMap<>();
            
            Long onlineCount = getOnlineCount();
            data.put("currentOnline", onlineCount);
            data.put("peakOnline", getPeakOnline());
            
            // 按角色统计
            Set<Object> onlineUserIds = redisTemplate.opsForSet().members(ONLINE_USERS_KEY);
            if (onlineUserIds != null && !onlineUserIds.isEmpty()) {
                List<Long> userIds = onlineUserIds.stream()
                    .map(id -> Long.valueOf(id.toString()))
                    .collect(Collectors.toList());
                
                QueryWrapper<User> qw = new QueryWrapper<>();
                qw.in("id", userIds);
                qw.select("role");
                List<Map<String, Object>> users = userMapper.selectMaps(qw);
                
                Map<String, Long> roleCount = users.stream()
                    .collect(Collectors.groupingBy(
                        u -> u.get("role").toString(),
                        Collectors.counting()
                    ));
                
                data.put("studentCount", roleCount.getOrDefault("USER", 0L));
                data.put("teacherCount", roleCount.getOrDefault("TEACHER", 0L));
                data.put("adminCount", roleCount.getOrDefault("ADMIN", 0L));
            } else {
                data.put("studentCount", 0);
                data.put("teacherCount", 0);
                data.put("adminCount", 0);
            }
            
            return Result.success(data);
        } catch (Exception e) {
            logger.error("获取在线统计失败", e);
            return Result.error(500, "获取统计失败");
        }
    }

    /**
     * 获取排行榜
     */
    @GetMapping("/leaderboard")
    @RateLimit(key = "online:leaderboard", time = 10, count = 20, limitType = RateLimit.LimitType.USER)
    public Result<List<Map<String, Object>>> getLeaderboard(
            @RequestParam(defaultValue = "month") String type,
            @RequestParam(defaultValue = "10") Integer limit) {
        try {
            LocalDate startDate = null;
            if ("week".equalsIgnoreCase(type)) {
                startDate = LocalDate.now(ZONE_ID).minusWeeks(1);
            } else if ("month".equalsIgnoreCase(type)) {
                startDate = LocalDate.now(ZONE_ID).minusMonths(1);
            }

            // 限制查询数量
            if (limit > 100) {
                limit = 100;
            }

            List<Map<String, Object>> list;
            if (startDate != null) {
                list = dailyOnlineStatsMapper.getTeacherStatsByDateRange(startDate);
            } else {
                QueryWrapper<User> qw = new QueryWrapper<>();
                qw.orderByDesc("total_online_seconds");
                qw.last("LIMIT " + limit);
                qw.select("id", "username", "full_name", "avatar", "total_online_seconds as total_seconds", "college", "role");
                list = userMapper.selectMaps(qw);
            }
            
            return Result.success(list);
        } catch (Exception e) {
            logger.error("获取排行榜失败", e);
            return Result.error(500, "获取排行榜失败");
        }
    }

    // ==================== 私有辅助方法 ====================

    /**
     * 获取今日在线时长（内部方法）
     */
    private Long getTodaySecondsInternal(Long userId) {
        LocalDate today = LocalDate.now(ZONE_ID);
        QueryWrapper<DailyOnlineStats> qw = new QueryWrapper<>();
        qw.eq("user_id", userId).eq("stats_date", today);
        DailyOnlineStats stats = dailyOnlineStatsMapper.selectOne(qw);
        
        if (stats == null) {
            stats = new DailyOnlineStats();
            stats.setUserId(userId);
            stats.setStatsDate(today);
            stats.setOnlineSeconds(0L);
            stats.setLastActiveTime(LocalDateTime.now(ZONE_ID));
            dailyOnlineStatsMapper.insert(stats);
            return 0L;
        }
        
        return stats.getOnlineSeconds();
    }

    /**
     * 获取当前在线人数
     */
    private Long getOnlineCount() {
        Long count = redisTemplate.opsForSet().size(ONLINE_USERS_KEY);
        return count != null ? count : 0L;
    }

    /**
     * 检查用户是否在线
     */
    private boolean isUserOnline(Long userId) {
        return Boolean.TRUE.equals(redisTemplate.opsForSet().isMember(ONLINE_USERS_KEY, userId));
    }

    /**
     * 更新峰值在线人数
     */
    private void updatePeakOnline(int current) {
        // 更新内存峰值
        if (current > peakOnline.get()) {
            peakOnline.set(current);
        }
        
        // 更新Redis峰值
        try {
            Integer redisPeak = (Integer) redisTemplate.opsForValue().get(PEAK_ONLINE_KEY);
            if (redisPeak == null || current > redisPeak) {
                redisTemplate.opsForValue().set(PEAK_ONLINE_KEY, current);
            }
        } catch (Exception e) {
            logger.error("更新Redis峰值失败", e);
        }
    }

    /**
     * 获取峰值在线人数
     */
    private int getPeakOnline() {
        try {
            Integer redisPeak = (Integer) redisTemplate.opsForValue().get(PEAK_ONLINE_KEY);
            if (redisPeak != null) {
                return redisPeak;
            }
        } catch (Exception e) {
            logger.error("获取Redis峰值失败", e);
        }
        return peakOnline.get();
    }
}
