# TradingWebSocket — 專案規則（薄）

繼承：EngineeringOS eos-minimal @ **0.1.29**
公版：`EngineeringOS/eos-minimal/`
權威規格：[TradingWebSocket-SPEC.md](TradingWebSocket-SPEC.md)

## EOS 採用模式
- eos-adoption: demo-ready-full
- demo-presentation: off # 功能層必做已齊；改 docs/eos-demo.profile.json 為 on 可啟 SVP／同埠報告

## 與公版差異

- Backend port: **8097**（gRPC **9097**）
- Framework: Spring Boot 3.2 · Java 21 · WebSocket/STOMP · gRPC（protobuf）
- DB: 無（in-memory）
- optional-frontend: **yes**（同埠靜態 `src/main/resources/static/`）
- 驗證入口：`.\scripts\check.ps1`（`gradlew check`＝unit + integration）
- 本機 Demo：IntelliJ／Gradle `bootRun`（**勿**對 `*Application` 綠箭頭）→ http://localhost:8097/
- IntelliJ：`.\scripts\fix-intellij-run.ps1` → Run 選 **TradingWebSocketApplication**／**bootRun (Gradle)**；見 [`docs/IntelliJ-IDE-啟動設定.md`](docs/IntelliJ-IDE-啟動設定.md)
- **Graph／Loop：** `docs/graph-routing.md`（單 Agent → `EOS-GRAPH=N/A`）
- **Demo-ready：** `bootRun` 後 `.\docs\run-release-gate.ps1`；UI Smoke `/test/runner.html`
- Docs standard：`knowledge/documentation.md`
- 無 Security → 無 `docs/驗證設計.md`；無 DB → 無 `docs/資料庫設計.md`

## 本專案專屬

- Domain: STOMP 行情／訂單推播；gRPC Unary + Server Streaming 行情
- Case：QUOTE-001、ORDER-001／002、WS-001～003、GRPC-001／002、DASH-001（單元+整合成對）
- hover 呼叫鏈：`static/code-trace.json`
- **重點程式（學習加速 · 必做）：** 首頁「範例 ⇄ 程式 對照」每列「▼ 重點程式」（流程圖＋程式＋案例表＋補充，含前端 `doc:fe-*`）；內容唯一來源 `static/story-code.json`；改方法／按鈕名要同步 `index.html` 的 `data-ref`／`data-peek`（STORY-001 `StoryCodeMapTest` 守護）
- **操作手冊（截圖 · 機制 5 · 必做）：** `docs/manual/`；`bootRun` 後 `.\docs\run-manual.ps1` → `/manual/`
- 架構：`docs/architecture.md`；測試：`docs/testing.md`
- API：[API規格書.md](API規格書.md)

## 註解深度
- comment_verbosity: **detailed**
- 權威：`EngineeringOS/eos-minimal/knowledge/comments.md` §0／§3b（eos-minimal @ 0.1.29）
- 結構：【職責】【技巧】【概念】；簡單 getter 可併入類別說明

## Git Remote
- 帳號：`johnGitHub24`；一專案一 repo
- 規範：`EngineeringOS/eos-minimal/knowledge/專案上船-GitHub.md`

## 回寫

問題與公版改善建議 → `EngineeringOS/eos-minimal/feedback/SYNC_LOG.md`
