# Runs every check that a pull request needs. Docker Desktop must be running.
# powershell -ExecutionPolicy Bypass -File scripts\check.ps1          all tests
# powershell -ExecutionPolicy Bypass -File scripts\check.ps1 -Image   also builds and starts the Docker image (stop a running app first)
param([switch]$Image)

$root = Split-Path $PSScriptRoot -Parent
$log = Join-Path $env:TEMP 'service-incident-assistant-check.log'
$reports = 'backend\target\surefire-reports'
$failed = @()

# The full output goes to a file. The screen shows one line for each check, and the errors.
function Invoke-Check([string]$Name, [string]$Command) {
    cmd /c "$Command > `"$log`" 2>&1"
    if ($LASTEXITCODE -eq 0) {
        Write-Host "passed  $Name"
        return
    }
    $script:failed += $Name
    Write-Host "FAILED  $Name"
    Select-String -Path $log -Pattern '^\[ERROR\]|^not ok|^FAILED|failing tests' | Select-Object -First 15 | ForEach-Object { Write-Host "        $($_.Line)" }
    Copy-Item $log "$log.$($failed.Count).txt" -Force
    Write-Host "        Full output: $log.$($failed.Count).txt"
}

function Get-BackendTestCount {
    $sum = 0
    foreach ($file in Get-ChildItem "$reports\*.txt" -ErrorAction SilentlyContinue) {
        if ((Get-Content $file -Raw) -match 'Tests run: (\d+)') { $sum += [int]$Matches[1] }
    }
    $sum
}

Push-Location $root
try {
    Remove-Item "$reports\*.txt" -ErrorAction SilentlyContinue
    Invoke-Check 'Frontend tests' 'cd frontend && node --test --test-reporter=tap'
    $frontend = (Select-String -Path $log -Pattern '^# tests (\d+)' | Select-Object -Last 1).Matches.Groups[1].Value
    if ($Image) {
        Invoke-Check 'Backend tests and jar' '.\backend\mvnw.cmd -B -q -f backend/pom.xml package'
        Invoke-Check 'Docker image' 'docker build -q -t service-incident-assistant:check .'
        Invoke-Check 'Image starts and asks for a login' "`"$env:ProgramFiles\Git\bin\bash.exe`" scripts/smoke-test.sh service-incident-assistant:check"
    } else {
        Invoke-Check 'Backend tests' '.\backend\mvnw.cmd -B -q -f backend/pom.xml test'
    }
    Write-Host "Tests run: $(Get-BackendTestCount) backend, $frontend frontend"
} finally {
    Pop-Location
}

if ($failed) {
    Write-Host "RESULT: FAILED ($($failed -join ', '))"
    exit 1
}
Write-Host 'RESULT: all checks passed'
