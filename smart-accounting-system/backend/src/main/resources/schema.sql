-- Smart Accounting System Database Schema
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

CREATE DATABASE IF NOT EXISTS smart_accounting DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE smart_accounting;

-- User Table
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT 'Username',
    password VARCHAR(100) NOT NULL COMMENT 'Password',
    nickname VARCHAR(50) COMMENT 'Nickname',
    avatar VARCHAR(255) COMMENT 'Avatar URL',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT 'Create Time',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Update Time',
    deleted TINYINT DEFAULT 0 COMMENT 'Deleted Flag',
    INDEX idx_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='User Table';

-- Category Table
CREATE TABLE IF NOT EXISTS category (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT 'User ID',
    name VARCHAR(50) NOT NULL COMMENT 'Category Name',
    icon VARCHAR(50) COMMENT 'Icon',
    type TINYINT NOT NULL COMMENT 'Type: 1-Income 2-Expense',
    sort_order INT DEFAULT 0 COMMENT 'Sort Order',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT 'Create Time',
    deleted TINYINT DEFAULT 0 COMMENT 'Deleted Flag',
    INDEX idx_user_type (user_id, type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Category Table';

-- Account Record Table
CREATE TABLE IF NOT EXISTS account_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT 'User ID',
    category_id BIGINT NOT NULL COMMENT 'Category ID',
    amount DECIMAL(12,2) NOT NULL COMMENT 'Amount',
    type TINYINT NOT NULL COMMENT 'Type: 1-Income 2-Expense',
    remark VARCHAR(200) COMMENT 'Remark',
    record_date DATE NOT NULL COMMENT 'Record Date',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT 'Create Time',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Update Time',
    deleted TINYINT DEFAULT 0 COMMENT 'Deleted Flag',
    INDEX idx_user_date (user_id, record_date),
    INDEX idx_user_type (user_id, type),
    INDEX idx_category (category_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Account Record Table';

-- Budget Table
CREATE TABLE IF NOT EXISTS budget (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT 'User ID',
    category_id BIGINT NULL COMMENT 'Category ID, NULL for total budget',
    amount DECIMAL(12,2) NOT NULL COMMENT 'Budget Amount',
    budget_month VARCHAR(7) NOT NULL COMMENT 'Budget Month, e.g., 2024-01',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT 'Create Time',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Update Time',
    deleted TINYINT DEFAULT 0 COMMENT 'Deleted Flag',
    UNIQUE KEY uk_user_month_category (user_id, budget_month, category_id),
    INDEX idx_user_month (user_id, budget_month)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Budget Table';
