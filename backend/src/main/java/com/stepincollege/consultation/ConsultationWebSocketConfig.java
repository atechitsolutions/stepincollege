package com.stepincollege.consultation;

import com.stepincollege.auth.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.Map;

@Configuration
@EnableWebSocket
public class ConsultationWebSocketConfig implements WebSocketConfigurer {
    private final ConsultationChatHandler handler;
    private final AuthService auth;
    private final ConsultationService consultations;

    public ConsultationWebSocketConfig(ConsultationChatHandler handler, AuthService auth, ConsultationService consultations) {
        this.handler=handler; this.auth=auth; this.consultations=consultations;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(handler, "/api/v1/ws/consultations/{consultationId}")
                .addInterceptors(new HandshakeInterceptor() {
                    @Override
                    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler, Map<String, Object> attributes) {
                        if (!(request instanceof ServletServerHttpRequest servletRequest)) return false;
                        HttpServletRequest http = servletRequest.getServletRequest();
                        String path = http.getRequestURI();
                        String prefix = "/api/v1/ws/consultations/";
                        if (!path.startsWith(prefix)) return false;
                        String id = path.substring(prefix.length());
                        Long userId;
                        try { userId = auth.requireUserId(http); }
                        catch (RuntimeException e) { return false; }
                        if (!consultations.canAccess(id, userId)) return false;
                        attributes.put("consultationId", id);
                        attributes.put("userId", userId);
                        return true;
                    }
                    @Override public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler, Exception exception) { }
                })
                .setAllowedOrigins("http://localhost:5173", "http://127.0.0.1:5173");
    }
}
