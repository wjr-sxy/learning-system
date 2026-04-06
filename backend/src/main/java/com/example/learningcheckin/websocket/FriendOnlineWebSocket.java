package com.example.learningcheckin.websocket;

import com.example.learningcheckin.utils.JwtUtils;
import com.example.learningcheckin.entity.User;
import com.example.learningcheckin.mapper.UserMapper;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import javax.websocket.*;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;

@ServerEndpoint(value = "/ws/friend-online")
@Component
public class FriendOnlineWebSocket {

    private static ConcurrentHashMap<Long, CopyOnWriteArraySet<Session>> sessionPool = new ConcurrentHashMap<>();
    private static ConcurrentHashMap<Long, User> userPool = new ConcurrentHashMap<>();
    private static ApplicationContext applicationContext;

    public static void setApplicationContext(ApplicationContext context) {
        applicationContext = context;
    }

    private Long userId;

    @OnOpen
    public void onOpen(Session session) {
        String queryString = session.getQueryString();
        if (queryString != null && queryString.contains("token=")) {
            String token = "";
            String[] params = queryString.split("&");
            for (String param : params) {
                if (param.startsWith("token=")) {
                    token = param.substring(6);
                    break;
                }
            }

            if (!token.isEmpty()) {
                JwtUtils jwtUtils = applicationContext.getBean(JwtUtils.class);
                if (jwtUtils.validateToken(token)) {
                    String username = jwtUtils.getUsernameFromToken(token);
                    UserMapper userMapper = applicationContext.getBean(UserMapper.class);
                    User user = userMapper.selectOne(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<User>().eq(User::getUsername, username));
                    if (user != null) {
                        this.userId = user.getId();
                        sessionPool.computeIfAbsent(this.userId, k -> new CopyOnWriteArraySet<>()).add(session);
                        userPool.put(this.userId, user);

                        broadcastOnlineStatus(this.userId, true);
                        return;
                    }
                }
            }
        }
        try {
            session.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @OnClose
    public void onClose(Session session) {
        if (this.userId != null) {
            CopyOnWriteArraySet<Session> sessions = sessionPool.get(this.userId);
            if (sessions != null) {
                sessions.remove(session);
                if (sessions.isEmpty()) {
                    sessionPool.remove(this.userId);
                    userPool.remove(this.userId);
                    broadcastOnlineStatus(this.userId, false);
                }
            }
        }
    }

    @OnError
    public void onError(Session session, Throwable error) {
        error.printStackTrace();
    }

    @OnMessage
    public void onMessage(String message, Session session) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            Map<String, Object> msgMap = mapper.readValue(message, Map.class);
            String type = (String) msgMap.get("type");
            Long targetUserId = Long.valueOf(String.valueOf(msgMap.get("targetUserId")));

            if ("PING".equals(type)) {
                sendMessage(session, "{\"type\":\"PONG\"}");
            } else if ("GET_ONLINE_FRIENDS".equals(type)) {
                Set<Long> onlineFriends = getOnlineFriends(targetUserId);
                String response = String.format("{\"type\":\"ONLINE_FRIENDS\", \"users\": [%s]}", 
                    onlineFriends.stream().map(String::valueOf).reduce((a, b) -> a + "," + b).orElse(""));
                sendMessage(session, response);
            } else if ("INTERACTION_POKE".equals(type)) {
                User sender = userPool.get(this.userId);
                if (sender != null) {
                    sendToUser(targetUserId, String.format("{\"type\":\"POKE\", \"from\": %d, \"fromName\": \"%s\"}", 
                        this.userId, sender.getFullName() != null ? sender.getFullName() : sender.getUsername()));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void broadcastOnlineStatus(Long userId, boolean online) {
        ObjectMapper mapper = new ObjectMapper();
        String message = String.format("{\"type\":\"ONLINE_STATUS\", \"userId\": %d, \"online\": %b}", userId, online);
        for (CopyOnWriteArraySet<Session> sessions : sessionPool.values()) {
            for (Session session : sessions) {
                sendMessage(session, message);
            }
        }
    }

    public static Set<Long> getOnlineFriends() {
        return new HashSet<>(sessionPool.keySet());
    }

    public static Set<Long> getOnlineFriends(Long userId) {
        Set<Long> result = new HashSet<>(sessionPool.keySet());
        result.remove(userId);
        return result;
    }

    public static boolean isUserOnline(Long userId) {
        return sessionPool.containsKey(userId) && !sessionPool.get(userId).isEmpty();
    }

    public static void sendToUser(Long userId, String message) {
        CopyOnWriteArraySet<Session> sessions = sessionPool.get(userId);
        if (sessions != null) {
            for (Session session : sessions) {
                sendMessage(session, message);
            }
        }
    }

    private static void sendMessage(Session session, String message) {
        try {
            session.getBasicRemote().sendText(message);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
