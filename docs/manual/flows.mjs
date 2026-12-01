/**
 * 【職責】TradingWebSocket 操作手冊劇本（自動截圖＋紅框標註）。
 * 【概念】EOS 機制 5 同埠裁剪；真開埠後 .\docs\run-manual.ps1 重產。
 */

export const meta = {
  title: 'TradingWebSocket 操作手冊',
  subtitle: 'STOMP／WebSocket 即時推播 ＋ gRPC Unary／Streaming 對照（自動截圖）',
  prereq: [
    { item: '網址', value: 'http://localhost:8097/', note: 'Gradle bootRun（勿對 *Application 綠箭頭）' },
    { item: 'gRPC', value: 'localhost:9097', note: '瀏覽器改打 REST 對照同一 QuoteService' },
    { item: '驗證', value: 'check.ps1', note: '單元＋整合不進本手冊' }
  ]
};

export const chapters = [
  { id: 'start', title: '開始：Demo 入口' },
  { id: 'stomp', title: 'STOMP：連線、ping、行情' },
  { id: 'trade', title: '下單推播與 gRPC 對照' }
];

export const outcomes = [
  { key: 'connected', label: 'STOMP CONNECTED', step: 'connect', tone: 'ok' },
  { key: 'order', label: '下單 ACCEPTED＋推播', step: 'order', tone: 'ok' }
];

export const steps = [
  {
    id: 'overview',
    chapter: 'start',
    title: '首頁全貌：Demo 入口與四區塊',
    shot: 'full',
    async run({ ui }) {
      await ui.open();
    },
    callouts: [
      { sel: '[data-eos-demo-entry="true"]', text: 'Demo 入口：health／Swagger／Runner' },
      { sel: '[data-testid="nav-manual"]', text: '操作手冊：開啟本截圖教學' },
      { sel: '[data-testid="btn-connect"]', text: 'STOMP 連線熱區（獨立 hover）' },
      { sel: '[data-testid="btn-order"]', text: '下單 BUY → REST＋STOMP 狀態推播' }
    ],
    purpose: '一頁看懂：上面教學捷徑，下面四塊分別練連線、行情、下單、gRPC 對照。',
    ops: ['開啟 http://localhost:8097/', '確認 health UP', '需要對照時點「操作手冊」'],
    expect: '首頁載入；Demo 入口與四張卡片可見。',
    cases: ['DASH-001'],
    api: 'GET /actuator/health',
    traceKey: null
  },
  {
    id: 'connect',
    chapter: 'stomp',
    title: '連線 /ws → CONNECTED',
    shot: 'full',
    async run({ ui, state }) {
      await ui.connectStomp();
      state.connected = true;
    },
    callouts: [
      { sel: '[data-testid="btn-connect"]', text: '連線 /ws（SockJS＋STOMP）' },
      { sel: '#ws-badge', text: '狀態徽章應為 CONNECTED' },
      { sel: '[data-testid="sub-quotes"]', text: '訂閱 /topic/quotes（獨立框）' },
      { sel: '[data-testid="sub-pong"]', text: '訂閱 /topic/pong（獨立框）' }
    ],
    purpose: '握手成功後才可訂閱主題與送 /app/ping。',
    ops: ['按「連線 /ws」', '確認徽章變成 CONNECTED'],
    expect: 'ws-badge = CONNECTED；行情表開始有 tick。',
    cases: ['WS-001'],
    api: 'WS /ws（SockJS）',
    traceKey: 'ws-connect'
  },
  {
    id: 'ping',
    chapter: 'stomp',
    title: '送 /app/ping → /topic/pong',
    shot: 'full',
    async run({ ui }) {
      await ui.ping();
    },
    callouts: [
      { sel: '[data-testid="btn-ping"]', text: '送 /app/ping' },
      { sel: '[data-testid="order-log"]', text: '日誌出現 pong ← …' }
    ],
    purpose: '雙向確認：客戶端送訊、Broker 回 pong。',
    ops: ['按「送 /app/ping」', '看左側／訂單 log 的 pong'],
    expect: 'order-log 含 pong。',
    cases: ['WS-002'],
    api: 'STOMP SEND /app/ping → /topic/pong',
    traceKey: 'ws-ping'
  },
  {
    id: 'tick',
    chapter: 'stomp',
    title: 'REST 觸發 tick 並看行情表',
    shot: 'full',
    async run({ ui, state }) {
      state.tick = await ui.tickQuote();
    },
    callouts: [
      { sel: '[data-testid="btn-tick"]', text: 'REST POST …/tick 並 STOMP 廣播' },
      { sel: '#quote-body', text: '即時行情表更新 bid/ask/last' }
    ],
    purpose: '不必等排程：REST 觸發也能推到 /topic/quotes。',
    ops: ['選代號', '按「REST 觸發 tick」', '看行情表'],
    expect: (s) => `pushed=${s.tick?.pushed ?? true}；表格有該代號列。`,
    cases: ['WS-003', 'QUOTE-001'],
    api: 'POST /api/v1/quotes/{symbol}/tick',
    traceKey: 'quote-tick'
  },
  {
    id: 'hover',
    chapter: 'stomp',
    title: 'hover 獨立熱區：呼叫鏈提示',
    shot: 'full',
    keepScroll: true,
    async run({ ui }) {
      await ui.hover('[data-testid="btn-connect"]');
    },
    callouts: [
      { sel: '[data-testid="btn-connect"]', text: '獨立 trace 框（連線）' },
      { sel: '[data-testid="trace-tip"]', text: 'tooltip：入口＋方法鏈中文' }
    ],
    purpose: '切換不同框應亮不同呼叫鏈，不能整卡都像第一個。',
    ops: ['滑鼠移到「連線 /ws」框', '確認 tip 顯示 ws-connect 鏈'],
    expect: '出現 trace-tip；內容含 WebSocketConfig。',
    cases: ['DASH-001'],
    api: '—（前端 code-trace.json）',
    traceKey: 'ws-connect'
  },
  {
    id: 'order',
    chapter: 'trade',
    title: '下單 BUY：ACCEPTED → STOMP 狀態',
    shot: 'full',
    async run({ ui, state }) {
      state.order = await ui.placeOrder({ quantity: 3 });
    },
    callouts: [
      { sel: '[data-testid="btn-order"]', text: '下單 BUY（REST）' },
      { sel: '[data-trace="order-topic"]', text: '訂閱 /topic/orders/{id}' },
      { sel: '[data-testid="order-log"]', text: 'ACCEPTED／PARTIAL／FILLED 推播' }
    ],
    purpose: 'REST 只回首響；後續生命週期靠 STOMP 推播。',
    ops: ['確認已連線', '按「下單 BUY」', '讀 order-log'],
    expect: (s) => `orderId=${s.order?.orderId ?? '?'}；log 含 ACCEPTED。`,
    cases: ['ORDER-001'],
    api: 'POST /api/v1/orders → 201；STOMP /topic/orders/{id}',
    traceKey: 'order-place'
  },
  {
    id: 'grpc-rest',
    chapter: 'trade',
    title: 'gRPC 對照：REST 取最新價',
    shot: 'full',
    async run({ ui, state }) {
      state.quote = await ui.restQuote();
    },
    callouts: [
      { sel: '[data-trace="grpc-unary"]', text: 'gRPC Unary GetQuote :9097（服務間）' },
      { sel: '[data-trace="grpc-stream"]', text: 'gRPC Server Streaming' },
      { sel: '[data-testid="btn-rest-quote"]', text: '瀏覽器改打 REST＝同源 QuoteService' },
      { sel: '[data-testid="grpc-log"]', text: '回傳 JSON 行情' }
    ],
    purpose: '瀏覽器不能直連原生 gRPC；用 REST 對照同一領域服務。',
    ops: ['按「GET 最新價」', '看 grpc-log'],
    expect: (s) => `symbol=${s.quote?.symbol ?? '?'}；last 有值。`,
    cases: ['GRPC-001', 'QUOTE-001'],
    api: 'GET /api/v1/quotes/{symbol}（對照 gRPC GetQuote）',
    traceKey: 'quote-rest'
  }
];
