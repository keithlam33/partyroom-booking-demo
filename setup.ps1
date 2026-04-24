$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $MyInvocation.MyCommand.Path

Write-Host "Step 0: Check .env"
if (-not (Test-Path "$root\.env")) {
  Copy-Item "$root\.env.example" "$root\.env"
  Write-Host ".env created from .env.example. Edit it before first real run if needed."
}

Write-Host "Step 1: Stop all Docker containers"
docker compose -f "$root\docker-compose.yml" stop frontend backend postgres 2>$null

Write-Host "Step 2: Remove old containers if any"
docker rm -f woodenstudio-frontend woodenstudio-backend party-room-postgres 2>$null | Out-Null

Write-Host "Step 3: Docker build"
Set-Location "$root\backend"
docker build -t woodenstudio-backend:0.0.1 -f Dockerfile .

Set-Location "$root\frontend"
docker build -t woodenstudio-frontend:0.0.1 -f Dockerfile .

Set-Location $root
Write-Host "Step 4: Docker run (using docker-compose)"
docker compose up -d

Write-Host "Done. Frontend: http://localhost:4173"
Write-Host "Backend: http://localhost:8080"

