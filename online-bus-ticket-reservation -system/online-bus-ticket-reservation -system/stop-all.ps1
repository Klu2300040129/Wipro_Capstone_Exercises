# ==========================================
# STOP ALL SERVICES SCRIPT
# Terminates background processes launched by start-single.ps1
# ==========================================
$Root = Split-Path -Parent $MyInvocation.MyCommand.Path
$PidFile = Join-Path (Join-Path $Root "logs") "pids.txt"

if (-not (Test-Path $PidFile)) {
    Write-Host "No logs\pids.txt found. Checking BusReserve ports (8080-8087, 8761, 5173)..." -ForegroundColor Yellow
    $ports = @(8761, 8080, 8081, 8082, 8083, 8084, 8085, 8086, 8087, 5173)
    foreach ($p in $ports) {
        $conns = Get-NetTCPConnection -LocalPort $p -State Listen -ErrorAction SilentlyContinue
        foreach ($c in $conns) {
            Write-Host "Stopping PID $($c.OwningProcess) on port $p" -ForegroundColor Red
            taskkill /PID $c.OwningProcess /T /F | Out-Null
        }
    }
    Write-Host "Done." -ForegroundColor Green
    exit 0
}

$pids = Get-Content $PidFile | Where-Object { $_ -match "^\d+$" }
foreach ($id in $pids) {
    Write-Host "Stopping process tree PID $id..." -ForegroundColor Red
    taskkill /PID $id /T /F 2>$null | Out-Null
}
Remove-Item $PidFile -Force
Write-Host "All BusReserve services stopped." -ForegroundColor Green
