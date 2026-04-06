import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { useUserStore } from './user'
import { ElNotification } from 'element-plus'

export const useOnlineStatusStore = defineStore('onlineStatus', () => {
    const userStore = useUserStore()
    
    const ws = ref<WebSocket | null>(null)
    const isConnected = ref(false)
    const onlineUsers = ref<Set<number>>(new Set())
    const reconnectAttempts = ref(0)
    const maxReconnectAttempts = 5
    
    const onlineCount = computed(() => onlineUsers.value.size)
    
    const connect = () => {
        if (ws.value?.readyState === WebSocket.OPEN) return
        
        const token = sessionStorage.getItem('active_token')
        if (!token) return
        
        const wsUrl = `ws://localhost:8081/ws/friend-online?token=${token}`
        ws.value = new WebSocket(wsUrl)
        
        ws.value.onopen = () => {
            console.log('Friend online WebSocket connected')
            isConnected.value = true
            reconnectAttempts.value = 0
            
            // Request online friends list
            if (userStore.user?.id) {
                sendMessage({
                    type: 'GET_ONLINE_FRIENDS',
                    targetUserId: userStore.user.id
                })
            }
        }
        
        ws.value.onmessage = (event) => {
            try {
                const data = JSON.parse(event.data)
                handleMessage(data)
            } catch (e) {
                console.error('Failed to parse message:', e)
            }
        }
        
        ws.value.onclose = () => {
            console.log('Friend online WebSocket closed')
            isConnected.value = false
            onlineUsers.value.clear()
            
            // Attempt to reconnect
            if (reconnectAttempts.value < maxReconnectAttempts) {
                reconnectAttempts.value++
                setTimeout(() => {
                    console.log(`Reconnecting... attempt ${reconnectAttempts.value}`)
                    connect()
                }, 3000 * reconnectAttempts.value)
            }
        }
        
        ws.value.onerror = (error) => {
            console.error('WebSocket error:', error)
        }
    }
    
    const disconnect = () => {
        if (ws.value) {
            ws.value.close()
            ws.value = null
        }
        isConnected.value = false
        onlineUsers.value.clear()
    }
    
    const sendMessage = (message: any) => {
        if (ws.value?.readyState === WebSocket.OPEN) {
            ws.value.send(JSON.stringify(message))
        }
    }
    
    const handleMessage = (data: any) => {
        switch (data.type) {
            case 'ONLINE_STATUS':
                const statusUserId = Number(data.userId)
                if (data.online) {
                    onlineUsers.value.add(statusUserId)
                } else {
                    onlineUsers.value.delete(statusUserId)
                }
                break
                
            case 'ONLINE_FRIENDS':
                if (data.users && Array.isArray(data.users)) {
                    onlineUsers.value = new Set(data.users.map((id: any) => Number(id)))
                }
                break
                
            case 'POKE':
                ElNotification({
                    title: '好友互动',
                    message: `${data.fromName} 戳了戳你`,
                    type: 'info',
                    duration: 3000
                })
                break
                
            case 'PONG':
                // Heartbeat response
                break
        }
    }
    
    const isUserOnline = (userId: number | string): boolean => {
        return onlineUsers.value.has(Number(userId))
    }
    
    const pokeFriend = (friendId: number) => {
        sendMessage({
            type: 'INTERACTION_POKE',
            targetUserId: friendId
        })
    }
    
    // Heartbeat to keep connection alive
    let heartbeatInterval: ReturnType<typeof setInterval> | null = null
    
    const startHeartbeat = () => {
        heartbeatInterval = setInterval(() => {
            if (isConnected.value) {
                sendMessage({ type: 'PING' })
            }
        }, 30000) // Every 30 seconds
    }
    
    const stopHeartbeat = () => {
        if (heartbeatInterval) {
            clearInterval(heartbeatInterval)
            heartbeatInterval = null
        }
    }
    
    return {
        isConnected,
        onlineUsers,
        onlineCount,
        connect,
        disconnect,
        isUserOnline,
        pokeFriend,
        startHeartbeat,
        stopHeartbeat
    }
})
