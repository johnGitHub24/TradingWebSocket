package com.trading.ws.quote;

import com.trading.ws.push.QuotePushService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 【職責】REST 行情查詢與手動觸發推播（對照 STOMP／gRPC 同一 {@link QuoteService}）。
 * <p>【技巧】{@code POST /tick} 方便 API Smoke／UI 不必等排程。
 */
@RestController
@RequestMapping("/api/v1/quotes")
public class QuoteController {

    private final QuoteService quoteService;
    private final QuotePushService quotePushService;

    /**
     * @param quoteService     行情
     * @param quotePushService STOMP 推播
     */
    public QuoteController(QuoteService quoteService, QuotePushService quotePushService) {
        this.quoteService = quoteService;
        this.quotePushService = quotePushService;
    }

    /**
     * QUOTE-001：列出代號。
     */
    @GetMapping
    public List<String> listSymbols() {
        return quoteService.listSymbols();
    }

    /**
     * QUOTE-001：讀取最新價。
     */
    @GetMapping("/{symbol}")
    public QuoteTick get(@PathVariable String symbol) {
        return quoteService.getLatest(symbol);
    }

    /**
     * WS-003 輔助：推進一 tick 並廣播（REST 觸發 STOMP）。
     */
    @PostMapping("/{symbol}/tick")
    public ResponseEntity<Map<String, Object>> tickAndPush(@PathVariable String symbol) {
        QuoteTick tick = quoteService.nextTick(symbol);
        quotePushService.push(tick);
        return ResponseEntity.ok(Map.of(
                "pushed", true,
                "topic", QuotePushService.TOPIC_QUOTES,
                "tick", tick));
    }
}
