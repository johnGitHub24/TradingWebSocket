package com.trading.ws.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 【職責】springdoc OpenAPI 基本資訊。
 */
@Configuration
public class OpenApiConfig {

    /**
     * OpenAPI bean。
     */
    @Bean
    public OpenAPI tradingWebSocketOpenApi() {
        return new OpenAPI().info(new Info()
                .title("TradingWebSocket API")
                .description("REST 對照層；即時通道見 STOMP /ws；服務間見 gRPC :9097")
                .version("0.1.0"));
    }
}
