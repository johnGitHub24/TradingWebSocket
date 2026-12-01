# TradingWebSocket 規格書

## 1. 定位

學習／練習倉：對照 **瀏覽器即時通道（WebSocket + STOMP）** 與 **服務間 RPC／串流（gRPC Unary + Server Streaming）**。

- 同埠 Vue／靜態 Demo（:8097）
- 模擬行情推播 + 訂單狀態推播
- gRPC Quote 服務（:9097）；瀏覽器以 REST 對照同一 `QuoteService`

## 2. 協定地圖

> **名詞解釋（STOMP／SockJS／Unary…）：** [`docs/名詞小辭典.md`](docs/名詞小辭典.md)（HTML：`docs/glossary.html`；Demo：`/docs/glossary.html`）。

| 通道 | 端點 | 用途 |
|------|------|------|
| STOMP/WS | `/ws`（SockJS） | 訂閱 `/topic/quotes`、`/topic/orders/{id}`、`/topic/pong` |
| STOMP App | `/app/ping`、`/app/quote/request` | 客戶端送訊 |
| REST | `/api/v1/quotes/**`、`/api/v1/orders` | 查價／下單／觸發 tick |
| gRPC | `QuoteGrpc.GetQuote` / `StreamQuotes` | Unary／Server Streaming |

## 3. 技術棧

| 層 | 選型 |
|----|------|
| 語言 | Java 21 |
| 框架 | Spring Boot 3.2 |
| 即時 | spring-boot-starter-websocket（STOMP） |
| RPC | net.devh gRPC + protobuf |
| 儲存 | 記憶體（ConcurrentHashMap；無 JPA） |
| 埠 | HTTP **8097** · gRPC **9097** |

## 4. 核心不變量

1. REST／STOMP／gRPC 行情皆來自同一 `QuoteService`
2. 訂單狀態變更必經 `OrderPushService` 推播（若客戶已訂閱）
3. 未知代號：REST 400、gRPC `NOT_FOUND`

## 5. 非目標

- 真實交易所／Level-2、Kafka、JWT、多服務、gRPC-Web、Bidi Streaming

## 6. 驗證

- `.\scripts\check.ps1` → unit + integration
- Demo-ready：`bootRun` → `docs/run-release-gate.ps1`
- Case：見 `docs/testing.md`
