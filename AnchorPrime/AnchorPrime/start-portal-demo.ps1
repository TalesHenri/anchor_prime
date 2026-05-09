$ErrorActionPreference = "Stop"

$projectDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$jarPath = Join-Path $projectDir "target\portal-demo-api-1.0.0-SNAPSHOT.jar"
$java = "C:\Program Files\Java\jdk-25\bin\java.exe"
$logDir = Join-Path $projectDir "target"
$outLog = Join-Path $logDir "PortalDemo-service-out.log"
$errLog = Join-Path $logDir "PortalDemo-service-err.log"

if (-not (Test-Path $jarPath)) {
    throw "Arquivo do sistema nao encontrado: $jarPath"
}

$portInUse = Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue
if ($portInUse) {
    exit 0
}

Start-Process `
    -FilePath $java `
    -ArgumentList @("-jar", $jarPath) `
    -WorkingDirectory $projectDir `
    -WindowStyle Hidden `
    -RedirectStandardOutput $outLog `
    -RedirectStandardError $errLog




