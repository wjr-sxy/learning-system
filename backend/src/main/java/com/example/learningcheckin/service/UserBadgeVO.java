package com.example.learningcheckin.service;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UserBadgeVO {
    private Long id;
    private String name;
    private String description;
    private String iconUrl;
    private String conditionType;
    private Integer conditionValue;
    private Integer rewardPoints;
    private Boolean obtained;
    private String reason;
    private LocalDateTime obtainTime;
}
