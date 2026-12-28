param([ValidateSet('both','host','observer')][string]$Leg='both')
$ErrorActionPreference='Stop'
$repo=[IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../..'))
Set-Location -LiteralPath $repo
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.12.8-hotspot'
$env:JAVA_TOOL_OPTIONS='-Djdk.net.unixdomain.tmpdir=E:/destiny2mod-workspace/research/runs/disabled-af-unix-socket-directory'
$init=Join-Path $repo 'tools/tests/guardian_glide_cancel_runs.gradle'
$control='E:/destiny2mod-workspace/validation/runs/guardian-glide-cancel-client-probe/control'
if($Leg -ne 'both') {
    $task=if($Leg -eq 'host'){'runGuardianGlideCancelHostSmoke'}else{'runGuardianGlideCancelObserverSmoke'}
    & (Join-Path $repo 'gradlew.bat') $task -I $init -PgameTests -PplayerAnimatorCompat --no-daemon --console=plain --max-workers=2 '-Dorg.gradle.jvmargs=-Xmx768m -XX:+UseG1GC'
    exit $LASTEXITCODE
}
$build=(Resolve-Path -LiteralPath (Join-Path $repo 'build')).Path
$source=(Resolve-Path -LiteralPath ('E:/destiny2mod-workspace/validation/runs/ghost-client-smoke/saves/ghost-preview')).Path
foreach($role in @('host','observer')) {
    $target=[IO.Path]::GetFullPath(("E:/destiny2mod-workspace/research/runs/guardian-glide-cancel-$role"))
    if(-not $target.StartsWith($build+[IO.Path]::DirectorySeparatorChar)){throw 'Test directory is outside build'}
    New-Item -ItemType Directory -Force -Path $target | Out-Null
    if($role -eq 'host' -and -not(Test-Path -LiteralPath (Join-Path $target 'saves/ghost-preview'))) {
        New-Item -ItemType Directory -Force -Path (Join-Path $target 'saves') | Out-Null
        Copy-Item -LiteralPath $source -Destination (Join-Path $target 'saves/ghost-preview') -Recurse
    }
    if(-not(Test-Path -LiteralPath (Join-Path $target 'options.txt'))) {Copy-Item -LiteralPath ('E:/destiny2mod-workspace/validation/runs/ghost-client-smoke/options.txt') -Destination $target}
}
if(Get-NetTCPConnection -LocalPort 25587 -State Listen -ErrorAction SilentlyContinue){throw 'Test port 25587 is occupied; no process was stopped'}
$started=Get-Date
$logs=Join-Path $repo ('E:/destiny2mod-workspace/validation/runs/guardian-glide-cancel-client-probe/run-'+$started.ToString('yyyyMMdd-HHmmss'))
New-Item -ItemType Directory -Force -Path $logs | Out-Null
$production=@('network/GuardianActionIdentity.java','network/GuardianActionPacket.java','network/NetworkHandler.java','client/animation/GuardianActionSequence.java','client/GuardianActionClient.java','ability/GuardianActionAuthority.java','ability/GuardianAbilities.java','ability/ArcAbilities.java','ability/ArcMobility.java','ability/FistsAbilities.java','ability/ArcClassAbilities.java','ability/HunterSkills.java','armor/GuardianMovementEvents.java','armor/GuardianSlideEvents.java','armor/RocketLiftEvents.java')
$paths=@($production | ForEach-Object {Join-Path $repo ('src/main/java/com/atlanticpho/destiny2mod/'+$_)})
$paths+=Join-Path $repo 'src/main/java/com/atlanticpho/destiny2mod/client/animation/GuardianGlideOverlayState.java'
$paths+=@((Join-Path $repo 'build.gradle'),(Join-Path $repo 'src/gameTest/java/com/atlanticpho/destiny2mod/gametest/GuardianGlideCancelClientSmoke.java'),$init,$PSCommandPath)
$oldTestClasses=@('GuardianSkillRegressionTests','GuardianActionSyncGameTests','GuardianOwnershipGameTests','GuardianRespawnTrackingGameTests','GuardianLoadoutGameTests','GuardianStopOwnershipGameTests','GuardianActionInstanceGameTests')
$paths+=@($oldTestClasses|ForEach-Object {Join-Path $repo ('build/classes/java/gameTest/com/atlanticpho/destiny2mod/gametest/'+$_+'.class')})
$before=@($paths | ForEach-Object {[ordered]@{path=$_;sha256=(Get-FileHash -LiteralPath $_ -Algorithm SHA256).Hash.ToLowerInvariant()}})
[ordered]@{time_utc=[DateTime]::UtcNow.ToString('o');sources=$before;purpose='post-repair normal glide overlay smoke'}|ConvertTo-Json -Depth 8|Set-Content -LiteralPath (Join-Path $logs 'source-before.json') -Encoding utf8
$shell=(Get-Process -Id $PID).Path
$script=$PSCommandPath
$hostProcess=Start-Process -FilePath $shell -ArgumentList @('-NoLogo','-NoProfile','-ExecutionPolicy','Bypass','-File',('"'+$script+'"'),'-Leg','host') -WindowStyle Hidden -PassThru -RedirectStandardOutput (Join-Path $logs 'host.log') -RedirectStandardError (Join-Path $logs 'host-stderr.log')
$hostHandle=$hostProcess.Handle
$deadline=(Get-Date).AddMinutes(5)
$ready=Join-Path $control 'control.json'
while(-not(Test-Path -LiteralPath $ready) -or (Get-Item -LiteralPath $ready).LastWriteTime -lt $started) {
    if($hostProcess.HasExited){throw "Host exited before publishing: $logs"}
    if((Get-Date) -gt $deadline){throw "Host ready timeout; fixture owns its shutdown: $logs"}
    Start-Sleep -Seconds 2
}
$run=(Get-Content -LiteralPath $ready -Raw|ConvertFrom-Json).run
$observerProcess=Start-Process -FilePath $shell -ArgumentList @('-NoLogo','-NoProfile','-ExecutionPolicy','Bypass','-File',('"'+$script+'"'),'-Leg','observer') -WindowStyle Hidden -PassThru -RedirectStandardOutput (Join-Path $logs 'observer.log') -RedirectStandardError (Join-Path $logs 'observer-stderr.log')
$observerHandle=$observerProcess.Handle
while(-not $hostProcess.HasExited -or -not $observerProcess.HasExited){Start-Sleep -Seconds 2}
$hostProcess.WaitForExit();$observerProcess.WaitForExit()
$after=@($paths | ForEach-Object {[ordered]@{path=$_;sha256=(Get-FileHash -LiteralPath $_ -Algorithm SHA256).Hash.ToLowerInvariant()}})
$unchanged=($before|ConvertTo-Json -Depth 5 -Compress) -eq ($after|ConvertTo-Json -Depth 5 -Compress)
[ordered]@{time_utc=[DateTime]::UtcNow.ToString('o');sources=$after;unchanged=$unchanged;host_exit_code=$hostProcess.ExitCode;observer_exit_code=$observerProcess.ExitCode;run_id=$run;host_log=(Join-Path $logs 'host.log');observer_log=(Join-Path $logs 'observer.log')}|ConvertTo-Json -Depth 8|Set-Content -LiteralPath (Join-Path $logs 'source-after.json') -Encoding utf8
$hostFile="E:/destiny2mod-workspace/validation/runs/guardian-glide-cancel-host/overlay-evidence/$run-host.json"
$observerFile="E:/destiny2mod-workspace/validation/runs/guardian-glide-cancel-observer/overlay-evidence/$run-observer.json"
$h=Get-Content -LiteralPath $hostFile -Raw|ConvertFrom-Json
$o=Get-Content -LiteralPath $observerFile -Raw|ConvertFrom-Json
if(-not $unchanged -or $hostProcess.ExitCode -ne 0 -or $observerProcess.ExitCode -ne 0 -or -not $h.experiment_completed -or -not $o.experiment_completed){throw "Cancel smoke incomplete; preserve receipts/logs: $logs"}
Write-Output "PASS post-repair normal glide early throw cancellation: $run"
Write-Output "Child exits host=$($hostProcess.ExitCode) observer=$($observerProcess.ExitCode)"
Write-Output "Host: $hostFile"
Write-Output "Observer: $observerFile"
Write-Output "Logs: $logs"
