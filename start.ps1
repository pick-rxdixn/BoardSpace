
$ErrorActionPreference = "Stop"

$Host.UI.RawUI.WindowTitle = "BoardSpace - Launcher"

$projectRoot = $PSScriptRoot

$serverScript = Join-Path $projectRoot "start_server.ps1"
$clientScript = Join-Path $projectRoot "start_client.ps1"

$pythonExecutable = Join-Path $projectRoot ".venv\Scripts\python.exe"
$envFile = Join-Path $projectRoot ".env"

$apiUrl = "http://127.0.0.1:8000/api/v1/sales/statistics"
$apiPort = 8000
$startupTimeout = 60

Clear-Host

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "           BoardSpace v1.0.0" -ForegroundColor Cyan
Write-Host "          Application Launcher" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

function Test-BoardSpaceApi {

    try {

        $response = Invoke-RestMethod `
            -Uri $apiUrl `
            -Method Get `
            -TimeoutSec 3 `
            -ErrorAction Stop

        return (
            ($response.success -eq $true) -and
            ($null -ne $response.data.sales_count)
        )
    }
    catch {

        return $false
    }
}

Write-Host "Checking application environment..." -ForegroundColor Cyan

if (-not (Test-Path $serverScript)) {
    throw "start_server.ps1 not found."
}

if (-not (Test-Path $clientScript)) {
    throw "start_client.ps1 not found."
}

if (-not (Test-Path $pythonExecutable)) {
    throw "Python virtual environment not found."
}

if (-not (Test-Path $envFile)) {
    throw ".env configuration file not found."
}

if (-not (Get-Command java -ErrorAction SilentlyContinue)) {
    throw "Java is not available in PATH."
}

if (-not (Get-Command mvn -ErrorAction SilentlyContinue)) {
    throw "Maven is not available in PATH."
}

Write-Host "[OK] Python environment" -ForegroundColor Green
Write-Host "[OK] Application configuration" -ForegroundColor Green
Write-Host "[OK] Java" -ForegroundColor Green
Write-Host "[OK] Maven" -ForegroundColor Green

Write-Host ""

if (Test-BoardSpaceApi) {

    Write-Host "[OK] BoardSpace API is already running" `
        -ForegroundColor Green
}
else {

    Write-Host "Starting Python backend..." `
        -ForegroundColor Cyan

    $listener = Get-NetTCPConnection `
        -LocalPort $apiPort `
        -State Listen `
        -ErrorAction SilentlyContinue

    if ($listener) {

        throw "Port $apiPort is occupied, but BoardSpace API is not ready. Check the existing server."
    }

    $serverProcess = Start-Process `
        -FilePath "powershell.exe" `
        -ArgumentList @(
            "-NoExit",
            "-ExecutionPolicy",
            "RemoteSigned",
            "-File",
            "`"$serverScript`""
        ) `
        -WorkingDirectory $projectRoot `
        -PassThru

    Write-Host "[OK] Server window started" `
        -ForegroundColor Green

    Write-Host "Waiting for API and database..." `
        -ForegroundColor Cyan

    $timer = [System.Diagnostics.Stopwatch]::StartNew()

    $serverReady = $false

    while ($timer.Elapsed.TotalSeconds -lt $startupTimeout) {

        if (Test-BoardSpaceApi) {

            $serverReady = $true

            break
        }

        $serverProcess.Refresh()

        if ($serverProcess.HasExited) {

            throw "Python server window was closed."
        }

        Write-Host "." -NoNewline

        Start-Sleep -Seconds 1
    }

    $timer.Stop()

    Write-Host ""

    if (-not $serverReady) {

        Write-Host "[ERROR] API startup timeout" `
            -ForegroundColor Red

        Write-Host "Check the Python server window."
        Write-Host "Make sure PostgreSQL is running."
        Write-Host "Check database settings in .env."

        throw "BoardSpace API is not available."
    }

    Write-Host "[OK] Python backend is ready" `
        -ForegroundColor Green

    Write-Host "[OK] Database request completed" `
        -ForegroundColor Green
}


Write-Host ""

Write-Host "Starting JavaFX client..." `
    -ForegroundColor Cyan

Start-Process `
    -FilePath "powershell.exe" `
    -ArgumentList @(
        "-NoExit",
        "-ExecutionPolicy",
        "RemoteSigned",
        "-File",
        "`"$clientScript`""
    ) `
    -WorkingDirectory $projectRoot

Write-Host ""

Write-Host "========================================" -ForegroundColor Green
Write-Host "    BoardSpace launch initiated" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green

Write-Host ""

Write-Host "The JavaFX client is starting."
Write-Host "The first Maven launch may take some time."

Write-Host ""

Write-Host "Close the client window to exit the application."
Write-Host "Press Ctrl+C in the server window to stop the API."
