# TradingWebSocket — 專案規則（薄）

繼承：EngineeringOS eos-minimal @ **0.1.29**
公版：`EngineeringOS/eos-minimal/`
權威規格：[TradingWebSocket-SPEC.md](TradingWebSocket-SPEC.md)

## EOS 採用模式
- eos-adoption: demo-ready-full
- demo-presentation: off # 可改 eos-demo.profile.json → on

## 與公版差異

- Backend port: **8097** · gRPC **9097**
- Framework: Spring Boot 3.2 · Java 21 · STOMP WebSocket · gRPC
- optional-frontend: **yes**（同埠靜態）
- 驗證入口：`.\scripts\check.ps1`
- 本機 Demo：`bootRun` → http://localhost:8097/
- IntelliJ：`.\scripts\fix-intellij-run.ps1` → **TradingWebSocketApplication**（Gradle bootRun；勿綠箭頭）
- **操作手冊（機制 5 · 必做）：** `bootRun` 後 `.\docs\run-manual.ps1` → `/manual/`


## 本專案專屬

- Domain: 即時行情／訂單推播（STOMP）＋ gRPC Unary／Server Streaming
- Case：見 `docs/testing.md`
- **重點程式（學習加速 · 必做）：** 首頁對照表每列「▼ 重點程式」，內容唯一來源 `static/story-code.json`（含前端 `doc:fe-*`）；改方法／按鈕名要同步 `index.html` 的 `data-ref`／`data-peek`（STORY-001 守護）

## 註解深度
- comment_verbosity: **detailed**

## Git Remote
- 帳號：`johnGitHub24`；一專案一 repo

## 回寫
→ `EngineeringOS/eos-minimal/feedback/SYNC_LOG.md`
