package com.trading.ws.order.dto;

import com.trading.ws.order.OrderSide;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * 【職責】下單請求 DTO（Bean Validation）。
 */
public record OrderRequest(
        @NotBlank String symbol,
        @NotNull OrderSide side,
        @NotNull @DecimalMin("0.01") BigDecimal price,
        @Min(1) int quantity
) {
}
