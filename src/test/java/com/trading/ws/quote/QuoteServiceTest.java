package com.trading.ws.quote;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * QUOTE-001／WS 共用行情服務單元測試。
 */
@DisplayName("QuoteService 單元")
class QuoteServiceTest {

    private final QuoteService service = new QuoteService("AAPL,TSLA,2330");

    @Test
    @DisplayName("QUOTE-001：listSymbols 含預設代號")
    void listSymbols() {
        assertThat(service.listSymbols()).containsExactly("AAPL", "TSLA", "2330");
    }

    @Test
    @DisplayName("QUOTE-001：getLatest 回傳合理 bid/ask/last")
    void getLatest() {
        QuoteTick tick = service.getLatest("aapl");
        assertThat(tick.symbol()).isEqualTo("AAPL");
        assertThat(tick.last()).isPositive();
        assertThat(tick.ask()).isGreaterThanOrEqualTo(tick.bid());
    }

    @Test
    @DisplayName("未知代號 → IllegalArgumentException")
    void unknownSymbol() {
        assertThatThrownBy(() -> service.getLatest("ZZZZ"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("未知代號");
    }

    @Test
    @DisplayName("nextTick 會推進價格")
    void nextTickAdvances() {
        QuoteTick a = service.getLatest("TSLA");
        QuoteTick b = service.nextTick("TSLA");
        assertThat(b.tsEpochMs()).isGreaterThanOrEqualTo(a.tsEpochMs());
        assertThat(b.last()).isPositive();
    }
}
