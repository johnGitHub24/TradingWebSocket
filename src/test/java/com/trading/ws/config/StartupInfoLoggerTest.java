package com.trading.ws.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.ConfigurableEnvironment;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * {@link StartupInfoLogger} 單元測試。
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("StartupInfoLogger 單元測試")
class StartupInfoLoggerTest {

    @Mock
    private ApplicationReadyEvent event;

    @Mock
    private ConfigurableApplicationContext applicationContext;

    @Mock
    private ConfigurableEnvironment env;

    private final StartupInfoLogger logger = new StartupInfoLogger();

    @Test
    @DisplayName("enabled=false → 不印任何內容")
    void disabled_printsNothing() {
        when(event.getApplicationContext()).thenReturn(applicationContext);
        when(applicationContext.getEnvironment()).thenReturn(env);
        when(env.getProperty("startup.info.enabled", Boolean.class, true)).thenReturn(false);

        String out = captureStdout(() -> logger.onApplicationEvent(event));

        assertThat(out).doesNotContain("後端已啟動");
    }

    @Test
    @DisplayName("預設 → 印出 STOMP／gRPC 與 health")
    void printsStompAndGrpc() {
        when(event.getApplicationContext()).thenReturn(applicationContext);
        when(applicationContext.getEnvironment()).thenReturn(env);
        when(env.getProperty("startup.info.enabled", Boolean.class, true)).thenReturn(true);
        when(env.getProperty("startup.info.project-name", "TradingWebSocket")).thenReturn("TradingWebSocket");
        when(env.getProperty("server.port", "8097")).thenReturn("8097");
        when(env.getProperty("grpc.server.port", "9097")).thenReturn("9097");
        when(env.getProperty("startup.info.frontend", "none")).thenReturn("static");
        when(env.getProperty("startup.info.auth", Boolean.class, false)).thenReturn(false);
        when(env.getProperty("startup.info.h2", Boolean.class, false)).thenReturn(false);
        when(env.getProperty("startup.info.api-docs", Boolean.class, false)).thenReturn(true);
        when(env.getProperty("startup.info.probe", Boolean.class, true)).thenReturn(false);
        when(env.getProperty("startup.info.home-path", "/")).thenReturn("/");
        when(env.getProperty("startup.info.extra-paths[0]")).thenReturn(null);
        when(env.getProperty("startup.info.extra-paths")).thenReturn("/test/runner.html");

        String out = captureStdout(() -> logger.onApplicationEvent(event));

        assertThat(out).contains("TradingWebSocket 後端已啟動");
        assertThat(out).contains("http://localhost:8097/actuator/health");
        assertThat(out).contains("STOMP /ws");
        assertThat(out).contains("localhost:9097");
        assertThat(out).contains("Swagger UI");
    }

    private static String captureStdout(Runnable action) {
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (PrintStream ps = new PrintStream(buffer, true, StandardCharsets.UTF_8)) {
            System.setOut(ps);
            action.run();
        } finally {
            System.setOut(original);
        }
        return buffer.toString(StandardCharsets.UTF_8);
    }
}
