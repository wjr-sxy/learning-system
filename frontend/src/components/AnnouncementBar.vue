<template>
  <div class="announcement-bar">
    <div class="announcement-header">
      <el-icon class="announcement-icon"><Bell /></el-icon>
      <span class="announcement-title">系统公告</span>
    </div>
    <div v-if="announcements.length > 0" class="announcement-list">
      <div 
        v-for="announcement in announcements" 
        :key="announcement.id"
        class="announcement-item"
        @click="showDetail(announcement)"
      >
        <el-icon class="item-icon"><InfoFilled /></el-icon>
        <span class="item-title">{{ announcement.title }}</span>
        <span class="item-time">{{ formatTime(announcement.createTime) }}</span>
      </div>
    </div>
    <div v-else class="announcement-empty">
      <el-icon><InfoFilled /></el-icon>
      <span>暂无公告</span>
    </div>

    <!-- 公告详情对话框 -->
    <el-dialog
      v-model="dialogVisible"
      title="公告详情"
      width="500px"
      center
    >
      <div class="announcement-detail">
        <h3 class="detail-title">{{ currentAnnouncement?.title }}</h3>
        <p class="detail-content">{{ currentAnnouncement?.content }}</p>
        <p class="detail-time">发布时间：{{ formatTime(currentAnnouncement?.createTime) }}</p>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { Bell, InfoFilled } from '@element-plus/icons-vue'
import { getPublicAnnouncements } from '../api/notice'

interface Announcement {
  id: number
  title: string
  content: string
  createTime: string
}

const announcements = ref<Announcement[]>([])
const dialogVisible = ref(false)
const currentAnnouncement = ref<Announcement | null>(null)

const loadAnnouncements = async () => {
  try {
    const res: any = await getPublicAnnouncements(3)
    console.log('公告API响应:', res)
    // 支持两种响应格式
    if (res.code === 200) {
      announcements.value = res.data || []
    } else if (Array.isArray(res)) {
      announcements.value = res
    }
    console.log('公告数据:', announcements.value)
  } catch (error: any) {
    console.error('获取公告失败:', error)
    console.error('错误详情:', error.response?.data || error.message)
  }
}

const showDetail = (announcement: Announcement) => {
  currentAnnouncement.value = announcement
  dialogVisible.value = true
}

const formatTime = (time: string | undefined) => {
  if (!time) return ''
  const date = new Date(time)
  return `${date.getMonth() + 1}月${date.getDate()}日`
}

onMounted(() => {
  loadAnnouncements()
})
</script>

<style scoped>
.announcement-bar {
  background: linear-gradient(135deg, #fff9e6 0%, #fff5d6 100%);
  border: 1px solid rgba(255, 193, 7, 0.3);
  border-radius: 8px;
  padding: 12px 16px;
  margin-bottom: 16px;
}

.announcement-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
  padding-bottom: 8px;
  border-bottom: 1px solid rgba(255, 193, 7, 0.2);
}

.announcement-icon {
  font-size: 18px;
  color: #ff9800;
}

.announcement-title {
  font-size: 14px;
  font-weight: 600;
  color: #ff9800;
}

.announcement-list {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.announcement-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 8px;
  background: rgba(255, 255, 255, 0.6);
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.3s;
}

.announcement-item:hover {
  background: rgba(255, 255, 255, 0.9);
  transform: translateX(4px);
}

.item-icon {
  font-size: 14px;
  color: #ff9800;
}

.item-title {
  flex: 1;
  font-size: 13px;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.item-time {
  font-size: 11px;
  color: #999;
}

.announcement-empty {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 12px;
  color: #999;
  font-size: 13px;
}

.announcement-detail {
  padding: 16px;
}

.detail-title {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin-bottom: 16px;
  text-align: center;
}

.detail-content {
  font-size: 14px;
  color: #666;
  line-height: 1.8;
  margin-bottom: 16px;
  white-space: pre-wrap;
}

.detail-time {
  font-size: 12px;
  color: #999;
  text-align: right;
}
</style>
