<template>
  <div class="page-container" :class="{ 'with-header': showHeader }">
    <div v-if="showHeader" class="page-header">
      <div class="page-header-content">
        <div class="page-title-section">
          <h1 class="page-title">{{ title }}</h1>
          <p v-if="subtitle" class="page-subtitle">{{ subtitle }}</p>
        </div>
        <div v-if="$slots.actions" class="page-actions">
          <slot name="actions"></slot>
        </div>
      </div>
    </div>
    
    <div class="page-content" :class="contentClass">
      <slot></slot>
    </div>
  </div>
</template>

<script setup lang="ts">
interface Props {
  title?: string
  subtitle?: string
  showHeader?: boolean
  contentClass?: string
}

withDefaults(defineProps<Props>(), {
  showHeader: true,
  contentClass: ''
})
</script>

<style scoped>
.page-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #F5F7FA 0%, #E8ECF1 100%);
}

.page-container.with-header {
  padding-top: 0;
}

.page-header {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.05) 0%, rgba(118, 75, 162, 0.05) 100%);
  border-bottom: 1px solid var(--border-color-lighter);
  padding: 32px 0;
  margin-bottom: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  animation: fadeInDown 0.5s ease-out;
}

.page-header-content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 24px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 24px;
}

.page-title-section {
  flex: 1;
}

.page-title {
  margin: 0;
  font-size: var(--font-3xl);
  font-weight: 700;
  color: var(--text-primary);
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  letter-spacing: 0.5px;
}

.page-subtitle {
  margin: 8px 0 0;
  font-size: var(--font-md);
  color: var(--text-secondary);
  font-weight: 500;
}

.page-actions {
  display: flex;
  gap: 12px;
  align-items: center;
}

.page-content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 24px 32px;
  animation: fadeInUp 0.5s ease-out;
}

@keyframes fadeInDown {
  from {
    opacity: 0;
    transform: translateY(-20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@media (max-width: 768px) {
  .page-header {
    padding: 24px 0;
  }
  
  .page-header-content {
    padding: 0 16px;
    flex-direction: column;
    align-items: flex-start;
  }
  
  .page-title {
    font-size: var(--font-2xl);
  }
  
  .page-subtitle {
    font-size: var(--font-base);
  }
  
  .page-actions {
    width: 100%;
    justify-content: flex-start;
  }
  
  .page-content {
    padding: 0 16px 24px;
  }
}
</style>
