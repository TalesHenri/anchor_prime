$taskName = "Portal Demo"

if (Get-ScheduledTask -TaskName $taskName -ErrorAction SilentlyContinue) {
    Unregister-ScheduledTask -TaskName $taskName -Confirm:$false
    Write-Host "Inicializacao automatica removida."
} else {
    Write-Host "Tarefa automatica nao encontrada."
}




