$ErrorActionPreference = "Stop"

$projectDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$startup = [Environment]::GetFolderPath("Startup")
$target = Join-Path $startup "Portal Demo.lnk"
$startScript = Join-Path $projectDir "start-portal-demo.ps1"

$shell = New-Object -ComObject WScript.Shell
$shortcut = $shell.CreateShortcut($target)
$shortcut.TargetPath = "powershell.exe"
$shortcut.Arguments = "-WindowStyle Hidden -NoProfile -ExecutionPolicy Bypass -File `"$startScript`""
$shortcut.WorkingDirectory = $projectDir
$shortcut.IconLocation = "C:\Windows\System32\shell32.dll,220"
$shortcut.Save()

Write-Host "Inicializacao automatica instalada para este usuario:"
Write-Host $target

$atalhoScript = Join-Path $projectDir "criar-atalho-desktop.ps1"
if (Test-Path $atalhoScript) {
    powershell.exe -NoProfile -ExecutionPolicy Bypass -File $atalhoScript
}




