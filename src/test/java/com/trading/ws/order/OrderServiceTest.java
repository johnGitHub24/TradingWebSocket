package com.trading.ws.order;

import com.trading.ws.order.dto.OrderRequest;
import com.trading.ws.order.dto.OrderResponse;
import com.trading.ws.push.OrderPushService;
import com.trading.ws.quote.QuoteService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * ORDER-001 單元：下單 ACCEPTED 並觸發推播。
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("OrderService 單元")
class OrderServiceTest {

    @Mock
    private QuoteService quoteService;

    @Mock
    private OrderPushService orderPushService;

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(quoteService, orderPushService);
    }

    @Test
    @DisplayName("ORDER-001：place → ACCEPTED 並 push")
    void placeAccepted() {
        when(quoteService.isKnownSymbol("AAPL")).thenReturn(true);

        OrderResponse res = orderService.place(new OrderRequest(
                "AAPL", OrderSide.BUY, new BigDecimal("190.00"), 10));

        assertThat(res.status()).isEqualTo(OrderStatus.ACCEPTED);
        assertThat(res.orderId()).startsWith("ORD-");
        ArgumentCaptor<OrderResponse> captor = ArgumentCaptor.forClass(OrderResponse.class);
        verify(orderPushService, atLeastOnce()).push(captor.capture());
        assertThat(captor.getAllValues().get(0).status()).isEqualTo(OrderStatus.ACCEPTED);
    }

    @Test
    @DisplayName("未知代號 → 拒絕")
    void rejectUnknown() {
        when(quoteService.isKnownSymbol("ZZ")).thenReturn(false);
        assertThatThrownBy(() -> orderService.place(new OrderRequest(
                "ZZ", OrderSide.BUY, new BigDecimal("1"), 1)))
                .isInstanceOf(IllegalArgumentException.class);
        verify(orderPushService, org.mockito.Mockito.never()).push(any());
    }
}
