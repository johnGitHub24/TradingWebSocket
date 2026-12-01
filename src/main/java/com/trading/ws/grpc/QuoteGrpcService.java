package com.trading.ws.grpc;

import com.trading.ws.grpc.gen.QuoteGrpcGrpc;
import com.trading.ws.grpc.gen.QuoteReply;
import com.trading.ws.grpc.gen.QuoteRequest;
import com.trading.ws.grpc.gen.StreamRequest;
import com.trading.ws.quote.QuoteService;
import com.trading.ws.quote.QuoteTick;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;

/**
 * 【職責】gRPC 適配層：Unary {@code GetQuote}、Server Streaming {@code StreamQuotes}。
 * <p>【技巧】繼承 protobuf 產生的 {@link QuoteGrpcGrpc.QuoteGrpcImplBase}；錯誤用 {@link Status}。
 * <p>【概念】與 REST／STOMP 共用 {@link QuoteService}；協定差異留在此層。
 * <p>【邊界】不負責 STOMP 廣播；串流延遲由設定控制。
 */
@GrpcService
public class QuoteGrpcService extends QuoteGrpcGrpc.QuoteGrpcImplBase {

    private static final Logger log = LoggerFactory.getLogger(QuoteGrpcService.class);

    private final QuoteService quoteService;
    private final long streamTickDelayMs;

    /**
     * @param quoteService      行情服務
     * @param streamTickDelayMs  串流每筆間隔
     */
    public QuoteGrpcService(
            QuoteService quoteService,
            @Value("${trading.grpc.stream-tick-delay-ms:100}") long streamTickDelayMs) {
        this.quoteService = quoteService;
        this.streamTickDelayMs = streamTickDelayMs;
    }

    /**
     * GRPC-001：Unary 取最新價。
     */
    @Override
    public void getQuote(QuoteRequest request, StreamObserver<QuoteReply> responseObserver) {
        try {
            QuoteTick tick = quoteService.getLatest(request.getSymbol());
            responseObserver.onNext(toReply(tick));
            responseObserver.onCompleted();
        } catch (IllegalArgumentException ex) {
            log.warn("GetQuote 失敗: {}", ex.getMessage());
            responseObserver.onError(Status.NOT_FOUND
                    .withDescription(ex.getMessage())
                    .asRuntimeException());
        }
    }

    /**
     * GRPC-002：Server Streaming 連續推送 tick。
     */
    @Override
    public void streamQuotes(StreamRequest request, StreamObserver<QuoteReply> responseObserver) {
        String symbol = request.getSymbol();
        int max = request.getMaxTicks() <= 0 ? 5 : Math.min(request.getMaxTicks(), 50);
        try {
            if (!quoteService.isKnownSymbol(symbol)) {
                throw new IllegalArgumentException("未知代號: " + symbol);
            }
            for (int i = 0; i < max; i++) {
                QuoteTick tick = quoteService.nextTick(symbol);
                responseObserver.onNext(toReply(tick));
                if (i < max - 1 && streamTickDelayMs > 0) {
                    Thread.sleep(streamTickDelayMs);
                }
            }
            responseObserver.onCompleted();
        } catch (IllegalArgumentException ex) {
            responseObserver.onError(Status.NOT_FOUND
                    .withDescription(ex.getMessage())
                    .asRuntimeException());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            responseObserver.onError(Status.CANCELLED
                    .withDescription("stream interrupted")
                    .asRuntimeException());
        }
    }

    private static QuoteReply toReply(QuoteTick tick) {
        return QuoteReply.newBuilder()
                .setSymbol(tick.symbol())
                .setBid(tick.bid().toPlainString())
                .setAsk(tick.ask().toPlainString())
                .setLast(tick.last().toPlainString())
                .setTsEpochMs(tick.tsEpochMs())
                .build();
    }
}
