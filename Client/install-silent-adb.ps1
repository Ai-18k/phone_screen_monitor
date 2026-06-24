param(
    [string]$ApkPath = ".\app\build\outputs\apk\debug\app-debug.apk",
    [string]$ServerUrl = "http://192.168.1.100:8080"
)

$ErrorActionPreference = "Stop"

if (-not (Get-Command adb -ErrorAction SilentlyContinue)) {
    $Root = Split-Path -Parent $PSScriptRoot
    $AdbPath = "$Root\.tools\android-sdk\platform-tools\adb.exe"
    if (Test-Path $AdbPath) {
        $env:Path = "$Root\.tools\android-sdk\platform-tools;$env:Path"
    } else {
        throw "adb not found. Install Android Platform Tools and add adb to PATH."
    }
}

if (-not (Test-Path $ApkPath)) {
    throw "APK not found: $ApkPath"
}

adb install -r $ApkPath
adb shell monkey -p com.tongping.client 1

Write-Host "Installed and launched Tongping client."
Write-Host "True silent install requires ADB authorization, root, Device Owner, or MDM privileges."
Write-Host "MediaProjection permission still requires user consent on normal Android devices."
