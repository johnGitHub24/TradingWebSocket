package com.trading.ws.push;

import com.trading.ws.quote.QuoteTick;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

/**
 * 【職責】將行情 tick 廣播至 STOMP {@code /topic/quotes}。
 * <p>【技巧】依賴 {@link SimpMessagingTemplate}；payload 為 JSON 序列化的 {@link QuoteTick}。
 * <p>【概念】排程／REST 觸發都走同一推播出口，前端只訂閱主題即可。
 */
@Service
public class QuotePushService {

    public static final String TOPIC_QUOTES = "/topic/quotes";

    private final SimpMessagingTemplate messagingTemplate;

    /**
     * @param messagingTemplate Spring STOMP 範本
     */
    public QuotePushService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    /**
     * 廣播一筆行情。
     */
    public void push(QuoteTick tick) {
        messagingTemplate.convertAndSend(TOPIC_QUOTES, tick);
    }
}
