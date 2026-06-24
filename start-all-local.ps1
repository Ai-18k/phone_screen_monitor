$ErrorActionPreference = "Stop"

$Root = $PSScriptRoot
$Jdk = Get-ChildItem "$Root\.tools\jdk21" -Directory | Select-Object -First 1
$Java = "$($Jdk.FullName)\bin\java.exe"
$LiveKit = "$Root\.tools\livekit-server\livekit-server.exe"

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

$env:LIVEKIT_URL = "ws://${ip}:7880"
$env:LIVEKIT_API_KEY = "devkey"
$env:LIVEKIT_API_SECRET = "devsecretdevsecretdevsecretdevsecret"

Write-Host "Local IP: $ip"
Write-Host "Viewer URL: http://${ip}:8080/"
Write-Host "LiveKit URL for clients: $env:LIVEKIT_URL"

$livekitProcess = Start-Process -FilePath $LiveKit `
    -ArgumentList "--config", "$Root\server\deploy\livekit.yaml", "--node-ip", $ip `
    -WorkingDirectory "$Root\server" `
    -PassThru `
    -WindowStyle Hidden

Start-Sleep -Seconds 3

$serverProcess = Start-Process -FilePath $Java `
    -ArgumentList "-jar", "$Root\server\target\tongping-server-0.1.0.jar" `
    -WorkingDirectory "$Root\server" `
    -PassThru `
    -WindowStyle Hidden

Write-Host "LiveKit PID: $($livekitProcess.Id)"
Write-Host "Server PID: $($serverProcess.Id)"
Write-Host "Press Ctrl+C in the launched process windows to stop services."
