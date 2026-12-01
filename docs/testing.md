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

## Performance

N/A（無 SLA；練習倉聚焦協定對照）。

## Runtime Smoke

見 `docs/run-api-smoke.ps1`、`docs/run-ui-smoke.ps1`、`docs/run-release-gate.ps1`。
