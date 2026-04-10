package com.example.learningcheckin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("sys_badge")
public class Badge {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String description;
    private String iconUrl;
    private String conditionType; // CHECKIN_CONTINUOUS, VIDEO_TASK, TOTAL_TASK, POINTS
    private Integer conditionValue; // 条件值，如7天、5个任务、1000积分
    private Integer rewardPoints; // 获得成就奖励的积分
}
