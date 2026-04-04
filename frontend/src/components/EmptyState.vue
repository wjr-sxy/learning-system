<template>
  <div class="empty-state">
    <div class="empty-icon">
      <el-icon :size="iconSize">
        <component :is="icon" />
      </el-icon>
    </div>
    <h3 class="empty-title">{{ title }}</h3>
    <p v-if="description" class="empty-description">{{ description }}</p>
    <div v-if="$slots.action" class="empty-action">
      <slot name="action"></slot>
    </div>
  </div>
</template>

<script setup lang="ts">
import { Document } from '@element-plus/icons-vue'

interface Props {
  title: string
  description?: string
  icon?: any
  iconSize?: number
}

withDefaults(defineProps<Props>(), {
  icon: Document,
  iconSize: 64
})
</script>

<style scoped>
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 64px 32px;
  text-align: center;
}

.empty-icon {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  background: linear-gradient(135deg, rgba(64, 158, 255, 0.1) 0%, rgba(64, 158, 255, 0.05) 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 24px;
  color: var(--primary-color-light);
  animation: pulse 2s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% {
    transform: scale(1);
    opacity: 1;
  }
  50% {
    transform: scale(1.05);
    opacity: 0.8;
  }
}

.empty-title {
  margin: 0 0 12px;
  font-size: var(--font-xl);
  font-weight: 600;
  color: var(--text-primary);
}

.empty-description {
  margin: 0 0 24px;
  font-size: var(--font-base);
  color: var(--text-secondary);
  max-width: 400px;
  line-height: 1.6;
}

.empty-action {
  margin-top: 8px;
}

@media (max-width: 768px) {
  .empty-state {
    padding: 48px 24px;
  }
  
  .empty-icon {
    width: 100px;
    height: 100px;
  }
  
  .empty-title {
    font-size: var(--font-lg);
  }
  
  .empty-description {
    font-size: var(--font-sm);
  }
}
</style>
