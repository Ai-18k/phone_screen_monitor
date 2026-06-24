$ErrorActionPreference = "Stop"

$Root = Split-Path -Parent $PSScriptRoot
$LiveKit = "$Root\.tools\livekit-server\livekit-server.exe"
$Config = "$PSScriptRoot\deploy\livekit.yaml"

if (-not (Test-Path $LiveKit)) {
    throw "LiveKit server not found: $LiveKit"
}

$ip = (Get-NetRoute -DestinationPrefix "0.0.0.0/0" |
    Sort-Object RouteMetric |
    ForEach-Object {
        Get-NetIPAddress -InterfaceIndex $_.InterfaceIndex -AddressFamily IPv4 -ErrorAction SilentlyContinue
    } |
    Where-Object {
        $_.IPAddress -notlike "127.*" -and
        $_.IPAddress -notlike "169.254.*" -and
        $_.IPAddress -notlike "198.18.*" -and
        $_.InterfaceAlias -notmatch "Clash|Loopback|vEthernet|VMware|VirtualBox"
    } |
    Select-Object -First 1 -ExpandProperty IPAddress)

if (-not $ip) {
    $ip = "127.0.0.1"
}

Write-Host "LiveKit node IP: $ip"
& $LiveKit --config $Config --node-ip $ip
