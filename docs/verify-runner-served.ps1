# verify-runner-served.ps1 - 確認 bootRun 端點與磁碟一致（非舊進程／舊快取）
# Template: eos-minimal/templates/docs/demo-ready/
# Usage (bootRun UP):
#   .\docs\verify-runner-served.ps1
#   .\docs\verify-runner-served.ps1 -MustContain QUOTE-001,ORDER-001 -MustNotContain GRPC-001,WS-003
param(
    [string]$BaseUrl = 'http://localhost:8097',
    [string[]]$MustContain = @('QUOTE-001'),
    [string[]]$MustNotContain = @('PAY-001', 'SAGA-001')
)



. "$PSScriptRoot\smoke-utf8.ps1"
$ErrorActionPreference = 'Stop'
$BaseUrl = $BaseUrl.TrimEnd('/')
$paths = @('/', '/test/runner.html', '/test/suite.js')

Write-Host "Verify runner served <- $BaseUrl" -ForegroundColor Cyan

foreach ($path in $paths) {
    $url = $BaseUrl + $path
    try {
        $body = Get-SmokeWebText -Url $url -TimeoutSec 10
    } catch {
        throw "Cannot fetch $url — is bootRun UP? ($($_.Exception.Message))"
    }
    foreach ($needle in $MustContain) {
        if ($needle -and $body -notmatch [regex]::Escape($needle)) {
            throw "${path}: missing expected '$needle' in served content. Restart bootRun after editing static/."
        }
    }
    if ($path -eq '/') {
        if (-not (Test-EosDemoEntry -Html $body)) {
            throw '/: missing data-eos-demo-entry="true" — see eos-minimal/knowledge/frontend-demo-entry.md'
        }
        if ($body -notmatch 'Demo 入口') {
            throw '/: missing Demo 入口 label (UTF-8) — sync index.html fragment'
        }
    }
    foreach ($bad in $MustNotContain) {
        if ($bad -and $body -match [regex]::Escape($bad)) {
            throw "${path}: still contains golden drift marker '$bad'. Align Case IDs in suite.js/runner.html/smoke scripts."
        }
    }
    Write-Host "  OK $path" -ForegroundColor Green
}

Write-Host 'ALL_RUNNER_SERVED_OK' -ForegroundColor Green
