-- Clear all teacher tasks
-- Delete in order of foreign key dependencies

-- 1. Delete task submission history
DELETE FROM sys_task_submission_history;

-- 2. Delete task submissions
DELETE FROM sys_task_submission;

-- 3. Delete task checkin records
DELETE FROM sys_task_checkin;

-- 4. Delete study plan task associations
DELETE FROM sys_study_plan_task;

-- 5. Delete tasks
DELETE FROM sys_task;

-- Check remaining tasks
SELECT 'Tasks cleared' as message, COUNT(*) as remaining_tasks FROM sys_task;
