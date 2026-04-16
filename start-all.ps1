#C:\Users\Admin\IdeaProjects\appliance-store-test-spring-boot\start-all.ps1

$pgUser = "postgres"
$pgPass = "postgres"
$env:PGPASSWORD = $pgPass

$dbName = "store_db"
$pgBin = "C:\Program Files\PostgreSQL\17\bin"
$pgData = "C:\Program Files\PostgreSQL\17\data"
$stripeExe = "C:\Users\Admin\Downloads\stripe.exe"
$backendDir = ".\"
$frontendDir = ".\frontend"

try {
    Write-Host "--- Starting Full Stack (Press Ctrl+C to stop all) ---" -ForegroundColor Cyan

    Write-Host "[1/5] Launching PostgreSQL..." -ForegroundColor Yellow
        Start-Service postgresql-x64-17

        Write-Host "Waiting for port 5432..." -ForegroundColor Gray
        while (!(Test-NetConnection localhost -Port 5432 -WarningAction SilentlyContinue).TcpTestSucceeded) {
            Start-Sleep -Seconds 1
        }

        Write-Host "[2/5] Checking DB '$dbName'..." -ForegroundColor Yellow
        $dbExists = & "$pgBin\psql.exe" -U $pgUser -d postgres -tAc "SELECT 1 FROM pg_database WHERE datname='$dbName'"

        if ($dbExists -ne "1") {
            Write-Host "DB not found. Creating $dbName..." -ForegroundColor Green
            & "$pgBin\psql.exe" -U $pgUser -d postgres -c "CREATE DATABASE $dbName"
        } else {
            Write-Host "DB '$dbName' is ready for work." -ForegroundColor Gray
        }

    Write-Host "[3/5] Starting Stripe CLI..." -ForegroundColor Yellow
    $stripeProcess = Start-Process -FilePath $stripeExe `
        -ArgumentList "listen --forward-to localhost:8080/api/stripe/webhook" `
        -PassThru -NoNewWindow

    Write-Host "[4/5] Starting Frontend (npm run dev)..." -ForegroundColor Yellow
    Push-Location $frontendDir
    $frontProcess = Start-Process -FilePath "cmd.exe" `
        -ArgumentList "/c npm run dev" `
        -PassThru -NoNewWindow
    Pop-Location

    Write-Host "[5/5] Launching Backend..." -ForegroundColor Yellow
    Push-Location $backendDir
    cmd /c "mvn spring-boot:run"
}
finally {
    Write-Host "`n--- Stopping all processes ---" -ForegroundColor Red

    if ($stripeProcess) { Stop-Process -Id $stripeProcess.Id -Force -ErrorAction SilentlyContinue }

    # Зупиняємо Frontend (Node.js)
    if ($frontProcess) { Stop-Process -Id $frontProcess.Id -Force -ErrorAction SilentlyContinue }

    # Get-Process java, node -ErrorAction SilentlyContinue | Stop-Process -Force

    $env:PGPASSWORD = $null
    #Stop-Service postgresql-x64-17

    Pop-Location
    Write-Host "All processes terminated." -ForegroundColor Green
}
