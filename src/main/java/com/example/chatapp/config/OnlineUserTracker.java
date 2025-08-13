package com.example.chatapp.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.security.Principal;
import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Slf4j
public class OnlineUserTracker {

    private final ConcurrentHashMap<String, String> sessionIdToUsername = new ConcurrentHashMap<>();

    @EventListener
    public void handleSessionConnected(SessionConnectEvent event) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        Principal principal = accessor.getUser();
        String sessionId = accessor.getSessionId();
        if (principal != null && sessionId != null) {
            String username = principal.getName();
            sessionIdToUsername.put(sessionId, username);
            log.info("User connected: {} (session: {})", username, sessionId);
        }
    }

    @EventListener
    public void handleSessionDisconnected(SessionDisconnectEvent event) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        String sessionId = accessor.getSessionId();
        if (sessionId != null) {
            String username = sessionIdToUsername.remove(sessionId);
            if (username != null) {
                log.info("User disconnected: {} (session: {})", username, sessionId);
            }
        }
    }

    public Set<String> getOnlineUsers() {
        return Collections.unmodifiableSet(new java.util.HashSet<>(sessionIdToUsername.values()));
    }
}


