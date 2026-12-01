package com.trading.ws.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * 【職責】啟用 STOMP over WebSocket：Broker 前綴、應用前綴、握手端點。
 * <p>【技巧】{@code /topic} 供訂閱；{@code /app} 供客戶端送訊；端點 {@code /ws} 含 SockJS。
 * <p>【概念】WebSocket 是傳輸；STOMP 提供目的地語意（訂閱／發送），利於多主題行情與訂單。
 * <p>【邊界】不負責訊息內容與授權。
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    /**
     * 設定簡易 Broker 與應用目的地前綴。
     */
    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.enableSimpleBroker("/topic");
        registry.setApplicationDestinationPrefixes("/app");
    }

    /**
     * 註冊 STOMP 握手端點 {@code /ws}（SockJS 降級）。
     */
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns("*")
                .withSockJS();
    }
}
