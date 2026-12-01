# TradingWebSocket — 架構

## 一句話

同一行情領域服務，分別經 **STOMP（瀏覽器）**、**REST**、**gRPC（服務間）** 出口；訂單以 REST 建單、STOMP 推狀態。

## 名詞小辭典（本倉）

> **獨立入口（較好找）：** [`名詞小辭典.md`](名詞小辭典.md)／[`glossary.html`](glossary.html) · Demo：`/docs/glossary.html`

| 名詞 | 全名／白話 |
|------|------------|
| **WebSocket** | 瀏覽器與伺服器之間的**長連線**；連上後雙方都能主動推資料（不像一般 HTTP 只能「問一次答一次」）。 |
| **STOMP** | **S**imple **T**ext **O**riented **M**essaging **P**rotocol（簡易文字導向訊息協定）。跑在 WebSocket **之上**的「訊息語意」：用目的地訂閱／發送（如 `/topic/quotes`、`/app/ping`），不必自己發明影格格式。本倉＝**STOMP over WebSocket**。 |
| **SockJS** | 瀏覽器連 `/ws` 時的**傳輸相容層**；優先走真 WebSocket，舊環境可降級。本倉握手端點：`/ws`。 |
| **/topic/*** | **訂閱／廣播**目的地前綴（伺服器推給所有訂閱者）。例：`/topic/quotes`、`/topic/pong`、`/topic/orders/{id}`。 |
| **/app/*** | **客戶端送進應用**的目的地前綴（對應 `@MessageMapping`）。例：送 `/app/ping`。 |
| **SimpleBroker** | Spring 內建的**簡易訊息仲介**（記憶體），負責把訊息轉到 `/topic/*`；教學倉不必外掛 Rabbit／Kafka。 |
| **SimpMessagingTemplate** | 後端 Java 主動往 STOMP 目的地**推一筆**的 API（行情 tick、訂單狀態）。 |
| **REST** | 常見 HTTP API 風格（GET／POST…）；本倉用來取價、觸發 tick、下單首響，方便 Swagger／Smoke。 |
| **gRPC** | Google 的 **RPC** 框架（預設 HTTP/2＋**protobuf**）；適合**服務對服務**，瀏覽器通常不直連原生 gRPC。本倉埠 `:9097`。 |
| **protobuf** | **Protocol Buffers**：gRPC 用的二進制契約（`.proto` 定義訊息與方法）。 |
| **Unary** | gRPC **一元呼叫**：一次請求 → 一次回應（對照 REST GET 最新價）。本倉：`GetQuote`。 |
| **Server Streaming** | gRPC **伺服器串流**：一次請求 → 服務端連續多筆回應（對照 STOMP 連續推 tick）。本倉：`StreamQuotes`。 |
| **tick** | 一筆行情更新（含 bid／ask／last 等）；排程或 `POST …/tick` 觸發後經 STOMP／gRPC 推出。 |
| **bid／ask／last** | 買價／賣價／最新成交價（本倉模擬欄位）。 |
| **ACCEPTED → PARTIAL → FILLED** | 訂單狀態：已接受 → 部分成交 → 全部成交；REST 多半只回首響 ACCEPTED，後續靠 STOMP 推播。 |

> 層次記法：**傳輸**＝WebSocket（＋SockJS）→ **訊息語意**＝STOMP → **目的地**＝`/topic`／`/app`。  
> **gRPC** 是另一條出口（服務間），與瀏覽器 STOMP **並列**，不是取代關係。

## 元件

```
Browser ──SockJS/STOMP──► /ws ──► SimpleBroker (/topic/*)
   │                              ▲
   └──REST──► Controllers ──► Services ──► PushServices
                              │
gRPC Client ──► QuoteGrpcService ─┘
```

| 套件 | 職責 |
|------|------|
| `quote` | 模擬行情、排程 tick |
| `order` | 記憶體訂單與成交模擬 |
| `push` | `SimpMessagingTemplate` 推播 |
| `websocket` | `@MessageMapping` 應用訊息 |
| `grpc` | protobuf 適配 |
| `config` | STOMP／OpenAPI／StartupInfo |

## 與其他倉關係

- FinTechDemo：刻意不做 WebSocket 行情 → 本倉補齊
- SpringBootDemo：STOMP／gRPC 片段參考；本倉做成可 `check` 的完整練習倉
