package com.example.learningcheckin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.learningcheckin.entity.Badge;
import com.example.learningcheckin.entity.Checkin;
import com.example.learningcheckin.entity.User;
import com.example.learningcheckin.entity.UserBadge;
import com.example.learningcheckin.mapper.BadgeMapper;
import com.example.learningcheckin.mapper.CheckinMapper;
import com.example.learningcheckin.mapper.UserMapper;
import com.example.learningcheckin.service.IBadgeService;
import com.example.learningcheckin.service.IPointsService;
import com.example.learningcheckin.service.IUserBadgeService;
import com.example.learningcheckin.service.UserBadgeVO;
import com.example.learningcheckin.websocket.NotificationWebSocket;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class BadgeServiceImpl extends ServiceImpl<BadgeMapper, Badge> implements IBadgeService {

    @Autowired
    private IUserBadgeService userBadgeService;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private CheckinMapper checkinMapper;

    @Autowired
    private IPointsService pointsService;

    @Override
    public List<Badge> getAllBadges() {
        return this.list();
    }

    @Override
    public List<UserBadgeVO> getUserAchievementWall(Long userId) {
        // 获取所有徽章定义
        List<Badge> allBadges = this.list();
        
        // 获取用户已获得的徽章
        List<UserBadge> userBadges = userBadgeService.getUserBadges(userId);
        Map<Long, UserBadge> obtainedMap = userBadges.stream()
                .collect(Collectors.toMap(UserBadge::getBadgeId, ub -> ub));

        // 构建成就墙数据
        List<UserBadgeVO> result = new ArrayList<>();
        for (Badge badge : allBadges) {
            UserBadgeVO vo = new UserBadgeVO();
            vo.setId(badge.getId());
            vo.setName(badge.getName());
            vo.setDescription(badge.getDescription());
            vo.setIconUrl(badge.getIconUrl());
            vo.setConditionType(badge.getConditionType());
            vo.setConditionValue(badge.getConditionValue());
            vo.setRewardPoints(badge.getRewardPoints());
            
            UserBadge obtained = obtainedMap.get(badge.getId());
            if (obtained != null) {
                vo.setObtained(true);
                vo.setReason(obtained.getReason());
                vo.setObtainTime(obtained.getObtainTime());
            } else {
                vo.setObtained(false);
            }
            result.add(vo);
        }
        
        return result;
    }

    @Override
    public void checkAndAwardAchievements(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) return;

        // 获取用户已获得的徽章ID
        List<UserBadge> userBadges = userBadgeService.getUserBadges(userId);
        Set<Long> obtainedBadgeIds = userBadges.stream()
                .map(UserBadge::getBadgeId)
                .collect(Collectors.toSet());

        // 获取所有徽章定义
        List<Badge> allBadges = this.list();

        for (Badge badge : allBadges) {
            // 跳过已获得的徽章
            if (obtainedBadgeIds.contains(badge.getId())) continue;

            boolean shouldAward = false;
            String reason = "";

            switch (badge.getConditionType()) {
                case "CHECKIN_CONTINUOUS":
                    // 连续打卡成就
                    if (user.getContinuousCheckinDays() >= badge.getConditionValue()) {
                        shouldAward = true;
                        reason = "连续打卡 " + user.getContinuousCheckinDays() + " 天";
                    }
                    break;

                case "CHECKIN_TOTAL":
                    // 累计打卡成就
                    Long totalCheckins = checkinMapper.selectCount(
                            new LambdaQueryWrapper<Checkin>()
                                    .eq(Checkin::getUserId, userId));
                    if (totalCheckins >= badge.getConditionValue()) {
                        shouldAward = true;
                        reason = "累计打卡 " + totalCheckins + " 天";
                    }
                    break;

                case "POINTS":
                    // 积分成就
                    if (user.getPoints() >= badge.getConditionValue()) {
                        shouldAward = true;
                        reason = "累计获得 " + user.getPoints() + " 积分";
                    }
                    break;

                case "MAX_STREAK":
                    // 最高连续打卡记录
                    Integer maxStreak = user.getMaxStreak();
                    if (maxStreak == null) maxStreak = 0;
                    if (maxStreak >= badge.getConditionValue()) {
                        shouldAward = true;
                        reason = "最高连续打卡 " + maxStreak + " 天";
                    }
                    break;
            }

            if (shouldAward) {
                awardBadge(userId, badge, reason);
            }
        }
    }

    private void awardBadge(Long userId, Badge badge, String reason) {
        userBadgeService.awardBadge(userId, badge.getId(), reason);
        
        // 奖励积分
        if (badge.getRewardPoints() != null && badge.getRewardPoints() > 0) {
            pointsService.addPoints(userId, badge.getRewardPoints(), "获得成就: " + badge.getName());
        }

        // 发送通知
        NotificationWebSocket.sendInfo(userId,
                String.format("{\"type\":\"ACHIEVEMENT_UNLOCKED\", \"badgeId\":%d, \"name\":\"%s\", \"points\":%d}",
                        badge.getId(), badge.getName(), badge.getRewardPoints() != null ? badge.getRewardPoints() : 0));
    }
}
