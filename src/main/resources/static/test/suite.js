/**
 * TradingWebSocket L1 UI Smoke — 瀏覽器與 headless（run-headless.mjs）共用。
 * Case：QUOTE-001／WS-003／ORDER-001／DASH-001／C8 glossary／demo-entry
 */
(function () {
  const appEl = document.getElementById('smoke-app');
  const runBtn = document.getElementById('run-btn');
  const resultsEl = document.getElementById('results');

  function setStatus(value, failures) {
    appEl.dataset.value = value;
    appEl.dataset.failures = String(failures ? 1 : 0);
  }

  function renderResult(entry) {
    const card = document.createElement('div');
    card.className = 'card';
    card.innerHTML =
      '<div style="display:flex;justify-content:space-between;gap:1rem">' +
      '<strong>' + entry.caseId + '</strong>' +
      '<span class="' + (entry.pass ? 'pass' : 'fail') + '">' + (entry.pass ? 'PASS' : 'FAIL') + '</span>' +
      '</div>' +
      '<div class="muted" style="font-size:0.85rem;margin-top:0.25rem">' + entry.name + '</div>' +
      (entry.logs.length ? '<pre>' + entry.logs.join('\n') + '</pre>' : '');
    resultsEl.appendChild(card);
  }

  async function runCase(caseId, name, fn) {
    const entry = { caseId: caseId, name: name, pass: false, logs: [] };
    try {
      await fn(entry.logs);
      entry.pass = true;
    } catch (e) {
      entry.logs.push(String(e && e.message ? e.message : e));
    }
    renderResult(entry);
    return entry;
  }

  async function runTests() {
    if (runBtn.disabled) return;
    runBtn.disabled = true;
    setStatus('running', false);
    resultsEl.innerHTML = '';
    runBtn.textContent = 'TESTING...';
    runBtn.style.background = '#64748b';

    const cases = [
      ['QUOTE-001', 'GET /api/v1/quotes/AAPL', async function (logs) {
        const r = await fetch('/api/v1/quotes/AAPL');
        if (!r.ok) throw new Error('status ' + r.status);
        const j = await r.json();
        if (j.symbol !== 'AAPL') throw new Error('symbol');
        logs.push('last=' + j.last);
      }],
      ['WS-003', 'POST tick → STOMP push', async function (logs) {
        const r = await fetch('/api/v1/quotes/AAPL/tick', { method: 'POST' });
        const j = await r.json();
        if (!j.pushed) throw new Error('not pushed');
        logs.push('pushed=true');
      }],
      ['ORDER-001', 'POST order → ACCEPTED', async function (logs) {
        const r = await fetch('/api/v1/orders', {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({ symbol: 'AAPL', side: 'BUY', price: 190, quantity: 2 })
        });
        if (r.status !== 201) throw new Error('status ' + r.status);
        const j = await r.json();
        if (j.status !== 'ACCEPTED') throw new Error('status field ' + j.status);
        logs.push('id=' + j.id);
      }],
      ['DASH-001', 'code-trace 精確 tip 結構', async function (logs) {
        const r = await fetch('/code-trace.json');
        const j = await r.json();
        if (!j.entries || !j.methods || !j.traces) throw new Error('missing keys');
        const place = j.traces['order-place'];
        if (!place || Array.isArray(place)) throw new Error('order-place must be object {entry,zh,chain}');
        if (!place.entry || !place.chain || !place.zh) throw new Error('order-place incomplete');
        if (!String(place.chain[0]).includes('#')) throw new Error('chain must use FQCN#method');
        const btn = document.querySelector('[data-testid="btn-order"][data-trace="order-place"]');
        if (!btn) throw new Error('btn-order data-trace missing');
        btn.dispatchEvent(new MouseEvent('mouseover', { bubbles: true }));
        await new Promise((r) => setTimeout(r, 150));
        const tip = document.querySelector('[data-testid="trace-tip"][data-trace-key="order-place"]');
        if (!tip || tip.hidden) throw new Error('trace-tip not visible');
        const text = tip.textContent || '';
        if (!text.includes('OrderController')) throw new Error('tip missing Controller');
        if (!text.includes('OrderService')) throw new Error('tip missing Service');
        logs.push('precise tip ok');
      }],
      ['C8-glossary', '名詞小辭典 200 + 首頁置頂', async function (logs) {
        const g = await fetch('/docs/glossary.html');
        if (!g.ok) throw new Error('glossary ' + g.status);
        const home = await fetch('/');
        const html = await home.text();
        if (!html.includes('data-testid="nav-glossary"')) throw new Error('nav-glossary missing');
        if (!html.includes('名詞小辭典')) throw new Error('label missing');
        logs.push('nav-glossary ok');
      }],
      ['demo-entry', 'Demo 入口標記', async function (logs) {
        const r = await fetch('/');
        const html = await r.text();
        if (!html.includes('data-eos-demo-entry')) throw new Error('no demo entry');
        logs.push('data-eos-demo-entry ok');
      }]
    ];

    const results = [];
    for (let i = 0; i < cases.length; i++) {
      const c = cases[i];
      results.push(await runCase(c[0], c[1], c[2]));
    }

    const failed = results.filter(function (r) { return !r.pass; }).length;
    setStatus('completed', failed > 0);
    if (failed === 0) {
      runBtn.textContent = 'SERVICE COMPLETED';
      runBtn.style.background = '#059669';
      window.__UI_SMOKE_OK__ = true;
    } else {
      runBtn.textContent = 'SERVICE FAILED (' + failed + ')';
      runBtn.style.background = '#dc2626';
      window.__UI_SMOKE_OK__ = false;
    }
    runBtn.disabled = false;
  }

  runBtn.addEventListener('click', function () {
    runTests().catch(function (e) {
      setStatus('completed', true);
      runBtn.textContent = 'SERVICE FAILED';
      runBtn.style.background = '#dc2626';
      runBtn.disabled = false;
      console.error(e);
    });
  });
})();
