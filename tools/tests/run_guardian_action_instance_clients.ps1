param([ValidateSet('both','host','observer')][string]$Leg='both')
$ErrorActionPreference='Stop'
$repo=[IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../..'))
Set-Location -LiteralPath $repo
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.12.8-hotspot'
$env:JAVA_TOOL_OPTIONS='-Djdk.net.unixdomain.tmpdir=E:/destiny2mod-workspace/research/runs/disabled-af-unix-socket-directory'
$control='E:/destiny2mod-workspace/validation/runs/guardian-action-instance-client-smoke/control'
if($Leg -ne 'both') {
    $task=if($Leg -eq 'host'){'runGuardianActionInstanceHostSmoke'}else{'runGuardianActionInstanceObserverSmoke'}
    & (Join-Path $repo 'gradlew.bat') $task -PgameTests -PplayerAnimatorCompat --no-daemon --console=plain --max-workers=2 '-Dorg.gradle.jvmargs=-Xmx768m -XX:+UseG1GC'
    exit $LASTEXITCODE
}
$build=(Resolve-Path -LiteralPath (Join-Path $repo 'build')).Path
$source=(Resolve-Path -LiteralPath ('E:/destiny2mod-workspace/validation/runs/ghost-client-smoke/saves/ghost-preview')).Path
foreach($role in @('host','observer')) {
    $target=[IO.Path]::GetFullPath(("E:/destiny2mod-workspace/research/runs/guardian-action-instance-$role"))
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
if(Get-NetTCPConnection -LocalPort 25584 -State Listen -ErrorAction SilentlyContinue){throw 'Test port 25584 is already in use; no process was stopped'}
$started=Get-Date
$stamp=$started.ToString('yyyyMMdd-HHmmss')
$logs="E:/destiny2mod-workspace/validation/runs/guardian-action-instance-client-smoke/run-$stamp"
New-Item -ItemType Directory -Force -Path $logs | Out-Null
$production=@('network/GuardianActionIdentity.java','network/GuardianActionPacket.java','network/NetworkHandler.java','client/animation/GuardianActionSequence.java','client/GuardianActionClient.java','ability/GuardianActionAuthority.java','ability/GuardianAbilities.java','ability/ArcAbilities.java','ability/ArcMobility.java','ability/FistsAbilities.java','ability/ArcClassAbilities.java','ability/HunterSkills.java','armor/GuardianMovementEvents.java','armor/GuardianSlideEvents.java','armor/RocketLiftEvents.java')
$sourcePaths=@($production | ForEach-Object { Join-Path $repo ('src/main/java/com/atlanticpho/destiny2mod/'+$_) })
$sourcePaths+=@((Join-Path $repo 'src/gameTest/java/com/atlanticpho/destiny2mod/gametest/GuardianActionInstanceClientSmoke.java'),$PSCommandPath,(Join-Path $repo 'tools/tests/verify_guardian_action_instance_clients.py'))
$before=@($sourcePaths | ForEach-Object { [ordered]@{path=$_;sha256=(Get-FileHash -LiteralPath $_ -Algorithm SHA256).Hash.ToLowerInvariant()} })
$freeze='E:/destiny2mod-workspace/archive/builds/guardian-action-instance-build-freeze-20261010/current41_build_evidence.json'
[ordered]@{time_utc=[DateTime]::UtcNow.ToString('o');sources=$before;current41_build_evidence=[ordered]@{path=$freeze;sha256=(Get-FileHash -LiteralPath $freeze -Algorithm SHA256).Hash.ToLowerInvariant()}} | ConvertTo-Json -Depth 8 | Set-Content -LiteralPath (Join-Path $logs 'source-before.json') -Encoding utf8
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
$hostFile="E:/destiny2mod-workspace/validation/runs/guardian-action-instance-host/instance-evidence/$run-host.json"
$observerFile="E:/destiny2mod-workspace/validation/runs/guardian-action-instance-observer/instance-evidence/$run-observer.json"
$hostReceipt=Get-Content -LiteralPath $hostFile -Raw | ConvertFrom-Json
$observerReceipt=Get-Content -LiteralPath $observerFile -Raw | ConvertFrom-Json
$after=@($sourcePaths | ForEach-Object { [ordered]@{path=$_;sha256=(Get-FileHash -LiteralPath $_ -Algorithm SHA256).Hash.ToLowerInvariant()} })
$unchanged=($before | ConvertTo-Json -Depth 5 -Compress) -eq ($after | ConvertTo-Json -Depth 5 -Compress)
[ordered]@{time_utc=[DateTime]::UtcNow.ToString('o');sources=$after;unchanged=$unchanged;host_exit_code=$hostProcess.ExitCode;observer_exit_code=$observerProcess.ExitCode;run_id=$run;host_log=[ordered]@{path=(Join-Path $logs 'host.log');sha256=(Get-FileHash -LiteralPath (Join-Path $logs 'host.log') -Algorithm SHA256).Hash.ToLowerInvariant()};observer_log=[ordered]@{path=(Join-Path $logs 'observer.log');sha256=(Get-FileHash -LiteralPath (Join-Path $logs 'observer.log') -Algorithm SHA256).Hash.ToLowerInvariant()}} | ConvertTo-Json -Depth 8 | Set-Content -LiteralPath (Join-Path $logs 'source-after.json') -Encoding utf8
if(-not $unchanged){throw 'Production/fixture/runner/validator source changed during actual two-client run'}
if($hostProcess.ExitCode -ne 0 -or $observerProcess.ExitCode -ne 0 -or -not $hostReceipt.passed -or -not $observerReceipt.passed){throw "Two-client assertion failed; receipts: $hostFile ; $observerFile ; logs: $logs"}
Write-Output "PASS existing manual Arc v19 instance controls/casts reordered two-client fixture: $run"
Write-Output "Host: $hostFile"
Write-Output "Observer: $observerFile"
Write-Output "Logs: $logs"
Write-Output 'This does not verify newer Destiny native animation conversion or all multiplayer scenarios.'
