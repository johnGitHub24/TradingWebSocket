package com.trading.ws.order;

import com.trading.ws.order.dto.OrderRequest;
import com.trading.ws.order.dto.OrderResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 【職責】REST 下單／查單入口；狀態後續由 STOMP 推播。
 * <p>【概念】Controller 只轉接；成交模擬與推播在 {@link OrderService}。
 */
@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderService orderService;

    /**
     * @param orderService 訂單服務
     */
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /**
     * ORDER-001：建立訂單，回傳 ACCEPTED。
     */
    @PostMapping
    public ResponseEntity<OrderResponse> place(@Valid @RequestBody OrderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.place(request));
    }

    /**
     * ORDER-002：依 ID 查單。
     */
    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponse> get(@PathVariable String orderId) {
        return orderService.find(orderId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
