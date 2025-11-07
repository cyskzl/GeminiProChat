# 开放平台部署指南

## 系统要求

### 软件要求
- Java 17+
- Maven 3.8+
- MySQL 8.0+
- Redis 6.0+
- Node.js 16+ (用于前端开发者门户)

### 硬件要求（最低配置）
- CPU: 2核
- 内存: 4GB
- 硬盘: 20GB

## 部署步骤

### 1. 准备环境

#### 安装 MySQL
```bash
# Ubuntu/Debian
sudo apt-get install mysql-server

# CentOS/RHEL
sudo yum install mysql-server

# 启动 MySQL
sudo systemctl start mysql
sudo systemctl enable mysql
```

#### 安装 Redis
```bash
# Ubuntu/Debian
sudo apt-get install redis-server

# CentOS/RHEL
sudo yum install redis

# 启动 Redis
sudo systemctl start redis
sudo systemctl enable redis
```

### 2. 初始化数据库

```bash
# 登录 MySQL
mysql -u root -p

# 执行初始化脚本
source /path/to/open-platform-backend/src/main/resources/db/schema.sql
```

### 3. 配置应用

编辑 `src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/open_platform?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
    username: your_mysql_username
    password: your_mysql_password
  
  data:
    redis:
      host: localhost
      port: 6379
      password: your_redis_password  # 如果Redis设置了密码
  
  cloud:
    gateway:
      routes:
        - id: java_api_route
          uri: http://your-backend-host:8080  # 修改为您的Java API地址
          predicates:
            - Path=/api/**
          filters:
            - StripPrefix=1

open-platform:
  jwt:
    secret: your-secret-key-change-this-in-production-make-it-long-and-random
```

### 4. 编译项目

```bash
cd open-platform-backend
mvn clean package -DskipTests
```

### 5. 运行应用

#### 开发环境
```bash
mvn spring-boot:run
```

#### 生产环境
```bash
java -jar target/open-platform-1.0.0-SNAPSHOT.jar \
  --spring.profiles.active=prod \
  --server.port=9000
```

### 6. 部署前端开发者门户

#### 使用 Nginx
```bash
# 安装 Nginx
sudo apt-get install nginx

# 复制前端文件
sudo cp -r developer-portal-frontend /var/www/html/developer-portal

# 配置 Nginx
sudo nano /etc/nginx/sites-available/developer-portal
```

Nginx 配置：
```nginx
server {
    listen 80;
    server_name developer.yourplatform.com;
    
    root /var/www/html/developer-portal;
    index index.html;
    
    location / {
        try_files $uri $uri/ /index.html;
    }
    
    # 代理 API 请求
    location /admin/ {
        proxy_pass http://localhost:9000;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    }
}
```

```bash
# 启用配置
sudo ln -s /etc/nginx/sites-available/developer-portal /etc/nginx/sites-enabled/
sudo nginx -t
sudo systemctl reload nginx
```

### 7. 配置 HTTPS（生产环境必须）

使用 Let's Encrypt：
```bash
# 安装 Certbot
sudo apt-get install certbot python3-certbot-nginx

# 获取证书
sudo certbot --nginx -d api.yourplatform.com
sudo certbot --nginx -d developer.yourplatform.com

# 自动续期
sudo certbot renew --dry-run
```

### 8. 配置系统服务

创建 systemd 服务文件：
```bash
sudo nano /etc/systemd/system/open-platform.service
```

内容：
```ini
[Unit]
Description=Open Platform API Gateway
After=syslog.target network.target mysql.service redis.service

[Service]
User=ubuntu
WorkingDirectory=/opt/open-platform
ExecStart=/usr/bin/java -jar /opt/open-platform/open-platform-1.0.0-SNAPSHOT.jar
SuccessExitStatus=143
TimeoutStopSec=10
Restart=on-failure
RestartSec=5

[Install]
WantedBy=multi-user.target
```

启动服务：
```bash
sudo systemctl daemon-reload
sudo systemctl start open-platform
sudo systemctl enable open-platform
sudo systemctl status open-platform
```

## Docker 部署（推荐）

### 1. 创建 Dockerfile

```dockerfile
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

COPY target/open-platform-1.0.0-SNAPSHOT.jar app.jar

EXPOSE 9000

ENTRYPOINT ["java", "-jar", "app.jar"]
```

### 2. 创建 docker-compose.yml

```yaml
version: '3.8'

services:
  mysql:
    image: mysql:8.0
    container_name: open-platform-mysql
    environment:
      MYSQL_ROOT_PASSWORD: rootpassword
      MYSQL_DATABASE: open_platform
    ports:
      - "3306:3306"
    volumes:
      - mysql-data:/var/lib/mysql
      - ./src/main/resources/db/schema.sql:/docker-entrypoint-initdb.d/schema.sql
    networks:
      - open-platform-network

  redis:
    image: redis:7-alpine
    container_name: open-platform-redis
    ports:
      - "6379:6379"
    networks:
      - open-platform-network

  gateway:
    build: .
    container_name: open-platform-gateway
    depends_on:
      - mysql
      - redis
    ports:
      - "9000:9000"
    environment:
      SPRING_DATASOURCE_URL: jdbc:mysql://mysql:3306/open_platform?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
      SPRING_DATASOURCE_USERNAME: root
      SPRING_DATASOURCE_PASSWORD: rootpassword
      SPRING_REDIS_HOST: redis
      SPRING_REDIS_PORT: 6379
    networks:
      - open-platform-network

  nginx:
    image: nginx:alpine
    container_name: open-platform-nginx
    ports:
      - "80:80"
    volumes:
      - ./developer-portal-frontend:/usr/share/nginx/html
      - ./nginx.conf:/etc/nginx/conf.d/default.conf
    depends_on:
      - gateway
    networks:
      - open-platform-network

volumes:
  mysql-data:

networks:
  open-platform-network:
    driver: bridge
```

### 3. 部署

```bash
# 构建镜像
docker-compose build

# 启动服务
docker-compose up -d

# 查看日志
docker-compose logs -f gateway

# 停止服务
docker-compose down
```

## 监控和维护

### 1. 健康检查

```bash
# 检查应用状态
curl http://localhost:9000/actuator/health

# 检查 MySQL
mysql -u root -p -e "SELECT 1"

# 检查 Redis
redis-cli ping
```

### 2. 日志管理

```bash
# 查看应用日志
journalctl -u open-platform -f

# 或使用 Docker
docker-compose logs -f gateway
```

### 3. 数据备份

```bash
# MySQL 备份
mysqldump -u root -p open_platform > backup_$(date +%Y%m%d).sql

# 恢复
mysql -u root -p open_platform < backup_20240101.sql
```

### 4. 性能监控

推荐使用：
- Prometheus + Grafana (指标监控)
- ELK Stack (日志分析)
- Spring Boot Admin (应用监控)

## 常见问题

### Q: 连接数据库失败
```
检查：
1. MySQL 是否正常运行
2. 数据库用户名密码是否正确
3. 防火墙是否开放 3306 端口
4. 时区设置是否正确
```

### Q: Redis 连接失败
```
检查：
1. Redis 是否正常运行
2. Redis 密码配置是否正确
3. 防火墙是否开放 6379 端口
```

### Q: 应用无法访问后端 API
```
检查：
1. application.yml 中的路由配置是否正确
2. 后端 API 服务是否正常运行
3. 网络连通性是否正常
```

## 性能优化

### 1. JVM 参数优化

```bash
java -jar \
  -Xms2g -Xmx2g \
  -XX:+UseG1GC \
  -XX:MaxGCPauseMillis=200 \
  -XX:+HeapDumpOnOutOfMemoryError \
  -XX:HeapDumpPath=/var/log/open-platform/ \
  app.jar
```

### 2. MySQL 优化

```sql
-- 查看慢查询
SHOW VARIABLES LIKE 'slow_query_log';

-- 优化查询
EXPLAIN SELECT * FROM api_call_logs WHERE api_key_id = 1;

-- 添加索引
CREATE INDEX idx_custom ON api_call_logs(column_name);
```

### 3. Redis 优化

```bash
# 配置最大内存
redis-cli CONFIG SET maxmemory 2gb
redis-cli CONFIG SET maxmemory-policy allkeys-lru
```

## 安全加固

1. ✅ 使用强密码
2. ✅ 启用防火墙
3. ✅ 配置 HTTPS
4. ✅ 定期更新系统和依赖
5. ✅ 限制数据库远程访问
6. ✅ 启用审计日志
7. ✅ 配置访问控制

## 支持

如有问题，请联系技术支持团队。
