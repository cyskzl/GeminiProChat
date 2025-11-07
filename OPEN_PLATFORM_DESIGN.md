# 开放平台架构设计方案

## 一、系统架构概述

### 1.1 整体架构图

```
┌─────────────────┐
│  第三方开发者    │
└────────┬────────┘
         │ API Key
         ↓
┌─────────────────────────────────────────┐
│         开放平台 (API Gateway)           │
│  ┌─────────────────────────────────┐   │
│  │  1. API Key 认证                 │   │
│  │  2. 限流/配额管理                 │   │
│  │  3. 请求签名验证                  │   │
│  │  4. 日志记录                      │   │
│  │  5. 监控统计                      │   │
│  └─────────────────────────────────┘   │
└────────┬────────────────────────────────┘
         │
         ↓
┌─────────────────────────────────────────┐
│         您的 Java API 后端               │
│  (现有的业务 API 接口)                   │
└─────────────────────────────────────────┘
```

### 1.2 核心模块

1. **API 网关层** - 请求路由、认证、限流
2. **开发者管理系统** - 开发者注册、应用管理、API Key 生成
3. **API 文档系统** - 自动生成 API 文档、在线测试
4. **监控分析系统** - API 调用统计、计费、告警
5. **SDK 生成工具** - 自动生成多语言 SDK

## 二、技术选型建议

### 2.1 API 网关

**选项 1: Spring Cloud Gateway (推荐)**
- 优点：与 Java 后端无缝集成，性能好
- 适合：已有 Spring Boot 项目

**选项 2: Kong**
- 优点：功能完善，插件丰富
- 适合：微服务架构，多语言后端

**选项 3: 自研网关**
- 优点：完全可控，轻量级
- 适合：简单场景，快速上线

### 2.2 认证方案

1. **API Key 认证** (最简单，推荐起步)
   - Header: `X-API-Key: your_api_key`
   - 适合简单场景

2. **OAuth 2.0** (标准方案)
   - 适合需要用户授权的场景
   - 支持多种授权模式

3. **JWT Token**
   - 无状态认证
   - 适合分布式系统

### 2.3 限流方案

1. **令牌桶算法** (Token Bucket)
2. **漏桶算法** (Leaky Bucket)
3. **滑动窗口算法** (Sliding Window)

实现工具：
- Guava RateLimiter
- Resilience4j
- Redis + Lua 脚本

## 三、数据库设计

### 3.1 核心表结构

```sql
-- 开发者表
CREATE TABLE developers (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    company_name VARCHAR(100),
    status ENUM('active', 'suspended', 'pending') DEFAULT 'pending',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 应用表
CREATE TABLE applications (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    developer_id BIGINT NOT NULL,
    app_name VARCHAR(100) NOT NULL,
    app_description TEXT,
    app_type ENUM('web', 'mobile', 'server') NOT NULL,
    status ENUM('active', 'inactive') DEFAULT 'active',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (developer_id) REFERENCES developers(id)
);

-- API Key 表
CREATE TABLE api_keys (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    app_id BIGINT NOT NULL,
    api_key VARCHAR(64) UNIQUE NOT NULL,
    api_secret VARCHAR(64) NOT NULL,
    rate_limit INT DEFAULT 1000,  -- 每分钟请求数
    daily_quota INT DEFAULT 10000,  -- 每日配额
    status ENUM('active', 'revoked', 'expired') DEFAULT 'active',
    expired_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (app_id) REFERENCES applications(id),
    INDEX idx_api_key (api_key)
);

-- API 调用日志表
CREATE TABLE api_call_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    api_key_id BIGINT NOT NULL,
    endpoint VARCHAR(255) NOT NULL,
    method VARCHAR(10) NOT NULL,
    status_code INT NOT NULL,
    response_time INT,  -- 毫秒
    request_ip VARCHAR(45),
    user_agent TEXT,
    error_message TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (api_key_id) REFERENCES api_keys(id),
    INDEX idx_api_key_time (api_key_id, created_at),
    INDEX idx_created_at (created_at)
);

-- 配额使用统计表
CREATE TABLE quota_usage (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    api_key_id BIGINT NOT NULL,
    usage_date DATE NOT NULL,
    request_count INT DEFAULT 0,
    success_count INT DEFAULT 0,
    error_count INT DEFAULT 0,
    UNIQUE KEY uk_key_date (api_key_id, usage_date),
    FOREIGN KEY (api_key_id) REFERENCES api_keys(id)
);
```

## 四、实施步骤

### 阶段一：基础认证 (1-2周)

1. 创建开发者注册/登录系统
2. 实现 API Key 生成和管理
3. 添加基础的 API Key 认证中间件
4. 测试认证流程

### 阶段二：API 网关 (2-3周)

1. 部署 API 网关 (Spring Cloud Gateway / Kong)
2. 配置路由规则，代理到 Java 后端
3. 集成认证模块
4. 添加请求/响应日志

### 阶段三：限流和监控 (1-2周)

1. 实现限流算法
2. 添加配额管理
3. 实现 API 调用统计
4. 创建监控面板

### 阶段四：开发者门户 (2-3周)

1. 创建开发者控制台
2. API 文档自动生成
3. 在线 API 测试工具
4. 使用统计展示

### 阶段五：高级功能 (可选)

1. OAuth 2.0 支持
2. SDK 自动生成
3. Webhook 支持
4. 计费系统

## 五、安全建议

1. **HTTPS 必须** - 所有 API 必须使用 HTTPS
2. **签名验证** - 关键接口添加请求签名
3. **IP 白名单** - 可选的 IP 限制
4. **敏感数据脱敏** - 日志中不记录敏感信息
5. **定期审计** - 定期检查异常调用
6. **密钥轮换** - 支持 API Key 定期更换

## 六、监控指标

1. **调用量** - QPS、TPS
2. **成功率** - 成功/失败比例
3. **响应时间** - P50、P95、P99
4. **错误率** - 各类错误统计
5. **配额使用** - 各开发者使用情况

## 七、快速开始示例

下面我将提供具体的代码实现，包括：
- Spring Boot API Gateway 实现
- API Key 认证服务
- 开发者管理 API
- 前端开发者控制台
