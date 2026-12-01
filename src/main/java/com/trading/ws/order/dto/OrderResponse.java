package com.trading.ws.order.dto;

import com.trading.ws.order.OrderRecord;
import com.trading.ws.order.OrderSide;
import com.trading.ws.order.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * 【職責】訂單回應／STOMP 推播快照。
 */
public record OrderResponse(
        String orderId,
        String symbol,
        OrderSide side,
        BigDecimal price,
        int quantity,
        int filledQuantity,
        OrderStatus status,
        Instant createdAt,
        Instant updatedAt
) {
    /**
     * 自記憶體訂單轉快照。
     */
    public static OrderResponse from(OrderRecord record) {
        return new OrderResponse(
                record.getOrderId(),
                record.getSymbol(),
                record.getSide(),
                record.getPrice(),
                record.getQuantity(),
                record.getFilledQuantity(),
                record.getStatus(),
                record.getCreatedAt(),
                record.getUpdatedAt());
    }
}
