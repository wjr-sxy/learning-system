<template>
  <div class="dashboard-container">
    <el-header class="main-header">
      <div class="header-content container">
        <div class="logo-section">
          <h1>学习打卡系统</h1>
        </div>
        <div class="header-actions">
          <div class="user-info" v-if="userStore.user">
            <NotificationCenter />
            <AccountSwitcher />
            
            <!-- Avatar Frame Integration -->
            <div class="user-avatar-container" @click="router.push('/profile')" style="cursor: pointer; position: relative; margin-left: 15px; width: 40px; height: 40px;">
              <AvatarFrame 
                :avatar-url="userStore.user.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'"
                :frame-url="userStore.user.currentAvatarFrame || ''"
                :size="40"
              />
            </div>

            <span class="points-badge" @click="router.push('/profile/points')" style="cursor: pointer; margin-left: 15px;">
              <el-icon><Coin /></el-icon>
              {{ userStore.user.points }}
            </span>
          </div>
        </div>
      </div>
    </el-header>

    <el-main class="container">
      <div class="student-dashboard">
        <el-row :gutter="8">
            <!-- Left Column: Main Content -->
            <el-col :span="15">
                <!-- Welcome Section -->
                <div class="welcome-section mb-5">
                  <div class="welcome-card">
                    <div class="welcome-content">
                      <h1>欢迎回来，{{ userStore.user?.username }}!</h1>
                      <p class="welcome-subtitle">继续你的学习之旅，今天也要加油哦！</p>
                      <div class="welcome-stats">
                        <div class="stat-item">
                          <div class="stat-value">{{ userStore.user?.continuousCheckinDays || 0 }}</div>
                          <div class="stat-label">连续打卡天数</div>
                        </div>
                        <div class="stat-divider"></div>
                        <div class="stat-item">
                          <div class="stat-value">{{ userStore.user?.points || 0 }}</div>
                          <div class="stat-label">总积分</div>
                        </div>
                        <div class="stat-divider"></div>
                        <div class="stat-item" @click="showOnlineDetails" style="cursor: pointer">
                          <div class="stat-value">{{ formattedTodayOnline }}</div>
                          <div class="stat-label">今日在线</div>
                        </div>
                        <div class="stat-divider"></div>
                        <div class="stat-item">
                          <div class="stat-value">{{ courses.length }}</div>
                          <div class="stat-label">已加入课程</div>
                        </div>
                      </div>
                    </div>
                    <div class="welcome-actions">
                      <el-button type="primary" size="large" @click="joinDialogVisible = true">
                        <el-icon><Plus /></el-icon>
                        加入课程
                      </el-button>
                    </div>
                  </div>
                </div>

                <!-- Teacher Tasks (Optimized) -->
                <TeacherTasks class="mb-4" />

                <!-- Quick Actions -->
                <div class="quick-actions-section mb-4">
                  <h2 class="section-title" style="margin-bottom: 12px;">快捷操作</h2>
                  
                  <!-- 第一排：每日打卡（独立大卡片） -->
                  <div class="quick-action-row mb-2">
                    <div class="quick-action-main" @click="handleQuickCheckin" :class="{ 'checked': isCheckedInToday }">
                      <div class="main-icon-wrapper">
                        <el-icon size="24"><Calendar /></el-icon>
                      </div>
                      <div class="main-info">
                        <span class="main-name">{{ isCheckedInToday ? '今日已打卡' : '每日打卡' }}</span>
                        <span class="main-desc">{{ isCheckedInToday ? '已完成今日目标，继续保持！' : '点击完成今日打卡，获得 +10 积分' }}</span>
                      </div>
                      <div class="main-status">
                        <el-tag v-if="isCheckedInToday" type="success" effect="dark" size="default">
                          <el-icon><Check /></el-icon> 已完成
                        </el-tag>
                        <el-tag v-else type="warning" effect="dark" size="default">
                          <el-icon><Clock /></el-icon> 待打卡
                        </el-tag>
                      </div>
                    </div>
                  </div>

                  <!-- 第二排：学习计划、补卡、积分商城 -->
                  <div class="quick-action-row three-cols mb-2">
                    <div class="quick-action-item" @click="router.push('/study-plan')">
                      <div class="action-icon-wrapper study-plan-icon">
                        <el-icon size="24"><List /></el-icon>
                      </div>
                      <div class="action-info">
                        <span class="action-name">学习计划</span>
                        <span class="action-desc">制定学习目标</span>
                      </div>
                    </div>

                    <div class="quick-action-item" @click="showReCheckinDialog">
                      <div class="action-icon-wrapper recheckin-icon">
                        <el-icon size="24"><RefreshRight /></el-icon>
                      </div>
                      <div class="action-info">
                        <span class="action-name">补卡</span>
                        <span class="action-desc">补签漏打卡</span>
                      </div>
                    </div>

                    <div class="quick-action-item" @click="router.push('/shop')">
                      <div class="action-icon-wrapper shop-icon">
                        <el-icon size="24"><Shop /></el-icon>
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
                      <div class="action-icon-wrapper leaderboard-icon">
                        <el-icon size="24"><Trophy /></el-icon>
                      </div>
                      <div class="action-info">
                        <span class="action-name">排行榜</span>
                        <span class="action-desc">查看排名</span>
                      </div>
                    </div>

                    <div class="quick-action-item" @click="router.push('/student/courses')">
                      <div class="action-icon-wrapper courses-icon">
                        <el-icon size="24"><Reading /></el-icon>
                      </div>
                      <div class="action-info">
                        <span class="action-name">我的课程</span>
                        <span class="action-desc">管理课程</span>
                      </div>
                    </div>

                    <div class="quick-action-item" @click="router.push('/friends')">
                      <div class="action-icon-wrapper friends-icon">
                        <el-icon size="24"><User /></el-icon>
                      </div>
                      <div class="action-info">
                        <span class="action-name">我的好友</span>
                        <span class="action-desc">好友互动</span>
                      </div>
                    </div>
                  </div>
                </div>


            </el-col>
            
            <!-- Right Column: Stats & Achievements -->
            <el-col :span="9">
                <!-- Announcement Bar -->
                <AnnouncementBar />

                <!-- Capability Radar -->
                <el-card class="mb-2" shadow="never" :body-style="{ padding: '8px' }">
                    <template #header>
                        <div class="font-bold" style="font-size: 12px;">能力维度</div>
                    </template>
                    <div ref="radarChart" style="height: 140px;"></div>
                </el-card>

                <!-- Achievement Wall -->
                <AchievementWall />
            </el-col>
        </el-row>
      </div>
      
      <!-- Join Course Dialog -->
      <el-dialog v-model="joinDialogVisible" title="加入课程" width="500px" center>
        <el-form :model="joinForm" :rules="joinFormRules" ref="joinFormRef" label-position="top">
          <el-form-item label="课程码" prop="courseCode">
            <el-input 
              v-model="joinForm.courseCode" 
              placeholder="请输入8位课程码" 
              maxlength="8"
              size="large"
              clearable
              @keyup.enter="handleJoinCourse"
            />
          </el-form-item>
        </el-form>
        <template #footer>
          <span class="dialog-footer">
            <el-button @click="joinDialogVisible = false">取消</el-button>
            <el-button type="primary" @click="handleJoinCourse">确认加入</el-button>
          </span>
        </template>
      </el-dialog>

      <!-- ReCheckin Dialog -->
      <el-dialog v-model="recheckinDialogVisible" title="补卡" width="700px" center destroy-on-close>
        <div class="recheckin-info">
          <el-alert
            title="补卡规则"
            type="info"
            description="每月最多补卡2次，每次消耗20积分。只能补当月的过去日期。"
            show-icon
            :closable="false"
            class="mb-4"
          />
          <div class="recheckin-stats">
            <el-tag type="warning" effect="dark" size="large">本月剩余补卡次数: {{ remainingReCheckinCount }}次</el-tag>
            <el-tag type="success" effect="dark" size="large">当前积分: {{ userStore.user?.points || 0 }}</el-tag>
            <el-tag type="primary" effect="dark" size="large" v-if="userStore.user?.recheckinCoupons > 0">补卡券: {{ userStore.user?.recheckinCoupons }}张</el-tag>
          </div>
        </div>
        <el-divider />
        <div class="recheckin-calendar-wrapper">
          <el-calendar v-model="currentDate">
            <template #date-cell="{ data }">
              <div class="calendar-cell" style="font-size: 10px; text-align: center;">
                <div style="font-weight: bold;">{{ data.day.split('-')[2] }}</div>
                <div v-if="canReCheckin(data.day)" style="color: white; background: #FF9800; padding: 2px 4px; border-radius: 4px; margin-top: 4px; cursor: pointer;" @click="handleReCheckin(data.day)">补卡</div>
                <div v-else-if="isDateCheckedIn(data.day)" style="color: #67C23A; margin-top: 4px;">✔️</div>
              </div>
            </template>
          </el-calendar>
        </div>
        <template #footer>
          <span class="dialog-footer">
            <el-button @click="recheckinDialogVisible = false">关闭</el-button>
          </span>
        </template>
      </el-dialog>

    </el-main>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, reactive, computed, nextTick } from 'vue'
import { useUserStore } from '../../stores/user'
import { useRouter } from 'vue-router'
import { Coin, Calendar, List, Shop, Trophy, Plus, RefreshRight, Reading, User, Check, Clock } from '@element-plus/icons-vue'
import { joinCourse, getStudentCourses } from '../../api/course'
import { getCheckinStatus, dailyCheckin, getCheckinHistory, reCheckin, reCheckinWithCoupon } from '../../api/checkin'
import { ElMessage, ElMessageBox, ElNotification } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import TeacherTasks from './TeacherTasks.vue'
import AccountSwitcher from '../../components/AccountSwitcher.vue'
import NotificationCenter from '../../components/NotificationCenter.vue'
import AvatarFrame from '../../components/AvatarFrame.vue'
import AchievementWall from '../../components/AchievementWall.vue'
import AnnouncementBar from '../../components/AnnouncementBar.vue'
import * as echarts from 'echarts'
import dayjs from 'dayjs'

const userStore = useUserStore()
const router = useRouter()
const joinDialogVisible = ref(false)
const joinFormRef = ref<FormInstance>()
let timer: ReturnType<typeof setInterval> | null = null
let syncTimer: ReturnType<typeof setInterval> | null = null
const radarChart = ref<HTMLElement>()

// ReCheckin related
const recheckinDialogVisible = ref(false)
const currentDate = ref(new Date())
const checkinHistory = ref<any[]>([])
const remainingReCheckinCount = ref(2)
const isCheckedInToday = ref(false)

// 检查今日打卡状态
const checkTodayCheckinStatus = async () => {
  try {
    const res = await getCheckinStatus()
    if (res.code === 200) {
      // 后端直接返回 Boolean 值
      isCheckedInToday.value = res.data === true
    }
  } catch (error) {
    console.error('获取打卡状态失败:', error)
  }
}

// 快捷打卡
const handleQuickCheckin = async () => {
  if (isCheckedInToday.value) {
    ElMessage.info('今日已完成打卡')
    return
  }
  
  try {
    const res = await dailyCheckin()
    if (res.code === 200) {
      ElMessage.success('打卡成功！获得 +10 积分')
      isCheckedInToday.value = true
      // 更新用户积分
      if (userStore.user) {
        userStore.user.points = (userStore.user.points || 0) + 10
        userStore.user.continuousCheckinDays = (userStore.user.continuousCheckinDays || 0) + 1
      }
    }
  } catch (error: any) {
    ElMessage.error(error.message || '打卡失败')
  }
}

// Real-time Online Duration
onMounted(async () => {
  // Initial sync with database to get accurate start time
  await userStore.fetchTodayOnlineTime()

  // Load courses
  loadCourses()
  
  // Init Chart
  initRadarChart()
  
  // 检查今日打卡状态
  await checkTodayCheckinStatus()
  
  // Add beforeunload listener for last-ditch sync
  window.addEventListener('beforeunload', handleBeforeUnload)
})

const initRadarChart = () => {
    if (!radarChart.value) return
    const myChart = echarts.init(radarChart.value)
    const option = {
        radar: {
            indicator: [
                { name: '视频学习', max: 100 },
                { name: '作业提交', max: 100 },
                { name: '测验', max: 100 },
                { name: '打卡', max: 100 },
                { name: '互动', max: 100 }
            ],
            splitNumber: 4,
            axisName: {
                color: '#999'
            },
            splitArea: {
                areaStyle: {
                    color: ['#f8f9fa', '#fff'],
                    shadowColor: 'rgba(0, 0, 0, 0.1)',
                    shadowBlur: 10
                }
            }
        },
        series: [
            {
                name: '能力维度',
                type: 'radar',
                data: [
                    {
                        value: [80, 50, 60, 90, 40], // Mock Data
                        name: '我的数据',
                        areaStyle: {
                            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                                { offset: 0, color: 'rgba(64, 158, 255, 0.5)' },
                                { offset: 1, color: 'rgba(64, 158, 255, 0.1)' }
                            ])
                        },
                        itemStyle: {
                            color: '#409EFF'
                        }
                    }
                ]
            }
        ]
    }
    myChart.setOption(option)
    
    // Responsive resize
    window.addEventListener('resize', () => myChart.resize())
}

const handleBeforeUnload = () => {
    userStore.syncOnlineTime()
}

onUnmounted(() => {
  // Global heartbeat in App.vue handles the sync
  window.removeEventListener('beforeunload', handleBeforeUnload)
})

// Online Time
const formattedTodayOnline = computed(() => {
  const seconds = userStore.todayOnlineSeconds
  const hours = Math.floor(seconds / 3600)
  const minutes = Math.floor((seconds % 3600) / 60)
  const secs = seconds % 60
  return `${hours}h ${minutes}m ${secs}s`
})

const showOnlineDetails = () => {
    const seconds = userStore.todayOnlineSeconds
    const hours = Math.floor(seconds / 3600)
    const minutes = Math.floor((seconds % 3600) / 60)
    const secs = seconds % 60
    
    ElMessageBox.alert(
        `今日已在线：${hours}小时 ${minutes}分 ${secs}秒`, 
        '在线时长详情', 
        { confirmButtonText: '确定' }
    )
}

// Define course type
interface Course {
  id: number
  name: string
  description: string
  code: string
  semester: string
}

const courses = ref<Course[]>([])

// Join Course Form
const joinForm = reactive({
  courseCode: ''
})

const joinFormRules = reactive<FormRules>({
  courseCode: [
    { required: true, message: '请输入课程码', trigger: 'blur' },
    { min: 8, max: 8, message: '课程码必须为8位', trigger: 'blur' },
    { pattern: /^[A-Za-z0-9]+$/, message: '课程码必须为字母或数字', trigger: 'blur' }
  ]
})

const loadCourses = async () => {
    if (userStore.user) {
        try {
            const res = await getStudentCourses(userStore.user.id)
            courses.value = res.data
        } catch (error) {
            console.error(error)
            ElMessage.error('加载课程失败')
        }
    }
}

const handleJoinCourse = async () => {
    if (!joinFormRef.value) return
    
    await joinFormRef.value.validate(async (valid) => {
        if (valid) {
            if (!userStore.user) return
            
            try {
                await joinCourse(userStore.user.id, joinForm.courseCode)
                ElMessage.success('成功加入课程')
                joinDialogVisible.value = false
                joinForm.courseCode = ''
                loadCourses()
            } catch (error: any) {
                ElMessage.error(error.message || '加入失败')
            }
        }
    })
}

// ReCheckin Functions
const showReCheckinDialog = () => {
    recheckinDialogVisible.value = true
    loadCheckinHistory()
}

const loadCheckinHistory = async () => {
    if (!userStore.user) return
    try {
        const res: any = await getCheckinHistory()
        checkinHistory.value = res.data
console.log('Checkin dates:', checkinHistory.value.map((item: any) => item.checkinDate))
        // Calculate remaining recheckin count
        const today = dayjs()
        const currentMonthReCheckins = checkinHistory.value.filter((item: any) => {
            const checkinDate = dayjs(item.checkinDate)
            return item.isSupplementary && checkinDate.month() === today.month()
        }).length
        remainingReCheckinCount.value = Math.max(0, 2 - currentMonthReCheckins)
    } catch (error) {
        console.error('加载打卡历史失败:', error)
    }
}

const checkinDates = computed(() => {
    return new Set(checkinHistory.value.map((item: any) => item.checkinDate))
})

const isDateCheckedIn = (day: string) => {
    return checkinDates.value.has(day)
}

const canReCheckin = (day: string) => {
    const date = dayjs(day)
    const today = dayjs().startOf('day')
    // Past date, same month, not checked in
    const isBeforeToday = date.isBefore(today)
    const isSameMonth = date.month() === today.month() && date.year() === today.year()
    const notCheckedIn = !checkinDates.value.has(day)
    return isBeforeToday && isSameMonth && notCheckedIn
}

const isPastDate = (day: string) => {
    const date = dayjs(day)
    const today = dayjs().startOf('day')
    return date.isBefore(today)
}

const handleReCheckin = async (date: string) => {
    if (!userStore.user) return
    
    // 检查是否有补卡次数或补卡券
    const hasReCheckinCount = remainingReCheckinCount.value > 0
    const hasCoupon = (userStore.user.recheckinCoupons || 0) > 0
    
    if (!hasReCheckinCount && !hasCoupon) {
        ElMessage.warning('本月补卡次数已用完，且没有补卡券，请前往商城购买')
        return
    }
    
    // 如果有补卡次数，优先使用积分补卡
    if (hasReCheckinCount) {
        if (userStore.user.points < 20) {
            ElMessage.warning('积分不足，需要20积分才能补卡')
            return
        }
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
            loadCheckinHistory()
        } catch (error: any) {
            if (error !== 'cancel') {
                // 检查是否是补卡次数已用完的错误
                if (error.message && error.message.includes('本月补卡次数已用完')) {
                    // 尝试使用补卡券
                    if (hasCoupon) {
                        await tryReCheckinWithCoupon(date)
                    } else {
                        ElMessage.error('本月补卡次数已用完，您没有补卡券，请前往商城购买')
                    }
                } else {
                    ElMessage.error(error.message || '补卡失败')
                }
            }
        }
    } else if (hasCoupon) {
        // 没有补卡次数但有补卡券，直接使用补卡券
        await tryReCheckinWithCoupon(date)
    }
}

// 使用补卡券补卡
const tryReCheckinWithCoupon = async (date: string) => {
    const coupons = userStore.user?.recheckinCoupons || 0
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
        loadCheckinHistory()
        // 刷新用户数据以确保同步
        await userStore.fetchUser()
    } catch (couponError: any) {
        if (couponError !== 'cancel') {
            ElMessage.error(couponError.message || '补卡失败')
        }
    }
}
</script>

<style scoped>
.dashboard-container {
  min-height: 100vh;
  background-color: var(--bg-color-base);
}

.student-dashboard {
  padding: 0;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 15px;
}

.points-badge {
  display: flex;
  align-items: center;
  gap: 4px;
  background: linear-gradient(135deg, #E6A23C 0%, #F3D19E 100%);
  color: #FFF;
  padding: 4px 12px;
  border-radius: 16px;
  font-weight: bold;
  font-size: 14px;
  box-shadow: 0 2px 6px rgba(230, 162, 60, 0.4);
}

/* Welcome Section */
.welcome-section {
  margin-bottom: 24px;
}

.welcome-card {
  background: var(--student-theme);
  border-radius: 16px;
  padding: 32px;
  color: white;
  box-shadow: 0 10px 40px rgba(64, 158, 255, 0.3);
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 24px;
  overflow: hidden;
  position: relative;
}

.welcome-card::before {
  content: '';
  position: absolute;
  top: -50px;
  right: -50px;
  width: 200px;
  height: 200px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 50%;
  animation: welcomeFloat 8s ease-in-out infinite;
}

@keyframes welcomeFloat {
  0%, 100% {
    transform: translateY(0px) rotate(0deg);
  }
  50% {
    transform: translateY(-20px) rotate(180deg);
  }
}

.welcome-content h1 {
  margin: 0 0 12px 0;
  font-size: 28px;
  font-weight: 600;
  color: white;
}

.welcome-subtitle {
  margin: 0 0 24px 0;
  font-size: 16px;
  opacity: 0.9;
  color: white;
}

.welcome-stats {
  display: flex;
  gap: 32px;
  margin-bottom: 0;
}

.stat-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: white;
}

.stat-label {
  font-size: 14px;
  opacity: 0.9;
  color: white;
}

.stat-divider {
  width: 1px;
  background: rgba(255, 255, 255, 0.3);
}

.welcome-actions {
  display: flex;
  gap: 12px;
}

/* Section Title */
.section-title {
  font-size: 20px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0 0 20px 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.section-title::before {
  content: '';
  display: block;
  width: 4px;
  height: 20px;
  background: var(--primary-color);
  border-radius: 2px;
}

/* Quick Actions - 三排布局 */
.quick-actions-section {
  margin-bottom: 24px;
}

.quick-action-row {
  display: flex;
  gap: 8px;
}

.quick-action-row.three-cols {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 8px;
}

/* 第一排：每日打卡主卡片 */
.quick-action-main {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  border-radius: 8px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 4px 16px rgba(102, 126, 234, 0.3);
}

.quick-action-main:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 28px rgba(102, 126, 234, 0.4);
}

.quick-action-main.checked {
  background: linear-gradient(135deg, #4caf50 0%, #66bb6a 100%);
  cursor: default;
}

.quick-action-main.checked:hover {
  transform: none;
  box-shadow: 0 4px 16px rgba(76, 175, 80, 0.3);
}

.main-icon-wrapper {
  width: 36px;
  height: 36px;
  border-radius: 6px;
  background: rgba(255, 255, 255, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
  backdrop-filter: blur(10px);
  color: white;
}

.main-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.main-name {
  font-size: 14px;
  font-weight: 700;
  color: white;
}

.main-desc {
  font-size: 11px;
  color: rgba(255, 255, 255, 0.8);
}

.main-status .el-tag {
  font-size: 12px;
  padding: 6px 12px;
  border-radius: 16px;
}

/* 第二、三排：快捷操作项 */
.quick-action-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  padding: 8px 4px;
  border-radius: 6px;
  background: var(--bg-color-white);
  cursor: pointer;
  transition: all 0.3s;
  border: 2px solid transparent;
  box-shadow: 0 2px 8px var(--shadow-color-light);
}

.quick-action-item:hover {
  background: white;
  border-color: #667eea;
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(102, 126, 234, 0.2);
}

.action-icon-wrapper {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.quick-action-item:hover .action-icon-wrapper {
  transform: scale(1.1);
  box-shadow: 0 8px 24px var(--shadow-color-light);
}

.study-plan-icon {
  background: linear-gradient(135deg, #E3F2FD 0%, #BBDEFB 100%);
  color: #1976D2;
}

.shop-icon {
  background: linear-gradient(135deg, #FFF8E1 0%, #FFECB3 100%);
  color: #F57C00;
}

.leaderboard-icon {
  background: linear-gradient(135deg, #FCE4EC 0%, #F8BBD0 100%);
  color: #C2185B;
}

.courses-icon {
  background: linear-gradient(135deg, #E8F5E9 0%, #C8E6C9 100%);
  color: #388E3C;
}

.friends-icon {
  background: linear-gradient(135deg, #F3E5F5 0%, #E1BEE7 100%);
  color: #7B1FA2;
}

.recheckin-icon {
  background: linear-gradient(135deg, #FFF3E0 0%, #FFE0B2 100%);
  color: #E65100;
}

.action-info {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.action-name {
  font-size: 13px;
  font-weight: 600;
  color: var(--text-primary);
}

.action-desc {
  font-size: 11px;
  color: var(--text-secondary);
}

/* Courses Section */
.course-card {
  height: 100%;
  border-radius: 12px;
  overflow: hidden;
  background: var(--bg-color-white) !important;
}

.course-name {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0;
}

.course-description {
  font-size: 14px;
  color: var(--text-regular);
  line-height: 1.6;
  margin-bottom: 20px;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* Responsive Adjustments */
@media (max-width: 1200px) {
  .quick-action-main {
    padding: 12px 16px;
  }

  .main-icon-wrapper {
    width: 44px;
    height: 44px;
  }

  .main-name {
    font-size: 15px;
  }

  .main-desc {
    font-size: 11px;
  }
}

@media (max-width: 992px) {
  .welcome-card {
    flex-direction: column;
    text-align: center;
  }
  
  .welcome-stats {
    justify-content: center;
  }
  
  .welcome-actions {
    width: 100%;
    justify-content: center;
  }

  .quick-action-row.three-cols {
    grid-template-columns: repeat(2, 1fr);
  }

  .quick-action-main {
    flex-direction: column;
    text-align: center;
    gap: 8px;
    padding: 12px;
  }

  .main-info {
    align-items: center;
  }

  .action-desc {
    display: none;
  }
}

@media (max-width: 576px) {
  .quick-action-row.three-cols {
    grid-template-columns: 1fr;
  }
}

/* ReCheckin Section */
.recheckin-section {
  margin-bottom: 24px;
}

.recheckin-section .card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.calendar-cell {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.calendar-cell p {
  margin: 0;
  position: relative;
  display: flex;
  align-items: center;
  gap: 4px;
}

.check-mark {
  color: #67C23A;
  font-size: 14px;
}

.recheck-mark {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 20px;
  height: 20px;
  background: #E6A23C;
  color: white;
  border-radius: 50%;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.recheck-mark:hover {
  background: #CF9236;
  transform: scale(1.1);
}

.is-today {
  color: #409EFF;
  font-weight: bold;
}

/* ReCheckin Dialog Styles */
.recheckin-info {
  margin-bottom: 20px;
}

.recheckin-stats {
  display: flex;
  gap: 16px;
  margin-top: 16px;
  justify-content: center;
}

.recheckin-calendar-wrapper {
  max-height: 500px;
  overflow: auto;
}

:deep(.el-dialog__body) {
  padding-top: 10px;
}

:deep(.el-calendar-table .el-calendar-day) {
  height: 70px;
  padding: 4px;
}

:deep(.el-calendar-table td) {
  border: 1px solid #EBEEF5;
}

.calendar-cell {
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 4px;
}

.date-text {
  font-size: 12px;
}

.check-mark {
  font-size: 14px;
}

.recheck-mark {
  padding: 2px 6px;
  background: #FF9800;
  color: white;
  border-radius: 4px;
  font-size: 11px;
}

.missed-mark {
  padding: 2px 6px;
  background: #EF5350;
  color: white;
  border-radius: 4px;
  font-size: 11px;
}
</style>
