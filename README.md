# Learning Check-in System (学习打卡系统)

[![Version](https://img.shields.io/badge/version-2.0-blue.svg)](https://github.com/wjr-sxy/learning-checkin-system)
[![License](https://img.shields.io/badge/license-MIT-green.svg)](LICENSE)
[![Java](https://img.shields.io/badge/Java-8+-orange.svg)](https://www.java.com)
[![Vue](https://img.shields.io/badge/Vue-3-4FC08D.svg)](https://vuejs.org)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.7.18-brightgreen.svg)](https://spring.io/projects/spring-boot)

一个面向高校或培训机构的学习管理平台，通过游戏化的方式激励学生坚持学习。采用前后端分离架构，支持学生打卡、学习计划管理、任务发布与批改、积分系统、虚拟商城、好友互动等核心功能。

## ✨ 主要特性

### 🎓 学生端
- ✅ **每日打卡系统** - 打卡获取积分，连续打卡有额外奖励
- ✅ **补卡功能** - 支持消耗积分进行补卡（每月限2次）
- ✅ **学习计划管理** - 创建个人学习计划，追踪学习进度
- ✅ **任务提交** - 在线提交作业，支持文件上传
- ✅ **积分系统** - 积分获取与消费记录，积分排行榜
- ✅ **虚拟商城** - 积分兑换头像框、皮肤、徽章等虚拟商品
- ✅ **好友互动** - 添加好友、查看好友动态、好友排行榜
- ✅ **实时在线状态** - WebSocket实时显示在线状态

### 👨‍🏫 教师端
- ✅ **课程管理** - 创建课程、生成加入码、管理学生
- ✅ **任务发布** - 发布作业任务，设置截止时间和奖励积分
- ✅ **作业批改** - 在线批改作业，评分写评语
- ✅ **学生监控** - 查看学生学习进度和打卡情况
- ✅ **数据分析** - 学习数据统计与导出

### 👨‍💼 管理员端
- ✅ **用户管理** - 管理系统用户，禁用/启用账号
- ✅ **系统配置** - 配置积分规则、打卡规则等
- ✅ **内容审核** - 审核用户生成内容
- ✅ **积分管理** - 管理积分发放规则
- ✅ **商城运营** - 管理虚拟商品上下架
- ✅ **操作日志** - 查看系统操作日志

## 🔐 安全特性

- ✅ **JWT认证** - 无状态Token认证，支持Token过期机制
- ✅ **RBAC权限控制** - 基于角色的访问控制
- ✅ **API限流保护** - 基于Redis的接口限流（@RateLimit注解）
- ✅ **文件上传安全** - 类型白名单 + 大小限制
- ✅ **SQL注入防护** - MyBatis参数化查询
- ✅ **XSS防护** - 前端输入转义
- ✅ **操作日志审计** - 记录关键操作日志

## 🚀 技术架构

### 系统架构图

```
┌─────────────────────────────────────────────────────────────────┐
│                         客户端层                                │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐             │
│  │   学生端    │  │   教师端    │  │   管理端    │             │
│  │   (Vue3)    │  │   (Vue3)    │  │   (Vue3)    │             │
│  └──────┬──────┘  └──────┬──────┘  └──────┬──────┘             │
│         └─────────────────┴─────────────────┘                   │
│                           │ HTTP/WebSocket                      │
└───────────────────────────┼─────────────────────────────────────┘
                            │
┌───────────────────────────┼─────────────────────────────────────┐
│                      网关层 (Nginx)                             │
└───────────────────────────┼─────────────────────────────────────┘
                            │
┌───────────────────────────┼─────────────────────────────────────┐
│                    应用服务层 (Spring Boot)                     │
│  ┌─────────┐ ┌─────────┐ ┌─────────┐ ┌─────────┐ ┌─────────┐   │
│  │Controller│ │ Service │ │  Mapper │ │  Aspect │ │WebSocket│   │
│  │ (API层) │ │(业务层) │ │(数据层) │ │(限流/日志)│ │(实时通信)│  │
│  └─────────┘ └─────────┘ └─────────┘ └─────────┘ └─────────┘   │
└───────────────────────────┼─────────────────────────────────────┘
                            │
┌───────────────────────────┼─────────────────────────────────────┐
│                        数据存储层                               │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐             │
│  │  MySQL 8.0  │  │    Redis    │  │  本地文件   │             │
│  │  (主数据库) │  │ (缓存/限流) │  │ (文件上传)  │             │
│  └─────────────┘  └─────────────┘  └─────────────┘             │
└─────────────────────────────────────────────────────────────────┘
```

### 后端技术栈

| 层级 | 技术选型 | 版本 | 用途 |
|------|---------|------|------|
| 基础框架 | Spring Boot | 2.7.18 | 应用容器、自动配置 |
| 安全框架 | Spring Security | 5.x | 认证授权、权限控制 |
| 数据访问 | MyBatis Plus | 3.5.3.1 | ORM框架、CRUD简化 |
| 数据库 | MySQL | 8.0.33 | 关系型数据存储 |
| 缓存 | Redis | 6.x+ | 会话缓存、限流计数 |
| 认证 | JWT | 0.9.1 | 无状态Token认证 |
| 实时通信 | WebSocket | - | 实时通知、在线状态 |
| 工具库 | Hutool | 5.8.16 | 工具类集合 |

### 前端技术栈

| 层级 | 技术选型 | 版本 | 用途 |
|------|---------|------|------|
| 框架 | Vue | 3.5.24 | 渐进式JavaScript框架 |
| 语言 | TypeScript | 5.9.3 | 类型安全的JavaScript |
| 构建工具 | Vite | 7.2.4 | 快速构建工具 |
| UI组件库 | Element Plus | 2.11.9 | Vue3组件库 |
| 状态管理 | Pinia | 3.0.4 | Vue状态管理 |
| 路由 | Vue Router | 4.6.3 | 单页应用路由 |
| 图表 | ECharts | 6.0.0 | 数据可视化 |
| HTTP客户端 | Axios | 1.13.2 | HTTP请求库 |

## 📋 环境要求

| 组件 | 版本要求 | 说明 |
|------|---------|------|
| Java JDK | 1.8+ | 后端运行环境 |
| Maven | 3.6+ | 项目构建工具 |
| Node.js | 16+ | 前端运行环境 |
| npm | 8+ | 包管理工具 |
| MySQL | 8.0+ | 关系型数据库 |
| Redis | 6.0+ | 缓存数据库 |

## 🛠️ 快速开始

### 1. 克隆项目

```bash
git clone https://github.com/wjr-sxy/learning-checkin-system.git
cd learning-checkin-system
```

### 2. 数据库配置

```bash
# 登录MySQL
mysql -u root -p

# 创建数据库
CREATE DATABASE learning_checkin_optimized 
CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

# 导入数据库结构（如有SQL文件）
mysql -u root -p learning_checkin_optimized < docs/sql/optimized_full_schema.sql
```

### 3. 后端启动

```bash
cd backend

# 方式1: 使用Maven插件
mvn clean spring-boot:run

# 方式2: 先打包再运行
mvn clean package -DskipTests
java -jar target/learning-checkin-0.0.1-SNAPSHOT.jar
```

后端服务将在 `http://localhost:8081` 启动

### 4. 前端启动

```bash
cd frontend

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

前端服务将在 `http://localhost:5173` 启动

### 5. 一键启动（Windows）

```bash
# 确保Redis已安装并启动
# 运行一键启动脚本
start_dev.bat
```

## 📚 文档

- [项目说明文档](docs/03_项目说明文档.md) - 项目详细介绍与使用指南
- [核心架构文档](docs/01_核心架构文档.md) - 系统架构设计、技术选型、安全架构
- [详细设计文档](docs/02_详细设计文档.md) - 数据库设计、接口设计、详细规范
- [API文档](docs/API_Documentation.md) - 完整API接口文档
- [架构文档](docs/ARCHITECTURE.md) - 系统架构说明
- [数据库设计](docs/Database_Design.md) - 数据库ER图和表结构
- [部署指南](docs/DEPLOYMENT_GUIDE.md) - 生产环境部署指南

## 🎯 核心功能详解

### 打卡系统
- 每日打卡获取积分（基础积分 + 连续打卡奖励）
- 补卡功能（消耗20积分，每月限2次）
- 打卡历史查询和日历展示
- IP地址记录防作弊

### 学习计划
- 创建个人学习计划（目标时长、起止日期）
- 任务分解与进度追踪
- 计划完成获得积分奖励
- 学习日志记录

### 任务系统
- 教师发布作业任务（支持周期性任务）
- 学生在线提交（文本/文件）
- 教师在线批改（评分、星级、评语）
- 任务提醒通知

### 积分系统
- 积分获取：打卡、完成任务、计划完成
- 积分消费：补卡、商城兑换
- 积分记录查询
- 排行榜展示（日榜、周榜、总榜）

### 商城系统
- 虚拟商品：头像框、皮肤、徽章
- 积分兑换
- 装饰品佩戴
- 库存管理

### 好友系统
- 添加好友
- 好友在线状态实时显示
- 好友排行榜
- 好友动态

### 在线状态系统
- WebSocket实时在线状态
- 自动心跳保活
- 在线时长统计
- 在线用户列表

## 🔒 安全配置

### 生产环境配置

```bash
# 设置JWT密钥（必须，至少32字节）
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

- ✅ HikariCP数据库连接池（最大20连接）
- ✅ Redis连接池优化
- ✅ 查询结果数量限制
- ✅ 数据库原子操作
- ✅ 文件按日期分目录存储
- ✅ WebSocket连接管理

## 📁 项目结构

```
learning-checkin-system/
├── backend/                          # 后端项目
│   ├── src/main/java/com/example/learningcheckin/
│   │   ├── annotation/               # 自定义注解（@RateLimit, @Log）
│   │   ├── aspect/                   # AOP切面（限流、日志）
│   │   ├── common/                   # 通用类（Result、常量、异常处理）
│   │   ├── config/                   # 配置类（Security、Redis、WebSocket）
│   │   ├── controller/               # 控制层（REST API接口）
│   │   ├── dto/                      # 数据传输对象
│   │   ├── entity/                   # 实体类（数据库表映射）
│   │   ├── event/                    # 事件定义（CheckinEvent等）
│   │   ├── listener/                 # 事件监听器（积分、通知）
│   │   ├── mapper/                   # 数据访问层（MyBatis Plus）
│   │   ├── scheduler/                # 定时任务（排行榜、过期检查）
│   │   ├── security/                 # 安全相关（JWT过滤器）
│   │   ├── service/                  # 业务层（接口+实现）
│   │   ├── utils/                    # 工具类（JWT、Security）
│   │   └── websocket/                # WebSocket端点（实时通知）
│   ├── uploads/                      # 文件上传目录
│   └── pom.xml                       # Maven配置
│
├── frontend/                         # 前端项目
│   ├── src/
│   │   ├── api/                      # API接口封装
│   │   ├── components/               # 公共组件
│   │   ├── composables/              # 组合式函数
│   │   ├── router/                   # 路由配置
│   │   ├── stores/                   # Pinia状态管理
│   │   ├── styles/                   # 全局样式
│   │   ├── utils/                    # 工具函数
│   │   ├── views/                    # 页面视图
│   │   │   ├── admin/                # 管理员页面
│   │   │   ├── student/              # 学生页面
│   │   │   ├── teacher/              # 教师页面
│   │   │   └── profile/              # 个人中心
│   │   ├── App.vue                   # 根组件
│   │   └── main.ts                   # 入口文件
│   └── package.json                  # 依赖配置
│
├── docs/                             # 文档目录
│   ├── 01_核心架构文档.md             # 系统架构设计
│   ├── 02_详细设计文档.md             # 数据库和接口设计
│   ├── 03_项目说明文档.md             # 项目说明与使用指南
│   ├── API_Documentation.md          # API文档
│   ├── ARCHITECTURE.md               # 架构文档
│   └── Database_Design.md            # 数据库设计
│
├── backups/                          # 数据库备份
├── .kiro/                            # AI辅助配置
├── README.md                         # 项目说明
├── .gitignore                        # Git忽略配置
└── start_dev.bat                     # 一键启动脚本
```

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

### Q: WebSocket连接失败
A: 检查后端WebSocket配置，防火墙是否放行端口

更多问题请查看 [FAQ文档](docs/FAQ.md)

## 🤝 贡献

欢迎提交Issue和Pull Request！

## 📄 许可证

[MIT License](LICENSE)

## 📞 联系方式

- 项目主页: [GitHub](https://github.com/wjr-sxy/learning-checkin-system)
- 问题反馈: [Issues](https://github.com/wjr-sxy/learning-checkin-system/issues)

## 🎉 更新日志

### v2.0 (2025-01)
- ✅ 全面安全优化（JWT认证、RBAC权限、API限流）
- ✅ 性能优化（数据库连接池、Redis优化）
- ✅ 代码质量提升（常量类、工具类、注释完善）
- ✅ 实时在线状态功能（WebSocket）
- ✅ 好友在线状态显示
- ✅ 学生课程管理
- ✅ 班级排行榜
- ✅ 操作日志审计

### v1.0 (2024-12)
- ✅ 基础功能实现
- ✅ 用户认证系统
- ✅ 打卡功能
- ✅ 积分系统
- ✅ 任务管理
- ✅ 商城系统

---

**⭐ 如果这个项目对你有帮助，请给个Star支持一下！**
