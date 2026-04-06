package com.example.learningcheckin.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class StudentCourseDTO {
    private Long id;
    private Long teacherId;
    private String teacherName;
    private String name;
    private String description;
    private String semester;
    private String code;
    private LocalDateTime joinTime;
    private LocalDateTime createTime;
    // Statistics
    private Integer taskCount;
    private Integer completedTasks;
    private Integer completionRate;
}
