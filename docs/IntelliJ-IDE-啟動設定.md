# IntelliJ 啟動 TradingWebSocket

> 權威：EngineeringOS `eos-minimal/knowledge/intellij-bootRun-portable.md`

## 使用

Run 下拉選 **TradingWebSocketApplication** 或 **bootRun (Gradle)** — 兩者皆為 Gradle **`bootRun`**，不是 `java.exe + idea_rt.jar`。

啟動後：

- Demo：http://localhost:8097/
- gRPC：`localhost:9097`（`QuoteGrpc`）

## 必要設定（一次）

1. **File → Open** 專案**根目錄** `TradingWebSocket`（有 `build.gradle`／`gradlew.bat` 那層）
2. **File → Project Structure → Project SDK** = JDK **21**
3. **Settings → Build, Execution, Deployment → Build Tools → Gradle**
   - **Build and run using:** **Gradle**
   - **Run tests using:** **Gradle**
   - **Gradle JVM:** Project SDK
4. 點 **Gradle Sync**（大象圖示／Reload）— 會產生 protobuf 原始碼
5. 執行一次（產生本機 Run Config）：

```powershell
.\scripts\fix-intellij-run.ps1
```

6. 右上角 Run 下拉選 **TradingWebSocketApplication** 或 **bootRun (Gradle)** → 按 ▶

## 找不到 Run 按鈕時

| 狀況 | 做法 |
|------|------|
| 開錯目錄 | 必須開專案根，不是 `src` 或 workspace 父目錄 |
| 沒有 Gradle 工具窗 | View → Tool Windows → **Gradle** → `Tasks` → `application` → **bootRun** 雙擊 |
| Run 下拉是空的 | 跑 `.\scripts\fix-intellij-run.ps1` 後再 Sync |
| 只看到 Spring Boot 綠箭頭 | **不要**對 `*Application.java` 按綠箭；改用 Gradle bootRun |
| 紅字找不到 `QuoteGrpcGrpc` | 先 Sync／或終端 `.\gradlew.bat generateProto classes` 再 Sync |

## 0xC0000005 / idea_rt.jar

1. **Run → Edit Configurations…** → 刪除 **Spring Boot** 類型的設定（保留 **Gradle** 同名項）
2. 再跑 `.\scripts\fix-intellij-run.ps1`

## 埠占用

```powershell
netstat -ano | findstr ":8097"
Stop-Process -Id <PID> -Force
```

## Loop Engineering（本倉閘門）

```text
Plan → Work → Review(check) → Release(Smoke)
```

| 步驟 | 指令／動作 |
|------|------------|
| Work 驗證 | `.\scripts\check.ps1` |
| 真開埠 | IntelliJ **TradingWebSocketApplication**（Gradle bootRun） |
| Release | bootRun UP 後 `.\docs\run-release-gate.ps1 -SkipCheck` |
| Graph | 單 Agent → `docs/graph-routing.md` 標 `EOS-GRAPH=N/A` |
