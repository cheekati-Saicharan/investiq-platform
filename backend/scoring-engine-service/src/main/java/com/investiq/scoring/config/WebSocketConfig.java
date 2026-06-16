package com.investiq.scoring.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * WebSocketConfig
 * Configures Spring WebSocket with STOMP protocol for real-time communication.
 * Purpose: Enable bidirectional real-time messaging between server and frontend.
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    /**
     * Configure message broker for real-time topic subscriptions
     */
    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        // Enable simple in-memory message broker for /topic and /queue destinations
        config.enableSimpleBroker("/topic", "/queue");

        // Set prefix for messages sent TO the server
        config.setApplicationDestinationPrefixes("/app");
    }

    /**
     * Register STOMP endpoints for WebSocket connections
     */
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // Register endpoint for WebSocket connections
        registry
            .addEndpoint("/ws")
            .setAllowedOriginPatterns("http://localhost:3000", "http://localhost:3001", "*")
            .withSockJS(); // Fallback for browsers that don't support WebSocket

        // Direct WebSocket endpoint (no SockJS fallback)
        registry
            .addEndpoint("/ws-direct")
            .setAllowedOriginPatterns("http://localhost:3000", "http://localhost:3001", "*");
    }
}
