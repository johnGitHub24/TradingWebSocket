package com.trading.ws.integration;

import com.trading.ws.grpc.gen.QuoteGrpcGrpc;
import com.trading.ws.grpc.gen.QuoteReply;
import com.trading.ws.grpc.gen.QuoteRequest;
import com.trading.ws.grpc.gen.StreamRequest;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.StatusRuntimeException;
import net.devh.boot.grpc.server.config.GrpcServerProperties;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

import java.util.Iterator;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * GRPC-001／002 整合：隨機埠 gRPC server（避免固定 9097／in-process 名稱衝突）。
 */
@SpringBootTest(properties = "grpc.server.port=0")
@ActiveProfiles("test")
@DirtiesContext
@Tag("integration")
@DisplayName("Quote gRPC 整合")
class QuoteGrpcIntegrationTest {

    @Autowired
    private GrpcServerProperties grpcServerProperties;

    private ManagedChannel channel;
    private QuoteGrpcGrpc.QuoteGrpcBlockingStub stub;

    @BeforeEach
    void connect() {
        int port = grpcServerProperties.getPort();
        assertThat(port).as("random grpc port").isPositive();
        channel = ManagedChannelBuilder.forAddress("localhost", port).usePlaintext().build();
        stub = QuoteGrpcGrpc.newBlockingStub(channel);
    }

    @AfterEach
    void shutdown() throws InterruptedException {
        if (channel != null) {
            channel.shutdownNow();
            channel.awaitTermination(3, TimeUnit.SECONDS);
        }
    }

    @Test
    @DisplayName("GRPC-001：Unary GetQuote")
    void getQuote() {
        QuoteReply reply = stub.getQuote(QuoteRequest.newBuilder().setSymbol("AAPL").build());
        assertThat(reply.getSymbol()).isEqualTo("AAPL");
        assertThat(reply.getLast()).isNotBlank();
    }

    @Test
    @DisplayName("GRPC-001：未知代號 NOT_FOUND")
    void getQuoteNotFound() {
        assertThatThrownBy(() -> stub.getQuote(QuoteRequest.newBuilder().setSymbol("NOPE").build()))
                .isInstanceOf(StatusRuntimeException.class)
                .hasMessageContaining("NOT_FOUND");
    }

    @Test
    @DisplayName("GRPC-002：Server Streaming 收到多筆")
    void streamQuotes() {
        Iterator<QuoteReply> it = stub.streamQuotes(
                StreamRequest.newBuilder().setSymbol("TSLA").setMaxTicks(3).build());
        int count = 0;
        while (it.hasNext()) {
            QuoteReply r = it.next();
            assertThat(r.getSymbol()).isEqualTo("TSLA");
            count++;
        }
        assertThat(count).isEqualTo(3);
    }
}
