<template>
  <PageContainer title="积分中心" subtitle="查看您的积分余额和交易记录">
    <template #actions>
      <el-button @click="router.back()" round>
        <el-icon class="el-icon--left"><Back /></el-icon>
        返回
      </el-button>
    </template>

    <el-row :gutter="24" class="mb-4">
      <!-- Points Overview -->
      <el-col :xs="24" :sm="24" :md="8" class="mb-4">
        <div class="points-overview-card animate-fadeInUp">
          <div class="points-bg">
            <div class="points-circle"></div>
            <div class="points-circle-small"></div>
          </div>
          <div class="points-content">
            <div class="points-icon-wrapper">
              <el-icon class="points-icon" :size="48"><Coin /></el-icon>
            </div>
            <div class="points-info">
              <div class="points-label">我的积分</div>
              <div class="points-value">{{ userStore.user?.points || 0 }}</div>
              <div class="points-rank">
                <el-icon><TrendCharts /></el-icon>
                <span>全站排名 Top 10%</span>
              </div>
            </div>
          </div>
          <div class="points-footer">
            <el-tag type="warning" effect="plain" size="small">
              <el-icon><Clock /></el-icon>
              积分有效期: 365天
            </el-tag>
          </div>
        </div>

        <el-card shadow="hover" class="rules-card mt-4 animate-fadeInUp" style="animation-delay: 0.1s;">
          <template #header>
            <div class="card-header">
              <el-icon><Document /></el-icon>
              <span>积分规则</span>
            </div>
          </template>
          <div class="rules-list">
            <div class="rule-item">
              <div class="rule-icon success">
                <el-icon><CircleCheck /></el-icon>
              </div>
              <div class="rule-content">
                <div class="rule-title">每日打卡</div>
                <div class="rule-points">+10 积分</div>
              </div>
            </div>
            <div class="rule-item">
              <div class="rule-icon warning">
                <el-icon><Warning /></el-icon>
              </div>
              <div class="rule-content">
                <div class="rule-title">补卡</div>
                <div class="rule-points">-20 积分/次</div>
              </div>
            </div>
            <div class="rule-item">
              <div class="rule-icon primary">
                <el-icon><Trophy /></el-icon>
              </div>
              <div class="rule-content">
                <div class="rule-title">计划完成</div>
                <div class="rule-points">≥80% 全额奖励</div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- Points Log -->
      <el-col :xs="24" :sm="24" :md="16" class="mb-4">
        <el-card shadow="hover" class="log-card animate-fadeInUp" style="animation-delay: 0.2s;">
          <template #header>
            <div class="card-header">
              <div class="header-left">
                <el-icon><List /></el-icon>
                <span>积分流水</span>
              </div>
              <el-tag type="info" effect="plain" size="small">
                共 {{ logs.length }} 条记录
              </el-tag>
            </div>
          </template>
          <el-table :data="logs" style="width: 100%" stripe height="600" :empty-text="'暂无积分记录'">
            <el-table-column prop="createTime" label="时间" width="180">
              <template #default="scope">
                <div class="time-cell">
                  <el-icon><Clock /></el-icon>
                  <span>{{ formatTime(scope.row.createTime) }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="type" label="类型" width="100" align="center">
              <template #default="scope">
                <el-tag :type="scope.row.type === 1 ? 'success' : 'danger'" effect="dark" round>
                  {{ scope.row.type === 1 ? '获取' : '消费' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="amount" label="变动" width="120" align="center">
              <template #default="scope">
                <span class="amount-cell" :class="scope.row.type === 1 ? 'amount-gain' : 'amount-cost'">
                  {{ scope.row.type === 1 ? '+' : '-' }}{{ scope.row.amount }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="description" label="说明">
              <template #default="scope">
                <div class="description-cell">
                  {{ scope.row.description }}
                </div>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </PageContainer>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useUserStore } from '../stores/user'
import { useRouter } from 'vue-router'
import { getPointsLog } from '../api/points'
import { 
  Coin, Back, Clock, Document, CircleCheck, Warning, Trophy, 
  List, TrendCharts 
} from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import PageContainer from '../components/PageContainer.vue'

const userStore = useUserStore()
const router = useRouter()
const logs = ref([])

const loadLogs = async () => {
    if (userStore.user) {
        try {
            const res: any = await getPointsLog(userStore.user.id)
            logs.value = res.data
        } catch (error) {
            console.error(error)
        }
    }
}

const formatTime = (time: string) => {
    return dayjs(time).format('YYYY-MM-DD HH:mm')
}

onMounted(() => {
    loadLogs()
})
</script>

<style scoped>
.points-overview-card {
  background: linear-gradient(135deg, #FFD26F 0%, #FF8C00 100%);
  border-radius: var(--radius-xl);
  padding: 32px 24px;
  color: white;
  box-shadow: 0 8px 32px rgba(255, 140, 0, 0.3);
  position: relative;
  overflow: hidden;
  transition: all var(--transition-base);
}

.points-overview-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 40px rgba(255, 140, 0, 0.4);
}

.points-bg {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  overflow: hidden;
}

.points-circle {
  position: absolute;
  width: 200px;
  height: 200px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
  top: -50px;
  right: -50px;
  animation: float 6s ease-in-out infinite;
}

.points-circle-small {
  position: absolute;
  width: 100px;
  height: 100px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.08);
  bottom: -30px;
  left: -30px;
  animation: float 8s ease-in-out infinite reverse;
}

@keyframes float {
  0%, 100% { transform: translateY(0px); }
  50% { transform: translateY(-20px); }
}

.points-content {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 20px;
}

.points-icon-wrapper {
  width: 80px;
  height: 80px;
  border-radius: var(--radius-lg);
  background: rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(10px);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
}

.points-icon {
  color: white;
  animation: pulse 2s ease-in-out infinite;
}

.points-info {
  flex: 1;
}

.points-label {
  font-size: var(--font-sm);
  opacity: 0.9;
  margin-bottom: 8px;
  font-weight: 500;
}

.points-value {
  font-size: 48px;
  font-weight: 700;
  line-height: 1;
  margin-bottom: 12px;
  text-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
}

.points-rank {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: var(--font-sm);
  opacity: 0.9;
}

.points-footer {
  position: relative;
  z-index: 1;
  padding-top: 16px;
  border-top: 1px solid rgba(255, 255, 255, 0.2);
}

.rules-card {
  animation-fill-mode: both;
}

.rules-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.rule-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: var(--bg-color-base);
  border-radius: var(--radius-base);
  transition: all var(--transition-base);
}

.rule-item:hover {
  background: var(--primary-color-lightest);
  transform: translateX(4px);
}

.rule-icon {
  width: 40px;
  height: 40px;
  border-radius: var(--radius-base);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  flex-shrink: 0;
}

.rule-icon.success {
  background: linear-gradient(135deg, rgba(103, 194, 58, 0.1) 0%, rgba(103, 194, 58, 0.2) 100%);
  color: var(--success-color);
}

.rule-icon.warning {
  background: linear-gradient(135deg, rgba(230, 162, 60, 0.1) 0%, rgba(230, 162, 60, 0.2) 100%);
  color: var(--warning-color);
}

.rule-icon.primary {
  background: linear-gradient(135deg, rgba(64, 158, 255, 0.1) 0%, rgba(64, 158, 255, 0.2) 100%);
  color: var(--primary-color);
}

.rule-content {
  flex: 1;
}

.rule-title {
  font-size: var(--font-base);
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 4px;
}

.rule-points {
  font-size: var(--font-sm);
  color: var(--text-secondary);
  font-weight: 500;
}

.log-card {
  animation-fill-mode: both;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: var(--font-md);
  font-weight: 600;
  color: var(--text-primary);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 8px;
}

.time-cell {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--text-secondary);
  font-size: var(--font-sm);
}

.amount-cell {
  font-size: var(--font-lg);
  font-weight: 700;
  padding: 4px 12px;
  border-radius: var(--radius-sm);
  display: inline-block;
}

.amount-gain {
  color: var(--success-color);
  background: rgba(103, 194, 58, 0.1);
}

.amount-cost {
  color: var(--danger-color);
  background: rgba(245, 108, 108, 0.1);
}

.description-cell {
  color: var(--text-regular);
  font-size: var(--font-base);
}

:deep(.el-table) {
  border-radius: var(--radius-base);
}

:deep(.el-table th) {
  background: var(--bg-color-base) !important;
  font-weight: 600;
}

:deep(.el-table tr:hover) {
  background: var(--primary-color-lightest) !important;
}

@media (max-width: 768px) {
  .points-overview-card {
    padding: 24px 20px;
  }
  
  .points-content {
    flex-direction: column;
    text-align: center;
  }
  
  .points-value {
    font-size: 40px;
  }
  
  .rule-item {
    padding: 12px;
  }
}
</style>
