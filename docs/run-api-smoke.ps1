# run-api-smoke.ps1 - L1 API Runtime Smoke (no Node)
# TradingWebSocket — QUOTE／ORDER／tick
param(
    [string]$BaseUrl = 'http://localhost:8097'
)

. "$PSScriptRoot\smoke-utf8.ps1"
$ErrorActionPreference = 'Stop'
$BaseUrl = $BaseUrl.TrimEnd('/')
$healthUrl = '{0}/actuator/health' -f $BaseUrl

Write-Host "API Smoke L1 -> $BaseUrl" -ForegroundColor Cyan

$h = Invoke-RestMethod -Uri $healthUrl -TimeoutSec 5
if ($h.status -ne 'UP') { throw "health not UP: $($h.status)" }
Write-Host 'health=UP' -ForegroundColor Green

$ui = Invoke-WebRequest -Uri $BaseUrl -UseBasicParsing -TimeoutSec 5
if ($ui.StatusCode -ne 200) { throw "UI home not 200: $($ui.StatusCode)" }
if ($ui.Content -notmatch 'data-eos-demo-entry') { throw 'demo-entry missing on home' }
Write-Host 'UI=200 demo-entry=OK' -ForegroundColor Green

$results = @{}

# === BEGIN CASE CUSTOMIZATION ===
$q = Invoke-RestMethod -Uri "$BaseUrl/api/v1/quotes/AAPL" -TimeoutSec 5
if ($q.symbol -ne 'AAPL') { throw 'QUOTE-001 symbol mismatch' }
$results['QUOTE-001'] = 'AAPL ok'
Write-Host 'QUOTE-001 PASS' -ForegroundColor Green

try {
    Invoke-RestMethod -Uri "$BaseUrl/api/v1/quotes/ZZZZ" -TimeoutSec 5
    throw 'expected 400 for unknown symbol'
} catch {
    $resp = $_.Exception.Response
    if ($null -eq $resp -or [int]$resp.StatusCode -ne 400) {
        throw "QUOTE-001-ERR expected 400, got $($resp.StatusCode)"
    }
}
$results['QUOTE-001-ERR'] = '400'
Write-Host 'QUOTE-001-ERR PASS' -ForegroundColor Green

$tick = Invoke-RestMethod -Method Post -Uri "$BaseUrl/api/v1/quotes/AAPL/tick" -TimeoutSec 5
if (-not $tick.pushed) { throw 'WS-003 tick not pushed' }
$results['WS-003'] = 'pushed'
Write-Host 'WS-003 PASS' -ForegroundColor Green

$body = '{"symbol":"AAPL","side":"BUY","price":190.5,"quantity":3}'
$order = Invoke-RestMethod -Method Post -Uri "$BaseUrl/api/v1/orders" `
    -ContentType 'application/json' -Body $body -TimeoutSec 5
if ($order.status -ne 'ACCEPTED') { throw 'ORDER-001 not ACCEPTED' }
$results['ORDER-001'] = $order.orderId
Write-Host 'ORDER-001 PASS' -ForegroundColor Green

$got = Invoke-RestMethod -Uri "$BaseUrl/api/v1/orders/$($order.orderId)" -TimeoutSec 5
if ($got.orderId -ne $order.orderId) { throw 'ORDER-002 mismatch' }
$results['ORDER-002'] = 'ok'
Write-Host 'ORDER-002 PASS' -ForegroundColor Green

try {
    Invoke-WebRequest -Uri "$BaseUrl/api/v1/orders/ORD-MISSING" -UseBasicParsing -TimeoutSec 5 | Out-Null
    throw 'expected 404'
} catch {
    $code = [int]$_.Exception.Response.StatusCode
    if ($code -ne 404) { throw "ORDER-002-ERR expected 404 got $code" }
}
$results['ORDER-002-ERR'] = '404'
Write-Host 'ORDER-002-ERR PASS' -ForegroundColor Green
# === END CASE CUSTOMIZATION ===

Write-Host ''
Write-Host 'ALL_API_SMOKE_OK' -ForegroundColor Green
Write-Host ('劇情: ' + (($results.GetEnumerator() | ForEach-Object { '{0}={1}' -f $_.Key, $_.Value }) -join ' ; '))
