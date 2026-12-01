/**
 * 【職責】TradingWebSocket hover 呼叫鏈純函式（對齊 TradingProtection／FinTechDemo buildTrace）。
 * 【概念】唯一對照表 code-trace.json；支援 HTTP／WS／STOMP／GRPC／SCHEDULED。
 */
export const ACTION_TRACE_KEYS = [
  'ws-connect', 'ws-disconnect', 'ws-ping', 'ws-pong',
  'quote-topic', 'quote-tick', 'quote-rest',
  'order-place', 'order-topic',
  'grpc-unary', 'grpc-stream'
];

export function expectedTraceKeys() {
  return [...ACTION_TRACE_KEYS];
}

export function layerOf(simpleName) {
  if (simpleName.endsWith('Controller')) return 'Controller';
  if (simpleName.includes('Config')) return 'Config';
  if (simpleName.includes('Grpc')) return 'gRPC';
  if (simpleName.includes('Scheduler')) return 'Scheduler';
  if (simpleName.includes('Push')) return 'Push';
  if (simpleName.endsWith('Service')) return 'Service';
  return 'Domain';
}

export function formatRef(ref) {
  const [fqcn, method] = String(ref).split('#');
  const simple = fqcn.slice(fqcn.lastIndexOf('.') + 1);
  return { ref, label: simple + '.' + method, layer: layerOf(simple) };
}

const ENTRY_ZH = {
  HTTP: 'HTTP', KAFKA: 'Kafka', SCHEDULED: '排程',
  WS: 'WS', STOMP: 'STOMP', GRPC: 'gRPC', NONE: '無路徑'
};

/** 與 Java／EOS entryKey 同規則 */
export function entryKey(e) {
  if (!e || !e.kind || e.kind === 'NONE') return null;
  if (e.kind === 'KAFKA') return e.kind + ' ' + e.topic;
  if (e.kind === 'SCHEDULED') return e.kind + ' ' + (e.property ?? e.every);
  const detail = [e.method, e.path].filter(Boolean).join(' ');
  return detail ? e.kind + ' ' + detail : null;
}

export function buildTrace(traces, key, glossary = {}) {
  const t = key && traces ? traces[key] : null;
  if (!t || Array.isArray(t)) return null;
  const e = t.entry || { kind: 'NONE' };
  let entry = '目前沒有程式路徑';
  if (e.kind === 'HTTP' || e.kind === 'WS' || e.kind === 'STOMP' || e.kind === 'GRPC') {
    entry = [e.method, e.path].filter(Boolean).join(' ');
  } else if (e.kind === 'KAFKA') entry = 'topic ' + e.topic;
  else if (e.kind === 'SCHEDULED') entry = '@Scheduled（${' + (e.every || e.property) + '}）';
  const methods = glossary.methods || {};
  return {
    key,
    kind: e.kind,
    kindZh: ENTRY_ZH[e.kind] ?? e.kind,
    entry,
    entryZh: (glossary.entries || {})[entryKey(e)] || '',
    zh: t.zh ?? '',
    steps: (t.chain || []).map((ref) => ({ ...formatRef(ref), zh: methods[ref] || '' }))
  };
}
