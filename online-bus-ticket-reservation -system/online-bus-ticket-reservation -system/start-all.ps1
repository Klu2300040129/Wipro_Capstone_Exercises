# ==========================================
# START ALL SERVICES SCRIPT (PowerShell)
# Launches Eureka, Gateway, 7 Microservices & Vite Frontend
# ==========================================
param(
    [switch]$SkipFrontend
)

$Root = Split-Path -Parent $MyInvocation.MyCommand.Path
$Backend = Join-Path $Root "backend"
$Frontend = Join-Path $Root "frontend"

$Services = @(
    @{ Name = "eureka-server";        Delay = 8 },
    @{ Name = "auth-service";         Delay = 3 },
    @{ Name = "passenger-service";    Delay = 3 },
    @{ Name = "bus-service";          Delay = 3 },
    @{ Name = "route-service";        Delay = 3 },
    @{ Name = "payment-service";      Delay = 3 },
    @{ Name = "notification-service"; Delay = 3 },
    @{ Name = "booking-service";      Delay = 3 },
    @{ Name = "api-gateway";          Delay = 2 }
)

Write-Host "Starting BusReserve Spring Boot Microservices..." -ForegroundColor Cyan
foreach ($svc in $Services) {
    $svcDir = Join-Path $Backend $svc.Name
    Write-Host " -> Launching $($svc.Name)" -ForegroundColor Green
    Start-Process powershell -WorkingDirectory $svcDir -ArgumentList "-NoExit", "-Command", "mvn spring-boot:run"
    Start-Sleep -Seconds $svc.Delay
}

if (-not $SkipFrontend) {
    Write-Host " -> Launching React Vite Frontend (http://localhost:5173)" -ForegroundColor Yellow
    Start-Process powershell -WorkingDirectory $Frontend -ArgumentList "-NoExit", "-Command", "npm run dev"
}

Write-Host "`nAll services launched!" -ForegroundColor Green
Write-Host "Frontend : http://localhost:5173"
Write-Host "Gateway  : http://localhost:8080"
Write-Host "Eureka   : http://localhost:8761"
