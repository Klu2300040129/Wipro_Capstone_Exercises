# ==========================================
# SINGLE-TERMINAL START SCRIPT (NO POPUP WINDOWS)
# Runs all 9 microservices + frontend headless inside VS Code
# Logs are written to .\logs\<service>.log
# Stop everything anytime with: .\stop-all.ps1
# ==========================================
$Root = Split-Path -Parent $MyInvocation.MyCommand.Path
$Backend = Join-Path $Root "backend"
$Frontend = Join-Path $Root "frontend"
$LogsDir = Join-Path $Root "logs"
$PidFile = Join-Path $LogsDir "pids.txt"

if (-not (Test-Path $LogsDir)) {
    New-Item -ItemType Directory -Path $LogsDir | Out-Null
}
if (Test-Path $PidFile) {
    Remove-Item $PidFile -Force
}

$Services = @(
    @{ Name = "eureka-server";        Port = 8761; Delay = 8 },
    @{ Name = "auth-service";         Port = 8081; Delay = 2 },
    @{ Name = "passenger-service";    Port = 8082; Delay = 2 },
    @{ Name = "bus-service";          Port = 8083; Delay = 2 },
    @{ Name = "route-service";        Port = 8084; Delay = 2 },
    @{ Name = "payment-service";      Port = 8086; Delay = 2 },
    @{ Name = "notification-service"; Port = 8087; Delay = 2 },
    @{ Name = "booking-service";      Port = 8085; Delay = 2 },
    @{ Name = "api-gateway";          Port = 8080; Delay = 2 }
)

Write-Host "Starting all BusReserve services in background (no extra windows)..." -ForegroundColor Cyan

foreach ($svc in $Services) {
    $svcDir = Join-Path $Backend $svc.Name
    $outLog = Join-Path $LogsDir "$($svc.Name).log"
    $errLog = Join-Path $LogsDir "$($svc.Name).err.log"
    $proc = Start-Process -FilePath "mvn.cmd" `
        -ArgumentList "spring-boot:run" `
        -WorkingDirectory $svcDir `
        -WindowStyle Hidden `
        -RedirectStandardOutput $outLog `
        -RedirectStandardError $errLog `
        -PassThru
    Add-Content -Path $PidFile -Value $proc.Id
    Write-Host (" -> {0,-22} port {1}  (PID {2})" -f $svc.Name, $svc.Port, $proc.Id) -ForegroundColor Green
    Start-Sleep -Seconds $svc.Delay
}

$feOut = Join-Path $LogsDir "frontend.log"
$feErr = Join-Path $LogsDir "frontend.err.log"
$feProc = Start-Process -FilePath "npm.cmd" `
    -ArgumentList "run", "dev" `
    -WorkingDirectory $Frontend `
    -WindowStyle Hidden `
    -RedirectStandardOutput $feOut `
    -RedirectStandardError $feErr `
    -PassThru
Add-Content -Path $PidFile -Value $feProc.Id
Write-Host (" -> {0,-22} port 5173  (PID {1})" -f "frontend", $feProc.Id) -ForegroundColor Yellow

Write-Host "`nAll services started silently! Logs folder: $LogsDir" -ForegroundColor Cyan
Write-Host "Frontend : http://localhost:5173"
Write-Host "Gateway  : http://localhost:8080"
Write-Host "Eureka   : http://localhost:8761"
Write-Host "To stop all services later, run: .\stop-all.ps1" -ForegroundColor Magenta
