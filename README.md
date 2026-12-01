# TradingWebSocket

練習：**WebSocket + STOMP** 即時推播，與 **gRPC Unary／Server Streaming** 服務間串流對照。

## 名詞小辭典（先看這）

| 開法 | 路徑 |
|------|------|
| **IDE 直接開** | [`docs/名詞小辭典.md`](docs/名詞小辭典.md) 或雙擊 [`docs/glossary.html`](docs/glossary.html) |
| **bootRun 後** | http://localhost:8097/docs/glossary.html （首頁「名詞小辭典」按鈕） |
| 架構內複本 | [`docs/architecture.md`](docs/architecture.md)「名詞小辭典」節 |

**STOMP**＝Simple Text Oriented Messaging Protocol：在 WebSocket 之上用目的地訂閱／發送（如 `/topic/quotes`）。

## 快速開始

```powershell
.\scripts\check.ps1
.\scripts\fix-intellij-run.ps1   # 產生 IntelliJ Gradle bootRun 設定
.\gradlew.bat bootRun             # 或 IntelliJ Run → TradingWebSocketApplication
```

- Demo：http://localhost:8097/
- UI Smoke：http://localhost:8097/test/runner.html
- gRPC：`localhost:9097`（`QuoteGrpc`）
- IntelliJ 排錯：[docs/IntelliJ-IDE-啟動設定.md](docs/IntelliJ-IDE-啟動設定.md)（**勿**對 `*Application` 綠箭頭）

## 文件入口

| 文件 | 說明 |
|------|------|
| [TradingWebSocket-SPEC.md](TradingWebSocket-SPEC.md) | 權威規格 |
| [docs/名詞小辭典.md](docs/名詞小辭典.md) | **STOMP／SockJS／gRPC… 白話表**（HTML：`docs/glossary.html`） |
| [docs/architecture.md](docs/architecture.md) | 架構（含名詞複本） |
| [docs/testing.md](docs/testing.md) | Case／閘門 |
| [API規格書.md](API規格書.md) | REST／STOMP／gRPC |
| [CLAUDE.md](CLAUDE.md) | 薄專案規則 |
| [docs/IntelliJ-IDE-啟動設定.md](docs/IntelliJ-IDE-啟動設定.md) | IntelliJ＝Gradle bootRun |
| [docs/graph-routing.md](docs/graph-routing.md) | Loop／Graph（單 Agent＝N/A） |
| [docs/manual/](docs/manual/) | 截圖操作手冊（機制 5 · 必做；`.\docs\run-manual.ps1`） |

## 練習建議

1. 開首頁 → 連線 `/ws` → 看行情表自動更新  
2. 下單 → 觀察 `order-log` 的 PARTIAL／FILLED  
3. 用整合測或 `grpcurl` 打 `GetQuote`／`StreamQuotes`  
4. hover 區塊看 `code-trace.json` 呼叫鏈  
