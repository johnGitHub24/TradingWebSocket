package com.trading.ws.quote;

import java.math.BigDecimal;

/**
 * 【職責】一筆行情 tick（不可變值物件）。
 * <p>【概念】REST／STOMP／gRPC 共用同一領域模型，適配層只做格式轉換。
 */
public record QuoteTick(
        String symbol,
        BigDecimal bid,
        BigDecimal ask,
        BigDecimal last,
        long tsEpochMs
) {
}
