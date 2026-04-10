<template>
  <div class="achievement-wall">
    <div class="achievement-header">
      <div class="title-section">
        <div class="icon-wrapper">
          <el-icon class="trophy-icon"><Trophy /></el-icon>
        </div>
        <div class="title-text">
          <span class="title">成就墙</span>
          <div class="progress-bar">
            <div class="progress-fill" :style="{ width: progressPercent + '%' }"></div>
          </div>
        </div>
        <div class="stats-badge">
          <span class="obtained">{{ obtainedCount }}</span>
          <span class="separator">/</span>
          <span class="total">{{ totalCount }}</span>
        </div>
      </div>
      <el-button 
        type="primary" 
        size="small" 
        :loading="checking"
        @click="checkAchievements"
        class="check-btn"
        round
      >
        <el-icon><Refresh /></el-icon>
        检查新成就
      </el-button>
    </div>
    
    <div class="achievement-grid">
      <div 
        v-for="badge in badges" 
        :key="badge.id" 
        class="badge-item"
        :class="{ 'obtained': badge.obtained }"
      >
        <el-popover
          placement="top"
          :width="240"
          trigger="hover"
          popper-class="badge-popover"
          :show-after="200"
        >
          <template #reference>
            <div class="badge-card">
              <div class="badge-icon-wrapper">
                <div class="badge-icon" :class="{ 'grayscale': !badge.obtained, 'glow': badge.obtained }">
                  <img 
                    v-if="badge.iconUrl && !iconError[badge.id]" 
                    :src="badge.iconUrl" 
                    @error="handleIconError(badge.id)"
                    alt="badge"
                  />
                  <el-icon v-else :size="28" :color="badge.obtained ? '#FFD700' : '#999'">
                    <Medal />
                  </el-icon>
                </div>
                <div v-if="badge.obtained" class="obtained-mark">
                  <el-icon><Check /></el-icon>
                </div>
                <div v-if="badge.rewardPoints > 0 && badge.obtained" class="points-badge">
                  +{{ badge.rewardPoints }}
                </div>
              </div>
              <span class="badge-name-text" :class="{ 'obtained': badge.obtained }">
                {{ badge.name }}
              </span>
            </div>
          </template>
          
          <div class="badge-tooltip">
            <div class="tooltip-header">
              <div class="tooltip-icon" :class="{ 'grayscale': !badge.obtained }">
                <el-icon :size="24" :color="badge.obtained ? '#FFD700' : '#999'">
                  <Medal />
                </el-icon>
              </div>
              <div class="tooltip-title">
                <h4 class="badge-name">{{ badge.name }}</h4>
                <el-tag size="small" :type="badge.obtained ? 'success' : 'info'" effect="dark">
                  {{ badge.obtained ? '已获得' : '未获得' }}
                </el-tag>
              </div>
            </div>
            <p class="badge-desc">{{ badge.description }}</p>
            <div class="badge-condition">
              <el-icon><Calendar /></el-icon>
              <span>{{ getConditionText(badge) }}</span>
            </div>
            <div v-if="badge.rewardPoints > 0" class="badge-reward">
              <el-icon><Coin /></el-icon>
              <span>奖励 {{ badge.rewardPoints }} 积分</span>
            </div>
            <div v-if="badge.obtained && badge.reason" class="badge-reason">
              <el-divider />
              <div class="reason-item">
                <el-icon><CircleCheck /></el-icon>
                <span>{{ badge.reason }}</span>
              </div>
              <p v-if="badge.obtainTime" class="obtain-time">
                <el-icon><Clock /></el-icon>
                {{ formatTime(badge.obtainTime) }}
              </p>
            </div>
          </div>
        </el-popover>
      </div>
    </div>
    
    <div v-if="loading" class="loading-wrapper">
      <el-skeleton :rows="3" animated />
    </div>
    
    <div v-if="!loading && badges.length === 0" class="empty-wrapper">
      <el-empty description="暂无成就数据" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { Trophy, Medal, Check, Refresh, Coin, Calendar, CircleCheck, Clock } from '@element-plus/icons-vue'
import { getMyAchievements, checkAchievements as checkAchievementsApi, type UserBadgeVO } from '../api/badge'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'

const badges = ref<UserBadgeVO[]>([])
const loading = ref(false)
const checking = ref(false)
const iconError = ref<Record<number, boolean>>({})

const obtainedCount = computed(() => badges.value.filter(b => b.obtained).length)
const totalCount = computed(() => badges.value.length)
const progressPercent = computed(() => totalCount.value > 0 ? (obtainedCount.value / totalCount.value) * 100 : 0)

const loadAchievements = async () => {
  loading.value = true
  try {
    const res = await getMyAchievements()
    badges.value = res.data || []
  } catch (error: any) {
    console.error('加载成就失败:', error)
    ElMessage.error('加载成就失败')
  } finally {
    loading.value = false
  }
}

const checkAchievements = async () => {
  checking.value = true
  try {
    await checkAchievementsApi()
    await loadAchievements()
    ElMessage.success('成就检查完成')
  } catch (error: any) {
    console.error('检查成就失败:', error)
    ElMessage.error('检查成就失败')
  } finally {
    checking.value = false
  }
}

const handleIconError = (badgeId: number) => {
  iconError.value[badgeId] = true
}

const getConditionText = (badge: UserBadgeVO) => {
  const typeMap: Record<string, string> = {
    'CHECKIN_CONTINUOUS': '连续打卡',
    'CHECKIN_TOTAL': '累计打卡',
    'POINTS': '累计积分',
    'MAX_STREAK': '最高连续'
  }
  const unit = badge.conditionType === 'POINTS' ? '分' : '天'
  return `${typeMap[badge.conditionType] || badge.conditionType}${badge.conditionValue}${unit}`
}

const formatTime = (time: string) => {
  return dayjs(time).format('YYYY-MM-DD HH:mm')
}

onMounted(() => {
  loadAchievements()
})
</script>

<style scoped>
.achievement-wall {
  background: linear-gradient(145deg, #fffdf5 0%, #fff9e6 100%);
  border-radius: 16px;
  padding: 20px;
  box-shadow: 0 4px 20px rgba(255, 193, 7, 0.15), 0 1px 3px rgba(0, 0, 0, 0.05);
  border: 1px solid rgba(255, 193, 7, 0.2);
}

.achievement-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
  padding-bottom: 6px;
  border-bottom: 2px solid rgba(255, 193, 7, 0.2);
}

.title-section {
  display: flex;
  align-items: center;
  gap: 8px;
}

.icon-wrapper {
  width: 36px;
  height: 36px;
  background: linear-gradient(135deg, #ffd700 0%, #ffaa00 100%);
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 12px rgba(255, 193, 7, 0.4);
}

.trophy-icon {
  font-size: 20px;
  color: white;
}

.title-text {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.title {
  font-size: 15px;
  font-weight: 700;
  color: #333;
  letter-spacing: 0.5px;
}

.progress-bar {
  width: 80px;
  height: 6px;
  background: rgba(0, 0, 0, 0.08);
  border-radius: 3px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #ffd700 0%, #ffaa00 100%);
  border-radius: 3px;
  transition: width 0.5s ease;
}

.stats-badge {
  display: flex;
  align-items: baseline;
  gap: 2px;
  background: linear-gradient(135deg, #fff9e6 0%, #fff5d6 100%);
  padding: 6px 12px;
  border-radius: 20px;
  border: 2px solid #ffd700;
  font-weight: 700;
}

.stats-badge .obtained {
  font-size: 20px;
  color: #ff9800;
}

.stats-badge .separator {
  font-size: 14px;
  color: #ccc;
  margin: 0 2px;
}

.stats-badge .total {
  font-size: 14px;
  color: #999;
}

.check-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  font-weight: 500;
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.3);
}

.achievement-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 6px;
}

.badge-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  transition: all 0.3s ease;
}

.badge-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 6px 4px;
  border-radius: 8px;
  background: white;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.06);
  transition: all 0.3s ease;
  cursor: pointer;
  width: 100%;
  border: 2px solid transparent;
}

.badge-item:hover .badge-card {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.badge-item.obtained .badge-card {
  background: linear-gradient(145deg, #fffef0 0%, #fff9e6 100%);
  border-color: rgba(255, 193, 7, 0.3);
}

.badge-icon-wrapper {
  position: relative;
  width: 36px;
  height: 36px;
  margin-bottom: 4px;
}

.badge-icon {
  width: 100%;
  height: 100%;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #ffd700 0%, #ffaa00 100%);
  box-shadow: 0 6px 16px rgba(255, 193, 7, 0.4);
  transition: all 0.3s ease;
}

.badge-icon.glow {
  animation: glow 2s ease-in-out infinite alternate;
}

@keyframes glow {
  from {
    box-shadow: 0 6px 16px rgba(255, 193, 7, 0.4);
  }
  to {
    box-shadow: 0 6px 24px rgba(255, 193, 7, 0.6), 0 0 30px rgba(255, 215, 0, 0.3);
  }
}

.badge-icon.grayscale {
  background: linear-gradient(135deg, #f0f0f0 0%, #d0d0d0 100%);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.badge-icon img {
  width: 60%;
  height: 60%;
  object-fit: contain;
}

.obtained-mark {
  position: absolute;
  bottom: 0;
  right: 0;
  width: 22px;
  height: 22px;
  background: linear-gradient(135deg, #4caf50 0%, #45a049 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 12px;
  border: 2px solid white;
  box-shadow: 0 2px 6px rgba(76, 175, 80, 0.4);
}

.points-badge {
  position: absolute;
  top: -4px;
  right: -4px;
  background: linear-gradient(135deg, #ff6b6b 0%, #ee5a5a 100%);
  color: white;
  font-size: 10px;
  font-weight: 700;
  padding: 2px 6px;
  border-radius: 10px;
  border: 2px solid white;
  box-shadow: 0 2px 6px rgba(255, 107, 107, 0.4);
}

.badge-name-text {
  font-size: 11px;
  color: #888;
  text-align: center;
  max-width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-weight: 500;
  transition: color 0.3s ease;
}

.badge-name-text.obtained {
  color: #ff9800;
  font-weight: 600;
}

.loading-wrapper {
  padding: 12px;
}

.empty-wrapper {
  padding: 24px 0;
}

@media (max-width: 1200px) {
  .achievement-grid {
    grid-template-columns: repeat(3, 1fr);
    gap: 6px;
  }
}

@media (max-width: 768px) {
  .achievement-grid {
    grid-template-columns: repeat(3, 1fr);
    gap: 6px;
  }
  
  .achievement-header {
    flex-direction: column;
    gap: 8px;
    align-items: flex-start;
  }
  
  .check-btn {
    width: 100%;
    justify-content: center;
  }
}
</style>

<style>
.badge-popover {
  padding: 16px !important;
  border-radius: 12px !important;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.15) !important;
}

.badge-tooltip .tooltip-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.badge-tooltip .tooltip-icon {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background: linear-gradient(135deg, #ffd700 0%, #ffaa00 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 12px rgba(255, 193, 7, 0.3);
}

.badge-tooltip .tooltip-icon.grayscale {
  background: linear-gradient(135deg, #e0e0e0 0%, #bdbdbd 100%);
}

.badge-tooltip .tooltip-title {
  flex: 1;
}

.badge-tooltip .badge-name {
  margin: 0 0 6px 0;
  font-size: 16px;
  font-weight: 700;
  color: #333;
}

.badge-tooltip .badge-desc {
  margin: 0 0 12px 0;
  font-size: 13px;
  color: #666;
  line-height: 1.6;
}

.badge-tooltip .badge-condition {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 8px;
  font-size: 12px;
  color: #888;
}

.badge-tooltip .badge-reward {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #ff9800;
  font-size: 13px;
  font-weight: 600;
  background: linear-gradient(135deg, #fff9e6 0%, #fff5d6 100%);
  padding: 6px 10px;
  border-radius: 8px;
  border: 1px solid rgba(255, 193, 7, 0.3);
}

.badge-tooltip .badge-reason {
  margin-top: 12px;
}

.badge-tooltip .reason-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: #4caf50;
  font-weight: 500;
  margin-bottom: 6px;
}

.badge-tooltip .obtain-time {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #aaa;
  font-size: 11px;
  margin: 0;
}

.badge-tooltip .el-divider {
  margin: 12px 0 !important;
}
</style>
