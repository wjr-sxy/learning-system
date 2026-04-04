<template>
  <div class="dashboard-container">
    <el-header class="main-header">
      <div class="header-content container">
        <div class="logo-section">
          <h1>学习打卡系统</h1>
        </div>
        <div class="header-actions">
          <div class="user-info" v-if="userStore.user">
            <span class="points-badge" @click="router.push('/points')" style="cursor: pointer; margin-right: 15px;">
              <el-icon><Coin /></el-icon>
              {{ userStore.user.points }}
            </span>
            <NotificationCenter />
            <AccountSwitcher />
          </div>
        </div>
      </div>
    </el-header>

    <el-main class="container">
      <div class="welcome-section mb-4">
        <h2 class="welcome-title">欢迎回来, {{ userStore.user?.username }}!</h2>
        <p class="welcome-subtitle">准备好完成今天的学习目标了吗？</p>
      </div>

      <el-row :gutter="20">
        <!-- Check-in Card -->
        <el-col :xs="24" :sm="12" :md="8" class="mb-4">
          <el-card class="action-card h-100" shadow="hover">
            <template #header>
              <div class="card-header">
                <span>每日打卡</span>
                <el-tag :type="isCheckedIn ? 'success' : 'warning'" effect="dark">
                  {{ isCheckedIn ? '已完成' : '未完成' }}
                </el-tag>
              </div>
            </template>
            <div class="card-body flex-center flex-column">
              <div class="checkin-circle" :class="{ 'checked': isCheckedIn }" @click="handleCheckin">
                <el-icon v-if="isCheckedIn" class="check-icon"><Select /></el-icon>
                <span v-else>打卡</span>
              </div>
              <p class="checkin-tip mt-2">{{ isCheckedIn ? '真棒！你已获得积分。' : '点击打卡 +10 积分' }}</p>
              <div class="mt-2">
                 <el-tag type="info" effect="plain">已连续打卡 {{ userStore.user?.continuousCheckinDays || 0 }} 天</el-tag>
              </div>
            </div>
          </el-card>
        </el-col>

        <!-- Quick Actions -->
        <el-col :xs="24" :sm="12" :md="16" class="mb-4">
          <el-card class="action-card h-100" shadow="hover">
            <template #header>
              <div class="card-header">
                <span>快捷操作</span>
              </div>
            </template>
            <div class="quick-actions-grid">
              <div class="quick-action-item" @click="router.push('/study-plan')">
                <el-icon class="action-icon" color="#409EFF"><Collection /></el-icon>
                <span>我的计划</span>
              </div>
              <div class="quick-action-item" @click="router.push('/shop')">
                <el-icon class="action-icon" color="#E6A23C"><Shop /></el-icon>
                <span>积分商城</span>
              </div>
              <div class="quick-action-item" @click="router.push('/leaderboard')">
                <el-icon class="action-icon" color="#F56C6C"><Trophy /></el-icon>
                <span>排行榜</span>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <!-- Statistics Section -->
      <el-row :gutter="20" class="mb-4">
          <el-col :span="24">
              <el-card shadow="hover">
                  <template #header>
                      <div class="card-header">
                          <span>学习统计</span>
                      </div>
                  </template>
                  <div id="study-chart" style="width: 100%; height: 300px;"></div>
              </el-card>
          </el-col>
      </el-row>

      <!-- Calendar & History Section -->
      <el-row :gutter="20">
          <!-- Calendar View -->
          <el-col :xs="24" :lg="12" class="mb-4">
             <el-card class="history-card h-100" shadow="hover">
                 <template #header>
                     <div class="card-header">
                         <span>打卡日历</span>
                     </div>
                 </template>
                 <el-calendar v-model="currentDate">
                     <template #dateCell="{ data }">
                        <div class="calendar-cell">
                            <p :class="{ 'is-today': data.isSelected }">
                                {{ data.day.split('-').slice(1).join('-') }}
                                <span v-if="isDateCheckedIn(data.day)" class="check-mark">✔️</span>
                                <span v-else-if="canReCheckin(data.day)" class="recheck-mark" @click.stop="handleReCheckin(data.day)">补</span>
                            </p>
                        </div>
                     </template>
                 </el-calendar>
             </el-card>
          </el-col>

          <!-- History Table -->
          <el-col :xs="24" :lg="12" class="mb-4">
              <el-card class="history-card h-100" shadow="hover">
                <template #header>
                  <div class="card-header">
                    <span>最近动态</span>
                  </div>
                </template>
                <el-table :data="history" style="width: 100%" stripe :empty-text="'暂无打卡记录'" height="400">
                  <el-table-column prop="checkinDate" label="日期">
                     <template #default="scope">
                        <el-icon><Calendar /></el-icon> {{ scope.row.checkinDate }}
                     </template>
                  </el-table-column>
                  <el-table-column prop="checkinTime" label="时间">
                      <template #default="scope">
                          {{ formatTime(scope.row.checkinTime) }}
                      </template>
                  </el-table-column>
                  <el-table-column prop="studyDuration" label="时长">
                    <template #default="scope">
                      <el-tag size="small" type="info">{{ scope.row.studyDuration }} 分钟</el-tag>
                    </template>
                  </el-table-column>
                </el-table>
              </el-card>
          </el-col>
      </el-row>

      <!-- Online Users & Chat Section -->
      <el-row :gutter="20" class="mb-4">
          <el-col :xs="24" :md="8" class="mb-4">
              <OnlineUserList />
          </el-col>
          <el-col :xs="24" :md="16" class="mb-4">
              <ChatRoom />
          </el-col>
      </el-row>
    </el-main>

  </div>
</template>

<script setup lang="ts">
import { useUserStore } from '../stores/user'
import { useRouter } from 'vue-router'
import { onMounted, ref, computed } from 'vue'
import { getCheckinStatus, dailyCheckin, getCheckinHistory, reCheckin } from '../api/checkin'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Coin, Select, Collection, Shop, Trophy, Calendar } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import dayjs from 'dayjs'

import OnlineUserList from '../components/OnlineUserList.vue'
import ChatRoom from '../components/ChatRoom.vue'
import NotificationCenter from '../components/NotificationCenter.vue'
import AccountSwitcher from '../components/AccountSwitcher.vue'

const userStore = useUserStore()
const router = useRouter()
const isCheckedIn = ref(false)
const history = ref([])
const currentDate = ref(new Date())
let chartInstance: any = null

const initChart = () => {
    const chartDom = document.getElementById('study-chart')
    if (!chartDom) return
    
    if (chartInstance) {
        chartInstance.dispose()
    }
    chartInstance = echarts.init(chartDom)
    
    // Process history data for chart
    // Assume history is sorted by date desc, take last 7 days
    const last7Days = history.value.slice(0, 7).reverse()
    const dates = last7Days.map((item: any) => item.checkinDate)
    const durations = last7Days.map((item: any) => item.studyDuration)

    const option = {
        title: {
            text: '近7天学习时长',
            left: 'center'
        },
        tooltip: {
            trigger: 'axis'
        },
        xAxis: {
            type: 'category',
            data: dates
        },
        yAxis: {
            type: 'value',
            name: '分钟'
        },
        series: [
            {
                data: durations,
                type: 'bar',
                showBackground: true,
                backgroundStyle: {
                    color: 'rgba(180, 180, 180, 0.2)'
                },
                itemStyle: {
                    color: '#409EFF'
                }
            }
        ]
    }
    chartInstance.setOption(option)
}

const loadData = async () => {
    if (userStore.user) {
        try {
            const statusRes: any = await getCheckinStatus()
            isCheckedIn.value = statusRes.data
            
            const historyRes: any = await getCheckinHistory()
            history.value = historyRes.data
            
            // Init chart after data loaded
            setTimeout(() => {
                initChart()
            }, 100)
        } catch (error) {
            console.error(error)
        }
    }
}

const checkinDates = computed(() => {
    return new Set(history.value.map((item: any) => item.checkinDate))
})

const isDateCheckedIn = (day: string) => {
    return checkinDates.value.has(day)
}

const canReCheckin = (day: string) => {
    const date = dayjs(day)
    const today = dayjs().startOf('day')
    // Past date, not checked in, same month as today (simplification for now, backend checks logic too)
    // Actually backend allows recheckin for current month.
    // So date < today AND date.month() === today.month()
    return date.isBefore(today) && date.month() === today.month() && !checkinDates.value.has(day)
}

const formatTime = (time: string) => {
    return dayjs(time).format('HH:mm:ss')
}

onMounted(() => {
    loadData()
    window.addEventListener('resize', () => {
        chartInstance && chartInstance.resize()
    })
})

const handleCheckin = async () => {
  if (isCheckedIn.value) return
  if (!userStore.user) return
  try {
      await dailyCheckin()
      ElMessage.success('打卡成功！获得 +10 积分')
      userStore.user.points += 10
      // Optimistic update
      userStore.user.continuousCheckinDays = (userStore.user.continuousCheckinDays || 0) + 1
      isCheckedIn.value = true
      loadData()
  } catch (error: any) {
      ElMessage.error(error.message || '打卡失败')
  }
}

const handleReCheckin = async (date: string) => {
    if (!userStore.user) return
    try {
        await ElMessageBox.confirm(
            `补卡将消耗 20 积分，确定要补卡吗？(日期: ${date})`,
            '补卡确认',
            {
                confirmButtonText: '确定',
                cancelButtonText: '取消',
                type: 'warning',
            }
        )
        
        await reCheckin(date)
        ElMessage.success('补卡成功！消耗 20 积分')
        userStore.user.points -= 20
        loadData()
    } catch (error: any) {
        if (error !== 'cancel') {
             ElMessage.error(error.message || '补卡失败')
        }
    }
}
</script>

<style scoped>
.dashboard-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #F5F7FA 0%, #E8ECF1 100%);
}

.main-header {
  background: var(--bg-color-white) !important;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  padding: 0;
  height: 64px;
  line-height: 64px;
  transition: all var(--transition-base);
  position: sticky;
  top: 0;
  z-index: var(--z-sticky);
  backdrop-filter: blur(10px);
  background: rgba(255, 255, 255, 0.95) !important;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 100%;
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 24px;
}

.logo-section {
  display: flex;
  align-items: center;
  gap: 12px;
}

.logo-section h1 {
  margin: 0;
  font-size: var(--font-xl);
  font-weight: 700;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  letter-spacing: 0.5px;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 16px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 16px;
  background: linear-gradient(135deg, #FFFFFF 0%, #F8F9FA 100%);
  border-radius: var(--radius-circle);
  transition: all var(--transition-base);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.user-info:hover {
  background: linear-gradient(135deg, #F8F9FA 0%, #EBEEF5 100%);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
}

.points-badge {
  display: flex;
  align-items: center;
  gap: 6px;
  background: linear-gradient(135deg, #FFD26F 0%, #FF8C00 100%);
  color: white;
  padding: 6px 14px;
  border-radius: var(--radius-circle);
  font-size: var(--font-sm);
  font-weight: 700;
  transition: all var(--transition-base);
  box-shadow: 0 2px 8px rgba(255, 140, 0, 0.3);
  cursor: pointer;
}

.points-badge:hover {
  background: linear-gradient(135deg, #FF8C00 0%, #FF6B00 100%);
  transform: translateY(-2px) scale(1.05);
  box-shadow: 0 4px 12px rgba(255, 140, 0, 0.4);
}

.welcome-section {
  margin-top: 32px;
  padding: 32px;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.1) 0%, rgba(118, 75, 162, 0.1) 100%);
  border-radius: var(--radius-lg);
  border: 1px solid rgba(102, 126, 234, 0.2);
  box-shadow: 0 4px 16px rgba(102, 126, 234, 0.1);
  animation: fadeInDown 0.6s ease-out;
}

.welcome-title {
  margin: 0;
  font-size: var(--font-2xl);
  font-weight: 700;
  color: var(--text-primary);
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.welcome-subtitle {
  margin: 8px 0 0;
  font-size: var(--font-md);
  color: var(--text-secondary);
  font-weight: 500;
}

.action-card {
  height: 100%;
  display: flex;
  flex-direction: column;
  transition: all var(--transition-base);
  border-radius: var(--radius-lg) !important;
  border: 1px solid var(--border-color-lighter);
  animation: fadeInUp 0.6s ease-out;
  animation-fill-mode: both;
}

.action-card:nth-child(1) { animation-delay: 0.1s; }
.action-card:nth-child(2) { animation-delay: 0.2s; }
.action-card:nth-child(3) { animation-delay: 0.3s; }

.action-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.15) !important;
  border-color: var(--primary-color-light);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: var(--font-md);
  font-weight: 600;
  color: var(--text-primary);
}

.card-body {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  text-align: center;
  padding: 24px 0;
}

.checkin-circle {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  background: linear-gradient(135deg, #409EFF, #36d1dc);
  color: white;
  display: flex;
  justify-content: center;
  align-items: center;
  font-size: var(--font-lg);
  font-weight: 700;
  cursor: pointer;
  transition: all var(--transition-base);
  box-shadow: 0 8px 24px rgba(64, 158, 255, 0.4);
  position: relative;
  overflow: hidden;
}

.checkin-circle::before {
  content: '';
  position: absolute;
  top: 50%;
  left: 50%;
  width: 0;
  height: 0;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.3);
  transform: translate(-50%, -50%);
  transition: width 0.6s, height 0.6s;
}

.checkin-circle:hover::before {
  width: 120px;
  height: 120px;
}

.checkin-circle:hover {
  transform: scale(1.1) rotate(5deg);
  box-shadow: 0 12px 32px rgba(64, 158, 255, 0.5);
}

.checkin-circle.checked {
  background: linear-gradient(135deg, #67C23A, #a8e063);
  cursor: default;
  box-shadow: 0 8px 24px rgba(103, 194, 58, 0.4);
}

.checkin-circle.checked:hover {
  transform: scale(1.05);
  box-shadow: 0 8px 24px rgba(103, 194, 58, 0.4);
}

.check-icon {
  font-size: 48px;
  position: relative;
  z-index: 1;
  animation: checkBounce 0.6s ease-out;
}

@keyframes checkBounce {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.2); }
}

.checkin-tip {
  font-size: var(--font-sm);
  color: var(--text-secondary);
  margin-top: 12px;
  font-weight: 500;
}

.quick-actions-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
  padding: 24px 0;
}

.quick-action-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  transition: all var(--transition-base);
  padding: 20px;
  border-radius: var(--radius-base);
  background: linear-gradient(135deg, #FFFFFF 0%, #F8F9FA 100%);
  border: 1px solid var(--border-color-lighter);
}

.quick-action-item:hover {
  transform: translateY(-6px);
  background: linear-gradient(135deg, #F8F9FA 0%, #EBEEF5 100%);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
  border-color: var(--primary-color-light);
}

.action-icon {
  font-size: 40px;
  transition: all var(--transition-base);
}

.quick-action-item:hover .action-icon {
  transform: scale(1.2) rotate(10deg);
}

.quick-action-item span {
  font-size: var(--font-base);
  font-weight: 600;
  color: var(--text-primary);
}

.history-card {
  animation: fadeInUp 0.6s ease-out 0.4s;
  animation-fill-mode: both;
}

.calendar-cell {
  text-align: center;
  height: 100%;
  padding: 4px;
}

.check-mark {
  color: var(--success-color);
  font-weight: bold;
  font-size: 18px;
  display: block;
  margin-top: 4px;
  animation: bounceIn 0.5s ease-out;
}

@keyframes bounceIn {
  0% { transform: scale(0); }
  50% { transform: scale(1.2); }
  100% { transform: scale(1); }
}

.recheck-mark {
  color: var(--warning-color);
  font-weight: bold;
  font-size: 14px;
  display: block;
  margin-top: 4px;
  cursor: pointer;
  padding: 2px 6px;
  border-radius: var(--radius-sm);
  background: var(--warning-color-light);
  color: white;
  transition: all var(--transition-base);
}

.recheck-mark:hover {
  background: var(--warning-color);
  transform: scale(1.1);
}

:deep(.el-calendar-table .el-calendar-day) {
  height: 70px;
  padding: 8px;
  transition: all var(--transition-base);
}

:deep(.el-calendar-table .el-calendar-day:hover) {
  background: var(--primary-color-lightest);
  border-radius: var(--radius-sm);
}

:deep(.el-table) {
  border-radius: var(--radius-base);
  overflow: hidden;
}

:deep(.el-table th) {
  background: var(--bg-color-base) !important;
  font-weight: 600;
  color: var(--text-primary);
}

:deep(.el-table tr:hover) {
  background: var(--primary-color-lightest) !important;
}

/* Responsive Adjustments */
@media (max-width: 1200px) {
  .header-content {
    max-width: 100%;
  }
}

@media (max-width: 768px) {
  .header-content {
    padding: 0 16px;
  }
  
  .logo-section h1 {
    font-size: var(--font-md);
  }
  
  .welcome-section {
    padding: 24px 20px;
    margin-top: 20px;
  }
  
  .welcome-title {
    font-size: var(--font-xl);
  }
  
  .welcome-subtitle {
    font-size: var(--font-base);
  }
  
  .quick-actions-grid {
    grid-template-columns: repeat(1, 1fr);
    gap: 16px;
  }
  
  .checkin-circle {
    width: 100px;
    height: 100px;
  }
  
  .check-icon {
    font-size: 40px;
  }
}
</style>
