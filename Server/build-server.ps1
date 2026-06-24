$ErrorActionPreference = "Stop"

$Root = Split-Path -Parent $PSScriptRoot
$Jdk = Get-ChildItem "$Root\.tools\jdk21" -Directory | Select-Object -First 1
$env:JAVA_HOME = $Jdk.FullName
$env:Path = "$($Jdk.FullName)\bin;$Root\.tools\apache-maven-3.9.9\bin;$env:Path"

mvn -DskipTests package

