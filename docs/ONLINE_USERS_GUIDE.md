# 多用户在线功能使用指南

## 📋 功能概述

系统现在支持多个学生（以及教师、管理员）同时在线，并提供以下功能：

- ✅ 实时在线状态管理
- ✅ 自动心跳保持在线
- ✅ 在线用户列表展示
- ✅ 在线时长统计
- ✅ 在线人数统计
- ✅ 按角色筛选在线用户
- ✅ 在线时长排行榜

---

## 🚀 后端API

### 1. 心跳接口

**接口**: `POST /api/stats/online/heartbeat`

**说明**: 客户端定期发送心跳保持在线状态

**请求参数**:
```json
{
  "duration": 30  // 距离上次心跳的秒数，默认30秒
}
```

**响应**:
```json
{
  "code": 200,
  "data": {
    "onlineCount": 15,      // 当前在线人数
    "todaySeconds": 3600    // 今日在线时长（秒）
  }
}
```

**限流**: 10秒内最多10次

---

### 2. 上线通知

**接口**: `POST /api/stats/online/online`

**说明**: 用户登录后发送上线通知

**限流**: 60秒内最多10次

---

### 3. 下线通知

**接口**: `POST /api/stats/online/offline`

**说明**: 用户退出或关闭页面时发送下线通知

---

### 4. 获取在线用户列表

**接口**: `GET /api/stats/online/list`

**请求参数**:
- `role` (可选): 角色筛选 (USER/TEACHER/ADMIN)

**响应**:
```json
{
  "code": 200,
  "data": [
    {
      "id": 1,
      "username": "student1",
      "fullName": "张三",
      "avatar": "/uploads/avatar.jpg",
      "role": "USER",
      "college": "计算机学院",
      "todaySeconds": 3600,
      "lastActiveTime": "2024-12-31 10:30:00"
    }
  ]
}
```

**限流**: 5秒内最多20次

---

### 5. 获取在线统计

**接口**: `GET /api/stats/online/stats`

**响应**:
```json
{
  "code": 200,
  "data": {
    "currentOnline": 15,    // 当前在线总人数
    "peakOnline": 50,       // 峰值在线人数
    "studentCount": 10,     // 在线学生数
    "teacherCount": 4,      // 在线教师数
    "adminCount": 1         // 在线管理员数
  }
}
```

---

### 6. 获取今日在线时长

**接口**: `GET /api/stats/online/today`

**响应**:
```json
{
  "code": 200,
  "data": 3600  // 今日在线时长（秒）
}
```

---

### 7. 获取用户统计

**接口**: `GET /api/stats/online/user`

**响应**:
```json
{
  "code": 200,
  "data": {
    "totalSeconds": 36000,   // 总在线时长
    "todaySeconds": 3600,    // 今日在线时长
    "isOnline": true         // 是否在线
  }
}
```

---

### 8. 获取在线时长排行榜

**接口**: `GET /api/stats/online/leaderboard`

**请求参数**:
- `type`: 排行榜类型 (week/month，默认month)
- `limit`: 返回数量 (默认10，最大100)

**响应**:
```json
{
  "code": 200,
  "data": [
    {
      "id": 1,
      "username": "student1",
      "fullName": "张三",
      "avatar": "/uploads/avatar.jpg",
      "totalSeconds": 36000,
      "college": "计算机学院",
      "role": "USER"
    }
  ]
}
```

---

## 💻 前端使用

### 1. 使用Composable自动管理在线状态

在主布局或Dashboard组件中使用：

```vue
<script setup lang="ts">
import { useOnlineStatus } from '@/composables/useOnlineStatus'

// 自动处理心跳、上线、下线
const { isOnline, onlineCount, todaySeconds } = useOnlineStatus()
</script>

<template>
  <div>
    <el-tag v-if="isOnline" type="success">在线</el-tag>
    <span>当前在线: {{ onlineCount }} 人</span>
    <span>今日在线: {{ Math.floor(todaySeconds / 60) }} 分钟</span>
  </div>
</template>
```

### 2. 显示在线用户列表

```vue
<script setup lang="ts">
import OnlineUserList from '@/components/OnlineUserList.vue'
</script>

<template>
  <OnlineUserList />
</template>
```

### 3. 手动调用API

```typescript
import { 
  sendHeartbeat, 
  getOnlineUsersList, 
  getOnlineStats 
} from '@/api/online'

// 发送心跳
await sendHeartbeat(30)

// 获取在线用户列表（只看学生）
const res = await getOnlineUsersList('USER')
console.log(res.data)

// 获取在线统计
const stats = await getOnlineStats()
console.log(stats.data)
```

---

## 🔧 工作原理

### 1. 在线状态管理

系统使用Redis存储在线用户信息：

```
Key: online:users:{userId}
Value: {
  userId, username, fullName, avatar, role, lastHeartbeat
}
Expire: 5分钟
```

### 2. 心跳机制

- 客户端每30秒发送一次心跳
- 心跳更新Redis中的在线状态（5分钟过期）
- 5分钟无心跳自动视为离线

### 3. 页面可见性处理

- 页面隐藏时停止心跳
- 页面显示时恢复心跳
- 页面关闭时发送下线通知

### 4. 在线人数统计

- 从Redis Set中获取在线用户ID
- 实时统计当前在线人数
- 记录峰值在线人数

---

## 📊 数据存储

### Redis存储

```
online:users          # Set，存储所有在线用户ID
online:users:{userId} # Hash，存储用户在线信息
online:peak           # String，存储峰值在线人数
```

### MySQL存储

```sql
-- 用户表
sys_user
  - total_online_seconds  # 总在线时长
  - last_active_time      # 最后活跃时间

-- 每日统计表
sys_daily_online_stats
  - user_id              # 用户ID
  - stats_date           # 统计日期
  - online_seconds       # 在线时长
  - last_active_time     # 最后活跃时间
```

---

## 🎯 使用场景

### 1. 学生端

```vue
<template>
  <div class="dashboard">
    <!-- 显示自己的在线状态 -->
    <el-card>
      <div>在线状态: {{ isOnline ? '在线' : '离线' }}</div>
      <div>今日在线: {{ formatTime(todaySeconds) }}</div>
    </el-card>

    <!-- 显示在线同学 -->
    <OnlineUserList />
  </div>
</template>

<script setup lang="ts">
import { useOnlineStatus } from '@/composables/useOnlineStatus'
import OnlineUserList from '@/components/OnlineUserList.vue'

const { isOnline, todaySeconds } = useOnlineStatus()

const formatTime = (seconds: number) => {
  const hours = Math.floor(seconds / 3600)
  const minutes = Math.floor((seconds % 3600) / 60)
  return `${hours}小时${minutes}分钟`
}
</script>
```

### 2. 教师端

```vue
<template>
  <div class="teacher-dashboard">
    <!-- 显示在线学生统计 -->
    <el-card>
      <h3>在线学生统计</h3>
      <div>当前在线: {{ stats.studentCount }} 人</div>
      <div>峰值在线: {{ stats.peakOnline }} 人</div>
    </el-card>

    <!-- 显示在线学生列表 -->
    <el-card>
      <h3>在线学生</h3>
      <div v-for="student in onlineStudents" :key="student.id">
        {{ student.fullName }} - {{ formatTime(student.todaySeconds) }}
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getOnlineStats, getOnlineUsersList } from '@/api/online'

const stats = ref<any>({})
const onlineStudents = ref<any[]>([])

onMounted(async () => {
  const statsRes: any = await getOnlineStats()
  stats.value = statsRes.data

  const studentsRes: any = await getOnlineUsersList('USER')
  onlineStudents.value = studentsRes.data
})
</script>
```

### 3. 管理员端

```vue
<template>
  <div class="admin-dashboard">
    <!-- 平台统计 -->
    <el-row :gutter="20">
      <el-col :span="6">
        <el-statistic title="当前在线" :value="stats.currentOnline" />
      </el-col>
      <el-col :span="6">
        <el-statistic title="峰值在线" :value="stats.peakOnline" />
      </el-col>
      <el-col :span="6">
        <el-statistic title="在线学生" :value="stats.studentCount" />
      </el-col>
      <el-col :span="6">
        <el-statistic title="在线教师" :value="stats.teacherCount" />
      </el-col>
    </el-row>

    <!-- 在线用户列表 -->
    <OnlineUserList />
  </div>
</template>
```

---

## ⚙️ 配置说明

### 心跳间隔

在 `useOnlineStatus.ts` 中修改：

```typescript
// 每30秒发送一次心跳
heartbeatTimer = window.setInterval(async () => {
  await sendHeartbeatNow()
}, 30000)  // 修改这里的值（毫秒）
```

### 在线超时时间

在 `OnlineStatsController.java` 中修改：

```java
private static final int ONLINE_TIMEOUT_MINUTES = 5; // 5分钟无心跳视为离线
```

### 刷新间隔

在 `OnlineUserList.vue` 中修改：

```typescript
// 每30秒刷新一次
refreshTimer = window.setInterval(() => {
  fetchOnlineUsers()
}, 30000)  // 修改这里的值（毫秒）
```

---

## 🐛 故障排除

### 问题1: 用户显示离线但实际在线

**原因**: Redis中的在线状态过期

**解决**: 
1. 检查心跳是否正常发送
2. 检查Redis是否正常运行
3. 增加在线超时时间

### 问题2: 在线人数不准确

**原因**: 
- 用户关闭页面未发送下线通知
- Redis数据未及时清理

**解决**:
1. 使用 `beforeunload` 事件发送下线通知
2. 定期清理过期的在线状态

### 问题3: 心跳发送失败

**原因**: 
- 网络问题
- 后端服务异常
- 限流触发

**解决**:
1. 检查网络连接
2. 查看后端日志
3. 调整限流配置

---

## 📈 性能优化建议

1. **使用Redis缓存**: 在线状态存储在Redis中，避免频繁查询数据库

2. **合理的心跳间隔**: 30秒是一个平衡点，既能保证实时性，又不会造成过大压力

3. **限流保护**: 所有接口都配置了限流，防止恶意请求

4. **批量查询**: 获取在线用户列表时使用 `IN` 查询，一次性获取所有用户信息

5. **定时清理**: 利用Redis的过期机制自动清理离线用户

---

## 🎉 功能特点

- ✅ **实时性**: 30秒心跳间隔，准确反映在线状态
- ✅ **可靠性**: Redis + MySQL双重存储，数据不丢失
- ✅ **性能**: Redis缓存 + 限流保护，支持大量并发
- ✅ **易用性**: Composable自动管理，开箱即用
- ✅ **可扩展**: 支持按角色筛选、排行榜等扩展功能

---

**文档版本**: v1.0  
**更新时间**: 2024-12-31  
**适用版本**: v2.0+
