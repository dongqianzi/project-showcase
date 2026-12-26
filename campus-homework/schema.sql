-- 校园作业提交与批改系统 SQL Edge 部署脚本
-- 适用：Microsoft Azure SQL Edge / SQL Server
-- 特点：
-- 1. 不删除数据库
-- 2. 不清空已有数据
-- 3. 数据库不存在则创建
-- 4. 表不存在则创建
-- 5. 字段不存在则自动补充
-- 6. 可重复执行

USE master;
GO

IF DB_ID(N'HomeworkPortfolioDemo') IS NULL
BEGIN
    CREATE DATABASE HomeworkPortfolioDemo;
END
GO

USE HomeworkPortfolioDemo;
GO


/* =========================
   1. 用户表 user_account
   ========================= */
IF OBJECT_ID(N'dbo.user_account', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.user_account (
        id INT IDENTITY(1,1) PRIMARY KEY,
        username NVARCHAR(50) NOT NULL,
        password NVARCHAR(100) NOT NULL,
        real_name NVARCHAR(50) NOT NULL,
        role NVARCHAR(20) NOT NULL,
        create_time DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
        major NVARCHAR(100) NULL,
        class_name NVARCHAR(100) NULL,
        student_no NVARCHAR(50) NULL,
        password_changed BIT NOT NULL DEFAULT 1,
        import_batch NVARCHAR(100) NULL
    );
END
GO

IF COL_LENGTH('dbo.user_account', 'username') IS NULL
    ALTER TABLE dbo.user_account ADD username NVARCHAR(50) NULL;
GO

IF COL_LENGTH('dbo.user_account', 'password') IS NULL
    ALTER TABLE dbo.user_account ADD password NVARCHAR(100) NULL;
GO

IF COL_LENGTH('dbo.user_account', 'real_name') IS NULL
    ALTER TABLE dbo.user_account ADD real_name NVARCHAR(50) NULL;
GO

IF COL_LENGTH('dbo.user_account', 'role') IS NULL
    ALTER TABLE dbo.user_account ADD role NVARCHAR(20) NULL;
GO

IF COL_LENGTH('dbo.user_account', 'create_time') IS NULL
    ALTER TABLE dbo.user_account ADD create_time DATETIME2 NOT NULL CONSTRAINT df_user_account_create_time DEFAULT SYSDATETIME();
GO

IF COL_LENGTH('dbo.user_account', 'major') IS NULL
    ALTER TABLE dbo.user_account ADD major NVARCHAR(100) NULL;
GO

IF COL_LENGTH('dbo.user_account', 'class_name') IS NULL
    ALTER TABLE dbo.user_account ADD class_name NVARCHAR(100) NULL;
GO

IF COL_LENGTH('dbo.user_account', 'student_no') IS NULL
    ALTER TABLE dbo.user_account ADD student_no NVARCHAR(50) NULL;
GO

IF COL_LENGTH('dbo.user_account', 'password_changed') IS NULL
    ALTER TABLE dbo.user_account ADD password_changed BIT NOT NULL CONSTRAINT df_user_account_password_changed DEFAULT 1;
GO

IF COL_LENGTH('dbo.user_account', 'import_batch') IS NULL
    ALTER TABLE dbo.user_account ADD import_batch NVARCHAR(100) NULL;
GO

SET QUOTED_IDENTIFIER ON;
GO

IF NOT EXISTS (
    SELECT 1
    FROM sys.indexes
    WHERE name = N'uk_user_account_username'
      AND object_id = OBJECT_ID(N'dbo.user_account')
)
AND NOT EXISTS (
    SELECT username
    FROM dbo.user_account
    GROUP BY username
    HAVING COUNT(*) > 1
)
BEGIN
    CREATE UNIQUE INDEX uk_user_account_username
    ON dbo.user_account(username);
END
GO


/* =========================
   2. 课程表 course
   ========================= */
IF OBJECT_ID(N'dbo.course', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.course (
        id INT IDENTITY(1,1) PRIMARY KEY,
        teacher_id INT NULL,
        course_name NVARCHAR(100) NOT NULL,
        class_name NVARCHAR(100) NULL,
        description NVARCHAR(MAX) NULL,
        create_time DATETIME2 NOT NULL DEFAULT SYSDATETIME()
    );
END
GO

IF COL_LENGTH('dbo.course', 'teacher_id') IS NULL
    ALTER TABLE dbo.course ADD teacher_id INT NULL;
GO

IF COL_LENGTH('dbo.course', 'course_name') IS NULL
    ALTER TABLE dbo.course ADD course_name NVARCHAR(100) NULL;
GO

IF COL_LENGTH('dbo.course', 'class_name') IS NULL
    ALTER TABLE dbo.course ADD class_name NVARCHAR(100) NULL;
GO

IF COL_LENGTH('dbo.course', 'description') IS NULL
    ALTER TABLE dbo.course ADD description NVARCHAR(MAX) NULL;
GO

IF COL_LENGTH('dbo.course', 'create_time') IS NULL
    ALTER TABLE dbo.course ADD create_time DATETIME2 NOT NULL CONSTRAINT df_course_create_time DEFAULT SYSDATETIME();
GO


/* =========================
   3. 作业表 homework
   ========================= */
IF OBJECT_ID(N'dbo.homework', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.homework (
        id INT IDENTITY(1,1) PRIMARY KEY,
        title NVARCHAR(100) NOT NULL,
        requirement NVARCHAR(MAX) NOT NULL,
        deadline DATETIME2 NOT NULL,
        teacher_id INT NOT NULL,
        course_id INT NULL,
        attachment_name NVARCHAR(255) NULL,
        attachment_path NVARCHAR(500) NULL,
        publish_time DATETIME2 NOT NULL DEFAULT SYSDATETIME()
    );
END
GO

IF COL_LENGTH('dbo.homework', 'title') IS NULL
    ALTER TABLE dbo.homework ADD title NVARCHAR(100) NULL;
GO

IF COL_LENGTH('dbo.homework', 'requirement') IS NULL
    ALTER TABLE dbo.homework ADD requirement NVARCHAR(MAX) NULL;
GO

IF COL_LENGTH('dbo.homework', 'deadline') IS NULL
    ALTER TABLE dbo.homework ADD deadline DATETIME2 NULL;
GO

IF COL_LENGTH('dbo.homework', 'teacher_id') IS NULL
    ALTER TABLE dbo.homework ADD teacher_id INT NULL;
GO

IF COL_LENGTH('dbo.homework', 'course_id') IS NULL
    ALTER TABLE dbo.homework ADD course_id INT NULL;
GO

IF COL_LENGTH('dbo.homework', 'attachment_name') IS NULL
    ALTER TABLE dbo.homework ADD attachment_name NVARCHAR(255) NULL;
GO

IF COL_LENGTH('dbo.homework', 'attachment_path') IS NULL
    ALTER TABLE dbo.homework ADD attachment_path NVARCHAR(500) NULL;
GO

IF COL_LENGTH('dbo.homework', 'publish_time') IS NULL
    ALTER TABLE dbo.homework ADD publish_time DATETIME2 NOT NULL CONSTRAINT df_homework_publish_time DEFAULT SYSDATETIME();
GO


/* =========================
   4. 作业提交表 submission
   ========================= */
IF OBJECT_ID(N'dbo.submission', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.submission (
        id INT IDENTITY(1,1) PRIMARY KEY,
        homework_id INT NOT NULL,
        student_id INT NOT NULL,
        file_name NVARCHAR(255) NULL,
        file_path NVARCHAR(500) NULL,
        submit_time DATETIME2 NULL,
        status NVARCHAR(30) NULL,
        score INT NULL,
        comment NVARCHAR(MAX) NULL,
        grade_time DATETIME2 NULL
    );
END
GO

IF COL_LENGTH('dbo.submission', 'homework_id') IS NULL
    ALTER TABLE dbo.submission ADD homework_id INT NULL;
GO

IF COL_LENGTH('dbo.submission', 'student_id') IS NULL
    ALTER TABLE dbo.submission ADD student_id INT NULL;
GO

IF COL_LENGTH('dbo.submission', 'file_name') IS NULL
    ALTER TABLE dbo.submission ADD file_name NVARCHAR(255) NULL;
GO

IF COL_LENGTH('dbo.submission', 'file_path') IS NULL
    ALTER TABLE dbo.submission ADD file_path NVARCHAR(500) NULL;
GO

IF COL_LENGTH('dbo.submission', 'submit_time') IS NULL
    ALTER TABLE dbo.submission ADD submit_time DATETIME2 NULL;
GO

IF COL_LENGTH('dbo.submission', 'status') IS NULL
    ALTER TABLE dbo.submission ADD status NVARCHAR(30) NULL;
GO

IF COL_LENGTH('dbo.submission', 'score') IS NULL
    ALTER TABLE dbo.submission ADD score INT NULL;
GO

IF COL_LENGTH('dbo.submission', 'comment') IS NULL
    ALTER TABLE dbo.submission ADD comment NVARCHAR(MAX) NULL;
GO

IF COL_LENGTH('dbo.submission', 'grade_time') IS NULL
    ALTER TABLE dbo.submission ADD grade_time DATETIME2 NULL;
GO

IF NOT EXISTS (
    SELECT 1
    FROM sys.indexes
    WHERE name = N'idx_submission_homework_student'
      AND object_id = OBJECT_ID(N'dbo.submission')
)
BEGIN
    CREATE INDEX idx_submission_homework_student
    ON dbo.submission(homework_id, student_id);
END
GO


/* =========================
   5. 服务器日志表 server_log
   ========================= */
IF OBJECT_ID(N'dbo.server_log', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.server_log (
        id INT IDENTITY(1,1) PRIMARY KEY,
        user_id INT NULL,
        username NVARCHAR(50) NULL,
        real_name NVARCHAR(50) NULL,
        role NVARCHAR(20) NULL,
        action NVARCHAR(100) NULL,
        operation NVARCHAR(100) NULL,
        log_type NVARCHAR(50) NULL,
        content NVARCHAR(MAX) NULL,
        detail NVARCHAR(MAX) NULL,
        description NVARCHAR(MAX) NULL,
        ip_address NVARCHAR(100) NULL,
        create_time DATETIME2 NOT NULL DEFAULT SYSDATETIME()
    );
END
GO

IF COL_LENGTH('dbo.server_log', 'user_id') IS NULL
    ALTER TABLE dbo.server_log ADD user_id INT NULL;
GO

IF COL_LENGTH('dbo.server_log', 'username') IS NULL
    ALTER TABLE dbo.server_log ADD username NVARCHAR(50) NULL;
GO

IF COL_LENGTH('dbo.server_log', 'real_name') IS NULL
    ALTER TABLE dbo.server_log ADD real_name NVARCHAR(50) NULL;
GO

IF COL_LENGTH('dbo.server_log', 'role') IS NULL
    ALTER TABLE dbo.server_log ADD role NVARCHAR(20) NULL;
GO

IF COL_LENGTH('dbo.server_log', 'action') IS NULL
    ALTER TABLE dbo.server_log ADD action NVARCHAR(100) NULL;
GO

IF COL_LENGTH('dbo.server_log', 'operation') IS NULL
    ALTER TABLE dbo.server_log ADD operation NVARCHAR(100) NULL;
GO

IF COL_LENGTH('dbo.server_log', 'log_type') IS NULL
    ALTER TABLE dbo.server_log ADD log_type NVARCHAR(50) NULL;
GO

IF COL_LENGTH('dbo.server_log', 'content') IS NULL
    ALTER TABLE dbo.server_log ADD content NVARCHAR(MAX) NULL;
GO

IF COL_LENGTH('dbo.server_log', 'detail') IS NULL
    ALTER TABLE dbo.server_log ADD detail NVARCHAR(MAX) NULL;
GO

IF COL_LENGTH('dbo.server_log', 'description') IS NULL
    ALTER TABLE dbo.server_log ADD description NVARCHAR(MAX) NULL;
GO

IF COL_LENGTH('dbo.server_log', 'ip_address') IS NULL
    ALTER TABLE dbo.server_log ADD ip_address NVARCHAR(100) NULL;
GO

IF COL_LENGTH('dbo.server_log', 'create_time') IS NULL
    ALTER TABLE dbo.server_log ADD create_time DATETIME2 NOT NULL CONSTRAINT df_server_log_create_time DEFAULT SYSDATETIME();
GO
