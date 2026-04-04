# Requirements Document

## Introduction

本文档描述了学习打卡系统的打卡功能优化需求。系统支持两种类型的打卡任务：教师发布的打卡任务和学生自设的每日打卡任务。每种任务都支持一次性打卡和多次打卡模式，并有不同的积分规则。

## Glossary

- **System**: 学习打卡系统
- **Teacher_Task**: 教师发布的打卡任务
- **Student_Task**: 学生自设的每日打卡任务
- **Single_Checkin**: 一次性打卡任务，只需打卡一次即完成
- **Multi_Checkin**: 多次打卡任务，需要在指定周期内完成多次打卡
- **Checkin_Record**: 单次打卡记录
- **Daily_Points_Limit**: 学生自设任务每日积分上限（5个任务）
- **Teacher**: 教师角色用户
- **Student**: 学生角色用户
- **Make_Up**: 补卡，学生漏卡后的补救机制

## Requirements

### Requirement 1: 教师打卡任务管理

**User Story:** 作为教师，我想创建和管理打卡任务，以便让学生按要求完成学习打卡。

#### Acceptance Criteria

1. WHEN 教师创建打卡任务 THEN THE System SHALL 允许设置任务标题、描述、打卡类型（单次/多次）、开始日期、结束日期和奖励积分
2. WHEN 教师创建多次打卡任务 THEN THE System SHALL 允许设置打卡频率（每日/每周）和总打卡次数
3. WHEN 教师发布打卡任务 THEN THE System SHALL 将任务状态设为已发布并通知相关学生
4. WHEN 教师查看任务列表 THEN THE System SHALL 显示所有任务的状态、参与人数和完成率
5. WHEN 教师编辑未开始的任务 THEN THE System SHALL 允许修改任务配置
6. WHEN 教师删除任务 THEN THE System SHALL 软删除任务并保留历史打卡记录

### Requirement 2: 学生自设打卡任务管理

**User Story:** 作为学生，我想创建自己的每日打卡任务，以便养成良好的学习习惯。

#### Acceptance Criteria

1. WHEN 学生创建自设打卡任务 THEN THE System SHALL 允许设置任务标题、描述、打卡类型（单次/多次）和目标天数
2. WHEN 学生创建多次打卡任务 THEN THE System SHALL 允许设置每日打卡次数和总目标次数
3. WHEN 学生查看自设任务列表 THEN THE System SHALL 显示所有任务的进度、状态和已获积分
4. WHEN 学生编辑进行中的任务 THEN THE System SHALL 仅允许修改任务描述，不允许修改打卡规则
5. WHEN 学生删除任务 THEN THE System SHALL 软删除任务并保留历史打卡记录
6. WHEN 学生查看任务详情 THEN THE System SHALL 显示打卡历史和完成进度

### Requirement 3: 打卡提交

**User Story:** 作为学生，我想提交打卡记录，以便记录我的学习进度并获得积分。

#### Acceptance Criteria

1. WHEN 学生对单次打卡任务提交打卡 THEN THE System SHALL 创建打卡记录并标记任务为已完成
2. WHEN 学生对多次打卡任务提交打卡 THEN THE System SHALL 创建打卡记录并更新任务进度
3. WHEN 学生提交打卡 THEN THE System SHALL 允许填写打卡内容（文字、图片、文件）
4. WHEN 学生重复提交同一任务的当日打卡 THEN THE System SHALL 拒绝提交并提示已打卡
5. WHEN 学生提交打卡 THEN THE System SHALL 记录打卡时间和IP地址
6. WHEN 多次打卡任务达到目标次数 THEN THE System SHALL 自动标记任务为已完成

### Requirement 4: 积分规则

**User Story:** 作为学生，我想通过完成打卡获得积分，以便激励我持续学习。

#### Acceptance Criteria

1. WHEN 学生完成教师发布的打卡任务 THEN THE System SHALL 按任务设定的积分发放奖励，无数量限制
2. WHEN 学生完成自设打卡任务 THEN THE System SHALL 检查当日已获积分的自设任务数量
3. WHEN 学生当日已有5个自设任务获得积分 THEN THE System SHALL 允许打卡但不发放积分
4. WHEN 学生当日自设任务获积分数量少于5个 THEN THE System SHALL 发放该任务的积分奖励
5. WHEN 学生查看积分记录 THEN THE System SHALL 显示每次打卡的积分来源和数量
6. WHEN 学生连续打卡达到指定天数 THEN THE System SHALL 发放额外的连续打卡奖励

### Requirement 5: 补卡机制

**User Story:** 作为学生，我想在漏卡后进行补卡，以便不因偶尔遗漏而中断打卡记录。

#### Acceptance Criteria

1. WHEN 学生申请补卡 THEN THE System SHALL 检查任务是否允许补卡
2. WHEN 教师创建任务时 THEN THE System SHALL 允许设置是否允许补卡和补卡消耗积分比例
3. WHEN 学生补卡 THEN THE System SHALL 扣除相应积分（任务积分 × 补卡消耗比例）
4. WHEN 学生积分不足 THEN THE System SHALL 拒绝补卡并提示积分不足
5. WHEN 补卡成功 THEN THE System SHALL 创建补卡记录并标记为补卡类型
6. WHEN 学生查看打卡历史 THEN THE System SHALL 区分显示正常打卡和补卡记录

### Requirement 6: 打卡提醒

**User Story:** 作为学生，我想收到打卡提醒，以便不会遗漏打卡。

#### Acceptance Criteria

1. WHEN 学生有进行中的打卡任务 THEN THE System SHALL 在每天固定时间发送打卡提醒
2. WHEN 学生当天未完成打卡且接近截止时间 THEN THE System SHALL 发送紧急提醒
3. WHEN 学生连续3天未打卡 THEN THE System SHALL 发送任务即将失败的预警
4. WHEN 学生完成打卡 THEN THE System SHALL 发送打卡成功的确认通知
5. WHEN 教师发布新打卡任务 THEN THE System SHALL 通知相关学生

### Requirement 7: 打卡统计与展示

**User Story:** 作为用户，我想查看打卡统计数据，以便了解学习进度。

#### Acceptance Criteria

1. WHEN 学生查看个人打卡统计 THEN THE System SHALL 显示总打卡次数、连续打卡天数、完成率
2. WHEN 学生查看打卡日历 THEN THE System SHALL 以日历形式展示每日打卡状态
3. WHEN 教师查看班级打卡统计 THEN THE System SHALL 显示每个学生的完成率和打卡详情
4. WHEN 教师导出打卡报表 THEN THE System SHALL 生成包含所有学生打卡数据的Excel文件
5. WHEN 用户查看打卡排行榜 THEN THE System SHALL 按连续打卡天数或总打卡次数排序

### Requirement 8: 打卡任务状态管理

**User Story:** 作为系统，我需要自动管理打卡任务的状态，以便准确反映任务进度。

#### Acceptance Criteria

1. WHEN 任务开始日期到达 THEN THE System SHALL 自动将任务状态更新为进行中
2. WHEN 任务结束日期到达且未完成 THEN THE System SHALL 自动将任务状态更新为已过期
3. WHEN 任务所有打卡次数完成 THEN THE System SHALL 自动将任务状态更新为已完成
4. WHEN 任务状态变更 THEN THE System SHALL 记录状态变更时间
5. WHEN 系统启动时 THEN THE System SHALL 检查并更新所有任务的状态

