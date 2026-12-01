package com.trading.ws.websocket;

import com.trading.ws.push.QuotePushService;
import com.trading.ws.quote.QuoteService;
import com.trading.ws.quote.QuoteTick;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

import java.util.Locale;
import java.util.Map;

/**
 * 【職責】處理客戶端 STOMP 送往 {@code /app/*} 的訊息。
 * <p>【技巧】{@code @MessageMapping("ping")} 對應目的地 {@code /app/ping}；回 {@code /topic/pong}。
 * <p>【概念】雙向：客戶端可請求「立刻給一筆行情」，不全靠排程。
 */
@Controller
public class AppMessageController {

    private final QuoteService quoteService;
    private final QuotePushService quotePushService;

    /**
     * @param quoteService     行情
     * @param quotePushService 推播（可選同步廣播）
     */
    public AppMessageController(QuoteService quoteService, QuotePushService quotePushService) {
        this.quoteService = quoteService;
        this.quotePushService = quotePushService;
    }

    /**
     * WS-002：心跳／連線確認。
     */
    @MessageMapping("ping")
    @SendTo("/topic/pong")
    public Map<String, Object> ping(Map<String, String> body) {
        String echo = body == null ? "" : body.getOrDefault("echo", "pong");
        return Map.of("echo", echo, "ts", System.currentTimeMillis());
    }

    /**
     * 客戶端請求指定代號立刻推一筆行情到 {@code /topic/quotes}。
     */
    @MessageMapping("quote/request")
    public void requestQuote(Map<String, String> body) {
        String symbol = body == null ? "AAPL" : body.getOrDefault("symbol", "AAPL");
        symbol = symbol.toUpperCase(Locale.ROOT);
        QuoteTick tick = quoteService.nextTick(symbol);
        quotePushService.push(tick);
    }
}
