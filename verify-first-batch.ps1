param([switch]$GameTests, [switch]$ClientSmoke, [switch]$Offline)
$ErrorActionPreference = 'Stop'
if ($GameTests -and $ClientSmoke) { throw 'Choose either GameTests or ClientSmoke.' }
$socketDirectory = 'E:/destiny2mod-workspace/research/runs/socket-tmp'
New-Item -ItemType Directory -Force -Path $socketDirectory | Out-Null
$previousOptions = $env:JAVA_TOOL_OPTIONS
try {
    # Windows AF_UNIX fails with this host's default TEMP alias. Scope workaround to this run.
    $env:JAVA_TOOL_OPTIONS = "$previousOptions -Djdk.net.unixdomain.tmpdir=$($socketDirectory.Replace('\','/'))".Trim()
    Push-Location $PSScriptRoot
    try {
        $gradleOptions = @('--console=plain')
        if ($Offline) { $gradleOptions += '--offline' }
        $runLog = Join-Path $PSScriptRoot ('E:/destiny2mod-workspace/research/runs/verification-' + $(if ($GameTests) { 'gametest' } elseif ($ClientSmoke) { 'client' } else { 'build' }) + '.log')
        if ($ClientSmoke) {
            $smokeDirectory = 'E:/destiny2mod-workspace/validation/runs/run-first-batch-client'
            $smokeSave = Join-Path $smokeDirectory 'saves/first-batch'
            if (-not (Test-Path -LiteralPath $smokeSave)) {
                $testWorld = 'E:/destiny2mod-workspace/validation/runs/run-first-batch-gametest/world'
                if (-not (Test-Path -LiteralPath (Join-Path $testWorld 'level.dat'))) { throw 'Run -GameTests first to create the isolated test world.' }
                New-Item -ItemType Directory -Force -Path (Split-Path -Parent $smokeSave) | Out-Null
                Copy-Item -LiteralPath $testWorld -Destination $smokeSave -Recurse
            }
            # This is a dedicated test profile, not the user's game options or save.
            [IO.File]::WriteAllText((Join-Path $smokeDirectory 'options.txt'), "onboardAccessibility:false`ntutorialStep:none`nrenderDistance:4`nmaxFps:60`npauseOnLostFocus:false`n")
            & .\gradlew.bat runClientSmoke -PgameTests @gradleOptions 2>&1 | Tee-Object -FilePath $runLog
        } elseif ($GameTests) {
            & .\gradlew.bat runGameTestServer -PgameTests @gradleOptions 2>&1 | Tee-Object -FilePath $runLog
        } else {
            & .\gradlew.bat build @gradleOptions 2>&1 | Tee-Object -FilePath $runLog
        }
        if ($LASTEXITCODE -ne 0) { throw "Gradle failed: exit $LASTEXITCODE" }
        if ($GameTests -and -not (Select-String -LiteralPath $runLog -Pattern 'All [1-9][0-9]* required tests passed' -Quiet)) {
            throw 'GameTest did not report passing tests; a zero process exit alone is not sufficient.'
        }
        if ($ClientSmoke -and -not (Select-String -LiteralPath $runLog -Pattern '\[ClientSmoke\] COMPLETE' -Quiet)) {
            throw 'Client smoke checks did not complete; inspect the client log and startup screenshots.'
        }
    } finally { Pop-Location }
} finally { $env:JAVA_TOOL_OPTIONS = $previousOptions }
