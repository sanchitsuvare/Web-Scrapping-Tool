# Start local dependencies and print run commands.
$ErrorActionPreference = "Stop"
Set-Location (Split-Path $PSScriptRoot -Parent)

Write-Host "Starting Postgres via Docker Compose..."
docker compose up -d

Write-Host ""
Write-Host "Backend (Java 11 source / JDK 17+ runtime):"
Write-Host "  cd backend"
Write-Host "  mvn spring-boot:run"
Write-Host ""
Write-Host "Frontend (Angular 18):"
Write-Host "  cd frontend"
Write-Host "  npm install"
Write-Host "  npm start"
Write-Host ""
Write-Host "UI: http://localhost:4200"
Write-Host "API: http://localhost:8080/api/health"
Write-Host "Postgres (Compose): localhost:5433  user/pass/db = webscraping"
