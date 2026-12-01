package com.trading.ws;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 【職責】TradingWebSocket 啟動入口：同埠 REST／靜態 Demo + STOMP WebSocket + gRPC。
 * <p>【技巧】{@code @EnableScheduling} 驅動行情模擬排程；啟動請用 Gradle {@code bootRun}，勿對本類綠箭頭。
 * <p>【概念】瀏覽器走 WebSocket／STOMP；服務間走 gRPC Unary／Server Streaming；業務集中在 Service。
 * <p>【邊界】不負責協定細節（見 {@code config.WebSocketConfig}／{@code grpc} 套件）。
 */
@SpringBootApplication
@EnableScheduling
public class TradingWebSocketApplication {

    /**
     * 啟動 Spring Boot（HTTP :8097、gRPC :9097）。
     *
     * @param args 命令列參數
     */
    public static void main(String[] args) {
        SpringApplication.run(TradingWebSocketApplication.class, args);
    }
}
