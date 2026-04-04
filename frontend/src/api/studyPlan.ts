import request from '../utils/request'

export const getUserPlans = (userId: number) => {
  return request.get(`/study-plan/user/${userId}`)
}

export const createPlan = (plan: any) => {
  return request.post('/study-plan/create', plan)
}

export const updatePlan = (plan: any) => {
  return request.put('/study-plan/update', plan)
}

export const deletePlan = (id: number) => {
  return request.delete(`/study-plan/${id}`)
}

export const completePlan = (id: number) => {
  return request.post(`/study-plan/${id}/complete`)
}

export const updateProgress = (id: number, data: { completedTasks: number, totalTasks: number, note: string }) => {
  return request.post(`/study-plan/${id}/progress`, null, { params: { completed: data.completedTasks, total: data.totalTasks } })
}

export const getProgressHistory = (id: number) => {
  return request.get(`/study-plan/${id}/history`)
}

export const getPlanTasks = (planId: number) => {
  return request.get(`/study-plan/${planId}/tasks`)
}

export const addTask = (planId: number, task: any) => {
  // Ensure planId is in the task object
  return request.post('/study-plan/task/add', { ...task, planId })
}

export const deleteTask = (taskId: number) => {
  return request.delete(`/study-plan/task/${taskId}`)
}

export const updateTaskStatus = (taskId: number, status: number) => {
  return request.put(`/study-plan/task/${taskId}/status`, null, { params: { status } })
}

export const getDailyPoints = (userId: number) => {
  return request.get('/study-plan/daily-points', { params: { userId } })
}
