$startup = [Environment]::GetFolderPath("Startup")
$target = Join-Path $startup "Portal Demo.lnk"
$oldTarget = Join-Path $startup "Portal Demo.vbs"

if (Test-Path $target) {
    Remove-Item -LiteralPath $target -Force
    Write-Host "Inicializacao automatica removida."
} elseif (Test-Path $oldTarget) {
    Remove-Item -LiteralPath $oldTarget -Force
    Write-Host "Inicializacao automatica antiga removida."
} else {
    Write-Host "Inicializacao automatica nao estava instalada."
}




