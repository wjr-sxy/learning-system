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

    <el-main class="main-content">
      <!-- 顶部欢迎区域 -->
      <div class="welcome-section">
        <div class="welcome-content">
          <div class="welcome-text">
            <h2 class="welcome-title">欢迎回来, {{ userStore.user?.username }}!</h2>
            <p class="welcome-subtitle">准备好完成今天的学习目标了吗？</p>
          </div>
          <div class="welcome-stats">
            <div class="stat-item">
              <div class="stat-value">{{ userStore.user?.continuousCheckinDays || 0 }}</div>
              <div class="stat-label">连续打卡</div>
            </div>
            <div class="stat-divider"></div>
            <div class="stat-item">
              <div class="stat-value">{{ userStore.user?.points || 0 }}</div>
              <div class="stat-label">当前积分</div>
            </div>
          </div>
        </div>
      </div>

      <!-- 主体内容区域 -->
      <div class="dashboard-grid">
        <!-- 左侧主要内容区 -->
        <div class="main-area">
          <!-- 快捷操作区域 -->
          <el-card class="section-card" shadow="hover">
            <template #header>
              <div class="section-header">
                <div class="section-title">
                  <el-icon><Grid /></el-icon>
                  <span>快捷操作</span>
                </div>
              </div>
            </template>
            <div class="quick-actions-wrapper">
              <!-- 第一排：每日打卡（独立大卡片） -->
              <div class="quick-action-row">
                <div class="quick-action-main" @click="handleCheckin" :class="{ 'disabled': isCheckedIn }">
                  <div class="main-icon-wrapper" :class="{ 'checked': isCheckedIn }">
                    <el-icon class="main-icon"><Calendar /></el-icon>
                  </div>
                  <div class="main-info">
                    <span class="main-name">{{ isCheckedIn ? '今日已打卡' : '每日打卡' }}</span>
                    <span class="main-desc">{{ isCheckedIn ? '已完成今日目标，继续保持！' : '点击完成今日打卡，获得 +10 积分' }}</span>
                  </div>
                  <div class="main-status">
                    <el-tag v-if="isCheckedIn" type="success" effect="dark" size="large">
                      <el-icon><Check /></el-icon> 已完成
                    </el-tag>
                    <el-tag v-else type="warning" effect="dark" size="large">
                      <el-icon><Clock /></el-icon> 待打卡
                    </el-tag>
                  </div>
                </div>
              </div>

              <!-- 第二排：学习计划、补卡、积分商城 -->
              <div class="quick-action-row three-cols">
                <div class="quick-action-item" @click="router.push('/study-plan')">
                  <div class="action-icon-wrapper blue">
                    <el-icon class="action-icon"><Collection /></el-icon>
                  </div>
                  <div class="action-info">
                    <span class="action-name">学习计划</span>
                    <span class="action-desc">制定学习目标</span>
                  </div>
                </div>

                <div class="quick-action-item" @click="showReCheckinDialog">
                  <div class="action-icon-wrapper orange">
                    <el-icon class="action-icon"><RefreshLeft /></el-icon>
                  </div>
                  <div class="action-info">
                    <span class="action-name">补卡</span>
                    <span class="action-desc">补签漏打卡</span>
                  </div>
                </div>

                <div class="quick-action-item" @click="router.push('/shop')">
                  <div class="action-icon-wrapper yellow">
                    <el-icon class="action-icon"><ShoppingBag /></el-icon>
                  </div>
                  <div class="action-info">
                    <span class="action-name">积分商城</span>
                    <span class="action-desc">兑换奖励</span>
                  </div>
                </div>
              </div>

              <!-- 第三排：排行榜、我的课程、我的好友 -->
              <div class="quick-action-row three-cols">
                <div class="quick-action-item" @click="router.push('/leaderboard')">
                  <div class="action-icon-wrapper red">
                    <el-icon class="action-icon"><Trophy /></el-icon>
                  </div>
                  <div class="action-info">
                    <span class="action-name">排行榜</span>
                    <span class="action-desc">查看排名</span>
                  </div>
                </div>

                <div class="quick-action-item" @click="router.push('/courses')">
                  <div class="action-icon-wrapper green">
                    <el-icon class="action-icon"><Reading /></el-icon>
                  </div>
                  <div class="action-info">
                    <span class="action-name">我的课程</span>
                    <span class="action-desc">管理课程</span>
                  </div>
                </div>

                <div class="quick-action-item" @click="router.push('/friends')">
                  <div class="action-icon-wrapper purple">
                    <el-icon class="action-icon"><User /></el-icon>
                  </div>
                  <div class="action-info">
                    <span class="action-name">我的好友</span>
                    <span class="action-desc">好友互动</span>
                  </div>
                </div>
              </div>
            </div>
          </el-card>

          <!-- 学习统计 -->
          <el-card class="section-card" shadow="hover">
            <template #header>
              <div class="section-header">
                <div class="section-title">
                  <el-icon><TrendCharts /></el-icon>
                  <span>学习统计</span>
                </div>
              </div>
            </template>
            <div id="study-chart" style="width: 100%; height: 280px;"></div>
          </el-card>

          <!-- 打卡日历和最近动态 -->
          <div class="dual-panel">
            <el-card class="section-card calendar-card" shadow="hover">
              <template #header>
                <div class="section-header">
                  <div class="section-title">
                    <el-icon><Calendar /></el-icon>
                    <span>打卡日历</span>
                  </div>
                </div>
              </template>
              <el-calendar v-model="currentDate" class="compact-calendar">
                <template #dateCell="{ data }">
                  <div class="calendar-cell">
                    <span :class="{ 'is-today': data.isSelected }">
                      {{ data.day.split('-').slice(2).join('') }}
                    </span>
                    <div class="cell-marks">
                      <span v-if="isDateCheckedIn(data.day)" class="check-mark">✓</span>
                      <span v-else-if="canReCheckin(data.day)" class="recheck-mark" @click.stop="handleReCheckin(data.day)">补</span>
                    </div>
                  </div>
                </template>
              </el-calendar>
            </el-card>

            <el-card class="section-card history-card" shadow="hover">
              <template #header>
                <div class="section-header">
                  <div class="section-title">
                    <el-icon><Timer /></el-icon>
                    <span>最近动态</span>
                  </div>
                </div>
              </template>
              <div class="history-list">
                <div v-for="(item, index) in history.slice(0, 8)" :key="index" class="history-item">
                  <div class="history-icon">
                    <el-icon><CircleCheckFilled /></el-icon>
                  </div>
                  <div class="history-info">
                    <div class="history-title">完成打卡</div>
                    <div class="history-time">{{ item.checkinDate }} {{ formatTime(item.checkinTime) }}</div>
                  </div>
                  <div class="history-duration">{{ item.studyDuration }}分钟</div>
                </div>
                <el-empty v-if="history.length === 0" description="暂无打卡记录" :image-size="80" />
              </div>
            </el-card>
          </div>

          <!-- 在线用户和聊天室 -->
          <div class="dual-panel">
            <OnlineUserList />
            <ChatRoom />
          </div>
        </div>

        <!-- 右侧边栏 -->
        <div class="sidebar">
          <AchievementWall />
        </div>
      </div>
    </el-main>

    <!-- 补卡对话框 -->
    <el-dialog
      v-model="reCheckinDialogVisible"
      title="补卡"
      width="500px"
      destroy-on-close
    >
      <div class="recheckin-dialog-content">
        <p class="recheckin-info">请选择要补卡的日期（本月内未打卡的日期）</p>
        <div class="recheckin-dates">
          <div
            v-for="date in availableReCheckinDates"
            :key="date"
            class="recheckin-date-item"
            @click="handleReCheckin(date)"
          >
            <span class="date">{{ date }}</span>
            <span class="cost">消耗 20 积分</span>
          </div>
          <el-empty v-if="availableReCheckinDates.length === 0" description="本月没有可补卡的日期" :image-size="80" />
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { useUserStore } from '../stores/user'
import { useRouter } from 'vue-router'
import { onMounted, ref, computed } from 'vue'
import { getCheckinStatus, dailyCheckin, getCheckinHistory, reCheckin, reCheckinWithCoupon } from '../api/checkin'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Coin, Calendar, Collection, RefreshLeft, ShoppingBag, Trophy, Reading, User,
  Grid, TrendCharts, Timer, CircleCheckFilled, Check, Clock
} from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import dayjs from 'dayjs'

import OnlineUserList from '../components/OnlineUserList.vue'
import ChatRoom from '../components/ChatRoom.vue'
import NotificationCenter from '../components/NotificationCenter.vue'
import AccountSwitcher from '../components/AccountSwitcher.vue'
import AchievementWall from '../components/AchievementWall.vue'

const userStore = useUserStore()
const router = useRouter()
const isCheckedIn = ref(false)
const history = ref<any[]>([])
const currentDate = ref(new Date())
const reCheckinDialogVisible = ref(false)
let chartInstance: any = null

// 可补卡的日期列表
const availableReCheckinDates = computed(() => {
  const dates: string[] = []
  const today = dayjs().startOf('day')
  const startOfMonth = dayjs().startOf('month')

  for (let d = startOfMonth; d.isBefore(today); d = d.add(1, 'day')) {
    const dateStr = d.format('YYYY-MM-DD')
    if (!checkinDates.value.has(dateStr)) {
      dates.push(dateStr)
    }
  }
  return dates.reverse()
})

const initChart = () => {
  const chartDom = document.getElementById('study-chart')
  if (!chartDom) return

  if (chartInstance) {
    chartInstance.dispose()
  }
  chartInstance = echarts.init(chartDom)

  const last7Days = history.value.slice(0, 7).reverse()
  const dates = last7Days.map((item: any) => item.checkinDate.slice(5))
  const durations = last7Days.map((item: any) => item.studyDuration)

  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '10%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: dates,
      axisLine: { lineStyle: { color: '#ddd' } },
      axisLabel: { color: '#666' }
    },
    yAxis: {
      type: 'value',
      name: '分钟',
      axisLine: { show: false },
      splitLine: { lineStyle: { color: '#f0f0f0' } },
      axisLabel: { color: '#666' }
    },
    series: [{
      data: durations,
      type: 'bar',
      barWidth: '50%',
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#667eea' },
          { offset: 1, color: '#764ba2' }
        ]),
        borderRadius: [4, 4, 0, 0]
      }
    }]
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
  return date.isBefore(today) && date.month() === today.month() && !checkinDates.value.has(day)
}

const formatTime = (time: string) => {
  return dayjs(time).format('HH:mm')
}

const showReCheckinDialog = () => {
  reCheckinDialogVisible.value = true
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
    reCheckinDialogVisible.value = false
    loadData()
  } catch (error: any) {
    if (error !== 'cancel') {
      if (error.message && error.message.includes('本月补卡次数已用完')) {
        const coupons = userStore.user?.recheckinCoupons || 0
        if (coupons > 0) {
          try {
            await ElMessageBox.confirm(
              `本月补卡次数已用完，您有 ${coupons} 张补卡券，是否使用补卡券进行补卡？`,
              '使用补卡券',
              {
                confirmButtonText: '使用补卡券',
                cancelButtonText: '取消',
                type: 'info',
              }
            )
            await reCheckinWithCoupon(date)
            ElMessage.success('补卡成功！消耗 1 张补卡券')
            userStore.user.recheckinCoupons = coupons - 1
            reCheckinDialogVisible.value = false
            loadData()
            await userStore.fetchUser()
          } catch (couponError: any) {
            if (couponError !== 'cancel') {
              ElMessage.error(couponError.message || '补卡失败')
            }
          }
        } else {
          ElMessage.error('本月补卡次数已用完，您没有补卡券，请前往商城购买')
        }
      } else {
        ElMessage.error(error.message || '补卡失败')
      }
    }
  }
}
</script>

<style scoped>
.dashboard-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e8ec 100%);
}

.main-header {
  background: white !important;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  padding: 0;
  height: 64px;
  line-height: 64px;
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 100%;
  max-width: 1600px;
  margin: 0 auto;
  padding: 0 32px;
}

.logo-section h1 {
  margin: 0;
  font-size: 24px;
  font-weight: 700;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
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
}

.points-badge {
  display: flex;
  align-items: center;
  gap: 6px;
  background: linear-gradient(135deg, #FFD26F 0%, #FF8C00 100%);
  color: white;
  padding: 8px 16px;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 600;
  transition: all 0.3s;
  box-shadow: 0 2px 8px rgba(255, 140, 0, 0.3);
}

.points-badge:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(255, 140, 0, 0.4);
}

.main-content {
  max-width: 1600px;
  margin: 0 auto;
  padding: 24px 32px;
}

/* 欢迎区域 */
.welcome-section {
  margin-bottom: 24px;
}

.welcome-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.1) 0%, rgba(118, 75, 162, 0.1) 100%);
  border-radius: 16px;
  padding: 24px 32px;
  border: 1px solid rgba(102, 126, 234, 0.2);
}

.welcome-title {
  margin: 0;
  font-size: 24px;
  font-weight: 700;
  color: #333;
}

.welcome-subtitle {
  margin: 8px 0 0;
  font-size: 14px;
  color: #666;
}

.welcome-stats {
  display: flex;
  align-items: center;
  gap: 24px;
}

.stat-item {
  text-align: center;
}

.stat-value {
  font-size: 32px;
  font-weight: 700;
  color: #667eea;
  line-height: 1;
}

.stat-label {
  font-size: 12px;
  color: #999;
  margin-top: 4px;
}

.stat-divider {
  width: 1px;
  height: 40px;
  background: #ddd;
}

/* 主体网格布局 */
.dashboard-grid {
  display: grid;
  grid-template-columns: 1fr 360px;
  gap: 24px;
}

.main-area {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.sidebar {
  position: sticky;
  top: 88px;
  height: fit-content;
}

/* 卡片通用样式 */
.section-card {
  border-radius: 16px;
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06) !important;
  transition: all 0.3s;
}

.section-card:hover {
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1) !important;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.section-title .el-icon {
  font-size: 20px;
  color: #667eea;
}

/* 快捷操作三排布局 */
.quick-actions-wrapper {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.quick-action-row {
  display: flex;
  gap: 16px;
}

.quick-action-row.three-cols {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
}

/* 第一排：每日打卡主卡片 */
.quick-action-main {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 24px 32px;
  border-radius: 16px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 4px 16px rgba(102, 126, 234, 0.3);
}

.quick-action-main:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 28px rgba(102, 126, 234, 0.4);
}

.quick-action-main.disabled {
  background: linear-gradient(135deg, #4caf50 0%, #66bb6a 100%);
  cursor: default;
}

.quick-action-main.disabled:hover {
  transform: none;
  box-shadow: 0 4px 16px rgba(76, 175, 80, 0.3);
}

.main-icon-wrapper {
  width: 72px;
  height: 72px;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
  backdrop-filter: blur(10px);
}

.main-icon-wrapper.checked {
  background: rgba(255, 255, 255, 0.3);
}

.main-icon {
  font-size: 36px;
  color: white;
}

.main-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.main-name {
  font-size: 22px;
  font-weight: 700;
  color: white;
}

.main-desc {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.8);
}

.main-status .el-tag {
  font-size: 14px;
  padding: 8px 16px;
  border-radius: 20px;
}

/* 第二、三排：快捷操作项 */
.quick-action-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  padding: 24px 16px;
  border-radius: 12px;
  background: #f8f9fa;
  cursor: pointer;
  transition: all 0.3s;
  border: 2px solid transparent;
}

.quick-action-item:hover {
  background: white;
  border-color: #667eea;
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(102, 126, 234, 0.2);
}

.action-icon-wrapper {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  background: white;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.action-icon-wrapper.blue { background: linear-gradient(135deg, #e3f2fd 0%, #bbdefb 100%); }
.action-icon-wrapper.orange { background: linear-gradient(135deg, #fff3e0 0%, #ffe0b2 100%); }
.action-icon-wrapper.yellow { background: linear-gradient(135deg, #fffde7 0%, #fff9c4 100%); }
.action-icon-wrapper.red { background: linear-gradient(135deg, #ffebee 0%, #ffcdd2 100%); }
.action-icon-wrapper.green { background: linear-gradient(135deg, #e8f5e9 0%, #c8e6c9 100%); }
.action-icon-wrapper.purple { background: linear-gradient(135deg, #f3e5f5 0%, #e1bee7 100%); }

.action-icon {
  font-size: 28px;
  color: #667eea;
}

.action-info {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.action-name {
  font-size: 15px;
  font-weight: 600;
  color: #333;
}

.action-desc {
  font-size: 12px;
  color: #999;
}

/* 双面板布局 */
.dual-panel {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 24px;
}

/* 日历样式 */
.compact-calendar :deep(.el-calendar__header) {
  padding: 12px 20px;
}

.compact-calendar :deep(.el-calendar__body) {
  padding: 12px 20px 20px;
}

.compact-calendar :deep(.el-calendar-day) {
  height: 50px;
  padding: 4px;
}

.calendar-cell {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  font-size: 14px;
}

.cell-marks {
  display: flex;
  gap: 4px;
  margin-top: 2px;
}

.check-mark {
  color: #4caf50;
  font-weight: bold;
  font-size: 14px;
}

.recheck-mark {
  color: white;
  font-size: 12px;
  background: #ff9800;
  padding: 0 6px;
  border-radius: 4px;
  cursor: pointer;
}

/* 历史记录列表 */
.history-list {
  max-height: 320px;
  overflow-y: auto;
}

.history-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;
}

.history-item:last-child {
  border-bottom: none;
}

.history-icon {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 16px;
}

.history-info {
  flex: 1;
}

.history-title {
  font-size: 14px;
  font-weight: 500;
  color: #333;
}

.history-time {
  font-size: 12px;
  color: #999;
  margin-top: 2px;
}

.history-duration {
  font-size: 14px;
  font-weight: 600;
  color: #667eea;
}

/* 补卡对话框 */
.recheckin-dialog-content {
  padding: 10px 0;
}

.recheckin-info {
  color: #666;
  margin-bottom: 16px;
  font-size: 14px;
}

.recheckin-dates {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.recheckin-date-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: #f8f9fa;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.recheckin-date-item:hover {
  background: #e3f2fd;
  transform: translateX(4px);
}

.recheckin-date-item .date {
  font-weight: 500;
  color: #333;
}

.recheckin-date-item .cost {
  font-size: 12px;
  color: #ff9800;
}

/* 响应式布局 */
@media (max-width: 1400px) {
  .dashboard-grid {
    grid-template-columns: 1fr 320px;
  }

  .quick-action-main {
    padding: 20px 24px;
  }

  .main-icon-wrapper {
    width: 60px;
    height: 60px;
  }

  .main-icon {
    font-size: 28px;
  }

  .main-name {
    font-size: 18px;
  }

  .main-desc {
    font-size: 12px;
  }
}

@media (max-width: 1200px) {
  .dashboard-grid {
    grid-template-columns: 1fr;
  }

  .sidebar {
    position: static;
  }

  .dual-panel {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .header-content {
    padding: 0 16px;
  }

  .main-content {
    padding: 16px;
  }

  .welcome-content {
    flex-direction: column;
    gap: 20px;
    text-align: center;
  }

  .quick-action-row.three-cols {
    grid-template-columns: repeat(2, 1fr);
  }

  .quick-action-main {
    flex-direction: column;
    text-align: center;
    gap: 12px;
    padding: 20px;
  }

  .main-info {
    align-items: center;
  }

  .action-info {
    display: none;
  }

  .quick-action-item {
    padding: 16px;
  }
}
</style>
