# TradingWebSocket — API 規格書

> **名詞：** STOMP＝WebSocket 上的訊息協定（目的地訂閱／發送）；完整表 → [`docs/名詞小辭典.md`](docs/名詞小辭典.md)。

## REST

### GET /api/v1/quotes

回傳代號陣列，例：`["AAPL","TSLA","2330"]`。

### GET /api/v1/quotes/{symbol}

```json
{ "symbol":"AAPL", "bid":189.90, "ask":190.10, "last":190.00, "tsEpochMs":0 }
```

- 未知代號 → **400** `{ "error":"BAD_REQUEST", "message":"..." }`

### POST /api/v1/quotes/{symbol}/tick

推進一筆 tick 並 STOMP 廣播；回 `{ "pushed":true, "topic":"/topic/quotes", "tick":{...} }`。

### POST /api/v1/orders

```json
{ "symbol":"AAPL", "side":"BUY", "price":190.5, "quantity":10 }
```

- **201** ACCEPTED；之後 PARTIAL／FILLED 經 STOMP `/topic/orders/{orderId}`

### GET /api/v1/orders/{orderId}

- **200** 訂單快照；**404** 不存在

## STOMP

| 方向 | 目的地 | 說明 |
|------|--------|------|
| 握手 | `/ws` | SockJS |
| 訂閱 | `/topic/quotes` | 行情 |
| 訂閱 | `/topic/orders/{id}` | 訂單狀態 |
| 訂閱 | `/topic/pong` | ping 回覆 |
| 送出 | `/app/ping` | `{ "echo":"..." }` |
| 送出 | `/app/quote/request` | `{ "symbol":"AAPL" }` |

## gRPC（:9097）

套件 `trading.quote` · 服務 `QuoteGrpc`

- `GetQuote(QuoteRequest) returns (QuoteReply)` — Unary
- `StreamQuotes(StreamRequest) returns (stream QuoteReply)` — Server Streaming  
  - `max_ticks` 預設 5、上限 50
- 未知代號 → `NOT_FOUND`
