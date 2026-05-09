param(
    [string]$UrlSistema = ""
)

function Get-Fornecedor BetaLocalIP {
    $configs = Get-NetIPConfiguration |
        Where-Object {
            $_.IPv4Address -and
            $_.IPv4DefaultGateway -and
            $_.NetAdapter.Status -eq "Up" -and
            $_.InterfaceAlias -notmatch "Loopback|vEthernet|WSL|Docker|Tailscale|Virtual|VMware|Hyper-V"
        }

    $preferred = $configs |
        Sort-Object @{ Expression = { if ($_.InterfaceAlias -match "Ethernet|Wi-Fi|WiFi") { 0 } else { 1 } } } |
        Select-Object -First 1

    if ($preferred) { return $preferred.IPv4Address.IPAddress }

    $fallback = Get-NetIPAddress -AddressFamily IPv4 |
        Where-Object {
            $_.IPAddress -notmatch "^127|^169|^172\.(1[6-9]|2[0-9]|3[0-1])\." -and
            $_.InterfaceAlias -notmatch "Loopback|vEthernet|WSL|Docker|Tailscale|Virtual|VMware|Hyper-V"
        } |
        Select-Object -First 1

    if ($fallback) { return $fallback.IPAddress }
    return "localhost"
}

$ip = Get-Fornecedor BetaLocalIP
$urlCliente Alpha = if ([string]::IsNullOrWhiteSpace($UrlSistema)) { "http://${ip}:8080/" } else { $UrlSistema }
$urlFornecedor Beta = "http://localhost:8080/"

$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Definition
$iconePath = Join-Path $scriptDir "portal-icon.png"
$desktopPath = [Environment]::GetFolderPath("Desktop")

function New-InternetShortcut($path, $url) {
    $lines = @(
        "[InternetShortcut]",
        "URL=$url"
    )
    if (Test-Path $iconePath) {
        $lines += "IconFile=$iconePath"
        $lines += "IconIndex=0"
    }
    Set-Content -Path $path -Value $lines -Encoding ASCII
}

# Atalhos simples, bons para copiar para outros computadores.
New-InternetShortcut (Join-Path $desktopPath "Portal Demo - Acesso Cliente Alpha.url") $urlCliente Alpha
New-InternetShortcut (Join-Path $desktopPath "Portal Demo - Fornecedor Beta Local.url") $urlFornecedor Beta

# Atalho em modo aplicativo na propria maquina.
$browser = "C:\Program Files\Google\Chrome\Application\chrome.exe"
if (-not (Test-Path $browser)) { $browser = "C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe" }
if (-not (Test-Path $browser)) { $browser = "C:\Program Files\Microsoft\Edge\Application\msedge.exe" }

if (Test-Path $browser) {
    $wsh = New-Object -ComObject WScript.Shell
    $atalho = $wsh.CreateShortcut((Join-Path $desktopPath "Portal Demo.lnk"))
    $atalho.TargetPath = $browser
    $atalho.Arguments = "--app=$urlCliente Alpha --window-size=1280,800"
    $atalho.Description = "Sistema de Controle de Brindes - Portal Demo"
    $atalho.WorkingDirectory = $desktopPath
    if (Test-Path $iconePath) { $atalho.IconLocation = $iconePath }
    $atalho.Save()
}

$linkInfo = Join-Path $desktopPath "LINK PARA Cliente Alpha.txt"
Set-Content -Path $linkInfo -Value @(
    "Acesso da Cliente Alpha ao sistema Portal Demo:",
    $urlCliente Alpha,
    "",
    "Copie o atalho 'Portal Demo - Acesso Cliente Alpha.url' para os computadores da Cliente Alpha."
) -Encoding UTF8

Write-Host "Atalhos criados na Area de Trabalho."
Write-Host "URL para a Cliente Alpha: $urlCliente Alpha"
Write-Host "URL local da Fornecedor Beta: $urlFornecedor Beta"




