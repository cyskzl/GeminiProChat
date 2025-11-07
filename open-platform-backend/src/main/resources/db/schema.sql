-- 开放平台数据库初始化脚本

-- 创建数据库
CREATE DATABASE IF NOT EXISTS open_platform DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE open_platform;

-- 开发者表
CREATE TABLE IF NOT EXISTS developers (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '开发者ID',
    username VARCHAR(50) UNIQUE NOT NULL COMMENT '用户名',
    email VARCHAR(100) UNIQUE NOT NULL COMMENT '邮箱',
    password_hash VARCHAR(255) NOT NULL COMMENT '密码哈希',
    company_name VARCHAR(100) COMMENT '公司名称',
    status ENUM('ACTIVE', 'SUSPENDED', 'PENDING') DEFAULT 'PENDING' COMMENT '状态',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='开发者表';

-- 应用表
CREATE TABLE IF NOT EXISTS applications (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '应用ID',
    developer_id BIGINT NOT NULL COMMENT '开发者ID',
    app_name VARCHAR(100) NOT NULL COMMENT '应用名称',
    app_description TEXT COMMENT '应用描述',
    app_type ENUM('WEB', 'MOBILE', 'SERVER') NOT NULL COMMENT '应用类型',
    status ENUM('ACTIVE', 'INACTIVE') DEFAULT 'ACTIVE' COMMENT '状态',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (developer_id) REFERENCES developers(id) ON DELETE CASCADE,
    INDEX idx_developer (developer_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='应用表';

-- API Key 表
CREATE TABLE IF NOT EXISTS api_keys (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    app_id BIGINT NOT NULL COMMENT '应用ID',
    api_key VARCHAR(64) UNIQUE NOT NULL COMMENT 'API Key',
    api_secret VARCHAR(64) NOT NULL COMMENT 'API Secret',
    rate_limit INT DEFAULT 1000 COMMENT '每分钟请求数限制',
    daily_quota INT DEFAULT 10000 COMMENT '每日配额',
    status ENUM('ACTIVE', 'REVOKED', 'EXPIRED') DEFAULT 'ACTIVE' COMMENT '状态',
    expired_at TIMESTAMP NULL COMMENT '过期时间',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (app_id) REFERENCES applications(id) ON DELETE CASCADE,
    INDEX idx_api_key (api_key),
    INDEX idx_app_id (app_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='API Key表';

-- API 调用日志表
CREATE TABLE IF NOT EXISTS api_call_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID',
    api_key_id BIGINT NOT NULL COMMENT 'API Key ID',
    endpoint VARCHAR(255) NOT NULL COMMENT '接口路径',
    method VARCHAR(10) NOT NULL COMMENT 'HTTP方法',
    status_code INT NOT NULL COMMENT 'HTTP状态码',
    response_time INT COMMENT '响应时间(毫秒)',
    request_ip VARCHAR(45) COMMENT '请求IP',
    user_agent TEXT COMMENT 'User Agent',
    error_message TEXT COMMENT '错误信息',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_api_key_time (api_key_id, created_at),
    INDEX idx_created_at (created_at),
    INDEX idx_endpoint (endpoint),
    INDEX idx_status_code (status_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='API调用日志表';

-- 配额使用统计表
CREATE TABLE IF NOT EXISTS quota_usage (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    api_key_id BIGINT NOT NULL COMMENT 'API Key ID',
    usage_date DATE NOT NULL COMMENT '使用日期',
    request_count INT DEFAULT 0 COMMENT '请求总数',
    success_count INT DEFAULT 0 COMMENT '成功次数',
    error_count INT DEFAULT 0 COMMENT '失败次数',
    UNIQUE KEY uk_key_date (api_key_id, usage_date),
    FOREIGN KEY (api_key_id) REFERENCES api_keys(id) ON DELETE CASCADE,
    INDEX idx_usage_date (usage_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='配额使用统计表';

-- 插入测试数据（可选）
-- 密码是 'password123' 的 BCrypt 哈希
INSERT INTO developers (username, email, password_hash, company_name, status) VALUES
('testuser', 'test@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Test Company', 'ACTIVE');
