param([ValidateSet('both','host','observer')][string]$Leg='both')
$ErrorActionPreference='Stop'
$repo=[IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../..'))
Set-Location -LiteralPath $repo
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.12.8-hotspot'
$env:JAVA_TOOL_OPTIONS='-Djdk.net.unixdomain.tmpdir=E:/destiny2mod-workspace/research/runs/disabled-af-unix-socket-directory'
$base='E:/destiny2mod-workspace/validation/runs/guardian-native-marksman-client-smoke'
$control=Join-Path $base 'control'
if($Leg -ne 'both') {
    $task=if($Leg -eq 'host'){'runGuardianNativeMarksmanHostSmoke'}else{'runGuardianNativeMarksmanObserverSmoke'}
    & (Join-Path $repo 'gradlew.bat') $task -PgameTests -PplayerAnimatorCompat --no-daemon --console=plain --max-workers=2 '-Dorg.gradle.jvmargs=-Xmx768m -XX:+UseG1GC'
    exit $LASTEXITCODE
}
$build=(Resolve-Path -LiteralPath (Join-Path $repo 'build')).Path
$source=(Resolve-Path -LiteralPath ('E:/destiny2mod-workspace/validation/runs/ghost-client-smoke/saves/ghost-preview')).Path
foreach($role in @('host','observer')) {
    $target=[IO.Path]::GetFullPath((Join-Path $base $role))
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
if(Get-NetTCPConnection -LocalPort 25591 -State Listen -ErrorAction SilentlyContinue){throw 'Test port 25591 is already in use; no process was stopped'}
$started=Get-Date
$logs=Join-Path $base ('run-'+$started.ToString('yyyyMMdd-HHmmss-fff'))
New-Item -ItemType Directory -Path $logs | Out-Null
$sourcePaths=@(
    'src/main/java/com/atlanticpho/destiny2mod/ability/ArcClassAbilities.java',
    'src/main/java/com/atlanticpho/destiny2mod/ability/HunterActionRules.java',
    'src/main/java/com/atlanticpho/destiny2mod/ability/MarksmanDodgeSample.java',
    'src/main/java/com/atlanticpho/destiny2mod/ability/GuardianActionAuthority.java',
    'src/main/java/com/atlanticpho/destiny2mod/ability/GuardianAbilities.java',
    'src/main/java/com/atlanticpho/destiny2mod/ability/GuardianLoadouts.java',
    'src/main/java/com/atlanticpho/destiny2mod/client/GuardianActionClient.java',
    'src/main/java/com/atlanticpho/destiny2mod/client/animation/GuardianActionDefinitions.java',
    'src/main/java/com/atlanticpho/destiny2mod/client/animation/GuardianActionSequence.java',
    'src/main/java/com/atlanticpho/destiny2mod/client/animation/GuardianMotionClips.java',
    'src/main/java/com/atlanticpho/destiny2mod/network/GuardianActionPacket.java',
    'src/main/java/com/atlanticpho/destiny2mod/network/GuardianActionIdentity.java',
    'src/main/java/com/atlanticpho/destiny2mod/network/ThrusterRequestPacket.java',
    'src/main/java/com/atlanticpho/destiny2mod/network/NetworkHandler.java',
    'src/main/java/com/atlanticpho/destiny2mod/entity/AmmoPickupEntity.java',
    'src/main/java/com/atlanticpho/destiny2mod/item/AmmoEconomy.java',
    'src/main/resources/data/destiny2mod/abilities/native_245048_marksman_a9f9_motion.json',
    'src/gameTest/java/com/atlanticpho/destiny2mod/gametest/GuardianNativeMarksmanClientSmoke.java',
    'tools/tests/run_guardian_native_marksman_clients.ps1','build.gradle'
) | ForEach-Object {Join-Path $repo $_}
$sourcePaths+=@(Get-ChildItem -LiteralPath (Join-Path $repo 'src/main/java/com/atlanticpho/destiny2mod') -Recurse -File -Filter '*NativeMarksman*' | ForEach-Object {$_.FullName})
$sourcePaths+=@(Get-ChildItem -LiteralPath (Join-Path $repo 'src/main/resources/assets/destiny2mod') -Recurse -File | Where-Object {$_.Name -like '*native*marksman*'} | ForEach-Object {$_.FullName})
$sourcePaths=@($sourcePaths | Sort-Object -Unique)
function Get-SourcePins {
    @($sourcePaths | ForEach-Object {if(-not(Test-Path -LiteralPath $_)){throw ('Missing audit source: '+$_)};[ordered]@{path=$_;size=(Get-Item -LiteralPath $_).Length;sha256=(Get-FileHash -LiteralPath $_ -Algorithm SHA256).Hash.ToLowerInvariant()}})
}
$before=Get-SourcePins
foreach($pin in $before) {
    $relative=$pin.path.Substring($repo.Length).TrimStart('\','/')
    $copy=Join-Path (Join-Path $logs 'frozen-inputs') $relative
    New-Item -ItemType Directory -Force -Path (Split-Path -Parent $copy) | Out-Null
    Copy-Item -LiteralPath $pin.path -Destination $copy
}
[ordered]@{time_utc=[DateTime]::UtcNow.ToString('o');sources=$before;case_count=8;scope='Eight-case current source pins and exact frozen copies before isolated MC LAN; held-input, front-wall and actual /tp command cases; not Destiny runtime verification'} | ConvertTo-Json -Depth 8 | Set-Content -LiteralPath (Join-Path $logs 'source-before.json') -Encoding utf8
$shell=(Get-Process -Id $PID).Path
$script=$PSCommandPath
$hostProcess=Start-Process -FilePath $shell -ArgumentList @('-NoLogo','-NoProfile','-ExecutionPolicy','Bypass','-File',('"'+$script+'"'),'-Leg','host') -WindowStyle Hidden -PassThru -RedirectStandardOutput (Join-Path $logs 'host.log') -RedirectStandardError (Join-Path $logs 'host-stderr.log')
$hostHandle=$hostProcess.Handle
$ready=Join-Path $control 'control.json'
$deadline=(Get-Date).AddMinutes(5)
while(-not(Test-Path -LiteralPath $ready) -or (Get-Item -LiteralPath $ready).LastWriteTime -lt $started) {
    if($hostProcess.HasExited){throw "Host exited before publishing; logs: $logs"}
    if((Get-Date) -gt $deadline){throw "Host ready timeout; own fixture timeout remains active. Logs: $logs"}
    Start-Sleep -Seconds 2
}
$run=(Get-Content -LiteralPath $ready -Raw | ConvertFrom-Json).runId
$observerProcess=Start-Process -FilePath $shell -ArgumentList @('-NoLogo','-NoProfile','-ExecutionPolicy','Bypass','-File',('"'+$script+'"'),'-Leg','observer') -WindowStyle Hidden -PassThru -RedirectStandardOutput (Join-Path $logs 'observer.log') -RedirectStandardError (Join-Path $logs 'observer-stderr.log')
$observerHandle=$observerProcess.Handle
while(-not $hostProcess.HasExited -or -not $observerProcess.HasExited){Start-Sleep -Seconds 2}
$hostProcess.WaitForExit();$observerProcess.WaitForExit()
$hostFile=Join-Path $base "host/marksman-evidence/$run-host.json"
$observerFile=Join-Path $base "observer/marksman-evidence/$run-observer.json"
$hostReceipt=Get-Content -LiteralPath $hostFile -Raw | ConvertFrom-Json
$observerReceipt=Get-Content -LiteralPath $observerFile -Raw | ConvertFrom-Json
$after=Get-SourcePins
$unchanged=($before | ConvertTo-Json -Depth 5 -Compress) -eq ($after | ConvertTo-Json -Depth 5 -Compress)
[ordered]@{time_utc=[DateTime]::UtcNow.ToString('o');sources=$after;unchanged=$unchanged;host_exit_code=$hostProcess.ExitCode;observer_exit_code=$observerProcess.ExitCode;run_id=$run;host_receipt=$hostFile;observer_receipt=$observerFile;host_log=[ordered]@{path=(Join-Path $logs 'host.log');sha256=(Get-FileHash -LiteralPath (Join-Path $logs 'host.log') -Algorithm SHA256).Hash.ToLowerInvariant()};observer_log=[ordered]@{path=(Join-Path $logs 'observer.log');sha256=(Get-FileHash -LiteralPath (Join-Path $logs 'observer.log') -Algorithm SHA256).Hash.ToLowerInvariant()}} | ConvertTo-Json -Depth 8 | Set-Content -LiteralPath (Join-Path $logs 'source-after.json') -Encoding utf8
if(-not $unchanged){throw 'Production/fixture/runner/resource source changed during actual two-client run'}
if($hostProcess.ExitCode -ne 0 -or $observerProcess.ExitCode -ne 0 -or -not $hostReceipt.passed -or -not $observerReceipt.passed){throw "Two-client assertion failed; receipts: $hostFile ; $observerFile ; logs: $logs"}
Write-Output "PASS single native-source Marksman MC integration: $run"
Write-Output "Host: $hostFile"
Write-Output "Observer: $observerFile"
Write-Output "Logs: $logs"
Write-Output 'This verifies MC integration/camera policy and authoritative activation; no Destiny live selection/FP-TP/exact native event claim.'
