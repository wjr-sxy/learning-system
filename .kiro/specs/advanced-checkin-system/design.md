# Design Document

## Overview

本设计文档描述了学习打卡系统打卡功能优化的技术实现方案。系统将在现有架构基础上扩展，支持两种类型的打卡任务：教师发布的打卡任务和学生自设的每日打卡任务。每种任务都支持单次和多次打卡模式，并实现差异化的积分规则。

### 设计目标

1. **兼容性**: 保持与现有打卡系统的兼容，不影响已有功能
2. **扩展性**: 支持未来添加更多打卡类型和规则
3. **性能**: 高效处理打卡记录查询和积分计算
4. **可维护性**: 清晰的代码结构和职责分离

## Architecture

### 系统架构图

```mermaid
graph TB
    subgraph Frontend["前端 (Vue 3)"]
        TC[教师打卡管理]
        SC[学生打卡中心]
        CC[打卡日历]
        ST[打卡统计]
    end
    
    subgraph Backend["后端 (Spring Boot)"]
        subgraph Controllers
            TTC[TeacherCheckinTaskController]
            STC[StudentCheckinTaskController]
            CRC[CheckinRecordController]
        end
        
        subgraph Services
            TTCS[TeacherCheckinTaskService]
            STCS[StudentCheckinTaskService]
            CRS[CheckinRecordService]
            PS[PointsService]
            NS[NotificationService]
        end
        
        subgraph Mappers
            TTM[TeacherCheckinTaskMapper]
            STM[StudentCheckinTaskMapper]
            CRM[CheckinRecordMapper]
        end
    end
    
    subgraph Database["数据库 (MySQL)"]
        TCT[sys_teacher_checkin_task]
        SCT[sys_student_checkin_task]
        CR[sys_checkin_record]
        DPL[sys_daily_points_log]
    end
    
    TC --> TTC
    SC --> STC
    CC --> CRC
    ST --> CRC
    
    TTC --> TTCS
    STC --> STCS
    CRC --> CRS
    
    TTCS --> TTM
    STCS --> STM
    CRS --> CRM
    CRS --> PS
    CRS --> NS
    
    TTM --> TCT
    STM --> SCT
    CRM --> CR
    PS --> DPL
```

### 模块职责

| 模块 | 职责 |
|------|------|
| TeacherCheckinTaskService | 教师打卡任务的CRUD、发布、统计 |
| StudentCheckinTaskService | 学生自设任务的CRUD、进度管理 |
| CheckinRecordService | 打卡记录提交、验证、查询 |
| PointsService | 积分计算、发放、每日限制检查 |
| NotificationService | 打卡提醒、状态通知 |

## Components and Interfaces

### 1. TeacherCheckinTaskController

```java
@RestController
@RequestMapping("/api/teacher/checkin-task")
public class TeacherCheckinTaskController {
    
    // 创建打卡任务
    @PostMapping
    Result<TeacherCheckinTask> createTask(@RequestBody TeacherCheckinTaskDTO dto);
    
    // 获取任务列表
    @GetMapping("/list")
    Result<List<TeacherCheckinTask>> getTaskList(@RequestParam Long courseId);
    
    // 获取任务详情
    @GetMapping("/{taskId}")
    Result<TeacherCheckinTask> getTaskDetail(@PathVariable Long taskId);
    
    // 更新任务
    @PutMapping("/{taskId}")
    Result<TeacherCheckinTask> updateTask(@PathVariable Long taskId, @RequestBody TeacherCheckinTaskDTO dto);
    
    // 删除任务
    @DeleteMapping("/{taskId}")
    Result<Void> deleteTask(@PathVariable Long taskId);
    
    // 获取任务统计
    @GetMapping("/{taskId}/stats")
    Result<TaskStatsDTO> getTaskStats(@PathVariable Long taskId);
    
    // 导出打卡报表
    @GetMapping("/{taskId}/export")
    void exportCheckinReport(@PathVariable Long taskId, HttpServletResponse response);
}
```

### 2. StudentCheckinTaskController

```java
@RestController
@RequestMapping("/api/student/checkin-task")
public class StudentCheckinTaskController {
    
    // 创建自设打卡任务
    @PostMapping
    Result<StudentCheckinTask> createTask(@RequestBody StudentCheckinTaskDTO dto);
    
    // 获取我的任务列表
    @GetMapping("/my-tasks")
    Result<List<StudentCheckinTask>> getMyTasks();
    
    // 获取任务详情
    @GetMapping("/{taskId}")
    Result<StudentCheckinTask> getTaskDetail(@PathVariable Long taskId);
    
    // 更新任务
    @PutMapping("/{taskId}")
    Result<StudentCheckinTask> updateTask(@PathVariable Long taskId, @RequestBody StudentCheckinTaskDTO dto);
    
    // 删除任务
    @DeleteMapping("/{taskId}")
    Result<Void> deleteTask(@PathVariable Long taskId);
    
    // 获取今日可获积分的任务数量
    @GetMapping("/today-points-count")
    Result<Integer> getTodayPointsCount();
}
```

### 3. CheckinRecordController

```java
@RestController
@RequestMapping("/api/checkin-record")
public class CheckinRecordController {
    
    // 提交打卡
    @PostMapping
    Result<CheckinRecord> submitCheckin(@RequestBody CheckinSubmitDTO dto);
    
    // 补卡
    @PostMapping("/makeup")
    Result<CheckinRecord> makeupCheckin(@RequestBody MakeupCheckinDTO dto);
    
    // 获取打卡历史
    @GetMapping("/history")
    Result<List<CheckinRecord>> getCheckinHistory(
        @RequestParam Long taskId,
        @RequestParam String taskType);
    
    // 获取打卡日历数据
    @GetMapping("/calendar")
    Result<List<CalendarDayDTO>> getCalendarData(
        @RequestParam Integer year,
        @RequestParam Integer month);
    
    // 获取打卡统计
    @GetMapping("/stats")
    Result<CheckinStatsDTO> getCheckinStats();
    
    // 获取打卡排行榜
    @GetMapping("/leaderboard")
    Result<List<LeaderboardDTO>> getLeaderboard(@RequestParam String type);
}
```

### 4. Service Interfaces

```java
public interface ITeacherCheckinTaskService extends IService<TeacherCheckinTask> {
    TeacherCheckinTask createTask(TeacherCheckinTaskDTO dto, Long teacherId);
    TeacherCheckinTask updateTask(Long taskId, TeacherCheckinTaskDTO dto);
    void deleteTask(Long taskId);
    List<TeacherCheckinTask> getTasksByCourse(Long courseId);
    TaskStatsDTO getTaskStats(Long taskId);
    void updateTaskStatus(); // 定时任务调用
}

public interface IStudentCheckinTaskService extends IService<StudentCheckinTask> {
    StudentCheckinTask createTask(StudentCheckinTaskDTO dto, Long studentId);
    StudentCheckinTask updateTask(Long taskId, StudentCheckinTaskDTO dto);
    void deleteTask(Long taskId);
    List<StudentCheckinTask> getMyTasks(Long studentId);
    int getTodayPointsEligibleCount(Long studentId);
    void updateTaskStatus(); // 定时任务调用
}

public interface ICheckinRecordService extends IService<CheckinRecord> {
    CheckinRecord submitCheckin(CheckinSubmitDTO dto, Long userId);
    CheckinRecord makeupCheckin(MakeupCheckinDTO dto, Long userId);
    List<CheckinRecord> getHistory(Long taskId, String taskType, Long userId);
    List<CalendarDayDTO> getCalendarData(Long userId, int year, int month);
    CheckinStatsDTO getStats(Long userId);
    boolean hasCheckedInToday(Long taskId, String taskType, Long userId);
}
```

## Data Models

### 数据库表设计

#### 1. 教师打卡任务表 (sys_teacher_checkin_task)

```sql
CREATE TABLE `sys_teacher_checkin_task` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `teacher_id` BIGINT NOT NULL COMMENT '教师ID',
    `course_id` BIGINT NOT NULL COMMENT '课程ID',
    `title` VARCHAR(255) NOT NULL COMMENT '任务标题',
    `description` TEXT COMMENT '任务描述',
    `checkin_type` VARCHAR(20) NOT NULL COMMENT '打卡类型: SINGLE/MULTI',
    `total_count` INT DEFAULT 1 COMMENT '总打卡次数(多次打卡时)',
    `frequency` VARCHAR(20) DEFAULT NULL COMMENT '打卡频率: DAILY/WEEKLY',
    `start_date` DATE NOT NULL COMMENT '开始日期',
    `end_date` DATE NOT NULL COMMENT '结束日期',
    `reward_points` INT DEFAULT 10 COMMENT '奖励积分',
    `allow_makeup` TINYINT(1) DEFAULT 1 COMMENT '是否允许补卡',
    `makeup_cost_percent` INT DEFAULT 50 COMMENT '补卡消耗积分比例',
    `status` TINYINT DEFAULT 0 COMMENT '状态: 0-草稿 1-进行中 2-已完成 3-已过期',
    `is_deleted` TINYINT(1) DEFAULT 0 COMMENT '是否删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    INDEX `idx_teacher_id` (`teacher_id`),
    INDEX `idx_course_id` (`course_id`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教师打卡任务表';
```

#### 2. 学生自设打卡任务表 (sys_student_checkin_task)

```sql
CREATE TABLE `sys_student_checkin_task` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `student_id` BIGINT NOT NULL COMMENT '学生ID',
    `title` VARCHAR(255) NOT NULL COMMENT '任务标题',
    `description` TEXT COMMENT '任务描述',
    `checkin_type` VARCHAR(20) NOT NULL COMMENT '打卡类型: SINGLE/MULTI',
    `total_count` INT DEFAULT 1 COMMENT '总打卡次数',
    `completed_count` INT DEFAULT 0 COMMENT '已完成次数',
    `target_days` INT DEFAULT 1 COMMENT '目标天数',
    `reward_points` INT DEFAULT 5 COMMENT '奖励积分',
    `start_date` DATE NOT NULL COMMENT '开始日期',
    `end_date` DATE DEFAULT NULL COMMENT '结束日期',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-草稿 1-进行中 2-已完成 3-已过期',
    `is_deleted` TINYINT(1) DEFAULT 0 COMMENT '是否删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    INDEX `idx_student_id` (`student_id`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生自设打卡任务表';
```

#### 3. 打卡记录表 (sys_checkin_record)

```sql
CREATE TABLE `sys_checkin_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `task_id` BIGINT NOT NULL COMMENT '任务ID',
    `task_type` VARCHAR(20) NOT NULL COMMENT '任务类型: TEACHER/STUDENT',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `checkin_date` DATE NOT NULL COMMENT '打卡日期',
    `checkin_time` DATETIME NOT NULL COMMENT '打卡时间',
    `content` TEXT COMMENT '打卡内容',
    `file_urls` TEXT COMMENT '附件URL(JSON数组)',
    `is_makeup` TINYINT(1) DEFAULT 0 COMMENT '是否补卡',
    `points_awarded` INT DEFAULT 0 COMMENT '获得积分',
    `ip_address` VARCHAR(50) COMMENT 'IP地址',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_task_user_date` (`task_id`, `task_type`, `user_id`, `checkin_date`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_checkin_date` (`checkin_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='打卡记录表';
```

#### 4. 每日积分记录表 (sys_daily_points_log)

```sql
CREATE TABLE `sys_daily_points_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `log_date` DATE NOT NULL COMMENT '日期',
    `student_task_points_count` INT DEFAULT 0 COMMENT '学生任务获积分数量',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_date` (`user_id`, `log_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='每日积分记录表';
```

### Entity Classes

```java
@Data
@TableName("sys_teacher_checkin_task")
public class TeacherCheckinTask {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long teacherId;
    private Long courseId;
    private String title;
    private String description;
    private String checkinType; // SINGLE, MULTI
    private Integer totalCount;
    private String frequency; // DAILY, WEEKLY
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer rewardPoints;
    private Boolean allowMakeup;
    private Integer makeupCostPercent;
    private Integer status; // 0-草稿 1-进行中 2-已完成 3-已过期
    private Boolean isDeleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}

@Data
@TableName("sys_student_checkin_task")
public class StudentCheckinTask {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long studentId;
    private String title;
    private String description;
    private String checkinType; // SINGLE, MULTI
    private Integer totalCount;
    private Integer completedCount;
    private Integer targetDays;
    private Integer rewardPoints;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer status; // 0-草稿 1-进行中 2-已完成 3-已过期
    private Boolean isDeleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}

@Data
@TableName("sys_checkin_record")
public class CheckinRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long taskId;
    private String taskType; // TEACHER, STUDENT
    private Long userId;
    private LocalDate checkinDate;
    private LocalDateTime checkinTime;
    private String content;
    private String fileUrls;
    private Boolean isMakeup;
    private Integer pointsAwarded;
    private String ipAddress;
    private LocalDateTime createTime;
}

@Data
@TableName("sys_daily_points_log")
public class DailyPointsLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private LocalDate logDate;
    private Integer studentTaskPointsCount;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
```

### DTO Classes

```java
@Data
public class TeacherCheckinTaskDTO {
    private Long courseId;
    private String title;
    private String description;
    private String checkinType;
    private Integer totalCount;
    private String frequency;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer rewardPoints;
    private Boolean allowMakeup;
    private Integer makeupCostPercent;
}

@Data
public class StudentCheckinTaskDTO {
    private String title;
    private String description;
    private String checkinType;
    private Integer totalCount;
    private Integer targetDays;
    private Integer rewardPoints;
    private LocalDate startDate;
    private LocalDate endDate;
}

@Data
public class CheckinSubmitDTO {
    private Long taskId;
    private String taskType; // TEACHER, STUDENT
    private String content;
    private List<String> fileUrls;
}

@Data
public class MakeupCheckinDTO {
    private Long taskId;
    private String taskType;
    private LocalDate checkinDate;
    private String content;
    private List<String> fileUrls;
}

@Data
public class CheckinStatsDTO {
    private Integer totalCheckins;
    private Integer continuousDays;
    private Integer maxStreak;
    private Double completionRate;
    private Integer teacherTaskCount;
    private Integer studentTaskCount;
}

@Data
public class CalendarDayDTO {
    private LocalDate date;
    private Boolean hasCheckin;
    private Boolean isMakeup;
    private Integer checkinCount;
}
```



## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system-essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

### Property 1: 任务创建完整性

*For any* 教师打卡任务创建请求，创建成功后返回的任务对象应包含所有配置字段（标题、描述、打卡类型、开始日期、结束日期、奖励积分），且字段值与请求一致。

**Validates: Requirements 1.1, 1.2**

### Property 2: 学生任务创建完整性

*For any* 学生自设打卡任务创建请求，创建成功后返回的任务对象应包含所有配置字段（标题、描述、打卡类型、目标天数、奖励积分），且字段值与请求一致。

**Validates: Requirements 2.1, 2.2**

### Property 3: 打卡唯一性约束

*For any* 用户对同一任务在同一天的打卡请求，系统应只允许第一次打卡成功，后续请求应被拒绝。

**Validates: Requirements 3.4**

### Property 4: 打卡记录完整性

*For any* 成功的打卡提交，创建的打卡记录应包含任务ID、用户ID、打卡日期、打卡时间、IP地址，且打卡内容与提交内容一致。

**Validates: Requirements 3.3, 3.5**

### Property 5: 任务状态自动更新

*For any* 打卡任务，当打卡次数达到目标次数时，任务状态应自动更新为已完成；当结束日期到达且未完成时，状态应更新为已过期。

**Validates: Requirements 3.1, 3.6, 8.1, 8.2, 8.3**

### Property 6: 教师任务积分无限制

*For any* 教师发布的打卡任务，学生完成打卡后应获得任务设定的积分，不受每日数量限制。

**Validates: Requirements 4.1**

### Property 7: 学生任务每日积分限制

*For any* 学生自设打卡任务，当学生当日已有5个自设任务获得积分时，后续完成的自设任务打卡应成功但不发放积分；当少于5个时应正常发放积分。

**Validates: Requirements 4.2, 4.3, 4.4**

### Property 8: 补卡积分计算

*For any* 补卡请求，系统应扣除的积分等于任务奖励积分乘以补卡消耗比例；当用户积分不足时应拒绝补卡。

**Validates: Requirements 5.3, 5.4**

### Property 9: 补卡记录标识

*For any* 成功的补卡操作，创建的打卡记录的is_makeup字段应为true，且打卡日期应为补卡指定的日期而非当前日期。

**Validates: Requirements 5.5, 5.6**

### Property 10: 软删除保留历史

*For any* 任务删除操作，任务的is_deleted字段应设为true，但关联的打卡记录应保持不变。

**Validates: Requirements 1.6, 2.5**

### Property 11: 编辑权限控制

*For any* 进行中的学生自设任务编辑请求，只有描述字段可以被修改，打卡类型、目标次数等规则字段应保持不变。

**Validates: Requirements 2.4**

### Property 12: 打卡统计准确性

*For any* 用户的打卡统计查询，返回的总打卡次数应等于该用户所有打卡记录的数量，连续打卡天数应正确计算。

**Validates: Requirements 7.1**

### Property 13: 排行榜排序正确性

*For any* 打卡排行榜查询，返回的用户列表应按指定的排序字段（连续打卡天数或总打卡次数）降序排列。

**Validates: Requirements 7.5**

## Error Handling

### 业务异常处理

| 异常场景 | 错误码 | 错误信息 | 处理方式 |
|---------|--------|---------|---------|
| 重复打卡 | 400 | 今日已打卡 | 返回错误提示 |
| 任务不存在 | 404 | 任务不存在 | 返回错误提示 |
| 任务已过期 | 400 | 任务已过期，无法打卡 | 返回错误提示 |
| 积分不足 | 400 | 积分不足，无法补卡 | 返回错误提示 |
| 不允许补卡 | 400 | 该任务不允许补卡 | 返回错误提示 |
| 无权限操作 | 403 | 无权限操作此任务 | 返回错误提示 |
| 编辑限制 | 400 | 进行中的任务不允许修改规则 | 返回错误提示 |

### 异常处理代码示例

```java
@RestControllerAdvice
public class CheckinExceptionHandler {
    
    @ExceptionHandler(CheckinException.class)
    public Result<Void> handleCheckinException(CheckinException e) {
        return Result.error(e.getCode(), e.getMessage());
    }
    
    @ExceptionHandler(InsufficientPointsException.class)
    public Result<Void> handleInsufficientPoints(InsufficientPointsException e) {
        return Result.error(400, "积分不足，当前积分: " + e.getCurrentPoints() 
            + "，需要积分: " + e.getRequiredPoints());
    }
}

public class CheckinException extends RuntimeException {
    private int code;
    
    public CheckinException(int code, String message) {
        super(message);
        this.code = code;
    }
}
```

### 并发控制

```java
@Service
public class CheckinRecordServiceImpl implements ICheckinRecordService {
    
    @Transactional(rollbackFor = Exception.class)
    public CheckinRecord submitCheckin(CheckinSubmitDTO dto, Long userId) {
        // 使用数据库唯一约束防止重复打卡
        // uk_task_user_date (task_id, task_type, user_id, checkin_date)
        
        // 先检查是否已打卡
        if (hasCheckedInToday(dto.getTaskId(), dto.getTaskType(), userId)) {
            throw new CheckinException(400, "今日已打卡");
        }
        
        // 创建打卡记录（数据库唯一约束作为最后防线）
        try {
            return createCheckinRecord(dto, userId);
        } catch (DuplicateKeyException e) {
            throw new CheckinException(400, "今日已打卡");
        }
    }
}
```

## Testing Strategy

### 测试框架选择

- **单元测试**: JUnit 5 + Mockito
- **属性测试**: jqwik (Java Property-Based Testing)
- **集成测试**: Spring Boot Test + H2 Database

### 单元测试

单元测试用于验证具体示例和边界条件：

```java
@ExtendWith(MockitoExtension.class)
class CheckinRecordServiceTest {
    
    @Mock
    private CheckinRecordMapper checkinRecordMapper;
    
    @Mock
    private DailyPointsLogMapper dailyPointsLogMapper;
    
    @InjectMocks
    private CheckinRecordServiceImpl checkinRecordService;
    
    @Test
    void shouldRejectDuplicateCheckin() {
        // Given
        Long taskId = 1L;
        Long userId = 1L;
        when(checkinRecordMapper.selectCount(any())).thenReturn(1L);
        
        // When & Then
        CheckinSubmitDTO dto = new CheckinSubmitDTO();
        dto.setTaskId(taskId);
        dto.setTaskType("TEACHER");
        
        assertThrows(CheckinException.class, 
            () -> checkinRecordService.submitCheckin(dto, userId));
    }
    
    @Test
    void shouldAwardPointsForTeacherTask() {
        // Given
        Long taskId = 1L;
        Long userId = 1L;
        TeacherCheckinTask task = new TeacherCheckinTask();
        task.setRewardPoints(10);
        
        // When
        CheckinRecord record = checkinRecordService.submitCheckin(
            createDto(taskId, "TEACHER"), userId);
        
        // Then
        assertEquals(10, record.getPointsAwarded());
    }
}
```

### 属性测试

属性测试用于验证通用属性，使用jqwik框架：

```java
@PropertyDefaults(tries = 100)
class CheckinPropertyTest {
    
    /**
     * Feature: advanced-checkin-system, Property 7: 学生任务每日积分限制
     * Validates: Requirements 4.2, 4.3, 4.4
     */
    @Property
    void studentTaskDailyPointsLimit(
            @ForAll @IntRange(min = 0, max = 10) int existingPointsCount,
            @ForAll @IntRange(min = 1, max = 20) int taskRewardPoints) {
        
        // Given
        Long userId = 1L;
        DailyPointsLog log = new DailyPointsLog();
        log.setStudentTaskPointsCount(existingPointsCount);
        
        // When
        int awardedPoints = calculateStudentTaskPoints(
            existingPointsCount, taskRewardPoints);
        
        // Then
        if (existingPointsCount >= 5) {
            assertThat(awardedPoints).isEqualTo(0);
        } else {
            assertThat(awardedPoints).isEqualTo(taskRewardPoints);
        }
    }
    
    /**
     * Feature: advanced-checkin-system, Property 8: 补卡积分计算
     * Validates: Requirements 5.3, 5.4
     */
    @Property
    void makeupPointsCalculation(
            @ForAll @IntRange(min = 1, max = 100) int taskPoints,
            @ForAll @IntRange(min = 0, max = 100) int makeupCostPercent,
            @ForAll @IntRange(min = 0, max = 1000) int userPoints) {
        
        // Given
        int requiredPoints = taskPoints * makeupCostPercent / 100;
        
        // When & Then
        if (userPoints < requiredPoints) {
            // Should reject makeup
            assertThrows(InsufficientPointsException.class,
                () -> validateMakeupPoints(userPoints, requiredPoints));
        } else {
            // Should allow makeup and deduct correct points
            int remainingPoints = processMakeup(userPoints, requiredPoints);
            assertThat(remainingPoints).isEqualTo(userPoints - requiredPoints);
        }
    }
    
    /**
     * Feature: advanced-checkin-system, Property 3: 打卡唯一性约束
     * Validates: Requirements 3.4
     */
    @Property
    void checkinUniquenessConstraint(
            @ForAll @LongRange(min = 1, max = 1000) long taskId,
            @ForAll @LongRange(min = 1, max = 1000) long userId,
            @ForAll LocalDate checkinDate) {
        
        // Given: First checkin succeeds
        CheckinRecord firstRecord = createCheckinRecord(taskId, userId, checkinDate);
        assertThat(firstRecord).isNotNull();
        
        // When & Then: Second checkin on same day should fail
        assertThrows(CheckinException.class,
            () -> createCheckinRecord(taskId, userId, checkinDate));
    }
    
    /**
     * Feature: advanced-checkin-system, Property 13: 排行榜排序正确性
     * Validates: Requirements 7.5
     */
    @Property
    void leaderboardSortingCorrectness(
            @ForAll List<@IntRange(min = 0, max = 365) Integer> streakDays) {
        
        Assume.that(streakDays.size() >= 2);
        
        // Given
        List<LeaderboardDTO> leaderboard = createLeaderboard(streakDays);
        
        // When
        List<LeaderboardDTO> sorted = sortLeaderboard(leaderboard, "streak");
        
        // Then: Should be sorted in descending order
        for (int i = 0; i < sorted.size() - 1; i++) {
            assertThat(sorted.get(i).getStreakDays())
                .isGreaterThanOrEqualTo(sorted.get(i + 1).getStreakDays());
        }
    }
}
```

### 测试配置

```xml
<!-- pom.xml -->
<dependency>
    <groupId>net.jqwik</groupId>
    <artifactId>jqwik</artifactId>
    <version>1.8.2</version>
    <scope>test</scope>
</dependency>
```

### 测试覆盖要求

| 测试类型 | 覆盖目标 | 最小迭代次数 |
|---------|---------|-------------|
| 单元测试 | 边界条件、错误处理 | N/A |
| 属性测试 | 核心业务规则 | 100次/属性 |
| 集成测试 | API端到端流程 | N/A |

