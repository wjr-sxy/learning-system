# Learning Check-in System (学习打卡系统)

[![Version](https://img.shields.io/badge/version-2.0-blue.svg)](https://github.com/yourusername/learning-checkin)
[![License](https://img.shields.io/badge/license-MIT-green.svg)](LICENSE)
[![Security](https://img.shields.io/badge/security-enhanced-brightgreen.svg)](docs/CODE_OPTIMIZATION_REPORT.md)

一个功能完善的学习管理系统，支持学生打卡、学习计划、任务管理和游戏化功能。

## ✨ 主要特性

### 🎓 学生端
- ✅ 每日打卡系统（支持补卡）
- ✅ 学习计划管理
- ✅ 任务提交与查看
- ✅ 积分系统与排行榜
- ✅ 好友互动
- ✅ 虚拟商城
- ✅ **实时在线状态（NEW）**
- ✅ **查看在线同学（NEW）**

### 👨‍🏫 教师端
- ✅ 课程管理
- ✅ 任务发布与批改
- ✅ 学生监控
- ✅ 数据分析与导出
- ✅ **查看在线学生（NEW）**

### 👨‍💼 管理员端
- ✅ 用户管理
- ✅ 系统配置
- ✅ 内容审核
- ✅ 积分管理
- ✅ 商城运营
- ✅ **平台在线统计（NEW）**

## 🔐 安全特性（v2.0新增）

- ✅ JWT认证 + 权限控制
- ✅ API限流保护
- ✅ 文件上传安全验证
- ✅ SQL注入防护
- ✅ XSS防护
- ✅ 并发安全保障

## 🚀 技术栈

### 后端
- **框架**: Spring Boot 2.7.18
- **数据库**: MySQL 8.0 + MyBatis Plus 3.5.3.1
- **缓存**: Redis
- **安全**: Spring Security + JWT
- **构建**: Maven 3.6+

### 前端
- **框架**: Vue 3 + TypeScript
- **UI库**: Element Plus
- **构建**: Vite
- **状态管理**: Pinia
- **图表**: ECharts

## 📋 环境要求

- Java 8+
- Maven 3.6+
- Node.js 16+
- MySQL 8.0
- Redis

## 🛠️ 快速开始

### 1. 数据库配置

```bash
# 创建数据库
mysql -u root -p
CREATE DATABASE learning_checkin_optimized CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

# 导入数据库结构
mysql -u root -p learning_checkin_optimized < docs/sql/optimized_full_schema.sql
```

### 2. 后端配置

```bash
cd backend

# 修改配置文件（可选）
# 编辑 src/main/resources/application.yml
# 更新数据库用户名密码

# 启动后端
mvn clean spring-boot:run
```

后端将在 `http://localhost:8081` 启动

### 3. 前端配置

```bash
cd frontend

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

前端将在 `http://localhost:5173` 启动

### 4. 一键启动（Windows）

```bash
# 自动启动Redis、后端、前端
start_dev.bat
```

## 📚 文档

- [完整优化报告](docs/OPTIMIZATION_SUMMARY.md) - 系统优化总结
- [代码优化详情](docs/CODE_OPTIMIZATION_REPORT.md) - 安全和性能优化
- [功能优化详情](docs/FEATURE_OPTIMIZATION_REPORT.md) - 功能模块优化
- [前端API更新指南](docs/FRONTEND_API_UPDATE_GUIDE.md) - 前端开发指南
- [多用户在线功能](docs/ONLINE_USERS_GUIDE.md) - 在线状态管理指南 ⭐NEW
- [快速参考](docs/QUICK_REFERENCE.md) - 常用命令和配置
- [部署指南](docs/DEPLOYMENT_GUIDE.md) - 生产环境部署
- [API文档](docs/API_Documentation.md) - 接口文档
- [架构文档](docs/ARCHITECTURE.md) - 系统架构
- [数据库设计](docs/Database_Design.md) - 数据库结构

## 🎯 核心功能

### 打卡系统
- 每日打卡获取积分
- 补卡功能（消耗积分）
- 打卡历史查询
- IP地址记录

### 积分系统
- 积分获取与消耗
- 积分记录查询
- 积分趋势分析
- 排行榜展示

### 在线系统（NEW）
- 实时在线状态管理
- 自动心跳保持在线
- 在线用户列表展示
- 在线时长统计
- 按角色筛选在线用户
- 在线时长排行榜
- 支持多用户同时在线

### 任务系统
- 任务发布与管理
- 任务提交与批改
- 文件上传支持
- 评分与评语

### 商城系统
- 虚拟商品购买
- 装饰品佩戴
- 订单管理
- 库存管理

## 🔒 安全配置

### 生产环境配置

```bash
# 设置JWT密钥（必须）
export JWT_SECRET="your-very-strong-secret-key-at-least-32-bytes-long"

# 设置数据库密码
export DB_PASSWORD="your-database-password"

# 设置Redis密码（如果有）
export REDIS_PASSWORD="your-redis-password"
```

### 限流配置

系统已配置API限流保护：
- 登录接口：60秒/5次
- 注册接口：60秒/3次
- 打卡接口：60秒/5次
- 其他接口：10-60秒/10-20次

## 📊 性能优化

- ✅ HikariCP数据库连接池
- ✅ Redis连接池优化
- ✅ 查询结果数量限制
- ✅ 数据库原子操作
- ✅ 文件按日期分目录存储

## 🧪 测试

```bash
# 后端测试
cd backend
mvn test

# 前端测试
cd frontend
npm run test
```

## 📦 构建部署

```bash
# 后端打包
cd backend
mvn clean package

# 前端打包
cd frontend
npm run build
```

## 🎨 默认账号

系统初始化后会创建以下测试账号：

| 角色 | 用户名 | 密码 | 说明 |
|------|--------|------|------|
| 管理员 | admin | admin123 | 系统管理员 |
| 教师 | teacher | teacher123 | 教师账号 |
| 学生 | student | student123 | 学生账号 |

**⚠️ 生产环境请立即修改默认密码！**

## 🐛 常见问题

### Q: 启动后端报错"连接数据库失败"
A: 检查MySQL是否启动，数据库名称和密码是否正确

### Q: 前端无法访问后端API
A: 检查后端是否在8081端口启动，前端代理配置是否正确

### Q: Redis连接失败
A: 检查Redis是否启动，端口是否为6379

### Q: 文件上传失败
A: 检查uploads目录是否有写入权限，文件大小是否超过10MB

更多问题请查看 [FAQ文档](docs/FAQ.md)

## 🤝 贡献

欢迎提交Issue和Pull Request！

## 📄 许可证

[MIT License](LICENSE)

## 📞 联系方式

- 项目主页: [GitHub](https://github.com/yourusername/learning-checkin)
- 问题反馈: [Issues](https://github.com/yourusername/learning-checkin/issues)

## 🎉 更新日志

### v2.0 (2024-12-31)
- ✅ 全面安全优化（60+项改进）
- ✅ 性能优化（数据库连接池、Redis优化）
- ✅ 代码质量提升（常量类、工具类、注释完善）
- ✅ API限流保护
- ✅ 文件上传安全加固
- ✅ 权限控制优化
- ✅ 并发安全保障

### v1.0 (2024-12-01)
- ✅ 基础功能实现
- ✅ 用户认证系统
- ✅ 打卡功能
- ✅ 积分系统
- ✅ 任务管理
- ✅ 商城系统

---

**⭐ 如果这个项目对你有帮助，请给个Star支持一下！**
