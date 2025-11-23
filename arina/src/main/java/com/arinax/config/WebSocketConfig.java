package com.arinax.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

import com.arinax.playloads.UserSocketHandler;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final UserSocketHandler userSocketHandler;

    public WebSocketConfig(UserSocketHandler userSocketHandler) {
        this.userSocketHandler = userSocketHandler;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(userSocketHandler, "/ws")
                .setAllowedOrigins("*"); // all origins allowed
    }
}

