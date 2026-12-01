package com.trading.ws.order;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * 【職責】記憶體訂單實體（非 JPA；Demo 聚焦推播而非持久化）。
 * <p>【技巧】可變狀態欄位由 Service 更新；對外 DTO 用 record 快照。
 */
public class OrderRecord {

    private final String orderId;
    private final String symbol;
    private final OrderSide side;
    private final BigDecimal price;
    private final int quantity;
    private OrderStatus status;
    private int filledQuantity;
    private final Instant createdAt;
    private Instant updatedAt;

    /**
     * @param orderId  訂單 ID
     * @param symbol   代號
     * @param side     方向
     * @param price    限價
     * @param quantity 數量
     */
    public OrderRecord(String orderId, String symbol, OrderSide side, BigDecimal price, int quantity) {
        this.orderId = orderId;
        this.symbol = symbol;
        this.side = side;
        this.price = price;
        this.quantity = quantity;
        this.status = OrderStatus.ACCEPTED;
        this.filledQuantity = 0;
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getSymbol() {
        return symbol;
    }

    public OrderSide getSide() {
        return side;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public int getFilledQuantity() {
        return filledQuantity;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    /**
     * 更新成交進度與狀態。
     */
    public void applyFill(int filledQty, OrderStatus newStatus) {
        this.filledQuantity = filledQty;
        this.status = newStatus;
        this.updatedAt = Instant.now();
    }
}
