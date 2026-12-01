package com.trading.ws.push;

import com.trading.ws.order.dto.OrderResponse;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

/**
 * 【職責】將訂單狀態推至 {@code /topic/orders/{orderId}}。
 * <p>【技巧】每位訂閱者只收自己的訂單主題，降低噪音。
 * <p>【概念】伺服器主動推狀態，避免前端輪詢。
 */
@Service
public class OrderPushService {

    public static final String TOPIC_ORDERS_PREFIX = "/topic/orders/";

    private final SimpMessagingTemplate messagingTemplate;

    /**
     * @param messagingTemplate Spring STOMP 範本
     */
    public OrderPushService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    /**
     * 推播單一訂單快照。
     */
    public void push(OrderResponse order) {
        messagingTemplate.convertAndSend(TOPIC_ORDERS_PREFIX + order.orderId(), order);
    }
}
