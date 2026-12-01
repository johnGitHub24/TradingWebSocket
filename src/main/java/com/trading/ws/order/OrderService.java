package com.trading.ws.order;

import com.trading.ws.order.dto.OrderRequest;
import com.trading.ws.order.dto.OrderResponse;
import com.trading.ws.push.OrderPushService;
import com.trading.ws.quote.QuoteService;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 【職責】下單、查單、模擬部分／全部成交，並透過 STOMP 推播狀態。
 * <p>【技巧】接受後非同步推進 PARTIAL→FILLED（教學用短延遲）；狀態變更一律經 {@link OrderPushService}。
 * <p>【概念】REST 只拿第一次 ACCEPTED；後續生命週期靠 WebSocket 訂閱，對照真實交易台。
 * <p>【邊界】記憶體存放；不落 DB；不呼叫真實撮合。
 */
@Service
public class OrderService {

    private final Map<String, OrderRecord> orders = new ConcurrentHashMap<>();
    private final QuoteService quoteService;
    private final OrderPushService orderPushService;

    /**
     * @param quoteService     驗證代號
     * @param orderPushService STOMP 推播
     */
    public OrderService(QuoteService quoteService, OrderPushService orderPushService) {
        this.quoteService = quoteService;
        this.orderPushService = orderPushService;
    }

    /**
     * 建立訂單並推播 ACCEPTED，再排程模擬成交。
     */
    public OrderResponse place(OrderRequest request) {
        if (!quoteService.isKnownSymbol(request.symbol())) {
            throw new IllegalArgumentException("未知代號: " + request.symbol());
        }
        String id = "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        OrderRecord record = new OrderRecord(
                id,
                request.symbol().trim().toUpperCase(),
                request.side(),
                request.price(),
                request.quantity());
        orders.put(id, record);
        OrderResponse accepted = OrderResponse.from(record);
        orderPushService.push(accepted);
        simulateFillAsync(id);
        return accepted;
    }

    /**
     * 依 ID 查單。
     */
    public Optional<OrderResponse> find(String orderId) {
        OrderRecord record = orders.get(orderId);
        return record == null ? Optional.empty() : Optional.of(OrderResponse.from(record));
    }

    private void simulateFillAsync(String orderId) {
        Thread.startVirtualThread(() -> {
            try {
                Thread.sleep(400);
                applyPartial(orderId);
                Thread.sleep(400);
                applyFilled(orderId);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
    }

    private void applyPartial(String orderId) {
        OrderRecord record = orders.get(orderId);
        if (record == null || record.getStatus() != OrderStatus.ACCEPTED) {
            return;
        }
        int partial = Math.max(1, record.getQuantity() / 2);
        record.applyFill(partial, OrderStatus.PARTIAL);
        orderPushService.push(OrderResponse.from(record));
    }

    private void applyFilled(String orderId) {
        OrderRecord record = orders.get(orderId);
        if (record == null) {
            return;
        }
        if (record.getStatus() != OrderStatus.PARTIAL && record.getStatus() != OrderStatus.ACCEPTED) {
            return;
        }
        record.applyFill(record.getQuantity(), OrderStatus.FILLED);
        orderPushService.push(OrderResponse.from(record));
    }
}
