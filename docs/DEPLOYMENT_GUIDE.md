# 部署指南

## 📋 部署前准备

### 系统要求
- 操作系统：Linux (推荐 Ubuntu 20.04+) 或 Windows Server
- CPU：2核心以上
- 内存：4GB以上
- 硬盘：20GB以上

### 软件要求
- Java 8+
- Maven 3.6+
- Node.js 16+
- MySQL 8.0
- Redis 6.0+
- Nginx (可选，用于反向代理)

---

## 🔧 环境配置

### 1. 安装Java

```bash
# Ubuntu
sudo apt update
sudo apt install openjdk-8-jdk

# 验证安装
java -version
```

### 2. 安装Maven

```bash
# Ubuntu
sudo apt install maven

# 验证安装
mvn -version
```

### 3. 安装Node.js

```bash
# Ubuntu
curl -fsSL https://deb.nodesource.com/setup_16.x | sudo -E bash -
sudo apt install -y nodejs

# 验证安装
node -v
npm -v
```

### 4. 安装MySQL

```bash
# Ubuntu
sudo apt install mysql-server

# 启动MySQL
sudo systemctl start mysql
sudo systemctl enable mysql

# 安全配置
sudo mysql_secure_installation
```

### 5. 安装Redis

```bash
# Ubuntu
sudo apt install redis-server

# 启动Redis
sudo systemctl start redis
sudo systemctl enable redis

# 验证安装
redis-cli ping
```

---

## 🗄️ 数据库配置

### 1. 创建数据库

```bash
mysql -u root -p
```

```sql
-- 创建数据库
CREATE DATABASE learning_checkin_optimized 
CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

-- 创建用户（生产环境）
CREATE USER 'checkin_user'@'localhost' IDENTIFIED BY 'strong_password_here';
GRANT ALL PRIVILEGES ON learning_checkin_optimized.* TO 'checkin_user'@'localhost';
FLUSH PRIVILEGES;

EXIT;
```

### 2. 导入数据库结构

```bash
mysql -u checkin_user -p learning_checkin_optimized < docs/sql/optimized_full_schema.sql
```

---

## 🔐 安全配置

### 1. 生成强密钥

```bash
# 生成32字节随机密钥
openssl rand -base64 32
```

### 2. 配置环境变量

```bash
# 编辑环境变量文件
sudo nano /etc/environment

# 添加以下内容
JWT_SECRET="your-generated-secret-key-here"
DB_PASSWORD="your-database-password"
REDIS_PASSWORD="your-redis-password"  # 如果Redis设置了密码

# 使环境变量生效
source /etc/environment
```

### 3. 配置Redis密码（可选）

```bash
# 编辑Redis配置
sudo nano /etc/redis/redis.conf

# 找到并修改
requirepass your-redis-password

# 重启Redis
sudo systemctl restart redis
```

---

## 🚀 后端部署

### 1. 上传代码

```bash
# 使用git克隆
git clone https://github.com/yourusername/learning-checkin.git
cd learning-checkin

# 或使用scp上传
scp -r ./backend user@server:/opt/learning-checkin/
```

### 2. 修改配置

```bash
cd backend
nano src/main/resources/application.yml
```

```yaml
server:
  port: 8081

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/learning_checkin_optimized
    username: checkin_user
    password: ${DB_PASSWORD}
  redis:
    host: localhost
    port: 6379
    password: ${REDIS_PASSWORD}  # 如果有密码

jwt:
  secret: ${JWT_SECRET}
```

### 3. 编译打包

```bash
mvn clean package -DskipTests
```

### 4. 运行后端

#### 方式1：直接运行（开发环境）

```bash
java -jar target/learning-checkin-0.0.1-SNAPSHOT.jar
```

#### 方式2：使用systemd（生产环境推荐）

创建服务文件：

```bash
sudo nano /etc/systemd/system/learning-checkin.service
```

```ini
[Unit]
Description=Learning Check-in System Backend
After=mysql.service redis.service

[Service]
Type=simple
User=www-data
WorkingDirectory=/opt/learning-checkin/backend
ExecStart=/usr/bin/java -jar /opt/learning-checkin/backend/target/learning-checkin-0.0.1-SNAPSHOT.jar
Restart=on-failure
RestartSec=10
StandardOutput=syslog
StandardError=syslog
SyslogIdentifier=learning-checkin

Environment="JWT_SECRET=your-secret-key"
Environment="DB_PASSWORD=your-db-password"

[Install]
WantedBy=multi-user.target
```

启动服务：

```bash
sudo systemctl daemon-reload
sudo systemctl start learning-checkin
sudo systemctl enable learning-checkin

# 查看状态
sudo systemctl status learning-checkin

# 查看日志
sudo journalctl -u learning-checkin -f
```

---

## 🎨 前端部署

### 1. 构建前端

```bash
cd frontend

# 安装依赖
npm install

# 修改API地址（如果需要）
nano vite.config.ts

# 构建生产版本
npm run build
```

### 2. 部署静态文件

#### 方式1：使用Nginx

安装Nginx：

```bash
sudo apt install nginx
```

配置Nginx：

```bash
sudo nano /etc/nginx/sites-available/learning-checkin
```

```nginx
server {
    listen 80;
    server_name your-domain.com;

    # 前端静态文件
    root /opt/learning-checkin/frontend/dist;
    index index.html;

    # 前端路由
    location / {
        try_files $uri $uri/ /index.html;
    }

    # 后端API代理
    location /api {
        proxy_pass http://localhost:8081;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }

    # 文件上传
    location /uploads {
        proxy_pass http://localhost:8081;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }

    # 文件上传大小限制
    client_max_body_size 10M;
}
```

启用站点：

```bash
sudo ln -s /etc/nginx/sites-available/learning-checkin /etc/nginx/sites-enabled/
sudo nginx -t
sudo systemctl restart nginx
```

#### 方式2：使用Apache

```bash
sudo apt install apache2

# 启用必要的模块
sudo a2enmod proxy
sudo a2enmod proxy_http
sudo a2enmod rewrite

# 配置虚拟主机
sudo nano /etc/apache2/sites-available/learning-checkin.conf
```

```apache
<VirtualHost *:80>
    ServerName your-domain.com
    DocumentRoot /opt/learning-checkin/frontend/dist

    <Directory /opt/learning-checkin/frontend/dist>
        Options -Indexes +FollowSymLinks
        AllowOverride All
        Require all granted

        # 前端路由
        RewriteEngine On
        RewriteBase /
        RewriteRule ^index\.html$ - [L]
        RewriteCond %{REQUEST_FILENAME} !-f
        RewriteCond %{REQUEST_FILENAME} !-d
        RewriteRule . /index.html [L]
    </Directory>

    # 后端API代理
    ProxyPass /api http://localhost:8081/api
    ProxyPassReverse /api http://localhost:8081/api

    ProxyPass /uploads http://localhost:8081/uploads
    ProxyPassReverse /uploads http://localhost:8081/uploads
</VirtualHost>
```

启用站点：

```bash
sudo a2ensite learning-checkin
sudo systemctl restart apache2
```

---

## 🔒 HTTPS配置

### 使用Let's Encrypt免费证书

```bash
# 安装certbot
sudo apt install certbot python3-certbot-nginx

# 获取证书（Nginx）
sudo certbot --nginx -d your-domain.com

# 或Apache
sudo apt install python3-certbot-apache
sudo certbot --apache -d your-domain.com

# 自动续期
sudo certbot renew --dry-run
```

---

## 📊 监控配置

### 1. 日志配置

```bash
# 创建日志目录
sudo mkdir -p /var/log/learning-checkin

# 配置logback（后端）
nano backend/src/main/resources/logback-spring.xml
```

### 2. 性能监控

可以使用以下工具：
- Prometheus + Grafana
- ELK Stack (Elasticsearch + Logstash + Kibana)
- Spring Boot Actuator

---

## 🔄 更新部署

### 1. 备份数据

```bash
# 备份数据库
mysqldump -u checkin_user -p learning_checkin_optimized > backup_$(date +%Y%m%d).sql

# 备份上传文件
tar -czf uploads_backup_$(date +%Y%m%d).tar.gz backend/uploads/
```

### 2. 更新代码

```bash
cd /opt/learning-checkin
git pull origin main

# 或上传新版本
scp -r ./backend user@server:/opt/learning-checkin/
```

### 3. 重新部署

```bash
# 后端
cd backend
mvn clean package -DskipTests
sudo systemctl restart learning-checkin

# 前端
cd frontend
npm install
npm run build
```

---

## 🐛 故障排除

### 后端无法启动

```bash
# 查看日志
sudo journalctl -u learning-checkin -n 100

# 检查端口占用
sudo netstat -tulpn | grep 8081

# 检查Java进程
ps aux | grep java
```

### 数据库连接失败

```bash
# 检查MySQL状态
sudo systemctl status mysql

# 测试连接
mysql -u checkin_user -p -h localhost learning_checkin_optimized

# 检查防火墙
sudo ufw status
```

### Redis连接失败

```bash
# 检查Redis状态
sudo systemctl status redis

# 测试连接
redis-cli ping

# 检查配置
redis-cli CONFIG GET requirepass
```

### Nginx配置错误

```bash
# 测试配置
sudo nginx -t

# 查看错误日志
sudo tail -f /var/log/nginx/error.log
```

---

## 📋 部署检查清单

### 部署前
- [ ] 服务器环境准备完成
- [ ] 所有软件安装完成
- [ ] 数据库创建完成
- [ ] 环境变量配置完成
- [ ] 安全密钥生成完成

### 部署中
- [ ] 代码上传完成
- [ ] 配置文件修改完成
- [ ] 后端编译打包完成
- [ ] 前端构建完成
- [ ] Nginx/Apache配置完成

### 部署后
- [ ] 后端服务启动成功
- [ ] 前端页面可访问
- [ ] API接口正常
- [ ] 数据库连接正常
- [ ] Redis连接正常
- [ ] 文件上传功能正常
- [ ] 登录功能正常
- [ ] 打卡功能正常

### 安全检查
- [ ] JWT密钥已更换
- [ ] 数据库密码已更换
- [ ] 默认账号密码已修改
- [ ] HTTPS已配置
- [ ] 防火墙已配置
- [ ] 日志监控已配置

---

## 📞 技术支持

如遇到部署问题，请：
1. 查看日志文件
2. 检查配置文件
3. 参考故障排除章节
4. 提交Issue到GitHub

---

**文档版本**: v1.0  
**更新时间**: 2024-12-31  
**适用版本**: v2.0+
