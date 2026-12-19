
$ErrorActionPreference = "Stop"

$Host.UI.RawUI.WindowTitle = "BoardSpace - Python Server"

$projectRoot = $PSScriptRoot

$pythonDirectory = Join-Path $projectRoot "python_app"

$pythonExecutable = Join-Path `
    $projectRoot ".venv\Scripts\python.exe"

$envFile = Join-Path $projectRoot ".env"

$mainFile = Join-Path $pythonDirectory "main.py"

$requirementsFile = Join-Path `
    $pythonDirectory "requirements.txt"

Clear-Host

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "      BoardSpace - Python Server" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Check Python virtual environment

if (-not (Test-Path $pythonExecutable)) {
    throw "Python virtual environment not found. Create .venv first."
}

Write-Host "[OK] Python virtual environment found" -ForegroundColor Green

# Check environment configuration

if (-not (Test-Path $envFile)) {
    throw ".env configuration file not found."
}

Write-Host "[OK] Environment configuration found" -ForegroundColor Green

# Check application files

if (-not (Test-Path $mainFile)) {
    throw "Python entry point main.py not found."
}

if (-not (Test-Path $requirementsFile)) {
    throw "requirements.txt not found."
}

Write-Host "[OK] Application files found" -ForegroundColor Green

# Check Python dependencies

& $pythonExecutable -c "import fastapi, uvicorn, psycopg, dotenv"

if ($LASTEXITCODE -ne 0) {

    Write-Host "[ERROR] Required Python dependencies are missing." `
        -ForegroundColor Red

    Write-Host "Install dependencies using:"

    Write-Host ".\.venv\Scripts\python.exe -m pip install -r python_app\requirements.txt"

    throw "Python dependencies check failed."
}

Write-Host "[OK] Python dependencies found" -ForegroundColor Green

# Configure console encoding

$env:PYTHONUTF8 = "1"

$env:PYTHONIOENCODING = "utf-8"

[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

Write-Host ""
Write-Host "Starting Python backend..." -ForegroundColor Cyan
Write-Host "Press Ctrl+C to stop the server."
Write-Host ""

# Start FastAPI

Push-Location $pythonDirectory

try {

    & $pythonExecutable main.py

    if ($LASTEXITCODE -ne 0) {

        throw "Python server exited with code $LASTEXITCODE."
    }
}
finally {

    Pop-Location
}
