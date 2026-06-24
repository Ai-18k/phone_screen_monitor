$ErrorActionPreference = "Stop"

$Root = Split-Path -Parent $PSScriptRoot
$Jdk = Get-ChildItem "$Root\.tools\jdk21" -Directory | Select-Object -First 1
$env:JAVA_HOME = $Jdk.FullName
$env:Path = "$($Jdk.FullName)\bin;$env:Path"

if (-not $env:LIVEKIT_URL) {
    $env:LIVEKIT_URL = "ws://127.0.0.1:7880"
}
if (-not $env:LIVEKIT_API_KEY) {
    $env:LIVEKIT_API_KEY = "devkey"
}
if (-not $env:LIVEKIT_API_SECRET) {
    $env:LIVEKIT_API_SECRET = "devsecretdevsecretdevsecretdevsecret"
}

java -jar "$PSScriptRoot\target\tongping-server-0.1.0.jar"

