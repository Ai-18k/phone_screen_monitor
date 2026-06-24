$ErrorActionPreference = "Stop"

$Root = Split-Path -Parent $PSScriptRoot
$Jdk = Get-ChildItem "$Root\.tools\jdk21" -Directory | Select-Object -First 1
$env:JAVA_HOME = $Jdk.FullName
$env:ANDROID_HOME = "$Root\.tools\android-sdk"
$env:ANDROID_SDK_ROOT = "$Root\.tools\android-sdk"
$env:Path = "$($Jdk.FullName)\bin;$Root\.tools\gradle-8.7\bin;$Root\.tools\android-sdk\platform-tools;$env:Path"

gradle --no-daemon assembleDebug

