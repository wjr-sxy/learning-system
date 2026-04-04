<template>
  <div class="stat-card" :class="[`stat-card-${type}`, { 'clickable': clickable }]" @click="handleClick">
    <div class="stat-icon">
      <el-icon :size="iconSize">
        <component :is="icon" />
      </el-icon>
    </div>
    <div class="stat-content">
      <div class="stat-label">{{ label }}</div>
      <div class="stat-value">{{ value }}</div>
      <div v-if="trend" class="stat-trend" :class="trendClass">
        <el-icon><component :is="trendIcon" /></el-icon>
        <span>{{ trend }}</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { ArrowUp, ArrowDown, Minus } from '@element-plus/icons-vue'

interface Props {
  label: string
  value: string | number
  icon: any
  type?: 'primary' | 'success' | 'warning' | 'danger' | 'info'
  trend?: string
  trendType?: 'up' | 'down' | 'neutral'
  iconSize?: number
  clickable?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  type: 'primary',
  iconSize: 32,
  clickable: false
})

const emit = defineEmits(['click'])

const trendClass = computed(() => {
  if (!props.trendType) return ''
  return `trend-${props.trendType}`
})

const trendIcon = computed(() => {
  switch (props.trendType) {
    case 'up': return ArrowUp
    case 'down': return ArrowDown
    default: return Minus
  }
})

const handleClick = () => {
  if (props.clickable) {
    emit('click')
  }
}
</script>

<style scoped>
.stat-card {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 24px;
  background: linear-gradient(135deg, #FFFFFF 0%, #F8F9FA 100%);
  border-radius: var(--radius-lg);
  border: 1px solid var(--border-color-lighter);
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  transition: all var(--transition-base);
  position: relative;
  overflow: hidden;
}

.stat-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 4px;
  height: 100%;
  transition: all var(--transition-base);
}

.stat-card-primary::before { background: var(--primary-color); }
.stat-card-success::before { background: var(--success-color); }
.stat-card-warning::before { background: var(--warning-color); }
.stat-card-danger::before { background: var(--danger-color); }
.stat-card-info::before { background: var(--info-color); }

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
  border-color: var(--primary-color-light);
}

.stat-card.clickable {
  cursor: pointer;
}

.stat-card.clickable:active {
  transform: translateY(-2px);
}

.stat-icon {
  width: 64px;
  height: 64px;
  border-radius: var(--radius-lg);
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all var(--transition-base);
}

.stat-card-primary .stat-icon {
  background: linear-gradient(135deg, rgba(64, 158, 255, 0.1) 0%, rgba(64, 158, 255, 0.2) 100%);
  color: var(--primary-color);
}

.stat-card-success .stat-icon {
  background: linear-gradient(135deg, rgba(103, 194, 58, 0.1) 0%, rgba(103, 194, 58, 0.2) 100%);
  color: var(--success-color);
}

.stat-card-warning .stat-icon {
  background: linear-gradient(135deg, rgba(230, 162, 60, 0.1) 0%, rgba(230, 162, 60, 0.2) 100%);
  color: var(--warning-color);
}

.stat-card-danger .stat-icon {
  background: linear-gradient(135deg, rgba(245, 108, 108, 0.1) 0%, rgba(245, 108, 108, 0.2) 100%);
  color: var(--danger-color);
}

.stat-card-info .stat-icon {
  background: linear-gradient(135deg, rgba(144, 147, 153, 0.1) 0%, rgba(144, 147, 153, 0.2) 100%);
  color: var(--info-color);
}

.stat-card:hover .stat-icon {
  transform: scale(1.1) rotate(5deg);
}

.stat-content {
  flex: 1;
}

.stat-label {
  font-size: var(--font-sm);
  color: var(--text-secondary);
  font-weight: 500;
  margin-bottom: 8px;
}

.stat-value {
  font-size: var(--font-2xl);
  font-weight: 700;
  color: var(--text-primary);
  line-height: 1.2;
}

.stat-trend {
  display: flex;
  align-items: center;
  gap: 4px;
  margin-top: 8px;
  font-size: var(--font-xs);
  font-weight: 600;
}

.trend-up {
  color: var(--success-color);
}

.trend-down {
  color: var(--danger-color);
}

.trend-neutral {
  color: var(--text-secondary);
}

@media (max-width: 768px) {
  .stat-card {
    padding: 20px;
    gap: 16px;
  }
  
  .stat-icon {
    width: 56px;
    height: 56px;
  }
  
  .stat-value {
    font-size: var(--font-xl);
  }
}
</style>
