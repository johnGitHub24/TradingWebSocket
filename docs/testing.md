# TradingWebSocket — 測試

## 入口

| 層 | 指令 |
|----|------|
| Unit + Integration | `.\scripts\check.ps1` |
| Runtime Smoke | `bootRun` 後 `.\docs\run-release-gate.ps1` |
| UI Smoke | http://localhost:8097/test/runner.html |

## Case 一覽（單元 ↔ 整合成對）

| Case ID | 單元 | 整合 | 行為 |
|---------|------|------|------|
| QUOTE-001 | `QuoteServiceTest` | `OrderQuoteIntegrationTest` | 取價／未知代號 |
| ORDER-001 | `OrderServiceTest` | `OrderQuoteIntegrationTest` | 下單 ACCEPTED + 推播 |
| ORDER-002 | （find 於服務） | `OrderQuoteIntegrationTest` | 查單／404 |
| WS-002 | （訊息映射） | UI／手動 | `/app/ping` → `/topic/pong` |
| WS-003 | — | REST tick + UI | 觸發 `/topic/quotes` |
| GRPC-001 | `QuoteGrpcServiceTest` | `QuoteGrpcIntegrationTest` | Unary GetQuote |
| GRPC-002 | `QuoteGrpcServiceTest` | `QuoteGrpcIntegrationTest` | Server Streaming |
| DASH-001 | — | `CodeTraceMapTest` + UI | code-trace 防漂移 |
| STORY-001 | `StoryCodeMapTest` | —（unit-layer-only：純靜態資源與反射，不需啟動 Spring） | `story-code.json`（首頁「▼ 重點程式」，6 組、前端 `doc:fe-*`）雙向對齊：頁面每個 `data-ref`／`data-peek` 都有說明；每筆說明都對得到頁面，Java 類別／方法真實存在，`flow`（Mermaid）與 `cases` 結構正確 |

## Performance

N/A（無 SLA；練習倉聚焦協定對照）。

## Runtime Smoke

見 `docs/run-api-smoke.ps1`、`docs/run-ui-smoke.ps1`、`docs/run-release-gate.ps1`。
