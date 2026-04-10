package com.example.learningcheckin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.learningcheckin.entity.Checkin;
import com.example.learningcheckin.entity.User;
import com.example.learningcheckin.event.CheckinEvent;
import com.example.learningcheckin.mapper.CheckinMapper;
import com.example.learningcheckin.mapper.UserMapper;
import com.example.learningcheckin.service.IBadgeService;
import com.example.learningcheckin.service.ICheckinService;
import com.example.learningcheckin.service.IPointsService;
import com.example.learningcheckin.service.IStudyPlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CheckinServiceImpl extends ServiceImpl<CheckinMapper, Checkin> implements ICheckinService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private IPointsService pointsService;

    @Autowired
    private IStudyPlanService studyPlanService;

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    @Autowired
    private IBadgeService badgeService;

    @Override
    public boolean isCheckedIn(Long userId, LocalDate date) {
        return this.count(new LambdaQueryWrapper<Checkin>()
                .eq(Checkin::getUserId, userId)
                .eq(Checkin::getCheckinDate, date)) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Checkin dailyCheckin(Long userId, String ipAddress) {
        LocalDate today = LocalDate.now();
        if (isCheckedIn(userId, today)) {
            throw new RuntimeException("今日已打卡");
        }

        // 1. Create Checkin Record
        Checkin checkin = new Checkin();
        checkin.setUserId(userId);
        checkin.setCheckinDate(today);
        checkin.setCheckinTime(LocalDateTime.now());
        checkin.setStudyDuration(0); 
        checkin.setIsSupplementary(false);
        checkin.setIpAddress(ipAddress);
        this.save(checkin);

        // 2. Update Continuous Days and Last Check-in Date
        updateContinuousDays(userId);

        // 3. Publish Event (Points and Notifications handled by Listeners)
        eventPublisher.publishEvent(new CheckinEvent(this, userId, today, 10, false));

        // 4. Update Study Plan Progress
        studyPlanService.updateAllPlansProgress(userId);

        // 5. Check Achievements
        badgeService.checkAndAwardAchievements(userId);

        return checkin;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Checkin reCheckin(Long userId, LocalDate date, String ipAddress) {
        LocalDate today = LocalDate.now();
        if (!date.isBefore(today)) {
            throw new RuntimeException("只能补签过去的日期");
        }
        
        if (isCheckedIn(userId, date)) {
            throw new RuntimeException("该日期已打卡");
        }

        // Check monthly limit (2 times)
        LocalDate firstDayOfMonth = today.with(TemporalAdjusters.firstDayOfMonth());
        LocalDate lastDayOfMonth = today.with(TemporalAdjusters.lastDayOfMonth());
        
        Long count = this.count(new LambdaQueryWrapper<Checkin>()
                .eq(Checkin::getUserId, userId)
                .eq(Checkin::getIsSupplementary, true)
                .between(Checkin::getCheckinDate, firstDayOfMonth, lastDayOfMonth));
        
        if (count >= 2) {
            throw new RuntimeException("本月补卡次数已用完");
        }

        // Deduct 20 points (Cost) - kept in service for validation logic
        pointsService.deductPoints(userId, 20, "补卡: " + date.toString());

        // Create Checkin
        Checkin checkin = new Checkin();
        checkin.setUserId(userId);
        checkin.setCheckinDate(date);
        checkin.setCheckinTime(LocalDateTime.now());
        checkin.setStudyDuration(0);
        checkin.setIsSupplementary(true);
        checkin.setIpAddress(ipAddress);
        this.save(checkin);

        // Recalculate continuous days
        updateContinuousDays(userId);

        // Publish Event (Makeup)
        eventPublisher.publishEvent(new CheckinEvent(this, userId, date, 0, true));

        // Update Study Plan Progress
        studyPlanService.updateAllPlansProgress(userId);

        return checkin;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Checkin reCheckinWithCoupon(Long userId, LocalDate date, String ipAddress) {
        LocalDate today = LocalDate.now();
        if (!date.isBefore(today)) {
            throw new RuntimeException("只能补签过去的日期");
        }
        
        if (isCheckedIn(userId, date)) {
            throw new RuntimeException("该日期已打卡");
        }

        // 原子操作扣除补卡券（使用IFNULL处理NULL值）
        int rows = userMapper.update(null, new LambdaUpdateWrapper<User>()
            .setSql("recheckin_coupons = IFNULL(recheckin_coupons, 0) - 1")
            .eq(User::getId, userId)
            .apply("IFNULL(recheckin_coupons, 0) > 0"));
        
        if (rows == 0) {
            throw new RuntimeException("您没有补卡券，请先购买");
        }

        // 创建补卡记录
        Checkin checkin = new Checkin();
        checkin.setUserId(userId);
        checkin.setCheckinDate(date);
        checkin.setCheckinTime(LocalDateTime.now());
        checkin.setStudyDuration(0);
        checkin.setIsSupplementary(true);
        checkin.setIpAddress(ipAddress);
        this.save(checkin);

        // 重新计算连续打卡天数
        updateContinuousDays(userId);

        // 发布补卡事件
        eventPublisher.publishEvent(new CheckinEvent(this, userId, date, 0, true));

        // 更新学习计划进度
        studyPlanService.updateAllPlansProgress(userId);

        // 检查成就
        badgeService.checkAndAwardAchievements(userId);

        return checkin;
    }

    @Override
    public List<Checkin> getHistory(Long userId) {
        return this.list(new LambdaQueryWrapper<Checkin>()
                .eq(Checkin::getUserId, userId)
                .orderByDesc(Checkin::getCheckinDate));
    }

    private void updateContinuousDays(Long userId) {
        User user = userMapper.selectById(userId);
        // Optimize: Only query last 60 days to improve performance
        LocalDate limitDate = LocalDate.now().minusDays(60);
        List<Checkin> list = this.list(new LambdaQueryWrapper<Checkin>()
                .eq(Checkin::getUserId, userId)
                .ge(Checkin::getCheckinDate, limitDate)
                .select(Checkin::getCheckinDate)
                .orderByDesc(Checkin::getCheckinDate));
        
        if (list.isEmpty()) {
            user.setContinuousCheckinDays(0);
            userMapper.updateById(user);
            return;
        }

        Set<LocalDate> dates = list.stream().map(Checkin::getCheckinDate).collect(Collectors.toSet());
        LocalDate current = LocalDate.now();
        
        int streak = 0;
        if (dates.contains(current)) {
            streak = 1;
            LocalDate d = current.minusDays(1);
            while (dates.contains(d)) {
                streak++;
                d = d.minusDays(1);
            }
        } else if (dates.contains(current.minusDays(1))) {
            // If checked in yesterday but not today, streak is still valid (waiting for today)
            streak = 1;
            LocalDate d = current.minusDays(2);
            while (dates.contains(d)) {
                streak++;
                d = d.minusDays(1);
            }
        } else {
            streak = 0;
        }

        // Update Max Streak
        int currentMax = user.getMaxStreak() == null ? 0 : user.getMaxStreak();
        if (streak > currentMax) {
            user.setMaxStreak(streak);
        }

        user.setContinuousCheckinDays(streak);
        // Update last checkin date to the latest one in DB
        user.setLastCheckinDate(list.get(0).getCheckinDate());
        userMapper.updateById(user);
    }
}
