/**
 * 【職責】TradingWebSocket Demo — STOMP 客戶端＋精確 hover 呼叫鏈 tip。
 * 【概念】對照表 /code-trace.json；tip＝入口徽章＋Controller／Service 中文（對齊 TradingProtection）。
 */
import { buildTrace } from './ws-trace.js';

const quotes = new Map();
let stompClient = null;
let orderSub = null;
let tipEl = null;
let hideTimer = null;
let currentEl = null;
let activeTraceKey = null;
let traces = null;
let glossary = {};

const $ = (id) => document.getElementById(id);
const orderLog = $('order-log');
const grpcLog = $('grpc-log');

function append(el, line) {
  el.textContent = (el.textContent ? el.textContent + '\n' : '') + line;
  el.scrollTop = el.scrollHeight;
}

function setWsBadge(text, cls) {
  const el = $('ws-badge');
  el.textContent = text;
  el.className = 'badge ' + cls;
}

function setHot(traceKey) {
  activeTraceKey = traceKey || null;
  document.querySelectorAll('[data-trace].is-hot').forEach((el) => el.classList.remove('is-hot'));
  if (!traceKey) return;
  document.querySelectorAll('[data-trace="' + traceKey + '"]').forEach((el) => {
    el.classList.add('is-hot');
  });
}

function renderQuotes() {
  const body = $('quote-body');
  body.innerHTML = '';
  [...quotes.values()].sort((a, b) => a.symbol.localeCompare(b.symbol)).forEach((t) => {
    const tr = document.createElement('tr');
    tr.innerHTML = `<td>${t.symbol}</td><td>${t.bid}</td><td>${t.ask}</td><td>${t.last}</td>`;
    body.appendChild(tr);
  });
}

function connect() {
  setHot('ws-connect');
  if (stompClient && stompClient.connected) return;
  const socket = new SockJS('/ws');
  stompClient = Stomp.over(socket);
  stompClient.debug = null;
  stompClient.connect({}, () => {
    setWsBadge('CONNECTED', 'up');
    stompClient.subscribe('/topic/quotes', (msg) => {
      const tick = JSON.parse(msg.body);
      quotes.set(tick.symbol, tick);
      renderQuotes();
    });
    stompClient.subscribe('/topic/pong', (msg) => {
      append(orderLog, 'pong ← ' + msg.body);
    });
  }, () => setWsBadge('ERROR', 'down'));
}

function disconnect() {
  setHot('ws-disconnect');
  if (orderSub) {
    orderSub.unsubscribe();
    orderSub = null;
  }
  if (stompClient) {
    stompClient.disconnect(() => setWsBadge('DISCONNECTED', 'idle'));
    stompClient = null;
  } else {
    setWsBadge('DISCONNECTED', 'idle');
  }
}

async function placeOrder() {
  setHot('order-place');
  const symbol = $('symbol').value;
  const quantity = Number($('qty').value || 1);
  const res = await fetch('/api/v1/orders', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ symbol, side: 'BUY', price: 100, quantity })
  });
  const order = await res.json();
  if (!res.ok) {
    append(orderLog, '下單失敗: ' + JSON.stringify(order));
    return;
  }
  append(orderLog, 'REST ACCEPTED ' + order.orderId);
  if (stompClient && stompClient.connected) {
    if (orderSub) orderSub.unsubscribe();
    setHot('order-topic');
    orderSub = stompClient.subscribe('/topic/orders/' + order.orderId, (msg) => {
      const o = JSON.parse(msg.body);
      append(orderLog, 'STOMP ' + o.status + ' filled=' + o.filledQuantity + '/' + o.quantity);
    });
  } else {
    append(orderLog, '（未連 STOMP，只看得到 REST 首響）');
  }
}

async function restQuote() {
  setHot('quote-rest');
  const symbol = $('symbol').value;
  const res = await fetch('/api/v1/quotes/' + symbol);
  const body = await res.json();
  append(grpcLog, 'REST(=gRPC GetQuote 同源) ' + JSON.stringify(body));
}

async function tick() {
  setHot('quote-tick');
  const symbol = $('symbol').value;
  await fetch('/api/v1/quotes/' + symbol + '/tick', { method: 'POST' });
}

fetch('/actuator/health').then((r) => r.json()).then((d) => {
  const el = $('health-badge');
  el.textContent = d.status === 'UP' ? 'health UP' : 'health ' + (d.status || '?');
  el.className = 'badge ' + (d.status === 'UP' ? 'up' : 'down');
}).catch(() => {
  const el = $('health-badge');
  el.textContent = 'health DOWN';
  el.className = 'badge down';
});

$('btn-connect').onclick = connect;
$('btn-disconnect').onclick = disconnect;
$('btn-ping').onclick = () => {
  setHot('ws-ping');
  if (!stompClient || !stompClient.connected) return append(orderLog, '請先連線');
  stompClient.send('/app/ping', {}, JSON.stringify({ echo: 'hello' }));
};
$('btn-order').onclick = () => placeOrder().catch((e) => append(orderLog, String(e)));
$('btn-rest-quote').onclick = () => restQuote().catch((e) => append(grpcLog, String(e)));
$('btn-tick').onclick = () => tick().catch(console.error);

function esc(s) {
  return String(s ?? '')
    .replace(/&/g, '&amp;').replace(/</g, '&lt;')
    .replace(/>/g, '&gt;').replace(/"/g, '&quot;');
}

function renderTipHtml(model) {
  const steps = (model.steps || []).map((s) =>
    `<li title="${esc(s.ref)}">
      <span class="trace-layer layer-${esc(s.layer)}">${esc(s.layer)}</span>
      <span class="trace-step"><code>${esc(s.label)}</code>${
        s.zh ? `<small class="trace-step-zh">${esc(s.zh)}</small>` : ''
      }</span>
    </li>`
  ).join('');
  return `<div class="trace-tip-title">程式進入點 · <code>${esc(model.key)}</code></div>
    <div class="trace-head">
      <span class="trace-kind kind-${esc(model.kind)}">${esc(model.kindZh)}</span>
      <code>${esc(model.entry)}</code>
    </div>
    ${model.entryZh ? `<div class="trace-entry-zh">${esc(model.entryZh)}</div>` : ''}
    <ol class="trace-chain">${steps}</ol>
    <div class="trace-zh">${esc(model.zh)}</div>`;
}

function cancelHide() {
  if (hideTimer) clearTimeout(hideTimer);
  hideTimer = null;
}

function hideTip() {
  cancelHide();
  hideTimer = setTimeout(() => {
    if (tipEl) tipEl.hidden = true;
    tipEl?.removeAttribute('data-trace-key');
    if (!activeTraceKey) {
      document.querySelectorAll('[data-trace].is-hot').forEach((n) => n.classList.remove('is-hot'));
    } else {
      setHot(activeTraceKey);
    }
    currentEl = null;
  }, 150);
}

function showTipFor(el) {
  if (!traces) return;
  const model = buildTrace(traces, el.dataset.trace, glossary);
  if (!model) return;
  cancelHide();
  if (!tipEl) {
    tipEl = document.createElement('div');
    tipEl.className = 'trace-tip';
    tipEl.setAttribute('data-testid', 'trace-tip');
    tipEl.setAttribute('role', 'tooltip');
    tipEl.addEventListener('mouseenter', cancelHide);
    tipEl.addEventListener('mouseleave', hideTip);
    document.body.appendChild(tipEl);
  }
  tipEl.innerHTML = renderTipHtml(model);
  tipEl.setAttribute('data-trace-key', model.key);
  tipEl.hidden = false;
  setHot(model.key);
  currentEl = el;

  const r = el.getBoundingClientRect();
  const width = Math.min(440, window.innerWidth - 16);
  tipEl.style.width = width + 'px';
  tipEl.classList.remove('above');
  tipEl.style.left = Math.max(8, Math.min(r.left, window.innerWidth - width - 8)) + 'px';
  tipEl.style.top = (r.bottom + 6) + 'px';
  tipEl.style.maxHeight = '';
  tipEl.style.pointerEvents = 'auto';
  requestAnimationFrame(() => {
    const h = tipEl.offsetHeight || 0;
    const above = r.bottom + h > window.innerHeight - 8 && r.top > h + 14;
    if (above) {
      tipEl.classList.add('above');
      tipEl.style.top = (r.top - 6) + 'px';
      tipEl.style.maxHeight = Math.max(120, r.top - 14) + 'px';
    } else {
      tipEl.style.maxHeight = Math.max(120, window.innerHeight - r.bottom - 14) + 'px';
    }
  });
}

fetch('/code-trace.json', { cache: 'no-store' })
  .then((r) => r.json())
  .then((json) => {
    traces = json.traces || {};
    glossary = { entries: json.entries || {}, methods: json.methods || {} };
    document.addEventListener('mouseover', (ev) => {
      const el = ev.target.closest?.('[data-trace]');
      if (!el) return;
      if (el !== currentEl) showTipFor(el);
      else cancelHide();
    });
    document.addEventListener('mouseout', (ev) => {
      const el = ev.target.closest?.('[data-trace]');
      if (!el || el !== currentEl) return;
      if (el.contains(ev.relatedTarget)) return;
      hideTip();
    });
    window.addEventListener('scroll', (ev) => {
      if (tipEl && tipEl.contains(ev.target)) return;
      if (tipEl) tipEl.hidden = true;
      currentEl = null;
    }, true);
  })
  .catch(() => {});
