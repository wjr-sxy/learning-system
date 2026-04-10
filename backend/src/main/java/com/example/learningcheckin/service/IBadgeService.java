package com.example.learningcheckin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.learningcheckin.entity.Badge;
import com.example.learningcheckin.entity.UserBadge;

import java.util.List;

public interface IBadgeService extends IService<Badge> {
    /**
     * 获取所有徽章定义
     */
    List<Badge> getAllBadges();
    
    /**
     * 获取用户的成就墙数据（包含已获得和未获得的徽章）
     */
    List<UserBadgeVO> getUserAchievementWall(Long userId);
    
    /**
     * 检查并授予用户应得的成就
     */
    void checkAndAwardAchievements(Long userId);
}
