# 开放平台完整解决方案

## 📋 项目概述

这是一个基于 Spring Cloud Gateway 构建的完整开放平台解决方案，让您可以轻松地将现有的 Java API 接口转换为开放平台，提供给第三方开发者使用。

## ✨ 核心功能

### 1. API 网关
- ✅ 请求路由和转发
- ✅ API Key 认证
- ✅ 请求签名验证
- ✅ 跨域支持 (CORS)

### 2. 限流和配额管理
- ✅ 每分钟请求次数限制
- ✅ 每日请求配额控制
- ✅ 基于 Redis 的分布式限流
- ✅ 灵活的配额配置

### 3. 开发者管理
- ✅ 开发者注册和认证
- ✅ 应用创建和管理
- ✅ API Key 生成和吊销
- ✅ 使用情况统计

### 4. 监控和日志
- ✅ API 调用日志记录
- ✅ 性能指标统计
- ✅ 错误追踪
- ✅ 配额使用监控

### 5. 开发者门户
- ✅ 可视化控制台
- ✅ API 文档
- ✅ 在线测试工具
- ✅ 使用统计展示

## 🏗️ 架构设计

```
┌──────────────────────────────────────────────────────────┐
│                    第三方开发者应用                         │
└───────────────────────┬──────────────────────────────────┘
                        │ HTTP + API Key
                        ↓
┌──────────────────────────────────────────────────────────┐
│              Spring Cloud Gateway (端口: 9000)            │
│  ┌────────────────────────────────────────────────────┐  │
│  │  1. API Key 认证过滤器                              │  │
│  │  2. 限流过滤器 (Guava RateLimiter + Redis)         │  │
│  │  3. 日志记录过滤器                                  │  │
│  └────────────────────────────────────────────────────┘  │
└───────────────────────┬──────────────────────────────────┘
                        │ 转发请求
                        ↓
┌──────────────────────────────────────────────────────────┐
│                您的 Java API 后端 (端口: 8080)            │
│               (现有的业务 API 接口)                        │
└──────────────────────────────────────────────────────────┘

┌──────────────────────────────────────────────────────────┐
│              开发者管理系统 (REST API)                     │
│  • 开发者注册/登录                                          │
│  • 应用管理                                                │
│  • API Key 管理                                           │
│  • 统计分析                                                │
└──────────────────────────────────────────────────────────┘

┌──────────────────────────────────────────────────────────┐
│           开发者门户 (前端，端口: 80)                       │
│  • 开发者控制台                                             │
│  • API 文档                                                │
│  • 在线测试                                                │
└──────────────────────────────────────────────────────────┘
```

## 📁 项目结构

```
open-platform-backend/
├── src/main/java/com/yourcompany/openplatform/
│   ├── OpenPlatformApplication.java        # 主应用
│   ├── config/                             # 配置类
│   │   ├── SecurityConfig.java            # Spring Security 配置
│   │   └── RedisConfig.java               # Redis 配置
│   ├── entity/                            # 实体类
│   │   ├── Developer.java                 # 开发者
│   │   ├── Application.java               # 应用
│   │   ├── ApiKey.java                    # API Key
│   │   └── ApiCallLog.java                # 调用日志
│   ├── repository/                        # 数据访问层
│   ├── service/                           # 业务逻辑层
│   │   ├── DeveloperService.java         # 开发者服务
│   │   ├── ApplicationService.java       # 应用服务
│   │   ├── ApiKeyService.java            # API Key 服务
│   │   └── RateLimitService.java         # 限流服务
│   ├── controller/                        # 控制器
│   │   ├── DeveloperController.java      # 开发者 API
│   │   ├── ApplicationController.java    # 应用 API
│   │   └── ApiKeyController.java         # API Key API
│   ├── filter/                            # 过滤器
│   │   ├── ApiKeyAuthenticationFilter.java  # 认证过滤器
│   │   └── ApiLoggingFilter.java           # 日志过滤器
│   └── dto/                               # 数据传输对象
├── src/main/resources/
│   ├── application.yml                    # 应用配置
│   └── db/schema.sql                      # 数据库初始化脚本
└── pom.xml                                # Maven 配置

developer-portal-frontend/                  # 前端开发者门户
├── index.html                             # 主页面
└── app.js                                 # 前端逻辑

文档/
├── OPEN_PLATFORM_DESIGN.md               # 架构设计文档
├── API_DOCUMENTATION.md                  # API 使用文档
├── DEPLOYMENT_GUIDE.md                   # 部署指南
└── README_OPEN_PLATFORM.md               # 项目说明（本文件）
```

## 🚀 快速开始

### 1. 环境准备

确保已安装：
- Java 17+
- Maven 3.8+
- MySQL 8.0+
- Redis 6.0+

### 2. 初始化数据库

```bash
mysql -u root -p < open-platform-backend/src/main/resources/db/schema.sql
```

### 3. 配置应用

编辑 `application.yml`，修改数据库和 Redis 连接信息，以及您的 Java API 后端地址：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/open_platform
    username: root
    password: your_password
  
  cloud:
    gateway:
      routes:
        - id: java_api_route
          uri: http://localhost:8080  # 修改为您的 Java API 地址
```

### 4. 启动应用

```bash
cd open-platform-backend
mvn spring-boot:run
```

应用将在 `http://localhost:9000` 启动

### 5. 访问开发者门户

用浏览器打开 `developer-portal-frontend/index.html`

## 📝 使用示例

### 1. 注册开发者

访问开发者门户，注册新账号：
```
用户名: developer1
邮箱: developer1@example.com
密码: password123
```

### 2. 创建应用

登录后创建应用：
```
应用名称: My App
应用类型: Web
```

### 3. 生成 API Key

在应用详情中生成 API Key，会得到：
```
API Key: abc123...
API Secret: xyz789...
```

### 4. 调用 API

```bash
# 假设您的原始 API 是：http://localhost:8080/users
# 现在通过开放平台调用：

curl -H "X-API-Key: abc123..." \
     http://localhost:9000/api/users
```

## 🔧 配置说明

### 路由配置

在 `application.yml` 中配置路由规则：

```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: java_api_route
          uri: http://your-backend:8080
          predicates:
            - Path=/api/**
          filters:
            - StripPrefix=1  # 去除 /api 前缀
```

这样：
- 请求 `/api/users` → 转发到 `http://your-backend:8080/users`
- 请求 `/api/orders/123` → 转发到 `http://your-backend:8080/orders/123`

### 限流配置

```yaml
open-platform:
  rate-limit:
    default-limit: 1000      # 默认每分钟1000次
    default-daily-quota: 10000  # 默认每天10000次
```

## 📊 数据库表结构

### developers (开发者表)
- 存储开发者账号信息
- 包含用户名、邮箱、密码、状态等

### applications (应用表)
- 存储开发者创建的应用
- 一个开发者可以有多个应用

### api_keys (API Key 表)
- 存储生成的 API Key
- 包含限流配置、配额设置等

### api_call_logs (API 调用日志表)
- 记录所有 API 调用
- 用于统计和监控

## 🔐 安全特性

1. **API Key 认证**
   - 每个请求必须携带有效的 API Key
   - Key 无效或过期会被拒绝

2. **密码加密**
   - 使用 BCrypt 加密存储密码

3. **限流保护**
   - 防止恶意请求
   - 保护后端 API

4. **日志审计**
   - 记录所有 API 调用
   - 可追踪异常行为

## 📈 监控和统计

### 实时监控
- API 调用次数
- 成功/失败率
- 响应时间
- 配额使用情况

### 统计报表
- 每日调用量
- Top 接口排行
- 开发者活跃度
- 错误分析

## 🛠️ 扩展功能

### 已实现
✅ API Key 认证  
✅ 限流和配额  
✅ 日志记录  
✅ 开发者管理  
✅ 应用管理  

### 可扩展（参考设计文档）
- [ ] OAuth 2.0 认证
- [ ] JWT Token 支持
- [ ] Webhook 回调
- [ ] SDK 自动生成
- [ ] 计费系统
- [ ] IP 白名单
- [ ] 请求签名验证
- [ ] API 版本管理

## 🐳 Docker 部署

使用 Docker Compose 一键部署：

```bash
docker-compose up -d
```

包含的服务：
- MySQL (数据库)
- Redis (缓存和限流)
- Gateway (API 网关)
- Nginx (前端服务器)

## 📚 文档

- [架构设计文档](OPEN_PLATFORM_DESIGN.md) - 详细的架构设计和技术选型
- [API 使用文档](API_DOCUMENTATION.md) - 完整的 API 文档和 SDK 示例
- [部署指南](DEPLOYMENT_GUIDE.md) - 详细的部署步骤和配置说明

## 🤝 贡献

欢迎提交 Issue 和 Pull Request！

## 📄 许可证

MIT License

## 💬 联系方式

- 技术支持: support@yourplatform.com
- 文档: https://docs.yourplatform.com

---

**祝您使用愉快！如有问题请查看文档或联系技术支持。**
