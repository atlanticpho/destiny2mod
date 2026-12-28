param([ValidateSet('both','host','observer')][string]$Leg='both')
$ErrorActionPreference='Stop'
$repo=[IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../..'))
Set-Location -LiteralPath $repo
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.12.8-hotspot'
$env:JAVA_TOOL_OPTIONS='-Djdk.net.unixdomain.tmpdir=E:/destiny2mod-workspace/research/runs/disabled-af-unix-socket-directory'
$control='E:/destiny2mod-workspace/validation/runs/guardian-weapon-action-client-smoke/control'
if($Leg -ne 'both') {
    $task=if($Leg -eq 'host'){'runGuardianWeaponActionHostSmoke'}else{'runGuardianWeaponActionObserverSmoke'}
    & (Join-Path $repo 'gradlew.bat') $task -PgameTests -PplayerAnimatorCompat --no-daemon --console=plain --max-workers=2 '-Dorg.gradle.jvmargs=-Xmx768m -XX:+UseG1GC'
    exit $LASTEXITCODE
}
$build=(Resolve-Path -LiteralPath (Join-Path $repo 'build')).Path
$source=(Resolve-Path -LiteralPath ('E:/destiny2mod-workspace/validation/runs/ghost-client-smoke/saves/ghost-preview')).Path
foreach($role in @('host','observer')) {
    $target=[IO.Path]::GetFullPath(("E:/destiny2mod-workspace/research/runs/guardian-weapon-action-$role"))
    if(-not $target.StartsWith($build+[IO.Path]::DirectorySeparatorChar)){throw 'Test directory is outside build'}
    New-Item -ItemType Directory -Force -Path $target | Out-Null
    if($role -eq 'host' -and -not(Test-Path -LiteralPath (Join-Path $target 'saves/ghost-preview'))) {
        New-Item -ItemType Directory -Force -Path (Join-Path $target 'saves') | Out-Null
        Copy-Item -LiteralPath $source -Destination (Join-Path $target 'saves/ghost-preview') -Recurse
    }
    if(-not(Test-Path -LiteralPath (Join-Path $target 'options.txt'))) {
        Copy-Item -LiteralPath ('E:/destiny2mod-workspace/validation/runs/ghost-client-smoke/options.txt') -Destination $target
    }
}
if(Get-NetTCPConnection -LocalPort 25582 -State Listen -ErrorAction SilentlyContinue){throw 'Test port 25582 is already in use; no process was stopped'}
$started=Get-Date
$stamp=$started.ToString('yyyyMMdd-HHmmss')
$logs="E:/destiny2mod-workspace/validation/runs/guardian-weapon-action-client-smoke/run-$stamp"
New-Item -ItemType Directory -Force -Path $logs | Out-Null
$shell=(Get-Process -Id $PID).Path
$script=$PSCommandPath
$hostProcess=Start-Process -FilePath $shell -ArgumentList @('-NoLogo','-NoProfile','-ExecutionPolicy','Bypass','-File',('"'+$script+'"'),'-Leg','host') -WindowStyle Hidden -PassThru -RedirectStandardOutput (Join-Path $logs 'host.log') -RedirectStandardError (Join-Path $logs 'host-stderr.log')
$hostHandle=$hostProcess.Handle # Retain the native handle: redirected Windows PowerShell Process.ExitCode otherwise becomes null.
$ready=Join-Path $control 'control.json'
$deadline=(Get-Date).AddMinutes(4)
while(-not(Test-Path -LiteralPath $ready) -or (Get-Item -LiteralPath $ready).LastWriteTime -lt $started) {
    if($hostProcess.HasExited){throw "Host exited before publishing; logs: $logs"}
    if((Get-Date) -gt $deadline){throw "Host ready timeout; fixture owns its own shutdown timeout. Logs: $logs"}
    Start-Sleep -Seconds 2
}
$run=(Get-Content -LiteralPath $ready -Raw | ConvertFrom-Json).runId
$observerProcess=Start-Process -FilePath $shell -ArgumentList @('-NoLogo','-NoProfile','-ExecutionPolicy','Bypass','-File',('"'+$script+'"'),'-Leg','observer') -WindowStyle Hidden -PassThru -RedirectStandardOutput (Join-Path $logs 'observer.log') -RedirectStandardError (Join-Path $logs 'observer-stderr.log')
$observerHandle=$observerProcess.Handle
while(-not $hostProcess.HasExited -or -not $observerProcess.HasExited){Start-Sleep -Seconds 2}
$hostProcess.WaitForExit()
$observerProcess.WaitForExit()
Write-Output ("Child exits: host="+$hostProcess.ExitCode+" observer="+$observerProcess.ExitCode)
$hostFile="E:/destiny2mod-workspace/validation/runs/guardian-weapon-action-host/weapon-action-evidence/$run-host.json"
$observerFile="E:/destiny2mod-workspace/validation/runs/guardian-weapon-action-observer/weapon-action-evidence/$run-observer.json"
$hostReceipt=Get-Content -LiteralPath $hostFile -Raw | ConvertFrom-Json
$observerReceipt=Get-Content -LiteralPath $observerFile -Raw | ConvertFrom-Json
if($hostProcess.ExitCode -ne 0 -or $observerProcess.ExitCode -ne 0 -or -not $hostReceipt.passed -or -not $observerReceipt.passed){throw "Two-client assertion failed; receipts: $hostFile ; $observerFile ; logs: $logs"}
Write-Output "PASS existing manual Arc weapon-action controls/casts observational two-client fixture: $run"
Write-Output "Host: $hostFile"
Write-Output "Observer: $observerFile"
Write-Output "Logs: $logs"
Write-Output 'This does not verify newer Destiny native animation conversion or all multiplayer scenarios.'
