
$ErrorActionPreference = "Stop"

$Host.UI.RawUI.WindowTitle = "BoardSpace - Java Client"

$projectRoot = $PSScriptRoot
$javaDirectory = Join-Path $projectRoot "java_app"

Clear-Host

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "       BoardSpace - Java Client" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Check project directory

if (-not (Test-Path $javaDirectory)) {
    throw "Java project directory not found."
}

# Check Maven project

$pomFile = Join-Path $javaDirectory "pom.xml"

if (-not (Test-Path $pomFile)) {
    throw "pom.xml not found."
}

# Check Java

if (-not (Get-Command java -ErrorAction SilentlyContinue)) {
    throw "Java is not installed or is not available in PATH."
}

Write-Host "[OK] Java found" -ForegroundColor Green

# Check Maven

if (-not (Get-Command mvn -ErrorAction SilentlyContinue)) {
    throw "Maven is not installed or is not available in PATH."
}

Write-Host "[OK] Maven found" -ForegroundColor Green

# Check API

$apiUrl = "http://127.0.0.1:8000/api/v1/sales/statistics"

try {
    $response = Invoke-WebRequest `
        -Uri $apiUrl `
        -UseBasicParsing `
        -TimeoutSec 5 `
        -ErrorAction Stop

    Write-Host "[OK] API server is available" -ForegroundColor Green
}
catch {
    Write-Host "[WARNING] API server is unavailable" -ForegroundColor Yellow
    Write-Host "Start the Python server before using BoardSpace."
}

Write-Host ""
Write-Host "Starting BoardSpace..." -ForegroundColor Cyan
Write-Host ""

Push-Location $javaDirectory

try {
    & mvn javafx:run

    if ($LASTEXITCODE -ne 0) {
        throw "Java client exited with code $LASTEXITCODE."
    }
}
finally {
    Pop-Location
}
