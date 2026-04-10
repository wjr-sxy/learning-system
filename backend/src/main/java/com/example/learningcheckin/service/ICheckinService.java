package com.example.learningcheckin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.learningcheckin.entity.Checkin;
import java.time.LocalDate;
import java.util.List;

public interface ICheckinService extends IService<Checkin> {
    boolean isCheckedIn(Long userId, LocalDate date);
    Checkin dailyCheckin(Long userId, String ipAddress);
    List<Checkin> getHistory(Long userId);
    Checkin reCheckin(Long userId, LocalDate date, String ipAddress);
    
    /**
     * 使用补卡券进行补卡
     * @param userId 用户ID
     * @param date 补卡日期
     * @param ipAddress IP地址
     * @return 打卡记录
     */
    Checkin reCheckinWithCoupon(Long userId, LocalDate date, String ipAddress);
}
