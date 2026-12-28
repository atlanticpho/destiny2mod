param([ValidatePattern('^[A-Za-z0-9_-]+$')][string]$Label=(Get-Date -Format 'yyyyMMdd-HHmmss'),[switch]$Prepared,[switch]$NormalRuntime,[switch]$HostileObserver,[switch]$Video,[switch]$Thermite)
$ErrorActionPreference='Stop'
$repoPath=[IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../..'))
Set-Location -LiteralPath $repoPath
$animationRuntime=Join-Path $repoPath 'build/playeranimator-compat/player-animation-lib-forge-2.0.4+1.21.1.jar'
if(-not(Test-Path -LiteralPath $animationRuntime)){throw 'Full cast diagnostics require the existing PlayerAnimator runtime; no world or process was changed'}
$runLogs=Join-Path $repoPath ('E:/destiny2mod-workspace/validation/runs/solar-grenade-full-client/shared-diagnostic-'+$Label)
if(Test-Path -LiteralPath $runLogs){throw 'Fresh shared diagnostic log directory required'}
if(Get-NetTCPConnection -LocalPort 25596 -State Listen -ErrorAction SilentlyContinue){throw 'Diagnostic LAN port is in use; no process was stopped'}
New-Item -ItemType Directory -Path $runLogs | Out-Null
if(-not $Prepared) {
    $prepareTasks=@('compileGameTestJava','prepareNativeSolarGrenadeFullClientRun','prepareNativeSolarGrenadeFullObserverRun','-PgameTests','-PplayerAnimatorCompat','-PsolarGrenadeDiagnostic','-PsolarGrenadeDiagnosticShared',('-PsolarDiagnosticLabel='+$Label),'--no-daemon','--no-configuration-cache')
    if($NormalRuntime){$prepareTasks+='-PsolarGrenadeNormalRuntime'};if($Video){$prepareTasks+='-PsolarGrenadeDiagnosticVideo'}
    if($HostileObserver){$prepareTasks+='-PsolarGrenadeDiagnosticHostileObserver'}
    if($Thermite){$prepareTasks+='-PthermiteGrenadeDiagnostic';if($NormalRuntime){$prepareTasks+='-PthermiteGrenadeNormalRuntime'}}
    & ./scripts/build-windows.ps1 -Tasks $prepareTasks *> (Join-Path $runLogs 'prepare.log')
    if($LASTEXITCODE -ne 0){throw 'Shared diagnostic preparation failed'}
}
$observerDir='E:/destiny2mod-workspace/validation/runs/solar-grenade-full-client/observer'
New-Item -ItemType Directory -Force -Path $observerDir | Out-Null
if(-not(Test-Path -LiteralPath (Join-Path $observerDir 'options.txt'))){Copy-Item -LiteralPath ('E:/destiny2mod-workspace/validation/runs/solar-grenade-full-client/caster/options.txt') -Destination (Join-Path $observerDir 'options.txt')}
$launch={param($rootPath,$logPath,$role,$label,$normal,$hostile,$video,$thermite)
    Set-Location -LiteralPath $rootPath
    $runTask=if($role -eq 'caster'){'runNativeSolarGrenadeFullClient'}else{'runNativeSolarGrenadeFullObserver'}
    $runTasks=@($runTask,'-PgameTests','-PplayerAnimatorCompat','-PsolarGrenadeDiagnostic','-PsolarGrenadeDiagnosticShared',('-PsolarDiagnosticLabel='+$label),'--no-daemon','--no-configuration-cache')
    if($normal){$runTasks+='-PsolarGrenadeNormalRuntime'};if($video){$runTasks+='-PsolarGrenadeDiagnosticVideo'}
    if($hostile){$runTasks+='-PsolarGrenadeDiagnosticHostileObserver'}
    if($thermite){$runTasks+='-PthermiteGrenadeDiagnostic';if($normal){$runTasks+='-PthermiteGrenadeNormalRuntime'}}
    & ./scripts/build-windows.ps1 -Tasks $runTasks *> (Join-Path $logPath ($role+'.log'))
}
$started=Get-Date
$casterJob=$null;$observerJob=$null;$passed=$false
try {
    $casterJob=Start-Job -ScriptBlock $launch -ArgumentList $repoPath,$runLogs,'caster',$Label,$NormalRuntime.IsPresent,$HostileObserver.IsPresent,$Video.IsPresent,$Thermite.IsPresent
    $readyDeadline=(Get-Date).AddMinutes(4)
    while(-not(Get-NetTCPConnection -LocalPort 25596 -State Listen -ErrorAction SilentlyContinue)){
        if($casterJob.State -ne 'Running'){Receive-Job $casterJob;throw 'Caster exited before publishing LAN'}
        if((Get-Date) -gt $readyDeadline){throw 'Caster LAN publication timeout'}
        Start-Sleep -Seconds 2
    }
    Write-Output 'Actual caster LAN is listening; starting the separate observer client.'
    $observerJob=Start-Job -ScriptBlock $launch -ArgumentList $repoPath,$runLogs,'observer',$Label,$NormalRuntime.IsPresent,$HostileObserver.IsPresent,$Video.IsPresent,$Thermite.IsPresent
    $endDeadline=(Get-Date).AddMinutes(5)
    while($casterJob.State -eq 'Running' -or $observerJob.State -eq 'Running'){
        if($observerJob.State -eq 'Failed'){Receive-Job $observerJob;throw 'Observer launcher failed'}
        if((Get-Date) -gt $endDeadline){throw 'Shared diagnostic exceeded its deadline'}
        Start-Sleep -Seconds 2
    }
    Receive-Job $casterJob,$observerJob
    foreach($role in @('caster','observer')){
        $evidenceFolder=if($Thermite){'thermite-development-diagnostic'}else{'solar-grenade-development-diagnostic'}
        $timeline=Join-Path $repoPath ('E:/destiny2mod-workspace/validation/runs/solar-grenade-full-client/'+$role+'/'+$evidenceFolder+'/'+$Label+'/timeline.jsonl')
        if(-not(Test-Path -LiteralPath $timeline)){throw ($role+' has no actual timeline')}
        $last=Get-Content -LiteralPath $timeline -Tail 1 | ConvertFrom-Json
        Write-Output ($role+': '+$last.event)
        if($last.event -ne 'SHARED_DEVELOPMENT_DIAGNOSTIC_CAPTURED_REVIEW_PNG'){throw ($role+' did not complete both actual shared casts')}
        if($NormalRuntime -and $last.runtime_diagnostic_override -ne $false){throw ($role+' did not exercise the normal runtime gate')}
        if($Thermite -and $last.source_wave_models_submitted -ne 4){throw ($role+' did not submit all four original wave-model Works; this check does not validate their visible shape')}
    }
    $passed=$true
    Write-Output ('Shared development diagnostics captured; visual review remains separate. Logs: '+$runLogs)
} finally {
    if(-not $passed) {
        #Only this run's isolated Solar Java clients are eligible for cleanup.
        #Preserve every save/log/frame; do not stop other Java/Gradle sessions.
        Get-CimInstance Win32_Process -Filter "Name = 'java.exe'" | Where-Object {
            $_.CreationDate -ge $started -and $_.CommandLine.Contains('net.neoforged.devlaunch.Main') -and
            ($_.CommandLine.Contains('nativeSolarGrenadeFullClientRunVmArgs') -or $_.CommandLine.Contains('nativeSolarGrenadeFullObserverRunVmArgs'))
        } | ForEach-Object {Stop-Process -Id $_.ProcessId}
    }
}
