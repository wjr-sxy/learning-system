# 多用户在线功能 - 快速开始

## 🚀 5分钟快速集成

### 步骤1: 在主布局中启用在线状态

编辑 `frontend/src/App.vue` 或主布局组件：

```vue
<script setup lang="ts">
import { useOnlineStatus } from '@/composables/useOnlineStatus'

// 自动管理在线状态（心跳、上线、下线）
const { isOnline, onlineCount, todaySeconds } = useOnlineStatus()
</script>

<template>
  <div class="app">
    <!-- 顶部导航栏显示在线状态 -->
    <header>
      <div class="online-status">
        <el-badge :value="onlineCount" type="success">
          <el-icon><User /></el-icon>
        </el-badge>
        <span>{{ onlineCount }} 人在线</span>
      </div>
    </header>

    <!-- 主内容 -->
    <router-view />
  </div>
</template>
```

### 步骤2: 显示在线用户列表

在Dashboard或任意页面中：

```vue
<script setup lang="ts">
import OnlineUserList from '@/components/OnlineUserList.vue'
</script>

<template>
  <div class="dashboard">
    <el-row :gutter="20">
      <el-col :span="16">
        <!-- 主要内容 -->
      </el-col>
      
      <el-col :span="8">
        <!-- 在线用户列表 -->
        <OnlineUserList />
      </el-col>
    </el-row>
  </div>
</template>
```

### 步骤3: 完成！

就这么简单！系统会自动：
- ✅ 用户登录后标记为在线
- ✅ 每30秒发送心跳保持在线
- ✅ 页面关闭时标记为离线
- ✅ 实时更新在线用户列表

---

## 📊 显示在线统计

### 简单版本

```vue
<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getOnlineStats } from '@/api/online'

const stats = ref<any>({})

onMounted(async () => {
  const res: any = await getOnlineStats()
  stats.value = res.data
})
</script>

<template>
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
</template>
```

### 完整版本（带图表）

```vue
<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getOnlineStats } from '@/api/online'
import * as echarts from 'echarts'

const stats = ref<any>({})
const chartRef = ref()

onMounted(async () => {
  const res: any = await getOnlineStats()
  stats.value = res.data
  
  // 绘制饼图
  const chart = echarts.init(chartRef.value)
  chart.setOption({
    title: { text: '在线用户分布' },
    series: [{
      type: 'pie',
      data: [
        { value: stats.value.studentCount, name: '学生' },
        { value: stats.value.teacherCount, name: '教师' },
        { value: stats.value.adminCount, name: '管理员' }
      ]
    }]
  })
})
</script>

<template>
  <div>
    <el-row :gutter="20">
      <el-col :span="12">
        <el-card>
          <h3>在线统计</h3>
          <el-statistic title="当前在线" :value="stats.currentOnline" />
          <el-statistic title="峰值在线" :value="stats.peakOnline" />
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <div ref="chartRef" style="width: 100%; height: 300px"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>
```

---

## 🎯 常见使用场景

### 场景1: 学生查看在线同学

```vue
<template>
  <el-card>
    <template #header>
      <span>在线同学 ({{ onlineStudents.length }})</span>
    </template>
    
    <div class="student-list">
      <div v-for="student in onlineStudents" :key="student.id" class="student-item">
        <el-avatar :src="student.avatar" />
        <span>{{ student.fullName }}</span>
        <el-tag size="small">{{ formatTime(student.todaySeconds) }}</el-tag>
      </div>
    </div>
  </el-card>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getOnlineUsersList } from '@/api/online'

const onlineStudents = ref<any[]>([])

onMounted(async () => {
  const res: any = await getOnlineUsersList('USER')
  onlineStudents.value = res.data
})

const formatTime = (seconds: number) => {
  const hours = Math.floor(seconds / 3600)
  const minutes = Math.floor((seconds % 3600) / 60)
  return hours > 0 ? `${hours}h${minutes}m` : `${minutes}m`
}
</script>
```

### 场景2: 教师监控在线学生

```vue
<template>
  <el-card>
    <template #header>
      <div style="display: flex; justify-content: space-between">
        <span>在线学生监控</span>
        <el-button @click="refresh" size="small">刷新</el-button>
      </div>
    </template>
    
    <el-table :data="onlineStudents" style="width: 100%">
      <el-table-column prop="fullName" label="姓名" />
      <el-table-column prop="college" label="学院" />
      <el-table-column label="今日在线">
        <template #default="{ row }">
          {{ formatTime(row.todaySeconds) }}
        </template>
      </el-table-column>
      <el-table-column label="最后活跃">
        <template #default="{ row }">
          {{ formatDateTime(row.lastActiveTime) }}
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getOnlineUsersList } from '@/api/online'
import dayjs from 'dayjs'

const onlineStudents = ref<any[]>([])

const refresh = async () => {
  const res: any = await getOnlineUsersList('USER')
  onlineStudents.value = res.data
}

onMounted(() => {
  refresh()
  // 每分钟自动刷新
  setInterval(refresh, 60000)
})

const formatTime = (seconds: number) => {
  const hours = Math.floor(seconds / 3600)
  const minutes = Math.floor((seconds % 3600) / 60)
  return `${hours}小时${minutes}分钟`
}

const formatDateTime = (time: string) => {
  return dayjs(time).format('HH:mm:ss')
}
</script>
```

### 场景3: 管理员查看平台统计

```vue
<template>
  <div class="admin-online-stats">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card>
          <el-statistic 
            title="当前在线" 
            :value="stats.currentOnline"
            :prefix="'👥'"
          />
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <el-statistic 
            title="峰值在线" 
            :value="stats.peakOnline"
            :prefix="'📈'"
          />
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <el-statistic 
            title="在线学生" 
            :value="stats.studentCount"
            :prefix="'🎓'"
          />
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <el-statistic 
            title="在线教师" 
            :value="stats.teacherCount"
            :prefix="'👨‍🏫'"
          />
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="24">
        <OnlineUserList />
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getOnlineStats } from '@/api/online'
import OnlineUserList from '@/components/OnlineUserList.vue'

const stats = ref<any>({})

onMounted(async () => {
  const res: any = await getOnlineStats()
  stats.value = res.data
  
  // 每30秒刷新统计
  setInterval(async () => {
    const res: any = await getOnlineStats()
    stats.value = res.data
  }, 30000)
})
</script>
```

---

## 💡 高级用法

### 自定义心跳间隔

```typescript
// 创建自定义的在线状态管理
import { ref } from 'vue'
import { sendHeartbeat } from '@/api/online'

export function useCustomOnlineStatus(interval: number = 60000) {
  const isOnline = ref(false)
  let timer: number | null = null

  const start = () => {
    timer = window.setInterval(async () => {
      await sendHeartbeat(interval / 1000)
    }, interval)
    isOnline.value = true
  }

  const stop = () => {
    if (timer) {
      clearInterval(timer)
      timer = null
    }
    isOnline.value = false
  }

  return { isOnline, start, stop }
}
```

### 监听在线状态变化

```vue
<script setup lang="ts">
import { watch } from 'vue'
import { useOnlineStatus } from '@/composables/useOnlineStatus'
import { ElNotification } from 'element-plus'

const { onlineCount } = useOnlineStatus()

// 监听在线人数变化
watch(onlineCount, (newCount, oldCount) => {
  if (newCount > oldCount) {
    ElNotification({
      title: '有新用户上线',
      message: `当前在线人数: ${newCount}`,
      type: 'success'
    })
  }
})
</script>
```

### 显示在线时长排行榜

```vue
<template>
  <el-card>
    <template #header>
      <div style="display: flex; justify-content: space-between">
        <span>在线时长排行榜</span>
        <el-radio-group v-model="type" size="small">
          <el-radio-button label="week">本周</el-radio-button>
          <el-radio-button label="month">本月</el-radio-button>
        </el-radio-group>
      </div>
    </template>
    
    <el-table :data="leaderboard" style="width: 100%">
      <el-table-column type="index" label="排名" width="60" />
      <el-table-column label="用户">
        <template #default="{ row }">
          <div style="display: flex; align-items: center; gap: 10px">
            <el-avatar :src="row.avatar" :size="40" />
            <span>{{ row.fullName || row.username }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="college" label="学院" />
      <el-table-column label="在线时长">
        <template #default="{ row }">
          {{ formatTime(row.totalSeconds) }}
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<script setup lang="ts">
import { ref, watch, onMounted } from 'vue'
import { getOnlineLeaderboard } from '@/api/online'

const type = ref('month')
const leaderboard = ref<any[]>([])

const fetchLeaderboard = async () => {
  const res: any = await getOnlineLeaderboard(type.value, 10)
  leaderboard.value = res.data
}

watch(type, fetchLeaderboard)
onMounted(fetchLeaderboard)

const formatTime = (seconds: number) => {
  const hours = Math.floor(seconds / 3600)
  return `${hours}小时`
}
</script>
```

---

## 🎨 样式定制

### 自定义在线指示器

```vue
<style scoped>
.online-indicator {
  position: relative;
  display: inline-block;
  width: 12px;
  height: 12px;
}

.online-indicator::before {
  content: '';
  position: absolute;
  width: 100%;
  height: 100%;
  background: #67c23a;
  border-radius: 50%;
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0% {
    box-shadow: 0 0 0 0 rgba(103, 194, 58, 0.7);
  }
  70% {
    box-shadow: 0 0 0 10px rgba(103, 194, 58, 0);
  }
  100% {
    box-shadow: 0 0 0 0 rgba(103, 194, 58, 0);
  }
}
</style>
```

---

## ✅ 检查清单

- [ ] 在主布局中使用 `useOnlineStatus()`
- [ ] 添加 `OnlineUserList` 组件
- [ ] 测试心跳是否正常发送
- [ ] 测试页面关闭时是否下线
- [ ] 测试在线用户列表是否实时更新
- [ ] 测试在线统计是否准确

---

## 🎉 完成！

现在你的系统已经支持多用户同时在线功能了！

**下一步**:
- 查看 [完整文档](./ONLINE_USERS_GUIDE.md)
- 自定义样式和功能
- 添加更多统计图表

---

**文档版本**: v1.0  
**更新时间**: 2024-12-31
