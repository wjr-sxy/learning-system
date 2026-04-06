package com.example.learningcheckin.service;

import java.util.Set;

public interface IOnlineStatusService {
    boolean isUserOnline(Long userId);
    Set<Long> getOnlineUsers();
    Set<Long> getOnlineFriends(Long userId);
    void notifyUserOnline(Long userId);
    void notifyUserOffline(Long userId);
    void sendPoke(Long fromUserId, Long toUserId);
}
