# 快速参考卡片

## 🚀 常用命令

### 启动系统
```bash
# Windows
start_dev.bat

# 或手动启动
redis-server
cd backend && mvn spring-boot:run
cd frontend && npm run dev
```

### 编译打包
```bash
# 后端
cd backend && mvn clean package

# 前端
cd frontend && npm run build
```

---

## 🔑 关键配置

### JWT密钥（生产环境必改）
```yaml
# application.yml
jwt:
  secret: ${JWT_SECRET:默认密钥}
```

### 数据库连接
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/learning_checkin_optimized
    username: root
    password: ${DB_PASSWORD:123456}
```

### 文件上传限制
```yaml
spring:
  servlet:
    multipart:
      max-file-size: 10MB
      max-request-size: 50MB
```

---

## 🛡️ 安全工具类

### 获取当前用户
```java
// 获取用户ID
Long userId = SecurityUtils.getCurrentUserId();

// 获取用户对象
User user = SecurityUtils.getCurrentUser();

// 检查角色
boolean isAdmin = SecurityUtils.isAdmin();
boolean isTeacher = SecurityUtils.isTeacher();
```

### 添加限流
```java
@RateLimit(
    key = "api:name",
    time = 60,              // 时间窗口（秒）
    count = 10,             // 最大请求次数
    limitType = RateLimit.LimitType.USER  // IP或USER
)
```

---

## 📝 常量使用

### 用户角色
```java
Constants.ROLE_ADMIN    // "ADMIN"
Constants.ROLE_TEACHER  // "TEACHER"
Constants.ROLE_USER     // "USER"
```

### 积分类型
```java
Constants.POINTS_TYPE_GAIN     // 1 - 获得
Constants.POINTS_TYPE_CONSUME  // 2 - 消耗
```

### 积分数值
```java
Constants.POINTS_DAILY_CHECKIN    // 10 - 每日打卡
Constants.POINTS_RECHECKIN_COST   // 20 - 补卡消耗
```

### 任务状态
```java
Constants.TASK_STATUS_DRAFT      // 0 - 草稿
Constants.TASK_STATUS_PUBLISHED  // 1 - 已发布
Constants.TASK_STATUS_CLOSED     // 2 - 已关闭
```

---

## 🔄 前端API调用

### 打卡相关
```typescript
// ✅ 正确方式（不传userId）
await dailyCheckin()
await getCheckinStatus()
await getCheckinHistory()
```

### 积分相关
```typescript
// ✅ 正确方式
await getPointsLog()
await getPointsTrend(7)  // 查询7天
```

### 用户相关
```typescript
// ✅ 正确方式
await updateProfile({ email: 'new@email.com' })
await updatePassword('oldPwd', 'newPwd')
await equipDecoration(productId, 'avatar')
```

---

## 🐛 常见错误

### 错误1: 权限绕过
```java
// ❌ 错误：从请求参数获取userId
Long userId = Long.valueOf(body.get("userId"));

// ✅ 正确：从JWT获取userId
Long userId = SecurityUtils.getCurrentUserId();
```

### 错误2: 并发问题
```java
// ❌ 错误：读-修改-写
User user = userMapper.selectById(userId);
user.setPoints(user.getPoints() + amount);
userMapper.updateById(user);

// ✅ 正确：原子操作
userMapper.addPoints(userId, amount);
```

### 错误3: 信息泄露
```java
// ❌ 错误：返回详细错误
return Result.error(500, "Error: " + e.getMessage());

// ✅ 正确：返回通用错误
logger.error("详细错误", e);
return Result.error(500, "系统错误，请稍后重试");
```

---

## 📊 限流配置参考

| 接口类型 | 时间窗口 | 最大次数 | 限流类型 |
|---------|---------|---------|---------|
| 登录 | 60秒 | 5次 | IP |
| 注册 | 60秒 | 3次 | IP |
| 打卡 | 60秒 | 5次 | USER |
| 查询 | 10秒 | 20次 | USER |
| 修改 | 60秒 | 10次 | USER |

---

## 🔍 调试技巧

### 查看SQL日志
```yaml
mybatis-plus:
  configuration:
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl
```

### 查看Redis操作
```bash
redis-cli monitor
```

### 查看限流状态
```bash
redis-cli
> KEYS rate_limit:*
> GET rate_limit:checkin:daily:123
```

---

## 📦 文件上传白名单

### 允许的文件类型
- 图片：jpg, jpeg, png, gif, webp
- 文档：pdf, doc, docx, xls, xlsx, txt

### 文件大小限制
- 单个文件：10MB
- 整个请求：50MB

### 存储结构
```
uploads/
├── 20241231/
│   ├── uuid1.jpg
│   └── uuid2.pdf
└── 20250101/
    └── uuid3.png
```

---

## 🎯 性能优化检查清单

- [ ] 数据库查询添加索引
- [ ] 查询结果限制数量
- [ ] 使用连接池
- [ ] 频繁查询添加缓存
- [ ] 大文件异步处理
- [ ] 批量操作使用事务
- [ ] 定时任务合理调度

---

## 🔐 安全检查清单

- [ ] 所有接口添加认证
- [ ] 敏感操作添加限流
- [ ] 用户输入进行验证
- [ ] 文件上传类型检查
- [ ] 密码字段不返回
- [ ] 错误信息不泄露
- [ ] 使用参数化查询
- [ ] JWT密钥使用环境变量

---

## 📱 端口配置

| 服务 | 端口 | 说明 |
|------|------|------|
| 后端 | 8081 | Spring Boot |
| 前端 | 5173 | Vite Dev Server |
| MySQL | 3306 | 数据库 |
| Redis | 6379 | 缓存 |

---

## 🌐 API路由规则

| 路由前缀 | 说明 | 认证 |
|---------|------|------|
| /api/auth/** | 认证相关 | 部分需要 |
| /api/user/** | 用户相关 | 需要 |
| /api/checkin/** | 打卡相关 | 需要 |
| /api/points/** | 积分相关 | 需要 |
| /api/admin/** | 管理员 | 需要ADMIN |
| /api/tasks/** | 任务相关 | 需要 |

---

## 💾 数据库命名规范

### 表名
```sql
sys_user          -- 系统表前缀sys_
sys_checkin       -- 小写+下划线
sys_points_record -- 多个单词用下划线
```

### 字段名
```sql
user_id           -- 小写+下划线
create_time       -- 时间字段统一_time
is_deleted        -- 布尔字段is_开头
```

### 索引名
```sql
idx_user_email    -- idx_表名_字段名
uk_user_username  -- uk_表名_字段名（唯一索引）
```

---

## 🎨 前端命名规范

### 组件
```
UserProfile.vue   -- PascalCase
AdminDashboard.vue
```

### API文件
```
user.ts           -- camelCase
checkin.ts
```

### 变量
```typescript
const userId = 1        // camelCase
const isCheckedIn = true
```

---

## 📞 快速链接

- [完整优化报告](./OPTIMIZATION_SUMMARY.md)
- [代码优化详情](./CODE_OPTIMIZATION_REPORT.md)
- [功能优化详情](./FEATURE_OPTIMIZATION_REPORT.md)
- [前端更新指南](./FRONTEND_API_UPDATE_GUIDE.md)

---

**版本**: v2.0  
**更新**: 2024-12-31
