package com.example.learningcheckin.service.impl;

import com.example.learningcheckin.service.IOnlineStatusService;
import com.example.learningcheckin.websocket.FriendOnlineWebSocket;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class OnlineStatusServiceImpl implements IOnlineStatusService {

    @Override
    public boolean isUserOnline(Long userId) {
        return FriendOnlineWebSocket.isUserOnline(userId);
    }

    @Override
    public Set<Long> getOnlineUsers() {
        return FriendOnlineWebSocket.getOnlineFriends();
    }

    @Override
    public Set<Long> getOnlineFriends(Long userId) {
        return FriendOnlineWebSocket.getOnlineFriends(userId);
    }

    @Override
    public void notifyUserOnline(Long userId) {
        FriendOnlineWebSocket.broadcastOnlineStatus(userId, true);
    }

    @Override
    public void notifyUserOffline(Long userId) {
        FriendOnlineWebSocket.broadcastOnlineStatus(userId, false);
    }

    @Override
    public void sendPoke(Long fromUserId, Long toUserId) {
        // Implementation handled by WebSocket
    }
}
