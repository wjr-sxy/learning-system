package com.example.learningcheckin.controller;

import com.example.learningcheckin.common.Result;
import com.example.learningcheckin.service.IBadgeService;
import com.example.learningcheckin.service.UserBadgeVO;
import com.example.learningcheckin.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/badges")
public class BadgeController {

    @Autowired
    private IBadgeService badgeService;

    /**
     * 获取用户的成就墙
     */
    @GetMapping("/my-achievements")
    public Result<List<UserBadgeVO>> getMyAchievements() {
        Long userId = SecurityUtils.getCurrentUserId();
        // 先检查并授予应得的成就
        badgeService.checkAndAwardAchievements(userId);
        // 返回成就墙数据
        List<UserBadgeVO> achievements = badgeService.getUserAchievementWall(userId);
        return Result.success(achievements);
    }

    /**
     * 手动触发成就检查（用于测试）
     */
    @PostMapping("/check-achievements")
    public Result<String> checkAchievements() {
        Long userId = SecurityUtils.getCurrentUserId();
        badgeService.checkAndAwardAchievements(userId);
        return Result.success("成就检查完成");
    }
}
