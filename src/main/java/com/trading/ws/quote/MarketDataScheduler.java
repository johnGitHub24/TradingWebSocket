package com.trading.ws.quote;

import com.trading.ws.push.QuotePushService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 【職責】定時為各代號產生 tick 並經 STOMP 廣播。
 * <p>【技巧】{@code fixedDelayString} 讀設定；測試 profile 拉長間隔避免干擾。
 * <p>【概念】模擬交易所行情泵，讓 Demo 無需外部行情源。
 */
@Component
public class MarketDataScheduler {

    private final QuoteService quoteService;
    private final QuotePushService quotePushService;

    /**
     * @param quoteService     行情服務
     * @param quotePushService STOMP 推播
     */
    public MarketDataScheduler(QuoteService quoteService, QuotePushService quotePushService) {
        this.quoteService = quoteService;
        this.quotePushService = quotePushService;
    }

    /**
     * 週期推進並廣播所有代號。
     */
    @Scheduled(fixedDelayString = "${trading.market.tick-interval-ms:1000}")
    public void publishTicks() {
        for (String symbol : quoteService.listSymbols()) {
            QuoteTick tick = quoteService.nextTick(symbol);
            quotePushService.push(tick);
        }
    }
}
