<template>
  <div class="student-courses-container">
    <el-header class="main-header">
      <div class="header-content container">
        <div class="logo-section">
          <h1 @click="router.push('/dashboard')" style="cursor: pointer;">学习打卡系统</h1>
        </div>
        <div class="header-actions">
          <el-button @click="router.push('/dashboard')">返回仪表盘</el-button>
        </div>
      </div>
    </el-header>

    <el-main class="container">
      <div class="page-header mb-4">
        <h2 style="display: flex; align-items: center;">
          <el-icon class="mr-2" color="#409EFF"><Reading /></el-icon>
          <span>我的课程</span>
        </h2>
        <p class="text-gray">查看和管理你已加入的所有课程</p>
      </div>

      <el-row :gutter="20" v-loading="loading">
        <el-col :span="24" v-if="courses.length === 0 && !loading">
          <el-empty description="暂无加入的课程">
            <template #description>
              <p>你还没有加入任何课程</p>
              <p class="text-gray">请联系教师获取课程邀请码或等待教师添加</p>
            </template>
          </el-empty>
        </el-col>

        <el-col :xs="24" :sm="12" :md="8" :lg="6" v-for="course in courses" :key="course.id" class="mb-4">
          <el-card shadow="hover" class="course-card">
            <div class="course-header">
              <div class="course-icon" :style="{ backgroundColor: getCourseColor(course.id) }">
                <el-icon size="32" color="#fff"><Reading /></el-icon>
              </div>
              <div class="course-status">
                <el-tag type="success" size="small">进行中</el-tag>
              </div>
            </div>

            <h3 class="course-title">{{ course.name }}</h3>
            <p class="course-description">{{ course.description || '暂无描述' }}</p>

            <div class="course-info">
              <div class="info-item">
                <el-icon><User /></el-icon>
                <span>教师：{{ course.teacherName || '未知' }}</span>
              </div>
              <div class="info-item">
                <el-icon><Calendar /></el-icon>
                <span>学期：{{ course.semester || '未设置' }}</span>
              </div>
              <div class="info-item">
                <el-icon><Timer /></el-icon>
                <span>加入时间：{{ formatDate(course.joinTime) }}</span>
              </div>
            </div>

            <el-divider />

            <div class="course-actions">
              <el-button type="primary" @click="viewCourseDetail(course)" class="w-full">
                查看详情
              </el-button>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <!-- Course Detail Dialog -->
      <el-dialog v-model="detailDialogVisible" title="课程详情" width="600px" destroy-on-close>
        <div v-if="selectedCourse" class="course-detail">
          <div class="detail-header">
            <div class="detail-icon" :style="{ backgroundColor: getCourseColor(selectedCourse.id) }">
              <el-icon size="40" color="#fff"><Reading /></el-icon>
            </div>
            <div class="detail-title">
              <h2>{{ selectedCourse.name }}</h2>
              <el-tag type="success">进行中</el-tag>
            </div>
          </div>

          <el-descriptions :column="1" border class="mt-4">
            <el-descriptions-item label="课程描述">
              {{ selectedCourse.description || '暂无描述' }}
            </el-descriptions-item>
            <el-descriptions-item label="任课教师">
              {{ selectedCourse.teacherName || '未知' }}
            </el-descriptions-item>
            <el-descriptions-item label="学期">
              {{ selectedCourse.semester || '未设置' }}
            </el-descriptions-item>
            <el-descriptions-item label="加入时间">
              {{ formatDateTime(selectedCourse.joinTime) }}
            </el-descriptions-item>
          </el-descriptions>

          <div class="detail-stats mt-4">
            <h4>学习统计</h4>
            <el-row :gutter="20">
              <el-col :span="8">
                <div class="stat-item">
                  <div class="stat-value">{{ selectedCourse.taskCount || 0 }}</div>
                  <div class="stat-label">任务数</div>
                </div>
              </el-col>
              <el-col :span="8">
                <div class="stat-item">
                  <div class="stat-value">{{ selectedCourse.completedTasks || 0 }}</div>
                  <div class="stat-label">已完成</div>
                </div>
              </el-col>
              <el-col :span="8">
                <div class="stat-item">
                  <div class="stat-value">{{ selectedCourse.completionRate || 0 }}%</div>
                  <div class="stat-label">完成率</div>
                </div>
              </el-col>
            </el-row>
          </div>
        </div>
      </el-dialog>
    </el-main>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../../stores/user'
import { getStudentCoursesWithDetails } from '../../api/course'
import { Reading, User, Calendar, Timer } from '@element-plus/icons-vue'
import dayjs from 'dayjs'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const courses = ref<any[]>([])
const detailDialogVisible = ref(false)
const selectedCourse = ref<any>(null)

// Course colors for visual variety
const courseColors = ['#409EFF', '#67C23A', '#E6A23C', '#F56C6C', '#909399', '#9B59B6', '#1ABC9C', '#3498DB']

const getCourseColor = (courseId: number) => {
  return courseColors[courseId % courseColors.length]
}

const formatDate = (date: string | Date) => {
  if (!date) return '未知'
  return dayjs(date).format('YYYY-MM-DD')
}

const formatDateTime = (date: string | Date) => {
  if (!date) return '未知'
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

const loadCourses = async () => {
  loading.value = true
  try {
    const studentId = userStore.user?.id
    console.log('Current user:', userStore.user)
    console.log('Student ID:', studentId)
    if (!studentId) {
      console.error('User not logged in')
      return
    }
    const res: any = await getStudentCoursesWithDetails(studentId)
    console.log('API Response:', res)
    courses.value = res.data || []
  } catch (error: any) {
    console.error('加载课程失败:', error)
    console.error('Error details:', error.response?.data || error.message)
  } finally {
    loading.value = false
  }
}

const viewCourseDetail = (course: any) => {
  selectedCourse.value = course
  detailDialogVisible.value = true
}

onMounted(() => {
  loadCourses()
})
</script>

<style scoped>
.student-courses-container {
  min-height: 100vh;
  background-color: #f5f7fa;
}

.main-header {
  background-color: #fff;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
  display: flex;
  align-items: center;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
  max-width: 1200px;
  margin: 0 auto;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.page-header {
  text-align: center;
  margin-bottom: 30px;
}

.page-header h2 {
  justify-content: center;
  margin-bottom: 10px;
}

.text-gray {
  color: #909399;
}

.course-card {
  height: 100%;
  transition: transform 0.3s;
}

.course-card:hover {
  transform: translateY(-5px);
}

.course-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 15px;
}

.course-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.course-title {
  font-size: 18px;
  font-weight: bold;
  margin: 0 0 10px 0;
  color: #303133;
}

.course-description {
  color: #606266;
  font-size: 14px;
  margin-bottom: 15px;
  min-height: 40px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.course-info {
  margin-bottom: 15px;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
  color: #606266;
  font-size: 13px;
}

.course-actions {
  margin-top: 15px;
}

.w-full {
  width: 100%;
}

/* Course Detail Dialog Styles */
.course-detail {
  padding: 10px;
}

.detail-header {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 20px;
}

.detail-icon {
  width: 80px;
  height: 80px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.detail-title h2 {
  margin: 0 0 10px 0;
  color: #303133;
}

.detail-stats {
  background-color: #f5f7fa;
  padding: 20px;
  border-radius: 8px;
}

.detail-stats h4 {
  margin: 0 0 15px 0;
  color: #303133;
}

.stat-item {
  text-align: center;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #409EFF;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 12px;
  color: #909399;
}

.mt-4 {
  margin-top: 16px;
}

.mb-4 {
  margin-bottom: 16px;
}

.mr-2 {
  margin-right: 8px;
}
</style>
