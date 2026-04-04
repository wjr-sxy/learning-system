import { ref, onMounted, onUnmounted } from 'vue'
import { sendHeartbeat, userOnline, userOffline } from '@/api/online'

/**
 * 在线状态管理 Composable
 * 自动处理心跳、上线、下线
 */
export function useOnlineStatus() {
  const isOnline = ref(false)
  const onlineCount = ref(0)
  const todaySeconds = ref(0)
  
  let heartbeatTimer: number | null = null
  let lastHeartbeatTime = Date.now()

  /**
   * 开始心跳
   */
  const startHeartbeat = async () => {
    if (heartbeatTimer) return

    // 发送上线通知
    try {
      await userOnline()
      isOnline.value = true
      console.log('用户已上线')
    } catch (error) {
      console.error('上线通知失败', error)
    }

    // 立即发送第一次心跳
    await sendHeartbeatNow()

    // 每30秒发送一次心跳
    heartbeatTimer = window.setInterval(async () => {
      await sendHeartbeatNow()
    }, 30000)
  }

  /**
   * 发送心跳
   */
  const sendHeartbeatNow = async () => {
    try {
      const now = Date.now()
      const duration = Math.floor((now - lastHeartbeatTime) / 1000)
      lastHeartbeatTime = now

      const res: any = await sendHeartbeat(duration)
      if (res.data) {
        onlineCount.value = res.data.onlineCount || 0
        todaySeconds.value = res.data.todaySeconds || 0
      }
    } catch (error) {
      console.error('心跳发送失败', error)
    }
  }

  /**
   * 停止心跳
   */
  const stopHeartbeat = async () => {
    if (heartbeatTimer) {
      clearInterval(heartbeatTimer)
      heartbeatTimer = null
    }

    // 发送下线通知
    try {
      await userOffline()
      isOnline.value = false
      console.log('用户已下线')
    } catch (error) {
      console.error('下线通知失败', error)
    }
  }

  /**
   * 页面可见性变化处理
   */
  const handleVisibilityChange = () => {
    if (document.hidden) {
      // 页面隐藏时停止心跳
      if (heartbeatTimer) {
        clearInterval(heartbeatTimer)
        heartbeatTimer = null
      }
    } else {
      // 页面显示时恢复心跳
      if (!heartbeatTimer && isOnline.value) {
        startHeartbeat()
      }
    }
  }

  /**
   * 页面关闭前处理
   */
  const handleBeforeUnload = () => {
    // 同步发送下线通知
    if (isOnline.value) {
      navigator.sendBeacon('/api/stats/online/offline', JSON.stringify({}))
    }
  }

  // 组件挂载时启动
  onMounted(() => {
    startHeartbeat()
    document.addEventListener('visibilitychange', handleVisibilityChange)
    window.addEventListener('beforeunload', handleBeforeUnload)
  })

  // 组件卸载时停止
  onUnmounted(() => {
    stopHeartbeat()
    document.removeEventListener('visibilitychange', handleVisibilityChange)
    window.removeEventListener('beforeunload', handleBeforeUnload)
  })

  return {
    isOnline,
    onlineCount,
    todaySeconds,
    startHeartbeat,
    stopHeartbeat
  }
}
