package com.example.learningcheckin.dto;

import lombok.Data;

@Data
public class CheckinRankingDTO {
    private Long userId;
    private String username;
    private String avatar;
    private Integer checkinCount;
    private Integer rank;
}
