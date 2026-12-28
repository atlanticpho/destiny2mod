# JDK 21 on this host binds AF_UNIX successfully but fails its connect call.
# PipeImpl falls back to TCP when the AF_UNIX bind cannot create a socket.
# Point its *socket-only* directory at an existing regular file for this process;
# no JDK patch, global environment change, file deletion, or firewall change.
param([string[]]$Tasks = @('build'))
$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path $PSScriptRoot -Parent
$socketFallback = Join-Path $projectRoot 'gradle.properties'
if (-not (Test-Path -LiteralPath $socketFallback -PathType Leaf)) { throw 'Expected regular gradle.properties file.' }
$oldOptions = $env:JAVA_TOOL_OPTIONS
$oldJavaHome = $env:JAVA_HOME
Push-Location $projectRoot
try {
    $env:JAVA_HOME = 'C:/Program Files/Eclipse Adoptium/jdk-21.0.12.8-hotspot'
    $env:JAVA_TOOL_OPTIONS = ($oldOptions + ' "-Djdk.net.unixdomain.tmpdir=' + $socketFallback + '"').Trim()
    & (Join-Path $projectRoot 'gradlew.bat') @Tasks --offline --console=plain
    $buildExitCode = $LASTEXITCODE
} finally {
    $env:JAVA_TOOL_OPTIONS = $oldOptions
    $env:JAVA_HOME = $oldJavaHome
    Pop-Location
}
exit $buildExitCode
