package com.arinax.playloads;

import com.arinax.security.JwtTokenHelper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.time.LocalDateTime;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class UserSocketHandler extends TextWebSocketHandler {
    @Autowired
private JwtTokenHelper jwtTokenHelper;
    // userId -> WebSocketSession
    private static final ConcurrentHashMap<String, WebSocketSession> activeSessions = new ConcurrentHashMap<>();

    // userId -> lastSeen
    private static final ConcurrentHashMap<String, String> onlineUsers = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String userId = session.getUri().getQuery().split("=")[1]; // ?userId=1
      String username=jwtTokenHelper.getUsernameFromToken(userId);
        String userKey = String.valueOf(username);  // map key
        activeSessions.put(userKey, session);
        onlineUsers.put(username, "online");

        broadcastOnlineUsers();  //  send real-time update

        System.out.println("User connected: " + userId);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        String userId = session.getUri().getQuery().split("=")[1];
        if (userId != null) {
            String username=jwtTokenHelper.getUsernameFromToken(userId);

            String userKey = String.valueOf(username);
            activeSessions.remove(userKey);
            onlineUsers.put(userKey, "Last seen: " + LocalDateTime.now());

            broadcastOnlineUsers();  // send real-time update

            System.out.println("User disconnected: " + userId);
        }
    }


// to brodcats the user through websocket
private void broadcastOnlineUsers() {
    try {
        String json = new ObjectMapper().writeValueAsString(onlineUsers);

        for (WebSocketSession session : activeSessions.values()) {
            if (session.isOpen()) {
                session.sendMessage(new TextMessage(json));
            }
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
}

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String userId = session.getUri().getQuery().split("=")[1];
        System.out.println("Received from " + userId + ": " + message.getPayload());
    }

    public static ConcurrentHashMap<String, String> getOnlineUsers() {
        return onlineUsers;
    }

    public static ConcurrentHashMap<String, WebSocketSession> getActiveSessions() {
        return activeSessions;
    }
}
