package com.trading.ws;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * 應用情境載入（整合；test profile 預設關 gRPC，避免與 GRPC IT 搶 in-process）。
 */
@SpringBootTest
@ActiveProfiles("test")
@Tag("integration")
class TradingWebSocketApplicationTests {

    @Test
    void contextLoads() {
    }
}
