package com.trading.ws.grpc;

import com.trading.ws.grpc.gen.QuoteReply;
import com.trading.ws.grpc.gen.QuoteRequest;
import com.trading.ws.grpc.gen.StreamRequest;
import com.trading.ws.quote.QuoteService;
import io.grpc.StatusRuntimeException;
import io.grpc.stub.StreamObserver;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * GRPC-001／002 單元：以 mock StreamObserver 驗證 Unary／Streaming。
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("QuoteGrpcService 單元")
class QuoteGrpcServiceTest {

    private final QuoteService quoteService = new QuoteService("AAPL,TSLA");
    private final QuoteGrpcService grpc = new QuoteGrpcService(quoteService, 0);

    @Mock
    private StreamObserver<QuoteReply> observer;

    @Test
    @DisplayName("GRPC-001：GetQuote Unary 成功")
    void getQuoteOk() {
        grpc.getQuote(QuoteRequest.newBuilder().setSymbol("AAPL").build(), observer);

        ArgumentCaptor<QuoteReply> captor = ArgumentCaptor.forClass(QuoteReply.class);
        verify(observer).onNext(captor.capture());
        verify(observer).onCompleted();
        assertThat(captor.getValue().getSymbol()).isEqualTo("AAPL");
        assertThat(captor.getValue().getLast()).isNotBlank();
    }

    @Test
    @DisplayName("GRPC-001：未知代號 → NOT_FOUND")
    void getQuoteNotFound() {
        AtomicReference<Throwable> err = new AtomicReference<>();
        StreamObserver<QuoteReply> obs = new StreamObserver<>() {
            @Override
            public void onNext(QuoteReply value) {
            }

            @Override
            public void onError(Throwable t) {
                err.set(t);
            }

            @Override
            public void onCompleted() {
            }
        };
        grpc.getQuote(QuoteRequest.newBuilder().setSymbol("NOPE").build(), obs);
        assertThat(err.get()).isInstanceOf(StatusRuntimeException.class);
    }

    @Test
    @DisplayName("GRPC-002：StreamQuotes 推送 max_ticks 筆")
    void streamQuotes() {
        List<QuoteReply> replies = new ArrayList<>();
        StreamObserver<QuoteReply> obs = new StreamObserver<>() {
            @Override
            public void onNext(QuoteReply value) {
                replies.add(value);
            }

            @Override
            public void onError(Throwable t) {
                throw new AssertionError(t);
            }

            @Override
            public void onCompleted() {
            }
        };
        grpc.streamQuotes(StreamRequest.newBuilder().setSymbol("TSLA").setMaxTicks(3).build(), obs);
        assertThat(replies).hasSize(3);
        assertThat(replies).allMatch(r -> "TSLA".equals(r.getSymbol()));
    }

    @Test
    @DisplayName("GRPC-002：未知代號不呼叫 onNext")
    void streamUnknown() {
        grpc.streamQuotes(StreamRequest.newBuilder().setSymbol("ZZ").setMaxTicks(2).build(), observer);
        verify(observer, never()).onNext(any());
        verify(observer, times(1)).onError(any());
    }
}
